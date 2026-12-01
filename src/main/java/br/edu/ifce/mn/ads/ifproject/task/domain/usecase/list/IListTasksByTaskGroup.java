package br.edu.ifce.mn.ads.ifproject.task.domain.usecase.list;

import br.edu.ifce.mn.ads.ifproject.task.domain.usecase.update.TaskResponse;

import java.util.List;
import java.util.UUID;

public interface IListTasksByTaskGroup {
    List<TaskResponse> execute(UUID taskGroupId, boolean archived);
}
