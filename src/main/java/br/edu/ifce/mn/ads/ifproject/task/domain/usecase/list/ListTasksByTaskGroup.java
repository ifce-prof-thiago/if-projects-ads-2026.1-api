package br.edu.ifce.mn.ads.ifproject.task.domain.usecase.list;

import br.edu.ifce.mn.ads.ifproject.task.domain.model.Task;
import br.edu.ifce.mn.ads.ifproject.task.domain.usecase.update.TaskResponse;
import br.edu.ifce.mn.ads.ifproject.task.infra.repositories.ITaskRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class ListTasksByTaskGroup implements IListTasksByTaskGroup {

    private final ITaskRepository taskRepository;

    public ListTasksByTaskGroup(ITaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public List<TaskResponse> execute(UUID taskGroupId, boolean archived) {
        return taskRepository.findByTaskGroupId(taskGroupId).stream()
                .filter(task -> Boolean.TRUE.equals(task.getIsArchived()) == archived)
                .sorted(Comparator.comparing(Task::getPosition, Comparator.nullsLast(Integer::compareTo)))
                .map(TaskResponse::new)
                .toList();
    }
}
