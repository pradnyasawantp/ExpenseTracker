package com.techmania.expensetracker.ui.addtransaction

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.techmania.expensetracker.R
import com.techmania.expensetracker.data.local.Transaction
import com.techmania.expensetracker.data.local.TransactionType
import com.techmania.expensetracker.databinding.FragmentAddTransactionBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class AddTransactionFragment : Fragment() {

    private var _binding: FragmentAddTransactionBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AddTransactionViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddTransactionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val categories = resources.getStringArray(R.array.default_categories)
        binding.dropdownCategory.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, categories)
        )

        // Default to debit selected - the far more common manual-entry case (cash spend)
        binding.toggleType.check(R.id.button_type_debit)

        if (viewModel.isEditing) {
            requireActivity().title = getString(R.string.edit_transaction_title)
            binding.buttonDelete.visibility = View.VISIBLE
            binding.buttonDelete.setOnClickListener { confirmDelete() }
        }

        binding.buttonSave.setOnClickListener { onSaveClicked() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.existingTransaction.collect { transaction ->
                        transaction?.let { prefill(it) }
                    }
                }
                launch {
                    viewModel.saveResult.collect { result ->
                        when (result) {
                            is SaveResult.Success -> findNavController().popBackStack()
                            is SaveResult.Error -> Toast.makeText(
                                requireContext(), result.messageRes, Toast.LENGTH_SHORT
                            ).show()
                            SaveResult.Idle -> Unit
                        }
                    }
                }
            }
        }
    }

    private fun prefill(transaction: Transaction) {
        binding.editAmount.setText(transaction.amount.toString())
        binding.editMerchant.setText(transaction.merchant.orEmpty())
        binding.dropdownCategory.setText(transaction.category, false)
        binding.toggleType.check(
            if (transaction.type == TransactionType.DEBIT) R.id.button_type_debit else R.id.button_type_credit
        )
    }

    private fun onSaveClicked() {
        val amount = binding.editAmount.text?.toString()?.toDoubleOrNull()
        val merchant = binding.editMerchant.text?.toString().orEmpty()
        val category = binding.dropdownCategory.text?.toString().orEmpty()
        val type = if (binding.toggleType.checkedButtonId == R.id.button_type_credit)
            TransactionType.CREDIT else TransactionType.DEBIT

        viewModel.save(amount, merchant, category, type)
    }

    private fun confirmDelete() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_confirm_title)
            .setMessage(R.string.delete_confirm_body)
            .setNegativeButton(R.string.action_cancel, null)
            .setPositiveButton(R.string.action_delete) { _, _ -> viewModel.delete() }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
