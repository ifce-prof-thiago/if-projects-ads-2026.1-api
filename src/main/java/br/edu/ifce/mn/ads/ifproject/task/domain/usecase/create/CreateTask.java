package br.edu.ifce.mn.ads.ifproject.task.domain.usecase.create;

import br.edu.ifce.mn.ads.ifproject.task.domain.model.Task;
import br.edu.ifce.mn.ads.ifproject.task.infra.repositories.ITaskRepository;
import br.edu.ifce.mn.ads.ifproject._commons.UserLogged;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Service
public class CreateTask implements ICreateTask {

    private final ITaskRepository taskRepository;

    public CreateTask(ITaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public Task execute(CreateTaskInput input) {
        Task task = new Task();
        task.setId(UUID.randomUUID());
        task.setTaskGroupId(input.taskGroupId());
        task.setCreatorId(UserLogged.id());
        task.setAssigneeId(input.assigneeId());
        task.setTitle(input.title());
        task.setDescription(input.description());
        task.setPriority(input.priority());
        task.setPosition(input.position() != null ? input.position() : nextPosition(input.taskGroupId()));
        task.setDueDate(input.dueDate());
        task.setIsArchived(false);
        task.setCreatedAt(LocalDateTime.now());

        Task savedTask = taskRepository.save(task);

        savedTask.markAsNotNew();

        return savedTask;
    }

    private int nextPosition(UUID taskGroupId) {
        return taskRepository.findByTaskGroupId(taskGroupId).stream()
                .filter(existingTask -> !Boolean.TRUE.equals(existingTask.getIsArchived()))
                .map(Task::getPosition)
                .filter(Objects::nonNull)
                .max(Integer::compareTo)
                .orElse(-1) + 1;
    }
}
