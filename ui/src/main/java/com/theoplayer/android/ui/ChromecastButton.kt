package com.theoplayer.android.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.theoplayer.android.api.cast.chromecast.PlayerCastState
import com.theoplayer.android.ui.common.R as CommonR

/**
 * A button to start and stop casting using Chromecast.
 *
 * @param modifier the [Modifier] to be applied to this button
 * @param contentPadding the spacing values to apply internally between the container and the
 *   content
 * @param availableIcon button content when Chromecast is available but not connected, typically a
 *   "start casting" icon
 * @param connectingIcon button content while connecting to Chromecast, typically a "connecting to
 *   Chromecast" icon
 * @param connectedIcon button content when connected to Chromecast, typically a "stop casting" icon
 */
@Composable
fun ChromecastButton(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    availableIcon: @Composable () -> Unit = {
        Icon(
            painterResource(R.drawable.theoplayer_ui_ic_cast),
            contentDescription = stringResource(CommonR.string.theoplayer_ui_btn_chromecast_start),
        )
    },
    connectingIcon: @Composable () -> Unit = {
        Icon(
            painterResource(R.drawable.theoplayer_ui_ic_cast),
            contentDescription = stringResource(CommonR.string.theoplayer_ui_btn_chromecast_stop),
        )
    },
    connectedIcon: @Composable () -> Unit = {
        Icon(
            painterResource(R.drawable.theoplayer_ui_ic_cast_connected),
            contentDescription = stringResource(CommonR.string.theoplayer_ui_btn_chromecast_stop),
        )
    },
) {
    ChromecastButton(
        state = rememberCastState(LocalTHEOplayerView.current),
        modifier = modifier,
        contentPadding = contentPadding,
        availableIcon = availableIcon,
        connectingIcon = connectingIcon,
        connectedIcon = connectedIcon,
    )
}

/**
 * A button to start and stop casting using Chromecast.
 *
 * @param state the [CastState] to read and control
 * @param modifier the [Modifier] to be applied to this button
 * @param contentPadding the spacing values to apply internally between the container and the
 *   content
 * @param availableIcon button content when Chromecast is available but not connected, typically a
 *   "start casting" icon
 * @param connectingIcon button content while connecting to Chromecast, typically a "connecting to
 *   Chromecast" icon
 * @param connectedIcon button content when connected to Chromecast, typically a "stop casting" icon
 */
@ExperimentalPlayerStateApi
@Composable
fun ChromecastButton(
    state: CastState,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    availableIcon: @Composable () -> Unit = {
        Icon(
            painterResource(R.drawable.theoplayer_ui_ic_cast),
            contentDescription = stringResource(CommonR.string.theoplayer_ui_btn_chromecast_start),
        )
    },
    connectingIcon: @Composable () -> Unit = {
        Icon(
            painterResource(R.drawable.theoplayer_ui_ic_cast),
            contentDescription = stringResource(CommonR.string.theoplayer_ui_btn_chromecast_stop),
        )
    },
    connectedIcon: @Composable () -> Unit = {
        Icon(
            painterResource(R.drawable.theoplayer_ui_ic_cast_connected),
            contentDescription = stringResource(CommonR.string.theoplayer_ui_btn_chromecast_stop),
        )
    },
) {
    if (state.castState == PlayerCastState.UNAVAILABLE) {
        // Hide when Chromecast is not available
        return
    }

    IconButton(
        modifier = modifier,
        contentPadding = contentPadding,
        onClick = {
            if (state.casting) {
                state.stopCasting()
            } else {
                state.startCasting()
            }
        },
    ) {
        when (state.castState) {
            PlayerCastState.AVAILABLE -> availableIcon()
            PlayerCastState.CONNECTING -> connectingIcon()
            PlayerCastState.CONNECTED -> connectedIcon()
            else -> {}
        }
    }
}
