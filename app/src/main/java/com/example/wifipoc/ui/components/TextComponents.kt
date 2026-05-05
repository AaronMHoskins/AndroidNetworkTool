package com.example.wifipoc.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.sharp.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview


@Composable
fun ListItemTitleTextView(
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Unspecified,
    contentText: String) {
    Text(
        modifier = modifier,
        text = contentText,
        textAlign = textAlign,
        style = MaterialTheme.typography.titleSmall
    )
}

@Composable
fun ListItemLabelTextView(
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Unspecified,
    contentText: String) {
    Text(
        modifier = modifier,
        text = contentText,
        textAlign = textAlign,
        style = MaterialTheme.typography.labelSmall
    )
}

@Composable
fun ListItemTextView(
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Unspecified,
    contentText: String) {
        Text(
            modifier = modifier,
            text = contentText,
            textAlign = textAlign,
            style = MaterialTheme.typography.bodySmall
        )
}

@Composable
fun TitleTextView(
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Unspecified,
    contentText: String) {
    Text(
        modifier = modifier,
        text = contentText,
        textAlign = textAlign,
        style = MaterialTheme.typography.headlineMedium
    )
}

@Composable
fun LabelTextView(
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Unspecified,
    contentText: String) {
    Text(
        modifier = modifier,
        text = contentText,
        textAlign = textAlign,
        style = MaterialTheme.typography.labelMedium
    )
}

@Composable
fun BodyTextView(
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Unspecified,
    contentText: String) {
    Text(
        modifier = modifier,
        text = contentText,
        textAlign = textAlign,
        style = MaterialTheme.typography.bodyMedium
    )
}

@Composable
fun PasswordTextField( onTextChanged : (String)  -> Unit? = {}) {
    var password by rememberSaveable { mutableStateOf("") }
    var isShowPassword by rememberSaveable { mutableStateOf(false) }
    TextField(
        modifier = Modifier.fillMaxWidth(),
        value = password,
        onValueChange = {
            password = it
               onTextChanged(it)         },
        label = {
            Text(
                text = "Password",
                style = MaterialTheme.typography.labelSmall)},
        singleLine = true,
        placeholder = {
            Text(
                text = "Password",
                style = MaterialTheme.typography.bodyMedium) },
        visualTransformation = if (isShowPassword) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = {
            val image = if (isShowPassword)
                Icons.Filled.Visibility
            else Icons.Filled.VisibilityOff

            val showHideButtonToolTip = if (isShowPassword) "Hide password" else "Show password"
            IconButton(onClick = { isShowPassword = !isShowPassword }) {
                Icon(imageVector = image, showHideButtonToolTip)
            }
        }
    )
}

@Preview
@Composable
fun StandardTextField(
    predefinedInputText : String? = null,
    placeholderText : String = "",
    labelText : String = placeholderText,
    onTextChanged : (String)  -> Unit? = {}
) {
    var textEntered by rememberSaveable { mutableStateOf(predefinedInputText ?: "") }
    var isInputEditable by rememberSaveable { mutableStateOf(predefinedInputText == null) }
    TextField(
        modifier = Modifier.fillMaxWidth(),
        value = textEntered,
        onValueChange = {
            textEntered = it
            onTextChanged(it)            },
        label = {
            Text(
                text = labelText,
                style = MaterialTheme.typography.labelSmall)},
        singleLine = true,
        placeholder = {
            Text(
                text = placeholderText,
                style = MaterialTheme.typography.bodyMedium) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = {
            val image = if (isInputEditable)
                Icons.Rounded.Edit
            else Icons.Rounded.Lock

            val showHideButtonToolTip = if (isInputEditable) "Lock SSID" else "Click to edit ssid"
            IconButton(onClick = { isInputEditable = !isInputEditable }) {
                Icon(imageVector = image, showHideButtonToolTip)
            }
        }
    )
}

/**
 *
 *  Previews
 *
 **/

@Preview
@Composable
fun PreviewListItemTitleTextView() {
    ListItemTitleTextView(contentText = "ListItemTitleTextView")
}

@Preview
@Composable
fun PreviewListItemLabelTextView() {
    ListItemLabelTextView(contentText = "ListItemLabelTextView")
}

@Preview
@Composable
fun PreviewListItemTextView() {
    ListItemTextView(contentText = "ListItemTextView")
}

@Preview
@Composable
fun PreviewTitleTextView() {
    TitleTextView(contentText = "TitleTextView")
}

@Preview
@Composable
fun PreviewLabelTextView() {
    LabelTextView(contentText = "LabelTextView")
}

@Preview
@Composable
fun PreviewLBodyTextView() {
    BodyTextView(contentText = "BodyTextView")
}

@Preview
@Composable
fun PreviewPasswordTextField(){
    PasswordTextField()
}