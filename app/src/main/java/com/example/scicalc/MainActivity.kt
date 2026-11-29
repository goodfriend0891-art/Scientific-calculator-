package com.example.scicalc

import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.GridLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import net.objecthunter.exp4j.ExpressionBuilder

class MainActivity : AppCompatActivity() {
    private lateinit var tvExpression: TextView
    private lateinit var tvResult: TextView

    private val buttons = listOf(
        "sin", "cos", "tan", "AC",
        "log", "ln", "√", "DEL",
        "^", "(", ")", "/",
        "7", "8", "9", "*",
        "4", "5", "6", "-",
        "1", "2", "3", "+",
        "π", "0", ".", "="
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvExpression = findViewById(R.id.tvExpression)
        tvResult = findViewById(R.id.tvResult)
        val grid = findViewById<GridLayout>(R.id.gridButtons)

        for (label in buttons) {
            val btn = Button(this).apply {
                text = label
                textSize = 18f
                setTextColor(Color.WHITE)
                setBackgroundColor(
                    when (label) {
                        "=" -> Color.parseColor("#FF9800")
                        "AC", "DEL" -> Color.parseColor("#D32F2F")
                        "+", "-", "*", "/", "^" -> Color.parseColor("#333333")
                        else -> Color.parseColor("#1E1E1E")
                    }
                )
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    height = 0
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(6, 6, 6, 6)
                }
                setOnClickListener { onButtonClick(label) }
            }
            grid.addView(btn)
        }
    }

    private fun onButtonClick(label: String) {
        when (label) {
            "AC" -> {
                tvExpression.text = ""
                tvResult.text = "0"
            }
            "DEL" -> {
                val current = tvExpression.text.toString()
                if (current.isNotEmpty()) {
                    tvExpression.text = current.dropLast(1)
                }
            }
            "=" -> calculateResult()
            "sin", "cos", "tan", "log", "ln", "√" -> {
                val func = if (label == "√") "sqrt(" else "$label("
                tvExpression.append(func)
            }
            "π" -> tvExpression.append("pi")
            else -> tvExpression.append(label)
        }
    }

    private fun calculateResult() {
        try {
            var exprText = tvExpression.text.toString()
                .replace("ln(", "log(")
                .replace("log(", "log10(")

            val expression = ExpressionBuilder(exprText).build()
            val result = expression.evaluate()
            tvResult.text = if (result % 1.0 == 0.0) {
                result.toLong().toString()
            } else {
                String.format("%.6f", result).trimEnd('0').trimEnd('.')
            }
        } catch (e: Exception) {
            tvResult.text = "Error"
        }
    }
}
