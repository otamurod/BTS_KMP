# Compose screen guidance

Screens own ViewModel acquisition, state collection, lifecycle-sensitive work, and navigation callbacks. A screen passes
immutable state to a stateless view.

```kotlin
@Composable
fun OrdersScreen(
    viewModel: OrdersViewModel = koinViewModel(),
) {
    OrdersView(state = viewModel.state)
}
```

Views render state and emit intent callbacks. Reusable widgets do not know routes, navigators, repositories, DAOs, or
ViewModels.

Preview composables call the stateless view directly. They use `SampleDataProvider` from the domain module for
deterministic order data. This keeps previews free from Koin and preserves the dependency direction between UI and data.

User-facing text belongs in Compose resources. The current product scope uses Uzbek Latin strings only.

