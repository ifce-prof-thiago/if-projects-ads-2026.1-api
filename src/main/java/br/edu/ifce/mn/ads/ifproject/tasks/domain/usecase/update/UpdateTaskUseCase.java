package br.edu.ifce.mn.ads.ifproject.tasks.domain.usecase.update;

import br.edu.ifce.mn.ads.ifproject.tasks.domain.model.Task;
import br.edu.ifce.mn.ads.ifproject.tasks.infra.repositories.ITaskRepository;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
public class UpdateTaskUseCase implements IUpdateTask {

    private final ITaskRepository taskRepository;

    public UpdateTaskUseCase(ITaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public Task execute(UUID id, Task taskDetails) {
        Task tarefaExistente = taskRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Tarefa não encontrada"));

        // VALIDAÇÃO DE E-MAIL NA EDIÇÃO
        String email = taskDetails.getAssigneeEmail();
        if (email != null && !email.isEmpty()) {
             if (!email.contains("@") || !email.contains(".")) {
                throw new IllegalArgumentException("O e-mail informado é inválido.");
            }
        }

        tarefaExistente.setTitle(taskDetails.getTitle());
        tarefaExistente.setPriority(taskDetails.getPriority());
        tarefaExistente.setDueDate(taskDetails.getDueDate());
        tarefaExistente.setAssigneeEmail(taskDetails.getAssigneeEmail());
        // tarefaExistente.setAssigneeId(...); // Se aplicar a validação de usuário no futuro

        return taskRepository.save(tarefaExistente);
    }
}