package br.edu.ifce.mn.ads.ifproject.tasks.domain.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Table;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Table("tasks")
public class Task implements Persistable<UUID> {
    @Id
    private UUID id;
    private UUID projectId; // Se no seu banco for project_id, este é o campo correto
    private UUID taskGroupId;
    private UUID boardId;
    private String title;
    private String description;
    private String tag;
    private String priority;
    private String status;
    private Integer position;
    private LocalDateTime dueDate;
    private String assigneeEmail;
    private List<String> assigneeEmails = List.of();
    private Boolean isArchived;
    private LocalDateTime createdAt;
    private Integer subtaskCount;
    private Integer completedSubtaskCount;

    @org.springframework.data.annotation.Transient
    private boolean isNew = true;

    public Task() {
        this.id = UUID.randomUUID();
        this.isArchived = false;
        this.createdAt = LocalDateTime.now();
        this.position = 0;
    }

    @Override public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    
    @Override
    public boolean isNew() { return isNew; }

    // ESSA ANOTAÇÃO É A CHAVE: Ela avisa ao Spring que, quando ele buscar
    // a tarefa do banco de dados, ela NÃO é nova (então ele fará UPDATE e não INSERT).
    @PostLoad
    public void markAsNotNew() { this.isNew = false; }

    // --- GETTERS E SETTERS ---
    public UUID getProjectId() { return projectId; }
    public void setProjectId(UUID projectId) { this.projectId = projectId; }

    public UUID getTaskGroupId() { return taskGroupId; }
    public void setTaskGroupId(UUID taskGroupId) { this.taskGroupId = taskGroupId; }

    public UUID getBoardId() { return boardId; }
    public void setBoardId(UUID boardId) { this.boardId = boardId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getTag() { return tag; }
    public void setTag(String tag) { this.tag = tag; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getPosition() { return position; }
    public void setPosition(Integer position) { this.position = position; }

    public LocalDateTime getDueDate() { return dueDate; }
    public void setDueDate(LocalDateTime dueDate) { this.dueDate = dueDate; }

    public String getAssigneeEmail() { return assigneeEmail; }
    public void setAssigneeEmail(String assigneeEmail) { this.assigneeEmail = assigneeEmail; }

    public List<String> getAssigneeEmails() { return assigneeEmails; }
    public void setAssigneeEmails(List<String> assigneeEmails) {
        this.assigneeEmails = assigneeEmails == null ? List.of() : List.copyOf(assigneeEmails);
    }

    public Boolean getIsArchived() { return isArchived; }
    public void setIsArchived(Boolean archived) { isArchived = archived; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Integer getSubtaskCount() { return subtaskCount; }
    public void setSubtaskCount(Integer subtaskCount) { this.subtaskCount = subtaskCount; }

    public Integer getCompletedSubtaskCount() { return completedSubtaskCount; }
    public void setCompletedSubtaskCount(Integer completedSubtaskCount) {
        this.completedSubtaskCount = completedSubtaskCount;
    }
}