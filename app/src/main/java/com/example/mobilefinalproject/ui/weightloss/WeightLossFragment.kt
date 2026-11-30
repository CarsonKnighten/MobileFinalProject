package com.example.mobilefinalproject.ui.weightloss

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.mobilefinalproject.R
import com.example.mobilefinalproject.databinding.FragmentWeightLossBinding

class WeightLossFragment : Fragment(R.layout.fragment_weight_loss) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentWeightLossBinding.bind(view)
        binding.buttonSaveWeightLog.setOnClickListener {
            val intake = binding.editCalorieIntake.text.toString()
            val weight = binding.editCurrentWeight.text.toString()
            if (intake.isNotEmpty() && weight.isNotEmpty()) {
                Toast.makeText(requireContext(), "Weight and Calorie Entry Saved!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "Please enter both values", Toast.LENGTH_SHORT).show()
            }
        }

    }

}
