package com.yourapp.tryness_ver20.data.logic

import android.content.Context
import android.net.Uri
import com.yourapp.tryness_ver20.data.model.Card
import java.io.BufferedWriter
import java.io.OutputStreamWriter

object CsvHelper {

    fun exportDeckToCsv(context: Context, uri: Uri, cards: List<Card>): Boolean {
        return try {
            context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                BufferedWriter(OutputStreamWriter(outputStream)).use { writer ->
                    cards.forEach { card ->
                        // Format: Front,Back
                        writer.write("${card.front},${card.back}")
                        writer.newLine()
                    }
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
