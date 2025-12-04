package com.sakura.money_recorder.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.EmojiTransportation
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Interests
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.ui.graphics.vector.ImageVector

data class Category(
    val name: String,
    val image: ImageVector
)

val categoryList = listOf(
    Category("食費", Icons.Filled.Fastfood),
    Category("交通費", Icons.Filled.EmojiTransportation),
    Category("家", Icons.Filled.Home),
    Category("日用品", Icons.Filled.Interests),
    Category("娯楽", Icons.Filled.Coffee),
    Category("部活", Icons.Filled.FitnessCenter),
    Category("その他", Icons.Filled.MoreVert),
)