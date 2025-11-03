package com.manhnd.myapplication
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.manhnd.myapplication.databinding.CalculatorBinding
import java.text.DecimalFormat

class MainActivity : AppCompatActivity() {
    private lateinit var binding: CalculatorBinding

    // Variables to hold the operands and type of calculation
    private var firstOperand: Double? = null
    private var secondOperand: Double? = null
    private var currentOperator: String? = null
    private var isEnteringNewNumber = true // True if the next number typed should clear the display

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // No need for enableEdgeToEdge() for this simple layout
        binding = CalculatorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickListeners()
    }

    private fun setupClickListeners() {
        val numberButtons = listOf(
            binding.button0, binding.button1, binding.button2, binding.button3,
            binding.button4, binding.button5, binding.button6, binding.button7,
            binding.button8, binding.button9
        )
        numberButtons.forEach { button ->
            button.setOnClickListener { onNumberClick(it) }
        }

        val operatorButtons = listOf(
            binding.buttonAdd, binding.buttonSubtract, binding.buttonMultiply, binding.buttonDivide
        )
        operatorButtons.forEach { button ->
            button.setOnClickListener { onOperatorClick(it) }
        }

        binding.buttonClear.setOnClickListener { onClearClick() }
        binding.buttonClearEntry.setOnClickListener { onClearEntryClick() }
        binding.buttonBackspace.setOnClickListener { onBackspaceClick() }
        binding.buttonEquals.setOnClickListener { onEqualsClick() }
        binding.buttonDot.setOnClickListener { onDotClick() }
        binding.buttonPlusMinus.setOnClickListener { onPlusMinusClick() }

    }

    private fun onNumberClick(view: View) {
        val buttonText = (view as? android.widget.FrameLayout)?.getChildAt(0)?.let { (it as? TextView)?.text.toString() } ?: return
        val currentText = binding.textResult.text.toString()

        if (isEnteringNewNumber || currentText == "0") {
            binding.textResult.text = buttonText
            isEnteringNewNumber = false
        } else {
            binding.textResult.text = currentText + buttonText
        }
    }

    private fun onOperatorClick(view: View) {
        val operator = (view as? android.widget.FrameLayout)?.getChildAt(0)?.let { (it as? TextView)?.text.toString() } ?: return

        if (!isEnteringNewNumber) {
            if (currentOperator != null && firstOperand != null) {
                onEqualsClick()
            }
            firstOperand = binding.textResult.text.toString().toDoubleOrNull()
        }

        currentOperator = operator
        isEnteringNewNumber = true
    }

    private fun onEqualsClick() {
        if (firstOperand == null || currentOperator == null || isEnteringNewNumber) {
            return
        }

        secondOperand = binding.textResult.text.toString().toDoubleOrNull()
        if (secondOperand == null) return

        val result = when (currentOperator) {
            "+" -> firstOperand!! + secondOperand!!
            "-" -> firstOperand!! - secondOperand!!
            "x" -> firstOperand!! * secondOperand!!
            "/" -> {
                if (secondOperand!! == 0.0) {
                    binding.textResult.text = "Error"
                    isEnteringNewNumber = true
                    return
                }
                firstOperand!! / secondOperand!!
            }
            else -> null
        }

        displayResult(result)

        firstOperand = result
        isEnteringNewNumber = true
        currentOperator = null
    }

    private fun onClearClick() {
        firstOperand = null
        secondOperand = null
        currentOperator = null
        isEnteringNewNumber = true
        binding.textResult.text = "0"
    }

    private fun onClearEntryClick() {
        binding.textResult.text = "0"
        isEnteringNewNumber = true
    }

    private fun onBackspaceClick() {
        if (isEnteringNewNumber) return

        val currentText = binding.textResult.text.toString()
        if (currentText.length > 1) {
            binding.textResult.text = currentText.dropLast(1)
        } else {
            binding.textResult.text = "0"
            isEnteringNewNumber = true
        }
    }

    private fun onDotClick() {
        if (isEnteringNewNumber) {
            binding.textResult.text = "0."
            isEnteringNewNumber = false
        } else if (!binding.textResult.text.contains(".")) {
            binding.textResult.text = binding.textResult.text.toString() + "."
        }
    }

    private fun onPlusMinusClick() {
        val currentValue = binding.textResult.text.toString().toDoubleOrNull()
        if (currentValue != null && currentValue != 0.0) {
            displayResult(-currentValue)
        }
    }

    private fun displayResult(number: Double?) {
        if (number == null) {
            binding.textResult.text = "Error"
            return
        }

        val decimalFormat = DecimalFormat("#.##########")
        binding.textResult.text = decimalFormat.format(number)
    }
}

