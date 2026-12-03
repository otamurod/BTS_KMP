package uz.otamurod.bts.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import org.jetbrains.compose.resources.stringResource
import uz.otamurod.bts.navigation.widgets.TabItemWidget
import uz.otamurod.bts.orders.ui.screen.create.NewOrderScreen
import uz.otamurod.bts.orders.ui.screen.detail.OrderDetailScreen
import uz.otamurod.bts.orders.ui.screen.main.OrdersScreen
import uz.otamurod.bts.resources.Res
import uz.otamurod.bts.resources.ic_add
import uz.otamurod.bts.resources.ic_home
import uz.otamurod.bts.resources.tab_home
import uz.otamurod.bts.resources.tab_new_order

@Suppress("ModifierRequired")
@Composable
fun OrdersNavigation(mapEnabled: Boolean) {
    val backStack = rememberNavBackStack(
        configuration = routeSerializers,
        OrdersRoute.Main,
    )

    var resetOrdersSearch by rememberSaveable { mutableStateOf(false) }

    NavDisplay(
        backStack = backStack,
        onBack = {
            if (backStack.size > 1) {
                backStack.removeAt(backStack.lastIndex)
            }
        },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<OrdersRoute.Main> {
                AppScaffold(
                    selectedTab = OrdersRoute.Main,
                    onSelectHome = {},
                    onSelectNew = {
                        backStack.add(OrdersRoute.New)
                    },
                ) {
                    OrdersScreen(
                        resetSearch = resetOrdersSearch,
                        onSearchReset = { resetOrdersSearch = false },
                        onOrderClick = {
                            backStack.add(OrdersRoute.Detail(it))
                        },
                    )
                }
            }
            entry<OrdersRoute.New> {
                AppScaffold(
                    selectedTab = OrdersRoute.New,
                    onSelectHome = {
                        backStack.removeAt(backStack.lastIndex)
                    },
                    onSelectNew = {},
                ) {
                    NewOrderScreen(
                        mapEnabled = mapEnabled,
                        onBack = { backStack.removeAt(backStack.lastIndex) },
                        onCreated = {
                            resetOrdersSearch = true
                            backStack.removeAt(backStack.lastIndex)
                        },
                    )
                }
            }
            entry<OrdersRoute.Detail> { route ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding(),
                ) {
                    OrderDetailScreen(
                        orderId = route.orderId,
                        mapEnabled = mapEnabled,
                        onBack = {
                            backStack.removeAt(backStack.lastIndex)
                        },
                    )
                }
            }
        },
    )
}

@Composable
private fun AppScaffold(
    selectedTab: OrdersRoute,
    onSelectHome: () -> Unit,
    onSelectNew: () -> Unit,
    content: @Composable () -> Unit,
) {
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .background(Color.White),
        containerColor = Color.White,
        bottomBar = {
            BottomAppBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp)
                    .background(Color.White),
            ) {
                TabItemWidget(
                    modifier = Modifier.weight(1f),
                    title = stringResource(Res.string.tab_home),
                    selected = selectedTab == OrdersRoute.Main,
                    onClick = onSelectHome,
                    icon = Res.drawable.ic_home,
                )

                TabItemWidget(
                    modifier = Modifier.weight(1f),
                    title = stringResource(Res.string.tab_new_order),
                    selected = selectedTab == OrdersRoute.New,
                    onClick = onSelectNew,
                    icon = Res.drawable.ic_add,
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            content()
        }
    }
}
