package br.edu.ifce.mn.ads.ifproject.tasks.domain.usecase.create;

import br.edu.ifce.mn.ads.ifproject.tasks.domain.model.Task;
import br.edu.ifce.mn.ads.ifproject.tasks.infra.repositories.ITaskRepository; // Seu repositório de Task
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class CreateTaskUseCase implements ICreateTask {

    private final ITaskRepository taskRepository;
    // private final IUserRepository userRepository; // Descomente aqui se você já tiver o repositório de usuários

    public CreateTaskUseCase(ITaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public Task execute(Task task) {
        
        // ==========================================
        // LÓGICA DE VALIDAÇÃO DE E-MAIL
        // ==========================================
        String email = task.getAssigneeEmail();
        
        if (email != null && !email.isEmpty()) {
            // Validação básica de formato (se tem @ e .)
            if (!email.contains("@") || !email.contains(".")) {
                throw new IllegalArgumentException("O e-mail informado é inválido.");
            }

            // VALIDAÇÃO NO BANCO DE DADOS (Descomente quando criar o userRepository):
            /*
            var usuario = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("O e-mail " + email + " não está cadastrado no sistema."));
            
            task.setAssigneeId(usuario.getId()); // Vincula o ID do usuário real
            */
        }

        // Configurações padrão para nova tarefa
        if (task.getId() == null) {
            task.setId(UUID.randomUUID());
        }
        if (task.getCreatedAt() == null) {
            task.setCreatedAt(LocalDateTime.now());
        }
        if (task.getIsArchived() == null) {
            task.setIsArchived(false);
        }

        return taskRepository.save(task);
    }
}