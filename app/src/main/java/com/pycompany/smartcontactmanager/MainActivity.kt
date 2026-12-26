package com.pycompany.smartcontactmanager

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.pycompany.smartcontactmanager.databinding.ActivityMainBinding
import com.pycompany.smartcontactmanager.databinding.DialogContactBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: ContactAdapter

    private val viewModel: ContactViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupButtons()
        setupSearch()
        observeContacts()
    }

    private fun setupRecyclerView() {
        adapter = ContactAdapter(
            onEdit = { contact ->
                showContactDialog(contact)
            },
            onDelete = { contact ->
                showDeleteDialog(contact)
            }
        )

        binding.rvContacts.layoutManager =
            LinearLayoutManager(this)

        binding.rvContacts.adapter = adapter
    }

    private fun setupButtons() {
        binding.btnAddContact.setOnClickListener {
            showContactDialog()
        }
    }

    private fun setupSearch() {
        binding.etSearch.doAfterTextChanged { text ->
            viewModel.search(text?.toString().orEmpty())
        }
    }

    private fun observeContacts() {
        viewModel.contacts.observe(this) { contacts ->

            adapter.submitList(contacts)

            binding.tvEmpty.visibility =
                if (contacts.isEmpty()) View.VISIBLE
                else View.GONE
        }
    }

    private fun showContactDialog(
        contact: Contact? = null
    ) {
        val dialogBinding = DialogContactBinding.inflate(
            LayoutInflater.from(this)
        )

        if (contact != null) {
            dialogBinding.etFirstName.setText(contact.firstName)
            dialogBinding.etLastName.setText(contact.lastName)
            dialogBinding.etPhone.setText(contact.phone)
            dialogBinding.etCategory.setText(contact.category)
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle(
                if (contact == null) "Add Contact"
                else "Edit Contact"
            )
            .setView(dialogBinding.root)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save", null)
            .create()

        dialog.setOnShowListener {

            dialog.getButton(
                AlertDialog.BUTTON_POSITIVE
            ).setOnClickListener {

                val firstName = dialogBinding.etFirstName
                    .text.toString().trim()

                val lastName = dialogBinding.etLastName
                    .text.toString().trim()

                val phone = dialogBinding.etPhone
                    .text.toString().trim()

                val category = dialogBinding.etCategory
                    .text.toString().trim()

                if (firstName.isBlank()) {
                    dialogBinding.etFirstName.error =
                        "Enter first name"
                    return@setOnClickListener
                }

                if (phone.isBlank()) {
                    dialogBinding.etPhone.error =
                        "Enter phone number"
                    return@setOnClickListener
                }

                if (contact == null) {

                    val newContact = Contact(
                        firstName = firstName,
                        lastName = lastName,
                        phone = phone,
                        category = category.ifBlank { "Other" }
                    )

                    viewModel.insert(newContact)

                    Toast.makeText(
                        this,
                        "Contact added",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {

                    val updatedContact = contact.copy(
                        firstName = firstName,
                        lastName = lastName,
                        phone = phone,
                        category = category.ifBlank { "Other" }
                    )

                    viewModel.update(updatedContact)

                    Toast.makeText(
                        this,
                        "Contact updated",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                dialog.dismiss()
            }
        }

        dialog.show()
    }

    private fun showDeleteDialog(contact: Contact) {

        AlertDialog.Builder(this)
            .setTitle("Delete Contact")
            .setMessage(
                "Are you sure you want to delete " +
                    "${contact.firstName} ${contact.lastName}?"
            )
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete") { _, _ ->

                viewModel.delete(contact)

                Toast.makeText(
                    this,
                    "Contact deleted",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .show()
    }
}