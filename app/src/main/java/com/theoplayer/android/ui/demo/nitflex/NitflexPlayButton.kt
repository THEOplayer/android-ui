package com.theoplayer.android.ui.demo.nitflex

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.theoplayer.android.ui.PlayButton
import com.theoplayer.android.ui.demo.R

@Composable
fun NitflexPlayButton(
    modifier: Modifier = Modifier,
    iconModifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    PlayButton(
        modifier = modifier,
        iconModifier = iconModifier,
        contentPadding = contentPadding,
        play = {
            Icon(
                painterResource(R.drawable.theoplayer_ui_ic_play_arrow_sharp),
                modifier = iconModifier,
                tint = Color.White,
                contentDescription = "Play",
            )
        },
        pause = {
            Icon(
                painterResource(R.drawable.theoplayer_ui_ic_pause_sharp),
                modifier = iconModifier,
                tint = Color.White,
                contentDescription = "Pause",
            )
        },
        replay = {
            Icon(
                painterResource(R.drawable.theoplayer_ui_ic_replay_sharp),
                modifier = iconModifier,
                tint = Color.White,
                contentDescription = "Replay",
            )
        },
    )
}
