package br.com.matheus.taskmanager.repository;

import br.com.matheus.taskmanager.entity.Task;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TaskRepository extends JpaRepository<Task, Long> {

    @Query("SELECT t FROM Task t WHERE t.id = :taskId")
    Optional<Task> findByTaskId(@Param("taskId") Long taskId);

    List<Task> findByDataCriacaoBetween(LocalDateTime dataInicio, LocalDateTime dataFim);
}
