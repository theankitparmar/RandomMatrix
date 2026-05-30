package com.demo.randommatrix.presentation.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.demo.randommatrix.R
import com.demo.randommatrix.data.model.BoxState
import com.demo.randommatrix.data.model.MatrixBox
import com.demo.randommatrix.databinding.ItemMatrixBoxBinding

/**
 * RecyclerView adapter for the matrix grid.
 * Uses ListAdapter + DiffUtil for efficient, partial updates.
 */
class MatrixAdapter(
    private val onBoxClick: (Int) -> Unit
) : ListAdapter<MatrixBox, MatrixAdapter.BoxViewHolder>(BoxDiffCallback()) {

    var currentPhase: com.demo.randommatrix.data.model.GamePhase = com.demo.randommatrix.data.model.GamePhase.PHASE_1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BoxViewHolder {
        val binding = ItemMatrixBoxBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return BoxViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BoxViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class BoxViewHolder(
        private val binding: ItemMatrixBoxBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(box: MatrixBox) {
            val ctx = binding.root.context

            // -- Background color based on state --
            var bgColor = when (box.state) {
                BoxState.DEFAULT -> ContextCompat.getColor(ctx, R.color.box_default_bg)
                BoxState.GREEN   -> ContextCompat.getColor(ctx, R.color.box_green)
                BoxState.BLUE    -> ContextCompat.getColor(ctx, R.color.box_blue)
                BoxState.PURPLE  -> ContextCompat.getColor(ctx, R.color.box_purple)
                BoxState.YELLOW  -> ContextCompat.getColor(ctx, R.color.box_yellow)
            }

            // Override background if highlighted: use phase-wise color
            if (box.isHighlighted) {
                bgColor = when (currentPhase) {
                    com.demo.randommatrix.data.model.GamePhase.PHASE_1 -> ContextCompat.getColor(ctx, R.color.box_green)
                    com.demo.randommatrix.data.model.GamePhase.PHASE_2 -> ContextCompat.getColor(ctx, R.color.box_blue)
                    com.demo.randommatrix.data.model.GamePhase.PHASE_3 -> ContextCompat.getColor(ctx, R.color.box_yellow)
                }
            }

            binding.cardView.setCardBackgroundColor(bgColor)

            // -- Stroke/border: red when highlighted, gray otherwise --
            val strokeColor = if (box.isHighlighted) {
                ContextCompat.getColor(ctx, R.color.box_highlight_border)
            } else {
                ContextCompat.getColor(ctx, R.color.box_default_border)
            }
            val strokeWidth = if (box.isHighlighted) {
                ctx.resources.getDimensionPixelSize(R.dimen.border_highlighted)
            } else {
                ctx.resources.getDimensionPixelSize(R.dimen.border_default)
            }
            binding.cardView.strokeColor = strokeColor
            binding.cardView.strokeWidth = strokeWidth

            // -- Clickability: only the highlighted box responds --
            binding.cardView.isEnabled = box.isClickable
            binding.cardView.alpha = 1.0f  // Always fully opaque regardless of state

            binding.cardView.setOnClickListener {
                if (box.isClickable) onBoxClick(box.id)
            }
        }
    }

    /** DiffUtil so only changed cells re-bind — prevents full list flicker. */
    class BoxDiffCallback : DiffUtil.ItemCallback<MatrixBox>() {
        override fun areItemsTheSame(oldItem: MatrixBox, newItem: MatrixBox) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: MatrixBox, newItem: MatrixBox) =
            oldItem == newItem  // data class equals covers all fields
    }
}
