package br.edu.ifce.mn.ads.ifproject.task.domain.usecase.create;

import br.edu.ifce.mn.ads.ifproject.task.domain.model.Task;
import br.edu.ifce.mn.ads.ifproject.task.infra.repositories.ITaskRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class CreateTask implements ICreateTask {

    private final ITaskRepository taskRepository;

    public CreateTask(ITaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public Task execute(CreateTaskRequest request, UUID creatorId) {
        var task = new Task();
        task.setId(UUID.randomUUID());
        task.setTaskGroupId(request.taskGroupId());
        task.setCreatorId(creatorId);
        task.setAssigneeId(request.assigneeId());
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setPriority(request.priority() == null ? "MEDIUM" : request.priority());
        task.setPosition(request.position() == null ? nextPosition(request.taskGroupId()) : request.position());
        task.setDueDate(request.dueDate());
        task.setIsArchived(false);
        task.setCreatedAt(LocalDateTime.now());

        Task savedTask = taskRepository.save(task);

        savedTask.markAsNotNew();

        return savedTask;
    }

    private int nextPosition(UUID taskGroupId) {
        return taskRepository.findByTaskGroupId(taskGroupId).stream()
                .map(Task::getPosition)
                .filter(position -> position != null)
                .max(Integer::compareTo)
                .orElse(-1) + 1;
    }
}
