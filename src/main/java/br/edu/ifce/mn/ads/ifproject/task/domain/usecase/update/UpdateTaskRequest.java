package br.edu.ifce.mn.ads.ifproject.task.domain.usecase.update;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDateTime;
import java.util.UUID;

public record UpdateTaskRequest(
        String title,
        String description,
        @Pattern(regexp = "LOW|MEDIUM|HIGH", message = "A prioridade deve ser LOW, MEDIUM ou HIGH")
        String priority,
        UUID assigneeId,
        LocalDateTime dueDate
) {

}
