package br.edu.ifce.mn.ads.ifproject.tasks.application.services;

import br.edu.ifce.mn.ads.ifproject._commons.UserLogged;
import br.edu.ifce.mn.ads.ifproject._commons.exceptions.BadRequestException;
import br.edu.ifce.mn.ads.ifproject._commons.exceptions.NotFoundException;
import br.edu.ifce.mn.ads.ifproject.tasks.application.dto.CalendarTaskResponse;
import br.edu.ifce.mn.ads.ifproject.tasks.application.dto.DashboardStatsResponse;
import br.edu.ifce.mn.ads.ifproject.tasks.application.dto.TaskRequest;
import br.edu.ifce.mn.ads.ifproject.tasks.application.dto.WeeklyActivitiesResponse;
import br.edu.ifce.mn.ads.ifproject.tasks.application.dto.WeeklyActivityDetailsResponse;
import br.edu.ifce.mn.ads.ifproject.tasks.application.dto.WeeklyActivityTaskResponse;
import br.edu.ifce.mn.ads.ifproject.tasks.application.dto.WeeklyActivityResponse;
import br.edu.ifce.mn.ads.ifproject.tasks.domain.model.Task;
import br.edu.ifce.mn.ads.ifproject.users.infra.repositories.IUserRepository;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class TaskService {

    private static final String TASK_SELECT = """
            SELECT t.id, b.project_id AS project_id, t.task_group_id, tg.board_id,
                   t.title, t.description, t.tag, tg.name AS status, t.priority,
                   t.position, t.due_date, u.email AS assignee_email, t.is_archived,
                   COALESCE(assigned.assignee_emails,
                       CASE WHEN u.email IS NULL THEN ARRAY[]::text[]
                            ELSE ARRAY[u.email::text] END) AS assignee_emails,
                   t.created_at, COALESCE(st.total, 0) AS subtask_count,
                   COALESCE(st.completed, 0) AS completed_subtask_count
            FROM tasks t
            JOIN task_groups tg ON tg.id = t.task_group_id
            JOIN boards b ON b.id = tg.board_id
            LEFT JOIN users u ON u.id = t.assignee_id
            LEFT JOIN (
                SELECT ta.task_id, array_agg(u.email::text ORDER BY ta.position, ta.user_id) AS assignee_emails
                FROM task_assignees ta
                JOIN users u ON u.id = ta.user_id
                GROUP BY ta.task_id
            ) assigned ON assigned.task_id = t.id
            LEFT JOIN (
                SELECT task_id, COUNT(*) AS total,
                       COUNT(*) FILTER (WHERE is_completed = true) AS completed
                FROM subtasks
                GROUP BY task_id
            ) st ON st.task_id = t.id
            """;

    private final JdbcClient db;
    private final IUserRepository userRepository;

    public TaskService(JdbcClient db, IUserRepository userRepository) {
        this.db = db;
        this.userRepository = userRepository;
    }

    @Transactional
    public Task create(TaskRequest request) {
        validateRequest(request);
        final var taskGroupId = findTaskGroup(
                request.projectId(), request.boardId(), request.taskGroupId(), request.status(), null);
        final var assignees = resolveAssignees(request);
        final var primaryAssignee = assignees.isEmpty() ? null : assignees.get(0);
        final var id = db.sql("""
                        INSERT INTO tasks
                            (task_group_id, project_id, creator_id, assignee_id, assignee_email,
                             title, description, tag, status, priority, position, due_date, completed_at)
                        SELECT :taskGroupId, :projectId, :creatorId, :assigneeId, :assigneeEmail,
                               :title, :description, :tag, tg.name, :priority, :position, :dueDate,
                               CASE WHEN lower(tg.name) LIKE '%conclu%' THEN CURRENT_TIMESTAMP ELSE NULL END
                        FROM task_groups tg
                        WHERE tg.id = :taskGroupId
                        RETURNING id
                        """)
                .param("taskGroupId", taskGroupId)
                .param("projectId", request.projectId())
                .param("creatorId", UserLogged.id())
                .param("assigneeId", primaryAssignee == null ? null : primaryAssignee.id())
                .param("assigneeEmail", primaryAssignee == null ? null : primaryAssignee.email())
                .param("title", request.title().trim())
                .param("description", request.description())
                .param("tag", normalizeTag(request.tag()))
                .param("priority", normalizePriority(request.priority()))
                .param("position", request.position() == null ? 0 : request.position())
                .param("dueDate", request.dueDate())
                .query(UUID.class)
                .single();
        replaceAssignees(id, assignees);
        return findTask(id);
    }

    public List<Task> findByProject(UUID projectId) {
        return db.sql(TASK_SELECT + """
                        WHERE b.project_id = :projectId
                        ORDER BY tg.position, t.position, t.created_at
                        """)
                .param("projectId", projectId)
                .query(this::mapTask)
                .list();
    }

    @Transactional
    public Task update(UUID id, TaskRequest request) {
        validateRequest(request);
        final var currentTask = findTask(id);
        final var projectId = request.projectId() == null
                ? currentTask.getProjectId()
                : request.projectId();
        final var taskGroupId = findTaskGroup(
                projectId,
                request.boardId(),
                request.taskGroupId(),
                request.status(),
                currentTask.getTaskGroupId());
        final var assignees = resolveAssignees(request);
        final var primaryAssignee = assignees.isEmpty() ? null : assignees.get(0);
        final var updated = db.sql("""
                        UPDATE tasks
                        SET task_group_id = :taskGroupId,
                            project_id = :projectId,
                            assignee_id = :assigneeId,
                            assignee_email = :assigneeEmail,
                            title = :title,
                            description = :description,
                            tag = :tag,
                            status = (SELECT name FROM task_groups WHERE id = :taskGroupId),
                            priority = :priority,
                            position = :position,
                            due_date = :dueDate,
                            completed_at = CASE
                                WHEN lower((SELECT name FROM task_groups WHERE id = :taskGroupId))
                                     LIKE '%conclu%' THEN COALESCE(completed_at, CURRENT_TIMESTAMP)
                                ELSE NULL
                            END
                        WHERE id = :id
                        """)
                .param("taskGroupId", taskGroupId)
                .param("projectId", projectId)
                .param("assigneeId", primaryAssignee == null ? null : primaryAssignee.id())
                .param("assigneeEmail", primaryAssignee == null ? null : primaryAssignee.email())
                .param("title", request.title().trim())
                .param("description", request.description())
                .param("tag", normalizeTag(request.tag()))
                .param("priority", normalizePriority(request.priority()))
                .param("position", request.position() == null ? 0 : request.position())
                .param("dueDate", request.dueDate())
                .param("id", id)
                .update();
        if (updated != 1) {
            throw new NotFoundException("Tarefa não encontrada: " + id);
        }
        replaceAssignees(id, assignees);
        return findTask(id);
    }

    public void delete(UUID id) {
        if (db.sql("DELETE FROM tasks WHERE id = :id")
                .param("id", id)
                .update() != 1) {
            throw new NotFoundException("Tarefa não encontrada: " + id);
        }
    }

    public void archive(UUID id) {
        setArchived(id, true);
    }

    public void activate(UUID id) {
        setArchived(id, false);
    }

    public void move(UUID id, UUID taskGroupId, String status) {
        final var task = findTask(id);
        final var targetGroupId = findTaskGroup(
                task.getProjectId(), task.getBoardId(), taskGroupId, status, task.getTaskGroupId());
        if (db.sql("""
                        UPDATE tasks
                        SET task_group_id = :taskGroupId,
                            project_id = :projectId,
                            status = (SELECT name FROM task_groups WHERE id = :taskGroupId),
                            completed_at = CASE
                                WHEN lower((SELECT name FROM task_groups WHERE id = :taskGroupId))
                                     LIKE '%conclu%' THEN COALESCE(completed_at, CURRENT_TIMESTAMP)
                                ELSE NULL
                            END
                        WHERE id = :id
                        """)
                .param("taskGroupId", targetGroupId)
                .param("projectId", task.getProjectId())
                .param("id", id)
                .update() != 1) {
            throw new NotFoundException("Tarefa não encontrada: " + id);
        }
    }

    public List<WeeklyActivityResponse> getWeeklyActivity() {
        return getWeeklyActivities().stream()
                .map(activity -> new WeeklyActivityResponse(activity.name(), activity.created()))
                .toList();
    }

    public List<WeeklyActivitiesResponse> getWeeklyActivities() {
        final var startDate = LocalDate.now().minusDays(6);
        final var dailyCounts = new LinkedHashMap<LocalDate, int[]>();
        for (int day = 0; day < 7; day++) {
            dailyCounts.put(startDate.plusDays(day), new int[2]);
        }

        db.sql("""
                        SELECT created_at::date AS activity_date, COUNT(*) AS count
                        FROM tasks
                        WHERE created_at >= :startDate
                        GROUP BY created_at::date
                        """)
                .param("startDate", startDate.atStartOfDay())
                .query((resultSet, rowNumber) -> new Object[] {
                        resultSet.getObject("activity_date", LocalDate.class),
                        resultSet.getInt("count")
                })
                .list()
                .forEach(row -> {
                    final var counts = dailyCounts.get((LocalDate) row[0]);
                    if (counts != null) {
                        counts[0] = (Integer) row[1];
                    }
                });

        db.sql("""
                        SELECT completed_at::date AS activity_date, COUNT(*) AS count
                        FROM tasks
                        WHERE completed_at >= :startDate
                          AND completed_at < :endDate
                        GROUP BY completed_at::date
                        """)
                .param("startDate", startDate.atStartOfDay())
                .param("endDate", LocalDate.now().plusDays(1).atStartOfDay())
                .query((resultSet, rowNumber) -> new Object[] {
                        resultSet.getObject("activity_date", LocalDate.class),
                        resultSet.getInt("count")
                })
                .list()
                .forEach(row -> {
                    final var counts = dailyCounts.get((LocalDate) row[0]);
                    if (counts != null) {
                        counts[1] = (Integer) row[1];
                    }
                });

        final var formatter = DateTimeFormatter.ofPattern("EEE", Locale.forLanguageTag("pt-BR"));
        return dailyCounts.entrySet().stream()
                .map(entry -> new WeeklyActivitiesResponse(
                        entry.getKey(),
                        entry.getKey().format(formatter),
                        entry.getValue()[0],
                        entry.getValue()[1]))
                .toList();
    }

    public WeeklyActivityDetailsResponse getWeeklyActivityDetails(LocalDate date) {
        final var startDate = date.atStartOfDay();
        final var endDate = date.plusDays(1).atStartOfDay();
        final var created = db.sql("""
                        SELECT t.id, t.title, COALESCE(b.project_id, t.project_id) AS project_id,
                               p.name AS project_name, t.created_at AS occurred_at
                        FROM tasks t
                        LEFT JOIN task_groups tg ON tg.id = t.task_group_id
                        LEFT JOIN boards b ON b.id = tg.board_id
                        JOIN projects p ON p.id = COALESCE(b.project_id, t.project_id)
                        WHERE t.created_at >= :startDate AND t.created_at < :endDate
                        ORDER BY t.created_at DESC, t.title
                        """)
                .param("startDate", startDate)
                .param("endDate", endDate)
                .query(this::mapWeeklyActivityTask)
                .list();
        final var completed = db.sql("""
                        SELECT t.id, t.title, COALESCE(b.project_id, t.project_id) AS project_id,
                               p.name AS project_name, t.completed_at AS occurred_at
                        FROM tasks t
                        LEFT JOIN task_groups tg ON tg.id = t.task_group_id
                        LEFT JOIN boards b ON b.id = tg.board_id
                        JOIN projects p ON p.id = COALESCE(b.project_id, t.project_id)
                        WHERE t.completed_at >= :startDate AND t.completed_at < :endDate
                        ORDER BY t.completed_at DESC, t.title
                        """)
                .param("startDate", startDate)
                .param("endDate", endDate)
                .query(this::mapWeeklyActivityTask)
                .list();
        return new WeeklyActivityDetailsResponse(date, created, completed);
    }

    public List<CalendarTaskResponse> getCalendarTasks() {
        return db.sql("""
                        SELECT t.id, b.project_id, p.name AS project_name,
                               t.title, tg.name AS status, t.due_date
                        FROM tasks t
                        JOIN task_groups tg ON tg.id = t.task_group_id
                        JOIN boards b ON b.id = tg.board_id
                        JOIN projects p ON p.id = b.project_id
                        WHERE t.due_date IS NOT NULL AND t.is_archived = false
                          AND b.is_archived = false
                          AND p.archived_at IS NULL
                        ORDER BY t.due_date, t.title
                        """)
                .query((resultSet, rowNumber) -> {
                    final var dueDate = resultSet.getTimestamp("due_date");
                    return new CalendarTaskResponse(
                            resultSet.getObject("id", UUID.class),
                            resultSet.getObject("project_id", UUID.class),
                            resultSet.getString("project_name"),
                            resultSet.getString("title"),
                            resultSet.getString("status"),
                            dueDate == null ? null : dueDate.toLocalDateTime());
                })
                .list();
    }

    public DashboardStatsResponse getDashboardStats() {
        final var counts = db.sql("""
                        SELECT
                            COUNT(*) FILTER (
                                WHERE lower(tg.name) LIKE '%andamento%'
                            ) AS in_progress,
                            COUNT(*) FILTER (
                                WHERE lower(tg.name) LIKE '%conclu%'
                            ) AS completed
                        FROM tasks t
                        JOIN task_groups tg ON tg.id = t.task_group_id
                        WHERE t.is_archived = false
                        """)
                .query((resultSet, rowNumber) -> new long[] {
                        resultSet.getLong("in_progress"),
                        resultSet.getLong("completed")
                })
                .single();
        return new DashboardStatsResponse(getWeeklyActivity(), counts[0], counts[1]);
    }

    private void setArchived(UUID id, boolean archived) {
        if (db.sql("UPDATE tasks SET is_archived = :archived WHERE id = :id")
                .param("archived", archived)
                .param("id", id)
                .update() != 1) {
            throw new NotFoundException("Tarefa não encontrada: " + id);
        }
    }

    private UUID findTaskGroup(
            UUID projectId,
            UUID boardId,
            UUID requestedTaskGroupId,
            String status,
            UUID fallbackTaskGroupId
    ) {
        if (projectId == null) {
            throw new BadRequestException("projectId é obrigatório");
        }
        if (requestedTaskGroupId != null) {
            var sql = """
                            SELECT tg.id
                            FROM task_groups tg
                            JOIN boards b ON b.id = tg.board_id
                            WHERE tg.id = :taskGroupId
                              AND b.project_id = :projectId
                              AND tg.is_archived = false
                              AND b.is_archived = false
                            """;
            if (boardId != null) {
                sql += " AND b.id = :boardId";
            }
            var query = db.sql(sql)
                    .param("taskGroupId", requestedTaskGroupId)
                    .param("projectId", projectId);
            if (boardId != null) {
                query = query.param("boardId", boardId);
            }
            return query.query(UUID.class)
                    .optional()
                    .orElseThrow(() -> new BadRequestException(
                            "A coluna informada não pertence ao quadro do projeto"));
        }

        var sql = """
                SELECT tg.id
                FROM task_groups tg
                JOIN boards b ON b.id = tg.board_id
                WHERE b.project_id = :projectId
                  AND tg.is_archived = false
                  AND b.is_archived = false
                """;
        if (boardId != null) {
            sql += " AND b.id = :boardId";
        }
        if (status != null && !status.isBlank()) {
            sql += " AND lower(tg.name) = lower(:status)";
        } else if (fallbackTaskGroupId != null) {
            sql += " AND tg.id = :fallbackTaskGroupId";
        }
        sql += " ORDER BY tg.position LIMIT 1";

        var query = db.sql(sql).param("projectId", projectId);
        if (boardId != null) {
            query = query.param("boardId", boardId);
        }
        if (status != null && !status.isBlank()) {
            query = query.param("status", status.trim());
        } else if (fallbackTaskGroupId != null) {
            query = query.param("fallbackTaskGroupId", fallbackTaskGroupId);
        }
        return query.query(UUID.class)
                .optional()
                .orElseThrow(() -> new NotFoundException(
                        status == null || status.isBlank()
                                ? "Nenhuma coluna ativa encontrada para o projeto: " + projectId
                                : "Coluna não encontrada no projeto: " + status));
    }

    private List<Assignee> resolveAssignees(TaskRequest request) {
        final var emails = request.assigneeEmails() == null
                ? request.assigneeEmail() == null ? List.<String>of() : List.of(request.assigneeEmail())
                : request.assigneeEmails();
        final var assignees = new LinkedHashMap<String, Assignee>();
        for (var emailInput : emails) {
            if (emailInput == null || emailInput.isBlank()) {
                continue;
            }
            final var email = emailInput.trim();
            final var user = userRepository.findUserOutputByEmail(email)
                    .orElseThrow(() -> new BadRequestException("Usuário não encontrado: " + email));
            assignees.putIfAbsent(
                    user.email().toLowerCase(Locale.ROOT),
                    new Assignee(user.id(), user.email()));
        }
        return List.copyOf(assignees.values());
    }

    private void replaceAssignees(UUID taskId, List<Assignee> assignees) {
        db.sql("DELETE FROM task_assignees WHERE task_id = :taskId")
                .param("taskId", taskId)
                .update();
        for (int position = 0; position < assignees.size(); position++) {
            final var assignee = assignees.get(position);
            db.sql("""
                            INSERT INTO task_assignees (task_id, user_id, position)
                            VALUES (:taskId, :userId, :position)
                            """)
                    .param("taskId", taskId)
                    .param("userId", assignee.id())
                    .param("position", position)
                    .update();
        }
    }

    private Task findTask(UUID id) {
        return db.sql(TASK_SELECT + " WHERE t.id = :id")
                .param("id", id)
                .query(this::mapTask)
                .optional()
                .orElseThrow(() -> new NotFoundException("Tarefa não encontrada: " + id));
    }

    private Task mapTask(ResultSet resultSet, int rowNumber) throws SQLException {
        final var task = new Task();
        task.setId(resultSet.getObject("id", UUID.class));
        task.setProjectId(resultSet.getObject("project_id", UUID.class));
        task.setTaskGroupId(resultSet.getObject("task_group_id", UUID.class));
        task.setBoardId(resultSet.getObject("board_id", UUID.class));
        task.setTitle(resultSet.getString("title"));
        task.setDescription(resultSet.getString("description"));
        task.setTag(resultSet.getString("tag"));
        task.setStatus(resultSet.getString("status"));
        task.setPriority(resultSet.getString("priority"));
        task.setPosition(resultSet.getInt("position"));
        final var dueDate = resultSet.getTimestamp("due_date");
        task.setDueDate(dueDate == null ? null : dueDate.toLocalDateTime());
        final var assigneeArray = resultSet.getArray("assignee_emails");
        final var assigneeEmails = assigneeArray == null
                ? List.<String>of()
                : List.of((String[]) assigneeArray.getArray());
        task.setAssigneeEmails(assigneeEmails);
        task.setAssigneeEmail(assigneeEmails.isEmpty()
                ? resultSet.getString("assignee_email")
                : assigneeEmails.get(0));
        task.setIsArchived(resultSet.getBoolean("is_archived"));
        final var createdAt = resultSet.getTimestamp("created_at");
        task.setCreatedAt(createdAt == null ? null : createdAt.toLocalDateTime());
        task.setSubtaskCount(resultSet.getInt("subtask_count"));
        task.setCompletedSubtaskCount(resultSet.getInt("completed_subtask_count"));
        return task;
    }

    private WeeklyActivityTaskResponse mapWeeklyActivityTask(ResultSet resultSet, int rowNumber)
            throws SQLException {
        final var occurredAt = resultSet.getTimestamp("occurred_at");
        return new WeeklyActivityTaskResponse(
                resultSet.getObject("id", UUID.class),
                resultSet.getString("title"),
                resultSet.getObject("project_id", UUID.class),
                resultSet.getString("project_name"),
                occurredAt == null ? null : occurredAt.toLocalDateTime());
    }

    private void validateRequest(TaskRequest request) {
        if (request == null || request.title() == null || request.title().isBlank()) {
            throw new BadRequestException("O título da tarefa é obrigatório");
        }
        if (request.title().length() > 200) {
            throw new BadRequestException("O título da tarefa deve ter no máximo 200 caracteres");
        }
    }

    private String normalizePriority(String priority) {
        final var value = priority == null || priority.isBlank()
                ? "MEDIUM"
                : priority.trim().toUpperCase(Locale.ROOT);
        if (!List.of("LOW", "MEDIUM", "HIGH").contains(value)) {
            throw new BadRequestException("Prioridade inválida: " + priority);
        }
        return value;
    }

    private String normalizeTag(String tag) {
        final var value = tag == null || tag.isBlank() ? "GERAL" : tag.trim();
        if (value.length() > 50) {
            throw new BadRequestException("A tag deve ter no máximo 50 caracteres");
        }
        return value;
    }

    private record Assignee(UUID id, String email) {}
}
