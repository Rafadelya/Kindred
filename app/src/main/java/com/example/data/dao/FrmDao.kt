package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FrmDao {

    // --- PERSONS ---
    @Query("SELECT * FROM persons WHERE archived = 0 ORDER BY favorite DESC, name ASC")
    fun getAllPersonsFlow(): Flow<List<Person>>

    @Query("SELECT * FROM persons ORDER BY name ASC")
    suspend fun getAllPersons(): List<Person>

    @Query("SELECT * FROM persons WHERE id = :id")
    fun getPersonByIdFlow(id: Int): Flow<Person?>

    @Query("SELECT * FROM persons WHERE id = :id")
    suspend fun getPersonById(id: Int): Person?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPerson(person: Person): Long

    @Update
    suspend fun updatePerson(person: Person)

    @Delete
    suspend fun deletePerson(person: Person)


    // --- CONTACT HISTORY ---
    @Query("SELECT * FROM contact_histories WHERE personId = :personId ORDER BY date DESC")
    fun getContactHistoriesForPersonFlow(personId: Int): Flow<List<ContactHistory>>

    @Query("SELECT * FROM contact_histories ORDER BY date DESC")
    fun getAllContactHistoriesFlow(): Flow<List<ContactHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContactHistory(history: ContactHistory): Long

    @Delete
    suspend fun deleteContactHistory(history: ContactHistory)


    // --- TOPICS ---
    @Query("SELECT * FROM topics WHERE personId = :personId ORDER BY importance DESC, title ASC")
    fun getTopicsForPersonFlow(personId: Int): Flow<List<Topic>>

    @Query("SELECT * FROM topics ORDER BY lastDiscussedAt DESC")
    fun getAllTopicsFlow(): Flow<List<Topic>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopic(topic: Topic): Long

    @Update
    suspend fun updateTopic(topic: Topic)

    @Delete
    suspend fun deleteTopic(topic: Topic)


    // --- INTERESTS ---
    @Query("SELECT * FROM interests WHERE personId = :personId ORDER BY strength DESC, name ASC")
    fun getInterestsForPersonFlow(personId: Int): Flow<List<Interest>>

    @Query("SELECT * FROM interests ORDER BY name ASC")
    fun getAllInterestsFlow(): Flow<List<Interest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInterest(interest: Interest): Long

    @Delete
    suspend fun deleteInterest(interest: Interest)


    // --- GIFT IDEAS ---
    @Query("SELECT * FROM gift_ideas WHERE personId = :personId ORDER BY priority DESC, title ASC")
    fun getGiftIdeasForPersonFlow(personId: Int): Flow<List<GiftIdea>>

    @Query("SELECT * FROM gift_ideas ORDER BY createdAt DESC")
    fun getAllGiftIdeasFlow(): Flow<List<GiftIdea>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGiftIdea(giftIdea: GiftIdea): Long

    @Update
    suspend fun updateGiftIdea(giftIdea: GiftIdea)

    @Delete
    suspend fun deleteGiftIdea(giftIdea: GiftIdea)


    // --- SHARED ACTIVITIES ---
    @Query("SELECT * FROM shared_activities WHERE personId = :personId ORDER BY priority DESC, title ASC")
    fun getSharedActivitiesForPersonFlow(personId: Int): Flow<List<SharedActivity>>

    @Query("SELECT * FROM shared_activities ORDER BY createdAt DESC")
    fun getAllSharedActivitiesFlow(): Flow<List<SharedActivity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSharedActivity(activity: SharedActivity): Long

    @Update
    suspend fun updateSharedActivity(activity: SharedActivity)

    @Delete
    suspend fun deleteSharedActivity(activity: SharedActivity)


    // --- REMINDERS ---
    @Query("SELECT * FROM reminders WHERE personId = :personId ORDER BY date ASC")
    fun getRemindersForPersonFlow(personId: Int): Flow<List<Reminder>>

    @Query("SELECT * FROM reminders ORDER BY date ASC")
    fun getAllRemindersFlow(): Flow<List<Reminder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: Reminder): Long

    @Update
    suspend fun updateReminder(reminder: Reminder)

    @Delete
    suspend fun deleteReminder(reminder: Reminder)


    // --- PERSON TAGS ---
    @Query("SELECT * FROM person_tags WHERE personId = :personId ORDER BY name ASC")
    fun getTagsForPersonFlow(personId: Int): Flow<List<PersonTag>>

    @Query("SELECT * FROM person_tags ORDER BY name ASC")
    fun getAllTagsFlow(): Flow<List<PersonTag>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTag(tag: PersonTag): Long

    @Delete
    suspend fun deleteTag(tag: PersonTag)
}
