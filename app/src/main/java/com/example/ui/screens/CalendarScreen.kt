package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Person
import com.example.ui.theme.*
import com.example.ui.viewmodel.FrmViewModel
import java.text.SimpleDateFormat
import java.util.*

sealed class CalendarItem {
    data class BirthdayItem(val person: Person, val daysLeft: Int) : CalendarItem()
    data class ReminderItem(val personName: String, val title: String, val type: String, val date: Long) : CalendarItem()
    data class PlannedActivityItem(val personName: String, val title: String, val location: String?, val date: Long) : CalendarItem()
    
    val sortKey: Int
        get() = when (this) {
            is BirthdayItem -> daysLeft
            is ReminderItem -> {
                val diffMs = date - System.currentTimeMillis()
                val days = (diffMs / (1000 * 60 * 60 * 24)).toInt()
                if (days < 0) 0 else days
            }
            is PlannedActivityItem -> {
                val diffMs = date - System.currentTimeMillis()
                val days = (diffMs / (1000 * 60 * 60 * 24)).toInt()
                if (days < 0) 0 else days
            }
        }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    viewModel: FrmViewModel,
    modifier: Modifier = Modifier
) {
    val persons by viewModel.allPersons.collectAsState()
    val reminders by viewModel.allReminders.collectAsState()
    val activities by viewModel.allSharedActivities.collectAsState()

    val combinedTimeline = remember(persons, reminders, activities) {
        val list = mutableListOf<CalendarItem>()
        
        // 1. Add birthdays within 90 days
        persons.forEach { person ->
            val days = viewModel.calculateDaysUntilBirthday(person.birthday)
            if (days != null && days <= 90) {
                list.add(CalendarItem.BirthdayItem(person, days))
            }
        }
        
        // 2. Add uncompleted reminders
        reminders.filter { !it.completed }.forEach { reminder ->
            val name = persons.find { it.id == reminder.personId }?.name ?: "Друг"
            list.add(CalendarItem.ReminderItem(name, reminder.title, reminder.type, reminder.date))
        }
        
        // 3. Add planned activities
        activities.filter { it.status == "запланировано" && it.plannedDate != null }.forEach { act ->
            val name = persons.find { it.id == act.personId }?.name ?: "Друг"
            list.add(CalendarItem.PlannedActivityItem(name, act.title, act.location, act.plannedDate!!))
        }
        
        list.sortedBy { it.sortKey }
    }

    // --- CYCLING MONTHS STATE ---
    val today = remember { Calendar.getInstance() }
    var displayedCalendar by remember { mutableStateOf(Calendar.getInstance()) }
    var selectedDate by remember { mutableStateOf<Calendar?>(null) } // Specific day filter

    val year = displayedCalendar.get(Calendar.YEAR)
    val month = displayedCalendar.get(Calendar.MONTH) // 0-11

    // Russian names of months helper list
    val monthNames = remember {
        listOf(
            "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
            "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"
        )
    }

    // Days grid calculation helper fields
    val firstDayCal = remember(year, month) {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
        }
    }
    val maxDays = firstDayCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDayOfWeek = firstDayCal.get(Calendar.DAY_OF_WEEK)
    // Offset for Monday: Sun (1)->6 index, Mon (2)->0 index, etc.
    val startOffset = if (firstDayOfWeek == Calendar.SUNDAY) 6 else firstDayOfWeek - 2

    // Apply specific day filter mechanism
    val filteredTimeline = remember(combinedTimeline, selectedDate) {
        if (selectedDate == null) {
            combinedTimeline
        } else {
            val sYear = selectedDate!!.get(Calendar.YEAR)
            val sMonth = selectedDate!!.get(Calendar.MONTH)
            val sDay = selectedDate!!.get(Calendar.DAY_OF_MONTH)
            
            combinedTimeline.filter { item ->
                when (item) {
                    is CalendarItem.BirthdayItem -> {
                        if (item.person.birthday.isNullOrEmpty()) false
                        else {
                            try {
                                val sdfFull = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                val sdfShort = SimpleDateFormat("MM-dd", Locale.getDefault())
                                val bCal = Calendar.getInstance()
                                if (item.person.birthday.length == 5) {
                                    bCal.time = sdfShort.parse(item.person.birthday)!!
                                } else {
                                    bCal.time = sdfFull.parse(item.person.birthday)!!
                                }
                                bCal.get(Calendar.MONTH) == sMonth && bCal.get(Calendar.DAY_OF_MONTH) == sDay
                            } catch (e: Exception) {
                                false
                            }
                        }
                    }
                    is CalendarItem.ReminderItem -> {
                        val rCal = Calendar.getInstance().apply { timeInMillis = item.date }
                        rCal.get(Calendar.YEAR) == sYear && 
                        rCal.get(Calendar.MONTH) == sMonth && 
                        rCal.get(Calendar.DAY_OF_MONTH) == sDay
                    }
                    is CalendarItem.PlannedActivityItem -> {
                        val aCal = Calendar.getInstance().apply { timeInMillis = item.date }
                        aCal.get(Calendar.YEAR) == sYear && 
                        aCal.get(Calendar.MONTH) == sMonth && 
                        aCal.get(Calendar.DAY_OF_MONTH) == sDay
                    }
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("calendar_screen")
    ) {
        // --- APPLE DESIGN DOCK HEADER (with glassmorphism) ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .glassmorphic(
                    shape = RoundedCornerShape(24.dp),
                    backgroundColor = glassmorphicBackground(0.55f),
                    borderColor = glassmorphicBorderColor(),
                    elevation = 8.dp
                )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Header with Selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            val newCal = Calendar.getInstance().apply {
                                timeInMillis = displayedCalendar.timeInMillis
                                add(Calendar.MONTH, -1)
                            }
                            displayedCalendar = newCal
                        }
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Предыдущий месяц")
                    }

                    Text(
                        text = "${monthNames[month]} $year",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    IconButton(
                        onClick = {
                            val newCal = Calendar.getInstance().apply {
                                timeInMillis = displayedCalendar.timeInMillis
                                add(Calendar.MONTH, 1)
                            }
                            displayedCalendar = newCal
                        }
                    ) {
                        Icon(Icons.Default.ArrowForward, contentDescription = "Следующий месяц")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Days of week Labels
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val weekdays = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
                    weekdays.forEachIndexed { index, day ->
                        val isWeekend = index >= 5
                        Text(
                            text = day,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isWeekend) MaterialTheme.colorScheme.primary.copy(alpha = 0.7f) else Color.Gray.copy(alpha = 0.8f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Monthly interactive Grid
                val totalCells = startOffset + maxDays
                val rowsCount = (totalCells + 6) / 7

                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (r in 0 until rowsCount) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            for (c in 0 until 7) {
                                val cellIndex = r * 7 + c
                                if (cellIndex < startOffset || cellIndex >= totalCells) {
                                    Box(modifier = Modifier.weight(1f).aspectRatio(1f))
                                } else {
                                    val dayNum = cellIndex - startOffset + 1
                                    
                                    val isToday = today.get(Calendar.YEAR) == year && 
                                                  today.get(Calendar.MONTH) == month && 
                                                  today.get(Calendar.DAY_OF_MONTH) == dayNum

                                    val isSelected = selectedDate?.let {
                                        it.get(Calendar.YEAR) == year && 
                                        it.get(Calendar.MONTH) == month && 
                                        it.get(Calendar.DAY_OF_MONTH) == dayNum
                                    } ?: false

                                    // Check event presence for indicators on grid cell
                                    val cellBirthday = persons.any { person ->
                                        if (person.birthday.isNullOrEmpty()) false
                                        else {
                                            try {
                                                val sdfFull = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                                val sdfShort = SimpleDateFormat("MM-dd", Locale.getDefault())
                                                val bCal = Calendar.getInstance()
                                                if (person.birthday.length == 5) {
                                                    bCal.time = sdfShort.parse(person.birthday)!!
                                                } else {
                                                    bCal.time = sdfFull.parse(person.birthday)!!
                                                }
                                                bCal.get(Calendar.MONTH) == month && bCal.get(Calendar.DAY_OF_MONTH) == dayNum
                                            } catch (e: Exception) {
                                                false
                                            }
                                        }
                                    }

                                    val cellReminder = reminders.any { reminder ->
                                        if (reminder.completed) false
                                        else {
                                            val rCal = Calendar.getInstance().apply { timeInMillis = reminder.date }
                                            rCal.get(Calendar.YEAR) == year && 
                                            rCal.get(Calendar.MONTH) == month && 
                                            rCal.get(Calendar.DAY_OF_MONTH) == dayNum
                                        }
                                    }

                                    val cellActivity = activities.any { act ->
                                        if (act.status != "запланировано" || act.plannedDate == null) false
                                        else {
                                            val aCal = Calendar.getInstance().apply { timeInMillis = act.plannedDate!! }
                                            aCal.get(Calendar.YEAR) == year && 
                                            aCal.get(Calendar.MONTH) == month && 
                                            aCal.get(Calendar.DAY_OF_MONTH) == dayNum
                                        }
                                    }

                                    DayCellItem(
                                        dayNum = dayNum,
                                        isToday = isToday,
                                        isSelected = isSelected,
                                        hasBirthday = cellBirthday,
                                        hasReminder = cellReminder,
                                        hasActivity = cellActivity,
                                        onClick = {
                                            selectedDate = if (isSelected) {
                                                null
                                            } else {
                                                Calendar.getInstance().apply {
                                                    set(Calendar.YEAR, year)
                                                    set(Calendar.MONTH, month)
                                                    set(Calendar.DAY_OF_MONTH, dayNum)
                                                    set(Calendar.HOUR_OF_DAY, 0)
                                                    set(Calendar.MINUTE, 0)
                                                    set(Calendar.SECOND, 0)
                                                    set(Calendar.MILLISECOND, 0)
                                                }
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Selected filter banner row
        if (selectedDate != null) {
            val sdfStr = remember(selectedDate) { SimpleDateFormat("dd MMMM yyyy", Locale("ru")) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Показ на: ${sdfStr.format(selectedDate!!.time)}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Сброс",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier
                        .clickable { selectedDate = null }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        // Scrollable Event Timeline view list
        if (filteredTimeline.isEmpty()) {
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
                    Text("🎈", fontSize = 42.sp)
                    Text(
                        text = if (selectedDate != null) "На этот день ничего нет" else "Календарь пуст",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (selectedDate != null) "Выберите другую дату в календарике." else "Создайте напоминания друзьям в карточках.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 32.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredTimeline) { item ->
                    when (item) {
                        is CalendarItem.BirthdayItem -> {
                            CalendarBirthdayCard(item)
                        }
                        is CalendarItem.ReminderItem -> {
                            CalendarReminderCard(item)
                        }
                        is CalendarItem.PlannedActivityItem -> {
                            CalendarActivityCard(item)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DayCellItem(
    dayNum: Int,
    isToday: Boolean,
    isSelected: Boolean,
    hasBirthday: Boolean,
    hasReminder: Boolean,
    hasActivity: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .aspectRatio(0.95f)
            .clip(RoundedCornerShape(12.dp))
            .background(
                color = when {
                    isSelected -> MaterialTheme.colorScheme.primary
                    else -> Color.Transparent
                }
            )
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(
                    color = if (isToday && !isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.Transparent,
                    shape = CircleShape
                )
                .border(
                    width = if (isToday && !isSelected) 1.dp else 0.dp,
                    color = if (isToday && !isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = dayNum.toString(),
                fontSize = 13.sp,
                fontWeight = if (isToday || isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                color = when {
                    isSelected -> Color.White
                    isToday -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.onSurface
                }
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        // Multiple event dots beneath each day cell item
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val indicatorColor = if (isSelected) Color.White else MaterialTheme.colorScheme.primary
            if (hasBirthday) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .background(if (isSelected) Color.White else Color(0xFFFF5252), CircleShape)
                )
            }
            if (hasReminder) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .background(if (isSelected) Color.White else Color(0xFF00B0FF), CircleShape)
                )
            }
            if (hasActivity) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .background(if (isSelected) Color.White else Color(0xFF00E676), CircleShape)
                )
            }
        }
    }
}

@Composable
fun CalendarBirthdayCard(item: CalendarItem.BirthdayItem) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .glassmorphic(
                shape = RoundedCornerShape(16.dp),
                backgroundColor = glassmorphicBackground(0.50f),
                borderColor = glassmorphicBorderColor(),
                elevation = 4.dp
            )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(Color(0xFFFFEBEE), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("🎂", fontSize = 22.sp)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "День рождения: ${item.person.name}",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "Дата: ${item.person.birthday}",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            Box(
                modifier = Modifier
                    .background(
                        if (item.daysLeft <= 7) Color(0xFFE53935) else Color(0xFFFFB300),
                        RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (item.daysLeft == 0) "Сегодня! 🎉" else "Через ${item.daysLeft} дн.",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun CalendarReminderCard(item: CalendarItem.ReminderItem) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .glassmorphic(
                shape = RoundedCornerShape(16.dp),
                backgroundColor = glassmorphicBackground(0.50f),
                borderColor = glassmorphicBorderColor(),
                elevation = 4.dp
            )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(Color(0xFFE0F7FA), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = null,
                    tint = Color(0xFF00ACC1)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "Контакт: ${item.personName} • Задача: ${item.type}",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            
            val sdf = remember { SimpleDateFormat("dd MMM", Locale.getDefault()) }
            Box(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = sdf.format(Date(item.date)),
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun CalendarActivityCard(item: CalendarItem.PlannedActivityItem) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .glassmorphic(
                shape = RoundedCornerShape(16.dp),
                backgroundColor = glassmorphicBackground(0.50f),
                borderColor = glassmorphicBorderColor(),
                elevation = 4.dp
            )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(Color(0xFFE8F5E9), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("🚀", fontSize = 22.sp)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "Планы с: ${item.personName} ${if (item.location != null) "• " + item.location else ""}",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            
            val sdf = remember { SimpleDateFormat("dd MMM", Locale.getDefault()) }
            Box(
                modifier = Modifier
                    .background(Color(0xFF4CAF50), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = sdf.format(Date(item.date)),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
