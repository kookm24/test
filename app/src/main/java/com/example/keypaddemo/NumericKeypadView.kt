package com.example.keypaddemo

import android.content.Context
import android.util.AttributeSet
import android.view.HapticFeedbackConstants
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.widget.doAfterTextChanged

class NumericKeypadView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    private var targetEditText: EditText? = null
    private var onDone: ((String) -> Unit)? = null

    init {
        LayoutInflater.from(context).inflate(R.layout.view_numeric_keypad, this, true)
        bindClicks()
    }

    fun attachTo(editText: EditText, onDone: ((String) -> Unit)? = null) {
        targetEditText = editText
        this.onDone = onDone

        editText.showSoftInputOnFocus = false
        editText.setOnFocusChangeListener { _, hasFocus ->
            visibility = if (hasFocus) View.VISIBLE else View.GONE
        }
        editText.doAfterTextChanged {
            // Optional formatting
        }
    }

    private fun bindClicks() {
        val numberIds = listOf(
            R.id.key1, R.id.key2, R.id.key3,
            R.id.key4, R.id.key5, R.id.key6,
            R.id.key7, R.id.key8, R.id.key9,
            R.id.key0
        )

        numberIds.forEach { id ->
            findViewById<View>(id).setOnClickListener {
                it.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                val digit = (it as TextView).text.toString()
                insertText(digit)
            }
        }

        findViewById<View>(R.id.keyDel).setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            deleteChar()
        }
        findViewById<View>(R.id.keyDone).setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
            onDone?.invoke(targetEditText?.text?.toString().orEmpty())
            visibility = View.GONE
            targetEditText?.clearFocus()
        }

        findViewById<View>(R.id.keyDel).setOnLongClickListener {
            for (_ in 0 until 6) deleteChar()
            true
        }
    }

    private fun insertText(s: String) {
        val et = targetEditText ?: return
        val start = et.selectionStart.coerceAtLeast(0)
        val end = et.selectionEnd.coerceAtLeast(0)
        et.text.replace(minOf(start, end), maxOf(start, end), s)
        et.setSelection(minOf(start, end) + s.length)
    }

    private fun deleteChar() {
        val et = targetEditText ?: return
        val start = et.selectionStart
        val end = et.selectionEnd
        if (start != end) {
            et.text.delete(minOf(start, end), maxOf(start, end))
            et.setSelection(minOf(start, end))
        } else if (start > 0) {
            et.text.delete(start - 1, start)
            et.setSelection(start - 1)
        }
    }
}