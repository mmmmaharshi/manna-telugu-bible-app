package com.example.composedemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Stable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ComposeDemoTheme {
                DemoScreen()
            }
        }
    }
}

@Stable
class Todo(val title: String, checked: Boolean = false) {
    var checked by mutableStateOf(checked)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DemoScreen() {
    var count by rememberSaveable { mutableIntStateOf(0) }
    var name by rememberSaveable { mutableStateOf("") }
    val todos = remember {
        mutableStateListOf(
            Todo("Try the counter"),
            Todo("Type your name"),
            Todo("Tick a task"),
        )
    }

    Scaffold(
        topBar = {
            MediumFlexibleTopAppBar(title = { Text("Compose Demo") })
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Hello, Jetpack Compose!", style = MaterialTheme.typography.headlineMedium)
            Text(
                if (name.isBlank()) "Type your name below." else "Nice to meet you, $name!",
                style = MaterialTheme.typography.bodyLarge,
            )

            TextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Your name") },
                modifier = Modifier.fillMaxWidth(),
            )

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("Counter: $count", style = MaterialTheme.typography.titleLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { count++ }) { Text("Add one") }
                        OutlinedButton(onClick = { count = 0 }) { Text("Reset") }
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Tasks", style = MaterialTheme.typography.titleLarge)
                    todos.forEach { todo ->
                        key(todo) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .toggleable(
                                        value = todo.checked,
                                        role = Role.Checkbox,
                                        onValueChange = { todo.checked = it },
                                    ),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(
                                    checked = todo.checked,
                                    onCheckedChange = null,
                                )
                                Text(
                                    todo.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                            }
                        }
                    }
                    Text(
                        "${todos.count { it.checked }} of ${todos.size} done",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}
