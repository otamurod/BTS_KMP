package uz.otamurod.bts.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import uz.otamurod.bts.navigation.widgets.OrdersBottomBarWidget
import uz.otamurod.bts.orders.ui.screen.create.NewOrderScreen
import uz.otamurod.bts.orders.ui.screen.detail.OrderDetailScreen
import uz.otamurod.bts.orders.ui.screen.main.OrdersScreen

@Suppress("ModifierRequired")
@Composable
fun OrdersNavigation(mapEnabled: Boolean) {
    val backStack = rememberNavBackStack(
        configuration = routeSerializers,
        OrdersRoute.Main,
    )
    val selectedTab = backStack.lastOrNull() as? OrdersRoute.Tab
    var resetOrdersSearch by rememberSaveable { mutableStateOf(false) }

    fun goBack() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding(),
        containerColor = MaterialTheme.colorScheme.surface,
        bottomBar = {
            if (selectedTab != null) {
                OrdersBottomBarWidget(
                    homeSelected = selectedTab == OrdersRoute.Main,
                    onSelectHome = {
                        if (backStack.lastOrNull() == OrdersRoute.New) {
                            goBack()
                        }
                    },
                    onSelectNew = {
                        if (backStack.lastOrNull() == OrdersRoute.Main) {
                            backStack.add(OrdersRoute.New)
                        }
                    },
                )
            }
        },
    ) { padding ->
        NavDisplay(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding),
            backStack = backStack,
            onBack = ::goBack,
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            entryProvider = entryProvider {
                entry<OrdersRoute.Main> {
                    OrdersScreen(
                        resetSearch = resetOrdersSearch,
                        onSearchReset = { resetOrdersSearch = false },
                        onOrderClick = { id ->
                            if (backStack.lastOrNull() == OrdersRoute.Main) {
                                backStack.add(OrdersRoute.Detail(id))
                            }
                        },
                    )
                }

                entry<OrdersRoute.New> {
                    NewOrderScreen(
                        mapEnabled = mapEnabled,
                        onBack = {
                            if (backStack.lastOrNull() == OrdersRoute.New) {
                                goBack()
                            }
                        },
                        onCreated = {
                            resetOrdersSearch = true
                            if (backStack.lastOrNull() == OrdersRoute.New) {
                                goBack()
                            }
                        },
                    )
                }

                entry<OrdersRoute.Detail> { route ->
                    OrderDetailScreen(
                        orderId = route.orderId,
                        mapEnabled = mapEnabled,
                        onBack = {
                            if (backStack.lastOrNull() == route) {
                                goBack()
                            }
                        },
                    )
                }
            },
        )
    }
}
