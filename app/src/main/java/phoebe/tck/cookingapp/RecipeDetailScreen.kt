package phoebe.tck.cookingapp

import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import phoebe.tck.cookingapp.viewmodel.RecipeDetailViewModel

// --- GIỮ NGUYÊN: Cấu trúc data class Ingredient bổ trợ cho giao diện cũ của bạn ---
data class Ingredient(val name: String, val amount: String)

// --- Giao diện Màn hình Chi tiết (Đã kết nối ViewModel nhưng giữ nguyên kiến trúc UI) ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(
    recipeId: String?,
    onBackClick: () -> Unit,
    viewModel: RecipeDetailViewModel = viewModel() // Tích hợp ViewModel mới
) {
    val uiState by viewModel.uiState.collectAsState()
    val isInCart by viewModel.isInCart.collectAsState()
    val context = LocalContext.current

    // Tự động kích hoạt gọi API tải chi tiết khi nhận được id từ Navigation
    LaunchedEffect(recipeId) {
        recipeId?.let {
            viewModel.fetchDishDetail(it)
            viewModel.observeCartStatus(it, context)
        }
    }

    // Quản lý trạng thái UI cũ của bạn
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Nguyên liệu", "Cách làm")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (uiState.isLoading) {
            // Hiển thị loading trong lúc đợi dữ liệu từ API về
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
        else if (uiState.errorMessage != null) {
            // Hiển thị thông báo nếu xảy ra lỗi đường truyền
            Text(
                text = uiState.errorMessage ?: "Đã xảy ra lỗi",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.align(Alignment.Center)
            )
        }
        else {
            // Khi có dữ liệu thật từ database, map các trường dữ liệu vào đúng giao diện cũ của bạn
            uiState.dish?.let { dish ->

                // Chuẩn hóa dữ liệu độ khó (0 -> Dễ, 1 -> Trung bình, 2 -> Khó) để đưa vào giao diện
                val difficultyText = when (dish.difficulty) {
                    0 -> "Dễ"
                    1 -> "Trung bình"
                    else -> "Khó"
                }

                // Kết hợp mảng tên nguyên liệu và khối lượng song song từ API thành List<Ingredient> cũ của bạn
                val mappedIngredients = dish.ingredients.mapIndexed { index, name ->
                    Ingredient(
                        name = name,
                        amount = dish.quantity.getOrNull(index) ?: ""
                    )
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Phần 1: Ảnh Hero & Các nút tương tác nổi (GIỮ NGUYÊN HOÀN TOÀN)
                    item {
                        Box(modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)) {
                            // Ảnh món ăn lấy từ dữ liệu thật
                            AsyncImage(
                                model = dish.imageUrl,
                                contentDescription = "Ảnh chi tiết ${dish.name}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )

                            // Lớp phủ gradient đen nhạt ở trên cùng để dễ nhìn nút Back
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(80.dp)
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Black.copy(alpha = 0.6f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )

                            // Thanh Top Bar trong suốt
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 40.dp, start = 16.dp, end = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Nút Back
                                IconButton(
                                    onClick = onBackClick,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.4f))
                                ) {
                                    Icon(Icons.Default.ArrowBack, contentDescription = "Quay lại", tint = Color.White)
                                }

                                val buttonBgColor = if (isInCart) Color(0xFFFF9800) else Color.Black.copy(alpha = 0.4f)
                                val iconTint = Color.White

                                // Nút Shopping Cart
                                IconButton(
                                    onClick = {
                                        // Thực hiện đảo trạng thái trong Database
                                        viewModel.toggleCart(dish, context)

                                        // Hiển thị Toast thông báo tương ứng với hành động hiện tại
                                        if (!isInCart) {
                                            Toast.makeText(context, "Đã thêm thành công món ${dish.name} vào giỏ đi chợ!", Toast.LENGTH_SHORT).show()
                                        } else {
                                            Toast.makeText(context, "Đã xóa món ${dish.name} khỏi giỏ đi chợ!", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(buttonBgColor) // Áp dụng màu nền động
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ShoppingCart,
                                        contentDescription = "Giỏ hàng đi chợ",
                                        tint = iconTint
                                    )
                                }
                            }
                        }
                    }

                    // Phần 2: Thông tin tiêu đề & Thông số (DỮ LIỆU THẬT)
                    item {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = dish.name,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Bởi ${dish.author}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            // Hàng thông số (Rating, Thời gian, Độ khó)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                InfoChip(icon = { Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFC107), modifier = Modifier.size(20.dp)) }, text = "${dish.rating}")
                                InfoChip(icon = { Text("🕒") }, text = "${dish.time} phút")
                                InfoChip(icon = { Text("🔥") }, text = difficultyText)
                            }
                        }
                    }

                    // Phần 3: TabRow chuyển đổi Nguyên liệu / Cách làm (GIỮ NGUYÊN HOÀN TOÀN)
                    item {
                        TabRow(
                            selectedTabIndex = selectedTabIndex,
                            containerColor = MaterialTheme.colorScheme.background,
                            contentColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            tabs.forEachIndexed { index, title ->
                                Tab(
                                    selected = selectedTabIndex == index,
                                    onClick = { selectedTabIndex = index },
                                    text = {
                                        Text(
                                            text = title,
                                            fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal,
                                            color = if (selectedTabIndex == index) MaterialTheme.colorScheme.primary else Color.Gray
                                        )
                                    }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Phần 4: Nội dung của Tab (DỮ LIỆU THẬT)
                    if (selectedTabIndex == 0) {
                        // Danh sách Nguyên liệu thật sau khi map
                        itemsIndexed(mappedIngredients) { _, ingredient ->
                            IngredientItem(ingredient)
                        }
                        item { Spacer(modifier = Modifier.height(32.dp)) }
                    } else {
                        // Danh sách Các bước làm thật từ database
                        itemsIndexed(dish.recipes) { index, step ->
                            StepItem(stepNumber = index + 1, instruction = step)
                        }
                        item { Spacer(modifier = Modifier.height(32.dp)) }
                    }
                }
            }
        }
    }
}

// --- GIỮ NGUYÊN HOÀN TOÀN: Các thành phần giao diện con (InfoChip, IngredientItem, StepItem) của bạn ---
@Composable
fun InfoChip(icon: @Composable () -> Unit, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        icon()
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = text, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun IngredientItem(ingredient: Ingredient) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = ingredient.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = ingredient.amount, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        }
    }
    HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
}

@Composable
fun StepItem(stepNumber: Int, instruction: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        // Cục hiển thị số bước
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "$stepNumber", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Nội dung bước làm
        Text(
            text = instruction,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
            lineHeight = TextUnit(24f, TextUnitType.Sp)
        )
    }
}