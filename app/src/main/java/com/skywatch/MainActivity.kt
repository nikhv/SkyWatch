package com.skywatch

import android.os.Bundle
import android.widget.TextView
import androidx.activity.ComponentActivity
import com.skywatch.databinding.ActivityMainBinding
import com.skywatch.model.PlaneUiModel

class MainActivity : ComponentActivity() {

    lateinit var binding: ActivityMainBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Mock fake planes to test RadarView rendering (Step 3)
        val fakePlanes = listOf(
            PlaneUiModel(
                id = "1",
                callsign = "AI302",
                xOffset = 0.2f,     // Top right quadrant
                yOffset = -0.3f,
                headingDeg = 45f,   // Heading North-East
                altitudeKm = 3.5f   // Low altitude -> Yellow
            ),
            PlaneUiModel(
                id = "2",
                callsign = "LH450",
                xOffset = -0.5f,    // Bottom left quadrant
                yOffset = 0.4f,
                headingDeg = 220f,  // Heading South-West
                altitudeKm = 8.2f   // Medium altitude -> Cyan
            ),
            PlaneUiModel(
                id = "3",
                callsign = "UA901",
                xOffset = 0.7f,     // Far right outer circle
                yOffset = 0.6f,
                headingDeg = 270f,  // Heading West
                altitudeKm = 11.5f  // High altitude -> White-gray
            )
        )

        binding.radarView.setPlanes(fakePlanes)
        binding.tvStatus.text = "${fakePlanes.size} flights overhead (Mock)"
    }
}
