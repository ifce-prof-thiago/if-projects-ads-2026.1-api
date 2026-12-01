package br.edu.ifce.mn.ads.ifproject.task_groups.domain.usecases.findByBoard;

import br.edu.ifce.mn.ads.ifproject.task_groups.infra.repositories.ITaskGroupRepository;
import org.springframework.stereotype.Component;

@Component
public class FindTaskGroupsByBoard implements IFindTaskGroupsByBoard {

    private final ITaskGroupRepository repository;

    public FindTaskGroupsByBoard(ITaskGroupRepository repository) {
        this.repository = repository;
    }

    @Override
    public FindTaskGroupsByBoardOutput execute(FindTaskGroupsByBoardInput input) {
        return new FindTaskGroupsByBoardOutput(repository.findByBoardId(input.boardId(), input.archived()));
    }
}
