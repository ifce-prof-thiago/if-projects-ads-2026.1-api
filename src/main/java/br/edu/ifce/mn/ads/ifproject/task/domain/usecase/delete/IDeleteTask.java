package br.edu.ifce.mn.ads.ifproject.task.domain.usecase.delete;

import java.util.UUID;

public interface IDeleteTask {
    void execute(UUID id);
}
