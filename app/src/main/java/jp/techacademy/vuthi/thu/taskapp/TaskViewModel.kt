package jp.techacademy.vuthi.thu.taskapp

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class TaskViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val taskDao =
        AppDatabase.getDatabase(application).taskDao()

    val tasks = taskDao.getAllTasks().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    private val _isSaving = MutableStateFlow(false)
    val isSaving = _isSaving.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun clearError() {
        _error.value = null
    }

    fun saveTask(
        title: String,
        contents: String,
        category: String,
        onSaved: () -> Unit
    ) {
        if (title.isBlank() || _isSaving.value) return

        _isSaving.value = true
        _error.value = null

        viewModelScope.launch {
            try {
                taskDao.insert(
                    Task(
                        title = title.trim(),
                        contents = contents.trim(),
                        category = category.trim()
                    )
                )
                onSaved()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = "保存に失敗しました。"
            } finally {
                _isSaving.value = false
            }
        }
    }
}