package net.millida.launcher.ui

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import net.millida.launcher.LauncherViewModel
import net.millida.launcher.UiState
import net.millida.launcher.core.bedrock.BEDROCK_PACKAGE
import net.millida.launcher.core.i18n.tr
import net.millida.launcher.ui.settings.SettingHint
import net.millida.launcher.ui.settings.SettingsSection

/**
 * Bedrock content is imported by the official game as .mcpack/.mcaddon files.
 * This does not upload or synchronize packs between players.
 */
@Composable
fun BedrockCosmeticsScreen(
    state: UiState,
    model: LauncherViewModel,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val choosePack = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/zip")
                setPackage(BEDROCK_PACKAGE)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            runCatching { context.startActivity(intent) }
                .onFailure {
                    model.notice(
                        tr("Minecraft Bedrock no pudo abrir el paquete. Comprueba que sea un archivo .mcpack o .mcaddon."),
                        true,
                    )
                }
        }
    }

    MScreen(
        modifier = modifier,
        title = tr("Cosméticos Bedrock"),
        subtitle = tr("Paquetes de recursos y complementos"),
    ) {
        item(key = "bedrock-cosmetic-import") {
            SettingsSection(tr("IMPORTAR COSMÉTICOS")) {
                MListRow(
                    title = tr("Paquete de Bedrock"),
                    subtitle = tr("Selecciona un archivo .mcpack o .mcaddon"),
                    icon = MIcons.blocks,
                    plate = false,
                )
                MPrimaryButton(
                    tr("Seleccionar paquete"),
                    onClick = { choosePack.launch(arrayOf("*/*")) },
                    icon = MIcons.download,
                )
            }
        }
        item(key = "bedrock-cosmetic-sharing") {
            SettingsSection(tr("VISIBILIDAD MULTIJUGADOR")) {
                SettingHint(
                    tr("Para que otros jugadores vean los mismos cosméticos, también deben tener el paquete instalado o recibirlo desde un servidor Bedrock que distribuya ese paquete."),
                )
                SettingHint(
                    tr("La sincronización automática entre usuarios de BlockPort todavía no está implementada. No se necesita una cuenta de Millida."),
                )
            }
        }
    }
}
