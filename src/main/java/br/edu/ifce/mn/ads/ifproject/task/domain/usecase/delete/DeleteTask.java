package br.edu.ifce.mn.ads.ifproject.task.domain.usecase.delete;

import br.edu.ifce.mn.ads.ifproject.task.domain.exceptions.TaskNotFoundException;
import br.edu.ifce.mn.ads.ifproject.task.infra.repositories.ITaskRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class DeleteTask implements IDeleteTask {

    private final ITaskRepository taskRepository;

    public DeleteTask(ITaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public void execute(UUID id) {
        if (!taskRepository.existsById(id)) {
            throw new TaskNotFoundException();
        }

        taskRepository.deleteById(id);
    }
}
