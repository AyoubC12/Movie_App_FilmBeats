package com.example.movie_app_filmbeat_charif

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.movie_app_filmbeat_charif.databinding.ActivityChatBinding
import com.example.movie_app_filmbeat_charif.models.ChatMessage
import com.example.movie_app_filmbeat_charif.models.Movie
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.launch
import java.util.*

class ChatActivity : AppCompatActivity() {
    private lateinit var binding: ActivityChatBinding
    private lateinit var chatAdapter: ChatAdapter
    private var speechRecognizer: SpeechRecognizer? = null
    private lateinit var generativeModel: GenerativeModel
    private var currentMovie: Movie? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        @Suppress("DEPRECATION")
        currentMovie = intent.getSerializableExtra("movie") as? Movie
        
        setupGemini()
        setupUI()
        setupSpeechRecognizer()

        // Message de bienvenue
        if (currentMovie != null) {
            addBotMessage("Bonjour ! Je vois que vous regardez '${currentMovie?.title}'. Comment puis-je vous aider sur ce titre ?")
        } else {
            addBotMessage("Bonjour ! Je suis FilmBot. Quel film ou série souhaitez-vous découvrir aujourd'hui ?")
        }
    }

    private fun setupGemini() {
        generativeModel = GenerativeModel(
            modelName = "gemini-1.5-flash", 
            apiKey = BuildConfig.GEMINI_API_KEY
        )
    }

    private fun setupUI() {
        chatAdapter = ChatAdapter()
        binding.rvChat.apply {
            layoutManager = LinearLayoutManager(this@ChatActivity)
            adapter = chatAdapter
        }

        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.btnSend.setOnClickListener {
            val text = binding.etMessage.text.toString().trim()
            if (text.isNotEmpty()) sendMessage(text)
        }

        binding.btnMic.setOnClickListener { checkAudioPermission() }

        // Suggestions rapides
        binding.chipSimilar.setOnClickListener { sendMessage("Peux-tu me conseiller des films similaires à '${currentMovie?.title ?: "ce film"}' ?") }
        binding.chipRate.setOnClickListener { sendMessage("Quelle est ta note critique pour '${currentMovie?.title ?: "ce film"}' ?") }
        binding.chipPlot.setOnClickListener { sendMessage("Explique-moi l'intrigue de '${currentMovie?.title ?: "ce film"}' en 3 phrases.") }
        binding.chipActors.setOnClickListener { sendMessage("Qui est au casting de '${currentMovie?.title ?: "ce film"}' ?") }
    }

    private fun sendMessage(userText: String) {
        chatAdapter.addMessage(ChatMessage(userText, true))
        binding.etMessage.text.clear()
        binding.rvChat.smoothScrollToPosition(chatAdapter.itemCount - 1)
        generateResponse(userText)
    }

    private fun generateResponse(prompt: String) {
        binding.llTypingIndicator.visibility = View.VISIBLE
        
        val systemPrompt = "Tu es FilmBot, un assistant expert cinéma. " +
                "Sois concis, passionné et réponds toujours en français."
        
        val context = if (currentMovie != null) {
            "Contexte : L'utilisateur regarde '${currentMovie?.title}' (${currentMovie?.year}). " +
            "Synopsis : ${currentMovie?.description}."
        } else ""

        lifecycleScope.launch {
            try {
                val fullPrompt = "$systemPrompt\n$context\nUtilisateur: $prompt"
                val response = generativeModel.generateContent(fullPrompt)
                val responseText = response.text ?: "Oups, j'ai perdu ma connexion avec Hollywood..."
                
                binding.llTypingIndicator.visibility = View.GONE
                addBotMessage(responseText)
            } catch (e: Exception) {
                binding.llTypingIndicator.visibility = View.GONE
                addBotMessage("Erreur : ${e.localizedMessage}. Vérifiez votre clé API Gemini.")
            }
        }
    }

    private fun addBotMessage(text: String) {
        chatAdapter.addMessage(ChatMessage(text, false))
        binding.rvChat.smoothScrollToPosition(chatAdapter.itemCount - 1)
    }

    private fun setupSpeechRecognizer() {
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                Toast.makeText(this@ChatActivity, "Écoute en cours...", Toast.LENGTH_SHORT).show()
            }
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) binding.etMessage.setText(matches[0])
            }
            override fun onError(error: Int) { 
                if (error != SpeechRecognizer.ERROR_NO_MATCH) {
                    Toast.makeText(this@ChatActivity, "Erreur vocale", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
    }

    private fun checkAudioPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 102)
        } else startListening()
    }

    private fun startListening() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.FRANCE)
        }
        speechRecognizer?.startListening(intent)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 102 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startListening()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        speechRecognizer?.destroy()
    }
}
