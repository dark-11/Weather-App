package com.weather.app.presentation.learn

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

// STEP 1: The simplest possible composable.
// @Composable marks a function as "describes some UI". It's not a normal
// function call - Compose decides when to run it (and re-run it).
@Preview
@Composable
fun Step1_HelloText() {
    Text("Hello, Compose!")
}

// STEP 2: Styling. MaterialTheme.typography/colorScheme give you the app's
// design tokens instead of hardcoding sizes/colors everywhere.
@Preview
@Composable
fun Step2_StyledText() {
    Text(
        text = "Big blue heading",
        style = MaterialTheme.typography.headlineMedium,
        color = Color(0xFF2E97F7)
    )
}

// STEP 3: Layouts. Column = vertical stack, Row = horizontal stack.
// Modifier.padding/width/height control spacing and size - modifiers chain
// like a builder, applied top to bottom.
@Preview
@Composable
fun Step3_Column() {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Line one")
        Spacer(modifier = Modifier.height(8.dp))
        Text("Line two")
        Spacer(modifier = Modifier.height(8.dp))
        Text("Line three")
    }
}

// STEP 4: Row + Icon + alignment. horizontalArrangement/verticalAlignment
// control how children are positioned within the Row.
@Preview
@Composable
fun Step4_Row() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = Icons.Filled.Favorite, contentDescription = "Like")
        Spacer(modifier = Modifier.width(8.dp))
        Text("You liked this")
    }
}

// STEP 5: State. `remember { mutableIntStateOf(0) }` creates a value that
// survives recomposition. `by` lets you read/write it like a normal var.
// When `count` changes, Compose automatically re-runs this function and
// redraws only the parts that depend on `count`.
@Preview
@Composable
fun Step5_CounterButton() {
    var count by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Count: $count",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = { count++ }) {
            Text("Tap me")
        }
    }
}

// STEP 6: Putting it together - clickable + state toggles the icon, tint,
// and text all at once. `clickable { }` must *assign* the new value
// (selected = !selected), not just compute it.
@Preview
@Composable
fun Step6_FavoriteToggle() {
    var selected by remember { mutableStateOf(true) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clickable { selected = !selected }.padding(8.dp)
    ) {
        Icon(
            imageVector = if (selected) Icons.Filled.Favorite else Icons.Filled.Favorite,
            contentDescription = "Favorite",
            tint = if (selected) Color.Red else Color.Blue,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(if (selected) "Favorite" else "Not Favorite")
    }
}

@Preview
@Composable
fun Step7_FavoriteToggle(label: String = "Favorite", initiallyFavorite: Boolean = true) {
    var selected by remember { mutableStateOf(initiallyFavorite) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clickable { selected = !selected }.padding(8.dp)
    ) {
        Icon(
            imageVector = if (selected) Icons.Filled.Favorite else Icons.Filled.Favorite,
            contentDescription = "Favorite",
            tint = if (selected) Color.Red else Color.Blue,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(label)
    }
}

