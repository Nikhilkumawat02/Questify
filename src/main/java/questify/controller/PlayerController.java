package questify.controller;

import questify.model.Player;
import questify.service.PlayerService;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Map;

@RestController
@RequestMapping("/api/players")
public class PlayerController {

    private final PlayerService playerService;

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    // GET LOGGED-IN PLAYER PROFILE
    @GetMapping("/me")
    public Map<String, Object> getMyProfile(
            @AuthenticationPrincipal Jwt jwt) {

        Long playerId = Long.valueOf(jwt.getSubject());

        Player player = playerService.getPlayerById(playerId);

        return Map.of(
                "id", player.getId(),
                "username", player.getUsername(),
                "email", player.getEmail(),
                "totalXp", player.getTotalXp(),
                "level", player.getLevel()
        );
    }
}