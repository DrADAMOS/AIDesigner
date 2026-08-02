package com.adamos.aidesigner.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.google.android.material.card.MaterialCardView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.adamos.aidesigner.R
import com.adamos.aidesigner.model.GarmentType

class GarmentAdapter(
    private val garmentTypes: List<GarmentType>,
    private val onGarmentSelected: (GarmentType) -> Unit
) : RecyclerView.Adapter<GarmentAdapter.GarmentViewHolder>() {

    private var selectedPosition = 0

    inner class GarmentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: MaterialCardView = itemView.findViewById(R.id.cardGarment)
        val tvName: TextView = itemView.findViewById(R.id.tvGarmentName)
        val tvDescription: TextView = itemView.findViewById(R.id.tvGarmentDesc)
        val ivIcon: ImageView = itemView.findViewById(R.id.ivGarmentIcon)
        val selectedIndicator: View = itemView.findViewById(R.id.selectedIndicator)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GarmentViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_garment, parent, false)
        return GarmentViewHolder(view)
    }

    override fun onBindViewHolder(holder: GarmentViewHolder, position: Int) {
        val garment = garmentTypes[position]
        val isSelected = position == selectedPosition

        holder.tvName.text = garment.displayName
        holder.tvDescription.text = garment.description

        // Set icon based on garment type
        val iconRes = getIconForGarment(garment)
        holder.ivIcon.setImageResource(iconRes)

        // Update selection state
        holder.selectedIndicator.visibility = if (isSelected) View.VISIBLE else View.GONE
        holder.cardView.strokeWidth = if (isSelected) 4 else 0
        holder.cardView.strokeColor = if (isSelected) {
            ContextCompat.getColor(holder.itemView.context, R.color.primary)
        } else {
            ContextCompat.getColor(holder.itemView.context, android.R.color.transparent)
        }
        holder.cardView.setCardBackgroundColor(
            if (isSelected) ContextCompat.getColor(holder.itemView.context, R.color.primary_light)
            else ContextCompat.getColor(holder.itemView.context, android.R.color.white)
        )

        holder.cardView.setOnClickListener {
            val previousPosition = selectedPosition
            selectedPosition = holder.adapterPosition
            notifyItemChanged(previousPosition)
            notifyItemChanged(selectedPosition)
            onGarmentSelected(garment)
        }
    }

    override fun getItemCount() = garmentTypes.size

    private fun getIconForGarment(garment: GarmentType): Int {
        // Return your drawable resources for each garment type
        // Using ic_shirt as a placeholder for all types since unique icons are not yet available
        return R.drawable.ic_shirt
    }

    fun setSelectedPosition(position: Int) {
        val previousPosition = selectedPosition
        selectedPosition = position
        notifyItemChanged(previousPosition)
        notifyItemChanged(selectedPosition)
    }
}