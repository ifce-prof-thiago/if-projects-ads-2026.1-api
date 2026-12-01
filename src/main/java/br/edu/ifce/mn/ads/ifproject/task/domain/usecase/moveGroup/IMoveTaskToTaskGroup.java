package br.edu.ifce.mn.ads.ifproject.task.domain.usecase.moveGroup;

import br.edu.ifce.mn.ads.ifproject.task.domain.usecase.update.TaskResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

import java.util.UUID;

@Validated
public interface IMoveTaskToTaskGroup {

    TaskResponse execute(UUID id, @Valid MoveTaskToTaskGroupInput input);

    record MoveTaskToTaskGroupInput(
            @NotNull(message = "O grupo de tarefas é obrigatório")
            UUID taskGroupId
    ) {}
}
