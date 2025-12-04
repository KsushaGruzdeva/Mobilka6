package com.example.firstapp.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.firstapp.CharacterViewModel
import com.example.firstapp.DisneyCharacterAdapter
import com.example.firstapp.R
import com.example.firstapp.databinding.FragmentHomeBinding


class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding: FragmentHomeBinding
        get() = _binding ?: throw RuntimeException()
    private val args: HomeFragmentArgs by navArgs()

    private lateinit var viewModel: CharacterViewModel
    private val adapter = DisneyCharacterAdapter()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val user = args.user
        binding.welcome.text = "Welcome, ${user.username}!"

        binding.LogOut.setOnClickListener {
            findNavController().navigate(R.id.action_home_back_to_onBoard)
        }

        binding.Settings.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_settingsFragment)
        }
        setup()
    }

    private fun setup() {
        binding.charactersRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.charactersRecyclerView.adapter = adapter

        viewModel = ViewModelProvider(this)[CharacterViewModel::class.java]

        viewModel.characters.observe(viewLifecycleOwner) { characters ->
            adapter.submitList(characters)
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        }

        Log.d("TAG", "homeFragment start load character")

        viewModel.loadCharacters()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}