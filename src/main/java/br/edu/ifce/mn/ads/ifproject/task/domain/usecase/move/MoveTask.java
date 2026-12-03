package br.edu.ifce.mn.ads.ifproject.task.domain.usecase.move;

import br.edu.ifce.mn.ads.ifproject.task.domain.exceptions.TaskNotFoundException;
import br.edu.ifce.mn.ads.ifproject.task.domain.usecase.update.TaskResponse;
import br.edu.ifce.mn.ads.ifproject.task.infra.repositories.ITaskRepository;
import br.edu.ifce.mn.ads.ifproject.task.infra.repositories.TaskMoveRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import br.edu.ifce.mn.ads.ifproject._commons.http.ApiException;

import java.util.UUID;

@Service
public class MoveTask implements IMoveTask {

    private final TaskMoveRepository moveRepository;
    private final ITaskRepository taskRepository;

    public MoveTask(TaskMoveRepository moveRepository, ITaskRepository taskRepository) {
        this.moveRepository = moveRepository;
        this.taskRepository = taskRepository;
    }

    @Override
    @Transactional
    public TaskResponse execute(UUID id, MoveTaskRequest request) {
        var context = moveRepository.findContext(id, request.taskGroupId());
        if (!context.sourceBoardId().equals(context.destinationBoardId())) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "A tarefa só pode ser movida entre colunas do mesmo quadro");
        }

        var sourceGroup = context.sourceGroupId();
        var oldPosition = context.sourcePosition();
        var newPosition = request.newPosition();

        if (sourceGroup.equals(request.taskGroupId())) {
            if (newPosition < oldPosition) {
                moveRepository.openGapForMoveUp(sourceGroup, oldPosition, newPosition);
            } else if (newPosition > oldPosition) {
                moveRepository.closeGapForMoveDown(sourceGroup, oldPosition, newPosition);
            }
        } else {
            moveRepository.closeGapInSource(sourceGroup, oldPosition);
            moveRepository.openGapInDestination(request.taskGroupId(), newPosition);
        }

        moveRepository.updateTaskLocation(id, request.taskGroupId(), newPosition);

        return taskRepository.findById(id)
                .map(TaskResponse::new)
                .orElseThrow(TaskNotFoundException::new);
    }
}
