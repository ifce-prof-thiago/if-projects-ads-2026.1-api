package br.edu.ifce.mn.ads.ifproject.task_groups.domain.usecases.findByBoard;

import java.util.List;
import java.util.UUID;

public interface IFindTaskGroupsByBoard {

    FindTaskGroupsByBoardOutput execute(FindTaskGroupsByBoardInput input);

    record FindTaskGroupsByBoardInput(UUID boardId, boolean archived) {
    }

    record FindTaskGroupsByBoardOutput(List<TaskGroupItem> taskGroups) {
    }

    record TaskGroupItem(
            UUID id,
            UUID boardId,
            String name,
            Long position,
            boolean isArchived
    ) {
    }
}
