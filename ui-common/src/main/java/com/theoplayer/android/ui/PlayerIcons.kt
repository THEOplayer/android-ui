package com.theoplayer.android.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import com.theoplayer.android.ui.common.R

/**
 * Material Symbols Rounded icons used by the mobile and Android TV player controls.
 *
 * Pass these vectors to a Compose `Icon` to use its default tint or supply your own.
 */
object PlayerIcons {
    /** An arrow pointing back, mirrored in right-to-left layouts. */
    val ArrowBack: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.theoplayer_ui_ic_arrow_back)

    /** A musical note representing an audio track. */
    val Audiotrack: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.theoplayer_ui_ic_audiotrack)

    /** A screen with the Cast symbol. */
    val Cast: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.theoplayer_ui_ic_cast)

    /** A screen indicating an active Cast connection. */
    val CastConnected: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.theoplayer_ui_ic_cast_connected)

    /** A checkmark indicating selection or completion. */
    val Check: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.theoplayer_ui_ic_check)

    /** A chevron pointing to the right. */
    val ChevronRight: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.theoplayer_ui_ic_chevron_right)

    /** A filled circle. */
    val Circle: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.theoplayer_ui_ic_circle)

    /** An X representing a close action. */
    val Close: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.theoplayer_ui_ic_close)

    /** A closed-caption symbol. */
    val ClosedCaption: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.theoplayer_ui_ic_closed_caption)

    /** An exclamation mark indicating an error. */
    val Error: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.theoplayer_ui_ic_error)

    /** Letters representing text size. */
    val FormatSize: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.theoplayer_ui_ic_format_size)

    /** Outward corners representing an enter-fullscreen action. */
    val Fullscreen: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.theoplayer_ui_ic_fullscreen)

    /** Inward corners representing an exit-fullscreen action. */
    val FullscreenExit: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.theoplayer_ui_ic_fullscreen_exit)

    /** An HQ badge representing video quality. */
    val HighQuality: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.theoplayer_ui_ic_high_quality)

    /** An inset window representing picture-in-picture. */
    val PictureInPictureAlt: ImageVector
        @Composable
        get() = ImageVector.vectorResource(R.drawable.theoplayer_ui_ic_picture_in_picture_alt)

    /** A circular arrow representing replay. */
    val Replay: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.theoplayer_ui_ic_replay)

    /** A gear representing settings. */
    val Settings: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.theoplayer_ui_ic_settings)

    /** A speedometer representing playback speed. */
    val Speed: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.theoplayer_ui_ic_speed)

    /** A muted speaker, mirrored in right-to-left layouts. */
    val VolumeOff: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.theoplayer_ui_ic_volume_off)

    /** A speaker with sound waves, mirrored in right-to-left layouts. */
    val VolumeUp: ImageVector
        @Composable get() = ImageVector.vectorResource(R.drawable.theoplayer_ui_ic_volume_up)
}
