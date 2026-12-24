package com.vaqdodo1.gudbot.presentation.levels

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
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
import com.vaqdodo1.gudbot.core.ui.RoundIconButton
import com.vaqdodo1.gudbot.core.ui.SchemeCard
import com.vaqdodo1.gudbot.core.ui.ScreenBackground
import com.vaqdodo1.gudbot.core.ui.ScreenHeader
import com.vaqdodo1.gudbot.core.ui.SecondaryButton

@Composable
fun LevelSelectPanel(
    onScheme: (Int) -> Unit,
    onMenu: () -> Unit
) {
    val viewModel: LevelSelectViewModel = viewModel(factory = ServiceLocator.factory)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LevelSelectContent(state = state, onScheme = onScheme, onMenu = onMenu)
}

@Composable
private fun LevelSelectContent(
    state: LevelSelectUiState,
    onScheme: (Int) -> Unit,
    onMenu: () -> Unit
) {
    ScreenBackground(
        overlay = listOf(
            0f to BackgroundDeep.copy(alpha = 0.90f),
            0.5f to BackgroundNight.copy(alpha = 0.84f),
            1f to BackgroundDeep.copy(alpha = 0.94f)
        ),
        glow = AccentGold.copy(alpha = 0.06f)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
        ) {
            ScreenHeader(
                title = stringResource(R.string.schemes_title),
                subtitle = stringResource(
                    R.string.stars_counter,
                    state.totalStars,
                    state.maxStars
                ),
                leading = {
                    RoundIconButton(
                        painter = painterResource(R.drawable.icon_home),
                        label = stringResource(R.string.home_desc),
                        onClick = onMenu
                    )
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                for (rowIndex in 0 until 4) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        for (columnIndex in 0 until 2) {
                            val index = rowIndex * 2 + columnIndex
                            val scheme = state.schemes.getOrNull(index)
                            if (scheme == null) {
                                Spacer(modifier = Modifier.weight(1f))
                            } else {
                                val stars = state.stars.getOrElse(index) { 0 }
                                SchemeCard(
                                    scheme = scheme,
                                    stars = stars,
                                    locked = index + 1 > state.unlockedScheme,
                                    played = stars > 0,
                                    onClick = { onScheme(index) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.disclaimer),
                fontSize = 10.sp,
                fontWeight = FontWeight.W600,
                letterSpacing = 0.8.sp,
                color = AccentGold.copy(alpha = 0.45f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            SecondaryButton(
                text = stringResource(R.string.menu),
                onClick = onMenu,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}
