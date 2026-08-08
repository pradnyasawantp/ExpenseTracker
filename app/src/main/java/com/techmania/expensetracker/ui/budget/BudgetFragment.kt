package com.techmania.expensetracker.ui.budget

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
import androidx.recyclerview.widget.LinearLayoutManager
import com.techmania.expensetracker.R
import com.techmania.expensetracker.databinding.FragmentBudgetBinding
import com.techmania.expensetracker.ui.adapter.BudgetAdapter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class BudgetFragment : Fragment() {

    private var _binding: FragmentBudgetBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BudgetViewModel by viewModels()
    private lateinit var adapter: BudgetAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBudgetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = BudgetAdapter(onClick = { row ->
            // Tapping an existing budget preloads the form for quick editing
            binding.dropdownCategory.setText(row.category, false)
            binding.editLimit.setText(row.limit.toInt().toString())
        })
        binding.recyclerBudgets.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@BudgetFragment.adapter
        }

        val categories = resources.getStringArray(R.array.default_categories)
        binding.dropdownCategory.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, categories)
        )

        binding.buttonSaveBudget.setOnClickListener { saveBudget() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.budgetRows.collect { rows ->
                    adapter.submitList(rows)
                    binding.textEmpty.visibility = if (rows.isEmpty()) View.VISIBLE else View.GONE
                    binding.recyclerBudgets.visibility = if (rows.isEmpty()) View.GONE else View.VISIBLE
                }
            }
        }
    }

    private fun saveBudget() {
        val category = binding.dropdownCategory.text?.toString()?.trim()
        val limitText = binding.editLimit.text?.toString()?.trim()
        val limit = limitText?.toDoubleOrNull()

        if (category.isNullOrBlank()) {
            Toast.makeText(requireContext(), R.string.add_transaction_error_category, Toast.LENGTH_SHORT).show()
            return
        }
        if (limit == null || limit <= 0) {
            Toast.makeText(requireContext(), R.string.add_transaction_error_amount, Toast.LENGTH_SHORT).show()
            return
        }

        viewModel.saveBudget(category, limit)
        binding.editLimit.text?.clear()
        binding.dropdownCategory.text?.clear()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
