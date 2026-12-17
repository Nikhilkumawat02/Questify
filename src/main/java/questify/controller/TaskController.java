package questify.controller;

import questify.model.Task;
import questify.service.TaskService;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // EXTRACT PLAYER ID FROM JWT
    private Long getPlayerId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }

    // CREATE TASK
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Task createTask(
            @RequestBody Task task,
            @AuthenticationPrincipal Jwt jwt) {

        Long playerId = getPlayerId(jwt);

        return taskService.createTask(task, playerId);
    }

    // GET ALL TASKS
    @GetMapping
    public List<Task> getAllTasks(
            @AuthenticationPrincipal Jwt jwt) {

        Long playerId = getPlayerId(jwt);

        return taskService.getAllTasks(playerId);
    }

    // GET TASK BY ID
    @GetMapping("/{id}")
    public Task getTaskById(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        Long playerId = getPlayerId(jwt);

        return taskService.getTaskById(id, playerId);
    }

    // UPDATE TASK
    @PutMapping("/{id}")
    public Task updateTask(
            @PathVariable Long id,
            @RequestBody Task task,
            @AuthenticationPrincipal Jwt jwt) {

        Long playerId = getPlayerId(jwt);

        return taskService.updateTask(id, task, playerId);
    }

    // DELETE TASK
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTask(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        Long playerId = getPlayerId(jwt);

        taskService.deleteTask(id, playerId);
    }
}