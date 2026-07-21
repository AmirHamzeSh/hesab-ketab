package com.amirhmazesh.hesabketab

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.NumberPicker
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.amirhmazesh.hesabketab.database.AppDatabase
import com.amirhmazesh.hesabketab.database.CategoryExpense
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class DashboardFragment : Fragment() {
    private lateinit var appDb: AppDatabase
    
    private lateinit var tvTotalBalance: TextView
    private lateinit var tvSummaryTitleMonth: TextView
    private lateinit var tvSummaryTitleYear: TextView
    private lateinit var tvIncomeMonth: TextView
    private lateinit var tvExpenseMonth: TextView
    private lateinit var expenseChartMonth: BarChart

    private lateinit var tvIncomeYear: TextView
    private lateinit var tvExpenseYear: TextView
    private lateinit var expenseChartYear: BarChart

    private var selectedYear: Int = 0
    private var selectedMonth: Int = 0
    private var selectedYearForYearly: Int = 0
    private var monthDataJob: Job? = null
    private var monthChartJob: Job? = null
    private var yearDataJob: Job? = null
    private var yearChartJob: Job? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val rootview = inflater.inflate(R.layout.fragment_dashboard, container, false)
        appDb = AppDatabase.getDatabase(requireContext())

        // Initialize Views
        tvTotalBalance = rootview.findViewById(R.id.tv_total_balance)
        tvSummaryTitleMonth = rootview.findViewById(R.id.tv_summary_title_month)
        tvSummaryTitleYear = rootview.findViewById(R.id.tv_summary_title_year)
        tvIncomeMonth = rootview.findViewById(R.id.tv_income_month)
        tvExpenseMonth = rootview.findViewById(R.id.tv_expense_month)
        expenseChartMonth = rootview.findViewById(R.id.expense_chart_month)

        tvIncomeYear = rootview.findViewById(R.id.tv_income_year)
        tvExpenseYear = rootview.findViewById(R.id.tv_expense_year)
        expenseChartYear = rootview.findViewById(R.id.expense_chart_year)

        rootview.findViewById<Button>(R.id.btn_add_income).setOnClickListener { openAddTransactionPage("income") }
        rootview.findViewById<Button>(R.id.btn_add_expense).setOnClickListener { openAddTransactionPage("expense") }
        rootview.findViewById<ImageButton>(R.id.btn_change_month).setOnClickListener { showMonthYearPicker() }
        rootview.findViewById<ImageButton>(R.id.btn_change_year).setOnClickListener { showYearPicker() }

        setupBarChart(expenseChartMonth, "هزینه‌ای در این ماه ثبت نشده")
        setupBarChart(expenseChartYear, "هزینه‌ای در این سال ثبت نشده")

        loadData()

        return rootview
    }

    private fun loadData() {
        val (currentYear, currentMonth, _) = DateHelper.getCurrentPersianDate()
        selectedYear = currentYear
        selectedMonth = currentMonth
        selectedYearForYearly = currentYear

        observeTotalBalance()
        loadMonthData(selectedYear, selectedMonth)
        loadYearData(selectedYearForYearly)
    }

    private fun loadYearData(year: Int) {
        yearDataJob?.cancel()
        yearChartJob?.cancel()

        val startOfYear = DateHelper.persianToEpochDay(year, 1, 1)
        val endOfYear = DateHelper.persianToEpochDay(year, 12, 31)

        tvSummaryTitleYear.text = "خلاصه سال $year"

        yearDataJob = observeDashboardData(startOfYear, endOfYear, tvIncomeYear, tvExpenseYear)
        yearChartJob = observeChartsData(startOfYear, endOfYear, expenseChartYear)
    }

    private fun loadMonthData(year: Int, month: Int) {
        monthDataJob?.cancel()
        monthChartJob?.cancel()

        val startOfMonth = DateHelper.persianToEpochDay(year, month, 1)
        val endOfMonth = DateHelper.persianToEpochDay(year, month, 31)

        val monthName = getPersianMonthName(month)
        tvSummaryTitleMonth.text = "خلاصه $monthName $year"

        monthDataJob = observeDashboardData(startOfMonth, endOfMonth, tvIncomeMonth, tvExpenseMonth)
        monthChartJob = observeChartsData(startOfMonth, endOfMonth, expenseChartMonth)
    }

    private fun showMonthYearPicker() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_month_year_picker, null)
        val yearPicker = dialogView.findViewById<NumberPicker>(R.id.year_picker)
        val monthPicker = dialogView.findViewById<NumberPicker>(R.id.month_picker)

        yearPicker.minValue = 1400
        yearPicker.maxValue = 1500
        yearPicker.value = selectedYear

        monthPicker.minValue = 1
        monthPicker.maxValue = 12
        monthPicker.value = selectedMonth
        monthPicker.displayedValues = arrayOf(
            "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
            "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
        )

        AlertDialog.Builder(requireContext())
            .setTitle("انتخاب ماه و سال")
            .setView(dialogView)
            .setPositiveButton("تایید") { _, _ ->
                selectedYear = yearPicker.value
                selectedMonth = monthPicker.value
                loadMonthData(selectedYear, selectedMonth)
            }
            .setNegativeButton("انصراف", null)
            .show()
    }

    private fun showYearPicker() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_month_year_picker, null)
        val yearPicker = dialogView.findViewById<NumberPicker>(R.id.year_picker)
        val monthPicker = dialogView.findViewById<NumberPicker>(R.id.month_picker)

        monthPicker.visibility = View.GONE
        
        yearPicker.minValue = 1400
        yearPicker.maxValue = 1500
        yearPicker.value = selectedYearForYearly

        AlertDialog.Builder(requireContext())
            .setTitle("انتخاب سال")
            .setView(dialogView)
            .setPositiveButton("تایید") { _, _ ->
                selectedYearForYearly = yearPicker.value
                loadYearData(selectedYearForYearly)
            }
            .setNegativeButton("انصراف", null)
            .show()
    }

    private fun getPersianMonthName(month: Int): String {
        val months = arrayOf(
            "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
            "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
        )
        return if (month in 1..12) months[month - 1] else ""
    }

    private fun observeTotalBalance() {
        viewLifecycleOwner.lifecycleScope.launch {
            val totalIncomeFlow = appDb.transactionDao().getTotalIncome()
            val totalExpenseFlow = appDb.transactionDao().getTotalExpense()

            combine(totalIncomeFlow, totalExpenseFlow) { income, expense ->
                (income ?: 0.0) - (expense ?: 0.0)
            }.collect { balance ->
                tvTotalBalance.text = "%,.0f تومان".format(balance)
                if (balance >= 0) {
                    tvTotalBalance.setTextColor(ContextCompat.getColor(requireContext(), R.color.income_green))
                } else {
                    tvTotalBalance.setTextColor(ContextCompat.getColor(requireContext(), R.color.expense_red))
                }
            }
        }
    }

    private fun observeDashboardData(start: Long, end: Long, tvIncome: TextView, tvExpense: TextView): Job {
        return viewLifecycleOwner.lifecycleScope.launch {
            val incomeFlow = appDb.transactionDao().getIncomeForPeriod(start, end)
            val expenseFlow = appDb.transactionDao().getExpenseForPeriod(start, end)

            combine(incomeFlow, expenseFlow) { income, expense ->
                Pair(income ?: 0.0, expense ?: 0.0)
            }.collect { (incomeValue, expenseValue) ->
                tvIncome.text = "%,.0f تومان".format(incomeValue)
                tvExpense.text = "%,.0f تومان".format(expenseValue)
            }
        }
    }

    private fun observeChartsData(start: Long, end: Long, chart: BarChart): Job {
        return viewLifecycleOwner.lifecycleScope.launch {
            appDb.transactionDao().getExpensesByCategory(start, end).collect { expenses ->
                updateBarChart(chart, expenses)
            }
        }
    }

    private fun setupBarChart(chart: BarChart, noDataText: String) {
        chart.apply {
            description.isEnabled = false
            legend.isEnabled = false
            setDrawValueAboveBar(true)
            xAxis.position = XAxis.XAxisPosition.BOTTOM
            xAxis.setDrawGridLines(false)
            xAxis.granularity = 1f
            axisLeft.setDrawGridLines(false)
            axisLeft.axisMinimum = 0f
            axisRight.isEnabled = false
            setFitBars(true)
            setNoDataText(noDataText)
            setNoDataTextColor(ContextCompat.getColor(requireContext(), R.color.gray_text))
            animateY(1000)
        }
    }

    private fun updateBarChart(chart: BarChart, data: List<CategoryExpense>) {
        if (data.isEmpty()) {
            chart.clear()
            chart.invalidate()
            return
        }

        val entries = data.mapIndexed { index, item ->
            BarEntry(index.toFloat(), item.totalAmount.toFloat())
        }

        val dataSet = BarDataSet(entries, "هزینه‌ها")
        dataSet.colors = listOf(
            ContextCompat.getColor(requireContext(), R.color.primary),
            ContextCompat.getColor(requireContext(), R.color.secondary),
            ContextCompat.getColor(requireContext(), R.color.income_green),
            ContextCompat.getColor(requireContext(), R.color.expense_red)
        )
        dataSet.valueTextSize = 10f
        dataSet.valueFormatter = object : com.github.mikephil.charting.formatter.ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                return "%,.0f".format(value)
            }
        }

        chart.data = BarData(dataSet)
        chart.xAxis.valueFormatter = IndexAxisValueFormatter(data.map { it.category })
        chart.xAxis.labelCount = data.size
        chart.invalidate()
    }

    private fun openAddTransactionPage(type: String) {
        val intent = Intent(requireContext(), AddTransactionActivity::class.java)
        intent.putExtra("type", type)
        startActivity(intent)
    }
}
