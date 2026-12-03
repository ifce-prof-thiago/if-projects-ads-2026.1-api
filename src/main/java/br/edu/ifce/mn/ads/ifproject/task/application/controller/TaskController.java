package br.edu.ifce.mn.ads.ifproject.task.application.controller;

import br.edu.ifce.mn.ads.ifproject._commons.UserLogged;
import br.edu.ifce.mn.ads.ifproject.task.domain.usecase.activate.IActivateTask;
import br.edu.ifce.mn.ads.ifproject.task.domain.usecase.archived.IArchivedTask;
import br.edu.ifce.mn.ads.ifproject.task.domain.usecase.create.ICreateTask;
import br.edu.ifce.mn.ads.ifproject.task.domain.usecase.create.CreateTaskRequest;
import br.edu.ifce.mn.ads.ifproject.task.domain.usecase.move.IMoveTask;
import br.edu.ifce.mn.ads.ifproject.task.domain.usecase.update.IUpdateTask;
import br.edu.ifce.mn.ads.ifproject.task.domain.usecase.update.TaskResponse;
import br.edu.ifce.mn.ads.ifproject.task.domain.usecase.update.UpdateTaskRequest;
import br.edu.ifce.mn.ads.ifproject.task.infra.repositories.ITaskRepository;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.List;

@RestController
@RequestMapping("/api/v1/tasks")
public class TaskController {

    private final ICreateTask createTask;
    private final IUpdateTask updateTask;
    private final IActivateTask activateTask;
    private final IArchivedTask archivedTask;
    private final IMoveTask moveTask;
    private final ITaskRepository taskRepository;

    public TaskController(ICreateTask createTask, IUpdateTask updateTask, IActivateTask activateTask,
                          IArchivedTask archivedTask, IMoveTask moveTask, ITaskRepository taskRepository) {
        this.createTask = createTask;
        this.updateTask = updateTask;
        this.activateTask = activateTask;
        this.archivedTask = archivedTask;
        this.moveTask = moveTask;
        this.taskRepository = taskRepository;
    }

    @PostMapping
    public ResponseEntity<TaskResponse> create(@RequestBody @Valid CreateTaskRequest request) {
        var created = createTask.execute(request, UserLogged.id());
        return ResponseEntity.status(HttpStatus.CREATED).body(new TaskResponse(created));
    }

    @GetMapping("/task-groups/{taskGroupId}")
    public ResponseEntity<List<TaskResponse>> listByTaskGroup(@PathVariable UUID taskGroupId) {
        var tasks = taskRepository.findByTaskGroupIdOrderByPositionAsc(taskGroupId).stream()
                .map(TaskResponse::new)
                .toList();
        return ResponseEntity.ok(tasks);
    }

    @GetMapping
    public ResponseEntity<List<TaskResponse>> list(@RequestParam UUID taskGroupId) {
        return listByTaskGroup(taskGroupId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> findById(@PathVariable UUID id) {
        return taskRepository.findById(id)
                .map(task -> ResponseEntity.ok(new TaskResponse(task)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<Void> activate(@PathVariable UUID id) {
        activateTask.execute(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/archived")
    public ResponseEntity<Void> archived(@PathVariable UUID id) {
        archivedTask.execute(id);
        return ResponseEntity.noContent().build();
    }


    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> update(
            @PathVariable UUID id,
            @RequestBody @Valid UpdateTaskRequest request
    ) {
        var response = updateTask.execute(id, request);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/move")
    public ResponseEntity<TaskResponse> move(
            @PathVariable UUID id,
            @RequestBody @Valid IMoveTask.MoveTaskRequest request
    ) {
        return ResponseEntity.ok(moveTask.execute(id, request));
    }

}
