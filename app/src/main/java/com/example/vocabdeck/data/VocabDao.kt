package com.example.vocabdeck.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VocabDao {
    @Query("SELECT * FROM decks ORDER BY name COLLATE NOCASE")
    fun observeDecks(): Flow<List<DeckEntity>>

    @Insert
    suspend fun insertDeck(deck: DeckEntity): Long

    @Update
    suspend fun updateDeck(deck: DeckEntity)

    @Delete
    suspend fun deleteDeck(deck: DeckEntity)

    @Query("SELECT * FROM words WHERE deckId = :deckId ORDER BY id")
    fun observeWords(deckId: Long): Flow<List<WordEntity>>

    @Query(
        "SELECT * FROM words " +
            "WHERE deckId = :deckId AND dueAtMillis <= :nowMillis ORDER BY dueAtMillis"
    )
    suspend fun getDueWords(deckId: Long, nowMillis: Long): List<WordEntity>

    @Insert
    suspend fun insertWord(word: WordEntity): Long

    @Update
    suspend fun updateWord(word: WordEntity)

    @Delete
    suspend fun deleteWord(word: WordEntity)
}
