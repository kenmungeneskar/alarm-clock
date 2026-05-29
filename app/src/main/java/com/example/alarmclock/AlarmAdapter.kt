package com.example.alarmclock

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

class AlarmAdapter(
    private var alarms: List<Alarm>,
    private val onToggle: (Alarm) -> Unit,
    private val onDelete: (Alarm) -> Unit
) : RecyclerView.Adapter<AlarmAdapter.ViewHolder>() {

    private val dayNames = arrayOf("周日", "周一", "周二", "周三", "周四", "周五", "周六")

    class ViewHolder(val binding: com.example.alarmclock.databinding.ItemAlarmBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = com.example.alarmclock.databinding.ItemAlarmBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val alarm = alarms[position]
        val binding = holder.binding

        binding.tvAlarmTime.text = String.format("%02d:%02d", alarm.hour, alarm.minute)
        binding.tvAlarmLabel.text = alarm.label.ifEmpty { "闹钟" }

        if (alarm.repeatDays.isNotEmpty()) {
            val days = alarm.repeatDays.sorted().map { dayNames[it] }.joinToString(" ")
            binding.tvRepeatDays.text = "每 $days"
        } else {
            binding.tvRepeatDays.text = "仅一次"
        }

        binding.switchAlarm.isChecked = alarm.enabled
        binding.switchAlarm.setOnCheckedChangeListener(null)
        binding.switchAlarm.isChecked = alarm.enabled
        binding.switchAlarm.setOnCheckedChangeListener { _, _ ->
            onToggle(alarm)
        }

        binding.root.setOnLongClickListener {
            onDelete(alarm)
            true
        }
    }

    override fun getItemCount(): Int = alarms.size

    fun updateAlarms(newAlarms: List<Alarm>) {
        alarms = newAlarms
        notifyDataSetChanged()
    }
}
