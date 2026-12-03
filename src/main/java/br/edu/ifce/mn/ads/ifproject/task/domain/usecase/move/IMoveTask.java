package br.edu.ifce.mn.ads.ifproject.task.domain.usecase.move;

import br.edu.ifce.mn.ads.ifproject.task.domain.usecase.update.TaskResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

import java.util.UUID;

@Validated
public interface IMoveTask {

    TaskResponse execute(UUID id, @Valid MoveTaskRequest request);

    record MoveTaskRequest(
            @NotNull(message = "A coluna de destino é obrigatória")
            UUID taskGroupId,

            @NotNull(message = "A nova posição é obrigatória")
            @Min(value = 0, message = "A posição não pode ser negativa")
            Integer newPosition
    ) {
    }
}
