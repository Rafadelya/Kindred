package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.FrmViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsightsScreen(
    viewModel: FrmViewModel,
    modifier: Modifier = Modifier
) {
    val persons by viewModel.allPersons.collectAsState()
    val groupAdvice by viewModel.groupActivityAdvice.collectAsState()
    val isGroupLoading by viewModel.isGroupAiLoading.collectAsState()

    // Filter list of relations who are neglecting contact
    val lostContacts = remember(persons) {
        persons.filter { viewModel.isLostContact(it) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("insights_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Upper card info (with glassmorphism)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .glassmorphic(
                    shape = RoundedCornerShape(20.dp),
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
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(20.dp)
        ) {
            Column {
                Text(
                    text = "🧠 Инсайты & Анализ связи",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "ИИ анализирует ваши дружеские связи и помогает укрепить общение, находя потерянные контакты и создавая новые встречи.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.9f),
                    lineHeight = 20.sp
                )
            }
        }

        // Section 1: Lost relations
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
                Text("⚠️ Ослабление контактов", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                
                if (lostContacts.isEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("✨", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Потрясающе! Вы поддерживаете связь со всеми друзьями в рамках заданных порогов важности.", fontSize = 13.sp)
                    }
                } else {
                    Text(
                        text = "Связь с этими людьми ослабла, так как время без контакта превысило установленный порог важности отношений.",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        lostContacts.forEach { person ->
                            val days = viewModel.getDaysSince(person.lastInteractionAt)
                            val limit = viewModel.getLostContactThreshold(person.priorityLevel)
                            
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                    .clickable {
                                        viewModel.selectedPersonId = person.id
                                        viewModel.currentScreen = "person_profile"
                                    }
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(person.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(person.relationshipType, fontSize = 10.sp, color = Color.Gray)
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Без связи: $days дн.", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                                    Text("Лимит: $limit дн.", fontSize = 9.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section 2: Group Meetings planning powered by Gemini AI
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("💡", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Групповой планировщик ИИ", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                
                Text(
                    text = "Хотите встретиться компанией? ИИ соберет данные об интересах ваших друзей и сгенерирует идеальные идеи для общего досуга.",
                    fontSize = 12.sp,
                    color = Color.Gray
                )

                if (isGroupLoading) {
                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (groupAdvice.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = groupAdvice,
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 20.sp
                        )
                    }
                }

                Button(
                    onClick = { viewModel.generateGroupActivitySuggestions() },
                    modifier = Modifier.fillMaxWidth().testTag("generate_group_meeting_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (groupAdvice.isEmpty()) "Спланировать групповую встречу" else "Перегенерировать план")
                }
            }
        }
    }
}
