package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CardDao {
    @Query("SELECT * FROM cards WHERE silindi = 0 ORDER BY olusturmaTarihi DESC")
    fun getAllCards(): Flow<List<CardEntity>>

    @Query("SELECT * FROM cards WHERE id = :id AND silindi = 0")
    fun getCardById(id: String): Flow<CardEntity?>
    
    @Query("SELECT * FROM cards WHERE id = :id AND silindi = 0")
    suspend fun getCardByIdNow(id: String): CardEntity?

    @Query("SELECT * FROM cards WHERE aramaMetni LIKE '%' || :query || '%' AND silindi = 0 ORDER BY olusturmaTarihi DESC")
    fun searchCards(query: String): Flow<List<CardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCard(card: CardEntity)

    @Update
    suspend fun updateCard(card: CardEntity)

    @Query("UPDATE cards SET silindi = 1, senkronDurumu = :syncStatus, guncellemeTarihi = :timestamp WHERE id = :id")
    suspend fun markAsDeleted(id: String, timestamp: Long = System.currentTimeMillis(), syncStatus: Int = CardEntity.SYNC_STATUS_PENDING)
    
    @Query("SELECT * FROM cards WHERE senkronDurumu = :syncStatus")
    suspend fun getCardsBySyncStatus(syncStatus: Int = CardEntity.SYNC_STATUS_PENDING): List<CardEntity>
    
    @Query("DELETE FROM cards")
    suspend fun clearAll()
}
