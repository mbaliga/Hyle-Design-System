package com.asystemofcells.hyle.component

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.asystemofcells.hyle.cells.HyleMark
import com.asystemofcells.hyle.cells.HyleMarkCanvas
import com.asystemofcells.hyle.cells.HyleMarkSize
import com.asystemofcells.hyle.cells.HyleStatuses
import com.asystemofcells.hyle.cells.HyleStatusLabel
import com.asystemofcells.hyle.theme.LocalHyleColors

/**
 * New file / folder name row: a 48 dp [HyleField], a 48x48 confirm (tick) and 48x48 cancel (cross).
 * Path rules are the caller's [validate]; an error shows as a FAILED glyph + word + message under
 * the field and the confirm control reads as barred (strike mark) not just dimmed. IME Done commits.
 * [rejection] lets the host push a post-commit failure (name exists on disk). `kind` feeds the
 * [rejectionNonce]: bump it with each host rejection so two equal rejections in a row both land. The field label
 * is a stateDescription, not a contentDescription, so TalkBack still reads the typed text. `kind` feeds the TalkBack labels ("New file name in src/tide", "Create file Moon.kt", "Cancel new file").
 */
@Composable
fun HyleInlineNameRow(
    initialName: String,
    parentPath: String,
    validate: (String) -> HyleNameError?,
    onCommit: (String) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    kind: String = "file",
    rejection: HyleNameError? = null,
    rejectionNonce: Int = 0,
    density: HyleDensity = LocalHyleDensity.current,
) {
    var state by remember { mutableStateOf(initialNameRowState(initialName, validate)) }
    fun dispatch(e: HyleNameRowEvent) {
        val before = state.phase
        state = reduceNameRow(state, e, validate)
        if (before != state.phase) when (state.phase) {
            HyleNameRowPhase.COMMITTING -> onCommit(state.name.trim())
            HyleNameRowPhase.CANCELLED -> onCancel()
            else -> {}
        }
    }
    // Keyed on the nonce too: a data class compares equal, so a second identical rejection would not
    // relaunch the effect and the row would stay COMMITTING. Hosts bump [rejectionNonce] per rejection.
    LaunchedEffect(rejection, rejectionNonce) { if (rejection != null) dispatch(HyleNameRowEvent.Rejected(rejection)) }
    val labels = nameRowLabels(kind, parentPath, state.name)
    val canCommit = state.canCommit

    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            HyleField(
                value = state.name,
                onValueChange = { dispatch(HyleNameRowEvent.Edit(it)) },
                modifier = Modifier.weight(1f).semantics { stateDescription = labels.field },
                isError = state.error != null,
                enabled = state.phase != HyleNameRowPhase.COMMITTING,
                minHeight = 48.dp,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { dispatch(HyleNameRowEvent.Commit) }),
            )
            NameRowButton(HyleMark.DONE_TICK, labels.confirm, enabled = canCommit, barred = !canCommit) { dispatch(HyleNameRowEvent.Commit) }
            NameRowButton(HyleMark.FAILED_CROSS, labels.cancel, enabled = state.phase != HyleNameRowPhase.COMMITTING, barred = false) { dispatch(HyleNameRowEvent.Cancel) }
        }
        state.error?.let {
            HyleStatusLabel(HyleStatuses.FAILED, detail = it.message)
        }
    }
}

@Composable
private fun NameRowButton(mark: HyleMark, label: String, enabled: Boolean, barred: Boolean, onClick: () -> Unit) {
    val c = LocalHyleColors.current
    Box(
        Modifier
            .size(48.dp)
            .border(1.dp, if (enabled) c.violet else c.hairline)
            .semantics { role = Role.Button; contentDescription = label; if (!enabled) disabled() }
            .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        HyleMarkCanvas(if (barred) HyleMark.UNAVAILABLE_BARRED_CIRCLE else mark, if (enabled) c.violet else c.textMid, null, size = HyleMarkSize.LARGE)
    }
}
