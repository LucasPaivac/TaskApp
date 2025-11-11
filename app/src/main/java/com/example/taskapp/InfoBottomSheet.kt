package com.example.taskapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.taskapp.databinding.InfoBottomSheetBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

private var _binding: InfoBottomSheetBinding? = null

private val binding get() = _binding!!

class InfoBottomSheet(
    private val title: String,
    private val message: String,
    private val btnText: String,
    private val onDeleteClicked: () -> Unit
) : BottomSheetDialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = InfoBottomSheetBinding.inflate(inflater, container, false)
        val view = binding.root

        binding.tvInfoTitle.text = title
        binding.tvInfoMessage.text = message
        binding.btnInfo.text = btnText

        binding.btnInfo.setOnClickListener {
            onDeleteClicked.invoke()
            dismiss()
        }

        return view

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}