package com.asystemofcells.hyle.component

/**
 * Pure state machine for [HyleInlineNameRow] (plan D2, W3a). Path rules are core's: it passes a
 * `validate` lambda, Hyle only runs it. Error disables commit; the IME action commits.
 */
data class HyleNameError(val message: String)

enum class HyleNameRowPhase { EDITING, ERROR, COMMITTING, CANCELLED }

data class HyleNameRowState(
    val name: String,
    val phase: HyleNameRowPhase = HyleNameRowPhase.EDITING,
    val error: HyleNameError? = null,
) {
    /** Commit is available only when editing, non-blank, and valid. */
    val canCommit: Boolean get() = phase == HyleNameRowPhase.EDITING && name.isNotBlank() && error == null
}

sealed interface HyleNameRowEvent {
    data class Edit(val text: String) : HyleNameRowEvent
    /** Confirm button or IME action. */
    data object Commit : HyleNameRowEvent
    data object Cancel : HyleNameRowEvent
    /** The host rejected the commit (name exists on disk, write failed): back to ERROR with its message. */
    data class Rejected(val error: HyleNameError) : HyleNameRowEvent
}

fun initialNameRowState(initialName: String, validate: (String) -> HyleNameError?): HyleNameRowState =
    HyleNameRowState(initialName, error = null).let { if (initialName.isBlank()) it else revalidate(it, validate) }

private fun revalidate(s: HyleNameRowState, validate: (String) -> HyleNameError?): HyleNameRowState {
    // Blank is "nothing typed yet": no error shown, commit simply stays off.
    val e = if (s.name.isBlank()) null else validate(s.name)
    return s.copy(phase = if (e != null) HyleNameRowPhase.ERROR else HyleNameRowPhase.EDITING, error = e)
}

fun reduceNameRow(state: HyleNameRowState, event: HyleNameRowEvent, validate: (String) -> HyleNameError?): HyleNameRowState =
    when (event) {
        is HyleNameRowEvent.Edit ->
            if (state.phase == HyleNameRowPhase.COMMITTING || state.phase == HyleNameRowPhase.CANCELLED) state
            else revalidate(state.copy(name = event.text), validate)
        HyleNameRowEvent.Commit -> {
            val fresh = revalidate(state, validate)
            if (fresh.canCommit) fresh.copy(phase = HyleNameRowPhase.COMMITTING) else fresh
        }
        HyleNameRowEvent.Cancel ->
            if (state.phase == HyleNameRowPhase.COMMITTING) state else state.copy(phase = HyleNameRowPhase.CANCELLED)
        is HyleNameRowEvent.Rejected ->
            if (state.phase == HyleNameRowPhase.COMMITTING) state.copy(phase = HyleNameRowPhase.ERROR, error = event.error) else state
    }

/** TalkBack labels, e.g. kind "file", parent "src/tide": "New file name in src/tide", "Create file Moon.kt", "Cancel new file". */
data class HyleNameRowLabels(val field: String, val confirm: String, val cancel: String)

fun nameRowLabels(kind: String, parentPath: String, name: String): HyleNameRowLabels = HyleNameRowLabels(
    field = if (parentPath.isBlank()) "New $kind name" else "New $kind name in $parentPath",
    confirm = if (name.isBlank()) "Create $kind" else "Create $kind ${name.trim()}",
    cancel = "Cancel new $kind",
)
