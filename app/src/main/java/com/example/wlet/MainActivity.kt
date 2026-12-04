package com.example.wlet

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.res.stringResource
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.wlet.data.local.entities.Transaction
import com.example.wlet.ui.FinanceViewModel
import com.example.wlet.ui.FinanceViewModelFactory
import com.example.wlet.ui.dashboard.DashboardScreenContent
import com.example.wlet.ui.home.AddEditTransactionSheetContent
import com.example.wlet.ui.home.FloatingDock
import com.example.wlet.ui.home.HomeScreenContent
import com.example.wlet.ui.savings.SavingTargetsScreen
import com.example.wlet.ui.settings.SettingsScreenContent
import com.example.wlet.ui.theme.WletTheme
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val viewModel: FinanceViewModel by viewModels {
        val app = application as WletApplication
        FinanceViewModelFactory(app, app.repository, app.settingsManager)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        super.onCreate(savedInstanceState)
        
        val app = application as WletApplication
        val savedLang = app.settingsManager.language
        val appLocale = LocaleListCompat.forLanguageTags(savedLang)
        if (AppCompatDelegate.getApplicationLocales() != appLocale) {
            AppCompatDelegate.setApplicationLocales(appLocale)
        }
        
        enableEdgeToEdge()
        setContent {
            WletTheme {
                MainContainer(viewModel, intent)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContainer(viewModel: FinanceViewModel, intent: Intent?) {
    val pagerState = rememberPagerState(pageCount = { 4 })
    val coroutineScope = rememberCoroutineScope()
    val categories by viewModel.allCategories.collectAsState(initial = emptyList())

    val addEditSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showAddEditSheet by remember { mutableStateOf(false) }
    var transactionToEdit by remember { mutableStateOf<Transaction?>(null) }

    LaunchedEffect(intent) {
        if (intent?.getBooleanExtra("SHOW_ADD_SHEET", false) == true) {
            transactionToEdit = null
            showAddEditSheet = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF0ECE9))
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            userScrollEnabled = true
        ) { page ->
            when (page) {
                0 -> HomeScreenContent(
                    viewModel = viewModel,
                    onShowEditSheet = { transaction ->
                        transactionToEdit = transaction
                        showAddEditSheet = true
                    }
                )
                1 -> DashboardScreenContent(viewModel)
                2 -> SavingTargetsScreen(
                    viewModel = viewModel,
                    onBack = {
                        coroutineScope.launch { pagerState.animateScrollToPage(0) }
                    }
                )
                3 -> SettingsScreenContent(viewModel)
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
        ) {
            FloatingDock(
                onHomeClick = {
                    coroutineScope.launch { pagerState.animateScrollToPage(0) }
                },
                onDashboardClick = {
                    coroutineScope.launch { pagerState.animateScrollToPage(1) }
                },
                onSavingsClick = {
                    coroutineScope.launch { pagerState.animateScrollToPage(2) }
                },
                onSettingsClick = {
                    coroutineScope.launch { pagerState.animateScrollToPage(3) }
                },
                onAddClick = {
                    transactionToEdit = null
                    showAddEditSheet = true
                }
            )
        }

        if (showAddEditSheet) {
            ModalBottomSheet(
                onDismissRequest = { showAddEditSheet = false },
                sheetState = addEditSheetState,
                containerColor = Color(0xFFF0ECE9)
            ) {
                AddEditTransactionSheetContent(
                    title = if (transactionToEdit == null) stringResource(R.string.add_transaction) else stringResource(R.string.edit_transaction),
                    transaction = transactionToEdit,
                    categories = categories,
                    onSave = { name, amount, desc, categoryName, type, paymentMethod, tags ->
                        coroutineScope.launch {
                            val categoryId = viewModel.getOrCreateCategory(categoryName, type)
                            if (transactionToEdit == null) {
                                viewModel.insert(
                                    Transaction(
                                        name = name,
                                        amount = amount,
                                        date = System.currentTimeMillis(),
                                        description = desc,
                                        categoryId = categoryId,
                                        transactionType = type,
                                        paymentMethod = paymentMethod,
                                        tags = tags
                                    )
                                )
                            } else {
                                viewModel.update(
                                    transactionToEdit!!.copy(
                                        name = name,
                                        amount = amount,
                                        description = desc,
                                        categoryId = categoryId,
                                        transactionType = type,
                                        paymentMethod = paymentMethod,
                                        tags = tags
                                    )
                                )
                            }
                            showAddEditSheet = false
                        }
                    }
                )
            }
        }
    }
}
