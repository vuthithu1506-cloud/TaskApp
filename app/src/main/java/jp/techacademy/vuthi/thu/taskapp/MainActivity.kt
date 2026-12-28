package jp.techacademy.vuthi.thu.taskapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                TaskApp()
            }
        }
    }
}

// カテゴリによる絞り込み
fun filterTasks(
    tasks: List<Task>,
    searchText: String
): List<Task> {

    val category = searchText.trim()

    return if (category.isBlank()) {
        tasks
    } else {
        tasks.filter {
            it.category.trim().equals(
                category,
                ignoreCase = true
            )
        }
    }
}

// 画面切り替え
@Composable
fun TaskApp(
    viewModel: TaskViewModel = viewModel()
) {
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    var showCreateScreen by rememberSaveable {
        mutableStateOf(false)
    }

    var searchText by rememberSaveable {
        mutableStateOf("")
    }

    BackHandler(enabled = showCreateScreen) {
        if (!isSaving) showCreateScreen = false
    }

    if (showCreateScreen) {

        TaskCreateScreen(
            isSaving = isSaving,
            error = error,

            onSave = { title, contents, category ->
                viewModel.saveTask(
                    title,
                    contents,
                    category
                ) {
                    showCreateScreen = false
                }
            },

            onCancel = {
                showCreateScreen = false
            }
        )

    } else {

        TaskListScreen(
            tasks = tasks,
            searchText = searchText,

            onSearchChange = {
                searchText = it
            },

            onAdd = {
                viewModel.clearError()
                showCreateScreen = true
            }
        )
    }
}

// タスク一覧画面
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(
    tasks: List<Task>,
    searchText: String,
    onSearchChange: (String) -> Unit,
    onAdd: () -> Unit
) {

    // 必須課題③：カテゴリによる絞り込み
    val filteredTasks = filterTasks(tasks, searchText)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("タスク一覧")
                }
            )
        },

        floatingActionButton = {
            FloatingActionButton(
                onClick = onAdd
            ) {
                Text(
                    "＋",
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        }

    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            // カテゴリ検索欄
            OutlinedTextField(
                value = searchText,
                onValueChange = onSearchChange,

                label = {
                    Text("カテゴリ検索")
                },

                placeholder = {
                    Text("例：仕事、勉強")
                },

                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Text("${filteredTasks.size}件")

            if (filteredTasks.isEmpty()) {
                Text(
                    if (searchText.isBlank())
                        "タスクがありません"
                    else
                        "該当するタスクがありません"
                )
            }

            // タスク一覧の表示
            LazyColumn(
                verticalArrangement =
                    Arrangement.spacedBy(8.dp),

                contentPadding =
                    PaddingValues(bottom = 88.dp)
            ) {

                items(
                    filteredTasks,
                    key = { it.id }
                ) { task ->

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement =
                                Arrangement.spacedBy(4.dp)
                        ) {

                            Text(
                                task.title,
                                style = MaterialTheme
                                    .typography.titleMedium
                            )

                            Text(task.contents)

                            Text(
                                "カテゴリ：${task.category.ifBlank { "未分類" }}",
                                color = MaterialTheme
                                    .colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

// タスク作成画面
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskCreateScreen(
    isSaving: Boolean,
    error: String?,
    onSave: (String, String, String) -> Unit,
    onCancel: () -> Unit
) {

    var title by rememberSaveable {
        mutableStateOf("")
    }

    var contents by rememberSaveable {
        mutableStateOf("")
    }

    // 必須課題②：カテゴリの入力値
    var category by rememberSaveable {
        mutableStateOf("")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("タスク作成")
                }
            )
        }

    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            // タイトル入力
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("タイトル（必須）") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !isSaving
            )

            // 内容入力
            OutlinedTextField(
                value = contents,
                onValueChange = { contents = it },
                label = { Text("内容") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                enabled = !isSaving
            )

            // カテゴリ入力
            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                label = { Text("カテゴリ") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !isSaving
            )

            if (error != null) {
                Text(
                    error,
                    color = MaterialTheme.colorScheme.error
                )
            }

            // 保存ボタン
            Button(
                onClick = {
                    onSave(title, contents, category)
                },
                enabled = title.isNotBlank() && !isSaving,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (isSaving) "保存中..."
                    else "保存"
                )
            }

            // キャンセルボタン
            OutlinedButton(
                onClick = onCancel,
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("キャンセル")
            }
        }
    }
}