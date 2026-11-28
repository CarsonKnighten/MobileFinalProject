package com.example.mobilefinalproject.ui.weightloss

import android.app.DatePickerDialog
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.mobilefinalproject.databinding.FragmentWeightLossBinding
import com.github.mikephil.charting.components.YAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class WeightLossFragment : Fragment() {

    private var _binding: FragmentWeightLossBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val weightLossViewModel =
            ViewModelProvider(this).get(WeightLossViewModel::class.java)

        _binding = FragmentWeightLossBinding.inflate(inflater, container, false)
        val root: View = binding.root

        weightLossViewModel.analysisText.observe(viewLifecycleOwner) { analysis ->
            binding.textAnalysisSummary.text = analysis
        }

        weightLossViewModel.weightLogs.observe(viewLifecycleOwner) { logs ->
            updateChart(logs)
        }

        // Default date to today if empty
        val dateFormat = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())
        val todayStr = dateFormat.format(Date())
        if (binding.editLogDate.text.isNullOrEmpty()) {
            binding.editLogDate.setText(todayStr)
        }

        // Show DatePickerDialog when clicking the date input
        binding.editLogDate.setOnClickListener {
            showDatePicker()
        }
        binding.editLogDate.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                showDatePicker()
            }
        }

        binding.buttonSaveWeightLog.setOnClickListener {
            val dateStr = binding.editLogDate.text.toString().trim()
            val intakeStr = binding.editCalorieIntake.text.toString().trim()
            val weightStr = binding.editCurrentWeight.text.toString().trim()

            if (dateStr.isNotEmpty() && (intakeStr.isNotEmpty() || weightStr.isNotEmpty())) {
                val weightVal = if (weightStr.isNotEmpty()) weightStr.toFloatOrNull() else null
                val calorieVal = if (intakeStr.isNotEmpty()) intakeStr.toIntOrNull() else null

                val isWeightValid = weightStr.isEmpty() || weightVal != null
                val isCalorieValid = intakeStr.isEmpty() || calorieVal != null

                if (isWeightValid && isCalorieValid && (weightVal != null || calorieVal != null)) {
                    weightLossViewModel.addWeightLog(dateStr, weightVal, calorieVal)
                    binding.editCalorieIntake.text?.clear()
                    binding.editCurrentWeight.text?.clear()
                    binding.editLogDate.setText(dateFormat.format(Date()))
                    Toast.makeText(requireContext(), "Log saved successfully!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), "Please enter valid numbers for weight or calories", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(requireContext(), "Please enter a date and at least weight or calories", Toast.LENGTH_SHORT).show()
            }
        }

        binding.buttonDeleteLastLog.setOnClickListener {
            weightLossViewModel.removeLastLog()
            Toast.makeText(requireContext(), "Last entry removed", Toast.LENGTH_SHORT).show()
        }

        return root
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(requireContext(), { _, selectedYear, selectedMonth, selectedDay ->
            val calendarSelected = Calendar.getInstance().apply {
                set(selectedYear, selectedMonth, selectedDay)
            }
            val dateFormat = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())
            binding.editLogDate.setText(dateFormat.format(calendarSelected.time))
        }, year, month, day).show()
    }

    private fun updateChart(logs: List<WeightLog>) {
        val weightEntries = ArrayList<Entry>()
        val calorieEntries = ArrayList<Entry>()
        val labels = ArrayList<String>()

        val groupedLogs = logs.groupBy { it.date }
        var index = 0f

        for ((date, dayLogs) in groupedLogs) {
            val totalCalories = dayLogs.mapNotNull { it.calories }.sum().takeIf { it > 0 }
            val weights = dayLogs.mapNotNull { it.weight }

            if (weights.isNotEmpty()) {
                for (weight in weights) {
                    weightEntries.add(Entry(index, weight))
                    totalCalories?.let { calorieEntries.add(Entry(index, it.toFloat())) }
                    labels.add(date)
                    index += 1f
                }
            } else if (totalCalories != null) {
                calorieEntries.add(Entry(index, totalCalories.toFloat()))
                labels.add(date)
                index += 1f
            }
        }

        val weightDataSet = LineDataSet(weightEntries, "Weight (lbs/kg)").apply {
            color = Color.parseColor("#3F51B5") // Indigo
            valueTextColor = Color.DKGRAY
            lineWidth = 2.5f
            circleRadius = 5f
            setCircleColor(Color.parseColor("#3F51B5"))
            setDrawCircleHole(false)
            mode = LineDataSet.Mode.CUBIC_BEZIER
            axisDependency = YAxis.AxisDependency.LEFT
        }

        val calorieDataSet = LineDataSet(calorieEntries, "Calories (kcal)").apply {
            color = Color.parseColor("#E91E63") // Pink/Red
            valueTextColor = Color.DKGRAY
            lineWidth = 2.5f
            circleRadius = 5f
            setCircleColor(Color.parseColor("#E91E63"))
            setDrawCircleHole(false)
            mode = LineDataSet.Mode.CUBIC_BEZIER
            axisDependency = YAxis.AxisDependency.RIGHT
        }

        val lineData = LineData()
        if (weightEntries.isNotEmpty()) lineData.addDataSet(weightDataSet)
        if (calorieEntries.isNotEmpty()) lineData.addDataSet(calorieDataSet)

        binding.chartWeightProgress.apply {
            data = lineData
            description.isEnabled = false

            axisRight.isEnabled = calorieEntries.isNotEmpty()
            axisRight.setDrawGridLines(false)
            axisLeft.isEnabled = weightEntries.isNotEmpty()
            axisLeft.setDrawGridLines(true)

            xAxis.valueFormatter = IndexAxisValueFormatter(labels)
            xAxis.granularity = 1f
            xAxis.isGranularityEnabled = true
            xAxis.setDrawGridLines(false)

            setTouchEnabled(true)
            isDragEnabled = true
            setScaleEnabled(true)
            animateX(800)
            invalidate()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
