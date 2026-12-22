package com.example.minimart.data.local

import androidx.room.*
import com.example.minimart.data.model.Product
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val description: String,
    val price: Double,
    val rating: Double,
    val thumbnail: String,
)

fun Product.toEntity() = FavoriteEntity(id, title, description, price, rating, thumbnail)
fun FavoriteEntity.toProduct() = Product(id, title, description, price, rating, thumbnail)

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites ORDER BY title")
    fun observeAll(): Flow<List<FavoriteEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE id = :id)")
    suspend fun exists(id: Int): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE id = :id")
    suspend fun delete(id: Int)

    @Transaction
    suspend fun toggle(favorite: FavoriteEntity) {
        if (exists(favorite.id)) delete(favorite.id) else insert(favorite)
    }
}

@Database(entities = [FavoriteEntity::class], version = 1, exportSchema = false)
abstract class FavoriteDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
}