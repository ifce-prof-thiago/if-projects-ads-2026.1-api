package br.edu.ifce.mn.ads.ifproject.tasks.application.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record CalendarTaskResponse(
        UUID id,
        UUID projectId,
        String projectName,
        String title,
        String status,
        LocalDateTime dueDate
) {
}
