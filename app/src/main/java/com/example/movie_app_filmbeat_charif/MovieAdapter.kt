package com.example.movie_app_filmbeat_charif

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.movie_app_filmbeat_charif.databinding.ItemMovieBinding
import com.example.movie_app_filmbeat_charif.models.Movie

class MovieAdapter(
    private val movies: List<Movie>,
    private val onMovieClick: (Movie) -> Unit
) : RecyclerView.Adapter<MovieAdapter.MovieViewHolder>() {

    class MovieViewHolder(val binding: ItemMovieBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val binding = ItemMovieBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MovieViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        val movie = movies[position]
        holder.binding.apply {
            tvTitle.text = movie.title
            tvGenre.text = movie.genre
            tvRating.text = movie.rating.toString()
            tvYear.text = movie.year

            Glide.with(ivPoster.context)
                .load(movie.posterUrl)
                .centerCrop()
                .into(ivPoster)

            root.setOnClickListener { onMovieClick(movie) }
            btnDetails.setOnClickListener { onMovieClick(movie) }
        }
    }

    override fun getItemCount() = movies.size
}