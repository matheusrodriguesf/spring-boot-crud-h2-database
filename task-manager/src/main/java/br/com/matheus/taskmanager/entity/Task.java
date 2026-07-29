package br.com.matheus.taskmanager.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "tb_task")
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false, length = 255)
    String titulo;

    @Column(length = 1000)
    String descricao;

    @Column(nullable = false, length = 20)
    String status;

    @Column(nullable = false, length = 20)
    String prioridade;

    @Column(name = "data_criacao", nullable = false)
    LocalDateTime dataCriacao;

    @Column(name = "data_atualizacao")
    LocalDateTime dataAtualizacao;

    @Column(name = "data_conclusao")
    LocalDateTime dataConclusao;
}
