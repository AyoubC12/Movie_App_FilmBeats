package com.example.movie_app_filmbeat_charif

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.movie_app_filmbeat_charif.databinding.ActivityAuthBinding

class AuthActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAuthBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}