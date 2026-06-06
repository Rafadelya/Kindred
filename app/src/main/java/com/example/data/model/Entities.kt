package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "persons")
data class Person(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val photo: String? = null,
    val name: String,
    val nickname: String? = null,
    val birthday: String? = null, // Formatted as "YYYY-MM-DD" or "MM-DD"
    val gender: String? = null,
    val relationshipType: String, // "друг", "близкий друг", "семья", "коллега", "знакомый", "романтический интерес", "бывший коллега", "другое"
    val priorityLevel: String, // "low", "medium", "high", "inner_circle"
    val city: String? = null,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val lastInteractionAt: Long? = null,
    val favorite: Boolean = false,
    val archived: Boolean = false
)

@Entity(tableName = "contact_histories")
data class ContactHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val personId: Int,
    val type: String, // "встреча", "звонок", "чат", "прогулка", "кафе", "путешествие", "мероприятие", "подарок", "совместное хобби"
    val date: Long,
    val duration: Int = 0, // in minutes
    val location: String? = null,
    val notes: String? = null,
    val mood: String? = null, // "отлично", "хорошо", "нейтрально", "сложно"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "topics")
data class Topic(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val personId: Int,
    val title: String,
    val description: String? = null,
    val category: String? = null,
    val importance: String = "medium", // "low", "medium", "high"
    val lastDiscussedAt: Long? = null,
    val followUpDate: Long? = null,
    val status: String = "актуально" // "актуально", "обсуждено", "архив"
)

@Entity(tableName = "interests")
data class Interest(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val personId: Int,
    val name: String,
    val category: String? = null,
    val strength: String = "medium" // "low", "medium", "high"
)

@Entity(tableName = "gift_ideas")
data class GiftIdea(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val personId: Int,
    val title: String,
    val description: String? = null,
    val priceRange: String? = null, // "₽", "₽₽", "₽₽₽"
    val priority: String = "medium", // "low", "medium", "high"
    val url: String? = null,
    val occasion: String? = null,
    val status: String = "идея", // "идея", "купить позже", "куплено", "подарено"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "shared_activities")
data class SharedActivity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val personId: Int,
    val title: String,
    val description: String? = null,
    val location: String? = null,
    val status: String = "идея", // "идея", "запланировано", "выполнено"
    val plannedDate: Long? = null,
    val priority: String = "medium", // "low", "medium", "high"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reminders")
data class Reminder(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val personId: Int,
    val title: String,
    val type: String, // "написать", "встретиться", "поздравить", "follow-up", "подарок", "важная дата"
    val date: Long,
    val repeatRule: String = "none", // "none", "weekly", "monthly", "yearly"
    val priority: String = "medium", // "low", "medium", "high"
    val completed: Boolean = false
)

@Entity(tableName = "person_tags")
data class PersonTag(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val personId: Int,
    val name: String,
    val color: String = "#7E57C2", // Hex color, e.g. Material Violet
    val icon: String? = null
)
