package br.edu.ifce.mn.ads.ifproject.boards.domain.usecases.commands.update;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.validation.annotation.Validated;

import java.util.UUID;

@Validated
public interface IUpdateBoardColor {

    UpdateBoardColorOutput execute(UUID id, @Valid UpdateBoardColorInput input);

    record UpdateBoardColorInput(
            @NotBlank(message = "A cor do quadro é obrigatória")
            @Pattern(regexp = "#[0-9A-Fa-f]{6}", message = "A cor deve estar no formato hexadecimal #RRGGBB")
            String colorHex
    ) {}

    record UpdateBoardColorOutput(UUID id) {}
}
