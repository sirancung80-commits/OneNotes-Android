package com.app.onenotes

import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.ColorUtils
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import java.util.UUID

class EditorActivity : AppCompatActivity() {

    private lateinit var rootContainer: LinearLayout
    private lateinit var titleEdit: EditText
    private lateinit var bodyEdit: EditText
    private lateinit var checklistContainer: LinearLayout
    private lateinit var pinBtn: TextView

    private var noteId: String = UUID.randomUUID().toString()
    private var isPinned: Boolean = false
    private var selectedCategory: String = "Pribadi"
    private var selectedColor: String = "#FFFFFF"
    private var isDeleted: Boolean = false

    private val palette = listOf(
        "#FFFFFF", // Default
        "#FFF8D6", // Kuning Samsung Notes
        "#E3F7EA", // Hijau Mint
        "#E5F1FF", // Biru Langit
        "#F3E8FF", // Ungu Lavender
        "#FFE8E2"  // Persik
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val existingId = intent.getStringExtra("NOTE_ID")
        val existingNote = existingId?.let { NoteRepository.getById(this, it) }
        if (existingNote != null) {
            noteId = existingNote.id
            isPinned = existingNote.pinned
            selectedCategory = existingNote.category
            selectedColor = existingNote.colorHex
        }

        rootContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(resolveBg(selectedColor))
        }

        ViewCompat.setOnApplyWindowInsetsListener(rootContainer) { v, insets ->
            val sys = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(dp(16), sys.top + dp(12), dp(16), sys.bottom + dp(16))
            insets
        }

        // Top Action Bar
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(4), 0, dp(10))
        }

        val backBtn = makeActionBtn("← Simpan") {
            saveAndFinish()
        }

        pinBtn = makeActionBtn(if (isPinned) "📌 Dipin" else "Pin") {
            isPinned = !isPinned
            pinBtn.text = if (isPinned) "📌 Dipin" else "Pin"
        }

        val addCheckBtn = makeActionBtn("+ Tugas") {
            addChecklistRow("", false)
        }

        val shareBtn = makeActionBtn("Bagikan") {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, buildShareText())
            }
            startActivity(Intent.createChooser(intent, "Bagikan catatan"))
        }

        val deleteBtn = makeActionBtn("Hapus", Color.parseColor("#E53935")) {
            isDeleted = true
            NoteRepository.delete(this, noteId)
            Toast.makeText(this, "Catatan dihapus", Toast.LENGTH_SHORT).show()
            finish()
        }

        val spacer = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, 1, 1f)
        }

        topBar.addView(backBtn)
        topBar.addView(spacer)
        topBar.addView(pinBtn)
        topBar.addView(addCheckBtn)
        topBar.addView(shareBtn)
        if (existingNote != null) topBar.addView(deleteBtn)
        rootContainer.addView(topBar)

        // Color Swatches Row
        val colorRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(4), dp(4), dp(4), dp(8))
        }
        for (hex in palette) {
            val swatch = MaterialCardView(this).apply {
                radius = dp(14).toFloat()
                strokeWidth = dp(2)
                strokeColor = Color.parseColor("#B0B8C4")
                setCardBackgroundColor(Color.parseColor(hex))
                layoutParams = LinearLayout.LayoutParams(dp(28), dp(28)).apply {
                    marginEnd = dp(10)
                }
                setOnClickListener {
                    selectedColor = hex
                    rootContainer.setBackgroundColor(resolveBg(hex))
                }
            }
            colorRow.addView(swatch)
        }
        rootContainer.addView(colorRow)

        // Category Chips
        val chipScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
        }
        val chipGroup = ChipGroup(this).apply {
            isSingleSelection = true
            isSelectionRequired = true
        }
        listOf("Pribadi", "Kerja", "Ide", "Penting").forEach { cat ->
            val chip = Chip(this).apply {
                text = cat
                isCheckable = true
                isChecked = (cat == selectedCategory)
                setOnClickListener { selectedCategory = cat }
            }
            chipGroup.addView(chip)
        }
        chipScroll.addView(chipGroup)
        rootContainer.addView(chipScroll)

        // Scrollable Note Area
        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }
        val editorInner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(4), dp(12), dp(4), dp(40))
        }

        titleEdit = EditText(this).apply {
            hint = "Judul"
            textSize = 24f
            setTypeface(null, Typeface.BOLD)
            background = null
            setText(existingNote?.title.orEmpty())
            setTextColor(if (isDarkMode()) Color.WHITE else Color.parseColor("#111318"))
            setHintTextColor(Color.parseColor("#8A93A0"))
        }
        editorInner.addView(titleEdit)

        checklistContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(8), 0, dp(8))
        }
        existingNote?.checklist?.forEach { addChecklistRow(it.text, it.checked) }
        editorInner.addView(checklistContainer)

        bodyEdit = EditText(this).apply {
            hint = "Tulis catatan di sini..."
            textSize = 16f
            background = null
            gravity = Gravity.TOP or Gravity.START
            minLines = 10
            setText(existingNote?.content.orEmpty())
            setTextColor(if (isDarkMode()) Color.parseColor("#E3E7EE") else Color.parseColor("#242933"))
            setHintTextColor(Color.parseColor("#8A93A0"))
        }
        editorInner.addView(bodyEdit)

        scroll.addView(editorInner)
        rootContainer.addView(scroll)

        setContentView(rootContainer)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                saveAndFinish()
            }
        })
    }

    private fun addChecklistRow(initialText: String, isCheckedInit: Boolean) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(2), 0, dp(2))
        }
        val cb = CheckBox(this).apply {
            isChecked = isCheckedInit
        }
        val et = EditText(this).apply {
            hint = "Item tugas..."
            textSize = 15f
            background = null
            setText(initialText)
            setTextColor(if (isDarkMode()) Color.WHITE else Color.BLACK)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            if (isCheckedInit) paintFlags = paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        }
        cb.setOnCheckedChangeListener { _, checked ->
            et.paintFlags = if (checked) {
                et.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                et.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }
        }
        val removeBtn = TextView(this).apply {
            text = "✕"
            textSize = 15f
            setPadding(dp(10), dp(6), dp(6), dp(6))
            setTextColor(Color.parseColor("#8A93A0"))
            setOnClickListener { checklistContainer.removeView(row) }
        }
        row.addView(cb)
        row.addView(et)
        row.addView(removeBtn)
        checklistContainer.addView(row)
    }

    private fun collectChecklist(): List<CheckItem> {
        val items = mutableListOf<CheckItem>()
        for (i in 0 until checklistContainer.childCount) {
            val row = checklistContainer.getChildAt(i) as? LinearLayout ?: continue
            val cb = row.getChildAt(0) as? CheckBox ?: continue
            val et = row.getChildAt(1) as? EditText ?: continue
            val txt = et.text.toString().trim()
            if (txt.isNotEmpty()) {
                items.add(CheckItem(txt, cb.isChecked))
            }
        }
        return items
    }

    private fun buildShareText(): String {
        val sb = StringBuilder()
        val t = titleEdit.text.toString().trim()
        if (t.isNotEmpty()) sb.append(t).append("\n\n")
        val checks = collectChecklist()
        for (c in checks) {
            sb.append(if (c.checked) "[✓] " else "[ ] ").append(c.text).append("\n")
        }
        if (checks.isNotEmpty()) sb.append("\n")
        sb.append(bodyEdit.text.toString().trim())
        return sb.toString().trim()
    }

    private fun saveAndFinish() {
        if (!isDeleted) {
            val title = titleEdit.text.toString().trim()
            val body = bodyEdit.text.toString().trim()
            val checks = collectChecklist()
            if (title.isNotEmpty() || body.isNotEmpty() || checks.isNotEmpty()) {
                NoteRepository.save(
                    this,
                    NoteItem(
                        id = noteId,
                        title = title,
                        content = body,
                        category = selectedCategory,
                        colorHex = selectedColor,
                        pinned = isPinned,
                        updatedAt = System.currentTimeMillis(),
                        checklist = checks
                    )
                )
            }
        }
        finish()
    }

    private fun makeActionBtn(
        label: String,
        color: Int = Color.parseColor("#1B6EF3"),
        onClick: () -> Unit
    ): TextView {
        return TextView(this).apply {
            text = label
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(color)
            setPadding(dp(10), dp(8), dp(10), dp(8))
            setOnClickListener { onClick() }
        }
    }

    private fun resolveBg(hex: String): Int {
        val base = try { Color.parseColor(hex) } catch (_: Exception) { Color.WHITE }
        return if (isDarkMode()) {
            if (hex.equals("#FFFFFF", true)) Color.parseColor("#12141A")
            else ColorUtils.blendARGB(base, Color.parseColor("#12141A"), 0.78f)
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
