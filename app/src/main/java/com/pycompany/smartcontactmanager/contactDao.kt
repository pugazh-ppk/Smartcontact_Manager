package com.pycompany.smartcontactmanager

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactDao {

    @Insert
    suspend fun insert(contact: Contact)

    @Update
    suspend fun update(contact: Contact)

    @Delete
    suspend fun delete(contact: Contact)

    @Query("""
        SELECT * FROM contacts
        WHERE firstName LIKE '%' || :query || '%'
           OR lastName LIKE '%' || :query || '%'
           OR phone LIKE '%' || :query || '%'
           OR category LIKE '%' || :query || '%'
        ORDER BY firstName COLLATE NOCASE ASC
    """)
    fun sortByFirstName(query: String): Flow<List<Contact>>

    @Query("""
        SELECT * FROM contacts
        WHERE firstName LIKE '%' || :query || '%'
           OR lastName LIKE '%' || :query || '%'
           OR phone LIKE '%' || :query || '%'
           OR category LIKE '%' || :query || '%'
        ORDER BY lastName COLLATE NOCASE ASC
    """)
    fun sortByLastName(query: String): Flow<List<Contact>>

    @Query("""
        SELECT * FROM contacts
        WHERE firstName LIKE '%' || :query || '%'
           OR lastName LIKE '%' || :query || '%'
           OR phone LIKE '%' || :query || '%'
           OR category LIKE '%' || :query || '%'
        ORDER BY createdAt DESC
    """)
    fun sortByDate(query: String): Flow<List<Contact>>
}