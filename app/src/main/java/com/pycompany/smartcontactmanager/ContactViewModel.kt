package com.pycompany.smartcontactmanager

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ContactViewModel(application: Application) :
    AndroidViewModel(application) {

    private val dao =
        ContactDatabase.getDatabase(application).contactDao()

    private val repository = ContactRepository(dao)

    private val searchQuery = MutableStateFlow("")
    private val sortOption = MutableStateFlow("First Name")

    val contacts: LiveData<List<Contact>> =
        combine(searchQuery, sortOption) { query, sort ->
            query to sort
        }.flatMapLatest { (query, sort) ->
            repository.getContacts(query, sort)
        }.asLiveData()

    fun insert(contact: Contact) {
        viewModelScope.launch {
            repository.insert(contact)
        }
    }

    fun update(contact: Contact) {
        viewModelScope.launch {
            repository.update(contact)
        }
    }

    fun delete(contact: Contact) {
        viewModelScope.launch {
            repository.delete(contact)
        }
    }

    fun search(query: String) {
        searchQuery.value = query.trim()
    }

    fun setSort(sort: String) {
        sortOption.value = sort
    }
}