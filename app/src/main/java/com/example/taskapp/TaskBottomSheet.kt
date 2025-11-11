package com.example.taskapp

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.core.view.isVisible
import com.example.taskapp.databinding.TaskBottomSheetBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.snackbar.Snackbar

private var _binding: TaskBottomSheetBinding? = null
private val binding get() = _binding!!

class TaskBottomSheet(
    private val categoryList: List<CategoryUiData>,
    private val task: TaskUiData? = null,
    private val onCreatedClicked: (TaskUiData) -> Unit,
    private val onUpdateClicked: (TaskUiData) -> Unit,
    private val onDeleteClicked: (TaskUiData) -> Unit
) : BottomSheetDialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = TaskBottomSheetBinding.inflate(inflater, container, false)
        val view = binding.root

        val categoryStrs: List<String> = categoryList.map { it.name }
        var taskCategory: String? = null

        ArrayAdapter(
            requireActivity().baseContext,
            android.R.layout.simple_spinner_item,
            categoryStrs.toList()
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spCategoryList.adapter = adapter
        }

        binding.spCategoryList.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    taskCategory = categoryStrs[position]
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {
                }
            }

        if (task == null) {
            binding.tvTitle.setText(R.string.create_task_tile)
            binding.btnTaskCreateUpdate.setText(R.string.create_button)
            binding.btnTaskDelete.isVisible = false
        } else {
            binding.btnTaskDelete.isVisible = true
            binding.tvTitle.setText(R.string.update_task_tile)
            binding.btnTaskCreateUpdate.setText(R.string.update_button)
            binding.tieTaskName.setText(task.description)
            val currentCategory = categoryList.first { it.name == task.category }
            val index = categoryList.indexOf(currentCategory)
            binding.spCategoryList.setSelection(index)
        }

        binding.btnTaskDelete.setOnClickListener {
            if (task != null){
                onDeleteClicked.invoke(task)
                dismiss()
            }else{
                Log.d("TaskDelete", "Tarefa não encontrada")
            }


        }

        binding.btnTaskCreateUpdate.setOnClickListener {
            if (taskCategory != null && binding.tieTaskName.text.toString().trim().isNotEmpty()) {

                if (task == null) {

                    onCreatedClicked.invoke(
                        TaskUiData(
                            id = 0,
                            description = binding.tieTaskName.text.toString(),
                            category = requireNotNull(taskCategory)
                        )
                    )
                }else{

                    onUpdateClicked.invoke(
                        TaskUiData(
                            id = task.id,
                            description = binding.tieTaskName.text.toString(),
                            category = requireNotNull(taskCategory)
                        )
                    )
                }
                dismiss()
            } else {
                if(taskCategory == null && binding.tieTaskName.text.toString().trim().isNotEmpty()){
                    Snackbar.make(
                        binding.btnTaskCreateUpdate,
                        "Select a category.",
                        Snackbar.LENGTH_LONG
                    ).show()
                }else if(taskCategory != null && binding.tieTaskName.text.toString().trim().isEmpty()){
                    Snackbar.make(
                        binding.btnTaskCreateUpdate,
                        "Describe the task.",
                        Snackbar.LENGTH_LONG
                    ).show()
                }else{
                    Snackbar.make(
                        binding.btnTaskCreateUpdate,
                        "Select a category and describe the task.",
                        Snackbar.LENGTH_LONG
                    ).show()
                }
            }

        }

        return view
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}