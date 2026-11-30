package com.example.mobilefinalproject.strength.ui

import com.example.mobilefinalproject.R
import com.example.mobilefinalproject.strength.domain.StrengthData


class RoutineListFragment : StrengthFragment() {
    override fun render(data: StrengthData) = with(content) {
        heading("My Routines", 24f)
        button("Create Routine", primary = true) {
            viewModel.newRoutine()
            go(R.id.strength_routine_editor)
        }
        if (data.routines.isEmpty()) textLine("Save a routine to reuse its exercises, planned sets, and target reps.")
        for (routine in data.routines) {
            button("${routine.name} · ${routine.exercises.size} exercises") {
                go(R.id.strength_routine_detail, recordArgs(routine.id))
            }
        }
    }
}
