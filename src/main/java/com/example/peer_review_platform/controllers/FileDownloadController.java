package com.example.peer_review_platform.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.peer_review_platform.services.SubmissionService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/download")
public class FileDownloadController {

    private final SubmissionService submissionService;

    @Autowired
    public FileDownloadController(SubmissionService submissionService) {
        this.submissionService = submissionService;
        System.out.println("FileDownloadController создан!");
    }

    @GetMapping("/user_{userId}/assignment_{assignmentId}/{filename:.+}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String userId,
            @PathVariable String assignmentId,
            @PathVariable String filename) {
        String fullPath = "user_" + userId + "/assignment_" + assignmentId + "/" + filename;
        {

            try {
                if (submissionService == null) {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
                }

                String contentType = determineContentType(filename);
                String downloadFilename = extractFilename(filename);

                System.out.println("Вызываем loadFile...");
                Resource resource = submissionService.loadFile(fullPath);

                System.out.println("Отправляем файл: " + downloadFilename + ", тип: " + contentType);

                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .header(HttpHeaders.CONTENT_DISPOSITION,
                                "attachment; filename=\"" + downloadFilename + "\"")
                        .body(resource);

            } catch (Exception e) {
                System.out.println("ОШИБКА: " + e.getClass().getName() + " - " + e.getMessage());
                e.printStackTrace();

                if (e instanceof java.nio.file.NoSuchFileException) {
                    return ResponseEntity.notFound().build();
                }
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }
        }
    }

    private String determineContentType(String filename) {
        String extension = filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();

        return switch (extension) {
            case "txt" -> "text/plain";
            case "pdf" -> "application/pdf";
            case "zip" -> "application/zip";
            case "java" -> "text/x-java-source";
            case "py" -> "text/x-python";
            case "cpp", "c" -> "text/x-c++src";
            case "js" -> "application/javascript";
            case "html", "htm" -> "text/html";
            case "css" -> "text/css";
            case "json" -> "application/json";
            case "xml" -> "application/xml";
            default -> "application/octet-stream";
        };
    }

    private String extractFilename(String fileUrl) {
        if (fileUrl.contains("/")) {
            return fileUrl.substring(fileUrl.lastIndexOf("/") + 1);
        }
        if (fileUrl.contains("\\")) {
            return fileUrl.substring(fileUrl.lastIndexOf("\\") + 1);
        }
        return fileUrl;
    }
}