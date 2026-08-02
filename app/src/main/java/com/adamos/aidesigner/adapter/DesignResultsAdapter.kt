package com.adamos.aidesigner.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.adamos.aidesigner.R
import com.adamos.aidesigner.databinding.ItemDesignResultBinding
import com.adamos.aidesigner.model.DesignResult

class DesignResultsAdapter(
    private val onClick: (DesignResult) -> Unit,
    private val onFavorite: (DesignResult) -> Unit,
    private val onSave: (DesignResult) -> Unit
) : ListAdapter<DesignResult, DesignResultsAdapter.ViewHolder>(DesignDiffCallback()) {

    inner class ViewHolder(val binding: ItemDesignResultBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemDesignResultBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val design = getItem(position)

        // Clear previous image to avoid flickering during list updates
        Glide.with(holder.itemView.context).clear(holder.binding.ivDesign)

        Glide.with(holder.itemView.context)
            .load(design.imageUrl)
            .placeholder(R.drawable.placeholder_design)
            .error(R.drawable.ic_error)
            .transition(DrawableTransitionOptions.withCrossFade())
            .diskCacheStrategy(com.bumptech.glide.load.engine.DiskCacheStrategy.ALL)
            .centerCrop()
            .into(holder.binding.ivDesign)

        holder.binding.tvGarmentLabel.text = design.garmentType.displayName

        holder.binding.btnFavorite.setImageResource(
            if (design.isFavorite) R.drawable.ic_favorite_filled
            else R.drawable.ic_favorite_outline
        )

        holder.binding.btnFavorite.setOnClickListener { onFavorite(design) }
        holder.binding.btnSave.setOnClickListener { onSave(design) }
        holder.binding.root.setOnClickListener { onClick(design) }
    }

    class DesignDiffCallback : DiffUtil.ItemCallback<DesignResult>() {
        override fun areItemsTheSame(oldItem: DesignResult, newItem: DesignResult) =
            oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: DesignResult, newItem: DesignResult) =
            oldItem == newItem
    }
}
