package com.example.mobilefinalproject.strength.ui

import android.content.Context
import android.text.InputFilter
import android.text.InputType
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.ViewCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlin.math.roundToInt

internal fun Context.dp(value: Int): Int = (resources.displayMetrics.density * value).roundToInt()

internal fun LinearLayout.heading(value: String, size: Float = 18f): TextView =
    textLine(value).apply {
        textSize = size
        setTypeface(typeface, android.graphics.Typeface.BOLD)
        ViewCompat.setAccessibilityHeading(this, true)
    }

internal fun LinearLayout.textLine(value: String): TextView = TextView(context).apply {
    text = value
    textSize = 16f
    layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = context.dp(8) }
    this@textLine.addView(this)
}

internal fun LinearLayout.button(
    title: String, primary: Boolean = false, action: () -> Unit
): MaterialButton = MaterialButton(
    context, null, if (primary) com.google.android.material.R.attr.materialButtonStyle
    else com.google.android.material.R.attr.materialButtonOutlinedStyle
).apply {
    text = title
    isAllCaps = false
    layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = context.dp(4) }
    setOnClickListener { action() }
    this@button.addView(this)
}

internal fun LinearLayout.card(build: LinearLayout.() -> Unit) {
    val card = MaterialCardView(context).apply {
        radius = context.dp(8).toFloat()
        cardElevation = context.dp(2).toFloat()
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = context.dp(12) }
    }
    val body = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(context.dp(12), context.dp(12), context.dp(12), context.dp(8))
    }
    card.addView(body, ViewGroup.LayoutParams(-1, -2))
    addView(card)
    body.build()
}

internal fun LinearLayout.field(
    label: String, value: String = "", type: Int = InputType.TYPE_CLASS_TEXT,
    limit: Int = 80, multiline: Boolean = false
): EditText {
    val wrapper = TextInputLayout(context).apply {
        hint = label
        boxBackgroundMode = TextInputLayout.BOX_BACKGROUND_OUTLINE
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = context.dp(8) }
    }
    val edit = TextInputEditText(context).apply {
        setSingleLine(!multiline)
        if (type and InputType.TYPE_MASK_CLASS == InputType.TYPE_CLASS_NUMBER) {
            // Request a numeric keyboard and keep pasted input intact for validation.
            setRawInputType(type)
        } else {
            inputType = if (multiline) type or InputType.TYPE_TEXT_FLAG_MULTI_LINE else type
        }
        filters = arrayOf(InputFilter.LengthFilter(limit))
        setText(value)
    }
    wrapper.addView(edit, LinearLayout.LayoutParams(-1, -2))
    addView(wrapper)
    return edit
}

internal fun LinearLayout.formRow(): LinearLayout = LinearLayout(context).apply {
    orientation = LinearLayout.HORIZONTAL
    gravity = android.view.Gravity.CENTER_VERTICAL
    this@formRow.addView(this, LinearLayout.LayoutParams(-1, -2))
}

internal fun LinearLayout.weighted(child: View, weight: Float = 1f) {
    child.layoutParams = LinearLayout.LayoutParams(0, -2, weight).apply {
        marginEnd = context.dp(6)
    }
}

internal fun LinearLayout.weightedField(
    label: String, value: String, type: Int, limit: Int, weight: Float = 1f
): EditText {
    val field = field(label, value, type, limit)
    weighted(getChildAt(childCount - 1), weight)
    return field
}

