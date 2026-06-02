package com.example.wellnessapp.ui.mood

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.wellnessapp.R
import com.example.wellnessapp.databinding.FragmentMoodBinding
import com.example.wellnessapp.model.MoodEntry
import com.example.wellnessapp.util.DateUtils
import com.example.wellnessapp.util.EmojiUtils
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar

/**
 * MoodFragment – an elegant, interactive mood tracker.
 * Features: mood selection, notes, analytics, and mood history.
 */
class MoodFragment : Fragment() {

    private var _binding: FragmentMoodBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MoodViewModel by viewModels()

    private lateinit var moodAdapter: MoodAdapter
    private lateinit var notesAdapter: NotesAdapter
    private var selectedEmoji: String = EmojiUtils.DEFAULT_EMOJI
    private var moodIntensity: Float = 5f

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoodBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUI()
        observeViewModel()
    }

    private fun setupUI() {
        setupRecyclerView()
        setupEmojiSelection()
        setupClickListeners()
    }

    private fun setupRecyclerView() {
        moodAdapter = MoodAdapter(
            onDeleteClick = { mood -> showDeleteConfirmation(mood) },
            onEditClick = { mood -> showEditDialog(mood) }
        )
        notesAdapter = NotesAdapter()

        binding.notesRecyclerView.apply {
            adapter = notesAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }
    }

    private fun setupEmojiSelection() {
        val emojis = listOf(
            "😊", "😄", "😍", "😎", "😌", "🙂", "😢", "😠", "🤩", "😭", "🤪", "😴"
        )
        val container = binding.moodEmojisContainer
        container.removeAllViews()

        emojis.forEach { emoji ->
            val button = MaterialButton(requireContext()).apply {
                text = emoji
                textSize = 26f
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(8, 0, 8, 0) }
                background = ContextCompat.getDrawable(requireContext(), R.drawable.emoji_button_background)
                rippleColor = ContextCompat.getColorStateList(requireContext(), R.color.teal_200)
                setOnClickListener {
                    selectedEmoji = emoji
                    animateEmojiSelection(this)
                    updateEmojiSelection()
                }
            }
            container.addView(button)
        }
        updateEmojiSelection()
    }

    private fun animateEmojiSelection(button: MaterialButton) {
        button.animate().scaleX(1.3f).scaleY(1.3f).setDuration(150).withEndAction {
            button.animate().scaleX(1f).scaleY(1f).setDuration(150)
        }
    }

    private fun updateEmojiSelection() {
        for (i in 0 until binding.moodEmojisContainer.childCount) {
            val button = binding.moodEmojisContainer.getChildAt(i) as MaterialButton
            val isSelected = button.text.toString() == selectedEmoji
            button.setBackgroundColor(
                if (isSelected)
                    ContextCompat.getColor(requireContext(), R.color.teal_200)
                else
                    ContextCompat.getColor(requireContext(), android.R.color.transparent)
            )
        }
    }

    private fun setupClickListeners() = with(binding) {
        addMoodButton.setOnClickListener { addMoodEntry() }
        addNoteButton.setOnClickListener { showAddNoteDialog() }
        analyticsButton.setOnClickListener { navigateToAnalytics() }
    }

    private fun observeViewModel() {
        viewModel.moodEntries.observe(viewLifecycleOwner, Observer { entries ->
            updateMoodEntries(entries)
            updateEmptyState(entries.isEmpty())

            val notes = entries.filter { !it.note.isNullOrBlank() }
                .sortedByDescending { it.timestamp }
                .take(5)

            notesAdapter.submitList(notes)
            binding.noNotesText.visibility = if (notes.isEmpty()) View.VISIBLE else View.GONE
        })

        viewModel.errorMessage.observe(viewLifecycleOwner, Observer {
            it?.let {
                Snackbar.make(binding.root, it, Snackbar.LENGTH_LONG).show()
                viewModel.clearError()
            }
        })
    }

    private fun updateMoodEntries(entries: List<MoodEntry>) {
        binding.moodEntriesContainer.removeAllViews()
        entries.forEach { entry ->
            val moodView = LayoutInflater.from(requireContext())
                .inflate(R.layout.item_mood_entry, binding.moodEntriesContainer, false)

            moodView.findViewById<TextView>(R.id.mood_emoji).text = entry.emoji
            moodView.findViewById<TextView>(R.id.mood_date_time).text =
                "${DateUtils.formatDisplayDate(entry.timestamp)} • ${DateUtils.formatDisplayTime(entry.timestamp)}"
            moodView.findViewById<TextView>(R.id.mood_note).apply {
                text = entry.note
                visibility = if (entry.note.isNullOrBlank()) View.GONE else View.VISIBLE
            }

            moodView.findViewById<MaterialButton>(R.id.delete_button)
                .setOnClickListener { showDeleteConfirmation(entry) }

            moodView.findViewById<MaterialButton>(R.id.edit_button)
                .setOnClickListener { showEditDialog(entry) }

            binding.moodEntriesContainer.addView(moodView)
        }
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        binding.emptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.moodEntriesContainer.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    private fun addMoodEntry() {
        if (selectedEmoji.isBlank()) {
            Toast.makeText(requireContext(), "Please select a mood 😊", Toast.LENGTH_SHORT).show()
            return
        }

        viewModel.addMoodEntry(selectedEmoji, null, moodIntensity)
        Snackbar.make(binding.root, "Mood added successfully!", Snackbar.LENGTH_SHORT).show()

        selectedEmoji = EmojiUtils.DEFAULT_EMOJI
        updateEmojiSelection()
    }

    private fun showAddNoteDialog() {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_add_note, null)
        val noteInput = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.note_input)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Add a Note 📝")
            .setMessage("Write how you feel or what affected your mood today.")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val note = noteInput.text.toString().trim()
                if (note.isNotEmpty()) {
                    viewModel.addNote(note)
                    Snackbar.make(binding.root, "Note added!", Snackbar.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showEditDialog(entry: MoodEntry) {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_edit_mood, null)
        val editNoteInput = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.edit_note_input)
        editNoteInput.setText(entry.note ?: "")

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Edit Mood Note ✏️")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val newNote = editNoteInput.text.toString().trim()
                viewModel.updateMoodEntry(entry.id, newNote)
                Snackbar.make(binding.root, "Mood updated!", Snackbar.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDeleteConfirmation(entry: MoodEntry) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete Mood Entry 🗑️")
            .setMessage("Are you sure you want to delete this mood?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteMoodEntry(entry.id)
                Snackbar.make(binding.root, "Mood deleted", Snackbar.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun navigateToAnalytics() {
        findNavController().navigate(R.id.action_moodFragment_to_moodAnalyticsFragment)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
