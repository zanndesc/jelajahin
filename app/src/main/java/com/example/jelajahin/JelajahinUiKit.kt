package com.example.jelajahin

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

object JelajahinPalette {
    val BLUE_DARK = Color.parseColor("#12488F")
    val BLUE_PRIMARY = Color.parseColor("#1656A6")
    val BLUE_BRIGHT = Color.parseColor("#2563EB")
    val BLUE_SOFT = Color.parseColor("#EBF3FE")
    val ORANGE_CTA = Color.parseColor("#F97316")
    val BG_PAGE = Color.parseColor("#F4F7FB")
    val WHITE = Color.parseColor("#FFFFFF")
    val BORDER = Color.parseColor("#E2E8F0")
    val TEXT_DARK = Color.parseColor("#0F172A")
    val TEXT_BODY = Color.parseColor("#475569")
    val TEXT_MUTED = Color.parseColor("#94A3B8")
    val GREEN_SOLID = Color.parseColor("#10B981")
    val GREEN_SOFT = Color.parseColor("#ECFDF5")
    val GREEN_TEXT = Color.parseColor("#047857")
    val AMBER_SOLID = Color.parseColor("#F59E0B")
    val AMBER_SOFT = Color.parseColor("#FFFBEB")
    val AMBER_TEXT = Color.parseColor("#B45309")
}

fun Context.dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

object JelajahinUiKit {

    fun roundedBox(
        fillColor: Int,
        radiusDp: Float,
        strokeColor: Int? = null,
        strokeWidthPx: Int = 0
    ): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(fillColor)
            cornerRadius = radiusDp
            if (strokeColor != null && strokeWidthPx > 0) {
                setStroke(strokeWidthPx, strokeColor)
            }
        }
    }

    fun gradientBox(
        startColor: Int,
        endColor: Int,
        radiusDp: Float
    ): GradientDrawable {
        return GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(startColor, endColor)
        ).apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radiusDp
        }
    }

    fun createCard(ctx: Context, paddingDp: Int = 16, radiusDp: Int = 16): LinearLayout {
        return LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBox(
                fillColor = JelajahinPalette.WHITE,
                radiusDp = ctx.dp(radiusDp).toFloat(),
                strokeColor = JelajahinPalette.BORDER,
                strokeWidthPx = ctx.dp(1)
            )
            setPadding(ctx.dp(paddingDp), ctx.dp(paddingDp), ctx.dp(paddingDp), ctx.dp(paddingDp))
            elevation = ctx.dp(2).toFloat()
        }
    }

    fun createBadge(
        ctx: Context,
        text: String,
        bgColor: Int = JelajahinPalette.BLUE_SOFT,
        textColor: Int = JelajahinPalette.BLUE_PRIMARY
    ): TextView {
        return TextView(ctx).apply {
            this.text = text
            textSize = 11f
            setTypeface(null, Typeface.BOLD)
            setTextColor(textColor)
            background = roundedBox(bgColor, ctx.dp(50).toFloat())
            setPadding(ctx.dp(10), ctx.dp(4), ctx.dp(10), ctx.dp(4))
        }
    }

    fun createButton(
        ctx: Context,
        label: String,
        bgColor: Int = JelajahinPalette.BLUE_PRIMARY,
        textColor: Int = JelajahinPalette.WHITE,
        strokeColor: Int? = null,
        onClick: () -> Unit
    ): TextView {
        return TextView(ctx).apply {
            text = label
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            setTextColor(textColor)
            gravity = Gravity.CENTER
            background = roundedBox(
                fillColor = bgColor,
                radiusDp = ctx.dp(12).toFloat(),
                strokeColor = strokeColor,
                strokeWidthPx = if (strokeColor != null) ctx.dp(1) else 0
            )
            setPadding(ctx.dp(16), ctx.dp(13), ctx.dp(16), ctx.dp(13))
            setOnClickListener { onClick() }
        }
    }

    fun createInputField(
        ctx: Context,
        label: String,
        hint: String,
        initialValue: String = "",
        inputType: Int = InputType.TYPE_CLASS_TEXT,
        minLines: Int = 1
    ): Pair<LinearLayout, EditText> {
        val wrapper = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = ctx.dp(12)
            }
        }

        val tvLabel = TextView(ctx).apply {
            text = label
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.TEXT_DARK)
            setPadding(0, 0, 0, ctx.dp(6))
        }

        val editText = EditText(ctx).apply {
            this.hint = hint
            setText(initialValue)
            textSize = 14f
            setTextColor(JelajahinPalette.TEXT_DARK)
            setHintTextColor(JelajahinPalette.TEXT_MUTED)
            this.inputType = inputType
            this.minLines = minLines
            gravity = if (minLines > 1) Gravity.TOP or Gravity.START else Gravity.CENTER_VERTICAL
            background = roundedBox(
                fillColor = JelajahinPalette.BG_PAGE,
                radiusDp = ctx.dp(10).toFloat(),
                strokeColor = JelajahinPalette.BORDER,
                strokeWidthPx = ctx.dp(1)
            )
            setPadding(ctx.dp(14), ctx.dp(12), ctx.dp(14), ctx.dp(12))
        }

        wrapper.addView(tvLabel)
        wrapper.addView(editText)
        return Pair(wrapper, editText)
    }

    fun verticalSpace(ctx: Context, heightDp: Int): View {
        return View(ctx).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ctx.dp(heightDp)
            )
        }
    }
}