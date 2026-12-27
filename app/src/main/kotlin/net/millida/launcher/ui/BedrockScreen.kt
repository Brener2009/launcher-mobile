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
 * Official Bedrock-only hand-off. The Java + protocol-translator path from
 * Millida is deliberately absent from the BlockPort interface.
 */
@Composable
fun BedrockScreen(state: UiState, model: LauncherViewModel, modifier: Modifier = Modifier) {
    LaunchedEffect(Unit) { model.refreshBedrock() }

    MScreen(
        modifier = modifier,
        title = "Minecraft Bedrock",
        subtitle = tr("Cliente oficial instalado en Android"),
        onBack = { model.back() },
        spacing = 14.dp,
    ) {
        item(key = "bedrock-official-client") {
            SettingsSection(tr("CLIENTE OFICIAL")) {
                MListRow(
                    title = "Minecraft Bedrock Edition",
                    subtitle = if (state.bedrockOfficialReady) {
                        tr("Instalado en este teléfono")
                    } else {
                        tr("No se ha detectado. Instálalo desde la tienda oficial.")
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
                        tr("Instalar desde Google Play"),
                        onClick = model::installBedrockEdition,
                        icon = MIcons.download,
                    )
                }
            }
        }
        item(key = "bedrock-servers") {
            SettingsSection(tr("SERVIDORES")) {
                MListRow(
                    title = tr("Lista de servidores"),
                    subtitle = tr("Abrir y explorar servidores Bedrock"),
                    icon = MIcons.map,
                    onClick = { model.open(Screen.SERVERS) },
                )
            }
        }
        item(key = "bedrock-note") {
            SettingHint(
                tr("BlockPort abre la aplicación oficial de Bedrock. El inicio de sesión de Millida y el cliente Java no se utilizan."),
            )
        }
    }
}
