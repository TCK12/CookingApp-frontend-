package phoebe.tck.cookingapp.model

data class ApiResponse<T> (
    val code: Int,
    val result: T,
    val message: String
)