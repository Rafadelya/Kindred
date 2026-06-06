package com.example.data.repository

import com.example.data.dao.FrmDao
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

class FrmRepository(private val dao: FrmDao) {

    // Persons Read/Write
    val allPersonsFlow: Flow<List<Person>> = dao.getAllPersonsFlow()
    
    suspend fun getAllPersons(): List<Person> = dao.getAllPersons()
    
    fun getPersonByIdFlow(id: Int): Flow<Person?> = dao.getPersonByIdFlow(id)
    
    suspend fun getPersonById(id: Int): Person? = dao.getPersonById(id)
    
    suspend fun insertPerson(person: Person): Long = dao.insertPerson(person)
    
    suspend fun updatePerson(person: Person) = dao.updatePerson(person)
    
    suspend fun deletePerson(person: Person) = dao.deletePerson(person)

    // Contact History Read/Write
    val allContactHistoriesFlow: Flow<List<ContactHistory>> = dao.getAllContactHistoriesFlow()
    
    fun getContactHistoriesForPersonFlow(personId: Int): Flow<List<ContactHistory>> = 
        dao.getContactHistoriesForPersonFlow(personId)
        
    suspend fun insertContactHistory(history: ContactHistory): Long = dao.insertContactHistory(history)
    
    suspend fun deleteContactHistory(history: ContactHistory) = dao.deleteContactHistory(history)

    // Topics Read/Write
    val allTopicsFlow: Flow<List<Topic>> = dao.getAllTopicsFlow()
    
    fun getTopicsForPersonFlow(personId: Int): Flow<List<Topic>> = dao.getTopicsForPersonFlow(personId)
    
    suspend fun insertTopic(topic: Topic): Long = dao.insertTopic(topic)
    
    suspend fun updateTopic(topic: Topic) = dao.updateTopic(topic)
    
    suspend fun deleteTopic(topic: Topic) = dao.deleteTopic(topic)

    // Interests Read/Write
    val allInterestsFlow: Flow<List<Interest>> = dao.getAllInterestsFlow()
    
    fun getInterestsForPersonFlow(personId: Int): Flow<List<Interest>> = dao.getInterestsForPersonFlow(personId)
    
    suspend fun insertInterest(interest: Interest): Long = dao.insertInterest(interest)
    
    suspend fun deleteInterest(interest: Interest) = dao.deleteInterest(interest)

    // Gift Ideas Read/Write
    val allGiftIdeasFlow: Flow<List<GiftIdea>> = dao.getAllGiftIdeasFlow()
    
    fun getGiftIdeasForPersonFlow(personId: Int): Flow<List<GiftIdea>> = dao.getGiftIdeasForPersonFlow(personId)
    
    suspend fun insertGiftIdea(giftIdea: GiftIdea): Long = dao.insertGiftIdea(giftIdea)
    
    suspend fun updateGiftIdea(giftIdea: GiftIdea) = dao.updateGiftIdea(giftIdea)
    
    suspend fun deleteGiftIdea(giftIdea: GiftIdea) = dao.deleteGiftIdea(giftIdea)

    // Shared Activities Read/Write
    val allSharedActivitiesFlow: Flow<List<SharedActivity>> = dao.getAllSharedActivitiesFlow()
    
    fun getSharedActivitiesForPersonFlow(personId: Int): Flow<List<SharedActivity>> = dao.getSharedActivitiesForPersonFlow(personId)
    
    suspend fun insertSharedActivity(activity: SharedActivity): Long = dao.insertSharedActivity(activity)
    
    suspend fun updateSharedActivity(activity: SharedActivity) = dao.updateSharedActivity(activity)
    
    suspend fun deleteSharedActivity(activity: SharedActivity) = dao.deleteSharedActivity(activity)

    // Reminders Read/Write
    val allRemindersFlow: Flow<List<Reminder>> = dao.getAllRemindersFlow()
    
    fun getRemindersForPersonFlow(personId: Int): Flow<List<Reminder>> = dao.getRemindersForPersonFlow(personId)
    
    suspend fun insertReminder(reminder: Reminder): Long = dao.insertReminder(reminder)
    
    suspend fun updateReminder(reminder: Reminder) = dao.updateReminder(reminder)
    
    suspend fun deleteReminder(reminder: Reminder) = dao.deleteReminder(reminder)

    // Tags Read/Write
    val allTagsFlow: Flow<List<PersonTag>> = dao.getAllTagsFlow()
    
    fun getTagsForPersonFlow(personId: Int): Flow<List<PersonTag>> = dao.getTagsForPersonFlow(personId)
    
    suspend fun insertTag(tag: PersonTag): Long = dao.insertTag(tag)
    
    suspend fun deleteTag(tag: PersonTag) = dao.deleteTag(tag)
}
