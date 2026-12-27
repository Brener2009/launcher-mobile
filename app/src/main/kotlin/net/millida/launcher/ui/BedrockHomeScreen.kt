package net.millida.launcher.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import net.millida.launcher.LauncherViewModel
import net.millida.launcher.Screen
import net.millida.launcher.UiState
import net.millida.launcher.core.i18n.tr
import net.millida.launcher.ui.settings.SettingHint
import net.millida.launcher.ui.settings.SettingsSection

/**
 * BlockPort landing screen. Minecraft Bedrock remains the game process:
 * this app only checks whether it is installed and hands control to it.
 */
@Composable
fun BedrockHomeScreen(state: UiState, model: LauncherViewModel, modifier: Modifier = Modifier) {
    LaunchedEffect(Unit) { model.refreshBedrock() }

    MScreen(
        modifier = modifier,
        title = "BlockPort",
        subtitle = tr("Minecraft Bedrock Edition para Android"),
        spacing = 14.dp,
    ) {
        item(key = "bedrock-play") {
            SettingsSection(tr("MINECRAFT BEDROCK")) {
                MListRow(
                    title = "Minecraft Bedrock",
                    subtitle = if (state.bedrockOfficialReady) {
                        tr("Instalado en este teléfono")
                    } else {
                        tr("No se ha detectado la aplicación")
                    },
                    icon = MIcons.blocks,
                    plate = false,
                    trailing = {
                        MBadge(
                            if (state.bedrockOfficialReady) tr("Instalado") else tr("No instalado"),
                            color = if (state.bedrockOfficialReady) millida.accentText else millida.fgSubtle,
                            background = if (state.bedrockOfficialReady) millida.accentSoft else millida.surface2,
                        )
                    },
                )
                Spacer(Modifier.height(10.dp))
                if (state.bedrockOfficialReady) {
                    MPrimaryButton(
                        tr("Abrir Minecraft Bedrock"),
                        onClick = model::openBedrockEdition,
                        icon = MIcons.play,
                    )
                } else {
                    MPrimaryButton(
                        tr("Instalar Minecraft Bedrock"),
                        onClick = model::installBedrockEdition,
                        icon = MIcons.download,
                    )
                }
            }
        }
        item(key = "bedrock-servers") {
            SettingsSection(tr("SERVIDORES BEDROCK")) {
                MListRow(
                    title = tr("Explorar servidores"),
                    subtitle = tr("Busca servidores compatibles con Bedrock"),
                    icon = MIcons.map,
                    onClick = { model.open(Screen.SERVERS) },
                )
            }
        }
        item(key = "bedrock-account") {
            SettingHint(
                tr("BlockPort no solicita una cuenta de Millida. La cuenta Microsoft y el multijugador se gestionan dentro de Minecraft Bedrock."),
            )
        }
    }
}
