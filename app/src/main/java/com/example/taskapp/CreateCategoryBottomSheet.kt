package com.example.taskapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.taskapp.databinding.CreateCategoryBottomSheetBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

private var _binding: CreateCategoryBottomSheetBinding? = null

private val binding get() = _binding!!

class CreateCategoryBottomSheet(
    private val onCreatedClicked: (String) -> Unit) : BottomSheetDialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = CreateCategoryBottomSheetBinding.inflate(inflater, container, false)
        val view = binding.root

        binding.btnCategoryCreate.setOnClickListener {
            onCreatedClicked.invoke(binding.tieCategoryName.text.toString())
            dismiss()
        }

        return view

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}