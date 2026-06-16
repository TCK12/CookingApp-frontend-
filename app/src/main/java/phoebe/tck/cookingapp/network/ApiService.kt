package phoebe.tck.cookingapp.network

import phoebe.tck.cookingapp.model.ApiResponse
import phoebe.tck.cookingapp.model.Category
import phoebe.tck.cookingapp.model.Dish
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @GET("category")
    suspend fun getCategories(): ApiResponse<List<Category>>
    @GET("dish")
    suspend fun getDish(): ApiResponse<List<Dish>>

    @GET("dish/category/{categoryId}")
    suspend fun getDishesByCategory(@Path("categoryId") categoryId: Long): ApiResponse<List<Dish>>

    @GET("dish/search")
    suspend fun searchDishes(@Query("query") query: String): ApiResponse<List<Dish>>

    @GET("dish/{id}")
    suspend fun getDishById(@Path("id") id: String): ApiResponse<Dish>
}