package br.edu.ifce.mn.ads.ifproject.task.domain.usecase.moveGroup;

import br.edu.ifce.mn.ads.ifproject.task.domain.exceptions.TaskNotFoundException;
import br.edu.ifce.mn.ads.ifproject.task.domain.model.Task;
import br.edu.ifce.mn.ads.ifproject.task.domain.usecase.update.TaskResponse;
import br.edu.ifce.mn.ads.ifproject.task.infra.repositories.ITaskRepository;
import br.edu.ifce.mn.ads.ifproject.task_groups.domain.exceptions.ColumnNotFoundException;
import br.edu.ifce.mn.ads.ifproject.task_groups.infra.repositories.ITaskGroupRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class MoveTaskToTaskGroup implements IMoveTaskToTaskGroup {

    private final ITaskRepository taskRepository;
    private final ITaskGroupRepository taskGroupRepository;

    public MoveTaskToTaskGroup(ITaskRepository taskRepository, ITaskGroupRepository taskGroupRepository) {
        this.taskRepository = taskRepository;
        this.taskGroupRepository = taskGroupRepository;
    }

    @Override
    @Transactional
    public TaskResponse execute(UUID id, MoveTaskToTaskGroupInput input) {
        Task task = taskRepository.findById(id).orElseThrow(TaskNotFoundException::new);
        UUID sourceTaskGroupId = task.getTaskGroupId();
        UUID targetTaskGroupId = input.taskGroupId();

        if (!taskGroupRepository.exists(targetTaskGroupId)) {
            throw new ColumnNotFoundException();
        }
        if (sourceTaskGroupId.equals(targetTaskGroupId)) {
            return new TaskResponse(task);
        }

        List<Task> sourceTasks = orderedTasks(sourceTaskGroupId);
        sourceTasks.removeIf(sourceTask -> sourceTask.getId().equals(task.getId()));
        normalizePositions(sourceTasks);

        List<Task> targetTasks = orderedTasks(targetTaskGroupId);
        task.setTaskGroupId(targetTaskGroupId);
        targetTasks.add(task);
        normalizePositions(targetTasks);

        taskRepository.saveAll(sourceTasks);
        taskRepository.saveAll(targetTasks);
        return new TaskResponse(task);
    }

    private List<Task> orderedTasks(UUID taskGroupId) {
        return new ArrayList<>(taskRepository.findByTaskGroupId(taskGroupId).stream()
                .sorted(Comparator.comparing(Task::getPosition, Comparator.nullsLast(Integer::compareTo)))
                .toList());
    }

    private void normalizePositions(List<Task> tasks) {
        for (int position = 0; position < tasks.size(); position++) {
            Task task = tasks.get(position);
            task.setPosition(position);
            task.markAsNotNew();
        }
    }
}
