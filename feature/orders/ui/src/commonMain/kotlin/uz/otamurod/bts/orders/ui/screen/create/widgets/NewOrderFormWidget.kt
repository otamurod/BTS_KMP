package uz.otamurod.bts.orders.ui.screen.create.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import uz.otamurod.bts.core.domain.model.LocationStatus
import uz.otamurod.bts.core.ui.map.OrderMapStop
import uz.otamurod.bts.orders.resources.Res
import uz.otamurod.bts.orders.resources.address_required
import uz.otamurod.bts.orders.resources.address_unresolved
import uz.otamurod.bts.orders.resources.confirm_order
import uz.otamurod.bts.orders.resources.delivery_input
import uz.otamurod.bts.orders.resources.pickup_input
import uz.otamurod.bts.orders.resources.retry
import uz.otamurod.bts.orders.resources.route_error
import uz.otamurod.bts.orders.resources.same_order_stop
import uz.otamurod.bts.orders.resources.save_order_error
import uz.otamurod.bts.orders.ui.model.AddressError
import uz.otamurod.bts.orders.ui.model.NewOrderAddress
import uz.otamurod.bts.orders.ui.model.NewOrderError
import uz.otamurod.bts.orders.ui.model.NewOrderState
import uz.otamurod.bts.orders.ui.screen.main.widgets.LocationNoticeWidget
import uz.otamurod.bts.orders.ui.screen.main.widgets.OrdersPalette

@Composable
internal fun NewOrderFormWidget(
    state: NewOrderState,
    mapEnabled: Boolean,
    maxHeight: Dp,
    onEdit: (OrderMapStop, String) -> Unit,
    onRetry: (OrderMapStop) -> Unit,
    onSettings: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val enabled = mapEnabled && !state.saving

    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = maxHeight)
            .background(
                color = Color.White,
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                ),
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        when (state.location) {
            LocationStatus.PermissionRequired, LocationStatus.PermissionDenied -> {
                LocationNoticeWidget(LocationStatus.PermissionDenied, onSettings)
            }

            LocationStatus.ServicesDisabled -> LocationNoticeWidget(state.location, onSettings)

            else -> Unit
        }

        AddressField(
            label = Res.string.pickup_input,
            field = state.pickup,
            loading = state.awaitingPickupFix && mapEnabled && state.location == LocationStatus.WaitingForFix,
            enabled = enabled,
            onEdit = {
                onEdit(OrderMapStop.PICKUP, it)
            },
            onRetry = {
                onRetry(OrderMapStop.PICKUP)
            },
        )

        AddressField(
            label = Res.string.delivery_input,
            field = state.delivery,
            enabled = enabled,
            onEdit = {
                onEdit(OrderMapStop.DELIVERY, it)
            },
            onRetry = {
                onRetry(OrderMapStop.DELIVERY)
            },
        )

        state.submitError?.let {
            Text(
                text = stringResource(
                    when (it) {
                        NewOrderError.SAME_STOP -> Res.string.same_order_stop
                        NewOrderError.ROUTE -> Res.string.route_error
                        NewOrderError.SAVE -> Res.string.save_order_error
                    },
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }

        Button(
            onClick = onConfirm,
            enabled = enabled && (!state.isOffline || state.route != null),
            colors = ButtonDefaults.buttonColors(containerColor = OrdersPalette.green),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
        ) {
            if (state.saving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                )
            } else {
                Text(text = stringResource(Res.string.confirm_order))
            }
        }
    }
}

@Composable
private fun AddressField(
    label: StringResource,
    field: NewOrderAddress,
    enabled: Boolean,
    onEdit: (String) -> Unit,
    onRetry: () -> Unit,
    loading: Boolean = false,
) {
    OutlinedTextField(
        value = field.text,
        onValueChange = onEdit,
        label = {
            Text(stringResource(label))
        },
        trailingIcon = if (loading || field.loading) {
            {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                )
            }
        } else if (field.error == AddressError.UNRESOLVED) {
            {
                TextButton(
                    onClick = onRetry,
                    enabled = enabled,
                ) {
                    Text(text = stringResource(Res.string.retry))
                }
            }
        } else {
            null
        },
        supportingText = field.error?.let {
            {
                Text(
                    stringResource(
                        if (it ==
                            AddressError.REQUIRED
                        ) {
                            Res.string.address_required
                        } else {
                            Res.string.address_unresolved
                        },
                    ),
                )
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = OrdersPalette.green,
            unfocusedBorderColor = OrdersPalette.green,
        ),
        shape = RoundedCornerShape(14.dp),
        isError = field.error != null,
        enabled = enabled,
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Preview(showBackground = true, widthDp = 375)
@Composable
private fun NewOrderFormWidgetPreview() {
    MaterialTheme {
        NewOrderFormWidget(
            state = NewOrderState(),
            mapEnabled = true,
            maxHeight = 320.dp,
            onEdit = { _, _ -> },
            onRetry = {},
            onSettings = {},
            onConfirm = {},
        )
    }
}
