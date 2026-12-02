package br.edu.ifce.mn.ads.ifproject.tasks.application.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record TaskRequest(
    UUID projectId,
    String title,
    String description,
    String tag,
    String status, // <--- CAMPO ADICIONADO
    String priority,
    Integer position,
    LocalDateTime dueDate,
    String assigneeEmail,
    List<String> assigneeEmails,
    UUID taskGroupId,
    UUID boardId
) {}