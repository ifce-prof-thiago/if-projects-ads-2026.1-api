package br.edu.ifce.mn.ads.ifproject.boards.domain.usecases.commands.archive;

import br.edu.ifce.mn.ads.ifproject.boards.domain.exceptions.BoardNotFoundException;
import br.edu.ifce.mn.ads.ifproject.boards.domain.infra.repositories.IBoardRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
public class ArchiveBoard implements IArchiveBoard {

    private final IBoardRepository boardRepository;

    public ArchiveBoard(IBoardRepository boardRepository) {
        this.boardRepository = boardRepository;
    }

    @Override
    @Transactional
    public ArchiveBoardOutput execute(UUID id) {
        if (!boardRepository.exists(id)) {
            throw new BoardNotFoundException();
        }
        return boardRepository.archive(id);
    }
}
