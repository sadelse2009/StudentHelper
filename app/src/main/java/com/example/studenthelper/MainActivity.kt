package com.example.studenthelper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

data class Lesson(val time: String, val subject: String, val room: String, val teacher: String)
data class Deadline(val id: Int, val title: String, val date: String, val isDone: Boolean = false)
data class Note(val id: Int, val subject: String, val text: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                StudentHelperApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentHelperApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Пары", "Дедлайны", "Заметки", "Фокус")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Помощник студента", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, title ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {
                            Icon(
                                imageVector = when (index) {
                                    0 -> Icons.Default.DateRange
                                    1 -> Icons.Default.CheckCircle
                                    2 -> Icons.Default.Edit
                                    else -> Icons.Default.Timer
                                },
                                contentDescription = title
                            )
                        },
                        label = { Text(title) }
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (selectedTab) {
                0 -> ScheduleScree
09:50
n()
                1 -> DeadlinesScreen()
                2 -> NotesScreen()
                3 -> PomodoroScreen()
            }
        }
    }
}

@Composable
fun ScheduleScreen() {
    val lessons = remember {
        listOf(
            Lesson("09:00 - 10:30", "Высшая математика", "Ауд. 304", "Иванов И.И."),
            Lesson("10:45 - 12:15", "Программирование (Kotlin)", "Ауд. 112", "Петров П.П."),
            Lesson("13:00 - 14:30", "Базы данных", "Ауд. 405", "Сидорова А.В."),
            Lesson("14:45 - 16:15", "Английский язык", "Ауд. 201", "Смирнова Е.Н.")
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(lessons) { lesson ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(lesson.time, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(lesson.subject, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Text("${lesson.room} • ${lesson.teacher}", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
fun DeadlinesScreen() {
    var tasks by remember {
        mutableStateOf(
            listOf(
                Deadline(1, "Сдать лабу по Kotlin", "Завтра, 18:00"),
                Deadline(2, "Курсовая: глава 1", "Пятница"),
                Deadline(3, "Подготовиться к коллоквиуму", "Понедельник")
            )
        )
    }
    var newTitle by remember { mutableStateOf("") }
    var newDate by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = newTitle,
onValueChange = { newTitle = it },
label = { Text("Задача / долг") },
modifier = Modifier.fillMaxWidth()
)
Spacer(Modifier.height(8.dp))
Row(verticalAlignment = Alignment.CenterVertically) {
OutlinedTextField(
value = newDate,
onValueChange = { newDate = it },
label = { Text("Срок сдачи") },
modifier = Modifier.weight(1f)
)
Spacer(Modifier.width(8.dp))
Button(onClick = {
if (newTitle.isNotBlank()) {
val nextId = (tasks.maxOfOrNull { it.id } ?: 0) + 1
tasks = tasks + Deadline(nextId, newTitle, newDate.ifBlank { "Без срока" })
newTitle = ""
newDate = ""
}
}) {
Text("Добавить")
}
}
Spacer(Modifier.height(16.dp))
LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
items(tasks, key = { it.id }) { task ->
Card(modifier = Modifier.fillMaxWidth()) {
Row(
modifier = Modifier.padding(12.dp),
verticalAlignment = Alignment.CenterVertically
) {
Checkbox(
checked = task.isDone,
onCheckedChange = { checked ->
tasks = tasks.map { if (it.id == task.id) it.copy(isDone = checked) else it }
}
)
Column(modifier = Modifier.weight(1f).padding(horizontal = 8.dp)) {
Text(
text = task.title,
fontWeight = FontWeight.Medium,
textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None
)
Text(task.date, style = MaterialTheme.typography.bodySmall)
}
IconButton(onClick = { tasks = tasks.filterNot { it.id == task.id } }) {
Icon(Icons.Default.Delete, contentDescription = "Удалить")
}
}
}
}
}
}
}
@Composable
fun NotesScreen() {
var notes by remember {
mutableStateOf(
listOf(
Note(1, "Математика", "Формула Ньютона-Лейбница для интегралов"),
Note(2, "Kotlin", "val — неизменяемая переменная, var — изменяемая")
)
)
}
var subject by remember { mutableStateOf("") }
var text by remember { mutableStateOf("") }
Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
OutlinedTextField(
value = subject,
onValueChange = { subject = it },
label = { Text("Предмет") },
modifier = Modifier.fillMaxWidth()
)
Spacer(Modifier.height(8.dp))
OutlinedTextField(
value = text,
onValueChange = { text = it },
label = { Text("Текст конспекта / шпаргалки") },
modifier = Modifier.fillMaxWi
09:50
dth()
)
Spacer(Modifier.height(8.dp))
Button(
onClick = {
if (text.isNotBlank()) {
val nextId = (notes.maxOfOrNull { it.id } ?: 0) + 1
notes = notes + Note(nextId, subject.ifBlank { "Общее" }, text)
subject = ""
text = ""
}
},
modifier = Modifier.align(Alignment.End)
) {
Text("Сохранить заметку")
}
Spacer(Modifier.height(16.dp))
LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
items(notes, key = { it.id }) { note ->
Card(modifier = Modifier.fillMaxWidth()) {
Row(
modifier = Modifier.padding(12.dp),
verticalAlignment = Alignment.CenterVertically
) {
Column(modifier = Modifier.weight(1f)) {
Text(note.subject, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
Text(note.text)
}
IconButton(onClick = { notes = notes.filterNot { it.id == note.id } }) {
Icon(Icons.Default.Delete, contentDescription = "Удалить")
}
}
}
}
}
}
}
@Composable
fun PomodoroScreen() {
var secondsLeft by remember { mutableIntStateOf(25 * 60) }
var isRunning by remember { mutableStateOf(false) }
LaunchedEffect(isRunning) {
while (isRunning && secondsLeft > 0) {
delay(1000L)
secondsLeft--
}
if (secondsLeft == 0) isRunning = false
}
val minutes = secondsLeft / 60
val seconds = secondsLeft % 60
Column(
modifier = Modifier.fillMaxSize().padding(16.dp),
horizontalAlignment = Alignment.CenterHorizontally,
verticalArrangement = Arrangement.Center
) {
Text("Таймер фокус-учебы", fontSize = 22.sp, fontWeight = FontWeight.Bold)
Spacer(Modifier.height(24.dp))
Text(
text = "%02d:%02d".format(minutes, seconds),
fontSize = 64.sp,
fontWeight = FontWeight.Bold,
color = MaterialTheme.colorScheme.primary
)
Spacer(Modifier.height(24.dp))
Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
Button(onClick = { isRunning = !isRunning }) {
Text(if (isRunning) "Пауза" else "Старт")
}
OutlinedButton(onClick = {
isRunning = false
secondsLeft = 25 * 60
}) {
Text("Сброс")
}
}
}
}
