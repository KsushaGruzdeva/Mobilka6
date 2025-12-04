package com.example.firstapp.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.findNavController
import androidx.navigation.fragment.navArgs
import com.example.firstapp.User
import com.example.firstapp.databinding.FragmentSignInBinding

class SignInFragment : Fragment() {

    private var _binding: FragmentSignInBinding? = null
    private val binding: FragmentSignInBinding
        get() = _binding ?: throw RuntimeException()

    private val args: SignInFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSignInBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUserDataFromArgs()
        setupClickListeners()
    }

    private fun setupUserDataFromArgs() {
        args.user?.let { user ->
            if (user.username.isNotBlank()) {
                binding.username.setText(user.username)
            }
            if (user.password.isNotBlank()) {
                binding.password.setText(user.password)
            }
        }
    }

    private fun setupClickListeners() {
        binding.SingInBtm.setOnClickListener {
            val username = binding.username.text.toString()
            val password = binding.password.text.toString()

            if (validateRegistration(username, password)) {
                val user = User(username, "", password)
                navigateToHome(user)
            } else {
                Toast.makeText(requireContext(), "Check your data", Toast.LENGTH_SHORT).show()
            }
        }

        binding.SingUpBtm.setOnClickListener {
            navigateToSignUp()
        }
    }

    private fun navigateToHome(user: User) {
        val action = SignInFragmentDirections.actionSignInToHome(user = user)
        binding.root.findNavController().navigate(action)
    }

    private fun navigateToSignUp() {
        val action = SignInFragmentDirections.actionSignInToSignUp()
        binding.root.findNavController().navigate(action)
    }

    private fun validateRegistration(username: String, password: String): Boolean {
        return username.isNotBlank() && password.isNotBlank()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}