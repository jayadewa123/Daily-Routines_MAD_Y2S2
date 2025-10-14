package com.madlab.wellnessapp.ui.settings

import android.Manifest
import android.app.NotificationManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.work.*
import com.madlab.wellnessapp.R
import com.madlab.wellnessapp.WaterReminderWorker
import com.madlab.wellnessapp.databinding.FragmentSettingsBinding
import com.madlab.wellnessapp.utils.SharedPreferencesHelper
import java.util.concurrent.TimeUnit

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private lateinit var sharedPrefs: SharedPreferencesHelper

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Toast.makeText(context, "Notification permission granted", Toast.LENGTH_SHORT).show()
            setupWaterReminder()
        } else {
            Toast.makeText(context, "Notification permission denied", Toast.LENGTH_SHORT).show()
            binding.switchNotifications.isChecked = false
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        sharedPrefs = SharedPreferencesHelper(requireContext())
        setupViews()
        loadSettings()
        setupClickListeners()
    }

    private fun setupViews() {
        // Set up water goal seekbar
        binding.seekBarWaterGoal.max = 20
        binding.seekBarWaterGoal.min = 4
        
        // Set up reminder interval seekbar
        binding.seekBarReminderInterval.max = 180 // 3 hours max
        binding.seekBarReminderInterval.min = 15 // 15 minutes min
    }

    private fun loadSettings() {
        // Load water goal
        val waterGoal = sharedPrefs.getWaterGoal()
        binding.seekBarWaterGoal.progress = waterGoal
        binding.tvWaterGoalValue.text = "$waterGoal glasses"

        // Load reminder interval
        val reminderInterval = sharedPrefs.getWaterReminderInterval()
        binding.seekBarReminderInterval.progress = reminderInterval
        binding.tvReminderIntervalValue.text = "${reminderInterval}min"

        // Load notifications setting
        binding.switchNotifications.isChecked = sharedPrefs.getNotificationsEnabled()

        // Load user name
        val userName = sharedPrefs.getUserName()
        if (userName.isNotEmpty()) {
            binding.etUserName.setText(userName)
        }

        // Load current water intake
        val waterIntake = sharedPrefs.getWaterIntake()
        binding.tvCurrentWaterIntake.text = "Today: $waterIntake glasses"
    }

    private fun setupClickListeners() {
        // Water goal seekbar
        binding.seekBarWaterGoal.setOnSeekBarChangeListener(object : 
            android.widget.SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: android.widget.SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    binding.tvWaterGoalValue.text = "$progress glasses"
                    sharedPrefs.setWaterGoal(progress)
                }
            }
            override fun onStartTrackingTouch(seekBar: android.widget.SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: android.widget.SeekBar?) {}
        })

        // Reminder interval seekbar
        binding.seekBarReminderInterval.setOnSeekBarChangeListener(object : 
            android.widget.SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: android.widget.SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    binding.tvReminderIntervalValue.text = "${progress}min"
                    sharedPrefs.setWaterReminderInterval(progress)
                    if (binding.switchNotifications.isChecked) {
                        setupWaterReminder()
                    }
                }
            }
            override fun onStartTrackingTouch(seekBar: android.widget.SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: android.widget.SeekBar?) {}
        })

        // Notifications switch
        binding.switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            sharedPrefs.setNotificationsEnabled(isChecked)
            if (isChecked) {
                requestNotificationPermission()
            } else {
                cancelWaterReminder()
            }
        }

        val db = AppDatabase.getDatabase(requireContext())

// Load settings
        lifecycleScope.launch {
            val settings = db.settingsDao().getSettings() ?: SettingsEntity()
            binding.seekBarWaterGoal.progress = settings.waterGoal
            binding.seekBarReminderInterval.progress = settings.waterReminderInterval
            binding.switchNotifications.isChecked = settings.notificationsEnabled
            binding.etUserName.setText(settings.userName)
        }

// Save settings
        binding.btnSaveUserName.setOnClickListener {
            val updatedSettings = SettingsEntity(
                waterGoal = binding.seekBarWaterGoal.progress,
                waterReminderInterval = binding.seekBarReminderInterval.progress,
                notificationsEnabled = binding.switchNotifications.isChecked,
                userName = binding.etUserName.text.toString()
            )
            lifecycleScope.launch {
                db.settingsDao().insertSettings(updatedSettings)
                Toast.makeText(context, "Settings saved", Toast.LENGTH_SHORT).show()
            }
        }


        // Reset water intake
        binding.btnResetWaterIntake.setOnClickListener {
            sharedPrefs.setWaterIntake(0)
            binding.tvCurrentWaterIntake.text = "Today: 0 glasses"
            Toast.makeText(context, "Water intake reset", Toast.LENGTH_SHORT).show()
        }

        // Clear all data
        binding.btnClearAllData.setOnClickListener {
            showClearDataConfirmation()
        }

        // Add water intake
        binding.btnAddWater.setOnClickListener {
            val currentIntake = sharedPrefs.getWaterIntake()
            sharedPrefs.setWaterIntake(currentIntake + 1)
            binding.tvCurrentWaterIntake.text = "Today: ${currentIntake + 1} glasses"
            Toast.makeText(context, "Water intake recorded!", Toast.LENGTH_SHORT).show()
        }

        // Open notification settings
        binding.btnNotificationSettings.setOnClickListener {
            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, requireContext().packageName)
            }
            startActivity(intent)
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                setupWaterReminder()
            }
        } else {
            setupWaterReminder()
        }
    }

    private fun setupWaterReminder() {
        val interval = sharedPrefs.getWaterReminderInterval()
        
        val workRequest = PeriodicWorkRequestBuilder<WaterReminderWorker>(
            interval.toLong(), TimeUnit.MINUTES
        ).setConstraints(
            Constraints.Builder()
                .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                .build()
        ).build()

        WorkManager.getInstance(requireContext()).enqueueUniquePeriodicWork(
            "water_reminder",
            ExistingPeriodicWorkPolicy.REPLACE,
            workRequest
        )

        Toast.makeText(context, "Water reminder set for every $interval minutes", Toast.LENGTH_SHORT).show()
    }

    private fun cancelWaterReminder() {
        WorkManager.getInstance(requireContext()).cancelUniqueWork("water_reminder")
        Toast.makeText(context, "Water reminder cancelled", Toast.LENGTH_SHORT).show()
    }

    private fun showClearDataConfirmation() {
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Clear All Data")
            .setMessage("Are you sure you want to clear all your data? This action cannot be undone.")
            .setPositiveButton("Clear") { _, _ ->
                sharedPrefs.clearAllData()
                loadSettings()
                Toast.makeText(context, "All data cleared", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
