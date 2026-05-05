package com.example.wifipoc.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun PrimaryActionButton(
    modifier: Modifier = Modifier,
    buttonText : String,
    isEnabled : Boolean = true,
    onClick : () -> Unit = {}) {
    Button(onClick = onClick,
        enabled = isEnabled,
        modifier = modifier
            .padding(8.dp)
            .fillMaxWidth()) {
        Text(
            text = buttonText,
            color = MaterialTheme.colorScheme.onPrimary)
    }
}

@Composable
fun SecondaryActionButton(
    modifier: Modifier = Modifier,
    buttonText : String,
    isEnabled : Boolean = true,
    onClick : () -> Unit = {}) {
    OutlinedButton(
        onClick = onClick,
        enabled = isEnabled,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
        modifier = modifier
            .padding(8.dp)
            .fillMaxWidth()
    ) {
        Text(text = buttonText)
    }

}

@Composable
fun TextActionButton(
    modifier: Modifier = Modifier,
    buttonText : String,
    isEnabled : Boolean = true,
    onClick : () -> Unit = {}) {
    TextButton(onClick = onClick,
        enabled = isEnabled,
        modifier = modifier
            .padding(8.dp)
            .fillMaxWidth()) {
        Text(
            text = buttonText,
            color = MaterialTheme.colorScheme.primary)
    }
}

@Preview
@Composable
fun PreviewPrimaryActionButton() {
    PrimaryActionButton(buttonText = "PrimaryActionButton")
}

@Preview
@Composable
fun PreviewSecondaryActionButton() {
    SecondaryActionButton(buttonText = "SecondaryActionButton")
}

@Preview
@Composable
fun PreviewTextActionButton() {
    TextActionButton(buttonText = "TextActionButton")
}