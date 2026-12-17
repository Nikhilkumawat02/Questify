package questify.service;

import questify.model.Player;
import questify.repository.PlayerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
public class PlayerService {

    private final PlayerRepository playerRepository;

    public PlayerService(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    // GET PLAYER BY ID
    public Player getPlayerById(Long id) {

        return playerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Player not found"
                ));
    }

    // ADD XP
    @Transactional
    public Player addXp(Long id, int xp) {

        if (xp <= 0) {
            throw new IllegalArgumentException(
                    "XP must be positive"
            );
        }

        Player player = playerRepository.findByIdForUpdate(id)
        .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Player not found"));

        int newXp = player.getTotalXp() + xp;

        player.setTotalXp(newXp);

        int newLevel = (newXp / 100) + 1;

        player.setLevel(newLevel);

        return playerRepository.save(player);
    }
}