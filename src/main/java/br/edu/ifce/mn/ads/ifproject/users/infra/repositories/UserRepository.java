package br.edu.ifce.mn.ads.ifproject.users.infra.repositories;

import br.edu.ifce.mn.ads.ifproject.users.domain.usecases.commands.update.IUpdateUser;
import br.edu.ifce.mn.ads.ifproject.users.domain.usecases.queries.find_user.IFindUser;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class UserRepository implements IUserRepository {

    private final JdbcClient db;

    public UserRepository(JdbcClient db) {
        this.db = db;
    }

    @Override
    public UUID createUser(String username, String email, String passwordHash) {
        return db.sql("""
                        INSERT INTO users (username, email, password_hash)
                        VALUES (:username, :email, :passwordHash)
                        RETURNING id
                        """)
                .param("username", username)
                .param("email", email)
                .param("passwordHash", passwordHash)
                .query(UUID.class)
                .single();
    }

    @Override
    public boolean updateUser(UUID id, IUpdateUser.UpdateUserInput input) {
        return db.sql("""
                        UPDATE users
                        SET username = :username, email = :email
                        WHERE id = :id
                        """)
                .param("username", input.username())
                .param("email", input.email())
                .param("id", id)
                .update() == 1;
    }

    @Override
    public Optional<String> findPasswordHash(UUID id) {
        return db.sql("SELECT password_hash FROM users WHERE id = :id")
                .param("id", id)
                .query(String.class)
                .optional();
    }

    @Override
    public boolean updatePasswordHash(UUID id, String passwordHash) {
        return db.sql("UPDATE users SET password_hash = :passwordHash WHERE id = :id")
                .param("passwordHash", passwordHash)
                .param("id", id)
                .update() == 1;
    }

    @Override
    public boolean activate(UUID id) {
        return db.sql("UPDATE users SET is_active = true WHERE id = :id")
                .param("id", id)
                .update() == 1;
    }

    @Override
    public Optional<IFindUser.UserOutput> findUserOutputById(UUID id) {
        return db.sql("""
                        SELECT id, username, email
                        FROM users
                        WHERE id = :id
                        """)
                .param("id", id)
                .query(this::mapUser)
                .optional();
    }

    @Override
    public Optional<IFindUser.UserOutput> findUserOutputByEmail(String email) {
        return db.sql("""
                        SELECT id, username, email
                        FROM users
                        WHERE lower(email) = lower(:email)
                        """)
                .param("email", email)
                .query(this::mapUser)
                .optional();
    }

    @Override
    public Optional<IFindUser.UserOutput> findUserOutputByUsername(String username) {
        return db.sql("""
                        SELECT id, username, email
                        FROM users
                        WHERE lower(username) = lower(:username)
                        """)
                .param("username", username)
                .query(this::mapUser)
                .optional();
    }

    private IFindUser.UserOutput mapUser(java.sql.ResultSet resultSet, int rowNumber)
            throws java.sql.SQLException {
        return new IFindUser.UserOutput(
                resultSet.getObject("id", UUID.class),
                resultSet.getString("username"),
                resultSet.getString("email")
        );
    }
}
