package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.AtecoCategory
import com.example.domain.CassaPrevidenziale
import com.example.domain.ItalianCurrencyFormatter
import com.example.domain.ThresholdStatus
import com.example.ui.SimulatoreUiState
import com.example.ui.components.AtecoPickerModalSheet
import com.example.ui.components.BreakdownLineItem
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.cassaLabel
import com.example.ui.theme.AmberTint
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.AmberWarningDark
import com.example.ui.theme.CoralRed
import com.example.ui.theme.CoralRedDark
import com.example.ui.theme.CoralTint
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.DeepNavyBorder
import com.example.ui.theme.DeepNavyElevated
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenDark
import com.example.ui.theme.EmeraldTint
import com.example.ui.theme.NumericDisplayStyle
import com.example.ui.theme.NumericMediumStyle
import com.example.ui.theme.OnNavyMuted
import com.example.ui.theme.OnNavyText
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateSurfaceVariant
import com.example.ui.theme.SlateTextMuted
import com.example.ui.theme.SlateTextPrimary
import com.example.ui.theme.SlateTextSecondary
import java.math.BigDecimal

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SimulatoreScreen(
    uiState: SimulatoreUiState,
    onFatturatoSliderChange: (Float) -> Unit,
    onFatturatoTextChange: (String) -> Unit,
    onFatturatoPreset: (BigDecimal) -> Unit,
    onAtecoSelected: (AtecoCategory) -> Unit,
    onAliquotaStartupChanged: (Boolean) -> Unit,
    onCassaSelected: (CassaPrevidenziale) -> Unit,
    onRiduzioneChanged: (Boolean) -> Unit,
    onSaveSimulation: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAtecoSheet by remember { mutableStateOf(false) }
    val result = uiState.simulationResult

    if (showAtecoSheet) {
        AtecoPickerModalSheet(
            selectedCategory = uiState.input.atecoCategory,
            onSelect = onAtecoSelected,
            onDismiss = { showAtecoSheet = false }
        )
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Page Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.simulatore_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = SlateTextPrimary
                    )
                    Text(
                        text = stringResource(R.string.app_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateTextMuted
                    )
                }
            }

            // Deep Navy Hero Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hero_netto_card"),
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 6.dp
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(DeepNavy, DeepNavyElevated)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        // Accantonamento Badge
                        Surface(
                            color = EmeraldGreen.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Savings,
                                    contentDescription = null,
                                    tint = EmeraldGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = stringResource(
                                        R.string.hero_badge_accantonamento,
                                        ItalianCurrencyFormatter.formatPercent(result.percentualeAccantonamento)
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = EmeraldGreen,
                                    modifier = Modifier.testTag("accantonamento_badge")
                                )
                            }
                        }

                        // Netto Annuale
                        Column {
                            Text(
                                text = stringResource(R.string.hero_netto_annuale),
                                style = MaterialTheme.typography.labelLarge,
                                color = OnNavyMuted
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = ItalianCurrencyFormatter.formatEuro(result.nettoAnnuale),
                                style = NumericDisplayStyle,
                                color = EmeraldGreen,
                                modifier = Modifier.testTag("netto_annuale_value")
                            )
                        }

                        HorizontalDivider(color = DeepNavyBorder)

                        // Netto Mensile & Totale Trattenute
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = stringResource(R.string.hero_netto_mensile),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = OnNavyMuted
                                )
                                Text(
                                    text = ItalianCurrencyFormatter.formatEuro(result.nettoMensile),
                                    style = NumericMediumStyle,
                                    color = OnNavyText,
                                    modifier = Modifier.testTag("netto_mensile_value")
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = stringResource(R.string.hero_pressione_fiscale),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = OnNavyMuted
                                )
                                Text(
                                    text = ItalianCurrencyFormatter.formatEuro(result.totaleImposteEContributi),
                                    style = NumericMediumStyle,
                                    color = CoralRed
                                )
                            }
                        }
                    }
                }
            }

            // Revenue Input & 85k Threshold Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, SlateBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.label_fatturato_annuo),
                        style = MaterialTheme.typography.titleMedium,
                        color = SlateTextPrimary
                    )

                    OutlinedTextField(
                        value = uiState.fatturatoText,
                        onValueChange = onFatturatoTextChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("fatturato_text_input"),
                        singleLine = true,
                        isError = uiState.fatturatoError,
                        placeholder = { Text(stringResource(R.string.hint_fatturato_annuo)) },
                        suffix = {
                            Text(
                                text = "€",
                                style = MaterialTheme.typography.titleMedium,
                                color = SlateTextSecondary
                            )
                        },
                        supportingText = if (uiState.fatturatoError) {
                            {
                                Text(
                                    text = stringResource(R.string.error_fatturato_invalido),
                                    color = CoralRed
                                )
                            }
                        } else null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        textStyle = NumericMediumStyle.copy(color = SlateTextPrimary),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DeepNavy,
                            unfocusedBorderColor = SlateBorder,
                            errorBorderColor = CoralRed
                        )
                    )

                    Slider(
                        value = uiState.input.fatturatoAnnuo.toFloat().coerceIn(0f, 100000f),
                        onValueChange = onFatturatoSliderChange,
                        valueRange = 0f..100000f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("fatturato_slider"),
                        colors = SliderDefaults.colors(
                            thumbColor = DeepNavy,
                            activeTrackColor = DeepNavy,
                            inactiveTrackColor = SlateBorder
                        )
                    )

                    // Quick Preset Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val presets = listOf(
                            BigDecimal("25000") to R.string.preset_fatturato_25k,
                            BigDecimal("45000") to R.string.preset_fatturato_45k,
                            BigDecimal("65000") to R.string.preset_fatturato_65k,
                            BigDecimal("85000") to R.string.preset_fatturato_85k
                        )
                        presets.forEach { (amount, labelRes) ->
                            val isSelected = uiState.input.fatturatoAnnuo.compareTo(amount) == 0
                            FilterChip(
                                selected = isSelected,
                                onClick = { onFatturatoPreset(amount) },
                                label = {
                                    Text(
                                        text = stringResource(labelRes),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("preset_fatturato_${amount.toPlainString()}"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepNavy,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    // 85.000€ Threshold Progress Monitor
                    val thresholdColor by animateColorAsState(
                        targetValue = when (result.thresholdStatus) {
                            ThresholdStatus.SICURO -> EmeraldGreen
                            ThresholdStatus.ATTENZIONE -> AmberWarning
                            ThresholdStatus.SUPERATA_85K,
                            ThresholdStatus.USCITA_IMMEDIATA_100K -> CoralRed
                        },
                        animationSpec = tween(250),
                        label = "thresholdColor"
                    )
                    val animatedProgress by animateFloatAsState(
                        targetValue = result.thresholdProgress,
                        animationSpec = tween(250),
                        label = "thresholdProgress"
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.soglia_label),
                                style = MaterialTheme.typography.labelMedium,
                                color = SlateTextSecondary
                            )
                            Text(
                                text = "${ItalianCurrencyFormatter.formatWholeEuro(result.fatturatoAnnuo)} / 85.000 €",
                                style = MaterialTheme.typography.labelMedium,
                                color = thresholdColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { animatedProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .testTag("soglia_progress_bar"),
                            color = thresholdColor,
                            trackColor = SlateSurfaceVariant
                        )

                        val bannerColors = when (result.thresholdStatus) {
                            ThresholdStatus.SICURO -> EmeraldTint to EmeraldGreenDark
                            ThresholdStatus.ATTENZIONE -> AmberTint to AmberWarningDark
                            ThresholdStatus.SUPERATA_85K,
                            ThresholdStatus.USCITA_IMMEDIATA_100K -> CoralTint to CoralRedDark
                        }
                        val bannerText = when (result.thresholdStatus) {
                            ThresholdStatus.SICURO -> stringResource(R.string.soglia_ok)
                            ThresholdStatus.ATTENZIONE -> stringResource(R.string.soglia_attenzione)
                            ThresholdStatus.SUPERATA_85K,
                            ThresholdStatus.USCITA_IMMEDIATA_100K -> stringResource(R.string.soglia_superata)
                        }

                        Surface(
                            color = bannerColors.first,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (result.thresholdStatus != ThresholdStatus.SICURO) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = stringResource(R.string.cd_warning_icon),
                                        tint = bannerColors.second,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = bannerText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = bannerColors.second,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.testTag("soglia_status_text")
                                )
                            }
                        }
                    }
                }
            }

            // Fiscal Parameters Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, SlateBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.section_parametri_fiscali),
                        style = MaterialTheme.typography.titleMedium,
                        color = SlateTextPrimary
                    )

                    // ATECO Searchable Selector Trigger
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(R.string.label_codice_ateco),
                            style = MaterialTheme.typography.labelLarge,
                            color = SlateTextSecondary
                        )
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ateco_selector_button")
                                .clickable { showAtecoSheet = true },
                            shape = RoundedCornerShape(14.dp),
                            color = SlateSurfaceVariant,
                            border = BorderStroke(1.dp, SlateBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            color = DeepNavy,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = stringResource(
                                                    R.string.ateco_coeff_badge,
                                                    uiState.input.atecoCategory.coefficientPercent
                                                ),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                        Text(
                                            text = uiState.input.atecoCategory.atecoCode,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = SlateTextMuted
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = uiState.input.atecoCategory.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = SlateTextPrimary
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = stringResource(R.string.cd_dropdown_arrow),
                                    tint = SlateTextSecondary
                                )
                            }
                        }
                    }

                    // Aliquota 5% vs 15%
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(R.string.label_aliquota_imposta),
                            style = MaterialTheme.typography.labelLarge,
                            color = SlateTextSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = uiState.input.isStartup5Percent,
                                onClick = { onAliquotaStartupChanged(true) },
                                label = {
                                    Text(
                                        text = stringResource(R.string.aliquota_startup),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                leadingIcon = if (uiState.input.isStartup5Percent) {
                                    {
                                        Icon(
                                            imageVector = Icons.Default.Percent,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else null,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("chip_aliquota_5"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldGreen,
                                    selectedLabelColor = Color.White,
                                    selectedLeadingIconColor = Color.White
                                )
                            )
                            FilterChip(
                                selected = !uiState.input.isStartup5Percent,
                                onClick = { onAliquotaStartupChanged(false) },
                                label = {
                                    Text(
                                        text = stringResource(R.string.aliquota_ordinaria),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("chip_aliquota_15"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepNavy,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    // Cassa Previdenziale
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(R.string.label_cassa_previdenziale),
                            style = MaterialTheme.typography.labelLarge,
                            color = SlateTextSecondary
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            CassaPrevidenziale.entries.forEach { cassa ->
                                val selected = uiState.input.cassaPrevidenziale == cassa
                                FilterChip(
                                    selected = selected,
                                    onClick = { onCassaSelected(cassa) },
                                    label = {
                                        Text(
                                            text = cassaLabel(cassa),
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    modifier = Modifier.testTag("chip_cassa_${cassa.code.lowercase()}"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DeepNavy,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }

                    // Riduzione Contributiva Toggle
                    Surface(
                        color = SlateSurfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SlateBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 12.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.label_riduzione_contributiva),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = SlateTextPrimary
                                )
                                Text(
                                    text = if (uiState.input.cassaPrevidenziale == CassaPrevidenziale.GESTIONE_SEPARATA) {
                                        stringResource(R.string.desc_riduzione_gs)
                                    } else {
                                        stringResource(R.string.desc_riduzione_ac)
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateTextSecondary
                                )
                            }
                            Switch(
                                checked = uiState.input.riduzioneContributiva,
                                onCheckedChange = onRiduzioneChanged,
                                modifier = Modifier.testTag("switch_riduzione_contributiva"),
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = EmeraldGreen
                                )
                            )
                        }
                    }
                }
            }

            // Detailed Calculation Breakdown Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("breakdown_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, SlateBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.section_dettaglio_calcolo),
                        style = MaterialTheme.typography.titleMedium,
                        color = SlateTextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    BreakdownLineItem(
                        label = stringResource(R.string.row_reddito_lordo),
                        value = ItalianCurrencyFormatter.formatEuro(result.redditoLordo)
                    )
                    HorizontalDivider(color = SlateSurfaceVariant)
                    BreakdownLineItem(
                        label = stringResource(R.string.row_contributi_inps),
                        value = "- ${ItalianCurrencyFormatter.formatEuro(result.contributiInps)}",
                        valueColor = CoralRed
                    )
                    HorizontalDivider(color = SlateSurfaceVariant)
                    BreakdownLineItem(
                        label = stringResource(R.string.row_reddito_imponibile),
                        value = ItalianCurrencyFormatter.formatEuro(result.redditoImponibile)
                    )
                    HorizontalDivider(color = SlateSurfaceVariant)
                    BreakdownLineItem(
                        label = stringResource(
                            R.string.row_imposta_sostitutiva,
                            if (result.isStartup5Percent) "5%" else "15%"
                        ),
                        value = "- ${ItalianCurrencyFormatter.formatEuro(result.impostaSostitutiva)}",
                        valueColor = CoralRed
                    )
                    HorizontalDivider(
                        color = SlateBorder,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    BreakdownLineItem(
                        label = stringResource(R.string.row_totale_trattenute),
                        value = ItalianCurrencyFormatter.formatEuro(result.totaleImposteEContributi),
                        valueColor = CoralRedDark,
                        isBold = true
                    )

                    AnimatedVisibility(visible = result.nettoAnnuale < BigDecimal.ZERO) {
                        Text(
                            text = stringResource(R.string.soglia_attenzione),
                            style = MaterialTheme.typography.bodySmall,
                            color = CoralRed,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
            }

            // Save Button
            Button(
                onClick = onSaveSimulation,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_simulation_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DeepNavy,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 20.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.BookmarkAdd,
                    contentDescription = stringResource(R.string.cd_save_icon),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.btn_salva_simulazione),
                    style = MaterialTheme.typography.labelLarge
                )
            }

            DisclaimerFooter()
        }
    }
}
