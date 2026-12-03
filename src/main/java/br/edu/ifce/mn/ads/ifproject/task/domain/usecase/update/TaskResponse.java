package br.edu.ifce.mn.ads.ifproject.task.domain.usecase.update;

import br.edu.ifce.mn.ads.ifproject.task.domain.model.Task;

import java.time.LocalDateTime;
import java.util.UUID;

public record TaskResponse(
        UUID id,
        UUID taskGroupId,
        UUID creatorId,
        UUID assigneeId,
        String title,
        String description,
        String priority,
        Integer position,
        LocalDateTime dueDate,
        boolean isArchived,
        LocalDateTime createdAt
) {

    public TaskResponse (Task task) {
        this(
                task.getId(),
                task.getTaskGroupId(),
                task.getCreatorId(),
                task.getAssigneeId(),
                task.getTitle(),
                task.getDescription(),
                task.getPriority(),
                task.getPosition(),
                task.getDueDate(),
                Boolean.TRUE.equals(task.getIsArchived()),
                task.getCreatedAt()
        );
    }

    /** Compatibilidade de construção para consumidores internos antigos. */
    public TaskResponse(UUID id, String title, String description, boolean isArchived) {
        this(id, null, null, null, title, description, null, null, null, isArchived, null);
    }
}
