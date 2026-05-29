package com.example.alarmclock

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

class LapAdapter(private val lapTimes: List<Long>) :
    RecyclerView.Adapter<LapAdapter.ViewHolder>() {

    class ViewHolder(val binding: com.example.alarmclock.databinding.ItemLapBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = com.example.alarmclock.databinding.ItemLapBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val lapNum = lapTimes.size - position
        val time = lapTimes[position]
        val minutes = (time / 1000 / 60) % 60
        val seconds = (time / 1000) % 60
        val hundredths = (time % 1000) / 10
        holder.binding.tvLapNum.text = "计次 $lapNum"
        holder.binding.tvLapTime.text = String.format("%02d:%02d.%02d", minutes, seconds, hundredths)
    }

    override fun getItemCount(): Int = lapTimes.size
}
