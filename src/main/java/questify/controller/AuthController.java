package questify.controller;

import questify.dto.RegisterRequest;
import questify.dto.LoginRequest;
import questify.model.Player;
import questify.service.AuthService;
import questify.service.JwtService;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;

    public AuthController(
            AuthService authService,
            JwtService jwtService) {

        this.authService = authService;
        this.jwtService = jwtService;
    }

    // REGISTER API
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> register(
            @RequestBody RegisterRequest request) {

        Player player = authService.register(request);

        return Map.of(
            "message", "Registration successful",
            "id", player.getId(),
            "username", player.getUsername(),
            "email", player.getEmail(),
            "totalXp", player.getTotalXp(),
            "level", player.getLevel()
        );
    }

    // LOGIN API
    @PostMapping("/login")
    public Map<String, Object> login(
            @RequestBody LoginRequest request) {

        Player player = authService.login(request);

        String token = jwtService.generateToken(player);

        return Map.of(
            "message", "Login successful",
            "token", token,
            "tokenType", "Bearer",
            "id", player.getId(),
            "username", player.getUsername(),
            "email", player.getEmail(),
            "totalXp", player.getTotalXp(),
            "level", player.getLevel()
        );
    }
}