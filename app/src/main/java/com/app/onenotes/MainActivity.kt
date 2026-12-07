package com.app.onenotes

import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.core.graphics.ColorUtils
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var subtitleCount: TextView
    private lateinit var searchInput: EditText
    private lateinit var columnsContainer: LinearLayout
    private lateinit var emptyState: TextView
    private lateinit var viewModeBtn: TextView

    private var selectedCategory = "Semua"
    private var searchQuery = ""
    private var isGridMode = true

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val root = CoordinatorLayout(this).apply {
            setBackgroundColor(if (isDarkMode()) Color.parseColor("#0F1115") else Color.parseColor("#F4F6F9"))
        }

        val mainScroll = ScrollView(this).apply {
            isFillViewport = true
        }

        val contentBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(24), dp(18), dp(96))
        }

        ViewCompat.setOnApplyWindowInsetsListener(contentBox) { v, insets ->
            val sys = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(dp(18), sys.top + dp(20), dp(18), sys.bottom + dp(96))
            insets
        }

        // One UI Large Header
        val headerBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(4), dp(14), dp(4), dp(16))
        }

        val headerTitle = TextView(this).apply {
            text = "Semua catatan"
            textSize = 32f
            setTypeface(null, Typeface.BOLD)
            setTextColor(if (isDarkMode()) Color.WHITE else Color.parseColor("#111318"))
        }

        subtitleCount = TextView(this).apply {
            text = "0 catatan"
            textSize = 14f
            setTextColor(Color.parseColor("#7A828E"))
        }

        headerBox.addView(headerTitle)
        headerBox.addView(subtitleCount)
        contentBox.addView(headerBox)

        // Search + Grid/List Toggle Row
        val searchRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val searchCard = MaterialCardView(this).apply {
            radius = dp(24).toFloat()
            cardElevation = 0f
            setCardBackgroundColor(if (isDarkMode()) Color.parseColor("#1C1F26") else Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        searchInput = EditText(this).apply {
            hint = "Cari judul atau isi catatan..."
            textSize = 15f
            background = null
            setPadding(dp(18), dp(12), dp(18), dp(12))
            setTextColor(if (isDarkMode()) Color.WHITE else Color.BLACK)
            setHintTextColor(Color.parseColor("#8A93A0"))
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    searchQuery = s?.toString()?.trim().orEmpty()
                    renderNotes()
                }
                override fun afterTextChanged(s: Editable?) {}
            })
        }
        searchCard.addView(searchInput)

        viewModeBtn = TextView(this).apply {
            text = "Grid"
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#1B6EF3"))
            setPadding(dp(14), dp(10), dp(10), dp(10))
            setOnClickListener {
                isGridMode = !isGridMode
                text = if (isGridMode) "Grid" else "List"
                renderNotes()
            }
        }

        searchRow.addView(searchCard)
        searchRow.addView(viewModeBtn)
        contentBox.addView(searchRow)

        // Category Chips
        val chipScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            setPadding(0, dp(10), 0, dp(10))
        }
        val chipGroup = ChipGroup(this).apply {
            isSingleSelection = true
            isSelectionRequired = true
        }
        val categories = listOf("Semua", "Pribadi", "Kerja", "Ide", "Penting")
        for (cat in categories) {
            val chip = Chip(this).apply {
                text = cat
                isCheckable = true
                isChecked = (cat == "Semua")
                setOnClickListener {
                    selectedCategory = cat
                    renderNotes()
                }
            }
            chipGroup.addView(chip)
        }
        chipScroll.addView(chipGroup)
        contentBox.addView(chipScroll)

        // Empty State
        emptyState = TextView(this).apply {
            text = "Belum ada catatan.\nKetuk tombol + di kanan bawah untuk mulai menulis."
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#8A93A0"))
            setPadding(dp(20), dp(60), dp(20), dp(20))
            visibility = View.GONE
        }
        contentBox.addView(emptyState)

        // Notes Columns Container
        columnsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        contentBox.addView(columnsContainer)

        mainScroll.addView(contentBox)
        root.addView(mainScroll, CoordinatorLayout.LayoutParams(
            CoordinatorLayout.LayoutParams.MATCH_PARENT,
            CoordinatorLayout.LayoutParams.MATCH_PARENT
        ))

        // Floating Action Button
        val fab = FloatingActionButton(this).apply {
            setImageResource(android.R.drawable.ic_input_add)
            setColorFilter(Color.WHITE)
            setOnClickListener {
                startActivity(Intent(this@MainActivity, EditorActivity::class.java))
            }
        }
        val fabParams = CoordinatorLayout.LayoutParams(
            CoordinatorLayout.LayoutParams.WRAP_CONTENT,
            CoordinatorLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.END
            setMargins(dp(20), dp(20), dp(22), dp(28))
        }
        root.addView(fab, fabParams)

        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        renderNotes()
    }

    private fun renderNotes() {
        val allNotes = NoteRepository.getAll(this)
        val filtered = allNotes.filter { note ->
            val matchCat = selectedCategory == "Semua" || note.category == selectedCategory
            val matchQuery = searchQuery.isEmpty() ||
                note.title.contains(searchQuery, ignoreCase = true) ||
                note.content.contains(searchQuery, ignoreCase = true) ||
                note.checklist.any { it.text.contains(searchQuery, ignoreCase = true) }
            matchCat && matchQuery
        }

        subtitleCount.text = "${filtered.size} catatan"
        columnsContainer.removeAllViews()

        if (filtered.isEmpty()) {
            emptyState.visibility = View.VISIBLE
            return
        }
        emptyState.visibility = View.GONE

        if (isGridMode) {
            val leftCol = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginEnd = dp(6)
                }
            }
            val rightCol = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginStart = dp(6)
                }
            }
            filtered.forEachIndexed { index, note ->
                val card = buildNoteCard(note)
                if (index % 2 == 0) leftCol.addView(card) else rightCol.addView(card)
            }
            columnsContainer.addView(leftCol)
            columnsContainer.addView(rightCol)
        } else {
            val singleCol = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }
            filtered.forEach { singleCol.addView(buildNoteCard(it)) }
            columnsContainer.addView(singleCol)
        }
    }

    private fun buildNoteCard(note: NoteItem): View {
        val card = MaterialCardView(this).apply {
            radius = dp(20).toFloat()
            cardElevation = dp(1).toFloat()
            strokeWidth = dp(1)
            strokeColor = if (isDarkMode()) Color.parseColor("#2A2F3A") else Color.parseColor("#E3E7EE")
            setCardBackgroundColor(adaptCardColor(note.colorHex))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(12)
            }
        }

        val inner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }

        val titleText = TextView(this).apply {
            val pinPrefix = if (note.pinned) "📌 " else ""
            text = pinPrefix + note.title.ifBlank { "Tanpa judul" }
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
            setTextColor(if (isDarkMode()) Color.WHITE else Color.parseColor("#161920"))
        }
        inner.addView(titleText)

        if (note.content.isNotBlank()) {
            val bodyPreview = TextView(this).apply {
                text = note.content
                textSize = 14f
                maxLines = 5
                ellipsize = TextUtils.TruncateAt.END
                setPadding(0, dp(6), 0, 0)
                setTextColor(if (isDarkMode()) Color.parseColor("#C7CDD8") else Color.parseColor("#474E5A"))
            }
            inner.addView(bodyPreview)
        }

        if (note.checklist.isNotEmpty()) {
            val done = note.checklist.count { it.checked }
            val checkBadge = TextView(this).apply {
                text = "☑ $done/${note.checklist.size} tugas selesai"
                textSize = 12f
                setPadding(0, dp(6), 0, 0)
                setTextColor(Color.parseColor("#1B6EF3"))
            }
            inner.addView(checkBadge)
        }

        val fmt = SimpleDateFormat("dd MMM, HH:mm", Locale("id", "ID"))
        val metaText = TextView(this).apply {
            text = "${note.category} • ${fmt.format(Date(note.updatedAt))}"
            textSize = 11f
            setPadding(0, dp(10), 0, 0)
            setTextColor(Color.parseColor("#7D8592"))
        }
        inner.addView(metaText)

        card.addView(inner)

        card.setOnClickListener {
            val intent = Intent(this, EditorActivity::class.java)
            intent.putExtra("NOTE_ID", note.id)
            startActivity(intent)
        }

        card.setOnLongClickListener {
            showQuickActions(note)
            true
        }

        return card
    }

    private fun showQuickActions(note: NoteItem) {
        val options = arrayOf(
            if (note.pinned) "Lepas Pin" else "Sematkan ke Atas (Pin)",
            "Bagikan Catatan",
            "Hapus Catatan"
        )
        AlertDialog.Builder(this)
            .setTitle(note.title.ifBlank { "Opsi Catatan" })
            .setItems(options) { _, which ->
                when (which) {
                    0 -> {
                        NoteRepository.save(this, note.copy(pinned = !note.pinned))
                        renderNotes()
                    }
                    1 -> {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, note.title)
                            putExtra(Intent.EXTRA_TEXT, "${note.title}\n\n${note.content}")
                        }
                        startActivity(Intent.createChooser(shareIntent, "Bagikan catatan"))
                    }
                    2 -> {
                        NoteRepository.delete(this, note.id)
                        renderNotes()
                    }
                }
            }
            .show()
    }

    private fun adaptCardColor(hex: String): Int {
        val base = try { Color.parseColor(hex) } catch (_: Exception) { Color.WHITE }
        return if (isDarkMode()) {
            if (hex.equals("#FFFFFF", true)) Color.parseColor("#1B1E26")
            else ColorUtils.blendARGB(base, Color.parseColor("#161920"), 0.72f)
        } else {
            base
        }
    }

    private fun isDarkMode(): Boolean {
        val mode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return mode == Configuration.UI_MODE_NIGHT_YES
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
