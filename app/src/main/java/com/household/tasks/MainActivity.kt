package com.household.tasks

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.household.tasks.ui.HouseholdNavigation
import com.household.tasks.ui.theme.TachesMenuageresTheme
import com.household.tasks.ui.viewmodel.HouseholdViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TachesMenuageresTheme {
                val viewModel: HouseholdViewModel = viewModel()
                HouseholdNavigation(viewModel = viewModel)
            }
        }
    }
}
