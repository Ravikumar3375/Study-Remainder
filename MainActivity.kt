@file:OptIn(ExperimentalMaterial3Api::class)
package com.example.smartstudyreminder

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.math.atan2
import kotlin.math.sqrt

// --- 1. DATA MODELS ---
data class Task(val id: Int, val title: String, val subject: String, val type: String, val priority: String, val deadline: String, val estimatedHours: String, val description: String, val status: String = "Pending", val progress: Float = 0f)
data class RoadmapGoal(val id: Int, val dayText: String, val description: String, val durationMin: String, val date: String, val content: String, val isCompleted: Boolean = false)
data class Roadmap(val id: Int, val title: String, val subject: String, val status: String, val startDate: String, val endDate: String, val goals: List<RoadmapGoal>, val isAiGenerated: Boolean = false)
data class CalendarEvent(val id: Int, val title: String, val type: String, val subject: String?, val date: String, val endDate: String?, val description: String?, val isAiGenerated: Boolean = false)
data class AppNotification(val id: Int, val title: String, val message: String, val time: String, val isRead: Boolean = false)

// --- DUMMY DATA ---
fun getDummyTasks() = listOf(
    Task(1, "Linear Algebra Assignment Ch. 4", "Mathematics", "Assignment", "High", "3 days left", "2", "Complete exercises.", status = "Active", progress = 0.25f),
    Task(2, "Physics Midterm Preparation", "Physics", "Revision", "Urgent", "4 days left", "1.5", "Review notes.", status = "Pending", progress = 0f),
    Task(3, "Read Chapters 7-9", "Computer Science", "Reading", "Medium", "7 days left", "3", "Data structures.", status = "Pending", progress = 0f),
    Task(4, "Prescripto Backend", "Computer Science", "Project", "Urgent", "1 day left", "5", "Fix MongoDB connection issues.", status = "Done", progress = 1f)
)
fun getDummyRoadmaps() = listOf(
    Roadmap(id = 1, title = "Sports Journalism & Cricket History", subject = "Journalism", status = "Active", startDate = "May 4", endDate = "May 10", goals = listOf(RoadmapGoal(1, "Day 1", "Examine team leadership dynamics, focusing on Suryakumar Yadav's captaincy.", "90min", "Today", content = "Read Chapter 1.", isCompleted = true), RoadmapGoal(2, "Day 2", "Understand and practice the chain rule and product rule for derivatives.", "120min", "Today", content = "Physics practice.", isCompleted = false)), isAiGenerated = false)
)
fun getDummyEvents() = listOf(
    CalendarEvent(10, "Case Study presentation", "Workshop", "Sports Journalism", "06-05-2026", "06-05-2026", "Final pitch and critique.", false),
    CalendarEvent(12, "Spring Break Holiday", "Holiday", null, "10-05-2026", "17-05-2026", null, false)
)

// PARUL UNIVERSITY DATA
fun getAIGeneratedEvents() = listOf(
    CalendarEvent(201, "Mid Sem Exams", "Exam", "All Subjects", "01-08-2025", "08-08-2025", "Term examinations. 🔔 Notification scheduled 2 days before.", isAiGenerated = true),
    CalendarEvent(202, "Remedial Mid Term", "Exam", "Previous Sem", "01-09-2025", "05-09-2025", "🔔 Notification scheduled for Aug 30.", isAiGenerated = true),
    CalendarEvent(203, "T/W Submission", "Project", "Term Work", "26-09-2025", "03-10-2025", "Final submissions. 🔔 Notification scheduled for Sept 24.", isAiGenerated = true),
    CalendarEvent(204, "End Sem Practical", "Exam", "Practicals", "13-10-2025", "17-10-2025", "Phase 1 of practicals. 🔔 Notification scheduled.", isAiGenerated = true),
    CalendarEvent(205, "Diwali Vacation", "Holiday", null, "19-10-2025", "02-11-2025", "Festive break!", isAiGenerated = true),
    CalendarEvent(206, "End Sem Theory Exam", "Exam", "Theory", "10-11-2025", "22-11-2025", "Final theory exams. 🔔 Notification scheduled 1 week before.", isAiGenerated = true)
)

fun getAIGeneratedTasks() = listOf(Task(101, "Midterm Examination", "Software Engineering", "Exam", "Urgent", "20/05/2026 09:00", "3", "Covering Chapters 1-5.", status = "Pending", progress = 0f))

fun getDummyNotifications() = listOf(
    AppNotification(1, "Upcoming Exam Alert! 🚨", "Mid Sem Exams for Parul University start on Aug 1st. Time to generate a roadmap!", "10 mins ago", false),
    AppNotification(2, "Task Reminder ⏰", "Your 'Physics Midterm Preparation' is marked as Urgent. You have 4 days left.", "1 hour ago", false),
    AppNotification(3, "Goal Completed! 🎉", "Great job! You finished 'Day 1' of the Sports Journalism roadmap.", "2 hours ago", false)
)

// --- TRUE ECO THEME ---
// Strict pure blacks and simple grays to literally turn off OLED pixels and save battery
val TrueEcoColorScheme = darkColorScheme(
    background = Color(0xFF000000),
    surface = Color(0xFF000000),
    primary = Color(0xFF4CAF50), // Muted green accent
    onPrimary = Color.Black,
    onSurface = Color.LightGray,
    surfaceVariant = Color.DarkGray
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var isEcoMode by remember { mutableStateOf(false) }
            val currentColors = if (isEcoMode) TrueEcoColorScheme else lightColorScheme(background = Color(0xFFF8F9FA))

            // Experience Mode = Round smooth corners. Eco Mode = Sharp square corners (less rendering)
            val currentShapes = if (isEcoMode) Shapes(small = RoundedCornerShape(0.dp), medium = RoundedCornerShape(0.dp), large = RoundedCornerShape(0.dp)) else MaterialTheme.shapes

            MaterialTheme(colorScheme = currentColors, shapes = currentShapes) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    SmartStudyApp(isEcoMode = isEcoMode, onToggleEcoMode = { isEcoMode = !isEcoMode })
                }
            }
        }
    }
}

// --- 2. ROUTING MANAGER ---
@Composable
fun SmartStudyApp(isEcoMode: Boolean, onToggleEcoMode: () -> Unit) {
    var currentScreen by remember { mutableStateOf("Dashboard") }
    var activeTask by remember { mutableStateOf<Task?>(null) }
    var activeGoal by remember { mutableStateOf<RoadmapGoal?>(null) }
    var activeRoadmapId by remember { mutableStateOf(-1) }
    var activeStatCategory by remember { mutableStateOf("") }

    val tasksList = remember { mutableStateListOf<Task>().apply { addAll(getDummyTasks()) } }
    val roadmapsList = remember { mutableStateListOf<Roadmap>().apply { addAll(getDummyRoadmaps()) } }
    val eventsList = remember { mutableStateListOf<CalendarEvent>().apply { addAll(getDummyEvents()) } }
    val context = LocalContext.current

    when (currentScreen) {
        "Dashboard" -> DashboardScreen(tasks = tasksList, roadmaps = roadmapsList, isEcoMode = isEcoMode, onToggleEcoMode = onToggleEcoMode, onNavigateToMenu = { currentScreen = it }, onNavigateToProgress = { currentScreen = "Progress" }, onToggleGoal = { rId, gId -> val rIndex = roadmapsList.indexOfFirst { it.id == rId }; if (rIndex != -1) { val r = roadmapsList[rIndex]; roadmapsList[rIndex] = r.copy(goals = r.goals.map { if (it.id == gId) it.copy(isCompleted = !it.isCompleted) else it }) } }, onStatClick = { activeStatCategory = it; currentScreen = "StatDetail" }, onUpdateStatus = { task, newStatus -> val i = tasksList.indexOfFirst { it.id == task.id }; if (i != -1) tasksList[i] = task.copy(status = newStatus, progress = if (newStatus == "Done") 1f else if (newStatus == "Pending") 0f else task.progress) })
        "StatDetail" -> StatDetailScreen(category = activeStatCategory, tasks = tasksList, isEcoMode = isEcoMode, onBack = { currentScreen = "Dashboard" }, onStartFocus = { activeTask = it; currentScreen = "Timer" }, onUpdateStatus = { task, newStatus -> val i = tasksList.indexOfFirst { it.id == task.id }; if (i != -1) tasksList[i] = task.copy(status = newStatus) }, onDeleteTask = { tasksList.remove(it) }, onEditTask = { })
        "Tasks" -> TasksScreen(tasks = tasksList, isEcoMode = isEcoMode, onToggleEcoMode = onToggleEcoMode, onNavigateToAdd = { currentScreen = "AddTask" }, onNavigateToProgress = { currentScreen = "Progress" }, onNavigateToMenu = { currentScreen = it }, onStartFocus = { activeTask = it; currentScreen = "Timer" }, onUpdateStatus = { task, newStatus -> val i = tasksList.indexOfFirst { it.id == task.id }; if (i != -1) tasksList[i] = task.copy(status = newStatus, progress = if (newStatus == "Done") 1f else if (newStatus == "Pending") 0f else task.progress) }, onDeleteTask = { tasksList.remove(it) }, onEditTask = { })
        "Roadmaps" -> RoadmapsScreen(roadmaps = roadmapsList, isEcoMode = isEcoMode, onToggleEcoMode = onToggleEcoMode, onNavigateToMenu = { currentScreen = it }, onGoalClick = { roadmapId, goal -> activeRoadmapId = roadmapId; activeGoal = goal; currentScreen = "GoalDetail" }, onAIGenerateFromSyllabus = { roadmapsList.add(0, Roadmap((100..999).random(), "Calculus 101", "Mathematics", "Active", "Today", "Next Month", listOf(), true)); Toast.makeText(context, "Generated!", Toast.LENGTH_SHORT).show() }, onNavigateToQuiz = { currentScreen = "Quiz" })
        "Quiz" -> QuizScreen(onBack = { currentScreen = "Roadmaps" }, onFinish = { currentScreen = "Roadmaps" }, isEcoMode = isEcoMode)
        "GoalDetail" -> activeGoal?.let { goal -> GoalDetailScreen(goal = goal, onBack = { currentScreen = "Roadmaps" }, onStartFocus = { activeTask = Task(-1, goal.description, "Roadmap", "Study", "High", "", goal.durationMin, ""); currentScreen = "Timer" }, onToggleComplete = { val rIndex = roadmapsList.indexOfFirst { it.id == activeRoadmapId }; if (rIndex != -1) { roadmapsList[rIndex] = roadmapsList[rIndex].copy(goals = roadmapsList[rIndex].goals.map { if (it.id == goal.id) it.copy(isCompleted = !it.isCompleted) else it }); activeGoal = activeGoal?.copy(isCompleted = !goal.isCompleted) } }, isEcoMode = isEcoMode) }
        "Calendar" -> CalendarScreen(eventsList = eventsList, isEcoMode = isEcoMode, onToggleEcoMode = onToggleEcoMode, onNavigateToMenu = { currentScreen = it }, onAIGenerateFromCalendar = { eventsList.addAll(0, getAIGeneratedEvents()); Toast.makeText(context, "Extracted!", Toast.LENGTH_SHORT).show() }, onAddManualEvent = { eventsList.add(it) })
        "AddTask" -> AddTaskScreen(onCancel = { currentScreen = "Tasks" }, onCreateTask = { tasksList.add(it); currentScreen = "Tasks" }, isEcoMode = isEcoMode)
        "Timer" -> activeTask?.let { task -> FocusTimerScreen(taskTitle = task.title, onBack = { currentScreen = "Tasks" }, onLogSession = { minutes -> if(task.id != -1) { val i = tasksList.indexOfFirst { it.id == task.id }; if (i != -1) { val p = (((task.progress * ((task.estimatedHours.toFloatOrNull() ?: 1f) * 60)) + minutes) / ((task.estimatedHours.toFloatOrNull() ?: 1f) * 60)).coerceAtMost(1f); tasksList[i] = task.copy(progress = p, status = if (p >= 1f) "Done" else "Active") } }; currentScreen = "Tasks" }, isEcoMode = isEcoMode) }
        "Progress" -> ProgressScreen(tasks = tasksList, onBack = { currentScreen = "Dashboard" }, isEcoMode = isEcoMode)
    }
}

// --- NEW DASHBOARD SCREEN ---
@Composable
fun DashboardScreen(
    tasks: List<Task>, roadmaps: List<Roadmap>, isEcoMode: Boolean, onToggleEcoMode: () -> Unit,
    onNavigateToMenu: (String) -> Unit, onNavigateToProgress: () -> Unit, onToggleGoal: (Int, Int) -> Unit,
    onStatClick: (String) -> Unit, onUpdateStatus: (Task, String) -> Unit
) {
    val todayRoadmaps = roadmaps.filter { it.status == "Active" }
    val todayGoals = todayRoadmaps.flatMap { it.goals }.take(2)
    val completedGoals = todayGoals.count { it.isCompleted }

    val totalActivityCount = tasks.size + todayGoals.size
    val totalCompletedCount = tasks.count { it.status == "Done" } + completedGoals
    val progressPercentage = if (totalActivityCount > 0) totalCompletedCount.toFloat() / totalActivityCount else 0f

    val inProgressTasks = tasks.count { it.status == "Active" }
    val highPriorityTasks = tasks.count { (it.priority == "Urgent" || it.priority == "High") && it.status != "Done" }
    val upcomingTasks = tasks.filter { it.status != "Done" }.take(3)

    // ECO vs VISUAL: Tighter layout in Eco Mode to save scrolling
    val sectionPadding = if (isEcoMode) 12.dp else 24.dp
    val spacing = if (isEcoMode) 16.dp else 24.dp

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Filled.MenuBook, contentDescription = null, tint = if(isEcoMode) Color.White else Color(0xFF6200EE)); Spacer(Modifier.width(8.dp)); Text("StudyReminder", fontWeight = FontWeight.Bold, fontSize = 18.sp) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                actions = {
                    NotificationBell(isEcoMode)
                    IconButton(onClick = onNavigateToProgress) { Icon(Icons.Filled.Analytics, contentDescription = "View Analytics") }
                    // Highlight the difference to the user
                    Text(text = if (isEcoMode) "Efficiency" else "Experience", fontSize = 12.sp, color = if(isEcoMode) Color(0xFF4CAF50) else Color(0xFF6200EE), fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
                    Switch(checked = isEcoMode, onCheckedChange = { onToggleEcoMode() }, modifier = Modifier.padding(horizontal = 8.dp))
                }
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues).verticalScroll(rememberScrollState())) {

            LazyRow(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                item { NavItem(icon = Icons.Outlined.Dashboard, text = "Dashboard", isSelected = true, onClick = { }, isEcoMode = isEcoMode) }
                item { NavItem(icon = Icons.Outlined.MenuBook, text = "Tasks", isSelected = false, onClick = { onNavigateToMenu("Tasks") }, isEcoMode = isEcoMode) }
                item { NavItem(icon = Icons.Outlined.Map, text = "Roadmaps", isSelected = false, onClick = { onNavigateToMenu("Roadmaps") }, isEcoMode = isEcoMode) }
                item { NavItem(icon = Icons.Outlined.CalendarToday, text = "Calendar", isSelected = false, onClick = { onNavigateToMenu("Calendar") }, isEcoMode = isEcoMode) }
            }
            Divider(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.padding(vertical = 8.dp))

            Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = sectionPadding)) {
                Text("Welcome back 👋", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(4.dp))
                Text("Here's your study overview for today.", fontSize = 14.sp, color = Color.Gray)

                Spacer(Modifier.height(spacing))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Daily Progress", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text("${(progressPercentage * 100).toInt()}%", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if(isEcoMode) Color.White else Color(0xFF6200EE))
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progressPercentage },
                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(if(isEcoMode) RoundedCornerShape(0.dp) else RoundedCornerShape(5.dp)),
                    color = if(isEcoMode) Color(0xFF4CAF50) else Color(0xFF6200EE),
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            // Stat Cards
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                StatCard("Total Tasks", totalActivityCount.toString(), Icons.Outlined.MenuBook, if(isEcoMode) Color.LightGray else Color(0xFF6200EE), isEcoMode) { onStatClick("Total Tasks") }
                StatCard("Completed", totalCompletedCount.toString(), Icons.Outlined.CheckCircle, Color(0xFF4CAF50), isEcoMode) { onStatClick("Completed") }
                StatCard("In Progress", inProgressTasks.toString(), Icons.Outlined.Schedule, if(isEcoMode) Color.LightGray else Color(0xFFFF9800), isEcoMode) { onStatClick("In Progress") }
                StatCard("High Priority", highPriorityTasks.toString(), Icons.Outlined.Flag, if(isEcoMode) Color.LightGray else Color(0xFFE53935), isEcoMode) { onStatClick("High Priority") }
            }

            Spacer(Modifier.height(spacing))

            Column(modifier = Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(spacing)) {

                // TODAY'S GOALS CARD
                Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(if (isEcoMode) 0.dp else 2.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = if(isEcoMode) BorderStroke(1.dp, Color.DarkGray) else null) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = if(isEcoMode) Color.White else Color(0xFF6200EE), modifier = Modifier.size(20.dp)); Spacer(Modifier.width(8.dp)); Text("Today's Goals", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
                            Text("$completedGoals/${todayGoals.size} done", color = Color.Gray, fontSize = 12.sp)
                        }
                        Spacer(Modifier.height(16.dp)); Divider(color = MaterialTheme.colorScheme.surfaceVariant)

                        todayGoals.forEachIndexed { index, goal ->
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                                val parentRoadmap = todayRoadmaps.find { it.goals.contains(goal) }?.subject ?: "General"
                                Icon(if (goal.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.Circle, contentDescription = "Toggle", tint = if (goal.isCompleted) Color(0xFF4CAF50) else Color.Gray, modifier = Modifier.size(24.dp).clickable { onToggleGoal(todayRoadmaps.first { it.goals.contains(goal) }.id, goal.id) })
                                Spacer(Modifier.width(16.dp))
                                Column {
                                    Text(goal.description, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = if(goal.isCompleted) Color.Gray else MaterialTheme.colorScheme.onSurface, textDecoration = if(goal.isCompleted) TextDecoration.LineThrough else null)
                                    Spacer(Modifier.height(4.dp))
                                    Text("$parentRoadmap • ${goal.durationMin}", fontSize = 12.sp, color = Color.Gray)
                                }
                            }
                            if (index < todayGoals.size - 1) Divider(color = MaterialTheme.colorScheme.surfaceVariant)
                        }
                    }
                }

                // UPCOMING TASKS CARD
                Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(if (isEcoMode) 0.dp else 2.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = if(isEcoMode) BorderStroke(1.dp, Color.DarkGray) else null) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Upcoming", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { onNavigateToMenu("Tasks") }) { Text("View all", color = if(isEcoMode) Color.White else Color(0xFF6200EE), fontSize = 12.sp); Icon(Icons.Filled.ArrowForward, contentDescription = null, tint = if(isEcoMode) Color.White else Color(0xFF6200EE), modifier = Modifier.size(14.dp)) }
                        }
                        Spacer(Modifier.height(16.dp)); Divider(color = MaterialTheme.colorScheme.surfaceVariant)

                        if (upcomingTasks.isEmpty()) {
                            Text("All caught up!", color = Color.Gray, modifier = Modifier.padding(vertical = 16.dp))
                        } else {
                            upcomingTasks.forEachIndexed { index, task ->
                                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                    Icon(imageVector = Icons.Outlined.Circle, contentDescription = "Mark Complete", tint = Color.Gray, modifier = Modifier.size(24.dp).clickable { onUpdateStatus(task, "Done") })
                                    Spacer(Modifier.width(16.dp))

                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        val iconColor = when(task.subject) { "Mathematics" -> Color(0xFFF44336); "Physics" -> Color(0xFF2196F3); "Computer Science" -> Color(0xFF4CAF50); else -> Color(0xFF6200EE) }
                                        Surface(color = if(isEcoMode) Color.Transparent else iconColor.copy(alpha = 0.1f), border = if(isEcoMode) BorderStroke(1.dp, Color.DarkGray) else null, shape = MaterialTheme.shapes.small, modifier = Modifier.size(40.dp)) { Icon(Icons.Filled.MenuBook, contentDescription = null, tint = if(isEcoMode) Color.LightGray else iconColor, modifier = Modifier.padding(10.dp)) }
                                        Spacer(Modifier.width(16.dp))
                                        Column {
                                            Text(task.title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                                            Spacer(Modifier.height(4.dp))
                                            Text(task.subject, fontSize = 12.sp, color = Color.Gray)
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        val pillColor = when(task.priority) { "High" -> Color(0xFFFFB74D); "Urgent" -> Color(0xFFE57373); "Medium" -> Color(0xFF81D4FA); else -> Color.LightGray }
                                        Surface(color = if(isEcoMode) Color.Transparent else pillColor.copy(alpha = 0.2f), border = if(isEcoMode) BorderStroke(1.dp, pillColor) else null, shape = MaterialTheme.shapes.small) { Text(task.priority.lowercase(), color = pillColor, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)) }
                                        Spacer(Modifier.height(6.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Outlined.Schedule, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(12.dp)); Spacer(Modifier.width(4.dp)); Text(task.deadline, fontSize = 10.sp, color = Color.Gray) }
                                    }
                                }
                                if (index < upcomingTasks.size - 1) Divider(color = MaterialTheme.colorScheme.surfaceVariant)
                            }
                        }
                    }
                }

                // --- EFFICIENCY VS EXPERIENCE LOGIC ---
                if (isEcoMode) {
                    // EFFICIENCY: Canvas rendering takes GPU resources. We disable the chart completely and show a flat list.
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, Color.DarkGray), shape = RoundedCornerShape(0.dp)) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("By Subject (Eco Mode)", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                            Text("Canvas chart disabled to save battery.", fontSize = 10.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 16.dp))
                            Divider(color = Color.DarkGray)
                            val subjectCounts = tasks.groupingBy { it.subject }.eachCount().toList()
                            subjectCounts.forEach { pair ->
                                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(pair.first, color = Color.LightGray, fontSize = 14.sp)
                                    Text(pair.second.toString(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                } else {
                    // EXPERIENCE: Full, beautiful, interactive Canvas chart
                    SubjectDonutChart(tasks = tasks)
                }

                Spacer(Modifier.height(48.dp))
            }
        }
    }
}

// Drill-down Screen for Stat Cards
@Composable
fun StatDetailScreen(category: String, tasks: List<Task>, isEcoMode: Boolean, onBack: () -> Unit, onStartFocus: (Task) -> Unit, onUpdateStatus: (Task, String) -> Unit, onDeleteTask: (Task) -> Unit, onEditTask: (Task) -> Unit) {
    val filteredTasks = tasks.filter { task -> when (category) { "Completed" -> task.status == "Done"; "In Progress" -> task.status == "Active"; "High Priority" -> task.priority == "High" || task.priority == "Urgent"; else -> true } }
    Scaffold(topBar = { TopAppBar(title = { Text(category, fontWeight = FontWeight.Bold) }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Back") } }, colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background), actions = { NotificationBell(isEcoMode) }) }) { paddingValues ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (filteredTasks.isEmpty()) { item { Text("No tasks in this category.", color = Color.Gray, modifier = Modifier.padding(16.dp)) } }
            else { items(filteredTasks) { task -> TaskCard(task = task, isEcoMode = isEcoMode, onStartFocus = { onStartFocus(task) }, onUpdateStatus = onUpdateStatus, onDeleteTask = onDeleteTask, onEditTask = onEditTask) } }
        }
    }
}

@Composable
fun StatCard(label: String, count: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, isEcoMode: Boolean, onClick: () -> Unit) {
    Card(modifier = Modifier.width(140.dp).height(120.dp).clickable { onClick() }, elevation = CardDefaults.cardElevation(if (isEcoMode) 0.dp else 2.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = if(isEcoMode) BorderStroke(1.dp, Color.DarkGray) else null, shape = MaterialTheme.shapes.medium) {
        Column(modifier = Modifier.padding(16.dp).fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Surface(color = if(isEcoMode) Color.Transparent else color.copy(alpha = 0.1f), border = if(isEcoMode) BorderStroke(1.dp, Color.DarkGray) else null, shape = MaterialTheme.shapes.small, modifier = Modifier.size(36.dp)) { Icon(icon, contentDescription = null, tint = color, modifier = Modifier.padding(8.dp)) }
            Column { Text(count, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface); Spacer(Modifier.height(4.dp)); Text(label, fontSize = 12.sp, color = Color.Gray) }
        }
    }
}

@Composable
fun NotificationBell(isEcoMode: Boolean) {
    var expanded by remember { mutableStateOf(false) }
    val notifications = remember { mutableStateListOf<AppNotification>().apply { addAll(getDummyNotifications()) } }
    val unreadCount = notifications.count { !it.isRead }

    Box {
        IconButton(onClick = { expanded = true }) {
            if (unreadCount > 0) { BadgedBox(badge = { Badge { Text(unreadCount.toString()) } }) { Icon(Icons.Outlined.Notifications, contentDescription = "Notifications", tint = if(isEcoMode) Color.LightGray else Color.Black) } }
            else { Icon(Icons.Outlined.Notifications, contentDescription = "Notifications", tint = if(isEcoMode) Color.LightGray else Color.Black) }
        }

        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.width(320.dp).background(MaterialTheme.colorScheme.surface).border(if(isEcoMode) BorderStroke(1.dp, Color.DarkGray) else BorderStroke(0.dp, Color.Transparent))) {
            Text("Notifications", fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurface)
            Divider(color = MaterialTheme.colorScheme.surfaceVariant)
            if (notifications.isEmpty()) { DropdownMenuItem(text = { Text("No new notifications", color = Color.Gray) }, onClick = { }) }
            else {
                notifications.forEach { notif ->
                    val bgColor = if (!notif.isRead) (if(isEcoMode) Color.DarkGray else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)) else Color.Transparent
                    DropdownMenuItem(modifier = Modifier.background(bgColor), text = { Column(modifier = Modifier.padding(vertical = 4.dp)) { Text(notif.title, fontWeight = if (!notif.isRead) FontWeight.Bold else FontWeight.Normal, color = MaterialTheme.colorScheme.onSurface); Spacer(Modifier.height(2.dp)); Text(notif.message, fontSize = 12.sp, color = Color.Gray, lineHeight = 16.sp); Spacer(Modifier.height(4.dp)); Text(notif.time, fontSize = 10.sp, color = if(isEcoMode) Color.LightGray else MaterialTheme.colorScheme.primary) } }, onClick = { val index = notifications.indexOf(notif); if (index != -1) notifications[index] = notif.copy(isRead = true) })
                    Divider(color = MaterialTheme.colorScheme.surfaceVariant)
                }
                if (unreadCount > 0) { DropdownMenuItem(text = { Text("Mark all as read", color = if(isEcoMode) Color.White else Color(0xFF6200EE), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) }, onClick = { for (i in notifications.indices) { notifications[i] = notifications[i].copy(isRead = true) }; expanded = false }) }
            }
        }
    }
}

// --- TASKS SCREEN ---
@Composable
fun TasksScreen(tasks: List<Task>, isEcoMode: Boolean, onToggleEcoMode: () -> Unit, onNavigateToAdd: () -> Unit, onNavigateToProgress: () -> Unit, onNavigateToMenu: (String) -> Unit, onStartFocus: (Task) -> Unit, onUpdateStatus: (Task, String) -> Unit, onDeleteTask: (Task) -> Unit, onEditTask: (Task) -> Unit) {
    var searchQuery by remember { mutableStateOf("") }; var isSearchActive by remember { mutableStateOf(false) }; var selectedFilter by remember { mutableStateOf("All") }
    val filteredTasks = tasks.filter { task -> val matchesSearch = task.title.contains(searchQuery, ignoreCase = true) || task.subject.contains(searchQuery, ignoreCase = true); val matchesFilter = if (selectedFilter == "All") true else task.status == selectedFilter; matchesSearch && matchesFilter }

    Scaffold(topBar = { TopAppBar(title = { Text("Tasks", fontSize = 16.sp) }, colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background), actions = { NotificationBell(isEcoMode); IconButton(onClick = onNavigateToProgress) { Icon(Icons.Filled.Analytics, contentDescription = "View Analytics") }; Text(text = if (isEcoMode) "Efficiency" else "Experience", fontSize = 12.sp, color = if(isEcoMode) Color(0xFF4CAF50) else Color(0xFF6200EE), fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp)); Switch(checked = isEcoMode, onCheckedChange = { onToggleEcoMode() }, modifier = Modifier.padding(horizontal = 8.dp)) }) }) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            LazyRow(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) { item { NavItem(icon = Icons.Outlined.Dashboard, text = "Dashboard", isSelected = false, onClick = { onNavigateToMenu("Dashboard") }, isEcoMode) }; item { NavItem(icon = Icons.Outlined.MenuBook, text = "Tasks", isSelected = true, onClick = { }, isEcoMode) }; item { NavItem(icon = Icons.Outlined.Map, text = "Roadmaps", isSelected = false, onClick = { onNavigateToMenu("Roadmaps") }, isEcoMode) }; item { NavItem(icon = Icons.Outlined.CalendarToday, text = "Calendar", isSelected = false, onClick = { onNavigateToMenu("Calendar") }, isEcoMode) } }
            Divider(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.padding(vertical = 8.dp))
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Study Tasks", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold); Button(onClick = onNavigateToAdd, colors = ButtonDefaults.buttonColors(containerColor = if(isEcoMode) Color(0xFF4CAF50) else Color(0xFF6200EE)), shape = MaterialTheme.shapes.small) { Icon(Icons.Filled.Add, contentDescription = "Add", modifier = Modifier.size(18.dp)); Spacer(modifier = Modifier.width(8.dp)); Text(if(isEcoMode) "Add" else "Add Task", color = if(isEcoMode) Color.Black else Color.White) } }
            SearchBar(query = searchQuery, onQueryChange = { searchQuery = it }, onSearch = { isSearchActive = false }, active = isSearchActive, onActiveChange = { isSearchActive = it }, placeholder = { Text("Search tasks...") }, leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search", tint = Color.Gray) }, trailingIcon = { if (isSearchActive) IconButton(onClick = { if (searchQuery.isNotEmpty()) searchQuery = "" else isSearchActive = false }) { Icon(Icons.Filled.Close, contentDescription = "Close") } }, modifier = Modifier.fillMaxWidth().padding(horizontal = if (isSearchActive) 0.dp else 24.dp)) { LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) { items(filteredTasks) { task -> TaskCard(task = task, isEcoMode = isEcoMode, onStartFocus = { onStartFocus(task) }, onUpdateStatus = onUpdateStatus, onDeleteTask = onDeleteTask, onEditTask = onEditTask) } } }
            LazyRow(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) { item { FilterTab("All", selectedFilter, isEcoMode) { selectedFilter = "All" } }; item { FilterTab("Pending", selectedFilter, isEcoMode) { selectedFilter = "Pending" } }; item { FilterTab("Active", selectedFilter, isEcoMode) { selectedFilter = "Active" } }; item { FilterTab("Done", selectedFilter, isEcoMode) { selectedFilter = "Done" } } }
            LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) { if (filteredTasks.isEmpty()) item { Text("No tasks for this filter.", modifier = Modifier.padding(24.dp).fillMaxWidth(), color = Color.Gray) } else items(filteredTasks) { task -> TaskCard(task = task, isEcoMode = isEcoMode, onStartFocus = { onStartFocus(task) }, onUpdateStatus = onUpdateStatus, onDeleteTask = onDeleteTask, onEditTask = onEditTask) } }
        }
    }
}

// --- SHARED COMPONENTS ---
@Composable fun NavItem(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, isSelected: Boolean, onClick: () -> Unit, isEcoMode: Boolean) { val contentColor = if (isSelected) (if(isEcoMode) Color.Black else Color.White) else Color.Gray; val bgColor = if (isSelected) (if(isEcoMode) Color(0xFF4CAF50) else Color(0xFF6200EE)) else Color.Transparent; Row(modifier = Modifier.clip(if(isEcoMode) RoundedCornerShape(0.dp) else RoundedCornerShape(16.dp)).background(bgColor).border(if(isEcoMode && !isSelected) BorderStroke(1.dp, Color.DarkGray) else BorderStroke(0.dp, Color.Transparent), shape = if(isEcoMode) RoundedCornerShape(0.dp) else RoundedCornerShape(16.dp)).clickable { onClick() }.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) { Icon(icon, contentDescription = text, tint = contentColor, modifier = Modifier.size(20.dp)); Spacer(modifier = Modifier.width(8.dp)); Text(text, color = contentColor, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) } }
@Composable fun FilterTab(title: String, selectedFilter: String, isEcoMode: Boolean, onClick: () -> Unit) { val isSelected = title == selectedFilter; Surface(shape = MaterialTheme.shapes.small, color = if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent, border = if(isEcoMode) BorderStroke(1.dp, if(isSelected) Color.LightGray else Color.DarkGray) else null, shadowElevation = if (isSelected && !isEcoMode) 2.dp else 0.dp, modifier = Modifier.clickable { onClick() }) { Text(text = title, color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Gray, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) } }

@Composable fun TaskCard(task: Task, isEcoMode: Boolean, onStartFocus: () -> Unit, onUpdateStatus: (Task, String) -> Unit, onDeleteTask: (Task) -> Unit, onEditTask: (Task) -> Unit) { val cardElevation = if (isEcoMode) 0.dp else 2.dp; val cardBorder = if (isEcoMode) BorderStroke(1.dp, Color.DarkGray) else null; val isCompleted = task.status == "Done"; var menuExpanded by remember { mutableStateOf(false) }; Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(defaultElevation = cardElevation), border = cardBorder, shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) { Column(modifier = Modifier.padding(16.dp)) { Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) { Text(text = task.title, fontSize = 20.sp, fontWeight = FontWeight.Bold, textDecoration = if (isCompleted) TextDecoration.LineThrough else null, color = if (isCompleted) Color.Gray else MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f)); Row(verticalAlignment = Alignment.CenterVertically) { Text(text = task.priority, color = if(isEcoMode) Color.LightGray else MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold); Spacer(modifier = Modifier.width(8.dp)); Box { IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(24.dp)) { Icon(Icons.Filled.MoreVert, contentDescription = "More Options") }; DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }, modifier = Modifier.background(MaterialTheme.colorScheme.surface).border(if(isEcoMode) BorderStroke(1.dp, Color.DarkGray) else BorderStroke(0.dp, Color.Transparent))) { DropdownMenuItem(text = { Text("Mark Pending") }, leadingIcon = { Icon(Icons.Filled.Schedule, contentDescription = null) }, onClick = { onUpdateStatus(task, "Pending"); menuExpanded = false }); DropdownMenuItem(text = { Text("Mark Active") }, leadingIcon = { Icon(Icons.Filled.PlayArrow, contentDescription = null) }, onClick = { onUpdateStatus(task, "Active"); menuExpanded = false }); DropdownMenuItem(text = { Text("Mark Done") }, leadingIcon = { Icon(Icons.Filled.CheckCircle, contentDescription = null) }, onClick = { onUpdateStatus(task, "Done"); menuExpanded = false }); Divider(color = MaterialTheme.colorScheme.surfaceVariant); DropdownMenuItem(text = { Text("Delete", color = Color.Red) }, leadingIcon = { Icon(Icons.Filled.Delete, contentDescription = null, tint = Color.Red) }, onClick = { onDeleteTask(task); menuExpanded = false }) } } } }; Spacer(modifier = Modifier.height(4.dp)); Row(verticalAlignment = Alignment.CenterVertically) { val statusColor = when(task.status) { "Done" -> Color(0xFF4CAF50); "Active" -> if(isEcoMode) Color.White else Color(0xFF6200EE); else -> Color.Gray }; Surface(color = if(isEcoMode) Color.Transparent else statusColor.copy(alpha = 0.15f), border = if(isEcoMode) BorderStroke(1.dp, statusColor) else null, shape = MaterialTheme.shapes.small) { Text(text = task.status, fontSize = 12.sp, color = statusColor, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) }; Spacer(modifier = Modifier.width(8.dp)); Text(text = "${task.subject} • ${task.type}", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }; Spacer(modifier = Modifier.height(8.dp)); Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text(text = "Deadline: ${task.deadline}", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = if(isEcoMode) Color.LightGray else MaterialTheme.colorScheme.primary); if (!isCompleted) IconButton(onClick = onStartFocus, modifier = Modifier.size(32.dp)) { Icon(Icons.Filled.PlayArrow, contentDescription = "Start Focus", tint = if(isEcoMode) Color.White else MaterialTheme.colorScheme.primary) } }; if (!isCompleted) { Spacer(modifier = Modifier.height(12.dp)); Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Session Progress", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant); Text("${(task.progress * 100).toInt()}%", fontSize = 12.sp, fontWeight = FontWeight.Bold) }; Spacer(modifier = Modifier.height(4.dp)); LinearProgressIndicator(progress = { task.progress }, modifier = Modifier.fillMaxWidth().height(6.dp), color = if(isEcoMode) Color(0xFF4CAF50) else MaterialTheme.colorScheme.primary, trackColor = MaterialTheme.colorScheme.surfaceVariant) } } } }

@Composable fun FocusTimerScreen(taskTitle: String, onBack: () -> Unit, onLogSession: (Float) -> Unit, isEcoMode: Boolean) { var timeLeft by remember { mutableStateOf(1500) }; var isTimerRunning by remember { mutableStateOf(false) }; var isBreakMode by remember { mutableStateOf(false) }; LaunchedEffect(key1 = isTimerRunning, key2 = timeLeft) { if (isTimerRunning && timeLeft > 0) { delay(1000L); timeLeft -= 1 } else if (timeLeft == 0) { isTimerRunning = false } }; val minutes = (timeLeft / 60).toString().padStart(2, '0'); val seconds = (timeLeft % 60).toString().padStart(2, '0'); Scaffold(topBar = { TopAppBar(title = { Text("Focus Mode") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Go Back") } }, colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background), actions = { NotificationBell(isEcoMode) }) }) { paddingValues -> Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) { Text(text = if (isBreakMode) "Break Time!" else "Focusing on:", fontSize = 20.sp, color = MaterialTheme.colorScheme.onSurfaceVariant); Spacer(modifier = Modifier.height(8.dp)); Text(text = taskTitle, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = if(isEcoMode) Color.White else MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center); Spacer(modifier = Modifier.height(48.dp)); Text(text = "$minutes:$seconds", fontSize = 80.sp, fontWeight = FontWeight.ExtraBold); Spacer(modifier = Modifier.height(48.dp)); Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) { Button(onClick = { isTimerRunning = !isTimerRunning }, modifier = Modifier.height(56.dp).weight(1f), shape = MaterialTheme.shapes.small, colors = ButtonDefaults.buttonColors(containerColor = if(isEcoMode) Color.DarkGray else MaterialTheme.colorScheme.primary)) { Text(if (isTimerRunning) "Pause" else "Start", fontSize = 18.sp, color = Color.White) }; OutlinedButton(onClick = { isTimerRunning = false; timeLeft = if (isBreakMode) 300 else 1500 }, modifier = Modifier.height(56.dp).weight(1f), shape = MaterialTheme.shapes.small, border = BorderStroke(1.dp, Color.Gray)) { Text("Reset", fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface) } }; Spacer(modifier = Modifier.height(16.dp)); Button(onClick = { if (!isBreakMode) onLogSession(25f) }, modifier = Modifier.fillMaxWidth().height(56.dp), shape = MaterialTheme.shapes.small, colors = ButtonDefaults.buttonColors(containerColor = if(isEcoMode) Color(0xFF4CAF50) else Color(0xFF6200EE))) { Text("End Session & Save Progress (25m)", fontSize = 16.sp, color = if(isEcoMode) Color.Black else Color.White) }; Spacer(modifier = Modifier.height(32.dp)); TextButton(onClick = { isBreakMode = !isBreakMode; isTimerRunning = false; timeLeft = if (isBreakMode) 300 else 1500 }) { Text(if (isBreakMode) "Switch to Study Mode (25m)" else "Switch to Break Mode (5m)", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface) } } } }
@Composable fun ProgressScreen(tasks: List<Task>, onBack: () -> Unit, isEcoMode: Boolean) { val totalTasks = tasks.size; val completedTasks = tasks.count { it.status == "Done" }; val progressPercentage = if (totalTasks > 0) completedTasks.toFloat() / totalTasks else 0f; Scaffold(topBar = { TopAppBar(title = { Text("My Progress") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Go Back") } }, colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background), actions = { NotificationBell(isEcoMode) }) }) { paddingValues -> Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) { Text("Study Journey", fontSize = 28.sp, fontWeight = FontWeight.Bold); Spacer(modifier = Modifier.height(32.dp)); Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) { Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("$totalTasks", fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = if(isEcoMode) Color.White else MaterialTheme.colorScheme.primary); Text("Total Tasks", fontSize = 16.sp) }; Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("$completedTasks", fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF4CAF50)); Text("Completed", fontSize = 16.sp) } }; Spacer(modifier = Modifier.height(48.dp)); Text("Completion Rate: ${(progressPercentage * 100).toInt()}%", fontSize = 20.sp, fontWeight = FontWeight.Medium); Spacer(modifier = Modifier.height(16.dp)); LinearProgressIndicator(progress = { progressPercentage }, modifier = Modifier.fillMaxWidth().height(16.dp).clip(if(isEcoMode) RoundedCornerShape(0.dp) else RoundedCornerShape(8.dp)), color = if(isEcoMode) Color(0xFF4CAF50) else MaterialTheme.colorScheme.primary, trackColor = MaterialTheme.colorScheme.surfaceVariant); Spacer(modifier = Modifier.height(48.dp)); if (progressPercentage == 1f) Text("🎉 Amazing job! You finished all your tasks! 🎉", fontSize = 18.sp, color = if(isEcoMode) Color.White else MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) else if (progressPercentage > 0f) Text("Keep it up! You are doing great.", fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) else Text("Time to get started on your studies!", fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) } } }
@Composable fun AddTaskScreen(onCancel: () -> Unit, onCreateTask: (Task) -> Unit, isEcoMode: Boolean) { val context = LocalContext.current; val calendar = Calendar.getInstance(); var title by remember { mutableStateOf("") }; var subject by remember { mutableStateOf("") }; var deadline by remember { mutableStateOf("") }; var estimatedHours by remember { mutableStateOf("") }; var description by remember { mutableStateOf("") }; val types = listOf("Assignment", "Exam", "Reading", "Project", "Revision", "Other"); var typeExpanded by remember { mutableStateOf(false) }; var selectedType by remember { mutableStateOf(types[0]) }; val priorities = listOf("Low", "Medium", "High", "Urgent"); var priorityExpanded by remember { mutableStateOf(false) }; var selectedPriority by remember { mutableStateOf(priorities[1]) }; val scrollState = rememberScrollState(); Scaffold(topBar = { TopAppBar(title = { Text("New Study Session") }, navigationIcon = { IconButton(onClick = onCancel) { Icon(Icons.Filled.ArrowBack, contentDescription = "Cancel") } }, colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)) }) { paddingValues -> Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(horizontal = 24.dp).verticalScroll(scrollState)) { Spacer(modifier = Modifier.height(16.dp)); OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth()); Spacer(modifier = Modifier.height(12.dp)); OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, modifier = Modifier.fillMaxWidth()); Spacer(modifier = Modifier.height(12.dp)); ExposedDropdownMenuBox(expanded = typeExpanded, onExpandedChange = { typeExpanded = !typeExpanded }) { OutlinedTextField(value = selectedType, onValueChange = {}, readOnly = true, label = { Text("Task Type") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) }, modifier = Modifier.menuAnchor().fillMaxWidth()); ExposedDropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) { types.forEach { DropdownMenuItem(text = { Text(it) }, onClick = { selectedType = it; typeExpanded = false }) } } }; Spacer(modifier = Modifier.height(12.dp)); ExposedDropdownMenuBox(expanded = priorityExpanded, onExpandedChange = { priorityExpanded = !priorityExpanded }) { OutlinedTextField(value = selectedPriority, onValueChange = {}, readOnly = true, label = { Text("Priority") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = priorityExpanded) }, modifier = Modifier.menuAnchor().fillMaxWidth()); ExposedDropdownMenu(expanded = priorityExpanded, onDismissRequest = { priorityExpanded = false }) { priorities.forEach { DropdownMenuItem(text = { Text(it) }, onClick = { selectedPriority = it; priorityExpanded = false }) } } }; Spacer(modifier = Modifier.height(12.dp)); OutlinedTextField(value = deadline, onValueChange = {}, readOnly = true, label = { Text("Deadline") }, placeholder = { Text("Tap calendar icon ->") }, trailingIcon = { IconButton(onClick = { DatePickerDialog(context, { _, year, month, dayOfMonth -> TimePickerDialog(context, { _, hourOfDay, minute -> val fMin = minute.toString().padStart(2, '0'); val fHour = hourOfDay.toString().padStart(2, '0'); deadline = "$dayOfMonth/${month + 1}/$year $fHour:$fMin" }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show() }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show() }) { Icon(Icons.Filled.DateRange, contentDescription = "Pick Date & Time") } }, modifier = Modifier.fillMaxWidth()); Spacer(modifier = Modifier.height(12.dp)); OutlinedTextField(value = estimatedHours, onValueChange = { estimatedHours = it }, label = { Text("Estimated Hours (e.g. 1.5)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth()); Spacer(modifier = Modifier.height(12.dp)); OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), minLines = 3); Spacer(modifier = Modifier.height(32.dp)); Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f).height(50.dp), shape = MaterialTheme.shapes.small) { Text("Cancel", color = MaterialTheme.colorScheme.onSurface) }; Spacer(modifier = Modifier.width(16.dp)); Button(onClick = { if (title.isNotBlank() && subject.isNotBlank()) { onCreateTask(Task((100..999).random(), title, subject, selectedType, selectedPriority, deadline, estimatedHours, description, status = "Pending")) } }, modifier = Modifier.weight(1f).height(50.dp), shape = MaterialTheme.shapes.small, colors = ButtonDefaults.buttonColors(containerColor = if(isEcoMode) Color(0xFF4CAF50) else Color(0xFF6200EE))) { Text("Create", color = if(isEcoMode) Color.Black else Color.White) } }; Spacer(modifier = Modifier.height(32.dp)) } } }

@Composable fun RoadmapsScreen(roadmaps: List<Roadmap>, isEcoMode: Boolean, onToggleEcoMode: () -> Unit, onNavigateToMenu: (String) -> Unit, onGoalClick: (Int, RoadmapGoal) -> Unit, onAIGenerateFromSyllabus: (String) -> Unit, onNavigateToQuiz: () -> Unit) { val context = LocalContext.current; var showGenerateDialog by remember { mutableStateOf(false) }; var isGeneratingQuiz by remember { mutableStateOf(false) }; LaunchedEffect(isGeneratingQuiz) { if (isGeneratingQuiz) { delay(2000); isGeneratingQuiz = false; onNavigateToQuiz() } }; Scaffold(topBar = { TopAppBar(title = { Text("Roadmaps", fontSize = 16.sp) }, colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background), actions = { NotificationBell(isEcoMode); Text(text = if (isEcoMode) "Efficiency" else "Experience", fontSize = 12.sp, color = if(isEcoMode) Color(0xFF4CAF50) else Color(0xFF6200EE), fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp)); Switch(checked = isEcoMode, onCheckedChange = { onToggleEcoMode() }, modifier = Modifier.padding(horizontal = 8.dp)) }) }) { paddingValues -> Box(modifier = Modifier.fillMaxSize()) { Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) { LazyRow(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) { item { NavItem(icon = Icons.Outlined.Dashboard, text = "Dashboard", isSelected = false, onClick = { onNavigateToMenu("Dashboard") }, isEcoMode) }; item { NavItem(icon = Icons.Outlined.MenuBook, text = "Tasks", isSelected = false, onClick = { onNavigateToMenu("Tasks") }, isEcoMode) }; item { NavItem(icon = Icons.Outlined.Map, text = "Roadmaps", isSelected = true, onClick = { }, isEcoMode) }; item { NavItem(icon = Icons.Outlined.CalendarToday, text = "Calendar", isSelected = false, onClick = { onNavigateToMenu("Calendar") }, isEcoMode) } }; Divider(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.padding(vertical = 8.dp)); Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Column { Text("Study Roadmaps", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold); Text("AI-powered daily study plans", fontSize = 14.sp, color = Color.Gray) }; Button(onClick = { showGenerateDialog = true }, colors = ButtonDefaults.buttonColors(containerColor = if(isEcoMode) Color.DarkGray else Color(0xFF6200EE)), border = if(isEcoMode) BorderStroke(1.dp, Color.White) else null, shape = MaterialTheme.shapes.small) { Icon(Icons.Filled.Add, contentDescription = "Generate", tint = Color.White, modifier = Modifier.size(18.dp)); Spacer(modifier = Modifier.width(8.dp)); Text("Generate", color = Color.White) } }; LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) { items(roadmaps) { roadmap -> RoadmapCard(roadmap = roadmap, isEcoMode = isEcoMode, onGoalClick = { goal -> onGoalClick(roadmap.id, goal) }, onGenerateQuiz = { isGeneratingQuiz = true }) } } }; AnimatedVisibility(visible = isGeneratingQuiz, modifier = Modifier.align(Alignment.Center)) { Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background.copy(alpha = 0.95f)).clickable(enabled = false) {}, contentAlignment = Alignment.Center) { Column(horizontalAlignment = Alignment.CenterHorizontally) { CircularProgressIndicator(color = if(isEcoMode) Color(0xFF4CAF50) else Color(0xFF6200EE)); Spacer(Modifier.height(16.dp)); Text("AI is reading your roadmap...", fontWeight = FontWeight.Bold, color = if(isEcoMode) Color.White else Color(0xFF6200EE)); Text("Generating personalized questions", fontSize = 12.sp, color = Color.Gray) } } } }; if (showGenerateDialog) { GenerateSyllabusDialog(onDismiss = { showGenerateDialog = false }, onGenerate = { fileName -> showGenerateDialog = false; onAIGenerateFromSyllabus(fileName) }, isEcoMode = isEcoMode) } } }
@Composable fun RoadmapCard(roadmap: Roadmap, isEcoMode: Boolean, onGoalClick: (RoadmapGoal) -> Unit, onGenerateQuiz: () -> Unit) { var expanded by remember { mutableStateOf(false) }; val completedGoals = roadmap.goals.count { it.isCompleted }; val totalGoals = roadmap.goals.size; val progress = if (totalGoals > 0) completedGoals.toFloat() / totalGoals else 0f; val cardBgColor = if (isEcoMode) MaterialTheme.colorScheme.surface else if (roadmap.isAiGenerated) Color(0xFFF3E5F5) else MaterialTheme.colorScheme.surface; val cardBorder = if (isEcoMode) { BorderStroke(if (roadmap.isAiGenerated) 2.dp else 1.dp, if (roadmap.isAiGenerated) Color(0xFF4CAF50) else Color.DarkGray) } else { if (roadmap.isAiGenerated) BorderStroke(1.dp, Color(0xFFD1C4E9)) else null }; Card(modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded }, elevation = CardDefaults.cardElevation(defaultElevation = if(isEcoMode) 0.dp else 2.dp), border = cardBorder, shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = cardBgColor)) { Column(modifier = Modifier.padding(20.dp)) { Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth()) { Surface(color = if(isEcoMode) Color.Transparent else Color(0xFF6200EE).copy(alpha = 0.1f), border = if(isEcoMode) BorderStroke(1.dp, Color.White) else null, shape = MaterialTheme.shapes.small, modifier = Modifier.size(48.dp)) { Icon(Icons.Outlined.Map, contentDescription = null, tint = if(isEcoMode) Color.White else Color(0xFF6200EE), modifier = Modifier.padding(12.dp)) }; Spacer(modifier = Modifier.width(16.dp)); Column(modifier = Modifier.weight(1f)) { Row(verticalAlignment = Alignment.CenterVertically) { Text(text = roadmap.title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface); if (roadmap.isAiGenerated) { Spacer(modifier = Modifier.width(4.dp)); Icon(Icons.Filled.AutoAwesome, contentDescription = "AI Generated", tint = if(isEcoMode) Color(0xFF4CAF50) else Color(0xFF6200EE), modifier = Modifier.size(16.dp)) } }; Text(text = roadmap.subject, fontSize = 14.sp, color = Color.Gray) }; Surface(color = if(isEcoMode) Color.Transparent else Color(0xFF4CAF50).copy(alpha = 0.1f), border = if(isEcoMode) BorderStroke(1.dp, Color(0xFF4CAF50)) else null, shape = MaterialTheme.shapes.small) { Text(text = roadmap.status, fontSize = 12.sp, color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) } }; Spacer(modifier = Modifier.height(24.dp)); Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("$completedGoals/$totalGoals goals", fontSize = 14.sp, color = Color.Gray); Text("${(progress * 100).toInt()}%", fontSize = 14.sp, color = Color.Gray) }; Spacer(modifier = Modifier.height(8.dp)); LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(if(isEcoMode) RoundedCornerShape(0.dp) else RoundedCornerShape(4.dp)), color = if(isEcoMode) Color(0xFF4CAF50) else Color(0xFF6200EE).copy(alpha = 0.4f), trackColor = MaterialTheme.colorScheme.surfaceVariant); Spacer(modifier = Modifier.height(16.dp)); Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("${roadmap.startDate} → ${roadmap.endDate}", fontSize = 12.sp, color = Color.Gray); OutlinedButton(onClick = { expanded = !expanded }, shape = MaterialTheme.shapes.small, border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)) { Icon(if(expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = "View", modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurface); Spacer(modifier = Modifier.width(8.dp)); Text(if(expanded) "Hide Days" else "View Days", color = MaterialTheme.colorScheme.onSurface) } }; AnimatedVisibility(visible = expanded) { Column(modifier = Modifier.padding(top = 16.dp)) { Divider(color = MaterialTheme.colorScheme.surfaceVariant); Spacer(modifier = Modifier.height(16.dp)); Text("Daily Goals & Content", fontSize = 16.sp, fontWeight = FontWeight.Bold); Spacer(modifier = Modifier.height(12.dp)); roadmap.goals.forEach { goal -> GoalItemCard(goal = goal, isAiGenerated = roadmap.isAiGenerated, onClick = { onGoalClick(goal) }, isEcoMode = isEcoMode); Spacer(modifier = Modifier.height(8.dp)) }; Spacer(modifier = Modifier.height(12.dp)); Button(onClick = onGenerateQuiz, modifier = Modifier.fillMaxWidth().height(50.dp), shape = MaterialTheme.shapes.small, colors = ButtonDefaults.buttonColors(containerColor = if(isEcoMode) Color.DarkGray else Color(0xFF6200EE)), border = if(isEcoMode) BorderStroke(1.dp, Color.White) else null) { Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp)); Spacer(modifier = Modifier.width(8.dp)); Text("Generate Quiz", color = Color.White) } } } } } }
@Composable fun GoalDetailScreen(goal: RoadmapGoal, onBack: () -> Unit, onStartFocus: () -> Unit, onToggleComplete: () -> Unit, isEcoMode: Boolean) { Scaffold(topBar = { TopAppBar(title = { Text(goal.dayText) }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Back") } }, colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background), actions = { NotificationBell(isEcoMode) }) }, bottomBar = { Surface(shadowElevation = if(isEcoMode) 0.dp else 8.dp, border = if(isEcoMode) BorderStroke(1.dp, Color.DarkGray) else null, color = MaterialTheme.colorScheme.surface) { Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) { OutlinedButton(onClick = onToggleComplete, modifier = Modifier.weight(1f).height(56.dp), shape = MaterialTheme.shapes.small, border = BorderStroke(1.dp, if(goal.isCompleted) Color.Gray else Color(0xFF4CAF50))) { Icon(if (goal.isCompleted) Icons.Filled.Undo else Icons.Filled.Check, contentDescription = null, tint = if(goal.isCompleted) Color.Gray else Color(0xFF4CAF50)); Spacer(Modifier.width(8.dp)); Text(if (goal.isCompleted) "Mark Incomplete" else "Mark Complete", color = if(goal.isCompleted) Color.Gray else Color(0xFF4CAF50)) }; Button(onClick = onStartFocus, modifier = Modifier.weight(1f).height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = if(isEcoMode) Color.DarkGray else Color(0xFF6200EE)), border = if(isEcoMode) BorderStroke(1.dp, Color.White) else null, shape = MaterialTheme.shapes.small) { Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White); Spacer(Modifier.width(8.dp)); Text("Start Timer", color = Color.White) } } } }) { paddingValues -> Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(24.dp).verticalScroll(rememberScrollState())) { Text(goal.description, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface); Spacer(modifier = Modifier.height(16.dp)); Row(verticalAlignment = Alignment.CenterVertically) { Surface(color = if(isEcoMode) Color.Transparent else Color(0xFF6200EE).copy(alpha = 0.1f), border = if(isEcoMode) BorderStroke(1.dp, Color.LightGray) else null, shape = MaterialTheme.shapes.small) { Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Outlined.Timer, contentDescription = null, modifier = Modifier.size(16.dp), tint = if(isEcoMode) Color.White else Color(0xFF6200EE)); Spacer(modifier = Modifier.width(6.dp)); Text(goal.durationMin, color = if(isEcoMode) Color.White else Color(0xFF6200EE), fontWeight = FontWeight.Bold, fontSize = 14.sp) } }; Spacer(modifier = Modifier.width(12.dp)); Text(goal.date, color = Color.Gray, fontSize = 14.sp); if (goal.isCompleted) { Spacer(modifier = Modifier.width(12.dp)); Surface(color = if(isEcoMode) Color.Transparent else Color(0xFF4CAF50).copy(alpha = 0.1f), border = if(isEcoMode) BorderStroke(1.dp, Color(0xFF4CAF50)) else null, shape = MaterialTheme.shapes.small) { Text("Completed", color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) } } }; Spacer(modifier = Modifier.height(32.dp)); Divider(color = MaterialTheme.colorScheme.surfaceVariant); Spacer(modifier = Modifier.height(24.dp)); Text("Study Material", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface); Spacer(modifier = Modifier.height(16.dp)); Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, color = if(isEcoMode) Color.Transparent else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f), border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)) { Text(text = goal.content, fontSize = 16.sp, lineHeight = 24.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(20.dp)) }; Spacer(modifier = Modifier.height(32.dp)); Text("Resources", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface); Spacer(modifier = Modifier.height(12.dp)); Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable { }.padding(vertical = 8.dp)) { Icon(Icons.Filled.PictureAsPdf, contentDescription = null, tint = Color.Red, modifier = Modifier.size(24.dp)); Spacer(Modifier.width(12.dp)); Text("Chapter_1_Notes.pdf", fontSize = 14.sp, color = if(isEcoMode) Color.LightGray else MaterialTheme.colorScheme.primary, textDecoration = TextDecoration.Underline) }; Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable { }.padding(vertical = 8.dp)) { Icon(Icons.Filled.Link, contentDescription = null, tint = Color.Blue, modifier = Modifier.size(24.dp)); Spacer(Modifier.width(12.dp)); Text("Reference Video Lecture", fontSize = 14.sp, color = if(isEcoMode) Color.LightGray else MaterialTheme.colorScheme.primary, textDecoration = TextDecoration.Underline) }; Spacer(modifier = Modifier.height(100.dp)) } } }
@Composable fun GoalItemCard(goal: RoadmapGoal, isAiGenerated: Boolean, onClick: () -> Unit, isEcoMode: Boolean) { Card(modifier = Modifier.fillMaxWidth().clickable { onClick() }, colors = CardDefaults.cardColors(containerColor = if (isAiGenerated && !isEcoMode) Color(0xFFF8BBD0).copy(alpha = 0.2f) else MaterialTheme.colorScheme.background), elevation = CardDefaults.cardElevation(defaultElevation = 0.dp), border = BorderStroke(1.dp, if(isAiGenerated && isEcoMode) Color(0xFF4CAF50) else MaterialTheme.colorScheme.surfaceVariant), shape = MaterialTheme.shapes.small) { Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) { Box(modifier = Modifier.size(24.dp).border(2.dp, if (goal.isCompleted) Color(0xFF4CAF50) else Color.Gray, if(isEcoMode) RoundedCornerShape(0.dp) else CircleShape).background(if (goal.isCompleted) Color(0xFF4CAF50) else Color.Transparent, if(isEcoMode) RoundedCornerShape(0.dp) else CircleShape), contentAlignment = Alignment.Center) { if (goal.isCompleted) Icon(Icons.Filled.Check, contentDescription = "Done", tint = if(isEcoMode) Color.Black else Color.White, modifier = Modifier.size(16.dp)) }; Spacer(modifier = Modifier.width(16.dp)); Column(modifier = Modifier.weight(1f)) { Text(text = "${goal.dayText}: ${goal.description}", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface, textDecoration = if (goal.isCompleted) TextDecoration.LineThrough else null); Spacer(modifier = Modifier.height(4.dp)); Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Outlined.Timer, contentDescription = "Time", modifier = Modifier.size(14.dp), tint = Color.Gray); Spacer(modifier = Modifier.width(4.dp)); Text("${goal.durationMin}  •  ${goal.date}", fontSize = 12.sp, color = Color.Gray) } }; Spacer(modifier = Modifier.width(8.dp)); Icon(Icons.Filled.KeyboardArrowRight, contentDescription = "Open", tint = Color.Gray, modifier = Modifier.size(20.dp)) } } }
@Composable fun GenerateSyllabusDialog(onDismiss: () -> Unit, onGenerate: (String) -> Unit, isEcoMode: Boolean) { var pastedText by remember { mutableStateOf("") }; var isFileSelected by remember { mutableStateOf(false) }; var simulatedFileName by remember { mutableStateOf("") }; var isProcessing by remember { mutableStateOf(false) }; val filePickerLauncher = rememberLauncherForActivityResult(contract = ActivityResultContracts.GetContent()) { uri: Uri? -> if (uri != null) { isFileSelected = true; simulatedFileName = uri.lastPathSegment ?: "Uploaded_Document.pdf" } }; LaunchedEffect(isProcessing) { if (isProcessing) { delay(3000); isProcessing = false; onGenerate(if (isFileSelected) simulatedFileName else "Pasted Text") } }; val isReadyToGenerate = isFileSelected || pastedText.isNotBlank(); Dialog(onDismissRequest = onDismiss) { Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surface, border = if(isEcoMode) BorderStroke(1.dp, Color.White) else null, modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)) { Box(modifier = Modifier.fillMaxSize()) { Column(modifier = Modifier.padding(24.dp)) { Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = if(isEcoMode) Color.White else Color(0xFF6200EE), modifier = Modifier.size(20.dp)); Spacer(Modifier.width(8.dp)); Text("Auto-Generate from Syllabus", fontWeight = FontWeight.Bold, fontSize = 16.sp) }; IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) { Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.Gray) } }; Spacer(Modifier.height(16.dp)); Text("Upload your syllabus PDF or paste the course content — AI will automatically detect subjects and build a day-by-day study roadmap for each one.", color = Color.Gray, fontSize = 13.sp, lineHeight = 18.sp); Spacer(Modifier.height(24.dp)); Text("Upload Syllabus (PDF, image, or text file)", fontWeight = FontWeight.SemiBold, fontSize = 13.sp); Spacer(Modifier.height(8.dp)); val dashedColor = if(isEcoMode) Color.LightGray else Color(0xFF6200EE).copy(alpha = 0.5f); Box(modifier = Modifier.fillMaxWidth().height(110.dp).clip(MaterialTheme.shapes.small).clickable { filePickerLauncher.launch("*/*") }.drawBehind { drawRoundRect(color = dashedColor, style = Stroke(width = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)), cornerRadius = CornerRadius(if(isEcoMode) 0f else 12.dp.toPx())) }, contentAlignment = Alignment.Center) { Column(horizontalAlignment = Alignment.CenterHorizontally) { if (isFileSelected) { Icon(Icons.Filled.Description, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(32.dp)); Spacer(Modifier.height(8.dp)); Text("File Selected", color = Color(0xFF4CAF50), fontSize = 13.sp, fontWeight = FontWeight.Bold); Text(simulatedFileName, color = Color.Gray, fontSize = 11.sp) } else { Icon(Icons.Outlined.CloudUpload, contentDescription = null, tint = if(isEcoMode) Color.White else Color(0xFF6200EE), modifier = Modifier.size(32.dp)); Spacer(Modifier.height(8.dp)); Text("Click to select syllabus file", color = if(isEcoMode) Color.White else Color(0xFF6200EE), fontSize = 13.sp); Text("Opens your phone's file manager", color = Color.Gray, fontSize = 11.sp) } } }; Spacer(Modifier.height(16.dp)); Row(verticalAlignment = Alignment.CenterVertically) { Divider(modifier = Modifier.weight(1f), color = Color.DarkGray); Text("or paste text", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 8.dp)); Divider(modifier = Modifier.weight(1f), color = Color.DarkGray) }; Spacer(Modifier.height(16.dp)); Text("Paste Syllabus / Course Content", fontWeight = FontWeight.SemiBold, fontSize = 13.sp); Spacer(Modifier.height(8.dp)); OutlinedTextField(value = pastedText, onValueChange = { pastedText = it }, modifier = Modifier.fillMaxWidth().height(140.dp), shape = MaterialTheme.shapes.small, colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = Color.DarkGray), placeholder = { Text("Paste your syllabus, course outline, or list of topics here...\n\nExample:\nMath 101 - Calculus...", color = Color.Gray, fontSize = 12.sp) }); Spacer(Modifier.height(24.dp)); Button(onClick = { isProcessing = true }, enabled = isReadyToGenerate, modifier = Modifier.fillMaxWidth().height(48.dp), colors = ButtonDefaults.buttonColors(containerColor = if(isEcoMode) Color(0xFF4CAF50) else Color(0xFFA5A6F6), disabledContainerColor = Color.DarkGray), shape = MaterialTheme.shapes.small) { Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = if(isEcoMode) Color.Black else Color.White, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("Generate Roadmaps from Syllabus", color = if(isEcoMode) Color.Black else Color.White, fontWeight = FontWeight.SemiBold) } }

    androidx.compose.animation.AnimatedVisibility(visible = isProcessing, modifier = Modifier.align(Alignment.Center)) {
        Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)).clickable(enabled = false) {}, contentAlignment = Alignment.Center) { Column(horizontalAlignment = Alignment.CenterHorizontally) { CircularProgressIndicator(color = if(isEcoMode) Color(0xFF4CAF50) else Color(0xFF6200EE)); Spacer(Modifier.height(16.dp)); Text("AI is analyzing your document...", fontWeight = FontWeight.Bold, color = if(isEcoMode) Color.White else Color(0xFF6200EE)); Text("Extracting topics & deadlines", fontSize = 12.sp, color = Color.Gray) } }
    }
}
}
}
}

// --- CALENDAR & HOME SCREENS ---
@Composable fun CalendarScreen(eventsList: List<CalendarEvent>, isEcoMode: Boolean, onToggleEcoMode: () -> Unit, onNavigateToMenu: (String) -> Unit, onAIGenerateFromCalendar: (String) -> Unit, onAddManualEvent: (CalendarEvent) -> Unit) { val context = LocalContext.current; var isProcessing by remember { mutableStateOf(false) }; var simulatedFileName by remember { mutableStateOf("") }; var showNewEventForm by remember { mutableStateOf(false) }; val filePickerLauncher = rememberLauncherForActivityResult(contract = ActivityResultContracts.GetContent()) { uri: Uri? -> if (uri != null) { simulatedFileName = uri.lastPathSegment ?: "Academic_Calendar.pdf"; isProcessing = true } }; LaunchedEffect(isProcessing) { if (isProcessing) { delay(3000); isProcessing = false; onAIGenerateFromCalendar(simulatedFileName) } }; Scaffold(topBar = { TopAppBar(title = { Text("Academic Calendar", fontSize = 16.sp) }, colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background), actions = { NotificationBell(isEcoMode); Text(text = if (isEcoMode) "Efficiency" else "Experience", fontSize = 12.sp, color = if(isEcoMode) Color(0xFF4CAF50) else Color(0xFF6200EE), fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp)); Switch(checked = isEcoMode, onCheckedChange = { onToggleEcoMode() }, modifier = Modifier.padding(horizontal = 8.dp)) }) }, floatingActionButton = { FloatingActionButton(onClick = { showNewEventForm = true }, containerColor = if(isEcoMode) Color(0xFF4CAF50) else Color(0xFF6200EE), contentColor = if(isEcoMode) Color.Black else Color.White, shape = MaterialTheme.shapes.medium) { Row(modifier = Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Filled.Add, contentDescription = "Add"); Spacer(Modifier.width(8.dp)); Text("Add Event") } } }) { paddingValues -> Box(modifier = Modifier.fillMaxSize()) { Column(modifier = Modifier.fillMaxSize().padding(paddingValues).verticalScroll(rememberScrollState())) { LazyRow(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) { item { NavItem(icon = Icons.Outlined.Dashboard, text = "Dashboard", isSelected = false, onClick = { onNavigateToMenu("Dashboard") }, isEcoMode) }; item { NavItem(icon = Icons.Outlined.MenuBook, text = "Tasks", isSelected = false, onClick = { onNavigateToMenu("Tasks") }, isEcoMode) }; item { NavItem(icon = Icons.Outlined.Map, text = "Roadmaps", isSelected = false, onClick = { onNavigateToMenu("Roadmaps") }, isEcoMode) }; item { NavItem(icon = Icons.Outlined.CalendarToday, text = "Calendar", isSelected = true, onClick = { }, isEcoMode) } }; Divider(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.padding(vertical = 8.dp)); Column(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) { Text("Smart Calendar Integration", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold); Spacer(modifier = Modifier.height(16.dp)); Text("Upload your institute's academic calendar or syllabus. AI will extract exams and deadlines.", textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant); Spacer(modifier = Modifier.height(48.dp)); val dashedColor = if(isEcoMode) Color.LightGray else Color(0xFF6200EE).copy(alpha = 0.5f); Box(modifier = Modifier.fillMaxWidth().height(160.dp).clip(MaterialTheme.shapes.small).clickable { filePickerLauncher.launch("*/*") }.drawBehind { drawRoundRect(color = dashedColor, style = Stroke(width = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)), cornerRadius = CornerRadius(if(isEcoMode) 0f else 12.dp.toPx())) }, contentAlignment = Alignment.Center) { Column(horizontalAlignment = Alignment.CenterHorizontally) { Icon(Icons.Filled.CloudUpload, contentDescription = "Upload", modifier = Modifier.size(48.dp), tint = if(isEcoMode) Color.White else Color(0xFF6200EE)); Spacer(modifier = Modifier.height(16.dp)); Text("Tap to Select Calendar File", fontWeight = FontWeight.Bold, color = if(isEcoMode) Color.White else Color(0xFF6200EE)); Text("Opens your file manager", fontSize = 12.sp, color = Color.Gray) } } }; Divider(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.padding(horizontal = 24.dp)); Spacer(Modifier.height(24.dp)); Text("Upcoming Academic Events", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 24.dp)); Spacer(Modifier.height(16.dp)); Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) { if (eventsList.isEmpty()) { Text("No events yet. Tap 'Add Event' below.", modifier = Modifier.padding(24.dp).fillMaxWidth(), color = Color.Gray, textAlign = TextAlign.Center) } else { eventsList.forEach { event -> EventCard(event = event, isEcoMode = isEcoMode) } } }; Spacer(Modifier.height(100.dp)) }; androidx.compose.animation.AnimatedVisibility(visible = isProcessing, modifier = Modifier.align(Alignment.Center)) { Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background.copy(alpha = 0.95f)).clickable(enabled = false) {}, contentAlignment = Alignment.Center) { Column(horizontalAlignment = Alignment.CenterHorizontally) { CircularProgressIndicator(color = if(isEcoMode) Color(0xFF4CAF50) else Color(0xFF6200EE)); Spacer(Modifier.height(16.dp)); Text("AI is parsing calendar dates...", fontWeight = FontWeight.Bold, color = if(isEcoMode) Color.White else Color(0xFF6200EE)); Text("Creating event schedule", fontSize = 12.sp, color = Color.Gray) } } } }; if (showNewEventForm) { NewEventDialog(onDismiss = { showNewEventForm = false }, onAddEvent = { newEvent -> onAddManualEvent(newEvent); showNewEventForm = false; Toast.makeText(context, "Event '${newEvent.title}' added!", Toast.LENGTH_SHORT).show() }, isEcoMode = isEcoMode) } } }
@Composable fun EventCard(event: CalendarEvent, isEcoMode: Boolean) { val cardBgColor = if (isEcoMode) MaterialTheme.colorScheme.surface else if (event.isAiGenerated) Color(0xFFF3E5F5) else MaterialTheme.colorScheme.surface; val cardBorder = if (isEcoMode) BorderStroke(if (event.isAiGenerated) 2.dp else 1.dp, if (event.isAiGenerated) Color(0xFF4CAF50) else Color.DarkGray) else if (event.isAiGenerated) BorderStroke(1.dp, Color(0xFFD1C4E9)) else null; Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = cardBgColor), border = cardBorder, shape = MaterialTheme.shapes.medium, elevation = CardDefaults.cardElevation(defaultElevation = if(isEcoMode) 0.dp else 1.dp)) { Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) { Surface(color = if(isEcoMode) Color.Transparent else when(event.type) { "Exam" -> Color(0xFFFFEBEE); "Project" -> Color(0xFFE8F5E9); "Holiday" -> Color(0xFFE3F2FD); else -> Color.White.copy(alpha = 0.5f) }, border = if(isEcoMode) BorderStroke(1.dp, Color.Gray) else null, shape = if(isEcoMode) RoundedCornerShape(0.dp) else CircleShape, modifier = Modifier.size(40.dp)) { Icon(imageVector = when(event.type) { "Exam" -> Icons.Outlined.EditNote; "Project" -> Icons.Outlined.Assignment; "Holiday" -> Icons.Outlined.Weekend; else -> Icons.Outlined.Event }, contentDescription = event.type, tint = if(isEcoMode) Color.LightGray else when(event.type) { "Exam" -> Color.Red; "Project" -> Color(0xFF2E7D32); "Holiday" -> Color.Blue; else -> Color(0xFF6200EE) }, modifier = Modifier.padding(8.dp)) }; Spacer(modifier = Modifier.width(16.dp)); Column(modifier = Modifier.weight(1f)) { Row(verticalAlignment = Alignment.CenterVertically) { Text(event.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface); if (event.isAiGenerated) { Spacer(Modifier.width(4.dp)); Icon(Icons.Filled.AutoAwesome, contentDescription = "AI Generated", tint = if(isEcoMode) Color(0xFF4CAF50) else Color(0xFF6200EE), modifier = Modifier.size(14.dp)) } }; Text("${event.subject ?: "General"} • ${event.type}", fontSize = 12.sp, color = Color.Gray); if (!event.description.isNullOrBlank()) { Text(event.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp)) } }; Spacer(modifier = Modifier.width(16.dp)); Column(horizontalAlignment = Alignment.End) { Text(event.date.split("-")[0], fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = if(isEcoMode) Color.White else Color(0xFF6200EE)); val dateParts = event.date.split("-"); val monthParts = if (dateParts.size > 2) "${dateParts[1]}/${dateParts[2].takeLast(2)}" else ""; Text(monthParts, fontSize = 12.sp, color = Color.Gray); if (!event.endDate.isNullOrBlank() && event.endDate != event.date) { Text("to ${event.endDate}", fontSize = 10.sp, color = Color.Red, textDecoration = TextDecoration.Underline) } } } } }
@Composable fun NewEventDialog(onDismiss: () -> Unit, onAddEvent: (CalendarEvent) -> Unit, isEcoMode: Boolean) { val context = LocalContext.current; val calendar = Calendar.getInstance(); var title by remember { mutableStateOf("") }; var subject by remember { mutableStateOf("") }; val types = listOf("Workshop", "Exam", "Reading", "Project", "Revision", "Holiday", "Other"); var typeExpanded by remember { mutableStateOf(false) }; var selectedType by remember { mutableStateOf(types[0]) }; var startDate by remember { mutableStateOf("") }; var endDate by remember { mutableStateOf("") }; var description by remember { mutableStateOf("") }; val isFormValid = title.isNotBlank() && startDate.isNotBlank(); Dialog(onDismissRequest = onDismiss) { Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surface, border = if(isEcoMode) BorderStroke(1.dp, Color.White) else null, modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)) { Column(modifier = Modifier.padding(24.dp).verticalScroll(rememberScrollState())) { Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("New Event", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface); IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.Gray) } }; Spacer(modifier = Modifier.height(16.dp)); val annotatedTitleLabel = buildAnnotatedString { append("Title "); withStyle(style = SpanStyle(color = Color.Red)) { append("*") } }; OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(annotatedTitleLabel) }, placeholder = { Text("e.g. Midterm Exam", color = Color.Gray) }, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.small); Spacer(modifier = Modifier.height(16.dp)); Column(verticalArrangement = Arrangement.spacedBy(16.dp)) { ExposedDropdownMenuBox(expanded = typeExpanded, onExpandedChange = { typeExpanded = !typeExpanded }) { OutlinedTextField(value = selectedType, onValueChange = {}, readOnly = true, label = { Text("Type") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) }, modifier = Modifier.menuAnchor().fillMaxWidth(), shape = MaterialTheme.shapes.small, colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()); ExposedDropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) { types.forEach { typeOption -> DropdownMenuItem(text = { Text(typeOption) }, onClick = { selectedType = typeOption; typeExpanded = false }) } } }; OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, placeholder = { Text("Optional", color = Color.Gray) }, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.small) }; Spacer(modifier = Modifier.height(16.dp)); Column(verticalArrangement = Arrangement.spacedBy(16.dp)) { val annotatedDateLabel = buildAnnotatedString { append("Date "); withStyle(style = SpanStyle(color = Color.Red)) { append("*") } }; OutlinedTextField(value = startDate, onValueChange = {}, readOnly = true, label = { Text(annotatedDateLabel) }, placeholder = { Text("dd-mm-yyyy", color = Color.Gray) }, trailingIcon = { IconButton(onClick = { DatePickerDialog(context, { _, year, month, dayOfMonth -> startDate = "${dayOfMonth.toString().padStart(2,'0')}-${(month + 1).toString().padStart(2,'0')}-$year" }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show() }) { Icon(Icons.Outlined.CalendarMonth, contentDescription = "Pick Date") } }, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.small); OutlinedTextField(value = endDate, onValueChange = {}, readOnly = true, label = { Text("End Date") }, placeholder = { Text("dd-mm-yyyy", color = Color.Gray) }, trailingIcon = { IconButton(onClick = { DatePickerDialog(context, { _, year, month, dayOfMonth -> endDate = "${dayOfMonth.toString().padStart(2,'0')}-${(month + 1).toString().padStart(2,'0')}-$year" }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show() }) { Icon(Icons.Outlined.CalendarMonth, contentDescription = "Pick End Date") } }, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.small) }; Spacer(modifier = Modifier.height(16.dp)); OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth().height(120.dp), shape = MaterialTheme.shapes.small, minLines = 4); Spacer(modifier = Modifier.height(32.dp)); Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) { OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(50.dp), shape = MaterialTheme.shapes.small, border = BorderStroke(1.dp, Color.DarkGray)) { Text("Cancel", color = MaterialTheme.colorScheme.onSurface) }; Button(onClick = { onAddEvent(CalendarEvent(id = (1000..9999).random(), title = title, type = selectedType, subject = if (subject.isNotBlank()) subject else null, date = startDate, endDate = if (endDate.isNotBlank()) endDate else null, description = if (description.isNotBlank()) description else null, isAiGenerated = false)) }, enabled = isFormValid, modifier = Modifier.weight(1f).height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = if(isEcoMode) Color(0xFF4CAF50) else Color(0xFF6200EE), disabledContainerColor = Color.DarkGray), shape = MaterialTheme.shapes.small) { Text("Add Event", color = if(isEcoMode) Color.Black else Color.White, fontWeight = FontWeight.SemiBold) } } } } } }

// --- INTERACTIVE DONUT CHART ---
@Composable
fun SubjectDonutChart(tasks: List<Task>) {
    val subjectCounts = tasks.groupingBy { it.subject }.eachCount().toList()
    if (subjectCounts.isEmpty()) return

    val total = subjectCounts.sumOf { it.second }.toFloat()
    var selectedSlice by remember { mutableStateOf<Pair<String, Int>?>(null) }

    val chartColors = listOf(Color(0xFF26A69A), Color(0xFF29B6F6), Color(0xFF7E57C2), Color(0xFFEC407A), Color(0xFFFFA726))

    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("By Subject (Experience Mode)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround, verticalAlignment = Alignment.CenterVertically) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(160.dp)) {
                    androidx.compose.foundation.Canvas(
                        modifier = Modifier.size(140.dp).pointerInput(Unit) {
                            detectTapGestures { offset ->
                                val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
                                val dx = offset.x - center.x
                                val dy = offset.y - center.y
                                val distance = sqrt((dx * dx) + (dy * dy))

                                if (distance > size.width / 4f && distance < size.width / 2f) {
                                    var tapAngle = (atan2(dy.toDouble(), dx.toDouble()) * 180 / Math.PI).toFloat()
                                    if (tapAngle < 0) tapAngle += 360f
                                    val normalizedTap = (tapAngle + 90f) % 360f

                                    var currentAngle = 0f
                                    selectedSlice = null
                                    for (pair in subjectCounts) {
                                        val sweep = (pair.second / total) * 360f
                                        if (normalizedTap >= currentAngle && normalizedTap <= currentAngle + sweep) { selectedSlice = pair; break }
                                        currentAngle += sweep
                                    }
                                } else { selectedSlice = null }
                            }
                        }
                    ) {
                        var startAngle = -90f
                        val baseStrokeWidth = 35.dp.toPx()
                        subjectCounts.forEachIndexed { index, pair ->
                            val sweepAngle = (pair.second / total) * 360f
                            val isSelected = selectedSlice == pair
                            drawArc(color = chartColors[index % chartColors.size], startAngle = startAngle, sweepAngle = sweepAngle - 4f, useCenter = false, style = Stroke(width = if (isSelected) baseStrokeWidth + 12f else baseStrokeWidth))
                            startAngle += sweepAngle
                        }
                    }

                    androidx.compose.animation.AnimatedVisibility(visible = selectedSlice != null, modifier = Modifier.align(Alignment.CenterEnd).offset(x = 60.dp).zIndex(1f)) {
                        selectedSlice?.let { slice ->
                            Surface(shadowElevation = 4.dp, color = Color.White, shape = RoundedCornerShape(2.dp), border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))) {
                                Text(text = "${slice.first} : ${slice.second}", modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), color = Color.Black, fontSize = 14.sp)
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    subjectCounts.forEachIndexed { index, pair ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { selectedSlice = pair }.padding(4.dp)) {
                            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(chartColors[index % chartColors.size]))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = pair.first, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = if (selectedSlice == pair) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }
            }
        }
    }
}
// --- QUIZ SCREEN ---
@Composable
fun QuizScreen(onBack: () -> Unit, onFinish: () -> Unit, isEcoMode: Boolean) {
    var selectedOption by remember { mutableStateOf(-1) }
    var isSubmitted by remember { mutableStateOf(false) }
    val question = "Based on Day 2 of your roadmap, who was praised for integrating young talent under pressure?"
    val options = listOf("Rohit Sharma", "Virat Kohli", "Suryakumar Yadav", "Jasprit Bumrah")
    val correctOption = 2

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Filled.AutoAwesome, null, tint = if(isEcoMode) Color.White else Color(0xFF6200EE)); Spacer(Modifier.width(8.dp)); Text("AI Knowledge Check", fontWeight = FontWeight.Bold) } },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.Close, "Close") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues).padding(24.dp).fillMaxSize()) {
            LinearProgressIndicator(progress = { 1f }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(if(isEcoMode) RoundedCornerShape(0.dp) else RoundedCornerShape(4.dp)), color = if(isEcoMode) Color(0xFF4CAF50) else Color(0xFF6200EE), trackColor = MaterialTheme.colorScheme.surfaceVariant)
            Spacer(Modifier.height(24.dp))
            Text("Question 1 of 1", color = Color.Gray, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(question, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface, lineHeight = 28.sp)
            Spacer(Modifier.height(32.dp))

            options.forEachIndexed { index, optionText ->
                val isSelected = selectedOption == index
                val backgroundColor = when {
                    isSubmitted && index == correctOption -> Color(0xFF4CAF50).copy(alpha = 0.2f)
                    isSubmitted && isSelected -> Color.Red.copy(alpha = 0.1f)
                    isSelected -> if(isEcoMode) Color(0xFF4CAF50).copy(alpha = 0.2f) else Color(0xFF6200EE).copy(alpha = 0.1f)
                    else -> MaterialTheme.colorScheme.surface
                }
                val borderColor = when {
                    isSubmitted && index == correctOption -> Color(0xFF4CAF50)
                    isSubmitted && isSelected -> Color.Red
                    isSelected -> if(isEcoMode) Color(0xFF4CAF50) else Color(0xFF6200EE)
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }

                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).clickable(enabled = !isSubmitted) { selectedOption = index },
                    border = BorderStroke(if (isSelected || isSubmitted) 2.dp else 1.dp, borderColor),
                    colors = CardDefaults.cardColors(containerColor = if(isEcoMode && !isSelected && !isSubmitted) Color.Transparent else backgroundColor),
                    shape = MaterialTheme.shapes.small
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = isSelected, onClick = null, colors = RadioButtonDefaults.colors(selectedColor = if(isSubmitted && index == correctOption) Color(0xFF4CAF50) else if(isEcoMode) Color(0xFF4CAF50) else Color(0xFF6200EE), unselectedColor = Color.Gray))
                        Spacer(Modifier.width(12.dp))
                        Text(optionText, fontSize = 16.sp, fontWeight = if(isSelected) FontWeight.Bold else FontWeight.Normal, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            if (!isSubmitted) {
                Button(onClick = { isSubmitted = true }, enabled = selectedOption != -1, modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = if(isEcoMode) Color(0xFF4CAF50) else Color(0xFF6200EE), disabledContainerColor = Color.DarkGray), shape = MaterialTheme.shapes.small) {
                    Text("Submit Answer", color = if(isEcoMode) Color.Black else Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                val isCorrect = selectedOption == correctOption
                Surface(color = if(isEcoMode) Color.Transparent else if (isCorrect) Color(0xFF4CAF50).copy(alpha = 0.1f) else Color.Red.copy(alpha = 0.1f), border = if(isEcoMode) BorderStroke(1.dp, if(isCorrect) Color(0xFF4CAF50) else Color.Red) else null, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (isCorrect) Icons.Filled.CheckCircle else Icons.Filled.Cancel, contentDescription = null, tint = if (isCorrect) Color(0xFF4CAF50) else Color.Red)
                        Spacer(Modifier.width(12.dp))
                        Text(if (isCorrect) "Excellent! You remembered the details perfectly." else "Incorrect. Review Day 2's notes.", color = if (isCorrect) Color(0xFF4CAF50) else Color.Red, fontWeight = FontWeight.Bold)
                    }
                }
                Button(onClick = onFinish, modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = if(isEcoMode) Color(0xFF4CAF50) else Color(0xFF6200EE)), shape = MaterialTheme.shapes.small) {
                    Text("Finish Review", color = if(isEcoMode) Color.Black else Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
