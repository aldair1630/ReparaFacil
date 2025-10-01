package com.reparafacil.reparafacil.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.reparafacil.reparafacil.R

abstract class PaginatedAdapter<T : Any>(
    diffCallback: DiffUtil.ItemCallback<T>
) : ListAdapter<T, RecyclerView.ViewHolder>(diffCallback) {
    
    companion object {
        private const val TYPE_ITEM = 0
        private const val TYPE_LOADING = 1
        private const val TYPE_ERROR = 2
    }
    
    private var isLoading = false
    private var hasError = false
    private var errorMessage = ""
    
    var onLoadMore: (() -> Unit)? = null
    var onRetry: (() -> Unit)? = null
    
    override fun getItemCount(): Int {
        val baseCount = super.getItemCount()
        return when {
            isLoading -> baseCount + 1
            hasError -> baseCount + 1
            else -> baseCount
        }
    }
    
    override fun getItemViewType(position: Int): Int {
        return when {
            position < super.getItemCount() -> TYPE_ITEM
            isLoading -> TYPE_LOADING
            hasError -> TYPE_ERROR
            else -> TYPE_ITEM
        }
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            TYPE_ITEM -> createItemViewHolder(parent)
            TYPE_LOADING -> LoadingViewHolder.create(parent)
            TYPE_ERROR -> ErrorViewHolder.create(parent) { onRetry?.invoke() }
            else -> throw IllegalArgumentException("Unknown view type: $viewType")
        }
    }
    
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is LoadingViewHolder -> {
                // Loading view doesn't need binding
                onLoadMore?.invoke()
            }
            is ErrorViewHolder -> {
                holder.bind(errorMessage)
            }
            else -> {
                if (position < super.getItemCount()) {
                    bindItemViewHolder(holder, getItem(position), position)
                }
            }
        }
    }
    
    abstract fun createItemViewHolder(parent: ViewGroup): RecyclerView.ViewHolder
    abstract fun bindItemViewHolder(holder: RecyclerView.ViewHolder, item: T, position: Int)
    
    fun setLoading(loading: Boolean) {
        val wasLoading = isLoading
        isLoading = loading
        hasError = false
        
        if (wasLoading != loading) {
            if (loading) {
                notifyItemInserted(super.getItemCount())
            } else {
                notifyItemRemoved(super.getItemCount())
            }
        }
    }
    
    fun setError(error: String) {
        val wasError = hasError
        hasError = true
        isLoading = false
        errorMessage = error
        
        if (!wasError) {
            notifyItemInserted(super.getItemCount())
        } else {
            notifyItemChanged(super.getItemCount())
        }
    }
    
    fun clearError() {
        if (hasError) {
            hasError = false
            notifyItemRemoved(super.getItemCount())
        }
    }
    
    class LoadingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        companion object {
            fun create(parent: ViewGroup): LoadingViewHolder {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_loading, parent, false)
                return LoadingViewHolder(view)
            }
        }
    }
    
    class ErrorViewHolder(
        itemView: View,
        private val onRetry: () -> Unit
    ) : RecyclerView.ViewHolder(itemView) {
        
        private val errorText: TextView = itemView.findViewById(R.id.tvError)
        private val retryButton: View = itemView.findViewById(R.id.btnRetry)
        
        init {
            retryButton.setOnClickListener { onRetry() }
        }
        
        fun bind(message: String) {
            errorText.text = message
        }
        
        companion object {
            fun create(parent: ViewGroup, onRetry: () -> Unit): ErrorViewHolder {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_error, parent, false)
                return ErrorViewHolder(view, onRetry)
            }
        }
    }
}

// Specific adapter for guides
class GuidesAdapter(
    private val onItemClick: (GuideItem) -> Unit
) : PaginatedAdapter<GuideItem>(GuidesDiffCallback()) {
    
    override fun createItemViewHolder(parent: ViewGroup): RecyclerView.ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_guide, parent, false)
        return GuideViewHolder(view, onItemClick)
    }
    
    override fun bindItemViewHolder(holder: RecyclerView.ViewHolder, item: GuideItem, position: Int) {
        (holder as GuideViewHolder).bind(item)
    }
    
    class GuideViewHolder(
        itemView: View,
        private val onItemClick: (GuideItem) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {
        
        private val titleText: TextView = itemView.findViewById(R.id.tvGuideTitle)
        private val descriptionText: TextView = itemView.findViewById(R.id.tvGuideDescription)
        
        fun bind(guide: GuideItem) {
            titleText.text = guide.title
            descriptionText.text = guide.description
            itemView.setOnClickListener { onItemClick(guide) }
        }
    }
}

class GuidesDiffCallback : DiffUtil.ItemCallback<GuideItem>() {
    override fun areItemsTheSame(oldItem: GuideItem, newItem: GuideItem): Boolean {
        return oldItem.id == newItem.id
    }
    
    override fun areContentsTheSame(oldItem: GuideItem, newItem: GuideItem): Boolean {
        return oldItem == newItem
    }
}

data class GuideItem(
    val id: String,
    val title: String,
    val description: String,
    val content: String = "",
    val category: String = "",
    val difficulty: String = "Beginner",
    val estimatedTime: String = "5 min"
)