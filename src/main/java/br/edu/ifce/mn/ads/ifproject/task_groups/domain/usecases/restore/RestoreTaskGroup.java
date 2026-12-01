package br.edu.ifce.mn.ads.ifproject.task_groups.domain.usecases.restore;

import br.edu.ifce.mn.ads.ifproject.task_groups.domain.exceptions.ColumnNotFoundException;
import br.edu.ifce.mn.ads.ifproject.task_groups.infra.repositories.ITaskGroupRepository;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class RestoreTaskGroup implements IRestoreTaskGroup {

    private final ITaskGroupRepository repository;

    public RestoreTaskGroup(ITaskGroupRepository repository) {
        this.repository = repository;
    }

    @Override
    public RestoreTaskGroupOutput execute(UUID id) {
        if (!repository.exists(id)) {
            throw new ColumnNotFoundException();
        }
        repository.restore(id);
        return new RestoreTaskGroupOutput(id);
    }
}
