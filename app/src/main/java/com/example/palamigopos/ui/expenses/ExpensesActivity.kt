package com.example.palamigopos.ui.expenses

import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.palamigopos.data.local.AppDatabase
import com.example.palamigopos.data.model.ExpenseEntity
import com.example.palamigopos.utils.CurrencyUtils
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ExpensesActivity : AppCompatActivity() {
    private val db by lazy { AppDatabase.getInstance(this) }
    private lateinit var list: LinearLayout
    private lateinit var totalView: TextView
    private val espresso = 0xFF211812.toInt()
    private val surface = 0xFF302219.toInt()
    private val cream = 0xFFF4E9DC.toInt()
    private val muted = 0xFFBDAA98.toInt()
    private val caramel = 0xFFD09A67.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(espresso); setPadding(18, 12, 18, 12) }
        val toolbar = TextView(this).apply {
            text = "‹    Expenses"; textSize = 22f; setTextColor(cream); gravity = Gravity.CENTER_VERTICAL
            setPadding(4, 12, 4, 18); setOnClickListener { finish() }
        }
        root.addView(toolbar)
        totalView = TextView(this).apply { textSize = 23f; setTextColor(caramel); setPadding(16, 18, 16, 18); setBackgroundColor(surface) }
        root.addView(totalView, LinearLayout.LayoutParams(-1, -2))
        val add = Button(this).apply { text = "+  Add expense"; setOnClickListener { showAddExpense() } }
        root.addView(add, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 12 })
        val scroll = ScrollView(this)
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0, 12, 0, 12) }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)

        lifecycleScope.launch { db.expenseDao().getAll().collect { expenses -> render(expenses) } }
        lifecycleScope.launch { db.expenseDao().getTotal().collect { totalView.text = "Total recorded expenses\n${CurrencyUtils.format(it)}" } }
    }

    private fun render(expenses: List<ExpenseEntity>) {
        list.removeAllViews()
        if (expenses.isEmpty()) {
            list.addView(TextView(this).apply { text = "No expenses recorded yet."; textSize = 15f; setTextColor(muted); setPadding(8, 24, 8, 24) })
            return
        }
        val dateFormat = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault())
        expenses.forEach { expense ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(16, 14, 16, 14); setBackgroundColor(surface) }
            row.addView(TextView(this).apply { text = expense.title; textSize = 17f; setTextColor(cream) })
            row.addView(TextView(this).apply { text = "${expense.category}  •  ${dateFormat.format(Date(expense.createdAt))}"; textSize = 12f; setTextColor(muted); setPadding(0, 4, 0, 4) })
            row.addView(TextView(this).apply { text = CurrencyUtils.format(expense.amount); textSize = 18f; setTextColor(caramel) })
            if (expense.note.isNotBlank()) row.addView(TextView(this).apply { text = expense.note; textSize = 13f; setTextColor(muted); setPadding(0, 4, 0, 0) })
            row.setOnLongClickListener {
                MaterialAlertDialogBuilder(this).setTitle("Delete expense?").setMessage("Remove ${expense.title} from expense records?")
                    .setNegativeButton("Cancel", null).setPositiveButton("Delete") { _, _ -> lifecycleScope.launch { db.expenseDao().delete(expense.id) } }.show()
                true
            }
            list.addView(row, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 8 })
        }
    }

    private fun showAddExpense() {
        val form = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(22, 12, 22, 4) }
        fun field(hint: String, type: Int = android.text.InputType.TYPE_CLASS_TEXT): EditText {
            return EditText(this).apply { this.hint = hint; inputType = type; setTextColor(cream); setHintTextColor(muted) }.also { form.addView(it) }
        }
        val title = field("Expense name (e.g. Milk, Rent)")
        val category = field("Category (e.g. Ingredients, Utilities)").apply { setText("General") }
        val amount = field("Amount in pesos", android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL)
        val note = field("Note (optional)")
        val dialog = MaterialAlertDialogBuilder(this).setTitle("Add expense").setView(form)
            .setNegativeButton("Cancel", null).setPositiveButton("Save", null).create()
        dialog.setOnShowListener {
            dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val value = amount.text.toString().toDoubleOrNull()
                if (title.text.isNullOrBlank() || value == null || value <= 0.0) {
                    Toast.makeText(this, "Enter an expense name and valid amount.", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                lifecycleScope.launch {
                    db.expenseDao().insert(ExpenseEntity(title = title.text.toString().trim(), category = category.text.toString().ifBlank { "General" }, amount = value, note = note.text.toString().trim()))
                }
                dialog.dismiss()
            }
        }
        dialog.show()
    }
}
