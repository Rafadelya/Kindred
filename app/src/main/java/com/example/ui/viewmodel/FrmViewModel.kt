package com.example.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiService
import com.example.data.db.AppDatabase
import com.example.data.model.*
import com.example.data.repository.FrmRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class FrmViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FrmRepository
    
    init {
        val database = AppDatabase.getDatabase(application)
        repository = FrmRepository(database.frmDao())
        
        // Populate sample data if DB is empty
        viewModelScope.launch {
            checkAndPopulateSampleData()
        }
    }

    // --- SCREEN NAVIGATION STATE (Single-Screen Multi-Tab/Modal UI) ---
    var currentScreen by mutableStateOf("dashboard") // dashboard, people, calendar, insights, person_profile
    
    private val _selectedPersonIdFlow = MutableStateFlow<Int?>(null)
    var selectedPersonId: Int?
        get() = _selectedPersonIdFlow.value
        set(value) {
            _selectedPersonIdFlow.value = value
        }

    // --- ALL DATA FLOWS ---
    val allPersons: StateFlow<List<Person>> = repository.allPersonsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allContactHistories: StateFlow<List<ContactHistory>> = repository.allContactHistoriesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTopics: StateFlow<List<Topic>> = repository.allTopicsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allInterests: StateFlow<List<Interest>> = repository.allInterestsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allGiftIdeas: StateFlow<List<GiftIdea>> = repository.allGiftIdeasFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSharedActivities: StateFlow<List<SharedActivity>> = repository.allSharedActivitiesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allReminders: StateFlow<List<Reminder>> = repository.allRemindersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTags: StateFlow<List<PersonTag>> = repository.allTagsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    // --- SELECTED PERSON DYNAMICS (For Hub/Profile View) ---
    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedPerson: StateFlow<Person?> = _selectedPersonIdFlow
        .flatMapLatest { id ->
            if (id == null) flowOf(null) else repository.getPersonByIdFlow(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedPersonHistories: StateFlow<List<ContactHistory>> = _selectedPersonIdFlow
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.getContactHistoriesForPersonFlow(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedPersonTopics: StateFlow<List<Topic>> = _selectedPersonIdFlow
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.getTopicsForPersonFlow(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedPersonInterests: StateFlow<List<Interest>> = _selectedPersonIdFlow
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.getInterestsForPersonFlow(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedPersonGifts: StateFlow<List<GiftIdea>> = _selectedPersonIdFlow
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.getGiftIdeasForPersonFlow(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedPersonActivities: StateFlow<List<SharedActivity>> = _selectedPersonIdFlow
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.getSharedActivitiesForPersonFlow(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedPersonReminders: StateFlow<List<Reminder>> = _selectedPersonIdFlow
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.getRemindersForPersonFlow(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedPersonTags: StateFlow<List<PersonTag>> = _selectedPersonIdFlow
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.getTagsForPersonFlow(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    // --- GEMINI INTELLIGENCE ENGINE STATE ---
    private val _aiAdvice = MutableStateFlow<String>("")
    val aiAdvice: StateFlow<String> = _aiAdvice.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    private val _groupActivityAdvice = MutableStateFlow<String>("")
    val groupActivityAdvice: StateFlow<String> = _groupActivityAdvice.asStateFlow()

    private val _isGroupAiLoading = MutableStateFlow(false)
    val isGroupAiLoading: StateFlow<Boolean> = _isGroupAiLoading.asStateFlow()


    // --- OPERATIONS (MUTATIONS) ---

    fun insertPerson(
        name: String,
        nickname: String?,
        birthday: String?,
        gender: String?,
        relationshipType: String,
        priorityLevel: String,
        city: String?,
        notes: String?,
        tags: List<String> = emptyList()
    ) {
        viewModelScope.launch {
            val person = Person(
                name = name,
                nickname = nickname,
                birthday = if (birthday.isNullOrEmpty()) null else birthday,
                gender = gender,
                relationshipType = relationshipType,
                priorityLevel = priorityLevel,
                city = city,
                notes = notes
            )
            val newId = repository.insertPerson(person).toInt()
            
            // Insert custom tags
            tags.forEach { tagName ->
                repository.insertTag(
                    PersonTag(
                        personId = newId,
                        name = tagName,
                        color = getTagColorForName(tagName)
                    )
                )
            }
        }
    }

    fun updatePerson(person: Person) {
        viewModelScope.launch {
            repository.updatePerson(person.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    fun deletePerson(person: Person) {
        viewModelScope.launch {
            repository.deletePerson(person)
            if (selectedPersonId == person.id) {
                selectedPersonId = null
                currentScreen = "people"
            }
        }
    }

    fun logContactInteraction(
        personId: Int,
        type: String,
        notes: String?,
        mood: String?,
        date: Long = System.currentTimeMillis(),
        duration: Int = 0
    ) {
        viewModelScope.launch {
            // Save History Item
            val history = ContactHistory(
                personId = personId,
                type = type,
                date = date,
                duration = duration,
                notes = notes,
                mood = mood
            )
            repository.insertContactHistory(history)
            
            // Update lastInteractionAt field in Person matching the latest date
            val person = repository.getPersonById(personId)
            if (person != null) {
                val currentLastInteraction = person.lastInteractionAt ?: 0L
                if (date > currentLastInteraction) {
                    repository.updatePerson(person.copy(lastInteractionAt = date, updatedAt = System.currentTimeMillis()))
                }
            }
        }
    }

    fun deleteContactHistory(history: ContactHistory) {
        viewModelScope.launch {
            repository.deleteContactHistory(history)
        }
    }

    // Insert Topics Memory
    fun addTopic(personId: Int, title: String, description: String?, importance: String, followUpDate: Long? = null) {
        viewModelScope.launch {
            val topic = Topic(
                personId = personId,
                title = title,
                description = description,
                importance = importance,
                followUpDate = followUpDate
            )
            repository.insertTopic(topic)
        }
    }

    fun updateTopicStatus(topic: Topic, status: String) {
        viewModelScope.launch {
            repository.updateTopic(topic.copy(status = status, lastDiscussedAt = if (status == "обсуждено") System.currentTimeMillis() else topic.lastDiscussedAt))
        }
    }

    fun deleteTopic(topic: Topic) {
        viewModelScope.launch {
            repository.deleteTopic(topic)
        }
    }

    // Interests
    fun addInterest(personId: Int, name: String, category: String?, strength: String) {
        viewModelScope.launch {
            repository.insertInterest(Interest(personId = personId, name = name, category = category, strength = strength))
        }
    }

    fun deleteInterest(interest: Interest) {
        viewModelScope.launch {
            repository.deleteInterest(interest)
        }
    }

    // Gift Ideas
    fun addGiftIdea(personId: Int, title: String, description: String?, priceRange: String?, priority: String, url: String? = null, occasion: String? = null) {
        viewModelScope.launch {
            repository.insertGiftIdea(
                GiftIdea(
                    personId = personId,
                    title = title,
                    description = description,
                    priceRange = priceRange,
                    priority = priority,
                    url = url,
                    occasion = occasion
                )
            )
        }
    }

    fun updateGiftStatus(giftIdea: GiftIdea, status: String) {
        viewModelScope.launch {
            repository.updateGiftIdea(giftIdea.copy(status = status))
        }
    }

    fun deleteGift(giftIdea: GiftIdea) {
        viewModelScope.launch {
            repository.deleteGiftIdea(giftIdea)
        }
    }

    // Shared Activities
    fun addSharedActivity(personId: Int, title: String, description: String?, location: String?, plannedDate: Long? = null, priority: String) {
        viewModelScope.launch {
            repository.insertSharedActivity(
                SharedActivity(
                    personId = personId,
                    title = title,
                    description = description,
                    location = location,
                    plannedDate = plannedDate,
                    priority = priority
                )
            )
        }
    }

    fun updateActivityStatus(activity: SharedActivity, status: String) {
        viewModelScope.launch {
            repository.updateSharedActivity(activity.copy(status = status))
        }
    }

    fun deleteActivity(activity: SharedActivity) {
        viewModelScope.launch {
            repository.deleteSharedActivity(activity)
        }
    }

    // Reminders
    fun addReminder(personId: Int, title: String, type: String, date: Long, repeatRule: String, priority: String) {
        viewModelScope.launch {
            repository.insertReminder(
                Reminder(
                    personId = personId,
                    title = title,
                    type = type,
                    date = date,
                    repeatRule = repeatRule,
                    priority = priority
                )
            )
        }
    }

    fun toggleReminderCompleted(reminder: Reminder) {
        viewModelScope.launch {
            repository.updateReminder(reminder.copy(completed = !reminder.completed))
        }
    }

    fun deleteReminder(reminder: Reminder) {
        viewModelScope.launch {
            repository.deleteReminder(reminder)
        }
    }

    // Tags management
    fun addTag(personId: Int, name: String) {
        viewModelScope.launch {
            repository.insertTag(PersonTag(personId = personId, name = name, color = getTagColorForName(name)))
        }
    }

    fun deleteTag(tag: PersonTag) {
        viewModelScope.launch {
            repository.deleteTag(tag)
        }
    }


    // --- GEMINI TRIGGERS ---

    fun requestAIAssistantAdvice(person: Person, currentInterests: List<Interest>, currentTopics: List<Topic>) {
        viewModelScope.launch {
            _isAiLoading.value = true
            _aiAdvice.value = ""
            
            val interestsList = currentInterests.map { it.name }
            val topicsList = currentTopics.map { "${it.title}: ${it.description ?: ""}" }
            val lastSeenDays = getDaysSince(person.lastInteractionAt)
            val healthWord = getRelationshipHealthText(calculateRelationshipHealth(person))
            
            val advice = GeminiService.getAdviceForPerson(
                name = person.name,
                relationshipType = person.relationshipType,
                priority = person.priorityLevel,
                lastInteractionDays = lastSeenDays,
                interests = interestsList,
                topics = topicsList,
                healthScore = healthWord
            )
            
            _aiAdvice.value = advice
            _isAiLoading.value = false
        }
    }

    fun generateGroupActivitySuggestions() {
        viewModelScope.launch {
            _isGroupAiLoading.value = true
            _groupActivityAdvice.value = ""
            
            val persons = allPersons.value.take(5) // Limit to top 5 active persons
            if (persons.size < 2) {
                _groupActivityAdvice.value = "Добавьте хотя бы двоих друзей, чтобы ИИ мог спланировать групповую встречу!"
                _isGroupAiLoading.value = false
                return@launch
            }
            
            val friendNames = persons.map { it.name }
            
            // Collect some interests
            val sampleInterests = allInterests.value.map { it.name }.distinct().take(10)
            
            val groupSuggestions = GeminiService.getGroupActivitySuggestion(friendNames, sampleInterests)
            _groupActivityAdvice.value = groupSuggestions
            _isGroupAiLoading.value = false
        }
    }


    // --- ANALYTICAL ENGINE DYNAMICS ---

    fun isLostContact(person: Person): Boolean {
        val days = getDaysSince(person.lastInteractionAt)
        val threshold = when (person.priorityLevel) {
            "inner_circle" -> 14
            "high" -> 21
            "medium" -> 30
            "low" -> 90
            else -> 30
        }
        return days > threshold
    }

    fun getLostContactThreshold(priority: String): Int {
        return when (priority) {
            "inner_circle" -> 14
            "high" -> 21
            "medium" -> 30
            "low" -> 90
            else -> 30
        }
    }

    fun calculateDaysUntilBirthday(birthdayStr: String?): Int? {
        if (birthdayStr.isNullOrEmpty()) return null
        try {
            // Support either YYYY-MM-DD or MM-DD
            val sdfFull = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val sdfShort = SimpleDateFormat("MM-dd", Locale.getDefault())
            
            val birthCal = Calendar.getInstance()
            val todayCal = Calendar.getInstance()
            
            if (birthdayStr.length == 5) { // MM-DD
                val date = sdfShort.parse(birthdayStr) ?: return null
                birthCal.time = date
            } else { // YYYY-MM-DD
                val date = sdfFull.parse(birthdayStr) ?: return null
                birthCal.time = date
            }
            
            // Set birth calendar to current year
            birthCal.set(Calendar.YEAR, todayCal.get(Calendar.YEAR))
            birthCal.set(Calendar.HOUR_OF_DAY, 0)
            birthCal.set(Calendar.MINUTE, 0)
            birthCal.set(Calendar.SECOND, 0)
            birthCal.set(Calendar.MILLISECOND, 0)
            
            todayCal.set(Calendar.HOUR_OF_DAY, 0)
            todayCal.set(Calendar.MINUTE, 0)
            todayCal.set(Calendar.SECOND, 0)
            todayCal.set(Calendar.MILLISECOND, 0)
            
            if (birthCal.before(todayCal)) {
                birthCal.add(Calendar.YEAR, 1) // birthday passed this year, get next year's
            }
            
            val diffMs = birthCal.timeInMillis - todayCal.timeInMillis
            return (diffMs / (1000 * 60 * 60 * 24)).toInt()
        } catch (e: Exception) {
            return null
        }
    }

    fun calculateRelationshipHealth(person: Person): String {
        // Frequency check
        val daysElapsed = getDaysSince(person.lastInteractionAt)
        return when (person.priorityLevel) {
            "inner_circle" -> {
                when {
                    daysElapsed <= 7 -> "Strong"
                    daysElapsed <= 14 -> "Warm"
                    daysElapsed <= 28 -> "Cold"
                    else -> "Neglected"
                }
            }
            "high" -> {
                when {
                    daysElapsed <= 14 -> "Strong"
                    daysElapsed <= 25 -> "Warm"
                    daysElapsed <= 40 -> "Cold"
                    else -> "Neglected"
                }
            }
            "low" -> {
                when {
                    daysElapsed <= 30 -> "Strong"
                    daysElapsed <= 60 -> "Warm"
                    daysElapsed <= 90 -> "Cold"
                    else -> "Neglected"
                }
            }
            else -> { // medium, default
                when {
                    daysElapsed <= 14 -> "Strong"
                    daysElapsed <= 30 -> "Warm"
                    daysElapsed <= 60 -> "Cold"
                    else -> "Neglected"
                }
            }
        }
    }

    fun getRelationshipHealthText(health: String): String {
        return when (health) {
            "Strong" -> "Крепкая связь 🌟"
            "Warm" -> "Тёплая связь 🥰"
            "Cold" -> "Связь затихает 😌"
            "Neglected" -> "Редкий контакт ⏳"
            else -> "Связь затихает 😌"
        }
    }

    fun getDaysSince(timestamp: Long?): Int {
        if (timestamp == null || timestamp == 0L) return 999 // If never, return a large number of days
        val diffMs = System.currentTimeMillis() - timestamp
        val days = (diffMs / (1000 * 60 * 60 * 24)).toInt()
        return if (days < 0) 0 else days
    }


    // --- HELPERS ---

    private fun getTagColorForName(name: String): String {
        return when (name.lowercase().trim()) {
            "travel", "путешествия", "киото" -> "#00BCD4" // Cyan
            "sport", "спорт", "бег" -> "#4CAF50" // Green
            "networking", "бизнес", "работа", "стартап" -> "#FF9800" // Orange
            "games", "настолки", "игры" -> "#E91E63" // Pink
            "vinyl", "музыка", "хобби" -> "#9C27B0" // Purple
            "семья", "family" -> "#F44336" // Red
            "germany", "япония" -> "#3F51B5" // Indigo
            else -> "#7E57C2" // Violet default
        }
    }


    // --- PRE-POPULATE DEMO DB WRAPPER ---

    private suspend fun checkAndPopulateSampleData() {
        val currentCount = repository.getAllPersons().size
        if (currentCount == 0) {
            // Insert Mark (Brosky friend, inner circle, lost contact)
            val calMarkLast = Calendar.getInstance()
            calMarkLast.add(Calendar.DAY_OF_YEAR, -25) // 25 days ago (threshold for inner circle is 14 days)
            
            // Mark's birthday MM-DD format matching 12 days from today
            val calMarkBirthday = Calendar.getInstance()
            calMarkBirthday.add(Calendar.DAY_OF_YEAR, 12)
            val sdfBday = SimpleDateFormat("MM-dd", Locale.getDefault())
            val markBdayStr = sdfBday.format(calMarkBirthday.time)
            
            val markId = repository.insertPerson(
                Person(
                    name = "Марк",
                    nickname = "MarkVinyl",
                    birthday = markBdayStr,
                    gender = "Мужской",
                    relationshipType = "близкий друг",
                    priorityLevel = "inner_circle",
                    city = "Санкт-Петербург",
                    notes = "Марк любит винил, заядлый бегун, хочет поехать в Киото в 2027.",
                    lastInteractionAt = calMarkLast.timeInMillis,
                    favorite = true
                )
            ).toInt()

            // Interests
            repository.insertInterest(Interest(personId = markId, name = "Винил", strength = "high", category = "Музыка"))
            repository.insertInterest(Interest(personId = markId, name = "Бег", strength = "high", category = "Спорт"))
            repository.insertInterest(Interest(personId = markId, name = "Киото", strength = "medium", category = "Путешествия"))

            // Memory Topics
            repository.insertTopic(
                Topic(
                    personId = markId,
                    title = "Япония 2027",
                    description = "Хочет поехать в Киото весной. Любит цветущую сакуру.",
                    importance = "high",
                    status = "актуально"
                )
            )
            repository.insertTopic(
                Topic(
                    personId = markId,
                    title = "Стартап",
                    description = "Думает менять работу и запустить свой Flutter проект.",
                    importance = "high",
                    status = "актуально"
                )
            )
            repository.insertTopic(
                Topic(
                    personId = markId,
                    title = "Новый MacBook",
                    description = "Хочет взять модель на M3 Pro для кодинга.",
                    importance = "low",
                    status = "обсуждено",
                    lastDiscussedAt = calMarkLast.timeInMillis
                )
            )

            // Gift Ideas
            repository.insertGiftIdea(
                GiftIdea(
                    personId = markId,
                    title = "Пластинка Radiohead - Kid A",
                    description = "Этого винила точно нет в его коллекции. Искать в Фонотеке.",
                    priceRange = "₽₽",
                    priority = "high",
                    status = "идея"
                )
            )
            
            // Shared Activities
            repository.insertSharedActivity(
                SharedActivity(
                    personId = markId,
                    title = "Поход в кино на инди-фильм",
                    description = "Обсудить после сеанса планы по стартапу.",
                    location = "Дом Кино",
                    priority = "medium",
                    status = "идея"
                )
            )
            repository.insertSharedActivity(
                SharedActivity(
                    personId = markId,
                    title = "Пробежка в парке",
                    description = "Пробежать 5км в Елагином острове.",
                    location = "ЦПКиО",
                    priority = "high",
                    status = "выполнено"
                )
            )

            // Contact history
            repository.insertContactHistory(
                ContactHistory(
                    personId = markId,
                    type = "прогулка",
                    date = calMarkLast.timeInMillis,
                    notes = "Бегали в парке, у Марка всё супер. Обсудили сакуру и Японию. Рассказал про увольнение.",
                    mood = "отлично"
                )
            )

            // Tags
            repository.insertTag(PersonTag(personId = markId, name = "travel", color = "#00BCD4"))
            repository.insertTag(PersonTag(personId = markId, name = "sport", color = "#4CAF50"))
            repository.insertTag(PersonTag(personId = markId, name = "vinyl", color = "#9C27B0"))


            // Insert Anna (Family, high status, Birthday very soon)
            val calAnnaLast = Calendar.getInstance()
            calAnnaLast.add(Calendar.DAY_OF_YEAR, -5) // 5 days ago (Warm/Strong!)
            
            val calAnnaBirthday = Calendar.getInstance()
            calAnnaBirthday.add(Calendar.DAY_OF_YEAR, 2) // Birthday in 2 days!
            val annaBdayStr = sdfBday.format(calAnnaBirthday.time)
            
            val annaId = repository.insertPerson(
                Person(
                    name = "Анна (Сестра)",
                    nickname = "AnnGreen",
                    birthday = annaBdayStr,
                    gender = "Женский",
                    relationshipType = "семья",
                    priorityLevel = "high",
                    city = "Москва",
                    notes = "Анна обожает йогу, хэндмейд подарки и винтаж.",
                    lastInteractionAt = calAnnaLast.timeInMillis,
                    favorite = true
                )
            ).toInt()

            repository.insertInterest(Interest(personId = annaId, name = "Йога", strength = "high", category = "Здоровье"))
            repository.insertInterest(Interest(personId = annaId, name = "Винтаж", strength = "medium", category = "Стиль"))

            repository.insertGiftIdea(
                GiftIdea(
                    personId = annaId,
                    title = "Кожаный винтажный кошелек",
                    description = "Видела красивый в магазине на Покровке.",
                    priceRange = "₽₽₽",
                    priority = "high",
                    status = "купить позже"
                )
            )
            repository.insertGiftIdea(
                GiftIdea(
                    personId = annaId,
                    title = "Коврик для йоги нескользящий",
                    description = "Полезный подарок на день рождения.",
                    priceRange = "₽₽",
                    priority = "high",
                    status = "идея"
                )
            )

            repository.insertContactHistory(
                ContactHistory(
                    personId = annaId,
                    type = "звонок",
                    date = calAnnaLast.timeInMillis,
                    notes = "Долгий созвон вечером. Выбирали декор для её комнаты.",
                    mood = "хорошо"
                )
            )

            repository.insertTag(PersonTag(personId = annaId, name = "семья", color = "#F44336"))


            // Insert Dmitry (Colleague, medium status, lost contact)
            val calDmitryLast = Calendar.getInstance()
            calDmitryLast.add(Calendar.DAY_OF_YEAR, -42) // 42 days ago (Cold/Neglected for status medium)
            
            val dmitryId = repository.insertPerson(
                Person(
                    name = "Дмитрий",
                    nickname = "DimaDev",
                    birthday = "09-18",
                    gender = "Мужской",
                    relationshipType = "коллега",
                    priorityLevel = "medium",
                    city = "Удаленно",
                    notes = "Обсуждаем код, технологии, стартапы.",
                    lastInteractionAt = calDmitryLast.timeInMillis,
                    favorite = false
                )
            ).toInt()

            repository.insertInterest(Interest(personId = dmitryId, name = "Бизнес", strength = "medium", category = "Развитие"))
            repository.insertInterest(Interest(personId = dmitryId, name = "Flutter", strength = "high", category = "Технологии"))

            repository.insertTopic(
                Topic(
                    personId = dmitryId,
                    title = "Управление стейтом",
                    description = "Хотел узнать его мнение о последних изменениях в Bloc и Riverpod.",
                    importance = "medium",
                    status = "актуально"
                )
            )

            repository.insertContactHistory(
                ContactHistory(
                    personId = dmitryId,
                    type = "чат",
                    date = calDmitryLast.timeInMillis,
                    notes = "Обменялись полезными ссылками в Telegram по архитектуре Android.",
                    mood = "нейтрально"
                )
            )

            repository.insertTag(PersonTag(personId = dmitryId, name = "networking", color = "#FF9800"))
        }
    }
}
