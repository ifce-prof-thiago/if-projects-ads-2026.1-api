package br.edu.ifce.mn.ads.ifproject.users.domain.usecases.commands.update_password;

import br.edu.ifce.mn.ads.ifproject._commons.exceptions.BadRequestException;
import br.edu.ifce.mn.ads.ifproject._commons.exceptions.NotFoundException;
import br.edu.ifce.mn.ads.ifproject.users.infra.repositories.IUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

@Component
public class UpdateUserPassword implements IUpdateUserPassword {

    private final IUserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UpdateUserPassword(IUserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UpdateUserPasswordOutput execute(UUID id, UpdateUserPasswordInput input) {
        final var currentHash = repository.findPasswordHash(id)
                .orElseThrow(() -> new NotFoundException("User not found: " + id));

        if (!oldPasswordMatches(id, currentHash, input.oldPassword())) {
            throw new BadRequestException("Senha atual incorreta");
        }
        if (!repository.updatePasswordHash(id, passwordEncoder.encode(input.newPassword()))) {
            throw new NotFoundException("User not found: " + id);
        }
        return new UpdateUserPasswordOutput(id);
    }

    // Usuários antigos têm hash md5; os novos, BCrypt ("$2a$...").
    private boolean oldPasswordMatches(UUID id, String currentHash, String oldPassword) {
        if (oldPassword == null) {
            return false;
        }
        if (currentHash.startsWith("$2")) {
            return passwordEncoder.matches(oldPassword, currentHash);
        }
        return md5(oldPassword).equalsIgnoreCase(currentHash);
    }

    private String md5(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("MD5")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder hash = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                hash.append(String.format("%02x", b & 0xff));
            }
            return hash.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("MD5 algorithm is unavailable", e);
        }
    }

}
