package com.madlab.wellnessapp.ui.mood

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.madlab.wellnessapp.R
import com.madlab.wellnessapp.databinding.FragmentMoodChartBinding
import com.madlab.wellnessapp.utils.SharedPreferencesHelper
import java.text.SimpleDateFormat
import java.util.*

class MoodChartFragment : Fragment() {

    private var _binding: FragmentMoodChartBinding? = null
    private val binding get() = _binding!!
    private lateinit var sharedPrefs: SharedPreferencesHelper

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoodChartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        sharedPrefs = SharedPreferencesHelper(requireContext())
        setupMoodChart()
        updateMoodChart()
    }

    private fun setupMoodChart() {
        val chart = binding.moodChart
        
        // Configure chart appearance
        chart.description.isEnabled = false
        chart.setTouchEnabled(true)
        chart.isDragEnabled = true
        chart.setScaleEnabled(true)
        chart.setPinchZoom(true)
        chart.setBackgroundColor(requireContext().getColor(R.color.white))
        
        // Configure X axis
        val xAxis = chart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.setDrawGridLines(false)
        xAxis.setDrawAxisLine(true)
        xAxis.textColor = requireContext().getColor(R.color.text_secondary)
        xAxis.textSize = 10f
        
        // Configure Y axis
        val leftAxis = chart.axisLeft
        leftAxis.setDrawGridLines(true)
        leftAxis.textColor = requireContext().getColor(R.color.text_secondary)
        leftAxis.textSize = 10f
        leftAxis.axisMinimum = 0f
        leftAxis.axisMaximum = 10f
        
        val rightAxis = chart.axisRight
        rightAxis.isEnabled = false
        
        // Configure legend
        val legend = chart.legend
        legend.isEnabled = false
        
        // Configure animation
        chart.animateX(1000)
    }

    private fun updateMoodChart() {
        val moodEntries = sharedPrefs.loadMoodEntries()
        
        if (moodEntries.isEmpty()) {
            binding.tvNoData.visibility = View.VISIBLE
            binding.moodChart.visibility = View.GONE
            return
        }
        
        binding.tvNoData.visibility = View.GONE
        binding.moodChart.visibility = View.VISIBLE
        
        // Get last 7 days of mood entries
        val recentEntries = moodEntries.take(7).reversed()
        val entries = mutableListOf<Entry>()
        
        val dateFormat = SimpleDateFormat("MMM dd", Locale.getDefault())
        
        recentEntries.forEachIndexed { index, moodEntry ->
            val moodScore = getMoodScore(moodEntry.mood)
            entries.add(Entry(index.toFloat(), moodScore.toFloat()))
        }
        
        // Create dataset
        val dataSet = LineDataSet(entries, "Mood Trend").apply {
            color = requireContext().getColor(R.color.primary_dark)
            valueTextColor = requireContext().getColor(R.color.text_primary)
            lineWidth = 3f
            setCircleColor(requireContext().getColor(R.color.accent_brown))
            circleRadius = 6f
            setDrawFilled(true)
            fillColor = requireContext().getColor(R.color.background_light)
            valueTextSize = 10f
            setDrawValues(false)
        }
        
        val lineData = LineData(dataSet)
        binding.moodChart.data = lineData
        
        // Update X axis labels
        val xAxis = binding.moodChart.xAxis
        xAxis.valueFormatter = object : com.github.mikephil.charting.formatter.ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                val index = value.toInt()
                return if (index < recentEntries.size) {
                    dateFormat.format(Date(recentEntries[index].date))
                } else {
                    ""
                }
            }
        }
        
        binding.moodChart.invalidate()
    }

    private fun getMoodScore(mood: String): Int {
        return when (mood) {
            "😊", "😄", "😍", "🥰", "😘" -> 9
            "😎", "🤗", "😌" -> 8
            "😐" -> 6
            "😑" -> 5
            "😕" -> 4
            "😞", "😔" -> 3
            "😟" -> 2
            "😢", "😭" -> 1
            "😠", "😡", "🤬", "😤" -> 2
            "🥺" -> 3
            "😨", "😰", "😱" -> 1
            else -> 5
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
