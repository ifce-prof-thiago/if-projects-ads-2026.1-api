package br.edu.ifce.mn.ads.ifproject.tasks.application.dto;

import br.edu.ifce.mn.ads.ifproject.tasks.domain.model.Task;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record TaskResponse(
    UUID id,
    UUID projectId,
    UUID taskGroupId,
    UUID boardId,
    String title,
    String description,
    String tag,
    String status,
    String priority,
    Integer position,
    LocalDateTime dueDate,
    String assigneeEmail,   // Resolve o "Sem responsável"
    List<String> assigneeEmails,
    Boolean isArchived,
    Integer subtaskCount,
    Integer completedSubtaskCount
) {
    public TaskResponse(Task task) {
        this(
            task.getId(),
            task.getProjectId(),
            task.getTaskGroupId(),
            task.getBoardId(),
            task.getTitle(),
            task.getDescription(),
            task.getTag(),
            task.getStatus(),
            task.getPriority(),
            task.getPosition(),
            task.getDueDate(),
            task.getAssigneeEmail(),
            task.getAssigneeEmails(),
            task.getIsArchived(),
            task.getSubtaskCount(),
            task.getCompletedSubtaskCount()
        );
    }
}