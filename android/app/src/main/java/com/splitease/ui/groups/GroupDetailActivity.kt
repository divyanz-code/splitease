package com.splitease.ui.groups

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.splitease.R
import com.splitease.databinding.ActivityGroupDetailBinding
import com.splitease.ui.expenses.AddExpenseActivity
import com.splitease.ui.expenses.ExpenseAdapter
import com.splitease.viewmodel.ExpenseViewModel
import com.splitease.viewmodel.GroupViewModel
import java.text.NumberFormat
import java.util.Locale

class GroupDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGroupDetailBinding
    private val groupViewModel: GroupViewModel by viewModels()
    private val expenseViewModel: ExpenseViewModel by viewModels()
    private lateinit var expenseAdapter: ExpenseAdapter
    private var groupId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGroupDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        groupId = intent.getIntExtra("group_id", -1)
        val groupName = intent.getStringExtra("group_name") ?: "Group"

        if (groupId == -1) {
            finish()
            return
        }

        binding.tvGroupTitle.text = groupName
        binding.toolbar.setNavigationOnClickListener { finish() }

        setupRecyclerView()
        setupUI()
        observeViewModels()
        loadData()
    }

    private fun setupUI() {
        binding.fabAddExpense.setOnClickListener {
            val intent = Intent(this, AddExpenseActivity::class.java)
            intent.putExtra("group_id", groupId)
            startActivity(intent)
        }

        binding.btnAddMember.setOnClickListener {
            showAddMemberDialog()
        }

        binding.swipeRefresh.setOnRefreshListener { loadData() }
    }

    private fun setupRecyclerView() {
        expenseAdapter = ExpenseAdapter()
        binding.rvExpenses.apply {
            layoutManager = LinearLayoutManager(this@GroupDetailActivity)
            adapter = expenseAdapter
        }
    }

    private fun showAddMemberDialog() {
        val input = android.widget.EditText(this).apply {
            hint = "Enter username"
            setPadding(50, 30, 50, 30)
        }
        AlertDialog.Builder(this, R.style.Theme_SplitEase)
            .setTitle("Add Member")
            .setView(input)
            .setPositiveButton("Add") { _, _ ->
                val username = input.text.toString().trim()
                if (username.isNotEmpty()) {
                    groupViewModel.addMember(groupId, username) { result ->
                        runOnUiThread {
                            result.onSuccess {
                                Toast.makeText(this, "Member added!", Toast.LENGTH_SHORT).show()
                                loadData()
                            }.onFailure { error ->
                                Toast.makeText(this, error.message, Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun observeViewModels() {
        // Group details
        groupViewModel.groupDetail.observe(this) { result ->
            result.onSuccess { group ->
                binding.tvGroupTitle.text = group.name
                binding.tvMemberCount.text = "${group.memberCount} members"
                // Show members
                group.members?.let { members ->
                    val memberNames = members.joinToString(", ") {
                        it.displayName ?: it.username ?: "Unknown"
                    }
                    binding.tvMembers.text = memberNames
                }
            }
        }

        // Expenses
        expenseViewModel.setGroupId(groupId)
        expenseViewModel.localExpenses.observe(this) { expenses ->
            if (expenses.isNullOrEmpty()) {
                binding.tvNoExpenses.visibility = View.VISIBLE
                binding.rvExpenses.visibility = View.GONE
            } else {
                binding.tvNoExpenses.visibility = View.GONE
                binding.rvExpenses.visibility = View.VISIBLE
                expenseAdapter.submitList(expenses)
            }
        }

        // Balances
        expenseViewModel.balances.observe(this) { result ->
            result.onSuccess { balanceResponse ->
                val formatter = NumberFormat.getCurrencyInstance(Locale.US)
                binding.tvTotalExpenses.text = formatter.format(balanceResponse.totalExpenses)

                // Show simplified debts
                val debts = balanceResponse.simplifiedDebts
                if (debts.isNotEmpty()) {
                    val debtText = debts.joinToString("\n") { debt ->
                        "${debt.fromUserName} owes ${debt.toUserName} ${formatter.format(debt.amount)}"
                    }
                    binding.tvDebts.text = debtText
                    binding.tvDebts.visibility = View.VISIBLE
                } else {
                    binding.tvDebts.text = "All settled up! ✓"
                    binding.tvDebts.visibility = View.VISIBLE
                }
            }
        }

        expenseViewModel.isLoading.observe(this) { isLoading ->
            binding.swipeRefresh.isRefreshing = isLoading
        }
    }

    private fun loadData() {
        groupViewModel.getGroupDetail(groupId)
        expenseViewModel.refreshExpenses(groupId)
        expenseViewModel.loadGroupBalances(groupId)
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }
}
