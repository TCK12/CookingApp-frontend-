package phoebe.tck.cookingapp.model

data class Dish (
    val id: String,
    val name: String,
    val author: String,
    val category: Category,
    val rating: Double,
    val time: Int,
    val difficulty: Int,
    val imageUrl: String,
    val ingredients: List<String>,
    val quantity: List<String>,
    val recipes: List<String>
)