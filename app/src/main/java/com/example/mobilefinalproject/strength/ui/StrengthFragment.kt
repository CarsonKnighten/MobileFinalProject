package com.example.mobilefinalproject.strength.ui

import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.LinearLayout
import android.widget.ScrollView
import androidx.annotation.LayoutRes
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.navigation.fragment.findNavController
import com.example.mobilefinalproject.R
import com.example.mobilefinalproject.strength.domain.StrengthData
import com.example.mobilefinalproject.strength.domain.exerciseKey
import com.google.android.material.dialog.MaterialAlertDialogBuilder

abstract class StrengthFragment(@LayoutRes layout: Int = R.layout.strength_screen) : Fragment(layout) {
    // Leaving the feature through the app navigation still lets the user resume the draft.
    protected val viewModel: StrengthViewModel by activityViewModels()
    protected val content: LinearLayout get() = requireView().findViewById(R.id.strength_content)
    private val scroll: ScrollView get() = requireView().findViewById(R.id.strength_scroll)
    protected val data get() = viewModel.data.value

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        content.textLine("Loading strength training…")
        viewModel.data.observe(viewLifecycleOwner) { redraw(it) }
        viewModel.error.observe(viewLifecycleOwner) { message ->
            if (message == null) return@observe
            if (data == null) {
                content.removeAllViews()
                content.textLine(message)
                content.button("Retry") { viewModel.refresh() }
            } else {
                message(message)
            }
            viewModel.clearError()
        }
    }

    protected abstract fun render(data: StrengthData)

    protected fun redraw(data: StrengthData? = this.data) {
        if (data == null) return
        val viewport = scroll
        val y = viewport.scrollY
        content.removeAllViews()
        render(data)
        viewport.post { if (viewport.isAttachedToWindow) viewport.scrollTo(0, y) }
    }

    protected fun go(destination: Int, args: Bundle? = null) {
        if (!isResumed) return
        hideKeyboard()
        findNavController().navigate(destination, args)
    }

    protected fun back() {
        if (!isResumed) return
        hideKeyboard()
        findNavController().popBackStack()
    }

    protected fun whenVisible(action: () -> Unit): () -> Unit {
        val owner = viewLifecycleOwner
        return { if (owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) action() }
    }

    protected fun validate(action: () -> Unit) {
        try {
            action()
        } catch (error: IllegalArgumentException) {
            message(error.message ?: "Check the values you entered.")
        }
    }

    protected fun message(text: String) {
        MaterialAlertDialogBuilder(requireContext()).setMessage(text)
            .setPositiveButton("OK", null).show()
    }

    protected fun confirm(title: String, text: String, actionLabel: String, action: () -> Unit) {
        MaterialAlertDialogBuilder(requireContext()).setTitle(title).setMessage(text)
            .setNegativeButton("Cancel", null).setPositiveButton(actionLabel) { _, _ -> action() }.show()
    }

    protected fun LinearLayout.exerciseEntry(
        current: String, onChange: (String) -> Unit, showFavorites: Boolean = true, onAdd: (String) -> Unit
    ) {
        val name = field("Exercise name", current, limit = 160)
        name.doAfterTextChanged { onChange(it.toString()) }
        button("Add Exercise") {
            validate {
                onAdd(name.text.toString())
                hideKeyboard()
                redraw()
            }
        }
        if (!showFavorites) return
        button("Favorite Exercises") {
            val favorites = data?.favorites.orEmpty()
            val dialog = MaterialAlertDialogBuilder(context).setTitle("Favorite Exercises")
            if (favorites.isEmpty()) {
                dialog.setMessage("Your saved favorites will appear here. Add an exercise, then tap Add to Favorites.")
            } else {
                dialog.setItems(favorites.toTypedArray()) { _, position ->
                    validate {
                        onAdd(favorites[position])
                        hideKeyboard()
                        redraw()
                    }
                }
            }
            dialog.setNegativeButton("Close", null).show()
        }
    }

    protected fun LinearLayout.favoriteButton(name: String, favorites: List<String>) {
        val favorite = favorites.any { exerciseKey(it) == exerciseKey(name) }
        button(if (favorite) "Remove from Favorites" else "Add to Favorites") {
            viewModel.setFavorite(name, !favorite)
        }.contentDescription =
            if (favorite) "Remove $name from favorites" else "Add $name to favorites"
    }

    protected fun hideKeyboard() {
        val input = requireContext().getSystemService(InputMethodManager::class.java)
        input.hideSoftInputFromWindow(requireView().windowToken, 0)
    }
}

internal const val RECORD_ID = "id"
internal const val IS_SUMMARY = "summary"

internal fun recordArgs(id: String, summary: Boolean = false): Bundle = Bundle().apply {
    putString(RECORD_ID, id)
    if (summary) putBoolean(IS_SUMMARY, true)
}
