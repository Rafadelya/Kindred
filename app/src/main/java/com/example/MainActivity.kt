package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.FrmViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: FrmViewModel = viewModel()
                MainScaffold(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MainScaffold(viewModel: FrmViewModel) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // --- SCREEN CONTENT CONTAINER ---
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 76.dp) // Roomy space for the floating bottom bar
        ) {
            when (viewModel.currentScreen) {
                "dashboard" -> DashboardScreen(viewModel = viewModel)
                "people" -> PeopleScreen(viewModel = viewModel)
                "person_profile" -> ProfileScreen(viewModel = viewModel)
                "calendar" -> CalendarScreen(viewModel = viewModel)
                "insights" -> InsightsScreen(viewModel = viewModel)
                else -> DashboardScreen(viewModel = viewModel)
            }
        }

        // --- FLOATING BOTTOM NAVIGATION BAR (Apple style capsule with glassmorphism) ---
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding() // Respect system gesture bar padding
                .padding(start = 20.dp, end = 20.dp, bottom = 12.dp)
                .glassmorphic(
                    shape = RoundedCornerShape(28.dp),
                    backgroundColor = glassmorphicBackground(0.70f),
                    borderColor = glassmorphicBorderColor(),
                    elevation = 16.dp
                )
                .padding(vertical = 4.dp, horizontal = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(0.96f),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Tab 1: Dashboard
                FloatingNavItem(
                    selected = viewModel.currentScreen == "dashboard",
                    icon = Icons.Default.Home,
                    label = "Главная",
                    onClick = { viewModel.currentScreen = "dashboard" },
                    testTag = "nav_tab_dashboard"
                )

                // Tab 2: Contacts
                FloatingNavItem(
                    selected = viewModel.currentScreen == "people" || viewModel.currentScreen == "person_profile",
                    icon = Icons.Default.Person,
                    label = "Контакты",
                    onClick = { viewModel.currentScreen = "people" },
                    testTag = "nav_tab_people"
                )

                // Tab 3: Calendar
                FloatingNavItem(
                    selected = viewModel.currentScreen == "calendar",
                    icon = Icons.Default.DateRange,
                    label = "Календарь",
                    onClick = { viewModel.currentScreen = "calendar" },
                    testTag = "nav_tab_calendar"
                )

                // Tab 4: Insights
                FloatingNavItem(
                    selected = viewModel.currentScreen == "insights",
                    icon = Icons.Default.Info,
                    label = "Инсайты ИИ",
                    onClick = { viewModel.currentScreen = "insights" },
                    testTag = "nav_tab_insights"
                )
            }
        }
    }
}

@Composable
fun RowScope.FloatingNavItem(
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    val activeColor = MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)

    // Sleek spring interactions
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.15f else 1.0f,
        animationSpec = androidx.compose.animation.core.spring(
            dampingRatio = androidx.compose.animation.core.Spring.DampingRatioMediumBouncy,
            stiffness = androidx.compose.animation.core.Spring.StiffnessLow
        ),
        label = "iconScale"
    )

    Box(
        modifier = Modifier
            .weight(1f)
            .height(52.dp)
            .testTag(testTag)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .scale(iconScale)
                    .padding(vertical = 1.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) activeColor else inactiveColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = label,
                fontSize = 9.5.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) activeColor else inactiveColor
            )

            if (selected) {
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .background(activeColor, CircleShape)
                )
            } else {
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}
