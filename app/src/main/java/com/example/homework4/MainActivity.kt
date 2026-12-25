package com.example.homework4

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.homework4.ui.theme.HomeWork4Theme
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class Movie(
    val id: Int,
    val title: String,
    val date: LocalDate
)

enum class SortType(val title: String) {
    ALPHABET("По алфавиту"),
    ID("По ID"),
    DATE_DESC("По дате (сначала новые)")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HomeWork4Theme {
                MainScreen()
            }
        }
    }
}

private val moviesList = listOf(
    Movie(107, "Интерстеллар", LocalDate.of(2014, 11, 7)),
    Movie(102, "Побег из Шоушенка", LocalDate.of(1994, 9, 23)),
    Movie(119, "Дюна: Часть вторая", LocalDate.of(2024, 3, 1)),
    Movie(105, "Начало", LocalDate.of(2010, 7, 16)),
    Movie(114, "Унесённые призраками", LocalDate.of(2001, 7, 20)),
    Movie(101, "Крёстный отец", LocalDate.of(1972, 3, 24)),
    Movie(112, "Матрица", LocalDate.of(1999, 3, 31)),
    Movie(120, "Оппенгеймер", LocalDate.of(2023, 7, 21)),
    Movie(108, "Тёмный рыцарь", LocalDate.of(2008, 7, 18)),
    Movie(103, "Бойцовский клуб", LocalDate.of(1999, 10, 15)),
    Movie(116, "Паразиты", LocalDate.of(2019, 5, 30)),
    Movie(104, "Властелин колец", LocalDate.of(2003, 12, 17)),
    Movie(111, "Зелёная миля", LocalDate.of(1999, 12, 10)),
    Movie(115, "Форрест Гамп", LocalDate.of(1994, 7, 6)),
    Movie(109, "Криминальное чтиво", LocalDate.of(1994, 10, 14)),
    Movie(118, "Человек-паук", LocalDate.of(2023, 6, 2)),
    Movie(106, "Гладиатор", LocalDate.of(2000, 5, 5)),
    Movie(113, "Остров проклятых", LocalDate.of(2010, 2, 19)),
    Movie(110, "Бегущий по лезвию 2049", LocalDate.of(2017, 10, 6)),
    Movie(117, "Амели", LocalDate.of(2001, 4, 25))
)

private val onboardingImages = listOf(
    R.drawable.onboarding_1,
    R.drawable.onboarding_2,
    R.drawable.onboarding_3,
    R.drawable.onboarding_4,
    R.drawable.onboarding_5
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE) }

    var showOnboarding by remember {
        mutableStateOf(!prefs.getBoolean("onboarding_done", false))
    }

    var sortType by remember {
        val saved = prefs.getString("sort_type", SortType.ALPHABET.name)
        val initial = SortType.entries.find { it.name == saved } ?: SortType.ALPHABET
        mutableStateOf(initial)
    }

    var showSortSheet by remember { mutableStateOf(false) }

    val sortedMovies = remember(sortType) {
        when (sortType) {
            SortType.ALPHABET -> moviesList.sortedBy { it.title }
            SortType.ID -> moviesList.sortedBy { it.id }
            SortType.DATE_DESC -> moviesList.sortedByDescending { it.date }
        }
    }

    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd.MM.yyyy") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Каталог фильмов") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showSortSheet = true }) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_sort),
                    contentDescription = "Сортировка"
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(sortedMovies, key = { it.id }) { movie ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "ID: ${movie.id}", style = MaterialTheme.typography.labelMedium)
                            Text(
                                text = movie.date.format(dateFormatter),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = movie.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showSortSheet) {
        SortBottomSheet(
            selected = sortType,
            onSelect = { newSort ->
                sortType = newSort
                prefs.edit().putString("sort_type", newSort.name).commit()
                showSortSheet = false
            },
            onDismiss = { showSortSheet = false }
        )
    }

    if (showOnboarding) {
        OnboardingBottomSheet(
            onFinish = {
                prefs.edit().putBoolean("onboarding_done", true).commit()
                showOnboarding = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingBottomSheet(onFinish: () -> Unit) {
    var page by remember { mutableIntStateOf(0) }
    val lastIndex = onboardingImages.lastIndex

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { it != SheetValue.Hidden }
    )

    ModalBottomSheet(
        onDismissRequest = {},
        sheetState = sheetState,
        dragHandle = null,
        properties = ModalBottomSheetProperties(shouldDismissOnBackPress = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedContent(
                targetState = page,
                transitionSpec = {
                    if (targetState > initialState) {
                        (slideInHorizontally(tween(300)) { it } + fadeIn()) togetherWith
                            (slideOutHorizontally(tween(300)) { -it } + fadeOut())
                    } else {
                        (slideInHorizontally(tween(300)) { -it } + fadeIn()) togetherWith
                            (slideOutHorizontally(tween(300)) { it } + fadeOut())
                    }
                },
                label = "onboarding"
            ) { currentPage ->
                Image(
                    painter = painterResource(id = onboardingImages[currentPage]),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f)
                        .clip(RoundedCornerShape(16.dp))
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            DotsIndicator(total = onboardingImages.size, selected = page)

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { if (page > 0) page-- },
                    enabled = page > 0,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Назад")
                }

                Button(
                    onClick = {
                        if (page == lastIndex) {
                            onFinish()
                        } else {
                            page++
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (page == lastIndex) "Завершить" else "Вперед")
                }
            }
        }
    }
}

@Composable
fun DotsIndicator(total: Int, selected: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until total) {
            val color by animateColorAsState(
                targetValue = if (i == selected) Color(0xFF4CD964) else Color.White,
                label = "dot"
            )
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .shadow(2.dp, CircleShape)
                    .clip(CircleShape)
                    .background(color)
                    .border(1.dp, Color(0xFFBDBDBD), CircleShape)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SortBottomSheet(
    selected: SortType,
    onSelect: (SortType) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = "Сортировка",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            SortType.entries.forEach { option ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(option) }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = option == selected,
                        onClick = { onSelect(option) }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = option.title, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}
