package jp.techacademy.vuthi.thu.taskapp

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String,

    val contents: String = "",

    // 必須課題①：カテゴリの追加
    @ColumnInfo(defaultValue = "''")
    val category: String = ""
)