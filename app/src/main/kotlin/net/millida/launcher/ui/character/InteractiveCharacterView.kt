package net.millida.launcher.ui.character

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import net.millida.launcher.ui.SkinPose
import net.millida.launcher.ui.SkinStage

/**
 * Interactive player preview backed by the launcher's skin and cosmetic renderer.
 * SkinStage owns pointer tracking, yaw/pitch, and the inertial release animation.
 */
@Composable
internal fun InteractiveCharacterView(
    skinUrl: String?,
    slim: Boolean,
    capeUrl: String?,
    outfit: StageOutfit?,
    modifier: Modifier = Modifier,
    pose: SkinPose = SkinPose.Idle,
    onTap: (() -> Unit)? = null,
    hopKey: Any? = null,
) {
    SkinStage(
        skinUrl = skinUrl,
        slim = slim,
        modifier = modifier,
        capeUrl = capeUrl,
        pose = pose,
        interactive = true,
        onTap = onTap,
        hopKey = hopKey,
        outfit = outfit,
        clipToFrame = true,
    )
}
