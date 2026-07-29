# Instruções do GitHub Copilot para a aplicação Task Manager

## Visão Geral do Projeto

A aplicação Task Manager é uma API Rest de sistema de gerenciamento de tarefas desenvolvida em Spring Boot 4.1.0, utilizando um banco de dados H2. O objetivo deste projeto é fornecer uma interface simples para criar, visualizar, atualizar e excluir tarefas.

## Tecnologias Utilizadas

- **Spring Boot 4.1.0**: Framework para desenvolvimento de aplicações Java.
- **H2 Database**: Banco de dados em memória para armazenamento de dados.
- **Spring Data JPA**: Para facilitar a interação com o banco de dados.
- **Spring Web**: Para criar endpoints RESTful.
- **Lombok**: Para reduzir a verbosidade do código Java.
- Java 25: Versão do Java utilizada no projeto.

## Padrões de Estrutura do Projeto

### Organização do Pacote

```
br.com.matheus.taskmanager
├── controller
├── entity
├── dto
├── repository
├── service
├── config
└── TaskManagerApplication.java
```

## Convenções de nomenclatura

- **Classes**: Devem ser nomeadas usando PascalCase (ex: `TaskController`, `TaskService`).
- **Métodos**: Devem ser nomeados usando camelCase (ex: `createTask`, `getAllTasks`).
- **Variáveis**: Devem ser nomeadas usando camelCase (ex: `taskRepository`, `taskList`).
- **Pacotes**: Devem ser nomeados usando letras minúsculas e separados por pontos (ex: `br.com.matheus.taskmanager.controller`).

### Entity

- Entidades devem ser nomeadas com substantivos no singular (ex: `Task`, `User`).
- Entidades representam os objetos de domínio do sistema. 
- As entidades devem ser colocadas no pacote `entity`.
- As tabelas no banco de dados devem ser nomeadas com o prefixo `tb_` seguido do nome da entidade (ex: `tb_task`, `tb_user`). O nome da tabela pode ser especificado usando a anotação `@Table(name = "nome_da_tabela")` na classe da entidade.

### DTO (se necessário)

- As classes DTO (Data Transfer Object) devem ser nomeadas com o sufixo `DTO` (ex: `TaskDTO`, `UserDTO`). Elas são usadas para transferir dados entre a camada de apresentação e a camada de serviço, evitando expor diretamente as entidades do banco de dados.
- Solicitação: `{Entity}RequestDTO` (ex.: `TaskRequestDTO`)
- Resposta: `{Entity}ResponseDTO` (ex.: `TaskResponseDTO`)

### Controller

- Nome do Controller: O nome do controller deve ser o nome da entidade seguido de `Controller` (ex: `TaskController`, `UserController`).
- Pacote: Os controllers devem ser colocados no pacote `controller`.
- Anotação: Cada controller deve ser anotado com `@RestController` e `@RequestMapping("/nome_da_entidade")`, no plural onde `nome_da_entidade` é o nome da entidade em minúsculas (ex: `/tasks`, `/users`).

### Service

- Nome do Service: O nome do service deve ser o nome da entidade seguido de `Service` (ex: `TaskService`, `UserService`).
- Pacote: Os services devem ser colocados no pacote `service`.
- Anotação: Cada service deve ser anotado com `@Service`. A camada de serviço é responsável por implementar a lógica de negócio da aplicação.


### Repository

- Nome do Repository: O nome do repository deve ser o nome da entidade seguido de `Repository` (ex: `TaskRepository`, `UserRepository`).
- Pacote: Os repositories devem ser colocados no pacote `repository`.
- Anotação: Cada repository deve estender a interface `JpaRepository<Entity, Long>`.
- A camada de repositório é responsável por interagir com o banco de dados, realizando operações CRUD (Create, Read, Update, Delete) nas entidades.

## Padrões de Entidade

### Estrutura Necessária

```java
@Entity
@Table(name = "table_name")
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EntityName {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    // Outros atributos da entidade

}
```

### Padrões Comuns

- Use `@Column(nullable = false)` para campos obrigatórios
- Comprimentos de string: `@Column(length = X)` para textos longos
- Datas: Use `LocalDate` para datas, `LocalDateTime` para timestamps
- Relacionamentos:
  - `@ManyToOne`: Use `@JoinColumn(name = "foreign_key_id", nullable = false)`
  - `@OneToMany`: Use `mappedBy`, `cascade = CascadeType.ALL`, `orphanRemoval = true`

### Exemplo de Padrão de Relacionamento

```java
@OneToMany(mappedBy = "patient", cascade = CascadeType.ALL, orphanRemoval = true)
List<Appointment> appointments = new ArrayList<>();


@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "patient_id", nullable = false)
private Patient patient;
```

## Padrões do Repositório 

### Métodos de Consulta Personalizados 
- Siga as convenções de nomenclatura do Spring Data JPA 
- Exemplos: 
  - `findByTaskId(Long taskId)`
  - `findByStatusAndPriority(String status, String priority)`

### Quando usar @Query 
- Consultas complexas com múltiplas junções 
- Consultas nativas para operações específicas do banco de dados 
- Projeções personalizadas 


## Padrões da Camada de Serviço 

### Estrutura 
```java 
@Slf4j
@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor 
public class EntityService { 
    

    EntityRepository entityRepository; 
    
    RelatedRepository relatedRepository; 
    
    // Métodos públicos com lógica de negócios clara 
    // Lançar RuntimeException com mensagens descritivas para erros 
} 
``` 


## Padrões controller 

### Estrutura 
```java 
@RestController 
@RequestMapping("/{resource-plural}") 
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EntityController { 
    
    EntityService entityService;
    
    // Endpoints CRUD 
} 
``` 

### Padrão de Endpoints
1. **Criar**: `POST /` - Retorna `ResponseEntity<EntityDTO>` 
2. **Obter por ID**: `GET /{id}` - Retorna `ResponseEntity<EntityDTO>` 
3. **Obter tudo**: `GET /` - Retorna `ResponseEntity<List<EntityDTO>>` 
4. **Atualizar**: `PUT /{id}` - Retorna `ResponseEntity<EntityDTO>` 
5. **Excluir**: `DELETE /{id}` - Retorna `ResponseEntity<Void>` 
6. **Consultas personalizadas**: `GET /by-{field}/{value}` 

### Tratamento de Respostas 
- Sucesso: `ResponseEntity.ok(data)` 
- Não encontrado: `ResponseEntity.notFound().build()` 
- Criado: `ResponseEntity.ok(created)` (simplificado, sem usar 201) 
- Erro: Let manipulador de exceção gerencia (ou retorna o status apropriado) 

### Exemplo de Método do Controller 
```java 
@GetMapping("/{id}") 
public ResponseEntity<TaskDTO> getTaskById(@PathVariable Long id) { 
    return taskService.getTaskById(id) 
            .map(ResponseEntity::ok) 
            .orElse(ResponseEntity.notFound().build()); 
}

@PostMapping 
public ResponseEntity<TaskDTO> createTask(@RequestBody TaskDTO taskDTO) { 
    var created = taskService.createTask(taskDTO); 
    return ResponseEntity.ok(created); 
} 
``` 


## Padrões de Qualidade do Código 

### Usar Lombok 
- `@Getter` para entidades (gera getters)
- `@Setter` para entidades (gera setters)
- `@ToString` para entidades (gera toString)
- `@EqualsAndHashCode` para entidades (gera equals e hashCode)
- `@Builder` para entidades (gera builder)
- `@FieldDefaults(level = AccessLevel.PRIVATE)` para definir o nível de acesso dos campos como privado
- `@RequiredArgsConstructor` para injeção de dependência (gera construtor com campos finais)
- `@NoArgsConstructor` e `@AllArgsConstructor` para construtores 
- Manter as entidades simples - sem lógica de negócios 

### Registro de Logs 
- Para logs , use o SLF4J com a anotação `@Slf4j` 
- Exemplo: `log.info("Criando consulta para a task: {}", taskId);` 

### Comentários 
- Javadoc em métodos de serviço públicos (opcional) 
- Comentários inline apenas para lógica complexa 
- O código deve ser autoexplicativo com nomes de métodos claros 


## Instruções Específicas para Novos Recursos 

Ao adicionar um novo recurso (ex.: Agendamentos): 

1. **Comece com a Entidade**: Crie a entidade JPA com todos os campos e relacionamentos necessários 
2. **Crie o Repositório**: Estenda o JpaRepository com métodos de consulta personalizados 
3. **Construa o Serviço**: Implemente a lógica de negócios com tratamento de erros adequado 
4. **Adicione o Controlador**: Crie endpoints REST seguindo o padrão 
5. **Atualize as Entidades Relacionadas**: Adicione relacionamentos às entidades existentes, se necessário 

## Testes Unitários
- Use JUnit 5 para testes unitários
- Teste cada camada separadamente (Service, Repository, Controller)
- Use Mockito para simular dependências em testes de serviço e controlador
- Teste os endpoints REST usando MockMvc para simular requisições HTTP

```
src/test/java/br/com/matheus/taskmanager
├── controller
│   └── TaskControllerTest.java
├── service
│   └── TaskServiceTest.java
└── TaskManagerApplicationTests.java
```




