package com.miravolabs.noteapp.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector

enum class TopLevelDestination(
    val route: AppRoute,
    val label: String,
    val selectedIcon:  ImageVector,
    val unSelectedIcon: ImageVector
){
    NOTES(
        route = AppRoute.Notes,
        label = "Notes",
        selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
        unSelectedIcon = Icons.AutoMirrored.Outlined.MenuBook
    ),
    TASKS(
        route = AppRoute.Tasks,
        label = "Tasks",
        selectedIcon = Icons.Filled.Checklist,
        unSelectedIcon = Icons.Outlined.Checklist
    ),
    SETTINGS(
        route = AppRoute.Settings,
        label = "Settings",
        selectedIcon = Icons.Filled.Settings,
        unSelectedIcon = Icons.Outlined.Settings
    )
}