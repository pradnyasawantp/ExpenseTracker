package com.techmania.expensetracker.ui.dashboard

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.techmania.expensetracker.R
import com.techmania.expensetracker.databinding.FragmentDashboardBinding
import com.techmania.expensetracker.ui.adapter.CategoryTotalAdapter
import com.techmania.expensetracker.ui.adapter.TransactionAdapter
import com.techmania.expensetracker.ui.common.CategoryVisuals
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@AndroidEntryPoint
class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DashboardViewModel by viewModels()
    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    private lateinit var categoryAdapter: CategoryTotalAdapter
    private lateinit var transactionAdapter: TransactionAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerViews()
        setupPieChart()

        binding.fabAddTransaction.setOnClickListener {
            findNavController().navigate(R.id.action_dashboard_to_addTransaction)
        }

        binding.swipeRefresh.setOnRefreshListener {
            // Data is already reactive via Flow; this just gives the user a
            // deliberate "refreshed" affordance in case an SMS was just missed.
            binding.swipeRefresh.isRefreshing = false
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state -> render(state) }
            }
        }
    }

    private fun setupRecyclerViews() {
        categoryAdapter = CategoryTotalAdapter()
        binding.recyclerCategoryLegend.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = categoryAdapter
        }

        transactionAdapter = TransactionAdapter(onClick = { transaction ->
            findNavController().navigate(
                DashboardFragmentDirections.actionDashboardToAddTransaction(transaction.id)
            )
        })
        binding.recyclerRecentTransactions.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = transactionAdapter
        }
    }

    private fun setupPieChart() {
        binding.pieChart.apply {
            description.isEnabled = false
            legend.isEnabled = false
            setUsePercentValues(true)
            setDrawEntryLabels(false)
            setHoleColor(Color.TRANSPARENT)
            setTransparentCircleAlpha(0)
            holeRadius = 62f
            setCenterTextColor(ContextCompat.getColor(requireContext(), R.color.on_surface))
        }
    }

    private fun render(state: DashboardUiState) {
        binding.textTotalSpent.text = currencyFormat.format(state.totalSpentThisMonth)

        val hasSpending = state.categoryTotals.isNotEmpty()
        binding.textNoSpending.visibility = if (hasSpending) View.GONE else View.VISIBLE
        binding.pieChart.visibility = if (hasSpending) View.VISIBLE else View.GONE

        if (hasSpending) {
            val entries = state.categoryTotals.map { PieEntry(it.total.toFloat(), it.category) }
            val colors = state.categoryTotals.map { CategoryVisuals.colorFor(it.category) }

            val dataSet = PieDataSet(entries, "").apply {
                this.colors = colors
                sliceSpace = 2f
                setDrawValues(false)
            }
            binding.pieChart.data = PieData(dataSet)
            binding.pieChart.centerText = currencyFormat.format(state.totalSpentThisMonth)
            binding.pieChart.invalidate()

            categoryAdapter.submitList(state.categoryTotals, state.totalSpentThisMonth)
        }

        transactionAdapter.submitList(state.recentTransactions)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
