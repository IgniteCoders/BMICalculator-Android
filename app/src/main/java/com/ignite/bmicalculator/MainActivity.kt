package com.ignite.bmicalculator

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.slider.Slider
import java.util.Locale
import kotlin.math.pow

/**
 * BMI / IMC calculator.
 * Consolidated from multiple course variants (see CONSOLIDATION.md).
 */
class MainActivity : AppCompatActivity() {

    var weight: Int = 70
    var height: Int = 160

    private lateinit var heightSlider: Slider
    private lateinit var heightTextView: TextView

    private lateinit var removeWeightButton: Button
    private lateinit var addWeightButton: Button
    private lateinit var weightTextView: TextView

    private lateinit var calculateButton: Button
    private lateinit var resultTextView: TextView
    private lateinit var resultDescriptionTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        heightSlider = findViewById(R.id.heightSlider)
        heightTextView = findViewById(R.id.heightTextView)
        heightSlider.addOnChangeListener { _, _, _ ->
            height = heightSlider.value.toInt()
            heightTextView.text = getString(R.string.value_height, height)
        }

        removeWeightButton = findViewById(R.id.removeWeightButton)
        addWeightButton = findViewById(R.id.addWeightButton)
        weightTextView = findViewById(R.id.weightTextView)

        removeWeightButton.setOnClickListener {
            if (weight > 1) {
                weight--
                weightTextView.text = getString(R.string.value_weight, weight)
            }
        }
        addWeightButton.setOnClickListener {
            if (weight < 300) {
                weight++
                weightTextView.text = getString(R.string.value_weight, weight)
            }
        }

        calculateButton = findViewById(R.id.calculateButton)
        resultTextView = findViewById(R.id.resultTextView)
        resultDescriptionTextView = findViewById(R.id.resultDescriptionTextView)
        calculateButton.setOnClickListener { calculateBMI() }

        weightTextView.text = getString(R.string.value_weight, weight)
        heightTextView.text = getString(R.string.value_height, height)
    }

    private fun calculateBMI() {
        val heightInMeters = height / 100f
        val result = weight / heightInMeters.pow(2)
        resultTextView.text = String.format(Locale.getDefault(), "%.2f", result)

        val showHealthAdvice: Boolean
        when (result) {
            in 0f..<18.5f -> {
                applyResult(R.color.bmi_under_weight, R.string.bmi_under_weight)
                showHealthAdvice = false
            }
            in 18.5f..<25f -> {
                applyResult(R.color.bmi_normal, R.string.bmi_normal)
                showHealthAdvice = false
            }
            in 25f..<30f -> {
                applyResult(R.color.bmi_overweight, R.string.bmi_overweight)
                showHealthAdvice = false
            }
            in 30f..<35f -> {
                applyResult(R.color.bmi_obesity, R.string.bmi_obesity)
                showHealthAdvice = true
            }
            else -> {
                applyResult(R.color.bmi_extreme_obesity, R.string.bmi_obesity_extreme)
                showHealthAdvice = true
            }
        }
        if (showHealthAdvice) {
            showObesityDialog()
        }
    }

    private fun applyResult(colorRes: Int, textRes: Int) {
        val color = getColor(colorRes)
        resultTextView.setTextColor(color)
        resultDescriptionTextView.setTextColor(color)
        resultDescriptionTextView.setText(textRes)
    }

    /** Feature from BMI-Calculator: open external health recommendations. */
    private fun showObesityDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.obesity_alert_title)
            .setMessage(R.string.obesity_alert_message)
            .setPositiveButton(R.string.obesity_alert_button) { _, _ ->
                val url = getString(R.string.obesity_advice_url)
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }
}
