package com.splitease.ui.dashboard

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.splitease.databinding.ActivityMainBinding
import com.splitease.ui.auth.LoginActivity
import com.splitease.ui.groups.CreateGroupActivity
import com.splitease.ui.groups.GroupDetailActivity
import com.splitease.viewmodel.AuthViewModel
import com.splitease.viewmodel.ExpenseViewModel
import com.splitease.viewmodel.GroupViewModel
import java.text.NumberFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val authViewModel: AuthViewModel by viewModels()
    private val groupViewModel: GroupViewModel by viewModels()
    private val expenseViewModel: ExpenseViewModel by viewModels()
    private lateinit var groupAdapter: GroupAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        setupRecyclerView()
        observeViewModels()
        loadData()
    }

    private fun setupUI() {
        // Welcome text
        val displayName = authViewModel.tokenManager.displayName ?: "User"
        binding.tvWelcome.text = "Hello, $displayName 👋"

        // FAB - Create Group
        binding.fabCreateGroup.setOnClickListener {
            startActivity(Intent(this, CreateGroupActivity::class.java))
        }

        // Logout
        binding.btnLogout.setOnClickListener {
            authViewModel.logout()
            startActivity(Intent(this, LoginActivity::class.java))
            finishAffinity()
        }

        // Swipe refresh
        binding.swipeRefresh.setOnRefreshListener {
            loadData()
        }
        binding.swipeRefresh.setColorSchemeResources(
            android.R.color.holo_green_light,
            android.R.color.holo_blue_light
        )
    }

    private fun setupRecyclerView() {
        groupAdapter = GroupAdapter { group ->
            val intent = Intent(this, GroupDetailActivity::class.java)
            intent.putExtra("group_id", group.id)
            intent.putExtra("group_name", group.name)
            startActivity(intent)
        }
        binding.rvGroups.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = groupAdapter
        }
    }

    private fun observeViewModels() {
        // Observe local groups (offline-first)
        groupViewModel.localGroups.observe(this) { groups ->
            if (groups.isNullOrEmpty()) {
                binding.tvNoGroups.visibility = View.VISIBLE
                binding.rvGroups.visibility = View.GONE
            } else {
                binding.tvNoGroups.visibility = View.GONE
                binding.rvGroups.visibility = View.VISIBLE
                groupAdapter.submitList(groups)
            }
        }

        groupViewModel.isLoading.observe(this) { isLoading ->
            binding.swipeRefresh.isRefreshing = isLoading
        }

        groupViewModel.refreshResult.observe(this) { result ->
            result.onFailure { error ->
                Toast.makeText(this, "Failed to refresh: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        }

        // Overall balances
        expenseViewModel.overallBalances.observe(this) { result ->
            result.onSuccess { balances ->
                val formatter = NumberFormat.getCurrencyInstance(Locale.US)
                binding.tvOwedToYou.text = formatter.format(balances.totalOwedToYou)
                binding.tvYouOwe.text = formatter.format(balances.totalYouOwe)

                val net = balances.netBalance
                binding.tvNetBalance.text = formatter.format(kotlin.math.abs(net))
                if (net >= 0) {
                    binding.tvNetLabel.text = "You are owed overall"
                    binding.tvNetBalance.setTextColor(getColor(com.splitease.R.color.positive))
                } else {
                    binding.tvNetLabel.text = "You owe overall"
                    binding.tvNetBalance.setTextColor(getColor(com.splitease.R.color.negative))
                }
            }.onFailure {
                // Silent fail for balances - not critical
            }
        }
    }

    private fun loadData() {
        groupViewModel.refreshGroups()
        expenseViewModel.loadOverallBalances()
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }
}
