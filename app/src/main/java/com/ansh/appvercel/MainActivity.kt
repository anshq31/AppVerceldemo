package com.ansh.appvercel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import com.ansh.appvercel.tooltip.TOOLTIP_CAMPAIGN_JSON
import com.ansh.appvercel.tooltip.TooltipOverlay
import com.ansh.appvercel.tooltip.parseTooltipSteps
import com.ansh.appvercel.ui.theme.AppvercelTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppvercelTheme {
                TooltipDemoApp()
            }
        }
    }
}

@Composable
fun TooltipDemoApp() {
    val steps = remember { parseTooltipSteps(TOOLTIP_CAMPAIGN_JSON) }
    var stepIndex by remember { mutableStateOf(0) }
    val targets = remember { mutableStateMapOf<String, Rect>() }

    Box(Modifier.fillMaxSize()) {
        HomeScreen(targets)
        steps.getOrNull(stepIndex)?.let { step ->
            TooltipOverlay(
                step = step,
                targetRect = targets[step.target],
                onCta = { stepIndex++ }
            )
        }
    }
}
