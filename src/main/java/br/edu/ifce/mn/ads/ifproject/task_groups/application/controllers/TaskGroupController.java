package br.edu.ifce.mn.ads.ifproject.task_groups.application.controllers;

import br.edu.ifce.mn.ads.ifproject.task_groups.domain.usecases.archive.IArchiveTask;
import br.edu.ifce.mn.ads.ifproject.task_groups.domain.usecases.create.ICreateColumn;
import br.edu.ifce.mn.ads.ifproject.task_groups.domain.usecases.delete.IDeleteColumn;
import br.edu.ifce.mn.ads.ifproject.task_groups.domain.usecases.move.IMoveColumn;
import br.edu.ifce.mn.ads.ifproject.task_groups.domain.usecases.update.IRenameColumn;
import br.edu.ifce.mn.ads.ifproject.task_groups.infra.repositories.ITaskGroupRepository;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.List;
import br.edu.ifce.mn.ads.ifproject.task_groups.application.dto.TaskGroupResponse;

@RestController
@RequestMapping("/api/v1/task-groups")
public class TaskGroupController {

    private final IArchiveTask archiveTask;
    private final ICreateColumn createColumn;
    private final IRenameColumn renameColumn;
    private final IDeleteColumn deleteColumn;
    private final IMoveColumn moveColumn;
    private final ITaskGroupRepository taskGroupRepository;

    public TaskGroupController(IArchiveTask archiveTask, ICreateColumn createColumn, IRenameColumn renameColumn,
                               IDeleteColumn deleteColumn, IMoveColumn moveColumn,
                               ITaskGroupRepository taskGroupRepository) {
        this.archiveTask = archiveTask;
        this.createColumn = createColumn;
        this.renameColumn = renameColumn;
        this.deleteColumn = deleteColumn;
        this.moveColumn = moveColumn;
        this.taskGroupRepository = taskGroupRepository;
    }

    @PatchMapping("{task_group_id}/archive")
    public IArchiveTask.ArchiveTaskOutput patch(
            @PathVariable("task_group_id") UUID id
    ){
        return archiveTask.execute(id);
    }

    @PostMapping
    public ICreateColumn.CreateColumnOutput post(
            @RequestBody ICreateColumn.CreateColumnInput input
    ){
        return createColumn.execute(input);
    }

    @GetMapping("/board/{boardId}")
    public List<TaskGroupResponse> findByBoard(@PathVariable UUID boardId) {
        return taskGroupRepository.findByBoardId(boardId);
    }
    @PatchMapping("{task_group_id}/rename")
    public IRenameColumn.RenameColumnOutput patch(
            @PathVariable("task_group_id") UUID id,
            @RequestBody IRenameColumn.RenameColumnInput input
    ){
        return renameColumn.execute(id, input);
    }
    @DeleteMapping("{task_group_id}")
    public IDeleteColumn.IDeleteColumnOutput delete(
            @PathVariable("task_group_id") UUID id
    ){
        return deleteColumn.execute(id);
    }

    @PatchMapping("{task_group_id}/move")
    public IMoveColumn.MoveColumnOutput move(
            @PathVariable("task_group_id") UUID id,
            @RequestBody IMoveColumn.MoveColumnInput input
    ){
        return moveColumn.execute(id, input);
    }

}
