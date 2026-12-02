package br.edu.ifce.mn.ads.ifproject.users.domain.usecases.commands.update;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import org.springframework.validation.annotation.Validated;

import java.util.UUID;

@Validated
public interface IUpdateUser {

    UpdateUserOutput execute(UUID id, @Valid UpdateUserInput input);

    record UpdateUserInput(
            String username,
            @Email String email
    ) {
    }

    record UpdateUserOutput(
            UUID id
    ) {
    }
}
