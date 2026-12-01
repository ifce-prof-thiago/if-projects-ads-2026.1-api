package br.edu.ifce.mn.ads.ifproject.task.application.controller;

import br.edu.ifce.mn.ads.ifproject.task.domain.usecase.activate.IActivateTask;
import br.edu.ifce.mn.ads.ifproject.task.domain.usecase.archived.IArchivedTask;
import br.edu.ifce.mn.ads.ifproject.task.domain.usecase.create.ICreateTask;
import br.edu.ifce.mn.ads.ifproject.task.domain.usecase.delete.IDeleteTask;
import br.edu.ifce.mn.ads.ifproject.task.domain.usecase.list.IListTasksByTaskGroup;
import br.edu.ifce.mn.ads.ifproject.task.domain.usecase.move.IMoveTask;
import br.edu.ifce.mn.ads.ifproject.task.domain.usecase.moveGroup.IMoveTaskToTaskGroup;
import br.edu.ifce.mn.ads.ifproject.task.domain.usecase.update.IUpdateTask;
import br.edu.ifce.mn.ads.ifproject.task.domain.usecase.update.TaskResponse;
import br.edu.ifce.mn.ads.ifproject.task.domain.usecase.update.UpdateTaskRequest;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tasks")
public class TaskController {

    private final ICreateTask createTask;
    private final IUpdateTask updateTask;
    private final IActivateTask activateTask;
    private final IArchivedTask archivedTask;
    private final IDeleteTask deleteTask;
    private final IListTasksByTaskGroup listTasksByTaskGroup;
    private final IMoveTask moveTask;
    private final IMoveTaskToTaskGroup moveTaskToTaskGroup;

    public TaskController(ICreateTask createTask, IUpdateTask updateTask, IActivateTask activateTask, IArchivedTask archivedTask, IDeleteTask deleteTask, IListTasksByTaskGroup listTasksByTaskGroup, IMoveTask moveTask, IMoveTaskToTaskGroup moveTaskToTaskGroup) {
        this.createTask = createTask;
        this.updateTask = updateTask;
        this.activateTask = activateTask;
        this.archivedTask = archivedTask;
        this.deleteTask = deleteTask;
        this.listTasksByTaskGroup = listTasksByTaskGroup;
        this.moveTask = moveTask;
        this.moveTaskToTaskGroup = moveTaskToTaskGroup;
    }

    @GetMapping
    public ResponseEntity<java.util.List<TaskResponse>> listByTaskGroup(
            @RequestParam UUID taskGroupId,
            @RequestParam(defaultValue = "false") boolean archived
    ) {
        return ResponseEntity.ok(listTasksByTaskGroup.execute(taskGroupId, archived));
    }

    @PostMapping
    public ResponseEntity<TaskResponse> create(@Valid @RequestBody ICreateTask.CreateTaskInput request) {
        var response = createTask.execute(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(new TaskResponse(response));
    }

    @PatchMapping({"/{id}/activate", "/{id}/restore"})
    public ResponseEntity<Void> activate(@PathVariable UUID id) {
        activateTask.execute(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping({"/{id}/archived", "/{id}/archive"})
    public ResponseEntity<Void> archived(@PathVariable UUID id) {
        archivedTask.execute(id);
        return ResponseEntity.noContent().build();
    }


    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTaskRequest request
    ) {
        var response = updateTask.execute(id, request);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/move")
    public ResponseEntity<TaskResponse> move(
            @PathVariable UUID id,
            @Valid @RequestBody IMoveTask.MoveTaskInput request
    ) {
        return ResponseEntity.ok(moveTask.execute(id, request));
    }

    @PatchMapping("/{id}/task-group")
    public ResponseEntity<TaskResponse> moveToTaskGroup(
            @PathVariable UUID id,
            @Valid @RequestBody IMoveTaskToTaskGroup.MoveTaskToTaskGroupInput request
    ) {
        return ResponseEntity.ok(moveTaskToTaskGroup.execute(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        deleteTask.execute(id);
        return ResponseEntity.noContent().build();
    }

}
