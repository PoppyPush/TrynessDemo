package com.yourapp.tryness_ver20.data.sqlite

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.net.Uri
import com.yourapp.tryness_ver20.data.model.Card
import com.yourapp.tryness_ver20.data.model.Deck
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.util.Date

class DatabaseHelper(private val context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    private val prefs = context.getSharedPreferences("TrynessPrefs", Context.MODE_PRIVATE)

    companion object {
        private const val DATABASE_NAME = "tryness.db"
        private const val DATABASE_VERSION = 18 
        private const val PREF_DATA_SEEDED = "isDataSeeded"
        const val TABLE_DECKS = "decks"
        const val COLUMN_DECK_ID = "id"
        const val COLUMN_DECK_NAME = "name"
        const val TABLE_CARDS = "cards"
        const val COLUMN_CARD_ID = "id"
        const val COLUMN_CARD_DECK_ID = "deck_id"
        const val COLUMN_CARD_FRONT = "front"
        const val COLUMN_CARD_BACK = "back"
        const val COLUMN_CARD_INTERVAL = "interval"
        const val COLUMN_CARD_REPETITION = "repetition"
        const val COLUMN_CARD_EFACTOR = "efactor"
        const val COLUMN_CARD_DUE_DATE = "due_date"
        const val COLUMN_CARD_COUNT_ALIAS = "card_count"

        const val TABLE_PRACTICE_LOGS = "practice_logs"
        const val COLUMN_LOG_ID = "id"
        const val COLUMN_LOG_CARD_ID = "card_id"
        const val COLUMN_LOG_WAS_CORRECT = "was_correct"
        const val COLUMN_LOG_TIMESTAMP = "timestamp"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createDeckTable = """ CREATE TABLE $TABLE_DECKS ($COLUMN_DECK_ID INTEGER PRIMARY KEY AUTOINCREMENT, $COLUMN_DECK_NAME TEXT NOT NULL) """
        db?.execSQL(createDeckTable)
        val createCardTable = """ CREATE TABLE $TABLE_CARDS ($COLUMN_CARD_ID INTEGER PRIMARY KEY AUTOINCREMENT, $COLUMN_CARD_DECK_ID INTEGER NOT NULL, $COLUMN_CARD_FRONT TEXT NOT NULL, $COLUMN_CARD_BACK TEXT NOT NULL, $COLUMN_CARD_INTERVAL INTEGER NOT NULL, $COLUMN_CARD_REPETITION INTEGER NOT NULL, $COLUMN_CARD_EFACTOR REAL NOT NULL, $COLUMN_CARD_DUE_DATE INTEGER NOT NULL, FOREIGN KEY($COLUMN_CARD_DECK_ID) REFERENCES $TABLE_DECKS($COLUMN_DECK_ID) ON DELETE CASCADE) """
        db?.execSQL(createCardTable)
        val createLogTable = """ CREATE TABLE $TABLE_PRACTICE_LOGS ($COLUMN_LOG_ID INTEGER PRIMARY KEY AUTOINCREMENT, $COLUMN_LOG_CARD_ID INTEGER NOT NULL, $COLUMN_LOG_WAS_CORRECT INTEGER NOT NULL, $COLUMN_LOG_TIMESTAMP INTEGER NOT NULL, FOREIGN KEY($COLUMN_LOG_CARD_ID) REFERENCES $TABLE_CARDS($COLUMN_CARD_ID) ON DELETE CASCADE) """
        db?.execSQL(createLogTable)

        if (!prefs.getBoolean(PREF_DATA_SEEDED, false)) {
            seedInitialData(db)
            prefs.edit().putBoolean(PREF_DATA_SEEDED, true).apply()
        }
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 18) {
            val createLogTable = """ CREATE TABLE IF NOT EXISTS $TABLE_PRACTICE_LOGS ($COLUMN_LOG_ID INTEGER PRIMARY KEY AUTOINCREMENT, $COLUMN_LOG_CARD_ID INTEGER NOT NULL, $COLUMN_LOG_WAS_CORRECT INTEGER NOT NULL, $COLUMN_LOG_TIMESTAMP INTEGER NOT NULL, FOREIGN KEY($COLUMN_LOG_CARD_ID) REFERENCES $TABLE_CARDS($COLUMN_CARD_ID) ON DELETE CASCADE) """
            db?.execSQL(createLogTable)
        } else {
            db?.execSQL("DROP TABLE IF EXISTS $TABLE_PRACTICE_LOGS")
            db?.execSQL("DROP TABLE IF EXISTS $TABLE_CARDS")
            db?.execSQL("DROP TABLE IF EXISTS $TABLE_DECKS")
            prefs.edit().remove(PREF_DATA_SEEDED).apply()
            onCreate(db)
        }
    }

    private fun seedInitialData(db: SQLiteDatabase?) {
        seedDeckFromAsset(db, "Tiếng Trung HSK 1", "hsk1.csv")
        seedDeckFromAsset(db, "Tiếng Trung HSK 2", "hsk2.csv")
        seedDeckFromAsset(db, "Tiếng Trung HSK 3", "hsk3.csv")
        seedDeckFromAsset(db, "Tiếng Trung HSK 4", "hsk4.csv")
        seedDeckFromAsset(db, "Tiếng Trung HSK 5 p1", "hsk5_1.csv")
        seedDeckFromAsset(db, "Tiếng Trung HSK 5 p2", "hsk5_2.csv")
        seedDeckFromAsset(db, "Tiếng Trung HSK 5 p3", "hsk5_3.csv")
        seedDeckFromAsset(db, "Tiếng Trung HSK 5 p4", "hsk5_4.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q1 Bài 1", "Boya_q1_b1.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q1 Bài 2", "Boya_q1_b2.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q1 Bài 3", "Boya_q1_b3.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q1 Bài 4", "Boya_q1_b4.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q1 Bài 5", "Boya_q1_b5.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q1 Bài 6", "Boya_q1_b6.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q1 Bài 7", "Boya_q1_b7.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q1 Bài 8", "Boya_q1_b8.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q1 Bài 9", "Boya_q1_b9.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q1 Bài 10", "Boya_q1_b10.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q1 Bài 11", "Boya_q1_b11.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q1 Bài 12", "Boya_q1_b12.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q1 Bài 13", "Boya_q1_b13.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q1 Bài 14", "Boya_q1_b14.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q1 Bài 15", "Boya_q1_b15.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q1 Bài 16", "Boya_q1_b16.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q1 Bài 17", "Boya_q1_b17.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q1 Bài 18", "Boya_q1_b18.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q1 Bài 19", "Boya_q1_b19.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q1 Bài 20", "Boya_q1_b20.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q1 Bài 21", "Boya_q1_b21.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q1 Bài 22", "Boya_q1_b22.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q1 Bài 23", "Boya_q1_b23.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q1 Bài 24", "Boya_q1_b24.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q1 Bài 25", "Boya_q1_b25.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q1 Bài 26", "Boya_q1_b26.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q1 Bài 27", "Boya_q1_b27.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q1 Bài 28", "Boya_q1_b28.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q1 Bài 29", "Boya_q1_b29.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q1 Bài 30", "Boya_q1_b30.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q2 Bài 1", "Boya_q2_b1.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q2 Bài 2", "Boya_q2_b2.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q2 Bài 3", "Boya_q2_b3.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q2 Bài 4", "Boya_q2_b4.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q2 Bài 5", "Boya_q2_b5.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q2 Bài 6", "Boya_q2_b6.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q2 Bài 7", "Boya_q2_b7.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q2 Bài 8", "Boya_q2_b8.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q2 Bài 9", "Boya_q2_b9.csv")
        seedDeckFromAsset(db, "Tiếng Trung Boya Q2 Bài 10", "Boya_q2_b10.csv")
        seedDeckFromAsset(db, "Tiếng Anh IELTS 0-3.0", "Ielts 0-3.0.csv")
        seedDeckFromAsset(db, "Tiếng Anh IELTS 3.0-5.0", "Ielts 3.0-5.0.csv")
        seedDeckFromAsset(db, "Tiếng Anh IELTS 5.0-6.5", "Ielts 5.0-6.5.csv")
    }

    private fun seedDeckFromAsset(db: SQLiteDatabase?, deckName: String, assetFileName: String) {
        if (db == null) return
        val deckId = addDeck(Deck(name = deckName), db)
        try {
            context.assets.open(assetFileName).use { inputStream ->
                readCardsFromStream(inputStream, deckId, db)
            }
        } catch (e: Exception) { e.printStackTrace() }
    }

    private fun readCardsFromStream(inputStream: InputStream, deckId: Long, db: SQLiteDatabase? = null) {
        BufferedReader(InputStreamReader(inputStream)).forEachLine { line ->
            val firstCommaIndex = line.indexOf(',')
            if (firstCommaIndex != -1) {
                val front = line.substring(0, firstCommaIndex).trim()
                val back = line.substring(firstCommaIndex + 1).trim()
                if (front.isNotEmpty() && back.isNotEmpty()) {
                    addCard(Card(deckId = deckId, front = front, back = back), db)
                }
            }
        }
    }

    fun importDeckFromUri(uri: Uri, deckName: String) {
        val db = this.writableDatabase
        db.beginTransaction()
        try {
            val deckId = addDeck(Deck(name = deckName), db)
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                readCardsFromStream(inputStream, deckId, db)
            }
            db.setTransactionSuccessful()
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            db.endTransaction()
            db.close()
        }
    }

    fun addDeck(deck: Deck, database: SQLiteDatabase? = null): Long {
        val db = database ?: this.writableDatabase
        val values = ContentValues().apply { put(COLUMN_DECK_NAME, deck.name) }
        val id = db.insert(TABLE_DECKS, null, values)
        if (database == null) db.close()
        return id
    }

    fun getAllDecks(): List<Deck> {
        val decks = mutableListOf<Deck>()
        val db = this.readableDatabase
        val query = """ SELECT d.*, COUNT(c.$COLUMN_CARD_ID) as $COLUMN_CARD_COUNT_ALIAS FROM $TABLE_DECKS d LEFT JOIN $TABLE_CARDS c ON d.$COLUMN_DECK_ID = c.$COLUMN_CARD_DECK_ID GROUP BY d.$COLUMN_DECK_ID """
        val cursor = db.rawQuery(query, null)
        if (cursor.moveToFirst()) { do { decks.add(cursorToDeck(cursor)) } while (cursor.moveToNext()) }
        cursor.close(); db.close(); return decks
    }

    fun deleteDeck(id: Long) {
        val db = this.writableDatabase
        db.delete(TABLE_DECKS, "$COLUMN_DECK_ID = ?", arrayOf(id.toString()))
        db.close()
    }

    private fun cursorToDeck(cursor: Cursor): Deck {
        return Deck(
            id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_DECK_ID)),
            name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DECK_NAME)),
            cardCount = if (cursor.getColumnIndex(COLUMN_CARD_COUNT_ALIAS) != -1) cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CARD_COUNT_ALIAS)) else 0
        )
    }

    fun addCard(card: Card, database: SQLiteDatabase? = null): Long {
        val db = database ?: this.writableDatabase
        val values = cardToContentValues(card)
        val id = db.insert(TABLE_CARDS, null, values)
        if (database == null) db.close()
        return id
    }

    fun getCardsForDeck(deckId: Long): List<Card> {
        val cards = mutableListOf<Card>()
        val db = this.readableDatabase
        val cursor = db.query(TABLE_CARDS, null, "$COLUMN_CARD_DECK_ID = ?", arrayOf(deckId.toString()), null, null, null)
        if (cursor.moveToFirst()) { do { cards.add(cursorToCard(cursor)) } while (cursor.moveToNext()) }
        cursor.close(); db.close(); return cards
    }

    fun getDueCardsForDeck(deckId: Long): List<Card> {
        val cards = mutableListOf<Card>()
        val db = this.readableDatabase
        val currentTime = Date().time
        val cursor = db.query(TABLE_CARDS, null, "$COLUMN_CARD_DECK_ID = ? AND $COLUMN_CARD_DUE_DATE <= ?", arrayOf(deckId.toString(), currentTime.toString()), null, null, null)
        if (cursor.moveToFirst()) { do { cards.add(cursorToCard(cursor)) } while (cursor.moveToNext()) }
        cursor.close(); db.close(); return cards
    }

    fun logPracticeResult(cardId: Long, wasCorrect: Boolean) {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_LOG_CARD_ID, cardId)
            put(COLUMN_LOG_WAS_CORRECT, if (wasCorrect) 1 else 0)
            put(COLUMN_LOG_TIMESTAMP, Date().time)
        }
        db.insert(TABLE_PRACTICE_LOGS, null, values)
        db.close()
    }

    fun getRecentPracticeErrors(deckId: Long): List<Pair<Card, Int>> {
        val results = mutableListOf<Pair<Card, Int>>()
        val db = this.readableDatabase
        val query = """
            SELECT c.*, COUNT(l.$COLUMN_LOG_ID) as error_count
            FROM $TABLE_CARDS c
            JOIN $TABLE_PRACTICE_LOGS l ON c.$COLUMN_CARD_ID = l.$COLUMN_LOG_CARD_ID
            WHERE c.$COLUMN_CARD_DECK_ID = ? AND l.$COLUMN_LOG_WAS_CORRECT = 0
            GROUP BY c.$COLUMN_CARD_ID
            ORDER BY error_count DESC
            LIMIT 10
        """
        val cursor = db.rawQuery(query, arrayOf(deckId.toString()))
        if (cursor.moveToFirst()) {
            do {
                val card = cursorToCard(cursor)
                val count = cursor.getInt(cursor.getColumnIndexOrThrow("error_count"))
                results.add(card to count)
            } while (cursor.moveToNext())
        }
        cursor.close(); db.close(); return results
    }

    fun getCardCountForDeck(deckId: Long): Int {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_CARDS WHERE $COLUMN_CARD_DECK_ID = ?", arrayOf(deckId.toString()))
        var count = 0
        if (cursor.moveToFirst()) { count = cursor.getInt(0) }
        cursor.close(); db.close(); return count
    }

    fun getAllAnswersPool(): List<String> {
        val answers = mutableListOf<String>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT DISTINCT $COLUMN_CARD_BACK FROM $TABLE_CARDS", null)
        if (cursor.moveToFirst()) {
            do { answers.add(cursor.getString(0)) } while (cursor.moveToNext())
        }
        cursor.close(); db.close(); return answers
    }

    private fun cursorToCard(cursor: Cursor): Card {
        return Card(
            id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_CARD_ID)),
            deckId = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_CARD_DECK_ID)),
            front = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CARD_FRONT)),
            back = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CARD_BACK)),
            interval = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CARD_INTERVAL)),
            repetition = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CARD_REPETITION)),
            efactor = cursor.getFloat(cursor.getColumnIndexOrThrow(COLUMN_CARD_EFACTOR)),
            dueDate = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_CARD_DUE_DATE))
        )
    }

    private fun cardToContentValues(card: Card): ContentValues {
        return ContentValues().apply {
            put(COLUMN_CARD_DECK_ID, card.deckId); put(COLUMN_CARD_FRONT, card.front); put(COLUMN_CARD_BACK, card.back)
            put(COLUMN_CARD_INTERVAL, card.interval); put(COLUMN_CARD_REPETITION, card.repetition)
            put(COLUMN_CARD_EFACTOR, card.efactor); put(COLUMN_CARD_DUE_DATE, card.dueDate)
        }
    }

    fun updateCard(card: Card): Int {
        val db = this.writableDatabase
        val values = cardToContentValues(card)
        val result = db.update(TABLE_CARDS, values, "$COLUMN_CARD_ID = ?", arrayOf(card.id.toString()))
        db.close(); return result
    }

    fun deleteCard(id: Long) {
        val db = this.writableDatabase
        db.delete(TABLE_CARDS, "$COLUMN_CARD_ID = ?", arrayOf(id.toString()))
        db.close()
    }

    fun searchAllCards(query: String): List<Card> {
        val cards = mutableListOf<Card>()
        if (query.isBlank()) return cards
        val db = this.readableDatabase
        val selection = "$COLUMN_CARD_FRONT LIKE ? OR $COLUMN_CARD_BACK LIKE ?"
        val selectionArgs = arrayOf("%${query}%", "%${query}%")
        val cursor = db.query(TABLE_CARDS, null, selection, selectionArgs, null, null, null)
        if (cursor.moveToFirst()) { do { cards.add(cursorToCard(cursor)) } while (cursor.moveToNext()) }
        cursor.close(); db.close(); return cards
    }
}
