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

class GroceryViewModel: ViewModel() {
    private val _cartDishes = MutableStateFlow<List<CartDishEntity>>(emptyList())
    val cartDishes: StateFlow<List<CartDishEntity>> = _cartDishes.asStateFlow()

    private val _expandedDishIds = MutableStateFlow<Set<String>>(emptySet())
    val expandedDishIds: StateFlow<Set<String>> = _expandedDishIds.asStateFlow()

    private val _checkedIngredients = MutableStateFlow<Map<String, Set<Int>>>(emptyMap())
    val checkedIngredients: StateFlow<Map<String, Set<Int>>> = _checkedIngredients.asStateFlow()

    fun loadCartDishes(context: Context) {
        viewModelScope.launch {
            val cartDao = AppDatabase.getDatabase(context).cartDao()
            cartDao.getAllCartDishes().collect { dishes ->
                _cartDishes.value = dishes
            }
        }
    }

    fun deleteDishFromCart(id: String, context: Context) {
        viewModelScope.launch {
            val cartDao = AppDatabase.getDatabase(context).cartDao()
            cartDao.deleteDishById(id)

            _expandedDishIds.value -= id
            val newCheckedMap = _checkedIngredients.value.toMutableMap()
            newCheckedMap.remove(id)
            _checkedIngredients.value = newCheckedMap
        }
    }

    fun toggleExpand(id: String) {
        val currentExpanded = _expandedDishIds.value
        _expandedDishIds.value = if (currentExpanded.contains(id))
            _expandedDishIds.value - id
        else _expandedDishIds.value + id
    }

    fun toggleIngredientCheck(id: String, index: Int) {
        val currentMap = _checkedIngredients.value.toMutableMap()
        val currentCheckedForDish = currentMap[id] ?: emptySet()

        val newCheckedForDish = if (currentCheckedForDish.contains(index))
            currentCheckedForDish - index
        else currentCheckedForDish + index

        currentMap[id] = newCheckedForDish
        _checkedIngredients.value = currentMap
    }
}