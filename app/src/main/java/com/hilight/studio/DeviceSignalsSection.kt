package com.hilight.studio

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.roundToInt

@Composable
fun DeviceSignalsSection(store: Store) {
    val settings by store.deviceSignals.settings.collectAsStateWithLifecycle()
    val pocketGuardEnabled by store.pocketGuardEnabled.collectAsStateWithLifecycle()

    PixelCard {
        SectionTitle(stringResource(R.string.device_signals_title))
        Caption(stringResource(R.string.device_signals_description))

        ToggleRow(stringResource(R.string.setup_pocket_guard_title), pocketGuardEnabled) {
            store.setPocketGuardEnabled(it)
        }
        Caption(stringResource(R.string.setup_pocket_guard_desc))

        ToggleRow(stringResource(R.string.device_signals_charging), settings.chargingEnabled) {
            store.deviceSignals.updateSettings { s -> s.copy(chargingEnabled = it) }
        }
        if (settings.chargingEnabled) {
            Caption(stringResource(R.string.device_signals_charging_description))
            ColorPicker(
                settings.chargingColor,
                { color -> store.deviceSignals.updateSettings { it.copy(chargingColor = color) } },
                stringResource(R.string.device_signals_charging_color),
            )
            ColorPicker(
                settings.chargedColor,
                { color -> store.deviceSignals.updateSettings { it.copy(chargedColor = color) } },
                stringResource(R.string.device_signals_charged_color),
            )
            Text(
                text = stringResource(R.string.device_signals_full_percent, settings.fullPercent),
                style = MaterialTheme.typography.bodyMedium,
            )
            Slider(
                value = settings.fullPercent.toFloat(),
                onValueChange = { percent ->
                    store.deviceSignals.updateSettings { it.copy(fullPercent = percent.roundToInt()) }
                },
                valueRange = 1f..100f,
                steps = 98,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        ToggleRow(stringResource(R.string.setup_dnd_battery_title), settings.dndBatteryEnabled) {
            store.deviceSignals.updateSettings { s -> s.copy(dndBatteryEnabled = it) }
        }
        if (settings.dndBatteryEnabled) {
            Caption(stringResource(R.string.setup_dnd_battery_desc))
        }

        ToggleRow(stringResource(R.string.device_signals_calls), settings.callsEnabled) {
            store.deviceSignals.updateSettings { s -> s.copy(callsEnabled = it) }
        }
        if (settings.callsEnabled) {
            Caption(stringResource(R.string.device_signals_calls_description))
            ColorPicker(
                settings.callColor,
                { color -> store.deviceSignals.updateSettings { it.copy(callColor = color) } },
            )
            Text(
                stringResource(R.string.setup_call_effect_mode),
                style = MaterialTheme.typography.bodyMedium,
            )
            SegmentedSelector(
                options = listOf(Pattern.BLINK, Pattern.CHASE, Pattern.RAINBOW, Pattern.METER, Pattern.FIRE),
                selected = settings.callPattern,
                label = { stringResource(it.shortLabelRes) },
                onSelect = { pattern -> store.deviceSignals.updateSettings { it.copy(callPattern = pattern) } },
            )
        }
    }
}
