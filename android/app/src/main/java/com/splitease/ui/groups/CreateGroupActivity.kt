package com.splitease.ui.groups

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.splitease.databinding.ActivityCreateGroupBinding
import com.splitease.viewmodel.GroupViewModel

class CreateGroupActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateGroupBinding
    private val viewModel: GroupViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateGroupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        observeViewModel()
    }

    private fun setupUI() {
        binding.toolbar.setNavigationOnClickListener { finish() }

        // Category spinner
        val categories = listOf("General", "Trip/Travel", "Home", "Couple", "Work", "Other")
        val categoryValues = listOf("general", "travel", "home", "couple", "work", "other")
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, categories)
        binding.spinnerCategory.adapter = adapter

        binding.btnCreate.setOnClickListener {
            val name = binding.etGroupName.editText?.text.toString().trim()
            val description = binding.etDescription.editText?.text.toString().trim()
            val categoryIndex = binding.spinnerCategory.selectedItemPosition
            val category = categoryValues[categoryIndex]

            if (name.isEmpty()) {
                binding.etGroupName.error = "Group name is required"
                return@setOnClickListener
            }

            viewModel.createGroup(
                name = name,
                description = if (description.isNotEmpty()) description else null,
                category = category
            )
        }
    }

    private fun observeViewModel() {
        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnCreate.isEnabled = !isLoading
        }

        viewModel.createResult.observe(this) { result ->
            result.onSuccess { group ->
                Toast.makeText(this, "Group '${group.name}' created!", Toast.LENGTH_SHORT).show()
                finish()
            }.onFailure { error ->
                Toast.makeText(this, error.message ?: "Failed to create group", Toast.LENGTH_LONG).show()
            }
        }
    }
}
