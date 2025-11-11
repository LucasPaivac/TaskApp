package com.example.taskapp

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface TaskDAO {

    @Query("Select * From taskentity")
    fun getAll():List<TaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(taskEntity: List<TaskEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(taskEntity: TaskEntity)

    @Delete
    fun delete(taskEntity: TaskEntity)

    @Query("Select * From taskentity where category is :categoryName")
    fun getAllByCategoryName(categoryName: String):List<TaskEntity>

    @Delete
    fun deleteAll(taskEntity: List<TaskEntity>)
}