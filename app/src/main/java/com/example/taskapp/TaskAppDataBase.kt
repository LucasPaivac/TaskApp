package com.example.taskapp

import androidx.room.Database
import androidx.room.RoomDatabase

@Database([CategoryEntity::class, TaskEntity::class], version = 4)
abstract class TaskAppDataBase: RoomDatabase() {

    abstract fun getCategoryDao(): CategoryDAO

    abstract fun getTaskDAO(): TaskDAO
}