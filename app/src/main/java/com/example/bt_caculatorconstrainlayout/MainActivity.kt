package com.example.bt_caculatorconstrainlayout

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private lateinit var displayView: TextView
    private lateinit var expressionView: TextView

    private var currentOperandStr = "0"
    private var storedOperand: Long? = null
    private var pendingOperator: Char? = null
    private var isStartingNewOperand = true
    private var lastActionWasEqual = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.caculator_constrain_layout)

        displayView = findViewById(R.id.textView2)
        expressionView = findViewById(R.id.textExpression)

        // Gán sự kiện cho các phím số
        val digits = listOf(
            R.id.btn0 to '0', R.id.btn1 to '1', R.id.btn2 to '2', R.id.btn3 to '3', R.id.btn4 to '4',
            R.id.btn5 to '5', R.id.btn6 to '6', R.id.btn7 to '7', R.id.btn8 to '8', R.id.btn9 to '9'
        )
        digits.forEach { (id, ch) -> findViewById<Button>(id).setOnClickListener { onDigit(ch) } }

        // Gán sự kiện cho phép toán
        mapOf(
            R.id.btnPlus to '+',
            R.id.btnMinus to '-',
            R.id.btnMultiplication to 'x',
            R.id.btnDivide to '/'
        ).forEach { (id, op) -> findViewById<Button>(id).setOnClickListener { onOperator(op) } }

        // Gán sự kiện cho các nút chức năng
        findViewById<Button>(R.id.btnEqual).setOnClickListener { onEqual() }
        findViewById<Button>(R.id.btnCE).setOnClickListener { onClearEntry() }
        findViewById<Button>(R.id.btnC).setOnClickListener { onClearAll() }
        findViewById<Button>(R.id.btnBS).setOnClickListener { onBackspace() }
        findViewById<Button>(R.id.btnM).setOnClickListener { onToggleSign() }
        findViewById<Button>(R.id.btnDot).setOnClickListener { showToast("Chỉ hỗ trợ số nguyên") }

        updateDisplay()
        updateExpression()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
    }

    // ==================== HÀM XỬ LÝ CHÍNH ====================

    private fun onDigit(d: Char) {
        if (lastActionWasEqual) resetAfterEqual()
        currentOperandStr = when {
            isStartingNewOperand -> if (d == '0') "0" else d.toString()
            currentOperandStr == "0" -> d.toString()
            else -> currentOperandStr + d
        }
        isStartingNewOperand = false
        updateDisplay(); updateExpression()
    }

    private fun onOperator(op: Char) {
        if (lastActionWasEqual) lastActionWasEqual = false
        if (storedOperand == null) storedOperand = parseCurrent()
        else if (!isStartingNewOperand) applyPendingIfAny()
        pendingOperator = op
        isStartingNewOperand = true
        updateExpression()
    }

    private fun onEqual() {
        val op = pendingOperator ?: return
        val left = storedOperand ?: parseCurrent()
        val rightStr = currentOperandStr
        applyPendingIfAny(updateExpr = false)
        pendingOperator = null
        lastActionWasEqual = true
        isStartingNewOperand = true
        expressionView.text = "$left $op $rightStr ="
    }

    private fun onClearEntry() {
        currentOperandStr = "0"
        isStartingNewOperand = true
        updateDisplay(); updateExpression()
    }

    private fun onClearAll() {
        currentOperandStr = "0"
        storedOperand = null
        pendingOperator = null
        isStartingNewOperand = true
        lastActionWasEqual = false
        updateDisplay(); updateExpression()
    }

    private fun onBackspace() {
        if (isStartingNewOperand || currentOperandStr.isEmpty()) return
        currentOperandStr = when {
            currentOperandStr.length <= 1 || currentOperandStr == "-0" -> "0"
            else -> currentOperandStr.dropLast(1)
        }
        updateDisplay(); updateExpression()
    }

    private fun onToggleSign() {
        if (currentOperandStr == "0") return
        currentOperandStr = if (currentOperandStr.startsWith("-"))
            currentOperandStr.drop(1) else "-$currentOperandStr"
        updateDisplay(); updateExpression()
    }

    // ==================== HÀM PHỤ TRỢ ====================

    private fun parseCurrent(): Long = currentOperandStr.toLongOrNull() ?: 0L

    private fun applyPendingIfAny(updateExpr: Boolean = true) {
        val op = pendingOperator ?: return
        val left = storedOperand ?: return
        val right = parseCurrent()
        val result = when (op) {
            '+' -> left + right
            '-' -> left - right
            'x' -> left * right
            '/' -> if (right == 0L) return showErrorAndReset("Không thể chia cho 0") else left / right
            else -> right
        }
        storedOperand = result
        currentOperandStr = result.toString()
        updateDisplay(); if (updateExpr) updateExpression()
    }

    private fun resetAfterEqual() {
        storedOperand = null
        pendingOperator = null
        lastActionWasEqual = false
    }

    private fun showToast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    private fun showErrorAndReset(msg: String) {
        showToast(msg); onClearAll()
    }

    private fun updateDisplay() {
        displayView.text = currentOperandStr
    }

    private fun updateExpression(afterEqual: Boolean = false) {
        val exp = when {
            pendingOperator != null && storedOperand != null -> "${storedOperand} ${pendingOperator} ${currentOperandStr}"
            else -> currentOperandStr
        }
        expressionView.text = if (afterEqual) "$exp =" else exp
    }
}
