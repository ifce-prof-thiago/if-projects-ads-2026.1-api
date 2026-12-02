package br.edu.ifce.mn.ads.ifproject.boards.domain.usecases.commands.update;

import br.edu.ifce.mn.ads.ifproject.boards.domain.exceptions.BoardNotFoundException;
import br.edu.ifce.mn.ads.ifproject.boards.domain.infra.repositories.IBoardRepository;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class UpdateBoardColor implements IUpdateBoardColor {

    private final IBoardRepository repository;

    public UpdateBoardColor(IBoardRepository repository) {
        this.repository = repository;
    }

    @Override
    public UpdateBoardColorOutput execute(UUID id, UpdateBoardColorInput input) {
        if (!repository.exists(id)) {
            throw new BoardNotFoundException();
        }

        return new UpdateBoardColorOutput(repository.updateColor(id, input.colorHex()));
    }
}
