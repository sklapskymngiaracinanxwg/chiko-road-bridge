package com.vaqdodo1.gudbot.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vaqdodo1.gudbot.R
import com.vaqdodo1.gudbot.core.di.ServiceLocator
import com.vaqdodo1.gudbot.core.theme.AccentGold
import com.vaqdodo1.gudbot.core.theme.BackgroundDeep
import com.vaqdodo1.gudbot.core.theme.BackgroundNight
import com.vaqdodo1.gudbot.core.theme.CartCrimson
import com.vaqdodo1.gudbot.core.theme.CartGreen
import com.vaqdodo1.gudbot.core.theme.SurfaceRaised
import com.vaqdodo1.gudbot.core.theme.TextMuted
import com.vaqdodo1.gudbot.core.theme.TextPrimary
import com.vaqdodo1.gudbot.core.theme.TextSecondary
import com.vaqdodo1.gudbot.core.ui.PlankSurface
import com.vaqdodo1.gudbot.core.ui.RoundIconButton
import com.vaqdodo1.gudbot.core.ui.ScreenBackground
import com.vaqdodo1.gudbot.core.ui.ScreenHeader
import com.vaqdodo1.gudbot.core.ui.SecondaryButton
import com.vaqdodo1.gudbot.domain.model.FlowSpeed

@Composable
fun SettingsPanel(onMenu: () -> Unit) {
    val viewModel: SettingsViewModel = viewModel(factory = ServiceLocator.factory)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsContent(
        state = state,
        onFlowSpeed = viewModel::onFlowSpeed,
        onRouteMarkers = viewModel::onRouteMarkers,
        onReset = viewModel::onResetTapped,
        onMenu = onMenu
    )
}

@Composable
private fun SettingsContent(
    state: SettingsUiState,
    onFlowSpeed: (FlowSpeed) -> Unit,
    onRouteMarkers: (Boolean) -> Unit,
    onReset: () -> Unit,
    onMenu: () -> Unit
) {
    ScreenBackground(
        overlay = listOf(
            0f to BackgroundDeep.copy(alpha = 0.90f),
            0.5f to BackgroundNight.copy(alpha = 0.86f),
            1f to BackgroundDeep.copy(alpha = 0.94f)
        ),
        glow = AccentGold.copy(alpha = 0.05f)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
        ) {
            ScreenHeader(
                title = stringResource(R.string.settings_title),
                leading = {
                    RoundIconButton(
                        painter = painterResource(R.drawable.icon_home),
                        label = stringResource(R.string.home_desc),
                        onClick = onMenu
                    )
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            PlankSurface(modifier = Modifier.fillMaxWidth(), radius = 18.dp) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.flow_speed),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.W700,
                        letterSpacing = 1.8.sp,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        SpeedSegment(
                            label = stringResource(R.string.speed_calm),
                            selected = state.flowSpeed == FlowSpeed.CALM,
                            onClick = { onFlowSpeed(FlowSpeed.CALM) },
                            modifier = Modifier.weight(1f)
                        )
                        SpeedSegment(
                            label = stringResource(R.string.speed_standard),
                            selected = state.flowSpeed == FlowSpeed.STANDARD,
                            onClick = { onFlowSpeed(FlowSpeed.STANDARD) },
                            modifier = Modifier.weight(1f)
                        )
                        SpeedSegment(
                            label = stringResource(R.string.speed_rush),
                            selected = state.flowSpeed == FlowSpeed.RUSH,
                            onClick = { onFlowSpeed(FlowSpeed.RUSH) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.speed_note),
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        fontWeight = FontWeight.W600,
                        color = TextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            PlankSurface(modifier = Modifier.fillMaxWidth(), radius = 18.dp) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(R.string.route_markers),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.W700,
                            letterSpacing = 1.8.sp,
                            color = TextPrimary
                        )
                        val switchState = stringResource(
                            if (state.routeMarkers) R.string.markers_on else R.string.markers_off
                        )
                        Switch(
                            checked = state.routeMarkers,
                            onCheckedChange = onRouteMarkers,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = BackgroundDeep,
                                checkedTrackColor = AccentGold,
                                uncheckedThumbColor = TextMuted,
                                uncheckedTrackColor = SurfaceRaised
                            ),
                            modifier = Modifier.semantics { stateDescription = switchState }
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.markers_note),
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        fontWeight = FontWeight.W600,
                        color = TextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            SecondaryButton(
                text = stringResource(
                    if (state.confirmingReset) R.string.confirm_reset else R.string.reset_progress
                ),
                onClick = onReset,
                accent = CartCrimson,
                modifier = Modifier.fillMaxWidth()
            )

            if (state.cleared) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.progress_cleared),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.W800,
                    letterSpacing = 2.sp,
                    color = CartGreen,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = stringResource(R.string.disclaimer),
                fontSize = 11.sp,
                lineHeight = 15.sp,
                fontWeight = FontWeight.W600,
                letterSpacing = 0.8.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            SecondaryButton(
                text = stringResource(R.string.menu),
                onClick = onMenu,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SpeedSegment(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(48.dp)
            .background(if (selected) AccentGold else SurfaceRaised.copy(alpha = 0.9f), shape)
            .border(1.dp, AccentGold.copy(alpha = if (selected) 0f else 0.26f), shape)
            .clickable(onClick = onClick)
            .semantics { stateDescription = label }
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.W800,
            letterSpacing = 1.2.sp,
            color = if (selected) BackgroundDeep else TextSecondary
        )
    }
}
