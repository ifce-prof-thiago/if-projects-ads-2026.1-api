package br.edu.ifce.mn.ads.ifproject.users.infra.repositories;

import br.edu.ifce.mn.ads.ifproject.users.domain.usecases.commands.update.IUpdateUser;
import br.edu.ifce.mn.ads.ifproject.users.domain.usecases.queries.find_user.IFindUser;

import java.util.Optional;
import java.util.UUID;

public interface IUserRepository {

    UUID createUser(String username, String email, String passwordHash);

    boolean updateUser(UUID id, IUpdateUser.UpdateUserInput input);

    Optional<String> findPasswordHash(UUID id);

    boolean updatePasswordHash(UUID id, String passwordHash);

    boolean activate(UUID id);

    Optional<IFindUser.UserOutput> findUserOutputById(UUID id);

    Optional<IFindUser.UserOutput> findUserOutputByEmail(String email);

    Optional<IFindUser.UserOutput> findUserOutputByUsername(String username);
}