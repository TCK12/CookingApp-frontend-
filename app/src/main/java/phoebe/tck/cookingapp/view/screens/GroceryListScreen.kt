package phoebe.tck.cookingapp.view.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import phoebe.tck.cookingapp.local.CartDishEntity
import phoebe.tck.cookingapp.viewmodel.GroceryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroceryListScreen(
    viewModel: GroceryViewModel = viewModel()
) {
    val context = LocalContext.current

    // Thu thập State từ ViewModel
    val cartDishes by viewModel.cartDishes.collectAsState()
    val expandedDishIds by viewModel.expandedDishIds.collectAsState()
    val checkedIngredients by viewModel.checkedIngredients.collectAsState()

    // Tự động load dữ liệu từ Room khi mở màn hình
    LaunchedEffect(Unit) {
        viewModel.loadCartDishes(context)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // --- Header Tổng ---
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Giỏ đi chợ",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Bạn có ${cartDishes.size} món ăn trong giỏ",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.Gray
            )
        }

        // --- Danh sách Món ăn ---
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(cartDishes, key = { it.id }) { dish ->
                val isExpanded = expandedDishIds.contains(dish.id)
                val checkedSet = checkedIngredients[dish.id] ?: emptySet()

                DishGroceryCard(
                    dish = dish,
                    isExpanded = isExpanded,
                    checkedSet = checkedSet,
                    onToggleExpand = { viewModel.toggleExpand(dish.id) },
                    onDeleteDish = { viewModel.deleteDishFromCart(dish.id, context) },
                    onToggleIngredient = { index -> viewModel.toggleIngredientCheck(dish.id, index) }
                )
            }
        }
    }
}

// --- Component Thẻ Món Ăn (Chứa thanh tiến trình & nguyên liệu con) ---
@Composable
fun DishGroceryCard(
    dish: CartDishEntity,
    isExpanded: Boolean,
    checkedSet: Set<Int>,
    onToggleExpand: () -> Unit,
    onDeleteDish: () -> Unit,
    onToggleIngredient: (Int) -> Unit
) {
    val totalIngredients = dish.ingredients.size
    val boughtIngredients = checkedSet.size
    val progress = if (totalIngredients > 0) boughtIngredients.toFloat() / totalIngredients else 0f
    val animatedProgress by animateFloatAsState(targetValue = progress, label = "progressAnim")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // 1. Dòng tiêu đề món ăn (Click để mở rộng)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpand() }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = dish.imageUrl,
                    contentDescription = dish.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(12.dp))
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = dish.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$boughtIngredients/$totalIngredients nguyên liệu",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // Nút xóa món ăn khỏi giỏ đi chợ
                IconButton(onClick = onDeleteDish) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Xóa món",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                    )
                }

                // Icon Mũi tên chỉ xuống/lên
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = Color.Gray
                )
            }

            // 2. Nội dung chi tiết (Thanh tiến trình & Danh sách nguyên liệu)
            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {

                    // Thanh tiến trình riêng của món này
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Danh sách nguyên liệu (Render bằng Column vì nó nằm trong LazyColumn rồi)
                    dish.ingredients.forEachIndexed { index, ingredientName ->
                        val isBought = checkedSet.contains(index)
                        val quantity = dish.quantity.getOrNull(index) ?: ""

                        IngredientCheckRow(
                            name = ingredientName,
                            amount = quantity,
                            isBought = isBought,
                            onCheckedChange = { onToggleIngredient(index) }
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

// --- Component Từng Dòng Nguyên Liệu ---
@Composable
fun IngredientCheckRow(
    name: String,
    amount: String,
    isBought: Boolean,
    onCheckedChange: () -> Unit
) {
    val rowAlpha = if (isBought) 0.5f else 1f
    val textDecoration = if (isBought) TextDecoration.LineThrough else TextDecoration.None

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(rowAlpha)
            .clickable { onCheckedChange() }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = isBought,
            onCheckedChange = { onCheckedChange() },
            colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                textDecoration = textDecoration
            )
            Text(
                text = amount,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray,
                textDecoration = textDecoration
            )
        }
    }
}