package com.example.movie_app_filmbeat_charif

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.movie_app_filmbeat_charif.databinding.ItemSeasonBinding
import com.example.movie_app_filmbeat_charif.models.EpisodeInfo
import com.example.movie_app_filmbeat_charif.models.SeasonInfo

class SeasonAdapter(
    private val onSeasonExpand: (SeasonInfo) -> Unit,
    private val episodeRatings: Map<Int, Float>,
    private val onEpisodeRatingChanged: (EpisodeInfo, Float) -> Unit
) : ListAdapter<SeasonInfo, SeasonAdapter.ViewHolder>(DiffCallback) {

    private val expandedSeasons = mutableSetOf<Int>()
    private val seasonEpisodes = mutableMapOf<Int, List<EpisodeInfo>>()

    class ViewHolder(val binding: ItemSeasonBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSeasonBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val season = getItem(position)
        with(holder.binding) {
            tvSeasonName.text = season.name
            tvEpisodeCount.text = "${season.episodeCount} épisodes"
            
            Glide.with(ivSeasonPoster.context)
                .load("https://image.tmdb.org/t/p/w200${season.posterPath}")
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(ivSeasonPoster)

            val isExpanded = expandedSeasons.contains(season.seasonNumber)
            rvEpisodes.visibility = if (isExpanded) View.VISIBLE else View.GONE
            ivExpand.rotation = if (isExpanded) 180f else 0f

            cardSeason.setOnClickListener {
                if (isExpanded) {
                    expandedSeasons.remove(season.seasonNumber)
                } else {
                    expandedSeasons.add(season.seasonNumber)
                    onSeasonExpand(season)
                }
                notifyItemChanged(position)
            }

            if (isExpanded) {
                val episodes = seasonEpisodes[season.seasonNumber] ?: emptyList()
                val episodeAdapter = EpisodeAdapter(episodeRatings, onEpisodeRatingChanged)
                rvEpisodes.layoutManager = LinearLayoutManager(root.context)
                rvEpisodes.adapter = episodeAdapter
                episodeAdapter.submitList(episodes)
            }
        }
    }

    fun setEpisodesForSeason(seasonNumber: Int, episodes: List<EpisodeInfo>) {
        seasonEpisodes[seasonNumber] = episodes
        val position = currentList.indexOfFirst { it.seasonNumber == seasonNumber }
        if (position != -1) {
            notifyItemChanged(position)
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<SeasonInfo>() {
        override fun areItemsTheSame(oldItem: SeasonInfo, newItem: SeasonInfo) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: SeasonInfo, newItem: SeasonInfo) = oldItem == newItem
    }
}
