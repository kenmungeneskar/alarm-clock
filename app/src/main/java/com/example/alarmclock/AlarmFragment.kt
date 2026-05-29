package com.example.alarmclock

import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.alarmclock.databinding.FragmentAlarmBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText

class AlarmFragment : Fragment() {

    private var _binding: FragmentAlarmBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: AlarmAdapter
    private var alarms: MutableList<Alarm> = mutableListOf()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAlarmBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = AlarmAdapter(alarms, onToggle = { alarm ->
            val updated = alarm.copy(enabled = !alarm.enabled)
            val index = alarms.indexOfFirst { it.id == alarm.id }
            if (index >= 0) {
                alarms[index] = updated
                AlarmHelper.saveAlarms(requireContext(), alarms)
                if (updated.enabled) {
                    AlarmHelper.scheduleAlarm(requireContext(), updated)
                } else {
                    AlarmHelper.cancelAlarm(requireContext(), alarm)
                }
                adapter.updateAlarms(alarms.toList())
            }
        }, onDelete = { alarm ->
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("删除闹钟")
                .setMessage("确定要删除这个闹钟吗？")
                .setPositiveButton("删除") { _, _ ->
                    alarms.removeAll { it.id == alarm.id }
                    AlarmHelper.cancelAlarm(requireContext(), alarm)
                    AlarmHelper.saveAlarms(requireContext(), alarms)
                    adapter.updateAlarms(alarms.toList())
                    updateEmptyView()
                }
                .setNegativeButton("取消", null)
                .show()
        })

        binding.alarmRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.alarmRecyclerView.adapter = adapter

        binding.fabAddAlarm.setOnClickListener {
            showAddAlarmDialog()
        }

        loadAlarms()
    }

    private fun loadAlarms() {
        alarms = AlarmHelper.loadAlarms(requireContext()).toMutableList()
        adapter.updateAlarms(alarms.toList())
        updateEmptyView()
    }

    private fun updateEmptyView() {
        binding.emptyView.visibility = if (alarms.isEmpty()) View.VISIBLE else View.GONE
        binding.alarmRecyclerView.visibility = if (alarms.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun showAddAlarmDialog() {
        val now = java.util.Calendar.getInstance()
        TimePickerDialog(
            requireContext(),
            { _, hour, minute ->
                showLabelAndRepeatDialog(hour, minute)
            },
            now.get(java.util.Calendar.HOUR_OF_DAY),
            now.get(java.util.Calendar.MINUTE),
            true
        ).show()
    }

    private fun showLabelAndRepeatDialog(hour: Int, minute: Int) {
        val dialogView = layoutInflater.inflate(
            android.R.layout.simple_list_item_2, null
        )

        val container = android.widget.LinearLayout(requireContext()).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(48, 32, 48, 16)
        }

        val labelInput = TextInputEditText(requireContext()).apply {
            hint = "标签（可选）"
        }
        container.addView(labelInput)

        val daysLabel = android.widget.TextView(requireContext()).apply {
            text = "重复："
            setPadding(0, 24, 0, 8)
        }
        container.addView(daysLabel)

        val dayNames = arrayOf("一", "二", "三", "四", "五", "六", "日")
        val chipGroup = ChipGroup(requireContext()).apply {
            isSingleSelection = false
        }

        dayNames.forEachIndexed { index, name ->
            val chip = Chip(requireContext()).apply {
                text = name
                isCheckable = true
            }
            chipGroup.addView(chip)
        }
        container.addView(chipGroup)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("添加闹钟 - ${String.format("%02d:%02d", hour, minute)}")
            .setView(container)
            .setPositiveButton("保存") { _, _ ->
                val label = labelInput.text?.toString() ?: ""
                val selectedDays = mutableSetOf<Int>()
                for (i in 0 until chipGroup.childCount) {
                    val chip = chipGroup.getChildAt(i) as Chip
                    if (chip.isChecked) {
                        // i: 0=周一(1), 1=周二(2), ..., 5=周六(6), 6=周日(0)
                        val day = if (i == 6) 0 else i + 1
                        selectedDays.add(day)
                    }
                }

                val alarm = Alarm(
                    hour = hour,
                    minute = minute,
                    label = label,
                    repeatDays = selectedDays
                )
                alarms.add(alarm)
                AlarmHelper.saveAlarms(requireContext(), alarms)
                AlarmHelper.scheduleAlarm(requireContext(), alarm)
                adapter.updateAlarms(alarms.toList())
                updateEmptyView()
                Toast.makeText(requireContext(), "闹钟已添加", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("取消", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
