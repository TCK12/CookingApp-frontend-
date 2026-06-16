package phoebe.tck.cookingapp.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_dishes")
data class CartDishEntity (
    @PrimaryKey val id: String,
    val name: String,
    val imageUrl: String,
    val time: Int,
    val ingredients: List<String>,
    val quantity: List<String>
)