package questify.service;

import questify.model.Task;
import questify.model.Player;
import questify.repository.TaskRepository;
import questify.repository.PlayerRepository;

import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final PlayerRepository playerRepository;

    public TaskService(TaskRepository taskRepository,
            PlayerRepository playerRepository) {

        this.taskRepository = taskRepository;
        this.playerRepository = playerRepository;
    }

    // CREATE TASK
    public Task createTask(Task task, Long playerId) {

        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Player not found"));

        task.setId(null);
        task.setPlayer(player);
        task.setCompleted(false);
        task.setXp(10);

        return taskRepository.save(task);
    }

    // GET ALL TASKS
    public List<Task> getAllTasks(Long playerId) {

        return taskRepository.findByPlayerId(playerId);
    }

    // GET TASK BY ID WITH OWNERSHIP CHECK
    public Task getTaskById(Long id, Long playerId) {

        return taskRepository.findByIdAndPlayerId(id, playerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Task not found"));
    }

    // UPDATE TASK WITH DATABASE LOCKING
    @Transactional
    public Task updateTask(
            Long id, Task task, Long playerId) {

        // STEP 1: LOCK PLAYER ROW
        Player player = playerRepository.findByIdForUpdate(playerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Player not found"));

        // STEP 2: LOCK TASK ROW
        Task existingTask = taskRepository
                .findByIdAndPlayerIdForUpdate(id, playerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Task not found"));

        boolean wasCompleted = existingTask.isCompleted();
        boolean nowCompleted = task.isCompleted();

        // PREVENT REOPENING COMPLETED TASK
        if (wasCompleted && !nowCompleted) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Completed task cannot be reopened");
        }

        // REWARD XP ONLY ON FIRST COMPLETION
        if (!wasCompleted && nowCompleted) {

            int newXp = player.getTotalXp()
                    + existingTask.getXp();

            player.setTotalXp(newXp);

            int newLevel = (newXp / 100) + 1;

            player.setLevel(newLevel);

            playerRepository.save(player);
        }

        // UPDATE TASK DETAILS
        existingTask.setTitle(task.getTitle());
        existingTask.setDescription(task.getDescription());
        existingTask.setCompleted(nowCompleted);

        return taskRepository.save(existingTask);
    }

    // DELETE TASK WITH XP DEDUCTION
@Transactional
public void deleteTask(Long id, Long playerId) {

    // LOCK PLAYER FIRST
    Player player = playerRepository.findByIdForUpdate(playerId)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Player not found"));

    // LOCK TASK SECOND
    Task task = taskRepository
            .findByIdAndPlayerIdForUpdate(id, playerId)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Task not found"));

    // DEDUCT XP IF TASK IS COMPLETED
    if (task.isCompleted()) {

        int newXp = Math.max(0,
                player.getTotalXp() - task.getXp());

        player.setTotalXp(newXp);

        int newLevel = (newXp / 100) + 1;

        player.setLevel(newLevel);

        playerRepository.save(player);
    }

    // DELETE TASK
    taskRepository.delete(task);
}
}