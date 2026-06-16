package phoebe.tck.cookingapp.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import phoebe.tck.cookingapp.local.AppDatabase
import phoebe.tck.cookingapp.local.CartDishEntity
import phoebe.tck.cookingapp.model.Dish
import phoebe.tck.cookingapp.network.RecipeRepository

data class RecipeDetailUiState (
    val isLoading: Boolean = true,
    val dish: Dish? = null,
    val errorMessage: String? = null
)

class RecipeDetailViewModel: ViewModel() {
    private val recipeRepository = RecipeRepository()
    private val _uiState = MutableStateFlow(RecipeDetailUiState())
    val uiState: StateFlow<RecipeDetailUiState> = _uiState.asStateFlow()

    private val _isInCart = MutableStateFlow(false)
    val isInCart: StateFlow<Boolean> = _isInCart.asStateFlow()

    fun fetchDishDetail(id: String) {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)
                val dish = recipeRepository.getDishById(id)
                _uiState.value = _uiState.value.copy(isLoading = false, dish = dish)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = "Khong the tai chi tiet mon an: ${e.message}")
            }
        }
    }

    fun observeCartStatus(id: String, context: Context) {
        viewModelScope.launch {
            val cartDao = AppDatabase.getDatabase(context).cartDao()
            cartDao.isDishInCart(id).collect { exists ->
                _isInCart.value = exists
            }
        }
    }

    fun toggleCart(dish: Dish, context: Context) {
        viewModelScope.launch {
            val cartDao = AppDatabase.getDatabase(context).cartDao()

            if (_isInCart.value) cartDao.deleteDishById(dish.id)
            else {
                val cartDish = CartDishEntity(
                    id = dish.id,
                    name = dish.name,
                    imageUrl = dish.imageUrl,
                    time = dish.time,
                    ingredients = dish.ingredients,
                    quantity = dish.quantity
                )
                cartDao.insertDish(cartDish)
            }
        }
    }
}