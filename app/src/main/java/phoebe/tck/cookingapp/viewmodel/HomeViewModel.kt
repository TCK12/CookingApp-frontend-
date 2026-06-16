package phoebe.tck.cookingapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.util.query
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import phoebe.tck.cookingapp.model.Category
import phoebe.tck.cookingapp.model.Dish
import phoebe.tck.cookingapp.network.RecipeRepository

data class HomeUiState (
    val isLoading: Boolean = true,
    val dish: List<Dish> = emptyList(),
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: Long? = null,
    val errorMessage: String? = null,
    val searchQuery: String = ""
)

class HomeViewModel: ViewModel() {
    private val recipeRepository = RecipeRepository()

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    var searchJob: Job? = null

    init {
        fetchData()
    }

    private fun fetchData() {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)

                val fetchedCategories = recipeRepository.getCategories()
                val fetchedDish = recipeRepository.getDish()

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    dish = fetchedDish,
                    categories = fetchedCategories,
                    errorMessage = null
                )
            }
            catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Loi ket noi: ${e.message}"
                )
            }
        }
    }

    fun selectedCategory(categoryId: Long) {
        viewModelScope.launch {
            try {
                val target = if (categoryId == _uiState.value.selectedCategoryId) null else categoryId

                _uiState.value = _uiState.value.copy(
                    isLoading = true,
                    selectedCategoryId = target,
                    searchQuery = ""
                )

                val dishes = if (target == null) recipeRepository.getDish()
                else recipeRepository.getDishesByCategory(target)

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    dish = dishes,
                    errorMessage = null
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Loi loc mon an: ${e.message}"
                )
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)

        searchJob?.cancel()

        searchJob = viewModelScope.launch {
            delay(500)

            try {
                _uiState.value = _uiState.value.copy(isLoading = true)

                val result = if (query.isBlank()) {
                    val currentCategory = _uiState.value.selectedCategoryId
                    if (currentCategory == null) recipeRepository.getDish()
                    else recipeRepository.getDishesByCategory(currentCategory)
                }
                else recipeRepository.searchDishes(query)

                _uiState.value = _uiState.value.copy(isLoading = false, dish = result, errorMessage = null)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = "Loi tim kiem ${e.message}")
            }
        }
    }
}