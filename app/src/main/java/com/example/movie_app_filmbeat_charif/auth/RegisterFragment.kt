package com.example.movie_app_filmbeat_charif.auth

import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.movie_app_filmbeat_charif.R
import com.example.movie_app_filmbeat_charif.databinding.FragmentRegisterBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!
    private lateinit var auth: FirebaseAuth

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        auth = FirebaseAuth.getInstance()

        setupRealTimeValidation()

        binding.ivBack.setOnClickListener { findNavController().navigateUp() }
        binding.tvLogin.setOnClickListener { findNavController().navigateUp() }
        binding.btnRegister.setOnClickListener { registerUser() }
    }

    private fun setupRealTimeValidation() {
        binding.etEmail.doAfterTextChanged {
            val email = it.toString()
            binding.tilEmail.error = if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                getString(R.string.error_invalid_email)
            } else null
        }

        binding.etPassword.doAfterTextChanged {
            val pass = it.toString()
            binding.tilPassword.error = if (pass.length < 6) {
                getString(R.string.error_password_short)
            } else null
        }

        binding.etConfirmPassword.doAfterTextChanged {
            val confirm = it.toString()
            binding.tilConfirmPassword.error = if (confirm != binding.etPassword.text.toString()) {
                getString(R.string.error_passwords_dont_match)
            } else null
        }
    }

    private fun registerUser() {
        val fullName = binding.etFullName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (fullName.isEmpty() || binding.tilEmail.error != null || 
            binding.tilPassword.error != null || binding.tilConfirmPassword.error != null) {
            Toast.makeText(requireContext(), "Please fix errors before proceeding", Toast.LENGTH_SHORT).show()
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        binding.btnRegister.isEnabled = false

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    val profileUpdates = UserProfileChangeRequest.Builder()
                        .setDisplayName(fullName)
                        .build()

                    user?.updateProfile(profileUpdates)?.addOnCompleteListener {
                        binding.progressBar.visibility = View.GONE
                        Toast.makeText(requireContext(), "Account created!", Toast.LENGTH_SHORT).show()
                        findNavController().navigate(R.id.action_registerFragment_to_mainActivity)
                        activity?.finish()
                    }
                } else {
                    binding.progressBar.visibility = View.GONE
                    binding.btnRegister.isEnabled = true
                    Toast.makeText(requireContext(), "Error: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}