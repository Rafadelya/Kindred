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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.Person
import com.example.ui.theme.*
import com.example.ui.viewmodel.FrmViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeopleScreen(
    viewModel: FrmViewModel,
    modifier: Modifier = Modifier
) {
    val persons by viewModel.allPersons.collectAsState()
    var searchRow by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Все") }
    var showAddDialog by remember { mutableStateOf(false) }

    // Dropdown filters list
    val filtersList = listOf("Все", "Избранные", "Давно не виделись", "Близкий круг", "Семья", "Коллеги")

    // Filter and search computation
    val filteredPersons = remember(persons, searchRow, selectedFilter) {
        persons.filter { person ->
            // Search filter
            val matchesSearch = person.name.contains(searchRow, ignoreCase = true) || 
                                (person.nickname ?: "").contains(searchRow, ignoreCase = true) ||
                                (person.city ?: "").contains(searchRow, ignoreCase = true)
            
            // Category filter
            val matchesCategory = when (selectedFilter) {
                "Все" -> !person.archived
                "Избранные" -> person.favorite && !person.archived
                "Давно не виделись" -> viewModel.isLostContact(person) && !person.archived
                "Близкий круг" -> person.priorityLevel == "inner_circle" && !person.archived
                "Семья" -> person.relationshipType == "семья" && !person.archived
                "Коллеги" -> person.relationshipType == "коллега" && !person.archived
                else -> !person.archived
            }
            matchesSearch && matchesCategory
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("people_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Search block
            OutlinedTextField(
                value = searchRow,
                onValueChange = { searchRow = it },
                placeholder = { Text("Поиск по имени, нику, городу...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Поиск") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp)
            )

            // Horizontal filters row
            androidx.compose.foundation.lazy.LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(filtersList) { filter ->
                    val selected = selectedFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter, fontSize = 12.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }

            // People core list
            if (filteredPersons.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("🔍", fontSize = 48.sp)
                        Text(
                            text = "Никто не найден",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Попробуйте изменить поисковый запрос или фильтры.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredPersons, key = { it.id }) { person ->
                        PersonRowCard(
                            person = person,
                            viewModel = viewModel,
                            onClick = {
                                viewModel.selectedPersonId = person.id
                                viewModel.currentScreen = "person_profile"
                            }
                        )
                    }
                }
            }
        }

        // Floating Action Button
        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
                .testTag("add_person_fab"),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Icon(Icons.Default.Add, contentDescription = "Добавить человека")
        }
    }

    // --- DIALOG: ADD NEW RELATIONSHIP ---
    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var nickname by remember { mutableStateOf("") }
        var birthday by remember { mutableStateOf("") }
        var gender by remember { mutableStateOf("Мужской") }
        var relationshipType by remember { mutableStateOf("друг") }
        var priorityLevel by remember { mutableStateOf("medium") }
        var city by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }
        var tagsCsv by remember { mutableStateOf("") }

        val relationTypes = listOf("друг", "близкий друг", "семья", "коллега", "знакомый", "романтический интерес", "другое")
        val priorityLevels = listOf(
            "inner_circle" to "Близкий круг ❤️",
            "high" to "Высокий 🔥",
            "medium" to "Средний 🙂",
            "low" to "Низкий ☕"
        )

        Dialog(onDismissRequest = { showAddDialog = false }) {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.85f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("👤", fontSize = 28.sp)
                            Column {
                                Text(
                                    text = "Новый контакт",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Создайте карточку друга",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                            }
                        }
                        IconButton(
                            onClick = { showAddDialog = false },
                            modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), CircleShape)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = MaterialTheme.colorScheme.onSurface)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Info Label
                        Text(
                            text = "ОСНОВНЫЕ ДАННЫЕ",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.2.sp
                        )

                        TextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Имя") },
                            placeholder = { Text("Например: Раф") },
                            modifier = Modifier.fillMaxWidth().testTag("add_person_name_input"),
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f),
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            )
                        )

                        TextField(
                            value = nickname,
                            onValueChange = { nickname = it },
                            label = { Text("Никнейм в соцсетях") },
                            placeholder = { Text("Например: @rafdarc") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f),
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            )
                        )

                        TextField(
                            value = birthday,
                            onValueChange = { birthday = it },
                            label = { Text("День рождения") },
                            placeholder = { Text("ММ-ДД или ГГГГ-ММ-ДД (например: 09-18)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f),
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            )
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Category Selector
                        Text(
                            text = "КАТЕГОРИЯ СВЯЗИ",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.2.sp
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                                .padding(4.dp)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            relationTypes.forEach { type ->
                                val isSelected = relationshipType == type
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
                                        )
                                        .clickable { relationshipType = type }
                                        .padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = type.replaceFirstChar { it.uppercase() },
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Priority Selector
                        Text(
                            text = "ПРИОРИТЕТ ОБЩЕНИЯ",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.2.sp
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            priorityLevels.forEach { (level, title) ->
                                val selected = priorityLevel == level
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f)
                                        )
                                        .clickable { priorityLevel = level }
                                        .padding(vertical = 10.dp, horizontal = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(title.split(" ")[0], fontSize = 16.sp)
                                        Text(
                                            text = title.split(" ").getOrNull(1) ?: "",
                                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 9.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                            lineHeight = 10.sp
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Location, Comments & Tags
                        Text(
                            text = "ДОПОЛНИТЕЛЬНО",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.2.sp
                        )

                        TextField(
                            value = city,
                            onValueChange = { city = it },
                            label = { Text("Город проживания") },
                            placeholder = { Text("Например: Санкт-Петербург") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f),
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            )
                        )

                        TextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("Заметки и особенности") },
                            placeholder = { Text("Например: Любит кофе флэт-уайт, интересуется робототехникой") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            maxLines = 3,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f),
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            )
                        )

                        TextField(
                            value = tagsCsv,
                            onValueChange = { tagsCsv = it },
                            label = { Text("Теги через запятую") },
                            placeholder = { Text("sport, travel, swift") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f),
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showAddDialog = false },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        ) {
                            Text("Отмена", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                if (name.isNotBlank()) {
                                    val tagList = tagsCsv.split(",")
                                        .map { it.trim().lowercase() }
                                        .filter { it.isNotEmpty() }
                                    
                                    viewModel.insertPerson(
                                        name = name.trim(),
                                        nickname = nickname.trim().ifEmpty { null },
                                        birthday = birthday.trim().ifEmpty { null },
                                        gender = gender,
                                        relationshipType = relationshipType,
                                        priorityLevel = priorityLevel,
                                        city = city.trim().ifEmpty { null },
                                        notes = notes.trim().ifEmpty { null },
                                        tags = tagList
                                    )
                                    showAddDialog = false
                                }
                            },
                            enabled = name.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                            ),
                            modifier = Modifier.weight(1.5f).testTag("save_person_button"),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Добавить", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PersonRowCard(
    person: Person,
    viewModel: FrmViewModel,
    onClick: () -> Unit
) {
    val health = remember(person) { viewModel.calculateRelationshipHealth(person) }
    val daysSinceContact = remember(person) { viewModel.getDaysSince(person.lastInteractionAt) }
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .glassmorphic(
                shape = RoundedCornerShape(18.dp),
                backgroundColor = glassmorphicBackground(0.55f),
                borderColor = glassmorphicBorderColor(),
                elevation = 4.dp
            )
            .clickable { onClick() }
            .testTag("person_card_${person.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            InitialsAvatar(name = person.name, modifier = Modifier.size(50.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = person.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (person.favorite) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Избранный",
                            tint = Color(0xFFFFB300),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val priorityColor = when (person.priorityLevel) {
                        "inner_circle" -> Color(0xFFEF5350)
                        "high" -> Color(0xFFFF9800)
                        "medium" -> Color(0xFF29B6F6)
                        else -> Color(0xFF9E9E9E)
                    }
                    val priorityName = when (person.priorityLevel) {
                        "inner_circle" -> "Близкий круг ❤️"
                        "high" -> "Высокий 🔥"
                        "medium" -> "Средний 🙂"
                        else -> "Низкий ☕"
                    }
                    Text(
                        text = priorityName,
                        fontSize = 11.sp,
                        color = priorityColor,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Box(modifier = Modifier.size(4.dp).background(Color.Gray, CircleShape))
                    
                    val healthStr = viewModel.getRelationshipHealthText(health)
                    Text(
                        text = healthStr,
                        fontSize = 11.sp,
                        color = when (health) {
                            "Strong" -> Color(0xFF4CAF50)
                            "Warm" -> Color(0xFF81C784)
                            "Cold" -> Color(0xFFFFB74D)
                            else -> Color(0xFFEF5350)
                        },
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                
                Text(
                    text = if (daysSinceContact >= 999) "Контактов пока не было" else "Последний контакт: $daysSinceContact дн. назад",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }

            IconButton(
                onClick = {
                    viewModel.updatePerson(person.copy(favorite = !person.favorite))
                },
                modifier = Modifier.testTag("favorite_button_${person.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Добавить в избранное",
                    tint = if (person.favorite) Color(0xFFFFB300) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                )
            }
        }
    }
}
