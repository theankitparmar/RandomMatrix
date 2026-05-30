package com.demo.randommatrix.presentation.ui.custom

import android.content.Context
import android.util.AttributeSet
import com.google.android.material.card.MaterialCardView

/**
 * A MaterialCardView that always maintains a 1:1 aspect ratio (Square).
 * It uses the measured width to set its height.
 */
class SquareCardView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = com.google.android.material.R.attr.materialCardViewStyle
) : MaterialCardView(context, attrs, defStyleAttr) {

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        // Use the width for both dimensions to ensure it's square
        super.onMeasure(widthMeasureSpec, widthMeasureSpec)
    }
}
