package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface InvestmentDao {
  @Query("SELECT * FROM investments ORDER BY investmentDate DESC, createdAt DESC")
  fun observeAllInvestments(): Flow<List<InvestmentEntity>>

  @Query("SELECT * FROM investments ORDER BY investmentDate DESC, createdAt DESC")
  suspend fun getAllInvestmentsOnce(): List<InvestmentEntity>

  @Query("SELECT * FROM investments WHERE id = :id")
  suspend fun getInvestmentById(id: Long): InvestmentEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertInvestment(investment: InvestmentEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertInvestments(investments: List<InvestmentEntity>)

  @Update
  suspend fun updateInvestment(investment: InvestmentEntity)

  @Delete
  suspend fun deleteInvestment(investment: InvestmentEntity)

  @Query("DELETE FROM investments WHERE id = :id")
  suspend fun deleteInvestmentById(id: Long)

  @Query("DELETE FROM investments")
  suspend fun deleteAllInvestments()
}
