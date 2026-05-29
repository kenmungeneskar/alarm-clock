package com.example.alarmclock

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.alarmclock.databinding.FragmentStopwatchBinding
import com.example.alarmclock.R

class StopwatchFragment : Fragment() {

    private var _binding: FragmentStopwatchBinding? = null
    private val binding get() = _binding!!

    private var isRunning = false
    private var startTime = 0L
    private var elapsedBeforePause = 0L
    private val handler = Handler(Looper.getMainLooper())
    private val lapTimes = mutableListOf<Long>()
    private var lapAdapter: LapAdapter? = null

    private val updateRunnable = object : Runnable {
        override fun run() {
            if (isRunning) {
                val elapsed = System.currentTimeMillis() - startTime + elapsedBeforePause
                binding.tvStopwatch.text = formatTime(elapsed)
                handler.postDelayed(this, 30)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStopwatchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        lapAdapter = LapAdapter(lapTimes)
        binding.lapRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.lapRecyclerView.adapter = lapAdapter

        binding.btnStartStop.setOnClickListener {
            if (isRunning) stopStopwatch() else startStopwatch()
        }

        binding.btnLap.setOnClickListener {
            if (isRunning) {
                val elapsed = System.currentTimeMillis() - startTime + elapsedBeforePause
                lapTimes.add(0, elapsed)
                lapAdapter?.notifyDataSetChanged()
            }
        }

        binding.btnReset.setOnClickListener {
            if (!isRunning && elapsedBeforePause == 0L) return@setOnClickListener
            isRunning = false
            handler.removeCallbacks(updateRunnable)
            startTime = 0L
            elapsedBeforePause = 0L
            lapTimes.clear()
            lapAdapter?.notifyDataSetChanged()
            binding.tvStopwatch.text = "00:00.00"
            updateButtonStates()
        }
    }

    private fun startStopwatch() {
        isRunning = true
        startTime = System.currentTimeMillis()
        handler.post(updateRunnable)
        updateButtonStates()
    }

    private fun stopStopwatch() {
        isRunning = false
        elapsedBeforePause += System.currentTimeMillis() - startTime
        handler.removeCallbacks(updateRunnable)
        updateButtonStates()
    }

    private fun updateButtonStates() {
        if (isRunning) {
            binding.btnStartStop.text = "停止"
            binding.btnStartStop.setBackgroundColor(
                ContextCompat.getColor(requireContext(), R.color.redStop)
            )
            binding.btnLap.isEnabled = true
            binding.btnLap.setBackgroundColor(
                ContextCompat.getColor(requireContext(), R.color.orangeLap)
            )
            binding.btnReset.setBackgroundColor(
                ContextCompat.getColor(requireContext(), R.color.gray)
            )
        } else {
            binding.btnStartStop.text = "开始"
            binding.btnStartStop.setBackgroundColor(
                ContextCompat.getColor(requireContext(), R.color.greenStart)
            )
            binding.btnLap.isEnabled = false
            binding.btnLap.setBackgroundColor(
                ContextCompat.getColor(requireContext(), R.color.gray)
            )
            if (elapsedBeforePause > 0) {
                binding.btnStartStop.text = "继续"
                binding.btnReset.setBackgroundColor(
                    ContextCompat.getColor(requireContext(), R.color.orangeLap)
                )
            } else {
                binding.btnReset.setBackgroundColor(
                    ContextCompat.getColor(requireContext(), R.color.gray)
                )
            }
        }
    }

    private fun formatTime(millis: Long): String {
        val totalSeconds = millis / 1000
        val minutes = (totalSeconds / 60) % 60
        val seconds = totalSeconds % 60
        val hundredths = (millis % 1000) / 10
        return String.format("%02d:%02d.%02d", minutes, seconds, hundredths)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        handler.removeCallbacks(updateRunnable)
        _binding = null
    }
}
