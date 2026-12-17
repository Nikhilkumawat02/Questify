package questify.repository;

import questify.model.Task;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByPlayerId(Long playerId);

    Optional<Task> findByIdAndPlayerId(
            Long id, Long playerId);

    // LOCK TASK ROW WITH OWNERSHIP CHECK
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Task t WHERE t.id = :id AND t.player.id = :playerId")
    Optional<Task> findByIdAndPlayerIdForUpdate(
            @Param("id") Long id,
            @Param("playerId") Long playerId);
}