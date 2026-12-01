package br.edu.ifce.mn.ads.ifproject.task.domain.usecase.update;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.UUID;

public record UpdateTaskRequest(
        @NotBlank(message = "O título da tarefa é obrigatório")
        @Size(max = 200, message = "O título da tarefa deve ter até 200 caracteres") String title,
        String description,
        @Pattern(regexp = "LOW|MEDIUM|HIGH", message = "A prioridade deve ser LOW, MEDIUM ou HIGH") String priority,
        UUID assigneeId,
        LocalDateTime dueDate
) {
}
