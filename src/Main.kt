import java.time.OffsetDateTime

data class Task (
    val id: Int,
    val title: String,
    val description: String?,
    val isCompleted: Boolean,
    val createdAt: OffsetDateTime
) {
    init {
        require(value = title.isNotBlank()) {
            "O título da task não pode ser vazio."
        }
    }

    override fun toString(): String {
        return """
        ID: $id
        Título: $title
        Descrição: ${description ?: "Sem descrição"}
        Status: ${if (isCompleted) "Concluída" else "Pendente"}
        Criado em: $createdAt
    """.trimIndent()
    }
}

sealed class TaskResult {
    data class Success(val message: String) : TaskResult()
    data class Error(val message: String) : TaskResult()
}

interface TaskAction<T> {
    fun add(task: T): TaskResult
    fun delete(id: Int) : TaskResult
    fun patch(task: T) : TaskResult
    fun findById(id: Int) :T?
    fun findAll(): List<T>
    fun findCompleted(): List<T>
    fun findPending(): List<T>
    fun count(): Int
}

class TaskManager : TaskAction<Task> {
    private val taskList = mutableListOf<Task>()

    override fun add(task: Task): TaskResult {
        taskList.add(task)
        return TaskResult.Success(message = "Task criada com sucesso.")
    }

    override fun delete(id: Int): TaskResult {
        return if (taskList.removeIf { it.id == id }) {
            TaskResult.Success(message = "Task deletada com sucesso.")
        } else {
            TaskResult.Error(message = "Não existe task com o id $id.")
        }
    }

    override fun patch(task: Task): TaskResult {
        if (taskList.removeIf { it.id == task.id }){
            taskList.add(task)
            return TaskResult.Success(message = "Task atualizada com sucesso.")
        }
        return TaskResult.Error(message = "Não foi possível atualizar a task.")
    }

    override fun findById(id: Int): Task? {
        return taskList.find { it.id == id }
    }

    override fun findAll(): List<Task> {
        return taskList.toList()
    }

    override fun findCompleted(): List<Task> {
        return taskList.filter { it.isCompleted }
    }

    override fun findPending(): List<Task> {
        return taskList.filter { !it.isCompleted }
    }

    override fun count(): Int = taskList.size

    companion object {
        private var idValue: Int = 0

        fun gerarIdAutomaticamente(): Int {
            idValue++
            return idValue
        }
    }
}

fun putNewTask(taskToPatch: Task) : Task {
    var title: String? = null
    println("Altere o título da sua task (caso não queira, digite ENTER):")
    while (title.isNullOrEmpty()) {
        print("-> ")
        title =readlnOrNull()?.ifEmpty { taskToPatch.title }
        if (title.isNullOrEmpty()) {
            println("O título inserido é inválido. Tente novamente!")
        }
    }

    var description: String? = null
    println("Altere a descrição da sua task (caso não queira, digite ENTER):")
    while (description.isNullOrEmpty()) {
        print("-> ")
        description =readlnOrNull()?.ifEmpty { taskToPatch.description }
        if (description.isNullOrEmpty()) {
            println("A descrição inserida é inválida. Tente novamente!")
        }
    }

    return Task(
        id = taskToPatch.id,
        title = title,
        description = description,
        isCompleted = taskToPatch.isCompleted,
        createdAt = taskToPatch.createdAt
    )
}

fun writeTask(): Task {
    val id: Int = TaskManager.gerarIdAutomaticamente()

    var title: String? = null
    println("Insira o título da sua task:")
    while (title.isNullOrEmpty()) {
        print("-> ")
        title = readlnOrNull()
        if (title.isNullOrEmpty()) {
            println("O título da sua task é inválido. Tente novamente.")
        }
    }

    var description: String? = null
    println("Insira a descrição da sua task:")
    while (description.isNullOrEmpty()) {
        print("-> ")
        description = readlnOrNull()
        if (description.isNullOrEmpty()) {
            println("A descrição da sua task é inválido. Tente novamente.")
        }
    }

    val createdAt: OffsetDateTime = OffsetDateTime.now()

    return Task(
        id = id,
        title = title,
        description = description,
        isCompleted = false,
        createdAt = createdAt,
    )
}

fun showMenu(refreshTaskList: List<Task>, total: Int) {
    println(
        """
            +---------------------------------+
            |        TASK LIST MANAGER        |
            +---------------------------------+
            |   1 - Criar Task                |
            |   2 - Concluir Task             |
            |   3 - Atualizar Task            |
            |   4 - Deletar Task              |
            |   5 - Buscar Task               |
            |   6 - Listar Tasks Concluídas   |
            |   7 - Listar Tasks Pendentes    |
            |   8 - Sair                      |
            +---------------------------------+
        """
    )
    println("Lista de TASKS: ")
    println(refreshTaskList.joinToString(
        separator = "\n"
    ).ifEmpty { "Nenhuma task foi adicionada até o momento." })

    println("\nInsira a ação para sua task: ")
    print("-> ")
}

fun readValidId(): Int {
    while (true) {
        print("-> ")
        val id = readlnOrNull()?.toIntOrNull()
        if (id != null && id > 0) return id
        println("Id inválido. Tente novamente!")
    }
}

enum class MenuAction{
    UNKNOWN,
    ADD_TASK,
    COMPLETE_TASK,
    PATCH_TASK,
    DELETE_TASK,
    FINDBYID_TASK,
    LIST_COMPLETED,
    LIST_PENDING,
    EXIT
}

fun main() {
    val taskManager = TaskManager()
    var action : MenuAction? = null

    while (action != MenuAction.EXIT) {
        showMenu(refreshTaskList = taskManager.findAll(), total = taskManager.count())
        action = readlnOrNull()
            ?.toIntOrNull()
            ?.let { MenuAction.entries.getOrNull(index = it) }
            ?: MenuAction.UNKNOWN

        when (action) {
            MenuAction.ADD_TASK -> {
                val task: Task = writeTask()
                val result: TaskResult = taskManager.add(task)

                when (result) {
                    is TaskResult.Success -> println(result.message)
                    is TaskResult.Error -> println(result.message)
                }
            }
            MenuAction.PATCH_TASK -> {
                println("Digite o id da task que deseja atualizar: ")
                val id: Int = readValidId()

                val taskToPatch: Task? = taskManager.findById(id)
                taskToPatch?.let {
                    val newTask: Task = putNewTask(taskToPatch = it)
                    val result: TaskResult = taskManager.patch(newTask)

                    when (result) {
                        is TaskResult.Success -> println(result.message)
                        is TaskResult.Error -> println(result.message)
                    }
                } ?: println("Não existe task com o id informado.")
            }
            MenuAction.DELETE_TASK -> {
                println("Digite o id da task que deseja deletar: ")
                val id: Int = readValidId()

                when (val result: TaskResult = taskManager.delete(id)) {
                    is TaskResult.Success -> println(result.message)
                    is TaskResult.Error -> println(result.message)
                }
            }
            MenuAction.FINDBYID_TASK -> {
                println("Digite o id da task que deseja filtrar: ")
                val id: Int = readValidId()

                val findTask: Task? = taskManager.findById(id)

                println(
                    if (findTask != null) "Task filtrada: $findTask"
                    else "Não existe nenhuma task com esse ID!"
                )
            }
            MenuAction.COMPLETE_TASK -> {
                println("Digite o id da task que deseja concluir: ")
                val id: Int = readValidId()

                val taskToPatch: Task? = taskManager.findById(id)
                taskToPatch?.let {
                    val completedTask: Task = it.copy(isCompleted = true)
                    when (val result: TaskResult = taskManager.patch(completedTask)) {
                        is TaskResult.Success -> println("Task concluída!")
                        is TaskResult.Error -> println(result.message)
                    }
                } ?: println("Não existe task com o id informado.")
            }
            MenuAction.LIST_COMPLETED -> {
                val completed: List<Task> = taskManager.findCompleted()

                println(
                    completed.joinToString(separator = "\n")
                        .ifEmpty { "Nenhuma task concluída encontrada." }
                )
            }

            MenuAction.LIST_PENDING -> {
                val pending: List<Task> = taskManager.findPending()

                println(
                    pending.joinToString(separator = "\n")
                        .ifEmpty { "Nenhuma task pendente encontrada." }
                )
            }
            MenuAction.EXIT -> {
                println("Obrigado, volte sempre!")
            }
            else -> {
                println("Opção inválida. Tente novamente!")
            }

        }
    }

}