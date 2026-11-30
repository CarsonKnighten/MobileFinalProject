package com.example.mobilefinalproject.strength.ui

import android.os.Bundle
import android.text.InputType
import androidx.core.widget.doAfterTextChanged
import com.example.mobilefinalproject.strength.domain.StrengthData


class RoutineEditorFragment : StrengthFragment() {
    private var exerciseInput = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        exerciseInput = savedInstanceState?.getString("exerciseInput").orEmpty()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("exerciseInput", exerciseInput)
    }

    override fun render(data: StrengthData) = with(content) {
        val draft = viewModel.routineDraft
        if (draft == null) {
            textLine("Reopen the routine editor to start editing.")
            button("Go Back") { back() }
            return@with
        }
        heading(if (data.routines.any { it.id == draft.id }) "Edit Routine" else "Create Routine", 24f)
        field("Routine name", draft.name, limit = 160).doAfterTextChanged { draft.name = it.toString() }
        exerciseEntry(exerciseInput, onChange = { exerciseInput = it }) {
            draft.addExercise(it)
            exerciseInput = ""
        }
        for (entry in draft.exercises) {
            card {
                heading(entry.name)
                val row = formRow()
                row.weightedField("Planned sets", entry.sets, InputType.TYPE_CLASS_NUMBER, 6)
                    .doAfterTextChanged { entry.sets = it.toString() }
                row.weightedField("Target reps", entry.reps, InputType.TYPE_CLASS_NUMBER, 12)
                    .doAfterTextChanged { entry.reps = it.toString() }
                favoriteButton(entry.name, data.favorites)
                button("Remove Exercise") {
                    draft.exercises.remove(entry)
                    redraw()
                }
            }
        }
        button("Save Routine", primary = true) {
            validate { viewModel.saveRoutine(draft.toRoutine(), whenVisible { back() }) }
        }
        Unit
    }
}
