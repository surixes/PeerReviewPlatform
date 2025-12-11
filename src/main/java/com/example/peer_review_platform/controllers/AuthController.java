package com.example.peer_review_platform.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.example.peer_review_platform.dtos.UserRegistrationDto;
import com.example.peer_review_platform.services.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
@RequestMapping("/users")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    
    private String adminCode;

    private String teacherCode;

    @Value("${registration.codes.admin}")
    private void setAdminCode(String adminCode) {
        this.adminCode = adminCode;
    }

    @Value("${registration.codes.teacher}")
    private void setTeacherCode(String teacherCode) {
        this.teacherCode = teacherCode;
    }

    @ModelAttribute("userRegistrationDto")
    public UserRegistrationDto initForm() {
        return new UserRegistrationDto();
    }

    @GetMapping("/register")
    public String register(Model model) {
        return "register";
    }

    @PostMapping("/register")
    public String doRegister(@Valid UserRegistrationDto userRegistrationDto,
                             BindingResult bindingResult,
                             RedirectAttributes redirectAttributes) {
        log.debug("Обработка регистрации пользователя: {}", userRegistrationDto.getUsername());

        if (isPrivilegedRole(userRegistrationDto.getRole())) {
            validateConfirmationCode(userRegistrationDto, bindingResult);
        }
        
        if (bindingResult.hasErrors()) {
            log.warn("Ошибки валидации при регистрации: {}", bindingResult.getAllErrors());
            redirectAttributes.addFlashAttribute("userRegistrationDto", userRegistrationDto);
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.userRegistrationDto",
                    bindingResult);
            
            if (bindingResult.hasFieldErrors("confirmCode")) {
                redirectAttributes.addFlashAttribute("confirmCodeError", bindingResult.getFieldError("confirmCode").getDefaultMessage());
            }
            return "redirect:/users/register";
        }

        try {
            this.authService.register(userRegistrationDto);
            log.info("Пользователь успешно зарегистрирован: {}", userRegistrationDto.getUsername());

            return "redirect:/users/login";
        } catch (Exception e) {
            log.error("Ошибка при регистрации пользователя: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("registrationError",
                    "Ошибка регистрации: " + e.getMessage());
            redirectAttributes.addFlashAttribute("userRegistrationDto", userRegistrationDto);
            return "redirect:/users/register";
        }
    }

    @GetMapping("/login")
    public String login() {
        log.debug("Отображение страницы входа");
        return "login";
    }

    @PostMapping("/login-error")
    public String onFailedLogin(
            @ModelAttribute(UsernamePasswordAuthenticationFilter.SPRING_SECURITY_FORM_USERNAME_KEY) String username,
            RedirectAttributes redirectAttributes) {
        
        log.warn("Неудачная попытка входа для пользователя: {}", username);
        redirectAttributes.addFlashAttribute(UsernamePasswordAuthenticationFilter.SPRING_SECURITY_FORM_USERNAME_KEY, username);
        redirectAttributes.addFlashAttribute("badCredentials", true);

        return "redirect:/users/login";
    }

    private boolean isPrivilegedRole(String role) {
        return "TEACHER".equals(role) || "ADMIN".equals(role);
    }

    private void validateConfirmationCode(UserRegistrationDto userRegistrationDto,
            BindingResult bindingResult) {
        String inputCode = userRegistrationDto.getConfirmCode();
        String role = userRegistrationDto.getRole();

        if (inputCode == null || inputCode.trim().isEmpty()) {
            bindingResult.rejectValue("confirmCode", "confirmCode.required",
                    "Код подтверждения обязателен для выбранной роли");
            return;
        }

        String normalizedInput = inputCode.trim().toUpperCase();
        String expectedCode = getExpectedCodeForRole(role);

        if (expectedCode == null || !expectedCode.equals(normalizedInput)) {
            bindingResult.rejectValue("confirmCode", "confirmCode.invalid",
                    "Неверный код подтверждения");
        }
    }

    private String getExpectedCodeForRole(String role) {
        if ("TEACHER".equals(role)) {
            return teacherCode != null ? teacherCode.trim().toUpperCase() : null;
        } else if ("ADMIN".equals(role)) {
            return adminCode != null ? adminCode.trim().toUpperCase() : null;
        }
        return null;
    }
    
}
