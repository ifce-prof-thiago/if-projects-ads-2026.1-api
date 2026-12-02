package br.edu.ifce.mn.ads.ifproject.tasks.application.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record WeeklyActivityTaskResponse(
        UUID id,
        String title,
        UUID projectId,
        String projectName,
        LocalDateTime occurredAt
) {
}
