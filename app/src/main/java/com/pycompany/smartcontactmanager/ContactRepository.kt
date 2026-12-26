package com.pycompany.smartcontactmanager

import kotlinx.coroutines.flow.Flow

class ContactRepository(private val dao: ContactDao) {

    suspend fun insert(contact: Contact) {
        dao.insert(contact)
    }

    suspend fun update(contact: Contact) {
        dao.update(contact)
    }

    suspend fun delete(contact: Contact) {
        dao.delete(contact)
    }

    fun getContacts(
        query: String,
        sort: String
    ): Flow<List<Contact>> {
        return when (sort) {
            "Last Name" -> dao.sortByLastName(query)
            "Date Added" -> dao.sortByDate(query)
            else -> dao.sortByFirstName(query)
        }
    }
}