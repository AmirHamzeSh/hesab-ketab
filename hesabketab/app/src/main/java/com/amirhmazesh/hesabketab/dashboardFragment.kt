package com.amirhmazesh.hesabketab

import android.content.Intent
import java.util.Calendar
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import com.amirhmazesh.hesabketab.database.AppDatabase
import com.amirhmazesh.hesabketab.database.CategoryExpense
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.utils.ColorTemplate
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale

class dashboardFragment : Fragment() {
    private lateinit var appDb: AppDatabase // پایگاه داده
    private lateinit var tvIncome_month: TextView
    private lateinit var tvExpense_month: TextView
    private lateinit var tvSummaryTitle_month: TextView
    private lateinit var expenseChart_month: BarChart
    private var startDate: Long = 0
    private var endDate: Long = 0

    private lateinit var tvIncome_year: TextView
    private lateinit var tvExpense_year: TextView
    private lateinit var tvSummaryTitle_year: TextView
    private lateinit var expenseChart_year: BarChart

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        var rootview =  inflater.inflate(R.layout.fragment_dashboard, container, false)
        appDb = AppDatabase.getDatabase(requireContext())


        tvIncome_month = rootview.findViewById(R.id.tv_income_month)
        tvExpense_month = rootview.findViewById(R.id.tv_expense_month)
        tvSummaryTitle_month = rootview.findViewById(R.id.tv_summary_title_month)
        expenseChart_month = rootview.findViewById(R.id.expense_chart_month)

        tvIncome_year = rootview.findViewById(R.id.tv_income_year)
        tvExpense_year = rootview.findViewById(R.id.tv_expense_year)
        tvSummaryTitle_year = rootview.findViewById(R.id.tv_summary_title_year)
        expenseChart_year = rootview.findViewById(R.id.expense_chart_year)

        rootview.findViewById<Button>(R.id.btn_add_income).setOnClickListener { openAddTransactionPage("income") }
        rootview.findViewById<Button>(R.id.btn_add_expense).setOnClickListener { openAddTransactionPage("expense") }


        startDate = LocalDate.now().withDayOfMonth(1).toEpochDay()
        endDate = LocalDate.now().toEpochDay()

        setupBarCharts(expenseChart_month,"این ماه هزینه ای نداشته اید. ")
        observeDashboardData(tvIncome_month,tvExpense_month,tvSummaryTitle_month,"ماه")
        observeChartsData(expenseChart_month)

        startDate = LocalDate.now().withDayOfYear(1).toEpochDay()
        endDate = LocalDate.now().withDayOfYear(365).toEpochDay()

        setupBarCharts(expenseChart_year,"امسال هزینه ای نداشته اید.")
        observeDashboardData(tvIncome_year,tvExpense_year,tvSummaryTitle_year,"سال")
        observeChartsData(expenseChart_year)

        // Inflate the layout for this fragment
        return rootview
    }

    private fun observeDashboardData(tvIncome: TextView,tvExpense:TextView, tvSummaryTitle:TextView,timescope:String) {

        viewLifecycleOwner.lifecycleScope.launch {
            // تعریف Flow ها از DAO
            val incomeFlow = appDb.transactionDao().getIncomeForPeriod(startDate, endDate)
            val expenseFlow = appDb.transactionDao().getExpenseForPeriod(startDate, endDate)

            combine(incomeFlow, expenseFlow) { income, expense ->

                val totalIncome = income ?: 0.0
                val totalExpense = expense ?: 0.0

                Pair(totalIncome, totalExpense)
            }.collect { (incomeValue, expenseValue) ->

                tvIncome.text = "درآمد: %,.0f".format(incomeValue)
                tvExpense.text = "هزینه: %,.0f".format(expenseValue)
                val balance  = updateBalance(incomeValue, expenseValue)
                tvSummaryTitle.text = "مانده $timescope: $balance"
            }

        }
    }

    private fun updateBalance(income: Double, expense: Double): String {
        val balance = income - expense
        if (balance<0)
            return "%,.0f-".format(-balance)
        else
            return "%,.0f+".format(balance)
    }

    private fun setupBarCharts(chart: BarChart , noDataText: String) {
        // تنظیمات نمودار هزینه
        chart.description.isEnabled = false
        chart.legend.isEnabled = false
        chart.setDrawValueAboveBar(true)
        chart.xAxis.position = XAxis.XAxisPosition.BOTTOM
        chart.xAxis.setDrawGridLines(false)
        chart.axisLeft.setDrawGridLines(false)
        chart.axisRight.isEnabled = false
        chart.setFitBars(true)
        chart.isDragEnabled = false
        chart.setNoDataText(noDataText)
    }

    private fun observeChartsData(expenseChart: BarChart) {
        viewLifecycleOwner.lifecycleScope.launch {
            appDb.transactionDao().getExpensesByCategory(startDate, endDate).collect { expenses ->
                updateBarChart(expenseChart, expenses, "هزینه‌ها", ColorTemplate.MATERIAL_COLORS)
            }
        }
    }
    private fun updateBarChart(chart: BarChart, data: List<CategoryExpense>, label: String, colors: IntArray) {
        if (data.isEmpty()) {
            chart.clear()
            chart.invalidate()
            return
        }

        val entries = ArrayList<BarEntry>()
        val labels = ArrayList<String>()
        data.forEachIndexed { index, item ->
            entries.add(BarEntry(index.toFloat(), item.totalAmount.toFloat()))
            labels.add(item.category)
        }

        val dataSet = BarDataSet(entries, label)
        dataSet.colors = colors.toList()
        dataSet.valueTextSize = 12f

        chart.data = BarData(dataSet)
        chart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        chart.xAxis.labelCount = labels.size
        chart.animateY(1000)
        chart.invalidate()
    }

    private fun openAddTransactionPage(type: String){
        val intent = Intent(requireContext(), AddTransactionActivity::class.java)
        intent.putExtra("type", type)
        startActivity(intent)
    }

}