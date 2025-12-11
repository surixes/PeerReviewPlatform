package com.example.peer_review_platform.services;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Date;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.ocpsoft.prettytime.PrettyTime;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.example.peer_review_platform.dtos.CodeFeedDto;
import com.example.peer_review_platform.dtos.CommentDto;
import com.example.peer_review_platform.dtos.SubmissionCreateDto;
import com.example.peer_review_platform.models.entities.Assignment;
import com.example.peer_review_platform.models.entities.PublicComment;
import com.example.peer_review_platform.models.entities.Submission;
import com.example.peer_review_platform.models.entities.User;
import com.example.peer_review_platform.models.exceptions.AlreadySubmittedException;
import com.example.peer_review_platform.models.exceptions.AssignmentNotFoundException;
import com.example.peer_review_platform.models.exceptions.InsufficientCoinsException;
import com.example.peer_review_platform.repositories.AssignmentRepository;
import com.example.peer_review_platform.repositories.PublicCommentRepository;
import com.example.peer_review_platform.repositories.ReviewRepository;
import com.example.peer_review_platform.repositories.SubmissionRepository;
import com.example.peer_review_platform.repositories.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class SubmissionServiceImpl implements SubmissionService {

    @Value("${app.upload.directory}")
    private String uploadDir;

    private final SubmissionRepository submissionRepository;
    private final PublicCommentRepository publicCommentRepository;
    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;
    private final ReviewRepository reviewRepository;
    private final ReviewService reviewService;
    private final CoinTransactionService coinTransactionService;

    private String saveFile(MultipartFile file, Long userId, Long assignmentId) throws IOException {
        String userFolder = "user_" + userId;
        String assignmentFolder = "assignment_" + assignmentId;

        Path targetDir = Paths.get(uploadDir, userFolder, assignmentFolder);
        Files.createDirectories(targetDir);

        String originalFilename = file.getOriginalFilename();
        String fileExtension = "";

        if (originalFilename != null && originalFilename.contains(".")) {
            fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        String uniqueFilename = UUID.randomUUID() + fileExtension;

        Path targetPath = targetDir.resolve(uniqueFilename);
        Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

        return userFolder + "/" + assignmentFolder + "/" + uniqueFilename;
    }

    @Override
    @Transactional
    public List<SubmissionCreateDto> createSubmission(Long userId, Long assignmentId, MultipartFile file) throws IOException {

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new AssignmentNotFoundException(assignmentId.toString()));

        User author = userRepository.findUserById(userId);

        if (assignment.getCoinsCost() != null && assignment.getCoinsCost() > 0) {
            if (author.getCoins() < assignment.getCoinsCost() * assignment.getReviewsRequired()) {
                int coinsNeeded = assignment.getCoinsCost() * assignment.getReviewsRequired() - author.getCoins();
                throw new InsufficientCoinsException(
                        String.format(
                                "Недостаточно монет для выполнения задания. " +
                                        "Требуется: %d, у вас: %d. " +
                                        "Выполните проверки других работ, чтобы заработать %d монет.",
                                assignment.getCoinsCost() * assignment.getReviewsRequired(),
                                author.getCoins(),
                                coinsNeeded));
            }
        }

        if (submissionRepository.existsByAuthorIdAndAssignmentId(userId, assignmentId)) {
            throw new AlreadySubmittedException("Вы уже отправили решение для этого задания");
        }

        String filePath = saveFile(file, userId, assignmentId);

        Submission submission = new Submission();
        submission.setAssignment(assignment);
        submission.setAuthor(author);
        submission.setFileUrl(filePath);
        submission.setReviewsDone(0);
        submission.setIsCompleted(true);

        Submission savedSubmission = submissionRepository.save(submission);

        List<Long> reviewers = new ArrayList<>();
        List<SubmissionCreateDto> submissionCreateDto = new ArrayList<>();

        try {
            reviewers = distributeReview(savedSubmission);
        } catch (Exception e) {
            log.error("Ошибка при распределении проверок для submission {}",
                    savedSubmission.getId(), e);
        }

        for (Long reviewer : reviewers) {
            coinTransactionService.createCoinTransaction(author.getId(), -assignment.getCoinsCost(),
                    "Оплата задания: " + assignment.getTitle());
            SubmissionCreateDto dto = new SubmissionCreateDto();
            dto.setAuthorId(userId);
            dto.setAssignmentId(assignmentId);
            dto.setFileUrl(filePath);
            dto.setReviewerId(reviewer);
            submissionCreateDto.add(dto);
        }
        return submissionCreateDto;
    }

    @Override
    public Resource loadFile(String filename) throws IOException {
        if (filename == null || filename.isBlank()) {
            throw new NoSuchFileException("Filename is empty");
        }

        Path fsPath = Paths.get(uploadDir).resolve(filename).normalize();
        log.debug("Trying filesystem path: {}", fsPath.toAbsolutePath().toString());
        if (Files.exists(fsPath) && Files.isRegularFile(fsPath)) {
            Resource resource = new UrlResource(fsPath.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            }
        }

        String classpathCandidate = Paths.get("uploads", "submissions", filename).toString().replace('\\', '/');
        log.debug("Trying classpath resource: {}", classpathCandidate);
        ClassPathResource cpResource = new ClassPathResource(classpathCandidate);
        if (cpResource.exists()) {
            return cpResource;
        }

        String altClasspath = filename.replace('\\', '/');
        log.debug("Trying alternative classpath resource: {}", altClasspath);
        ClassPathResource cpAlt = new ClassPathResource(altClasspath);
        if (cpAlt.exists()) {
            return cpAlt;
        }

        String msg = String.format("File not found in filesystem (%s) or classpath (uploads/submissions/%s)",
                fsPath.toString(), filename);
        throw new IOException(msg);
    }

    @Override
    public List<CodeFeedDto> getCodeFeedForUser(Long userId) {
        List<Submission> subs = submissionRepository.findTop20ByOrderByCreatedAtDesc();
        List<CodeFeedDto> feed = new ArrayList<>();
        for (Submission s : subs) {
            CodeFeedDto dto = new CodeFeedDto();
            dto.setId(s.getId());
            dto.setReviewer("User_" + (s.getAuthor().getId() != null ? s.getAuthor().getId() : "unknown"));

            dto.setPosted(formatRelative(s.getCreatedAt()));

            String fileUrl = s.getFileUrl();
            String codeText = "[файл недоступен]";
            if (fileUrl != null) {
                try {
                    Resource resource = loadFile(fileUrl);

                    try (InputStream inputStream = resource.getInputStream()) {
                        codeText = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
                    }
                } catch (IOException ex) {
                    log.warn("Не удалось прочитать файл для submission id={} url={}: {}", s.getId(), fileUrl,
                            ex.toString());
                    codeText = "[ошибка чтения файла]";
                }
            }
            dto.setCode(codeText);

            List<PublicComment> coms = publicCommentRepository.findAllBySubmissionIdOrderByCreatedAtDesc(s.getId());
            List<CommentDto> comments = new ArrayList<>();
            for (PublicComment pc : coms) {
                CommentDto commDto = new CommentDto();
                commDto.setId(pc.getId());
                commDto.setAuthorId(pc.getAuthor().getId());
                commDto.setAuthor(pc.getAuthor().getUsername());
                commDto.setText(pc.getContent());
                commDto.setTime(formatRelative(pc.getCreatedAt()));
                comments.add(commDto);
            }

            dto.setComments(comments);

            feed.add(dto);
        }
        return feed;
    }

    private String formatRelative(LocalDateTime dateTime) {
        PrettyTime prettyTime = new PrettyTime(Locale.of("ru"));
        return prettyTime.format(Date.from(dateTime.atZone(ZoneId.systemDefault()).toInstant()));
    }

    @Transactional
    private List<Long> distributeReview(Submission submission) {
        Long courseId = submission.getAssignment().getCourse().getId();
        Long authorId = submission.getAuthor().getId();
        List<Long> reviewrs = new ArrayList<>();
        
        List<User> potentialReviewers = userRepository.findStudentsByCourseIdExcludingUser(courseId, authorId);
        
        if (potentialReviewers.isEmpty()) {
            log.warn("Нет доступных проверяющих на курсе {} для submission {}", 
                     courseId, submission.getId());
            return reviewrs;
        }
        
        Map<Long, Long> reviewerLoad = getReviewerLoad(potentialReviewers);
        
        List<User> sortedReviewers = potentialReviewers.stream()
            .sorted(Comparator.comparingLong(user -> reviewerLoad.getOrDefault(user.getId(), 0L)))
                .collect(Collectors.toList());
        
        int reviewsRequired = submission.getAssignment().getReviewsRequired();
        int reviewsToAssign = Math.min(reviewsRequired, sortedReviewers.size());
        
        for (int i = 0; i < reviewsToAssign; i++) {
            User reviewer = sortedReviewers.get(i);
            reviewService.createReview(submission.getId(), reviewer.getId());
            log.info("Назначена проверка submission {} пользователю {} (нагрузка: {})",
                    submission.getId(), reviewer.getId(), reviewerLoad.get(reviewer.getId()));
            reviewrs.add(reviewer.getId());
        }

        return reviewrs;
    }
    
    private Map<Long, Long> getReviewerLoad(List<User> users) {
        List<Long> userIds = users.stream()
            .map(User::getId)
            .collect(Collectors.toList());
        
        List<Object[]> results = reviewRepository.countAllAssignedReviewsByUserIds(userIds);
        
        Map<Long, Long> loadMap = new HashMap<>();
        
        for (Object[] result : results) {
            Long userId = (Long) result[0];
            Long count = (Long) result[1];
            loadMap.put(userId, count);
        }
        
        users.forEach(user -> loadMap.putIfAbsent(user.getId(), 0L));
        
        return loadMap;
    }
}
