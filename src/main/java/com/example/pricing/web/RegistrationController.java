package com.example.pricing.web;

import com.example.pricing.model.AppUser;
import com.example.pricing.repo.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class RegistrationController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationController(UserRepository userRepository,
                                  PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        if (req.username == null || req.username.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Введите логин"));
        }
        if (req.password == null || req.password.length() < 6) {
            return ResponseEntity.badRequest().body(Map.of("error", "Пароль минимум 6 символов"));
        }
        if (userRepository.findByUsername(req.username).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Такой логин уже существует"));
        }

        AppUser user = new AppUser();
        user.setUsername(req.username);
        user.setPassword(passwordEncoder.encode(req.password));
        user.setRole("USER");
        userRepository.save(user);

        return ResponseEntity.ok(Map.of("message", "Пользователь зарегистрирован"));
    }

    /** Кто сейчас вошёл — для подписи в шапке */
    @GetMapping("/me")
    public ResponseEntity<?> me() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()
                || "anonymousUser".equals(auth.getName())) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(Map.of("username", auth.getName()));
    }

    public static class RegisterRequest {
        public String username;
        public String password;
    }
}