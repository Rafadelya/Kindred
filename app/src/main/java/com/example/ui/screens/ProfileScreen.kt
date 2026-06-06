package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.FrmViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: FrmViewModel,
    modifier: Modifier = Modifier
) {
    val person by viewModel.selectedPerson.collectAsState()
    val histories by viewModel.selectedPersonHistories.collectAsState()
    val topics by viewModel.selectedPersonTopics.collectAsState()
    val interests by viewModel.selectedPersonInterests.collectAsState()
    val gifts by viewModel.selectedPersonGifts.collectAsState()
    val activities by viewModel.selectedPersonActivities.collectAsState()
    val reminders by viewModel.selectedPersonReminders.collectAsState()
    val tags by viewModel.selectedPersonTags.collectAsState()

    val aiAdvice by viewModel.aiAdvice.collectAsState()
    val isAiLoading by viewModel.isAiLoading.collectAsState()

    var activeTabIdx by remember { mutableStateOf(0) }
    val tabs = listOf("Обзор", "Хроника", "Темы", "Подарки", "Активности", "Задачи")

    // Modals visibility
    var showLogDialog by remember { mutableStateOf(false) }
    var showTopicDialog by remember { mutableStateOf(false) }
    var showGiftDialog by remember { mutableStateOf(false) }
    var showActivityDialog by remember { mutableStateOf(false) }
    var showReminderDialog by remember { mutableStateOf(false) }
    var showInterestDialog by remember { mutableStateOf(false) }

    val currentPerson = person
    if (currentPerson == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Пожалуйста, выберите человека из списка.")
        }
        return
    }

    val health = remember(currentPerson) { viewModel.calculateRelationshipHealth(currentPerson) }
    val daysSinceContact = remember(currentPerson) { viewModel.getDaysSince(currentPerson.lastInteractionAt) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("profile_screen")
    ) {
        // --- SCREEN HEADER WITH COMPOSABLE GRAPH ----
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(0.dp, 0.dp, 28.dp, 28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Column(
                modifier = Modifier
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.secondary
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            viewModel.selectedPersonId = null
                            viewModel.currentScreen = "people"
                        }
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад к контактам", tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Карточка контакта",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    // Delete Button
                    IconButton(
                        onClick = { viewModel.deletePerson(currentPerson) }
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = Color(0xFFFF8A80))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    InitialsAvatar(
                        name = currentPerson.name, 
                        modifier = Modifier.size(68.dp),
                        backgroundColor = Color.White.copy(alpha = 0.2f),
                        textColor = Color.White
                    )
                    Spacer(modifier = Modifier.width(18.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentPerson.name,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        if (!currentPerson.nickname.isNullOrEmpty()) {
                            Text(
                                text = "@${currentPerson.nickname}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.85f),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Tags row
                if (tags.isNotEmpty()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        tags.forEach { tag ->
                            Box(
                                modifier = Modifier
                                    .background(Color(android.graphics.Color.parseColor(tag.color)), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(tag.name, fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Health indicators inside card
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AssistChip(
                        onClick = {},
                        label = { Text(currentPerson.relationshipType.replaceFirstChar { it.uppercase() }) },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.surface)
                    )
                    AssistChip(
                        onClick = {},
                        label = { Text(viewModel.getRelationshipHealthText(health)) },
                        leadingIcon = { 
                            val hColor = when (health) {
                                "Strong" -> Color(0xFF4CAF50)
                                "Warm" -> Color(0xFF81C784)
                                "Cold" -> Color(0xFFFFB74D)
                                else -> Color(0xFFEF5350)
                            }
                            Box(modifier = Modifier.size(8.dp).background(hColor, CircleShape)) 
                        },
                        colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.surface)
                    )
                }
            }
        }

        // --- SCROLLABLE MULTI-TAB CONTROLLERS ---
        ScrollableTabRow(
            selectedTabIndex = activeTabIdx,
            edgePadding = 16.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = activeTabIdx == index,
                    onClick = { activeTabIdx = index },
                    text = { Text(title, fontSize = 13.sp, fontWeight = if (activeTabIdx == index) FontWeight.Bold else FontWeight.Normal) }
                )
            }
        }

        // --- CORE VIEWS DISPATCHER ---
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (activeTabIdx) {
                0 -> TabOverview(
                    person = currentPerson,
                    interests = interests,
                    aiAdvice = aiAdvice,
                    isAiLoading = isAiLoading,
                    viewModel = viewModel,
                    onAddInterestClick = { showInterestDialog = true }
                )
                1 -> TabTimeline(
                    histories = histories,
                    onLogClick = { showLogDialog = true },
                    onDeleteHistory = { viewModel.deleteContactHistory(it) }
                )
                2 -> TabTopics(
                    topics = topics,
                    onAddTopicClick = { showTopicDialog = true },
                    onToggleDiscussed = { topic, discussed ->
                        viewModel.updateTopicStatus(topic, if (discussed) "обсуждено" else "актуально")
                    },
                    onDeleteTopic = { viewModel.deleteTopic(it) }
                )
                3 -> TabGifts(
                    gifts = gifts,
                    onAddGiftClick = { showGiftDialog = true },
                    onStatusChange = { gift, status -> viewModel.updateGiftStatus(gift, status) },
                    onDeleteGift = { viewModel.deleteGift(it) }
                )
                4 -> TabActivities(
                    activities = activities,
                    onAddActivityClick = { showActivityDialog = true },
                    onStatusChange = { act, string -> viewModel.updateActivityStatus(act, string) },
                    onDeleteActivity = { viewModel.deleteActivity(it) }
                )
                5 -> TabReminders(
                    reminders = reminders,
                    onAddReminderClick = { showReminderDialog = true },
                    onToggleDone = { viewModel.toggleReminderCompleted(it) },
                    onDeleteReminder = { viewModel.deleteReminder(it) }
                )
            }
        }
    }


    // ==========================================
    // --- MODALS DIALOGS ACTIONS IMPLEMENTATIONS ---
    // ==========================================

    // 1. Tag Interest Dialog
    if (showInterestDialog) {
        var name by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("") }
        var strength by remember { mutableStateOf("medium") }

        Dialog(onDismissRequest = { showInterestDialog = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("🎨", fontSize = 24.sp)
                        Text("Добавить интерес / хобби", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    
                    TextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Название (например: Книги)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f),
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        )
                    )
                    
                    TextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Категория (например: Увлечения)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f),
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        )
                    )
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(
                            onClick = { showInterestDialog = false },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        ) {
                            Text("Отмена", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                if (name.isNotBlank()) {
                                    viewModel.addInterest(currentPerson.id, name.trim(), category.trim().ifEmpty { null }, strength)
                                    showInterestDialog = false
                                }
                            },
                            enabled = name.isNotBlank(),
                            modifier = Modifier.weight(1.5f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Добавить", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }

    // 2. Log History Dialog
    if (showLogDialog) {
        var logType by remember { mutableStateOf("встреча") }
        var logNotes by remember { mutableStateOf("") }
        var logMood by remember { mutableStateOf("хорошо") }

        Dialog(onDismissRequest = { showLogDialog = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("📖", fontSize = 24.sp)
                        Text("Записать взаимодействие", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("ТИП", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            listOf("встреча" to "👥", "звонок" to "📞", "чат" to "💬", "прогулка" to "🚶", "подарок" to "🎁").forEach { (type, emoji) ->
                                val selected = logType == type
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                                        )
                                        .clickable { logType = type }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "$emoji " + type.replaceFirstChar { it.uppercase() },
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("НАСТРОЕНИЕ", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("отлично" to "🤩", "хорошо" to "🥰", "нейтрально" to "🙂", "сложно" to "😕").forEach { (mood, emoji) ->
                                val selected = logMood == mood
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f)
                                        )
                                        .clickable { logMood = mood }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(emoji, fontSize = 21.sp)
                                        Text(
                                            mood,
                                            fontSize = 9.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    TextField(
                        value = logNotes,
                        onValueChange = { logNotes = it },
                        label = { Text("Заметка (о чём говорили, что делали)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f),
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        )
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(
                            onClick = { showLogDialog = false },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        ) {
                            Text("Отмена", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                viewModel.logContactInteraction(currentPerson.id, logType, logNotes.trim().ifEmpty { null }, logMood)
                                showLogDialog = false
                            },
                            modifier = Modifier.weight(1.5f).testTag("save_history_record"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Сохранить", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }

    // 3. Add Topics Dialog
    if (showTopicDialog) {
        var tTitle by remember { mutableStateOf("") }
        var tDesc by remember { mutableStateOf("") }
        var tImportance by remember { mutableStateOf("medium") }

        Dialog(onDismissRequest = { showTopicDialog = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("💬", fontSize = 24.sp)
                        Text("Новая тема для разговора", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    
                    TextField(
                        value = tTitle,
                        onValueChange = { tTitle = it },
                        label = { Text("Название темы (например: Сакура)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f),
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        )
                    )
                    
                    TextField(
                        value = tDesc,
                        onValueChange = { tDesc = it },
                        label = { Text("Описание или заметка") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f),
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        )
                    )
                    
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("ВАЖНОСТЬ ТЕМЫ", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("low" to "Низкая ☕", "medium" to "Средняя 🙂", "high" to "Высокая 🔥").forEach { (lvl, title) ->
                                val selected = tImportance == lvl
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f)
                                        )
                                        .clickable { tImportance = lvl }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = title,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { showTopicDialog = false },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        ) {
                            Text("Отмена", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                if (tTitle.isNotBlank()) {
                                    viewModel.addTopic(currentPerson.id, tTitle.trim(), tDesc.trim().ifEmpty { null }, tImportance)
                                    showTopicDialog = false
                                }
                            },
                            enabled = tTitle.isNotBlank(),
                            modifier = Modifier.weight(1.5f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Создать", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }

    // 4. Gifts Idea Dialog
    if (showGiftDialog) {
        var gTitle by remember { mutableStateOf("") }
        var gDesc by remember { mutableStateOf("") }
        var gPrice by remember { mutableStateOf("₽₽") }
        var gPriority by remember { mutableStateOf("medium") }

        Dialog(onDismissRequest = { showGiftDialog = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("🎁", fontSize = 24.sp)
                        Text("Идея подарка", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    
                    TextField(
                        value = gTitle,
                        onValueChange = { gTitle = it },
                        label = { Text("Что подарить (например: Кожаный кошелек)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f),
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        )
                    )
                    
                    TextField(
                        value = gDesc,
                        onValueChange = { gDesc = it },
                        label = { Text("Описание (где искать, ссылки, размер)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f),
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        )
                    )
                    
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("БЮДЖЕТ", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                .padding(4.dp)
                        ) {
                            listOf("₽" to "Бюджетный", "₽₽" to "Умеренный", "₽₽₽" to "Дорогой").forEach { (pr, desc) ->
                                val selected = gPrice == pr
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                        .clickable { gPrice = pr }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$pr ($desc)",
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { showGiftDialog = false },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        ) {
                            Text("Отмена", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                if (gTitle.isNotBlank()) {
                                    viewModel.addGiftIdea(currentPerson.id, gTitle.trim(), gDesc.trim().ifEmpty { null }, gPrice, gPriority)
                                    showGiftDialog = false
                                }
                            },
                            enabled = gTitle.isNotBlank(),
                            modifier = Modifier.weight(1.5f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Добавить", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }

    // 5. Activities Dialog
    if (showActivityDialog) {
        var aTitle by remember { mutableStateOf("") }
        var aDesc by remember { mutableStateOf("") }
        var aLoc by remember { mutableStateOf("") }

        Dialog(onDismissRequest = { showActivityDialog = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("🏔️", fontSize = 24.sp)
                        Text("Совместный отдых", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    
                    TextField(
                        value = aTitle,
                        onValueChange = { aTitle = it },
                        label = { Text("Что сделать (например: Поход в горы)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f),
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        )
                    )
                    
                    TextField(
                        value = aDesc,
                        onValueChange = { aDesc = it },
                        label = { Text("Подробности / детали активности") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f),
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        )
                    )

                    TextField(
                        value = aLoc,
                        onValueChange = { aLoc = it },
                        label = { Text("Локация (Место встречи)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f),
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        )
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { showActivityDialog = false },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        ) {
                            Text("Отмена", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                if (aTitle.isNotBlank()) {
                                    viewModel.addSharedActivity(currentPerson.id, aTitle.trim(), aDesc.trim().ifEmpty { null }, aLoc.trim().ifEmpty { null }, priority = "medium")
                                    showActivityDialog = false
                                }
                            },
                            enabled = aTitle.isNotBlank(),
                            modifier = Modifier.weight(1.5f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Добавить", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }

    // 6. Reminder Dialog
    if (showReminderDialog) {
        var rTitle by remember { mutableStateOf("") }
        var rType by remember { mutableStateOf("написать") }

        Dialog(onDismissRequest = { showReminderDialog = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("⏰", fontSize = 24.sp)
                        Text("Создать напоминание", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    
                    TextField(
                        value = rTitle,
                        onValueChange = { rTitle = it },
                        label = { Text("Что сделать (например: Поздравить с котенком)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f),
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        )
                    )
                    
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("ТИП ЗАДАЧИ", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            listOf("написать" to "✍️", "встретиться" to "🤝", "подарки" to "🎁", "звонок" to "📞").forEach { (type, emoji) ->
                                val selected = rType == type
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                                        )
                                        .clickable { rType = type }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "$emoji " + type.replaceFirstChar { it.uppercase() },
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { showReminderDialog = false },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        ) {
                            Text("Отмена", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                if (rTitle.isNotBlank()) {
                                    viewModel.addReminder(
                                        personId = currentPerson.id,
                                        title = rTitle.trim(),
                                        type = rType,
                                        date = System.currentTimeMillis() + (24 * 60 * 60 * 1000 * 3), // Date is 3 days from now
                                        repeatRule = "none",
                                        priority = "high"
                                    )
                                    showReminderDialog = false
                                }
                            },
                            enabled = rTitle.isNotBlank(),
                            modifier = Modifier.weight(1.5f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Создать", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}


// --- TAB 1: OVERVIEW SUBVIEW ---
@Composable
fun TabOverview(
    person: Person,
    interests: List<Interest>,
    aiAdvice: String,
    isAiLoading: Boolean,
    viewModel: FrmViewModel,
    onAddInterestClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // AI Advice box (with glassmorphism)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .glassmorphic(
                    shape = RoundedCornerShape(16.dp),
                    backgroundColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    borderColor = Color.White.copy(alpha = 0.25f),
                    elevation = 6.dp
                )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🧠", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Умный ИИ-Ассистент", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(modifier = Modifier.height(10.dp))
                
                if (isAiLoading) {
                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (aiAdvice.isNotEmpty()) {
                    Text(
                        text = aiAdvice,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        lineHeight = 20.sp
                    )
                } else {
                    Text(
                        text = "Спросите у Gemini персональный совет по улучшению ваших отношений на основе интересов друга и вашей истории.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                
                Button(
                    onClick = {
                        viewModel.requestAIAssistantAdvice(person, interests, emptyList())
                    },
                    modifier = Modifier.fillMaxWidth().testTag("ask_ai_advice_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (aiAdvice.isEmpty()) "Спросить совет у ИИ" else "Обновить совет")
                }
            }
        }

        // Notes and properties (with glassmorphism)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .glassmorphic(
                    shape = RoundedCornerShape(16.dp),
                    backgroundColor = glassmorphicBackground(0.55f),
                    borderColor = glassmorphicBorderColor(),
                    elevation = 6.dp
                )
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Заметки", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = person.notes ?: "Добавьте заметку о человеке, чтобы хранить контекст отношений.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (person.notes == null) Color.Gray else MaterialTheme.colorScheme.onSurface
                )
                
                if (person.city != null) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = "Город", modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Проживает в: ${person.city}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Interests Box List (with glassmorphism)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .glassmorphic(
                    shape = RoundedCornerShape(16.dp),
                    backgroundColor = glassmorphicBackground(0.55f),
                    borderColor = glassmorphicBorderColor(),
                    elevation = 6.dp
                )
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Интересы и Хобби", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onAddInterestClick, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Add, contentDescription = "Добавить")
                    }
                }

                if (interests.isEmpty()) {
                    Text("Здесь будут увлечения. Добавьте его любимое хобби, спорт или музыку.", fontSize = 13.sp, color = Color.Gray)
                } else {
                    FlowRowWithCustom(interests) { interest ->
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(interest.name, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Удалить",
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clickable { viewModel.deleteInterest(interest) },
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun FlowRowWithCustom(
    items: List<Interest>,
    content: @Composable (Interest) -> Unit
) {
    // Basic inline wrap simulation
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.take(4).forEach { item ->
            content(item)
        }
    }
}


// --- TAB 2: TIMELINE SUBVIEW ---
@Composable
fun TabTimeline(
    histories: List<ContactHistory>,
    onLogClick: () -> Unit,
    onDeleteHistory: (ContactHistory) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            SectionTitle(title = "История связи")
            Button(onClick = onLogClick, shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Записать контакт", fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (histories.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("История контактов пуста. Запишите свой первый звонок или встречу!", color = Color.Gray, fontSize = 13.sp)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(histories) { history ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val emoji = when(history.type) {
                                    "чат" -> "💬"
                                    "звонок" -> "📞"
                                    "встреча" -> "☕"
                                    "прогулка" -> "🚶"
                                    "подарок" -> "🎁"
                                    else -> "🤝"
                                }
                                Text(emoji, fontSize = 20.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(history.type.replaceFirstChar { it.uppercase() }, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                                    val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
                                    Text(sdf.format(Date(history.date)), fontSize = 11.sp, color = Color.Gray)
                                }
                                Spacer(modifier = Modifier.weight(1f))
                                val moodEmoji = when (history.mood) {
                                    "отлично" -> "🤩"
                                    "хорошо" -> "🥰"
                                    "нейтрально" -> "🙂"
                                    "сложно" -> "😕"
                                    else -> "🙂"
                                }
                                Text("Настроение: $moodEmoji", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                Spacer(modifier = Modifier.width(8.dp))
                                IconButton(onClick = { onDeleteHistory(history) }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = Color.Gray, modifier = Modifier.size(16.dp))
                                }
                            }
                            if (!history.notes.isNullOrEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(history.notes, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}


// --- TAB 3: TOPICS SUBVIEW ---
@Composable
fun TabTopics(
    topics: List<com.example.data.model.Topic>,
    onAddTopicClick: () -> Unit,
    onToggleDiscussed: (com.example.data.model.Topic, Boolean) -> Unit,
    onDeleteTopic: (com.example.data.model.Topic) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            SectionTitle(title = "Темы для общения")
            Button(
                onClick = onAddTopicClick, 
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Добавить", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (topics.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f), RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Нет тем для обсуждения.\nНажмите «Добавить», чтобы зафиксировать темы интересов!",
                    color = Color.Gray,
                    fontSize = 13.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    lineHeight = 18.sp
                )
            }
        } else {
            androidx.compose.foundation.lazy.LazyRow(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(topics) { topic ->
                    val discussed = topic.status == "обсуждено"
                    Card(
                        modifier = Modifier
                            .width(260.dp)
                            .height(200.dp)
                            .shadow(
                                elevation = 6.dp,
                                shape = RoundedCornerShape(24.dp),
                                clip = false
                            ),
                        shape = RoundedCornerShape(24.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            width = 1.dp,
                            color = if (discussed) Color.Transparent else MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (discussed) {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    // Importance level tag badge
                                    val badgeColor = when (topic.importance.lowercase()) {
                                        "высокая" -> MaterialTheme.colorScheme.primary
                                        "средняя" -> MaterialTheme.colorScheme.secondary
                                        else -> MaterialTheme.colorScheme.tertiary
                                    }
                                    Box(
                                        modifier = Modifier
                                            .background(badgeColor.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = topic.importance.uppercase(),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = badgeColor
                                        )
                                    }

                                    IconButton(
                                        onClick = { onDeleteTopic(topic) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Удалить",
                                            tint = Color.Gray.copy(alpha = 0.6f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = topic.title,
                                    fontWeight = FontWeight.ExtraBold,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (discussed) Color.Gray else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )

                                if (!topic.description.isNullOrEmpty()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = topic.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (discussed) Color.Gray.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                        maxLines = 3,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                        lineHeight = 15.sp
                                    )
                                }
                            }

                            // Bottom Status Switch
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (discussed) "✓ Обсуждено" else "Актуально",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (discussed) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                                )

                                Switch(
                                    checked = discussed,
                                    onCheckedChange = { onToggleDiscussed(topic, it) },
                                    colors = androidx.compose.material3.SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = MaterialTheme.colorScheme.secondary,
                                        uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                    modifier = Modifier.scale(0.85f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


// --- TAB 4: GIFTS SUBVIEW ---
@Composable
fun TabGifts(
    gifts: List<GiftIdea>,
    onAddGiftClick: () -> Unit,
    onStatusChange: (GiftIdea, String) -> Unit,
    onDeleteGift: (GiftIdea) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            SectionTitle(title = "Идеи подарков")
            Button(onClick = onAddGiftClick, shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Добавить идею")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (gifts.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Список подарков пуст. Напишите сюда то, что ему хотелось бы!", color = Color.Gray, fontSize = 13.sp)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                items(gifts) { gift ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🎁", fontSize = 20.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(gift.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                    Text("Ценовой диапазон: ${gift.priceRange ?: "не указан"}", fontSize = 11.sp, color = Color.Gray)
                                }
                                IconButton(onClick = { onDeleteGift(gift) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = Color.Gray)
                                }
                            }
                            if (!gift.description.isNullOrEmpty()) {
                                Text(gift.description, style = MaterialTheme.typography.bodyMedium)
                            }
                            
                            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.padding(vertical = 4.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Статус:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                                listOf("идея", "купить позже", "куплено", "подарено").forEach { st ->
                                    val act = gift.status == st
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                if (act) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                                RoundedCornerShape(6.dp)
                                            )
                                            .clickable { onStatusChange(gift, st) }
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(st, fontSize = 10.sp, color = if (act) MaterialTheme.colorScheme.onPrimaryContainer else Color.Gray)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// --- TAB 5: ACTIVITIES ---
@Composable
fun TabActivities(
    activities: List<SharedActivity>,
    onAddActivityClick: () -> Unit,
    onStatusChange: (SharedActivity, String) -> Unit,
    onDeleteActivity: (SharedActivity) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            SectionTitle(title = "Совместные планы")
            Button(onClick = onAddActivityClick, shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Добавить план")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (activities.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Нет совместных активностей. Спланируйте поход, настолки или пикник!", color = Color.Gray, fontSize = 13.sp)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                items(activities) { act ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🚀", fontSize = 20.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(act.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                    if (act.location != null) {
                                        Text("Локация: ${act.location}", fontSize = 11.sp, color = Color.Gray)
                                    }
                                }
                                IconButton(onClick = { onDeleteActivity(act) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = Color.Gray)
                                }
                            }
                            if (!act.description.isNullOrEmpty()) {
                                Text(act.description, style = MaterialTheme.typography.bodyMedium)
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.padding(vertical = 4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Состояние:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                                listOf("идея", "запланировано", "выполнено").forEach { st ->
                                    val match = act.status == st
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                if (match) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                                RoundedCornerShape(6.dp)
                                            )
                                            .clickable { onStatusChange(act, st) }
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(st, fontSize = 10.sp, color = if (match) MaterialTheme.colorScheme.onPrimaryContainer else Color.Gray)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// --- TAB 6: TASKS/REMINDERS ---
@Composable
fun TabReminders(
    reminders: List<Reminder>,
    onAddReminderClick: () -> Unit,
    onToggleDone: (Reminder) -> Unit,
    onDeleteReminder: (Reminder) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            SectionTitle(title = "Быстрые задачи")
            Button(onClick = onAddReminderClick, shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Добавить задачу")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (reminders.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Список задач пуст. Создайте задачу, чтобы не забыть отправить статью или написать!", color = Color.Gray, fontSize = 13.sp)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                items(reminders) { reminder ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = reminder.completed,
                                onCheckedChange = { onToggleDone(reminder) }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = reminder.title,
                                    fontWeight = FontWeight.Bold,
                                    color = if (reminder.completed) Color.Gray else Color.Unspecified
                                )
                                Text("Действие: ${reminder.type}", fontSize = 11.sp, color = Color.Gray)
                            }
                            IconButton(onClick = { onDeleteReminder(reminder) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }
}
