package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Task
import com.example.data.repository.GeminiRepository
import com.example.data.repository.TaskRepository
import com.example.data.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    private val taskRepository: TaskRepository,
    private val geminiRepository: GeminiRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val userName: StateFlow<String> = userPreferencesRepository.userNameFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Jordan")

    val aiVoice: StateFlow<String> = userPreferencesRepository.aiVoiceFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Nova (Neutral)")

    val allTasks: StateFlow<List<Task>> = taskRepository.allTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val isPrioritizing = MutableStateFlow(false)

    private val quotes = listOf(
        "Focus on being productive instead of busy.",
        "The way to get started is to quit talking and begin doing.",
        "Productivity is never an accident. It is always the result of a commitment to excellence.",
        "Amateurs sit and wait for inspiration, the rest of us just get up and go to work.",
        "It's not always that we need to do more but rather that we need to focus on less."
    )
    val randomQuote = MutableStateFlow(quotes.random())

    fun updateUserName(name: String) {
        viewModelScope.launch {
            userPreferencesRepository.updateUserName(name)
        }
    }

    fun updateAiVoice(voice: String) {
        viewModelScope.launch {
            userPreferencesRepository.updateAiVoice(voice)
        }
    }

    fun addTask(title: String, description: String) {
        viewModelScope.launch {
            val task = Task(title = title, description = description)
            val insertedId = taskRepository.insert(task)
            
            // Automatically categorize and prioritize the new task
            isPrioritizing.value = true
            val taskWithId = task.copy(id = insertedId.toInt())
            val recommendations = geminiRepository.prioritizeTasks(listOf(taskWithId))
            val rec = recommendations[taskWithId.id]
            
            if (rec != null) {
                taskRepository.update(taskWithId.copy(
                    priority = rec.priority,
                    aiRecommendation = rec.recommendation
                ))
            }
            isPrioritizing.value = false
        }
    }

    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            taskRepository.update(task.copy(isCompleted = !task.isCompleted))
        }
    }
    
    fun updateTask(task: Task) {
        viewModelScope.launch {
            taskRepository.update(task)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            taskRepository.deleteById(task.id)
        }
    }

    fun prioritizeWithAi() {
        viewModelScope.launch {
            isPrioritizing.value = true
            val currentTasks = allTasks.value.filter { !it.isCompleted }
            val recommendations = geminiRepository.prioritizeTasks(currentTasks)
            
            for (task in currentTasks) {
                val rec = recommendations[task.id]
                if (rec != null) {
                    taskRepository.update(task.copy(
                        priority = rec.priority,
                        aiRecommendation = rec.recommendation
                    ))
                }
            }
            isPrioritizing.value = false
        }
    }
}
