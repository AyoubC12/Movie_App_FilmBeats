package com.example.movie_app_filmbeat_charif

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.movie_app_filmbeat_charif.databinding.ItemEpisodeBinding
import com.example.movie_app_filmbeat_charif.models.EpisodeInfo

class EpisodeAdapter(
    private val userRatings: Map<Int, Float>,
    private val onRatingChanged: (EpisodeInfo, Float) -> Unit
) : ListAdapter<EpisodeInfo, EpisodeAdapter.ViewHolder>(DiffCallback) {

    class ViewHolder(val binding: ItemEpisodeBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemEpisodeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val episode = getItem(position)
        with(holder.binding) {
            tvEpisodeCode.text = episode.code
            tvEpisodeName.text = episode.name
            episodeTmdbRating.setRating(episode.rating)
            
            // Setup User Rating
            episodeUserRating.setRating(userRatings[episode.id] ?: 0f)
            episodeUserRating.setOnRatingChangeListener { rating ->
                onRatingChanged(episode, rating)
            }

            Glide.with(ivEpisodeStill.context)
                .load("https://image.tmdb.org/t/p/w300${episode.stillPath}")
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(ivEpisodeStill)
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<EpisodeInfo>() {
        override fun areItemsTheSame(oldItem: EpisodeInfo, newItem: EpisodeInfo) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: EpisodeInfo, newItem: EpisodeInfo) = oldItem == newItem
    }
}
