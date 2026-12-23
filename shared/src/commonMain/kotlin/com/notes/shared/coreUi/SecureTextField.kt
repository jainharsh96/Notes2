package com.notes.shared.coreUi

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.compose.ui.platform.TextToolbar
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.notes.shared.coreUi.secureKeyboard.KeyBoardButton
import com.notes.shared.coreUi.secureKeyboard.KeyboardType
import com.notes.shared.coreUi.secureKeyboard.SecureFloatingKeyBoard
import com.notes.shared.painterResource
import com.notes.shared.utils.colorResource
import kotlinx.coroutines.awaitCancellation
import notes2.shared.generated.resources.Res
import notes2.shared.generated.resources.bullet_list
import notes2.shared.generated.resources.colorActionButton
import notes2.shared.generated.resources.colorPrimaryDark
import notes2.shared.generated.resources.ic_format_bold
import notes2.shared.generated.resources.ic_horizontal_line
import org.jetbrains.compose.resources.DrawableResource


@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun SecureBasicTextField(
    modifier: Modifier = Modifier,
    useSecureKeyBoard: Boolean = true,
    keyboardType: KeyboardType,
    canHideKeyboard: Boolean = true,
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,  // returns the updated value of the text field (not a single key press)
    onPressKeyBoardAction: (KeyBoardButton.Action) -> Unit = {},
    textStyle: TextStyle = TextStyle.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    decorationBox: @Composable (innerTextField: @Composable () -> Unit) -> Unit =
        @Composable { innerTextField -> innerTextField() },
) {
    val showSecureKeyBoard = remember(useSecureKeyBoard) { mutableStateOf(false) }
    val updatedValue by rememberUpdatedState(value)

    LaunchedEffect(Unit) {
        if (useSecureKeyBoard) {
            showSecureKeyBoard.value = true
        }
    }

    val fieldTransformation = remember(visualTransformation) { BoldVisualTransformation(visualTransformation) }
    // Number-only fields (e.g. the lock screen password) have no use for text styling.
    val canStyleText = keyboardType == KeyboardType.AlphaNumeric

    val currentTextToolbar = LocalTextToolbar.current
    val textToolbar = remember(useSecureKeyBoard, currentTextToolbar) {
        if (useSecureKeyBoard) NoInputTextToolbar(currentTextToolbar) else currentTextToolbar
    }

    Column(modifier = modifier) {
        InterceptPlatformTextInput(
            interceptor = { request, nextHandler ->
                if (useSecureKeyBoard) {
                    awaitCancellation()
                } else {
                    nextHandler.startInputMethod(request)
                }
            }
        ) {
            CompositionLocalProvider(LocalTextToolbar provides textToolbar) {
                BasicTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (canStyleText) Modifier.weight(1f) else Modifier)
                        // Hardware keyboards bypass the IME interceptor and edit the field via key events,
                        // so consume them before BasicTextField sees them.
                        .then(if (useSecureKeyBoard) Modifier.onPreviewKeyEvent { it.key !in allowedHardwareKeys } else Modifier)
                        .then(if (useSecureKeyBoard) Modifier.pointerInput(useSecureKeyBoard) {
                            awaitEachGesture {
                                awaitFirstDown(
                                    requireUnconsumed = false,
                                    pass = PointerEventPass.Initial
                                )
                                val released = waitForUpOrCancellation(
                                    pass = PointerEventPass.Initial
                                )
                                if (released != null) {
                                    showSecureKeyBoard.value = true
                                }
                            }
                        } else Modifier),
                    value = updatedValue,
                    onValueChange = { newValue ->
                        // Only the secure keyboard may change text; this catches any remaining path
                        // (paste, cut, drag-and-drop, autofill, accessibility, handwriting). Cursor/selection moves are allowed.
                        if (!useSecureKeyBoard || newValue.text == updatedValue.text) {
                            val isMarkerBackspace = BoldText.isMarkerBackspace(updatedValue, newValue)
                            onValueChange(if (isMarkerBackspace) BoldText.backspace(updatedValue) else newValue)
                        }
                    },
                    textStyle = textStyle,
                    decorationBox = decorationBox,
                    visualTransformation = fieldTransformation
                )
            }
        }
        if (canStyleText) {
            TextFieldStyler(
                modifier = Modifier,
                isBoldEnabled = BoldText.isBoldAtCursor(value),
                onClickStyle = { style ->
                    onValueChange(
                        when (style) {
                            TextFieldStyle.BulletPoint -> SecureTextFieldUtil.insertChar(BULLET_POINT, updatedValue)
                            TextFieldStyle.DrawHorizontalLine -> SecureTextFieldUtil.insertChar(HORIZONTAL_LINE, updatedValue)
                            TextFieldStyle.BoldText -> BoldText.toggle(updatedValue)
                        }
                    )
                }
            )
        }
    }

    SecureFloatingKeyBoard(
        showKeyBoard = showSecureKeyBoard.value,
        keyboardType = keyboardType,
        onPressKey = { key ->
            when (key) {
                is KeyBoardButton.Action -> onPressKeyBoardAction(key)
                is KeyBoardButton.AlphaNumeric -> onValueChange(
                    SecureTextFieldUtil.insertChar(
                        key.char.toString(),
                        updatedValue
                    )
                )

                is KeyBoardButton.Back -> onValueChange(
                    SecureTextFieldUtil.handleBackspace(
                        updatedValue
                    )
                )

                is KeyBoardButton.ClipboardPaste -> onValueChange(
                    SecureTextFieldUtil.insertChar(
                        key.msg,
                        updatedValue
                    )
                )

                KeyBoardButton.HideKeyboard -> if (canHideKeyboard) showSecureKeyBoard.value = false
                is KeyBoardButton.Number -> onValueChange(
                    SecureTextFieldUtil.insertChar(
                        key.digit.toString(),
                        updatedValue
                    )
                )

                KeyBoardButton.Space -> onValueChange(
                    SecureTextFieldUtil.insertChar(
                        " ",
                        updatedValue
                    )
                )
            }
        }
    )
}

@Composable
private fun TextFieldStyler(
    modifier: Modifier,
    isBoldEnabled: Boolean,
    onClickStyle: (TextFieldStyle) -> Unit
) {
    Box(modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), contentAlignment = Alignment.Center){
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(color = colorResource(Res.string.colorPrimaryDark).copy(alpha = 0.1f))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StyleIcon(Res.drawable.bullet_list, "Bullet point") { onClickStyle(TextFieldStyle.BulletPoint) }
            StyleIcon(Res.drawable.ic_horizontal_line, "Horizontal line") { onClickStyle(TextFieldStyle.DrawHorizontalLine) }
            StyleIcon(Res.drawable.ic_format_bold, "Bold", isSelected = isBoldEnabled) { onClickStyle(TextFieldStyle.BoldText) }
        }
    }
}

@Composable
private fun StyleIcon(
    icon: DrawableResource,
    contentDescription: String,
    isSelected: Boolean = false,
    onClick: () -> Unit
) {
    Icon(
        painter = painterResource(icon),
        contentDescription = contentDescription,
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(8.dp),
        tint = colorResource(if (isSelected) Res.string.colorActionButton else Res.string.colorPrimaryDark),
    )
}

private sealed class TextFieldStyle {
    object BulletPoint : TextFieldStyle()
    object DrawHorizontalLine : TextFieldStyle()
    object BoldText : TextFieldStyle()
}

private const val BULLET_POINT = "     • "
private const val HORIZONTAL_LINE = "\n--------------------------------------------------\n"

// System keys that never edit text; consuming them would break back navigation / volume control.
private val allowedHardwareKeys = setOf(
    Key.Back, Key.Escape, Key.VolumeUp, Key.VolumeDown, Key.VolumeMute
)

// Keeps copy/select-all in the selection toolbar but removes the options that insert or remove text.
private class NoInputTextToolbar(private val delegate: TextToolbar) : TextToolbar by delegate {
    override fun showMenu(
        rect: Rect,
        onCopyRequested: (() -> Unit)?,
        onPasteRequested: (() -> Unit)?,
        onCutRequested: (() -> Unit)?,
        onSelectAllRequested: (() -> Unit)?,
    ) = delegate.showMenu(rect, onCopyRequested, null, null, onSelectAllRequested)

    override fun showMenu(
        rect: Rect,
        onCopyRequested: (() -> Unit)?,
        onPasteRequested: (() -> Unit)?,
        onCutRequested: (() -> Unit)?,
        onSelectAllRequested: (() -> Unit)?,
        onAutofillRequested: (() -> Unit)?,
    ) = delegate.showMenu(rect, onCopyRequested, null, null, onSelectAllRequested, null)
}

private object SecureTextFieldUtil {
    // --- Helper Functions for Custom Keyboard Logic ---

    /**
     * Inserts a character at the current cursor position or replaces selected text.
     */
    fun insertChar(char: String, currentValue: TextFieldValue): TextFieldValue =
        BoldText.replaceSelection(currentValue, char)

    /**
     * Deletes the character right behind the cursor, or deletes highlighted text.
     */
    fun handleBackspace(currentValue: TextFieldValue): TextFieldValue =
        BoldText.backspace(currentValue)
}

@Composable
@Preview
fun PreviewSecureBasicTextField() {
    var text by remember { mutableStateOf(TextFieldValue(text = "Enter text here")) }
    Column(modifier = Modifier.fillMaxSize()) {
        SecureBasicTextField(
            modifier = Modifier.fillMaxSize().padding(top = 12.dp),
            useSecureKeyBoard = true,
            keyboardType = KeyboardType.AlphaNumeric,
            canHideKeyboard = true,
            value = text,
            onValueChange = { text = it },
            textStyle = TextStyle(fontSize = 20.sp),
            onPressKeyBoardAction = {}
        )
    }
}