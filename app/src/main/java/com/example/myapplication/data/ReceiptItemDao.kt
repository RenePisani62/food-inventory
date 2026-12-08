package com.example.myapplication.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ReceiptItemDao {
    @Query("UPDATE receipt_items SET retailer = :retailer WHERE receiptId = :receiptId")
    suspend fun updateRetailer(receiptId: Long, retailer: String): Int

    @Query("UPDATE receipt_items SET receiptDate = :date WHERE receiptId = :receiptId")
    suspend fun updateReceiptDate(receiptId: Long, date: String?): Int

    @androidx.room.Update
    suspend fun updateItem(item: ReceiptItemEntity): Int


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ReceiptItemEntity): Long


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ReceiptItemEntity>): List<Long>


    @Query("""
        SELECT *
        FROM receipt_items
        WHERE receiptId = :receiptId
        ORDER BY id ASC
    """)
    suspend fun getItemsForReceipt(
        receiptId: Long
    ): List<ReceiptItemEntity>

    @Query("""
    SELECT *
    FROM receipt_items
    ORDER BY id ASC
""")
    suspend fun getAllItems(): List<ReceiptItemEntity>

    @Query("""
    SELECT *
    FROM receipt_items
    WHERE productName LIKE '%' || :productName || '%'
          COLLATE NOCASE
    ORDER BY id DESC
""")
    suspend fun getPriceHistory(
        productName: String
    ): List<ReceiptItemEntity>

    @Query("""
        DELETE FROM receipt_items
        WHERE receiptId = :receiptId
    """)
    suspend fun deleteForReceipt(
        receiptId: Long
    )

    @Query("""
        DELETE FROM receipt_items
    """)
    suspend fun deleteAll()


}