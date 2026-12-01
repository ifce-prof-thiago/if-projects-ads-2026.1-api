package br.edu.ifce.mn.ads.ifproject.task.domain.usecase.move;

import br.edu.ifce.mn.ads.ifproject.task.domain.exceptions.TaskNotFoundException;
import br.edu.ifce.mn.ads.ifproject.task.domain.model.Task;
import br.edu.ifce.mn.ads.ifproject.task.domain.usecase.update.TaskResponse;
import br.edu.ifce.mn.ads.ifproject.task.infra.repositories.ITaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class MoveTask implements IMoveTask {

    private final ITaskRepository taskRepository;

    public MoveTask(ITaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    @Transactional
    public TaskResponse execute(UUID id, MoveTaskInput input) {
        Task task = taskRepository.findById(id).orElseThrow(TaskNotFoundException::new);
        List<Task> orderedTasks = new ArrayList<>(taskRepository.findByTaskGroupId(task.getTaskGroupId()).stream()
                .sorted(Comparator.comparing(Task::getPosition, Comparator.nullsLast(Integer::compareTo)))
                .toList());

        orderedTasks.removeIf(existingTask -> existingTask.getId().equals(task.getId()));
        int newPosition = Math.min(input.newPosition(), orderedTasks.size());
        orderedTasks.add(newPosition, task);

        for (int position = 0; position < orderedTasks.size(); position++) {
            Task current = orderedTasks.get(position);
            current.setPosition(position);
            current.markAsNotNew();
        }

        taskRepository.saveAll(orderedTasks);
        return new TaskResponse(task);
    }
}
