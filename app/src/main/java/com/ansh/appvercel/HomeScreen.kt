package com.ansh.appvercel

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ansh.appvercel.tooltip.tooltipTarget

@Composable
fun HomeScreen(targets: SnapshotStateMap<String, Rect>, modifier: Modifier = Modifier) {
    var selectedTab by remember { mutableStateOf(0) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Filled.Search, contentDescription = "Second") },
                    label = { Text("Second") }
                )
            }
        }
    ) { innerPadding ->
        if (selectedTab == 1) {
            SecondScreen(Modifier.padding(innerPadding))
        } else {
            HomeContent(
                targets = targets,
                onGoToSecond = { selectedTab = 1 },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeContent(
    targets: SnapshotStateMap<String, Rect>,
    onGoToSecond: () -> Unit,
    modifier: Modifier = Modifier
) {
    var feedback by remember { mutableStateOf("") }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var selectedColor by remember { mutableStateOf("Red") }
    var sliderValue by remember { mutableStateOf(0.35f) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Hi, Prem", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = feedback,
            onValueChange = { feedback = it },
            placeholder = { Text("Feedback") },
            modifier = Modifier
                .fillMaxWidth()
                .tooltipTarget("feedback_input", targets)
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {},
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = MaterialTheme.colorScheme.primary
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Click Event")
        }
        Spacer(Modifier.height(16.dp))
        ExposedDropdownMenuBox(
            expanded = dropdownExpanded,
            onExpandedChange = { dropdownExpanded = it },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            TextField(
                value = selectedColor,
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                shape = RoundedCornerShape(12.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.LightGray.copy(alpha = 0.4f),
                    unfocusedContainerColor = Color.LightGray.copy(alpha = 0.4f),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .width(120.dp)
                    .tooltipTarget("dropdown", targets)
            )
            ExposedDropdownMenu(
                expanded = dropdownExpanded,
                onDismissRequest = { dropdownExpanded = false }
            ) {
                listOf("Red", "Green", "Blue").forEach { color ->
                    DropdownMenuItem(
                        text = { Text(color) },
                        onClick = {
                            selectedColor = color
                            dropdownExpanded = false
                        }
                    )
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        val sliderColors = SliderDefaults.colors()
        Slider(
            value = sliderValue,
            onValueChange = { sliderValue = it },
            thumb = {
                Spacer(
                    Modifier
                        .size(16.dp)
                        .background(sliderColors.thumbColor, CircleShape)
                )
            },
            track = { state ->
                Canvas(
                    Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                ) {
                    val centerY = size.height / 2f
                    drawLine(
                        color = sliderColors.inactiveTrackColor,
                        start = Offset(0f, centerY),
                        end = Offset(size.width, centerY),
                        strokeWidth = size.height*4f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = sliderColors.activeTrackColor,
                        start = Offset(0f, centerY),
                        end = Offset(size.width * state.value, centerY),
                        strokeWidth = size.height*4f,
                        cap = StrokeCap.Round
                    )
                }
            }
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onGoToSecond,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = MaterialTheme.colorScheme.primary
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Go to Second Page")
        }
    }
}

@Composable
private fun SecondScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(32.dp))
        Text("Second Page")
    }
}
