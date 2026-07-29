package br.com.matheus.taskmanager.service;

import br.com.matheus.taskmanager.entity.Task;
import br.com.matheus.taskmanager.repository.TaskRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TaskService {

    TaskRepository taskRepository;

    public Task createTask(Task task) {
        task.setId(null);
        task.setDataCriacao(LocalDateTime.now());
        task.setDataAtualizacao(LocalDateTime.now());

        log.info("Criando task com titulo: {}", task.getTitulo());
        return taskRepository.save(task);
    }

    public Optional<Task> getTaskById(Long id) {
        return taskRepository.findById(id);
    }

    public Optional<Task> getTaskByTaskId(Long taskId) {
        return taskRepository.findByTaskId(taskId);
    }

    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    public List<Task> getTasksByDataCriacaoIntervalo(LocalDateTime dataInicio, LocalDateTime dataFim) {
        return taskRepository.findByDataCriacaoBetween(dataInicio, dataFim);
    }

    public Task updateTask(Long id, Task taskAtualizada) {
        Task taskExistente = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task nao encontrada para o id: " + id));

        taskExistente.setTitulo(taskAtualizada.getTitulo());
        taskExistente.setDescricao(taskAtualizada.getDescricao());
        taskExistente.setStatus(taskAtualizada.getStatus());
        taskExistente.setPrioridade(taskAtualizada.getPrioridade());
        taskExistente.setDataConclusao(taskAtualizada.getDataConclusao());
        taskExistente.setDataAtualizacao(LocalDateTime.now());

        log.info("Atualizando task de id: {}", id);
        return taskRepository.save(taskExistente);
    }

    public void deleteTask(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task nao encontrada para o id: " + id));

        log.info("Removendo task de id: {}", id);
        taskRepository.delete(task);
    }
}
