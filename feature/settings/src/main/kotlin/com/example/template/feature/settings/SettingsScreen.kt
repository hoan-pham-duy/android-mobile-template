package com.example.template.feature.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.template.core.designsystem.component.LoadingState
import com.example.template.core.designsystem.theme.TemplateTheme
import com.example.template.core.model.ThemeConfig
import com.example.template.core.model.UserPreferences

object SettingsTestTags {
    const val DYNAMIC_COLOR = "settings:dynamicColor"
    const val TELEMETRY = "settings:telemetry"

    fun theme(config: ThemeConfig) = "settings:theme:${config.name}"
}

@Composable
internal fun SettingsRoute(modifier: Modifier = Modifier, viewModel: SettingsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsScreen(
        uiState = uiState,
        onThemeChange = viewModel::setThemeConfig,
        onDynamicColorChange = viewModel::setDynamicColor,
        onTelemetryChange = viewModel::setTelemetryEnabled,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsScreen(
    uiState: SettingsUiState,
    onThemeChange: (ThemeConfig) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onTelemetryChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.feature_settings_title)) }) },
    ) { padding ->
        when (uiState) {
            SettingsUiState.Loading -> LoadingState(Modifier.padding(padding))
            is SettingsUiState.Success -> SettingsContent(
                state = uiState,
                onThemeChange = onThemeChange,
                onDynamicColorChange = onDynamicColorChange,
                onTelemetryChange = onTelemetryChange,
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
            )
        }
    }
}

@Composable
private fun SettingsContent(
    state: SettingsUiState.Success,
    onThemeChange: (ThemeConfig) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onTelemetryChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.verticalScroll(rememberScrollState())) {
        SectionHeader(stringResource(R.string.feature_settings_appearance))
        Column(Modifier.selectableGroup()) {
            ThemeConfig.entries.forEach { config ->
                val selected = state.preferences.themeConfig == config
                ListItem(
                    headlineContent = { Text(stringResource(config.labelRes)) },
                    leadingContent = { RadioButton(selected = selected, onClick = null) },
                    modifier = Modifier
                        .selectable(selected = selected, role = Role.RadioButton) { onThemeChange(config) }
                        .testTag(SettingsTestTags.theme(config)),
                )
            }
        }
        if (state.supportsDynamicColor) {
            SwitchRow(
                title = stringResource(R.string.feature_settings_dynamic_color),
                summary = stringResource(R.string.feature_settings_dynamic_color_summary),
                checked = state.preferences.useDynamicColor,
                onCheckedChange = onDynamicColorChange,
                testTag = SettingsTestTags.DYNAMIC_COLOR,
            )
        }

        SectionHeader(stringResource(R.string.feature_settings_privacy))
        SwitchRow(
            title = stringResource(R.string.feature_settings_telemetry),
            summary = stringResource(R.string.feature_settings_telemetry_summary),
            checked = state.preferences.telemetryEnabled,
            onCheckedChange = onTelemetryChange,
            testTag = SettingsTestTags.TELEMETRY,
        )

        SectionHeader(stringResource(R.string.feature_settings_about))
        ListItem(
            headlineContent = {
                Text(stringResource(R.string.feature_settings_version, state.versionName, state.versionCode))
            },
        )
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 8.dp),
    )
}

@Composable
private fun SwitchRow(
    title: String,
    summary: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = { Text(summary) },
        trailingContent = { Switch(checked = checked, onCheckedChange = null) },
        modifier = Modifier
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .testTag(testTag),
    )
}

private val ThemeConfig.labelRes: Int
    get() = when (this) {
        ThemeConfig.FOLLOW_SYSTEM -> R.string.feature_settings_theme_system
        ThemeConfig.LIGHT -> R.string.feature_settings_theme_light
        ThemeConfig.DARK -> R.string.feature_settings_theme_dark
    }

@Preview
@Composable
private fun SettingsScreenPreview() {
    TemplateTheme(dynamicColor = false) {
        SettingsScreen(
            uiState = SettingsUiState.Success(
                preferences = UserPreferences(),
                versionName = "1.0.0",
                versionCode = 1,
                supportsDynamicColor = true,
            ),
            onThemeChange = {},
            onDynamicColorChange = {},
            onTelemetryChange = {},
        )
    }
}
