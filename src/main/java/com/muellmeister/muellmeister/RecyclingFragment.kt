package com.muellmeister.muellmeister

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import androidx.fragment.app.Fragment

class RecyclingFragment : Fragment() {

    private lateinit var tableLayout: TableLayout

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_recycling, container, false)
        tableLayout = view.findViewById(R.id.tableLayout)

        // Header-Row hinzufügen
        val headerRow = createTableRow("Column 1", "Column 2")
        tableLayout.addView(headerRow)

        // Datenzeile 1 hinzufügen
        val dataRow1 = createTableRow("Data 1", "Data 2")
        tableLayout.addView(dataRow1)

        // Datenzeile 2 hinzufügen
        val dataRow2 = createTableRow("Data 3", "Data 4")
        tableLayout.addView(dataRow2)

        // Weitere Datenzeilen hinzufügen bei Bedarf...

        return view
    }

    // Methode zum Erstellen einer TableRow mit TextViews für Daten
    private fun createTableRow(column1Text: String, column2Text: String): TableRow {
        val tableRow = TableRow(requireContext())
        val layoutParams = TableRow.LayoutParams(
            TableRow.LayoutParams.MATCH_PARENT,
            TableRow.LayoutParams.WRAP_CONTENT
        )
        tableRow.layoutParams = layoutParams

        val textView1 = createTextView(column1Text)
        val textView2 = createTextView(column2Text)

        tableRow.addView(textView1)
        tableRow.addView(textView2)

        return tableRow
    }

    // Methode zum Erstellen eines TextViews
    private fun createTextView(text: String): TextView {
        val textView = TextView(requireContext())
        val layoutParams = TableRow.LayoutParams(
            TableRow.LayoutParams.WRAP_CONTENT,
            TableRow.LayoutParams.WRAP_CONTENT
        )
        textView.layoutParams = layoutParams
        textView.text = text
        textView.setPadding(8, 8, 8, 8) // Padding für den Text

        return textView
    }
}
