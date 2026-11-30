package com.example.mobilefinalproject.strength.ui

import com.example.mobilefinalproject.R
import com.example.mobilefinalproject.strength.domain.StrengthData


class RoutineDetailFragment : StrengthFragment() {
    override fun render(data: StrengthData) = with(content) {
        val routine = data.routines.firstOrNull { it.id == arguments?.getString(RECORD_ID) }
        if (routine == null) {
            textLine("This routine is no longer available.")
            button("Back to Routines") { back() }
            return@with
        }

        heading(routine.name, 24f)
        card {
            heading("Planned Exercises")
            for (entry in routine.exercises) textLine("${entry.name} · ${entry.sets} sets × ${entry.targetReps} reps")
        }
        if (viewModel.workout != null) {
            textLine("Finish or discard the active workout before starting this routine.")
            button("Resume Active Workout", primary = true) { go(R.id.strength_active_workout) }
        } else {
            button("Start Workout", primary = true) {
                validate {
                    viewModel.startWorkout(routine = routine)
                    go(R.id.strength_active_workout)
                }
            }
        }
        button("Edit Routine") {
            viewModel.newRoutine(routine)
            go(R.id.strength_routine_editor)
        }
        button("Delete Routine") {
            confirm("Delete ${routine.name}?", "Saved workouts from this routine will stay in history.", "Delete") {
                viewModel.removeRoutine(routine.id, whenVisible { back() })
            }
        }
    }
}
