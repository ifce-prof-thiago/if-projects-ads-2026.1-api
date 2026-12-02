package br.edu.ifce.mn.ads.ifproject.users.domain.usecases.commands.create;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public interface ICreateUser {

    record CreateUserInput(
            @NotBlank @Size(max = 50) String username,
            @NotBlank @Email @Size(max = 100) String email,
            @NotBlank @Size(min = 6, max = 72) String password
    ) {
    }

    record CreateUserOutput(
            UUID id,
            String username,
            String email
    ) {
    }

    CreateUserOutput execute(CreateUserInput input);
}