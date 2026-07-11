package com.example.dsasolver

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dsasolver.game.GameManager
import com.example.dsasolver.model.BrowserHistory
import com.example.dsasolver.model.PlaylistManager
import com.example.dsasolver.model.TaskScheduler
import com.example.dsasolver.ui.theme.DSASolverTheme
import com.example.dsasolver.visualizer.DataStructureCanvas
import com.example.dsasolver.visualizer.VisualNode

sealed class Screen {
    object SignIn : Screen()
    object Roadmap : Screen()
    object StackLab : Screen()
    object QueueLab : Screen()
    object LinkedListLab : Screen()
    object TreeLab : Screen()
    object GraphLab : Screen()
    object SystemDesignLab : Screen()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DSASolverTheme {
                var currentScreen by remember { mutableStateOf<Screen>(Screen.SignIn) }
                var selectedLanguage by remember { mutableStateOf("Kotlin") }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        if (currentScreen != Screen.SignIn) {
                            GameTopBar(
                                currentScreen = currentScreen,
                                selectedLanguage = selectedLanguage,
                                onLanguageChange = { selectedLanguage = it },
                                onBack = { currentScreen = Screen.Roadmap }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (currentScreen) {
                            is Screen.SignIn -> SignInScreen(onSignInSuccess = { currentScreen = Screen.Roadmap })
                            is Screen.Roadmap -> RoadmapScreen(onTopicSelected = { 
                                if (GameManager.isUnlocked(it)) currentScreen = it 
                            })
                            is Screen.StackLab -> LabContainer("Stack", selectedLanguage) { StackLabContent() }
                            is Screen.QueueLab -> LabContainer("Queue", selectedLanguage) { QueueLabContent() }
                            is Screen.LinkedListLab -> LabContainer("Linked List", selectedLanguage) { LinkedListLabContent() }
                            is Screen.TreeLab -> LabContainer("Tree", selectedLanguage) { Text("Tree Visualization Coming Soon") }
                            is Screen.GraphLab -> LabContainer("Graph", selectedLanguage) { Text("Graph Visualization Coming Soon") }
                            is Screen.SystemDesignLab -> LRUCacheLab()
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignInScreen(onSignInSuccess: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "DSA EXPLORER",
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Black,
            color = Color.White
        )
        Text(
            "Become a System Architect",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 48.dp)
        )

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email", color = Color.Gray) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = Color.Gray,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent
            )
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password", color = Color.Gray) },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = Color.Gray,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent
            )
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onSignInSuccess,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
        ) {
            Text("Launch Mission 🚀", fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameTopBar(
    currentScreen: Screen, 
    selectedLanguage: String,
    onLanguageChange: (String) -> Unit,
    onBack: () -> Unit
) {
    val xp = GameManager.xp.value
    val level = GameManager.level.value
    val progress = GameManager.getProgressToNextLevel()
    var expanded by remember { mutableStateOf(false) }

    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (currentScreen == Screen.Roadmap) "Quest Map" else "Learning Lab",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("LVL $level", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.size(8.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.height(4.dp).width(100.dp).clip(CircleShape),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("$xp XP", fontSize = 10.sp, color = Color.Gray)
                    }
                }
                
                // Language Selector
                Box {
                    Text(
                        text = selectedLanguage,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { expanded = true }
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    androidx.compose.material3.DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        listOf("Kotlin", "Java", "Python", "C++").forEach { lang ->
                            DropdownMenuItem(
                                text = { Text(lang) },
                                onClick = {
                                    onLanguageChange(lang)
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
            }
        },
        navigationIcon = {
            if (currentScreen != Screen.Roadmap) {
                IconButton(onClick = onBack) {
                    Text("←", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    )
}

@Composable
fun RoadmapScreen(onTopicSelected: (Screen) -> Unit) {
    val level = GameManager.level.value
    val streak = GameManager.streak.value
    val dailyHours = GameManager.dailyHours.value
    val leaderboard = GameManager.leaderboard.value

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A)) // Deep space professional dark mode
            .padding(16.dp)
    ) {
        item {
            HeaderSection(level, streak)
            StatsDashboard(dailyHours)
            LeaderboardSection(leaderboard)
            JokeCard()
        }

        item { RoadmapSectionHeader("Foundations of the Citadel") }
        item {
            GameNode(
                title = "1. Stack Citadel",
                desc = "Master the LIFO artifact. Essential for 'Undo' magic.",
                screen = Screen.StackLab,
                color = Color(0xFF38BDF8),
                onClick = onTopicSelected
            )
        }
        item {
            GameNode(
                title = "2. Queue Plains",
                desc = "FIFO: The art of waiting in line without losing your mind.",
                screen = Screen.QueueLab,
                color = Color(0xFFC084FC),
                onClick = onTopicSelected
            )
        }
        item {
            GameNode(
                title = "3. Linked Forest",
                desc = "Pointers: The GPS of the memory world.",
                screen = Screen.LinkedListLab,
                color = Color(0xFFFB923C),
                onClick = onTopicSelected
            )
        }

        item { RoadmapSectionHeader("Structural Mastery") }
        item {
            GameNode(
                title = "4. Tree Kingdom",
                desc = "Hierarchical structures: The roots of file systems.",
                screen = Screen.TreeLab,
                color = Color(0xFF4ADE80),
                onClick = onTopicSelected
            )
        }
        item {
            GameNode(
                title = "5. Graph Nexus",
                desc = "Connections everywhere: Maps and Networks.",
                screen = Screen.GraphLab,
                color = Color(0xFFF472B6),
                onClick = onTopicSelected
            )
        }

        item { RoadmapSectionHeader("Elite Architecture") }
        item {
            GameNode(
                title = "Cache Palace (Boss Fight)",
                desc = "LRU: The gold standard of system design.",
                screen = Screen.SystemDesignLab,
                color = Color(0xFF4ADE80),
                onClick = onTopicSelected
            )
        }
    }
}

@Composable
fun HeaderSection(level: Int, streak: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "The Engineer's Path",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Text(
                text = "Level $level Code-Warrior",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
        
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF59E0B).copy(alpha = 0.2f)),
            shape = CircleShape
        ) {
            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("🔥", fontSize = 16.sp)
                Spacer(modifier = Modifier.width(4.dp))
                Text("$streak Day Streak", color = Color(0xFFF59E0B), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun StatsDashboard(dailyHours: Map<String, Float>) {
    Card(
        modifier = Modifier.padding(vertical = 16.dp).fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Weekly Progress (Hours Spent)", color = Color.LightGray, style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth().height(60.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                dailyHours.forEach { (day, hours) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .width(8.dp)
                                .height((hours * 15).dp.coerceAtLeast(4.dp))
                                .clip(CircleShape)
                                .background(if (hours > 0) MaterialTheme.colorScheme.primary else Color.DarkGray)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(day, fontSize = 10.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable
fun LeaderboardSection(leaderboard: List<Pair<String, Int>>) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B).copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Top Engineers", color = Color.LightGray, style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.height(8.dp))
            leaderboard.take(3).forEachIndexed { index, (name, score) ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${index + 1}. $name", color = if (name == "You") MaterialTheme.colorScheme.primary else Color.White, fontSize = 14.sp)
                    Text("$score XP", color = Color.Gray, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
fun JokeCard() {
    val randomJoke = remember {
        listOf(
            "Why did the developer go broke? Because he used up all his cache.",
            "An SQL query walks into a bar, walks up to two tables, and asks... 'Can I join you?'",
            "There are 10 types of people in the world: those who understand binary, and those who don't.",
            "How do you tell an introverted computer scientist from an extroverted one? The extroverted one looks at *your* shoes when talking to you."
        ).random()
    }
    
    Card(
        modifier = Modifier.padding(bottom = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
    ) {
        Text(
            text = "Dev Joke of the Day: $randomJoke",
            style = MaterialTheme.typography.bodySmall,
            color = Color.LightGray,
            modifier = Modifier.padding(12.dp)
        )
    }
}

@Composable
fun GameNode(title: String, desc: String, screen: Screen, color: Color, onClick: (Screen) -> Unit) {
    val isUnlocked = GameManager.isUnlocked(screen)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { if (isUnlocked) onClick(screen) },
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked) Color(0xFF1E293B) else Color.DarkGray.copy(alpha = 0.2f)
        ),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isUnlocked) 6.dp else 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(if (isUnlocked) color.copy(alpha = 0.2f) else Color.Gray.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (isUnlocked) "🚀" else "🔒",
                    fontSize = 24.sp
                )
            }
            Spacer(modifier = Modifier.size(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isUnlocked) Color.White else Color.Gray
                )
                Text(
                    text = if (isUnlocked) desc else "Locked: Reach next level to explore this territory",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isUnlocked) Color.LightGray else Color.DarkGray
                )
            }
            if (isUnlocked) {
                Text("→", color = color, fontWeight = FontWeight.Black, fontSize = 24.sp)
            }
        }
    }
}

@Composable
fun RoadmapSectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
    )
}

@Composable
fun LabContainer(title: String, lang: String, content: @Composable () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showMentor by remember { mutableStateOf(false) }
    val tabs = listOf("Visualize", "Engineer", "Quest")

    Box(modifier = Modifier.fillMaxSize()) {
        Column {
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, label ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(label, fontSize = 12.sp) }
                    )
                }
            }
            Box(modifier = Modifier.weight(1f)) {
                when (selectedTab) {
                    0 -> content()
                    1 -> EngineeringContent(title, lang)
                    2 -> QuestContent(title)
                }
            }
        }
        
        // AI Mentor Button
        Button(
            onClick = { showMentor = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            shape = CircleShape
        ) {
            Text("AI Mentor 🤖")
        }

        if (showMentor) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .align(Alignment.Center),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("AI Mentor Hint ($lang)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        when(title) {
                            "Stack" -> "Think of the Stack like a stack of plates. You can only add or remove the top plate. This is why it's called Last-In, First-Out (LIFO) in $lang."
                            "Queue" -> "The Queue is like people waiting in line at a movie theater. The first person to arrive is the first one to enter (FIFO) in $lang."
                            else -> "Focus on how the data moves through the structure in $lang. Pointers are just memory addresses!"
                        }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { showMentor = false }, modifier = Modifier.align(Alignment.End)) {
                        Text("Got it!")
                    }
                }
            }
        }
    }
}

@Composable
fun QuestContent(type: String) {
    var questComplete by remember { mutableStateOf(false) }
    
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Active Quest: The Engineer's Challenge", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        Spacer(modifier = Modifier.height(12.dp))
        
        val (questDesc, joke) = when(type) {
            "Stack" -> "Simulate a 'Deep Link' visit: Visit 5 sites, then go back 3 times. Verify the stack integrity." to "I'd tell you a joke about stacks, but it's too deep."
            "Queue" -> "Handle a 'Burst': Add 10 tasks to the scheduler and process them one by one." to "Queues are great, but have you ever waited for a compiler to finish? That's the real FIFO pain."
            else -> "Complete the system design logic." to "Why do programmers always mix up Halloween and Christmas? Because Oct 31 == Dec 25."
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(questDesc, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(joke, style = MaterialTheme.typography.bodySmall, color = Color.Gray, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                
                Spacer(modifier = Modifier.height(24.dp))
                
                if (!questComplete) {
                    Button(
                        onClick = { 
                            GameManager.addXp(50) 
                            questComplete = true
                        },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Finish Quest (Claim 50 XP)")
                    }
                } else {
                    Text(
                        "✅ Quest Accomplished! You're getting smarter (and the jokes are getting worse).",
                        color = Color(0xFF4CAF50),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
fun StackLabContent() {
    val browserHistory = remember { BrowserHistory("google.com") }
    var historyList by remember { mutableStateOf(browserHistory.getFullHistory()) }
    var currentIndex by remember { mutableIntStateOf(browserHistory.getCurrentIndex()) }

    val updateState = {
        historyList = browserHistory.getFullHistory()
        currentIndex = browserHistory.getCurrentIndex()
    }

    val visualNodes = historyList.mapIndexed { index, url ->
        VisualNode(index, url, Offset(50f + (index * 220f), 200f), Color(0xFF4285F4))
    }

    Column(modifier = Modifier.padding(16.dp)) {
        LabHeader("Browser History Simulation", "Manipulate the LIFO structure.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { browserHistory.back(); updateState() }) { Text("Back") }
            Button(onClick = { browserHistory.forward(); updateState() }) { Text("Forward") }
            Button(onClick = { browserHistory.visit("page-${historyList.size}.com"); updateState() }) { Text("Visit") }
        }
        DataStructureCanvas(visualNodes, currentIndex, complexityLabel = "O(1) Push/Pop")
    }
}

@Composable
fun QueueLabContent() {
    val scheduler = remember { TaskScheduler() }
    var tasks by remember { mutableStateOf(scheduler.getPendingTasks()) }

    val updateState = { tasks = scheduler.getPendingTasks() }

    val visualNodes = tasks.mapIndexed { index, task ->
        VisualNode(task.id, task.name, Offset(50f + (index * 220f), 200f), Color(0xFF9C27B0))
    }

    Column(modifier = Modifier.padding(16.dp)) {
        LabHeader("OS Task Scheduler", "Tasks are processed in arrival order (FIFO).")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { scheduler.addTask("Process ${tasks.size + 1}"); updateState() }) { Text("Enqueue Task") }
            Button(onClick = { scheduler.processTask(); updateState() }) { Text("Dequeue Next") }
        }
        DataStructureCanvas(visualNodes, 0, complexityLabel = "O(1) Enqueue/Dequeue")
    }
}

@Composable
fun LinkedListLabContent() {
    val playlist = remember { PlaylistManager() }
    var songs by remember { mutableStateOf(playlist.getAllSongs()) }

    val visualNodes = songs.mapIndexed { index, song ->
        VisualNode(song.id, song.title, Offset(50f + (index * 220f), 200f), Color(0xFFFF5722))
    }

    Column(modifier = Modifier.padding(16.dp)) {
        LabHeader("Music Playlist", "Dynamic memory allocation. No resizing overhead.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { playlist.addSong("Song ${songs.size + 1}"); songs = playlist.getAllSongs() }) { Text("Append Song") }
            Button(onClick = { playlist.removeHead(); songs = playlist.getAllSongs() }) { Text("Remove First") }
        }
        DataStructureCanvas(visualNodes, -1, complexityLabel = "O(1) Insertion at Head")
    }
}

@Composable
fun LRUCacheLab() {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("LRU Cache System Lab", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("The gold standard of system design interview questions.", color = Color.Gray)
        Spacer(modifier = Modifier.height(24.dp))
        Card(modifier = Modifier.fillMaxWidth()) {
            Text(
                "Challenge: Implement a cache that automatically removes the 'Least Recently Used' item when it reaches capacity. Requires O(1) Get and Put.",
                modifier = Modifier.padding(16.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("Implementation Recipe:", fontWeight = FontWeight.Bold)
        Text("1. HashMap for O(1) access to nodes.\n2. Doubly Linked List for O(1) re-ordering of nodes.")
    }
}

@Composable
fun EngineeringContent(type: String, lang: String) {
    LazyColumn(modifier = Modifier.padding(16.dp)) {
        item {
            Text("Internal Mechanics ($lang): $type", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            EngineeringCard(
                "Memory Layout",
                when(type) {
                    "Stack" -> "Continuous block in 'Stack RAM'. Grows downwards. Fast but fixed size in $lang."
                    "Linked List" -> "Scattered in 'Heap RAM'. Connected by pointers. Dynamic but memory overhead per node in $lang."
                    else -> "Sequential memory mapping in $lang."
                }
            )
            EngineeringCard(
                "Engineering Trade-offs",
                when(type) {
                    "Stack" -> "Pro: Local cache friendly. Con: Potential StackOverflow in $lang if recursion is too deep."
                    "Linked List" -> "Pro: Instant insertion anywhere if pointer is known. Con: Bad CPU cache locality in $lang."
                    else -> "Complexity vs Speed in $lang."
                }
            )
        }
    }
}

@Composable
fun RealWorldContent(type: String) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Industry Use Cases", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        when(type) {
            "Stack" -> {
                RealWorldItem("Compilers", "Parsing syntax trees and managing nested scopes.")
                RealWorldItem("Undo Systems", "Maintaining a stack of 'Command' objects.")
            }
            "Queue" -> {
                RealWorldItem("Message Brokers", "RabbitMQ and Kafka use queues to decouple microservices.")
                RealWorldItem("Print Spoolers", "Managing print jobs from multiple users.")
            }
            "Linked List" -> {
                RealWorldItem("Memory Management", "Free lists in C's malloc/free implementations.")
                RealWorldItem("Blockchain", "A chain of blocks connected by hashes (essentially a hash-linked list).")
            }
        }
    }
}

@Composable
fun LabHeader(title: String, subtitle: String) {
    Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
    Spacer(modifier = Modifier.height(16.dp))
}

@Composable
fun EngineeringCard(title: String, text: String) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(text, fontSize = 13.sp)
        }
    }
}

@Composable
fun RealWorldItem(title: String, text: String) {
    Row(modifier = Modifier.padding(vertical = 8.dp)) {
        Text("•", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.size(12.dp))
        Column {
            Text(title, fontWeight = FontWeight.Bold)
            Text(text, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    DSASolverTheme {
        RoadmapScreen(onTopicSelected = {})
    }
}
