package br.edu.ifce.mn.ads.ifproject.task.domain.usecase.create;

import br.edu.ifce.mn.ads.ifproject.task.domain.model.Task;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.UUID;

@Validated
public interface ICreateTask {
    Task execute(@Valid CreateTaskInput input);

    record CreateTaskInput(
            @NotNull(message = "A coluna da tarefa é obrigatória") UUID taskGroupId,
            @NotBlank(message = "O título da tarefa é obrigatório")
            @Size(max = 200, message = "O título da tarefa deve ter até 200 caracteres") String title,
            String description,
            @Pattern(regexp = "LOW|MEDIUM|HIGH", message = "A prioridade deve ser LOW, MEDIUM ou HIGH") String priority,
            UUID assigneeId,
            @Min(value = 0, message = "A posição da tarefa deve ser maior ou igual a zero") Integer position,
            LocalDateTime dueDate
    ) {
    }
}
