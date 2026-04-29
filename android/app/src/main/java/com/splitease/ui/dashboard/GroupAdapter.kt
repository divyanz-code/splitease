package com.splitease.ui.dashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.splitease.R
import com.splitease.data.local.entities.GroupEntity
import com.splitease.databinding.ItemGroupBinding

class GroupAdapter(
    private val onGroupClick: (GroupEntity) -> Unit
) : ListAdapter<GroupEntity, GroupAdapter.GroupViewHolder>(GroupDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GroupViewHolder {
        val binding = ItemGroupBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return GroupViewHolder(binding)
    }

    override fun onBindViewHolder(holder: GroupViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class GroupViewHolder(
        private val binding: ItemGroupBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(group: GroupEntity) {
            binding.tvGroupName.text = group.name
            binding.tvGroupDescription.text = group.description ?: "No description"
            binding.tvMemberCount.text = "${group.memberCount} members"

            // Category icon
            val iconRes = when (group.category) {
                "trip", "travel" -> R.drawable.ic_travel
                "home" -> R.drawable.ic_home
                "couple" -> R.drawable.ic_couple
                else -> R.drawable.ic_group
            }
            binding.ivCategoryIcon.setImageResource(iconRes)

            // Category color
            val colorRes = when (group.category) {
                "trip", "travel" -> R.color.cat_travel
                "home" -> R.color.cat_rent
                "couple" -> R.color.cat_entertainment
                else -> R.color.primary
            }
            binding.ivCategoryIcon.setColorFilter(
                binding.root.context.getColor(colorRes)
            )

            binding.root.setOnClickListener { onGroupClick(group) }
        }
    }

    class GroupDiffCallback : DiffUtil.ItemCallback<GroupEntity>() {
        override fun areItemsTheSame(oldItem: GroupEntity, newItem: GroupEntity) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: GroupEntity, newItem: GroupEntity) =
            oldItem == newItem
    }
}
