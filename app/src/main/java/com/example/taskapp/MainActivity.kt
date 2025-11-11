package com.example.taskapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.room.Room
import com.example.taskapp.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

private lateinit var binding: ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private var categories = listOf<CategoryUiData>()
    private var tasks = listOf<TaskUiData>()

    private val categoryAdapter = CategoryListAdapter()
    private val taskAdapter by lazy {
        TaskListAdapter()
    }

    private val db by lazy {
        Room.databaseBuilder(
            applicationContext,
            TaskAppDataBase::class.java, "database-task-app"
        ).build()
    }

    private val categoryDao: CategoryDAO by lazy {
        db.getCategoryDao()
    }

    private val taskDao: TaskDAO by lazy {
        db.getTaskDAO()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)

        //insertDefaultTask()
        //insertDefaultCategory()

        binding.fabCreateTask.setOnClickListener {
            showBottomSheet()
        }

        categoryAdapter.setOnClickListener { selected ->
            val categoryTemp = categories.map { item ->
                when {
                    item.name == selected.name && !item.isSelected -> item.copy(isSelected = true)
                    item.name == selected.name && item.isSelected -> item.copy(isSelected = false)
                    else -> item
                }
            }

            val taskTemp =
                if (selected.name != "ALL") {
                    tasks.filter { it.category == selected.name }
                } else {
                    tasks
                }

            taskAdapter.submitList(taskTemp)
            categoryAdapter.submitList(categoryTemp)

            if (selected.name == "+") {
                val bottomSheetCategory = CreateCategoryBottomSheet { categoryName ->
                    insertCategory(categoryName)
                }
                bottomSheetCategory.show(supportFragmentManager, "CaterogyBottomSheet")
            }
        }

        categoryAdapter.setOnLongClickListener { categoryToBeDeleted ->

            if(categoryToBeDeleted.name != "+"){
                val title: String = this.getString(R.string.category_delete_title)
                val message: String = this.getString(R.string.category_delete_message)
                val btnText: String = this.getString(R.string.delete_button)

                showInfoDialog(
                    title,
                    message,
                    btnText
                ){
                    deleteCategory(categoryToBeDeleted)
                }
            }
        }

        taskAdapter.setOnClickListener { task ->
            showBottomSheet(task)
        }

        binding.rvCategories.adapter = categoryAdapter
        GlobalScope.launch(Dispatchers.IO) {
            getCategoriesFromDataBase()
        }

        binding.rvTasks.adapter = taskAdapter
        GlobalScope.launch(Dispatchers.IO) {
            getTasksFromDataBase()
        }

    }

    /*private fun insertDefaultCategory() {

        val categoriesEntity = categories.map {
            CategoryEntity(
                name = it.name,
                isSelected = it.isSelected
            )
        }

        GlobalScope.launch(Dispatchers.IO) {
            categoryDao.insertAll(categoriesEntity)
        }

    }*/

    /*private fun insertDefaultTask(){

        val taskEntity = tasks.map {
            TaskEntity(
                category = it.category,
                description = it.description
            )
        }

        GlobalScope.launch(Dispatchers.IO){
            taskDao.insertAll(taskEntity)
        }
    }*/

    private fun getCategoriesFromDataBase() {

        val categoriesFromDb: List<CategoryEntity> = categoryDao.getAll()
        val categoriesUiData = categoriesFromDb.map {
            CategoryUiData(
                name = it.name,
                isSelected = it.isSelected
            )
        }.toMutableList()
        categoriesUiData.add(
            CategoryUiData(
                name = "+",
                isSelected = false
            )
        )
        GlobalScope.launch(Dispatchers.Main) {
            categories = categoriesUiData
            categoryAdapter.submitList(categoriesUiData)
        }

    }

    private fun getTasksFromDataBase() {
        val tasksFromDb: List<TaskEntity> = taskDao.getAll()
        val tasksUiData = tasksFromDb.map {
            TaskUiData(
                id = it.id,
                category = it.category,
                description = it.description
            )
        }

        GlobalScope.launch(Dispatchers.Main) {
            tasks = tasksUiData
            taskAdapter.submitList(tasksUiData)
        }
    }

    private fun insertCategory(category: String) {
        GlobalScope.launch(Dispatchers.IO) {
            categoryDao.insert(
                CategoryEntity(
                    name = category,
                    isSelected = false
                )
            )
            getCategoriesFromDataBase()
        }

    }

    private fun insertTask(taskUiData: TaskUiData) {
        GlobalScope.launch(Dispatchers.IO) {
            taskDao.insert(
                TaskEntity(
                    id = taskUiData.id,
                    description = taskUiData.description,
                    category = taskUiData.category
                )
            )
            getTasksFromDataBase()
        }
    }

    private fun deleteTask(taskUiData: TaskUiData) {
        GlobalScope.launch(Dispatchers.IO) {
            taskDao.delete(
                TaskEntity(
                    id = taskUiData.id,
                    description = taskUiData.description,
                    category = taskUiData.category
                )
            )
            getTasksFromDataBase()
        }
    }

    private fun deleteCategory(categoryUiData: CategoryUiData){
        GlobalScope.launch(Dispatchers.IO){

            val category = CategoryEntity(
                name = categoryUiData.name,
                isSelected = categoryUiData.isSelected
            )

            val tasks = taskDao.getAllByCategoryName(category.name)
            taskDao.deleteAll(tasks)
            categoryDao.delete(category)

            getCategoriesFromDataBase()
            getTasksFromDataBase()

        }
    }

    private fun showBottomSheet(taskUiData: TaskUiData? = null) {
        val taskBottomSheet = TaskBottomSheet(
            task = taskUiData,
            categoryList = categories,
            onCreatedClicked = { taskToBeCreated ->
                insertTask(taskToBeCreated)
            },
            onUpdateClicked = { taskToBeUpdated ->
                insertTask(taskToBeUpdated)
            },
            onDeleteClicked = { taskToBeDeleted ->
                deleteTask(taskToBeDeleted)
            }
        )
        taskBottomSheet.show(supportFragmentManager, "TaskBottomSheet")
    }

    private fun showInfoDialog(title: String, message: String, btnText: String, onClick:() -> Unit){
        val infoBottomSheet = InfoBottomSheet(
            title = title,
            message = message,
            btnText = btnText,
            onClick
        )

        infoBottomSheet.show(supportFragmentManager, "infoBottomSheet")
    }


}