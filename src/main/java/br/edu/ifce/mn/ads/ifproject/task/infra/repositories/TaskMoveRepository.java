package br.edu.ifce.mn.ads.ifproject.task.infra.repositories;

import br.edu.ifce.mn.ads.ifproject.task.domain.exceptions.TaskNotFoundException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public class TaskMoveRepository {

    private final JdbcClient db;

    public TaskMoveRepository(JdbcClient db) {
        this.db = db;
    }

    public MoveContext findContext(UUID taskId, UUID destinationGroupId) {
        return db.sql("""
                        SELECT t.task_group_id AS source_group_id,
                               t.position AS source_position,
                               tg.board_id AS source_board_id,
                               destination.board_id AS destination_board_id
                        FROM tasks t
                        JOIN task_groups tg ON tg.id = t.task_group_id
                        JOIN task_groups destination ON destination.id = ?
                        WHERE t.id = ?
                        """)
                .params(destinationGroupId, taskId)
                .query((rs, rowNum) -> new MoveContext(
                        rs.getObject("source_group_id", UUID.class),
                        rs.getInt("source_position"),
                        rs.getObject("source_board_id", UUID.class),
                        rs.getObject("destination_board_id", UUID.class)
                ))
                .optional()
                .orElseThrow(TaskNotFoundException::new);
    }

    public void closeGapInSource(UUID groupId, int position) {
        db.sql("UPDATE tasks SET position = position - 1 WHERE task_group_id = ? AND position > ?")
                .params(groupId, position)
                .update();
    }

    public void openGapInDestination(UUID groupId, int position) {
        db.sql("UPDATE tasks SET position = position + 1 WHERE task_group_id = ? AND position >= ?")
                .params(groupId, position)
                .update();
    }

    public void closeGapForMoveDown(UUID groupId, int oldPosition, int newPosition) {
        db.sql("""
                UPDATE tasks SET position = position - 1
                WHERE task_group_id = ? AND position > ? AND position <= ?
                """)
                .params(groupId, oldPosition, newPosition)
                .update();
    }

    public void openGapForMoveUp(UUID groupId, int oldPosition, int newPosition) {
        db.sql("""
                UPDATE tasks SET position = position + 1
                WHERE task_group_id = ? AND position >= ? AND position < ?
                """)
                .params(groupId, newPosition, oldPosition)
                .update();
    }

    public void updateTaskLocation(UUID taskId, UUID groupId, int position) {
        if (db.sql("UPDATE tasks SET task_group_id = ?, position = ? WHERE id = ?")
                .params(groupId, position, taskId)
                .update() == 0) {
            throw new TaskNotFoundException();
        }
    }

    public record MoveContext(
            UUID sourceGroupId,
            int sourcePosition,
            UUID sourceBoardId,
            UUID destinationBoardId
    ) {
    }
}
