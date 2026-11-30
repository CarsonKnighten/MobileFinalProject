package com.example.mobilefinalproject.strength.ui

import com.example.mobilefinalproject.strength.utils.displayDate
import com.example.mobilefinalproject.strength.utils.duration
import com.example.mobilefinalproject.R
import com.example.mobilefinalproject.strength.domain.StrengthData


class WorkoutHistoryFragment : StrengthFragment() {
    override fun render(data: StrengthData) = with(content) {
        heading("Workout History", 24f)
        if (data.workouts.isEmpty()) textLine("Complete a workout to see it here.")
        else textLine("${data.workouts.size} workouts · ${duration(data.workouts.sumOf { it.durationMs })} total time")
        for (workout in data.workouts) {
            card {
                heading(workout.name)
                textLine(displayDate(workout.completedAt))
                textLine("${duration(workout.durationMs)} · ${workout.exercises.size} exercises")
                button("View Workout") { go(R.id.strength_workout_detail, recordArgs(workout.id)) }
            }
        }
    }
}
