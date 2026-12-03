package br.edu.ifce.mn.ads.ifproject.boards.domain.usecases.commands.read;

import java.util.UUID;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;

public interface IReadBoard {

    ReadBoardOutput execute(ReadBoardInput input);

    record ReadBoardInput(
            UUID id
    ){}

    record ReadBoardOutput(
            UUID id,
            String name,
            UUID projectId,
            String hexColor,
            boolean isArchived,
            List<ColumnOutput> columns
    ) {
    }

    record ColumnOutput(
            UUID id,
            UUID boardId,
            String name,
            int position,
            boolean isArchived,
            List<TaskOutput> tasks
    ) {
    }

    record TaskOutput(
            UUID id,
            UUID taskGroupId,
            UUID creatorId,
            UUID assigneeId,
            String title,
            String description,
            String priority,
            int position,
            LocalDateTime dueDate,
            boolean isArchived,
            LocalDateTime createdAt,
            List<SubtaskOutput> subtasks
    ) {
    }

    record SubtaskOutput(
            UUID id,
            UUID taskId,
            String description,
            int position,
            boolean completed,
            OffsetDateTime createdAt
    ) {
    }

}
