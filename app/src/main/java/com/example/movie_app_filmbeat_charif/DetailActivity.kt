package com.example.movie_app_filmbeat_charif

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.movie_app_filmbeat_charif.databinding.ActivityDetailBinding
import com.example.movie_app_filmbeat_charif.models.AppDatabase
import com.example.movie_app_filmbeat_charif.models.Movie
import com.example.movie_app_filmbeat_charif.network.MainRepository
import com.example.movie_app_filmbeat_charif.network.RetrofitInstance

class DetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailBinding
    private lateinit var viewModel: DetailViewModel
    private lateinit var seasonAdapter: SeasonAdapter
    private var currentMediaId: Int = -1
    private var currentMediaType: String = "movie"
    private var currentMovie: Movie? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val database = AppDatabase.getDatabase(this)
        val repository = MainRepository(RetrofitInstance.api, database.searchHistoryDao())
        val factory = DetailViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[DetailViewModel::class.java]

        currentMovie = intent.getSerializableExtra("movie") as? Movie
        currentMovie?.let { 
            currentMediaId = it.id
            currentMediaType = if (it.genre.contains("Série", true)) "tv" else "movie"
            setupGeneralUI(it)
            setupRatingLogic()
            if (currentMediaType == "tv") {
                setupTvLogic()
            }
        }

        binding.btnAskAI.setOnClickListener {
            val intent = Intent(this, ChatActivity::class.java)
            intent.putExtra("movie", currentMovie)
            startActivity(intent)
        }

        // Entrance animation
        val slideUp = AnimationUtils.loadAnimation(this, android.R.anim.fade_in)
        binding.root.startAnimation(slideUp)
    }

    private fun setupGeneralUI(movie: Movie) {
        binding.apply {
            tvTitle.text = movie.title
            tvInfo.text = "${movie.year} • ${movie.genre}"
            tvDescription.text = movie.description
            
            // TMDB Rating View (indicator only)
            tmdbRatingView.setRating((movie.rating / 2).toFloat())
            tvTmdbScore.text = String.format("%.1f/5", movie.rating / 2)

            Glide.with(this@DetailActivity).load(movie.posterUrl).into(ivPoster)
            Glide.with(this@DetailActivity).load(movie.bannerUrl).into(ivBanner)
        }
    }

    private fun setupRatingLogic() {
        viewModel.loadMediaRating(currentMediaId, currentMediaType)
        
        viewModel.userMediaRating.observe(this) { rating ->
            rating?.let { binding.userRatingView.setRating(it) }
        }

        binding.btnSaveRating.setOnClickListener {
            val rating = binding.userRatingView.getRating()
            viewModel.saveMediaRating(currentMediaId, currentMediaType, rating)
            Toast.makeText(this, "Note sauvegardée : $rating étoiles", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupTvLogic() {
        binding.llTvSections.visibility = View.VISIBLE
        
        seasonAdapter = SeasonAdapter(
            onSeasonExpand = { season ->
                viewModel.loadSeasonDetails(currentMediaId, season.seasonNumber)
            },
            episodeRatings = emptyMap(), // Will be updated by observer
            onEpisodeRatingChanged = { episode, rating ->
                viewModel.saveEpisodeRating(currentMediaId, episode.id, rating)
            }
        )

        binding.rvSeasons.apply {
            layoutManager = LinearLayoutManager(this@DetailActivity)
            adapter = seasonAdapter
        }

        viewModel.loadTvDetails(currentMediaId)

        viewModel.tvDetails.observe(this) { tv ->
            seasonAdapter.submitList(tv.seasons)
        }

        viewModel.seasonDetails.observe(this) { (seasonNumber, episodes) ->
            seasonAdapter.setEpisodesForSeason(seasonNumber, episodes)
        }

        viewModel.episodeRatings.observe(this) { ratings ->
            // Update average
            if (ratings.isNotEmpty()) {
                val avg = ratings.values.average()
                binding.tvAvgEpisodeRating.text = String.format("Moyenne de vos épisodes : %.1f/5", avg)
                binding.tvAvgEpisodeRating.visibility = View.VISIBLE
            }
        }
    }
}
