package br.edu.ifce.mn.ads.ifproject.projects.infra.repositories.sql;

import br.edu.ifce.mn.ads.ifproject.projects.domain.usecases.commands.create_project.ICreateProject;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class CreateProjectSQL {

    private final static String SQL = """
            INSERT INTO projects(name, owner_id) VALUES (?, ?)
            RETURNING id
            """;

    private final JdbcClient jdbcClient;

    public CreateProjectSQL(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;

    }

    public UUID execute(UUID ownerId, ICreateProject.CreateProjectInput input) {
        final var projectId = jdbcClient.sql(SQL)
                .param(input.name())
                .param(ownerId)
                .query(UUID.class)
                .single();

        final var boardId = jdbcClient.sql("""
                        INSERT INTO boards (name, project_id)
                        VALUES ('Quadro principal', :projectId)
                        RETURNING id
                        """)
                .param("projectId", projectId)
                .query(UUID.class)
                .single();

        jdbcClient.sql("""
                        INSERT INTO task_groups (name, position, board_id)
                        VALUES ('A Fazer', 0, :boardId),
                               ('Em Andamento', 1, :boardId),
                               ('Concluída', 2, :boardId)
                        """)
                .param("boardId", boardId)
                .update();

        return projectId;
    }
}
