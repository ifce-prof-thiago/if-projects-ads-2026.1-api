package br.edu.ifce.mn.ads.ifproject.task_groups.application.dto;

import java.util.UUID;

public record TaskGroupResponse(
        UUID id,
        UUID boardId,
        String name,
        int position,
        boolean isArchived
) {
}
