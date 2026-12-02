package br.edu.ifce.mn.ads.ifproject.tasks.infra.repositories;

import br.edu.ifce.mn.ads.ifproject.tasks.domain.model.Task;
import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface ITaskRepository extends ListCrudRepository<Task, UUID> {

    // NOTA: Os métodos save(), findById() e deleteById() já vêm do ListCrudRepository.
    // Não é necessário reescrevê-los aqui.

    List<Task> findByProjectId(UUID projectId);

    @Query("SELECT EXISTS(SELECT 1 FROM task_groups WHERE id = :id)")
    boolean taskGroupExists(@Param("id") UUID id);

    // Abre espaço: posições em [fromPosition, toPosition) andam +1
    @Modifying
    @Query("""
            UPDATE tasks SET position = position + 1
            WHERE task_group_id = :taskGroupId AND position >= :fromPosition AND position < :toPosition
            """)
    void incrementPositions(@Param("taskGroupId") UUID taskGroupId,
                            @Param("fromPosition") int fromPosition,
                            @Param("toPosition") int toPosition);

    // Fecha o buraco: posições em (fromPosition, toPosition] andam -1
    @Modifying
    @Query("""
            UPDATE tasks SET position = position - 1
            WHERE task_group_id = :taskGroupId AND position > :fromPosition AND position <= :toPosition
            """)
    void decrementPositions(@Param("taskGroupId") UUID taskGroupId,
                            @Param("fromPosition") int fromPosition,
                            @Param("toPosition") int toPosition);

    // Método usado para gerar os dados do Gráfico de Atividade Semanal
    List<Task> findByCreatedAtAfter(LocalDateTime date);
}