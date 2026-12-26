package com.pycompany.smartcontactmanager

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.pycompany.smartcontactmanager.databinding.ItemContactBinding

class ContactAdapter(
    private val onEdit: (Contact) -> Unit,
    private val onDelete: (Contact) -> Unit
) : ListAdapter<Contact, ContactAdapter.ContactViewHolder>(DiffCallback()) {

    inner class ContactViewHolder(
        private val binding: ItemContactBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(contact: Contact) {
            binding.tvName.text =
                "${contact.firstName} ${contact.lastName}"

            binding.tvPhone.text = contact.phone
            binding.tvCategory.text = contact.category

            binding.tvInitials.text =
                "${contact.firstName.take(1)}${contact.lastName.take(1)}"
                    .uppercase()

            binding.btnEdit.setOnClickListener {
                onEdit(contact)
            }

            binding.btnDelete.setOnClickListener {
                onDelete(contact)
            }
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ContactViewHolder {
        val binding = ItemContactBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ContactViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ContactViewHolder,
        position: Int
    ) {
        holder.bind(getItem(position))
    }

    class DiffCallback : DiffUtil.ItemCallback<Contact>() {

        override fun areItemsTheSame(
            oldItem: Contact,
            newItem: Contact
        ): Boolean = oldItem.id == newItem.id

        override fun areContentsTheSame(
            oldItem: Contact,
            newItem: Contact
        ): Boolean = oldItem == newItem
    }
}