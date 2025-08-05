package com.example.cashnest.ui

import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.cashnest.R
import com.example.cashnest.data.PreferencesManager
import com.example.cashnest.data.TransactionRepository
import com.example.cashnest.databinding.ActivityHomePageBinding
import com.example.cashnest.notification.NotificationManager
import com.example.cashnest.ui.adapters.RecentTransactionsAdapter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import com.github.mikephil.charting.formatter.ValueFormatter
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.utils.ColorTemplate


class HomePage : AppCompatActivity() {

    private lateinit var binding:ActivityHomePageBinding
    private lateinit var transactionRepository:TransactionRepository
    private lateinit var preferencesManager:PreferencesManager
    private lateinit var notificationManager: NotificationManager
    private lateinit var adapter:RecentTransactionsAdapter
    private val calendar = Calendar.getInstance()

    companion object {
        private const val NOTIFICATION_PERMISSION_REQUEST_CODE = 123
    }



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomePageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        transactionRepository = TransactionRepository(this)
        preferencesManager = PreferencesManager(this)
        notificationManager = NotificationManager(this)


        requestNotificationPermission()

        notificationManager.scheduleDailyReminder()

        setupBottomNavigation()
        setupMonthDisplay()
        setupSummaryCards()
        setupCategoryChart()

        val recent = findViewById<Button>(R.id.recenttransactions)

        recent.setOnClickListener {
            startActivity(Intent(this, TransactionsActivity::class.java))
        }




        binding.btnpreviousmonth.setOnClickListener {
            calendar.add(Calendar.MONTH, -1)
            updateDashboard()

        }

        binding.btnnextmonth.setOnClickListener {
            calendar.add(Calendar.MONTH, 1)
            updateDashboard()
        }
    }

    private fun requestNotificationPermission(){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
            if (ActivityCompat.checkSelfPermission(
                this,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
                ){
                ActivityCompat.requestPermissions(
                    this, arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                    NOTIFICATION_PERMISSION_REQUEST_CODE
                )
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == NOTIFICATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted, you can show notifications
                Toast.makeText(this, "Notification permission granted", Toast.LENGTH_SHORT).show()
            } else {
                // Permission denied, inform the user
                Toast.makeText(this, "Notification permission denied. You won't receive budget alerts.", Toast.LENGTH_LONG).show()
            }
        }
    }


    private fun setupBottomNavigation() {
        binding.bottomNavigation.selectedItemId = R.id.nav_dashboard
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_dashboard -> true
                R.id.nav_transactions -> {
                    startActivity(Intent(this, TransactionsActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.nav_budget -> {
                    startActivity(Intent(this, Budget::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                R.id.nav_settings -> {
                    startActivity(Intent(this, Setting::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    true
                }
                else -> false
            }
        }
    }

    private fun setupMonthDisplay() {
        val dateFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        binding.currentmonth.text = dateFormat.format(calendar.time)
    }

    private fun setupSummaryCards() {
        val currency = preferencesManager.getCurrency()
        val totalIncome = transactionRepository.getTotalIncomeForMonth(
            calendar.get(Calendar.MONTH), calendar.get(Calendar.YEAR)
        )
        val totalExpenses = transactionRepository.getTotalExpensesForMonth(
            calendar.get(Calendar.MONTH), calendar.get(Calendar.YEAR)
        )
        val balance = totalIncome - totalExpenses

        binding.tvIncomeAmount.text = String.format("%s %.2f", currency, totalIncome)
        binding.tvExpenseAmount.text = String.format("%s %.2f", currency, totalExpenses)
        binding.tvBalanceAmount.text = String.format("%s %.2f", currency, balance)

        // Budget progress
        val budget = preferencesManager.getBudget()
        if (budget.month == calendar.get(Calendar.MONTH) &&
            budget.year == calendar.get(Calendar.YEAR) &&
            budget.amount > 0) {

            val percentage = (totalExpenses / budget.amount) * 100
            binding.progressBudget.progress = percentage.toInt().coerceAtMost(100)
            binding.tvBudgetStatus.text = String.format(
                "%.1f%% of %s %.2f", percentage, currency, budget.amount
            )

            if (percentage >= 100) {
                binding.tvBudgetStatus.setTextColor(Color.RED)
            } else if (percentage >= 80) {
                binding.tvBudgetStatus.setTextColor(Color.parseColor("#FFA500")) // Orange
            } else {
                binding.tvBudgetStatus.setTextColor(Color.GREEN)
            }
        } else {
            binding.progressBudget.progress = 0
            binding.tvBudgetStatus.text = getString(R.string.no_budget_set_for_month)
            binding.tvBudgetStatus.setTextColor(Color.GRAY)
        }
    }

    private fun setupCategoryChart() {
        val month = calendar.get(Calendar.MONTH)
        val year = calendar.get(Calendar.YEAR)
        val expensesByCategory = transactionRepository.getExpensesByCategory(month, year)

        // Clear previous chart data
        binding.pieChart.clear()
        binding.pieChart.data = null

        if (expensesByCategory.isEmpty()) {
            binding.pieChart.setNoDataText(getString(R.string.no_expenses_this_month))
            binding.pieChart.invalidate()
            return
        }

        // Sort by descending value
        val sortedCategories = expensesByCategory.entries.sortedByDescending { it.value }

        val entries = ArrayList<PieEntry>()
        val colors = ArrayList<Int>()

        // Use a predefined color palette
        val colorPalette = listOf(
            Color.parseColor("#4CAF50"),  // Green
            Color.parseColor("#2196F3"),  // Blue
            Color.parseColor("#FFC107"),  // Amber
            Color.parseColor("#E91E63"),  // Pink
            Color.parseColor("#9C27B0"), // Purple
            Color.parseColor("#FF5722"),  // Deep Orange
            Color.parseColor("#795548"),  // Brown
            Color.parseColor("#607D8B")   // Blue Grey
        )

        sortedCategories.forEachIndexed { index, (category, amount) ->
            entries.add(PieEntry(amount.toFloat(), category))
            colors.add(colorPalette[index % colorPalette.size])
        }

        val dataSet = PieDataSet(entries, getString(R.string.expenses_by_category)).apply {
            this.colors = colors
            valueTextSize = 12f
            valueTextColor = Color.WHITE
            setValueFormatter(object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    return String.format("%.2f", value)
                }
            })
        }

        with(binding.pieChart) {
            data = PieData(dataSet)
            description.isEnabled = false
            legend.isEnabled = true
            legend.textSize = 12f
            setEntryLabelTextSize(12f)
            setEntryLabelColor(Color.BLACK)
            centerText = getString(R.string.expenses_by_category)
            setCenterTextSize(14f)
            setHoleColor(Color.TRANSPARENT)
            setTransparentCircleAlpha(0)

            // Animation
            animateY(1000)
            invalidate()
        }
    }
    private fun updateDashboard() {
        setupMonthDisplay()
        setupSummaryCards()
        setupCategoryChart()
        //setupRecentTransactions()
    }

    override fun onResume() {
        super.onResume()

        // Debug logging
        val budget = preferencesManager.getBudget()
        val calendar = Calendar.getInstance()
        val currentMonth = calendar.get(Calendar.MONTH)
        val currentYear = calendar.get(Calendar.YEAR)

        if (budget.month == currentMonth && budget.year == currentYear && budget.amount > 0) {
            val totalExpenses = transactionRepository.getTotalExpensesForMonth(currentMonth, currentYear)
            val budgetPercentage = (totalExpenses / budget.amount) * 100

            Log.d("MainActivity", "Budget: $totalExpenses / ${budget.amount} = $budgetPercentage%")
            Log.d("MainActivity", "Notifications enabled: ${preferencesManager.isNotificationEnabled()}")
        }

        updateDashboard()
        // Check budget and notify
        notificationManager.checkBudgetAndNotify()
    }
}