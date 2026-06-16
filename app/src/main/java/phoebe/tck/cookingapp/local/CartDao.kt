package phoebe.tck.cookingapp.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CartDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDish(dish: CartDishEntity)

    @Query("DELETE FROM cart_dishes WHERE id = :id")
    suspend fun deleteDishById(id: String)

    @Query("SELECT EXISTS(SELECT 1 FROM cart_dishes WHERE id = :id)")
    fun isDishInCart(id: String): Flow<Boolean>

    @Query("SELECT * FROM cart_dishes")
    fun getAllCartDishes(): Flow<List<CartDishEntity>>
}