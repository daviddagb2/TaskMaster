package com.dgb.taskmaster.presentation.taskform

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dgb.taskmaster.domain.model.Task
import com.dgb.taskmaster.domain.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TaskFormViewModel(
    private val repository: TaskRepository,
    private val taskId: Int? = null,
    ) : ViewModel() {


    private val _title = MutableStateFlow("")

    val title: StateFlow<String> = _title.asStateFlow()

    private val _description = MutableStateFlow("")

    val description: StateFlow<String> = _description.asStateFlow()

    private val _isEditMode = MutableStateFlow(taskId != null)

    val isEditMode: StateFlow<Boolean> = _isEditMode.asStateFlow()

    private var currentTask: Task? = null

    init {
        if (taskId != null) {
            loadTask(taskId)
        }
    }

    fun onTitleChange(value: String) {
        _title.value = value
    }

    fun onDescriptionChange(value: String) {
        _description.value = value
    }

    private fun loadTask(taskId: Int) {
        viewModelScope.launch {
            repository.getTaskById(taskId).collect { task ->
                task?.let {
                    currentTask = it
                    _title.value = it.title
                    _description.value = it.description
                }
            }
        }
    }

    fun saveTask(onFinished: () -> Unit) {
        val trimmedTitle = _title.value.trim()
        if (trimmedTitle.isEmpty()) return
        viewModelScope.launch {
            val existingTask = currentTask
            if (existingTask == null) {
                repository.insertTask(
                    Task(
                        title = trimmedTitle,
                        description = _description.value.trim(),
                        isCompleted = false,
                        createdAt = System.currentTimeMillis(),
                        )
                )
            } else {
                repository.updateTask(
                    existingTask.copy(
                        title = trimmedTitle,
                        description = _description.value.trim(),
                        )
                )
            }
            onFinished()
        }
    }
}


class TaskFormViewModelFactory(
    private val repository: TaskRepository,
    private val taskId: Int? = null,
    ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(TaskFormViewModel::class.java)) {
            "Unknown ViewModel class: ${modelClass.name}"
        }
        return TaskFormViewModel(repository, taskId) as T
    }
}