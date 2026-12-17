package questify.service;

import questify.dto.RegisterRequest;
import questify.dto.LoginRequest;
import questify.model.Player;
import questify.repository.PlayerRepository;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.Locale;
import java.nio.charset.StandardCharsets;

@Service
public class AuthService {

    private final PlayerRepository playerRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(PlayerRepository playerRepository,
                       PasswordEncoder passwordEncoder) {

        this.playerRepository = playerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // REGISTER USER
    public Player register(RegisterRequest request) {

        if (request.getUsername() == null ||
            request.getUsername().isBlank() ||
            request.getEmail() == null ||
            request.getEmail().isBlank() ||
            request.getPassword() == null) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "All fields are required");
        }

        String email = request.getEmail()
                .trim().toLowerCase(Locale.ROOT);

        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid email address");
        }

        if (request.getPassword().length() < 8 ||
            request.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Password must have at least 8 characters and at most 72 bytes");
        }

        if (playerRepository.existsByEmail(email)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Email already registered");
        }

        Player player = new Player();

        player.setUsername(request.getUsername().trim());
        player.setEmail(email);

        player.setPassword(
            passwordEncoder.encode(request.getPassword())
        );

        player.setTotalXp(0);
        player.setLevel(1);

        return playerRepository.save(player);
    }

    // LOGIN USER
    public Player login(LoginRequest request) {

        if (request.getEmail() == null ||
            request.getPassword() == null ||
            request.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password");
        }

        String email = request.getEmail()
                .trim().toLowerCase(Locale.ROOT);

        Player player = playerRepository
                .findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"));

        if (player.getPassword() == null ||
            !passwordEncoder.matches(
                request.getPassword(),
                player.getPassword())) {

            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password");
        }

        return player;
    }
}