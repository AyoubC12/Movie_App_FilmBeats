package com.example.movie_app_filmbeat_charif

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.movie_app_filmbeat_charif.databinding.ItemMovieBinding
import com.example.movie_app_filmbeat_charif.models.TmdbResult

class SearchAdapter(private val onItemClick: (TmdbResult) -> Unit) :
    ListAdapter<TmdbResult, SearchAdapter.ViewHolder>(DiffCallback) {

    class ViewHolder(val binding: ItemMovieBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMovieBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        with(holder.binding) {
            tvTitle.text = item.title
            tvYear.text = item.year
            ratingBar.rating = item.rating
            
            val typeEmoji = if (item.mediaType == "movie") "🎬 Film" else "📺 Série"
            tvGenre.text = typeEmoji

            Glide.with(ivPoster.context)
                .load("https://image.tmdb.org/t/p/w500${item.posterPath}")
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .into(ivPoster)

            root.setOnClickListener { onItemClick(item) }
            btnDetails.setOnClickListener { onItemClick(item) }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<TmdbResult>() {
        override fun areItemsTheSame(oldItem: TmdbResult, newItem: TmdbResult): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: TmdbResult, newItem: TmdbResult): Boolean {
            return oldItem == newItem
        }
    }
}
