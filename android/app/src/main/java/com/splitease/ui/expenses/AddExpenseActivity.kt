package com.splitease.ui.expenses

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.splitease.databinding.ActivityAddExpenseBinding
import com.splitease.data.remote.dto.CreateExpenseRequest
import com.splitease.viewmodel.ExpenseViewModel

class AddExpenseActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddExpenseBinding
    private val viewModel: ExpenseViewModel by viewModels()
    private var groupId: Int = -1
    private var selectedSplitType = "equal"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddExpenseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        groupId = intent.getIntExtra("group_id", -1)
        if (groupId == -1) {
            finish()
            return
        }

        setupUI()
        observeViewModel()
    }

    private fun setupUI() {
        binding.toolbar.setNavigationOnClickListener { finish() }

        // Category spinner
        val categories = listOf("General", "Food & Drink", "Transport", "Entertainment",
            "Shopping", "Utilities", "Rent", "Travel")
        val categoryValues = listOf("general", "food", "transport", "entertainment",
            "shopping", "utilities", "rent", "travel")
        binding.spinnerCategory.adapter =
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, categories)

        // Split type spinner
        val splitTypes = listOf("Split Equally", "Split Unequally", "Split by Percentage")
        val splitValues = listOf("equal", "unequal", "percentage")
        binding.spinnerSplitType.adapter =
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, splitTypes)

        binding.spinnerSplitType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, pos: Int, id: Long) {
                selectedSplitType = splitValues[pos]
                binding.layoutCustomSplit.visibility =
                    if (selectedSplitType != "equal") View.VISIBLE else View.GONE
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        binding.btnSave.setOnClickListener {
            val amount = binding.etAmount.editText?.text.toString().toDoubleOrNull()
            val description = binding.etDescription.editText?.text.toString().trim()
            val notes = binding.etNotes.editText?.text.toString().trim()
            val categoryIndex = binding.spinnerCategory.selectedItemPosition

            if (amount == null || amount <= 0) {
                binding.etAmount.error = "Valid amount is required"
                return@setOnClickListener
            }
            if (description.isEmpty()) {
                binding.etDescription.error = "Description is required"
                return@setOnClickListener
            }

            val request = CreateExpenseRequest(
                amount = amount,
                description = description,
                category = categoryValues[categoryIndex],
                splitType = selectedSplitType,
                notes = if (notes.isNotEmpty()) notes else null
            )

            viewModel.addExpense(groupId, request)
        }
    }

    private fun observeViewModel() {
        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnSave.isEnabled = !isLoading
        }

        viewModel.addResult.observe(this) { result ->
            result.onSuccess { expense ->
                Toast.makeText(this, "Expense added: ${expense.description}", Toast.LENGTH_SHORT).show()
                finish()
            }.onFailure { error ->
                Toast.makeText(this, error.message ?: "Failed to add expense", Toast.LENGTH_LONG).show()
            }
        }
    }
}
