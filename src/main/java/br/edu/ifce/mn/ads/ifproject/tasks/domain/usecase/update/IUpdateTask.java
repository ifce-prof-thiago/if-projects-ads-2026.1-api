package br.edu.ifce.mn.ads.ifproject.tasks.domain.usecase.update;

import br.edu.ifce.mn.ads.ifproject.tasks.domain.model.Task;
import java.util.UUID;

public interface IUpdateTask {
    Task execute(UUID id, Task taskDetails);
}