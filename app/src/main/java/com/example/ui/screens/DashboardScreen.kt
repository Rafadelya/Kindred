package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.Person
import com.example.ui.theme.*
import com.example.ui.viewmodel.FrmViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: FrmViewModel,
    modifier: Modifier = Modifier
) {
    val persons by viewModel.allPersons.collectAsState()
    val reminders by viewModel.allReminders.collectAsState()
    val contactHistories by viewModel.allContactHistories.collectAsState()

    var showQuickLogDialog by remember { mutableStateOf(false) }
    var quickLogPersonId by remember { mutableStateOf<Int?>(null) }

    // Analytics: Find lost contacts
    val lostContacts = remember(persons) {
        persons.filter { viewModel.isLostContact(it) }.take(3)
    }

    // Analytics: Find upcoming birthdays within 30 days
    val upcomingBirthdays = remember(persons) {
        persons.mapNotNull { person ->
            val days = viewModel.calculateDaysUntilBirthday(person.birthday)
            if (days != null && days <= 30) person to days else null
        }.sortedBy { it.second }.take(3)
    }

    // Pending reminders
    val activeReminders = remember(reminders) {
        reminders.filter { !it.completed }.take(4)
    }

    // Setup logging variables
    var interactionType by remember { mutableStateOf("встреча") }
    var interactionNotes by remember { mutableStateOf("") }
    var interactionMood by remember { mutableStateOf("хорошо") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- GREETING AND RECAP (with glassmorphism) ---
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassmorphic(
                        shape = RoundedCornerShape(24.dp),
                        backgroundColor = Color.Transparent,
                        borderColor = Color.White.copy(alpha = 0.35f),
                        elevation = 12.dp
                    )
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.85f)
                            )
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(24.dp)
            ) {
                Column {
                    Text(
                        text = "Привет, Раф! 👋",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Вот обзор твоих отношений на сегодня. Поддерживай контакт с важными людьми осознанно.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.9f),
                        lineHeight = 22.sp
                    )
                }
            }
        }

        // --- CORE METRICS HUB ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val strongCount = persons.count { viewModel.calculateRelationshipHealth(it) == "Strong" }
                val warmCount = persons.count { viewModel.calculateRelationshipHealth(it) == "Warm" }
                val coldCount = persons.count { viewModel.calculateRelationshipHealth(it) == "Cold" }
                val neglectedCount = persons.count { viewModel.calculateRelationshipHealth(it) == "Neglected" }

                MetricCard(
                    title = "Крепкие", 
                    value = strongCount.toString(), 
                    icon = "🌟", 
                    color = Color(0xFF4CAF50),
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "Угасают", 
                    value = (coldCount + neglectedCount).toString(), 
                    icon = "⏳", 
                    color = Color(0xFFFF9800),
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "Всего", 
                    value = persons.size.toString(), 
                    icon = "👥", 
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // --- INCIDENT 1: LOST CONTACT ALERTS ---
        if (lostContacts.isNotEmpty()) {
            item {
                SectionTitle(title = "⚠️ Давно не общались")
            }
            items(lostContacts) { person ->
                val daysElapsed = viewModel.getDaysSince(person.lastInteractionAt)
                val threshold = viewModel.getLostContactThreshold(person.priorityLevel)
                
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassmorphic(
                            shape = RoundedCornerShape(18.dp),
                            backgroundColor = glassmorphicBackground(0.50f),
                            borderColor = glassmorphicBorderColor(),
                            elevation = 6.dp
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                InitialsAvatar(name = person.name, modifier = Modifier.size(40.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = person.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${person.relationshipType.replaceFirstChar { it.uppercase() }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    viewModel.selectedPersonId = person.id
                                    viewModel.currentScreen = "person_profile"
                                }
                            ) {
                                Icon(Icons.Default.ArrowForward, contentDescription = "Профиль")
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Уведомление",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Без связи $daysElapsed дней (порог: $threshold дней)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    quickLogPersonId = person.id
                                    interactionType = "чат"
                                    interactionNotes = ""
                                    interactionMood = "хорошо"
                                    showQuickLogDialog = true
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("log_contact_button_${person.id}"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary
                                )
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Был контакт", fontSize = 12.sp)
                            }
                            
                            OutlinedButton(
                                onClick = {
                                    viewModel.selectedPersonId = person.id
                                    viewModel.currentScreen = "person_profile"
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Проверить темы", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // --- INCIDENT 2: BIRTHDAY INTELLIGENCE ---
        if (upcomingBirthdays.isNotEmpty()) {
            item {
                SectionTitle(title = "🎂 Дни рождения скоро")
            }
            items(upcomingBirthdays) { (person, days) ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassmorphic(
                            shape = RoundedCornerShape(18.dp),
                            backgroundColor = glassmorphicBackground(0.50f),
                            borderColor = glassmorphicBorderColor(),
                            elevation = 6.dp
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color(0xFFFFCDD2), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🎁", fontSize = 20.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = person.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (days == 0) "Сегодня день рождения! 🎉" else "Через $days дней (${person.birthday})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (days <= 3) Color(0xFFD32F2F) else MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Button(
                            onClick = {
                                viewModel.selectedPersonId = person.id
                                viewModel.currentScreen = "person_profile"
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Подарки", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // --- INCIDENT 3: PENDING FOLLOW UPS ---
        if (activeReminders.isNotEmpty()) {
            item {
                SectionTitle(title = "📌 Напоминания & Задачи")
            }
            items(activeReminders) { reminder ->
                val personName = remember(persons) {
                    persons.find { it.id == reminder.personId }?.name ?: "Друг"
                }
                
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassmorphic(
                            shape = RoundedCornerShape(14.dp),
                            backgroundColor = glassmorphicBackground(0.50f),
                            borderColor = glassmorphicBorderColor(),
                            elevation = 4.dp
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Checkbox(
                                checked = reminder.completed,
                                onCheckedChange = { viewModel.toggleReminderCompleted(reminder) }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = reminder.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Для: $personName • Категория: ${reminder.type}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }
                        
                        val sdf = remember { SimpleDateFormat("dd MMM", Locale.getDefault()) }
                        Text(
                            text = sdf.format(Date(reminder.date)),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }

        // --- EMPTY FOOTER SPINDLE ---
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🌟 Все данные хранятся локально",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
        }
    }

    // --- QUICK LOG DIAGLOGUE CAPABILITY ---
    if (showQuickLogDialog && quickLogPersonId != null) {
        val selectedPersonLog = persons.find { it.id == quickLogPersonId }
        val displayName = selectedPersonLog?.name ?: "Друг"

        Dialog(onDismissRequest = { showQuickLogDialog = false }) {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("✍️", fontSize = 28.sp)
                            Column {
                                Text(
                                    text = "Быстрый контакт",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Запись встречи с $displayName",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Type Picker
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "ТИП ВЗАИМОДЕЙСТВИЯ",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.2.sp
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val typesMap = listOf(
                                "встреча" to "👥 Встреча",
                                "звонок" to "📞 Звонок",
                                "чат" to "💬 Чат",
                                "прогулка" to "🚶 Прогулка"
                            )
                            typesMap.forEach { (type, label) ->
                                val selected = interactionType == type
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                                        )
                                        .clickable { interactionType = type }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label.split(" ")[1],
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    // Mood Picker
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "НАСТРОЕНИЕ КОНТАКТА",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.2.sp
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf(
                                "отлично" to "🤩",
                                "хорошо" to "🥰",
                                "нейтрально" to "🙂",
                                "сложно" to "😕"
                            ).forEach { (mood, emoji) ->
                                val selected = interactionMood == mood
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f)
                                        )
                                        .clickable { interactionMood = mood }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(emoji, fontSize = 22.sp)
                                        Text(
                                            text = mood.replaceFirstChar { it.uppercase() },
                                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 9.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Notes
                    TextField(
                        value = interactionNotes,
                        onValueChange = { interactionNotes = it },
                        label = { Text("Заметка (что обсуждали, детали)") },
                        placeholder = { Text("Например: Договорились встретиться в следующую пятницу") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f),
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        )
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { showQuickLogDialog = false },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        ) {
                            Text("Отмена", fontWeight = FontWeight.Bold)
                        }
                        
                        Button(
                            onClick = {
                                viewModel.logContactInteraction(
                                    personId = quickLogPersonId!!,
                                    type = interactionType,
                                    notes = interactionNotes,
                                    mood = interactionMood
                                )
                                showQuickLogDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .weight(1.5f)
                                .testTag("submit_quick_log"),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Сохранить", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(18.dp)
                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(2.dp))
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    icon: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.glassmorphic(
            shape = RoundedCornerShape(18.dp),
            backgroundColor = glassmorphicBackground(0.55f),
            borderColor = glassmorphicBorderColor(),
            elevation = 6.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(icon, fontSize = 22.sp)
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(color, CircleShape)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun InitialsAvatar(
    name: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.primaryContainer,
    textColor: Color = MaterialTheme.colorScheme.onPrimaryContainer
) {
    val initials = remember(name) {
        if (name.isEmpty()) "?" else {
            val parts = name.trim().split(" ")
            if (parts.size >= 2) {
                "${parts[0].firstOrNull() ?: ""}${parts[1].firstOrNull() ?: ""}".uppercase()
            } else {
                "${name.firstOrNull() ?: ""}".uppercase()
            }
        }
    }
    
    Box(
        modifier = modifier
            .background(backgroundColor, CircleShape)
            .clip(CircleShape)
            .border(
                width = 1.5.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}
