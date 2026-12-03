package br.edu.ifce.mn.ads.ifproject.task.domain.usecase.create;

import br.edu.ifce.mn.ads.ifproject.task.domain.model.Task;

import java.util.UUID;

public interface ICreateTask {
    Task execute(CreateTaskRequest request, UUID creatorId);
}
