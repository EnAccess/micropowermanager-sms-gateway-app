package com.gateway.android.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import android.widget.Toast
import com.gateway.android.R
import com.gateway.android.databinding.FragmentEditTextBottomSheetBinding
import com.gateway.android.utils.SharedPreferencesWrapper
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class EditTextBottomSheetFragment : BottomSheetDialogFragment() {

    private var _binding: FragmentEditTextBottomSheetBinding? = null
    private val binding get() = _binding!!

    override fun getTheme() = R.style.AppTheme_BottomSheet

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditTextBottomSheetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.textInputView.hint = getString(R.string.hint_server_url)
        binding.textInputView.text = SharedPreferencesWrapper.getInstance().baseUrl

        binding.cancelButton.setOnClickListener {
            dismiss()
        }

        binding.saveButton.setOnClickListener {
            SharedPreferencesWrapper.getInstance().baseUrl = binding.textInputView.text
            Toast.makeText(context, getString(R.string.restart_app), Toast.LENGTH_LONG).show()
            dismiss()
        }

        binding.textInputView.setOnEditorActionListener(TextView.OnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                binding.saveButton.performClick()
                true
            } else {
                false
            }
        })

        binding.textInputView.requestFocus()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance() = EditTextBottomSheetFragment()
    }
}
