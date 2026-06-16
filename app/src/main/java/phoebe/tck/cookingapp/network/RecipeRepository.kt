package phoebe.tck.cookingapp.network

import phoebe.tck.cookingapp.model.Category
import phoebe.tck.cookingapp.model.Dish

class RecipeRepository {
    private val apiService = RetrofitClient.apiService

    suspend fun getCategories(): List<Category> {
        val response = apiService.getCategories()

        return response.result
    }

    suspend fun getDish(): List<Dish> {
        val response = apiService.getDish()

        return response.result
    }

    suspend fun getDishesByCategory(categoryId: Long): List<Dish> {
        val response = apiService.getDishesByCategory(categoryId)
        return response.result
    }

    suspend fun searchDishes(query: String): List<Dish> {
        val response = apiService.searchDishes(query)
        return response.result
    }

    suspend fun getDishById(id: String): Dish {
        val response = apiService.getDishById(id)
        return response.result
    }
}