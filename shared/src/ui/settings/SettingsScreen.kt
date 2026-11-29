package app.servicecalendar.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.servicecalendar.ui.SettingsPage
import app.servicecalendar.resources.Res
import app.servicecalendar.resources.common_back
import app.servicecalendar.resources.shell_backup_subtitle
import app.servicecalendar.resources.shell_backup_title
import app.servicecalendar.resources.shell_places_subtitle
import app.servicecalendar.resources.shell_places_title
import app.servicecalendar.resources.shell_procedures_subtitle
import app.servicecalendar.resources.shell_procedures_title
import app.servicecalendar.resources.shell_reports_subtitle
import app.servicecalendar.resources.shell_reports_title
import app.servicecalendar.resources.shell_settings_title
import app.servicecalendar.ui.theme.AppIcons
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SettingsScreen(onOpen: (SettingsPage) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize()) {
        ShellHeader(title = stringResource(Res.string.shell_settings_title), onBack = null)
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
            SettingsPage.entries.forEach { page ->
                SettingsRow(
                    title = settingsPageTitle(page),
                    subtitle = settingsPageSubtitle(page),
                    onClick = { onOpen(page) },
                )
                HorizontalDivider()
            }
        }
    }
}

private fun SettingsPage.titleResource(): StringResource = when (this) {
    SettingsPage.Reports -> Res.string.shell_reports_title
    SettingsPage.Places -> Res.string.shell_places_title
    SettingsPage.Procedures -> Res.string.shell_procedures_title
    SettingsPage.Backup -> Res.string.shell_backup_title
}

private fun SettingsPage.subtitleResource(): StringResource = when (this) {
    SettingsPage.Reports -> Res.string.shell_reports_subtitle
    SettingsPage.Places -> Res.string.shell_places_subtitle
    SettingsPage.Procedures -> Res.string.shell_procedures_subtitle
    SettingsPage.Backup -> Res.string.shell_backup_subtitle
}

@Composable
internal fun settingsPageTitle(page: SettingsPage): String = stringResource(page.titleResource())

@Composable
internal fun settingsPageSubtitle(page: SettingsPage): String = stringResource(page.subtitleResource())

@Composable
private fun SettingsRow(title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = 72.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            imageVector = AppIcons.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
internal fun ShellHeader(title: String, onBack: (() -> Unit)?) {
    Surface(
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.heightIn(min = 56.dp).padding(horizontal = if (onBack != null) 4.dp else 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = AppIcons.ArrowBack,
                        contentDescription = stringResource(Res.string.common_back),
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() },
            )
        }
    }
}
