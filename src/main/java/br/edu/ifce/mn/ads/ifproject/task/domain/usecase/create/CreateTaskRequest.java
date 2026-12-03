package br.edu.ifce.mn.ads.ifproject.task.domain.usecase.create;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.UUID;

public record CreateTaskRequest(
        @NotNull(message = "A coluna da tarefa é obrigatória")
        UUID taskGroupId,

        @NotBlank(message = "O título da tarefa é obrigatório")
        @Size(max = 200, message = "O título deve ter até 200 caracteres")
        String title,

        String description,

        @Pattern(regexp = "LOW|MEDIUM|HIGH", message = "A prioridade deve ser LOW, MEDIUM ou HIGH")
        String priority,

        @Min(value = 0, message = "A posição não pode ser negativa")
        Integer position,

        UUID assigneeId,
        LocalDateTime dueDate
) {
}
