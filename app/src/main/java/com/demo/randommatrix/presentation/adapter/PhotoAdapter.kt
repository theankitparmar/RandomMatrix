package com.demo.randommatrix.presentation.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.CircularProgressDrawable
import coil.load
import coil.request.CachePolicy
import com.demo.randommatrix.data.model.ApiItem
import com.demo.randommatrix.databinding.ItemPhotoBinding

/**
 * Adapter for displaying a list of APIs from APIS.guru in a RecyclerView.
 */
class PhotoAdapter(private var apiList: List<ApiItem>) :
    RecyclerView.Adapter<PhotoAdapter.ApiViewHolder>() {

    inner class ApiViewHolder(private val binding: ItemPhotoBinding) :
        RecyclerView.ViewHolder(binding.root) {
        
        fun bind(item: ApiItem) {
            binding.tvTitle.text = item.title
            binding.tvProvider.text = item.provider
            binding.tvDescription.text = item.description
            
            val circularProgressDrawable = CircularProgressDrawable(binding.root.context).apply {
                strokeWidth = 5f
                centerRadius = 30f
                start()
            }

            // Loading logo using Coil
            binding.ivLogo.load(item.logoUrl) {
                crossfade(true)
                placeholder(circularProgressDrawable)
                error(android.R.drawable.ic_menu_report_image)
                diskCachePolicy(CachePolicy.ENABLED)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ApiViewHolder {
        val binding = ItemPhotoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ApiViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ApiViewHolder, position: Int) {
        holder.bind(apiList[position])
    }

    override fun getItemCount(): Int = apiList.size

    fun updateData(newList: List<ApiItem>) {
        apiList = newList
        notifyDataSetChanged()
    }
}
