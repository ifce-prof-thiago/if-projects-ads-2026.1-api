package br.edu.ifce.mn.ads.ifproject.task_groups.domain.usecases.restore;

import java.util.UUID;

public interface IRestoreTaskGroup {
    RestoreTaskGroupOutput execute(UUID id);

    record RestoreTaskGroupOutput(UUID id) {
    }
}
