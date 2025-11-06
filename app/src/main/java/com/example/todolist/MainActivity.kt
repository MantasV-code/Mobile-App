package com.example.todolist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton


import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable



class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppNav()
        }
    }
}
class TaskViewModel : ViewModel() {


    var tasks by mutableStateOf(
        listOf("Study Kotlin","Buy groceries", "Finish assignment", "Walk the dog", "Clean Bathroom", "Work on car", "Gym", "Plan weekend", "Clean Kitchen", "Gaming")
    )
        private set
    var selectedTask by mutableStateOf<String?>(null)
        private set


    private val _notes = mutableStateMapOf<String, String>()
    val notes: Map<String, String> get() = _notes // read only to the UI


    fun selectTask(task: String){
        selectedTask = task
    }

    // save the note for whichever task is currently selected
    fun saveSelectedTaskNote(note: String) {
        selectedTask?.let { task ->
            _notes[task] = note
        }
    }

    fun saveNoteToTask(task: String, note: String) {
        if (task.isBlank() || note.isBlank()) return  // skip input

        val existingNotes = _notes[task]
        _notes[task] = if (existingNotes != null) {

            "$existingNotes\n$note"
        } else {
            note
        }

        if (task !in tasks)
            tasks = tasks + task
    }
}
@Composable
fun TaskListScreen(vm: TaskViewModel = viewModel(), onTaskClick: (String) -> Unit = {}) {
    LazyColumn(Modifier.fillMaxSize()) {
        items(vm.tasks) { task ->
            Text(
                task,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        vm.selectTask(task) // save which task was clicked
                        onTaskClick(task) // navigate to the details
                    }
                    .padding(16.dp)
            )
            Divider()
        }
    }

}
@Composable
fun TaskDetailsScreen(vm: TaskViewModel = viewModel()) {
    val task = vm.selectedTask
    var note by rememberSaveable { mutableStateOf ("") }
    var justSaved by remember {mutableStateOf(false)}

    // Load any existing note for this task
    LaunchedEffect(task) {
        justSaved = false
        note = task?.let { vm.notes[it] } ?: "" // prefill notes from saved notes
    }

    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Text(text = task ?: "No task selected")
        Spacer(Modifier.height(16.dp))

        TextField(
            value = note,
            onValueChange = {
                note = it
                justSaved = false
            },
            label = { Text("Add a note")},
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                vm.saveSelectedTaskNote(note) // save to ViewModel
                justSaved = true
            },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Save")
        }

        if(justSaved) {
            Spacer(Modifier.height(12.dp))
            Text("Saved notes")
        }
    }
}

@Composable
fun LogsScreen(vm: TaskViewModel = viewModel()){
    var query by rememberSaveable { mutableStateOf("")}

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        TextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search notes") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        val items = vm.notes
            .filter { (task, note) ->
                task.contains(query, ignoreCase = true) ||
                note.contains(query, ignoreCase = true)
            }
            .toList() // List<Pair<String,String>>

        LazyColumn {
            items(items) { (task, note) ->
                Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Text(task, style = MaterialTheme.typography.titleMedium)
                    Text(note, style = MaterialTheme.typography.bodyMedium)
                }
                Divider()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNav() {
    val nav = rememberNavController()
    val vm: TaskViewModel = viewModel()   // one shared instance

    var selectedIndex by rememberSaveable { mutableStateOf(0) }

    var showDialog by rememberSaveable { mutableStateOf(false) }  // dialog visibility
    var dialogTask by rememberSaveable { mutableStateOf("") }     // task input
    var dialogNote by rememberSaveable { mutableStateOf("") }     // note input


    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (selectedIndex) {
                            0 -> "Tasks"
                            1 -> "Logs"
                            else -> "Details"
                        }
                    )
                }
            )
        },
        bottomBar = {
            BottomAppBar {
                NavigationBar {
                    NavigationBarItem(
                        selected =  selectedIndex == 0,
                        onClick = {
                            selectedIndex = 0
                            nav.navigate("list")
                        },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Logs")},
                        label = { Text("Tasks")}
                    )
                    NavigationBarItem(
                        selected = selectedIndex == 1,
                        onClick = {
                            selectedIndex = 1
                            nav.navigate("logs")
                        },
                        icon = { Icon(Icons.Default.List, contentDescription = "Logs")},
                        label = { Text("Logs")},
                    )
                }
            }
        },

        floatingActionButton = {
            if (selectedIndex == 1){
                FloatingActionButton( onClick = {
                    showDialog = true
                    dialogTask = ""
                    dialogNote = ""
                }) {
                    Icon(Icons.Default.Add, contentDescription = "add note")
                }
            }
        }

    ) { innerPadding ->
        NavHost(
            navController = nav,
            startDestination = "list",
            modifier = Modifier.padding(innerPadding)
        ){
            composable("list") {
                TaskListScreen(
                    vm = vm,
                    onTaskClick = {
                        selectedIndex = 3
                        nav.navigate("details")}
                )
            }
            composable("details") { TaskDetailsScreen(vm = vm) }
            composable("logs") { LogsScreen(vm = vm) }
        }

        if(showDialog) {
            AlertDialog(
                { showDialog = false},
                title = { Text("Add Quick note")},
                text = {
                    Column {
                        TextField(
                            value = dialogTask,
                            onValueChange = { dialogTask = it},
                            label = { Text("Task name")},
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        TextField(
                            value = dialogNote,
                            onValueChange = { dialogNote = it},
                            label = { Text("Note")},
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        vm.saveNoteToTask(dialogTask, dialogNote)
                        showDialog = false
                    }) { Text("Save")}
                },
                dismissButton = {
                    TextButton(onClick = { showDialog = false}) { Text("Cancel")}
                }
            )
        }
    }

}