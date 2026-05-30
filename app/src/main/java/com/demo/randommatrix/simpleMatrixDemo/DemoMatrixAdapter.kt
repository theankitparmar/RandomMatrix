package com.demo.randommatrix.simpleMatrixDemo

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.demo.randommatrix.R
import com.demo.randommatrix.databinding.ItemMatrixBoxBinding

/**
 * A simple RecyclerView Adapter for the demo.
 * Uses a basic List instead of ListAdapter/DiffUtil to keep it "interview-style" simple.
 */
class DemoMatrixAdapter(
    private var items: List<DemoMatrixBox>,
    private val onBoxClick: (Int) -> Unit
) : RecyclerView.Adapter<DemoMatrixAdapter.DemoViewHolder>() {

    var currentPhase: GamePhase = GamePhase.PHASE_1

    fun updateData(newItems: List<DemoMatrixBox>) {
        this.items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DemoViewHolder {
        val binding = ItemMatrixBoxBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return DemoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DemoViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class DemoViewHolder(private val binding: ItemMatrixBoxBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(box: DemoMatrixBox) {
            val context = binding.root.context

            // Set background color based on state
            var bgColor = when (box.state) {
                BoxState.DEFAULT -> ContextCompat.getColor(context, R.color.box_default_bg)
                BoxState.GREEN -> ContextCompat.getColor(context, R.color.box_green)
                BoxState.BLUE -> ContextCompat.getColor(context, R.color.box_blue)
                BoxState.YELLOW -> ContextCompat.getColor(context, R.color.box_yellow)
            }

            // Override background if highlighted: use phase-wise color
            if (box.isHighlighted) {
                bgColor = when (currentPhase) {
                    GamePhase.PHASE_1 -> ContextCompat.getColor(context, R.color.box_green)
                    GamePhase.PHASE_2 -> ContextCompat.getColor(context, R.color.box_blue)
                    GamePhase.PHASE_3 -> ContextCompat.getColor(context, R.color.box_yellow)
                }
            }

            binding.cardView.setCardBackgroundColor(bgColor)

            // Highlight border if active
            if (box.isHighlighted) {
                binding.cardView.strokeColor = ContextCompat.getColor(context, R.color.box_highlight_border)
                binding.cardView.strokeWidth = context.resources.getDimensionPixelSize(R.dimen.border_highlighted)
            } else {
                binding.cardView.strokeColor = ContextCompat.getColor(context, R.color.box_default_border)
                binding.cardView.strokeWidth = context.resources.getDimensionPixelSize(R.dimen.border_default)
            }

            binding.root.setOnClickListener {
                if (box.isHighlighted) {
                    onBoxClick(box.id)
                }
            }
        }
    }
}
