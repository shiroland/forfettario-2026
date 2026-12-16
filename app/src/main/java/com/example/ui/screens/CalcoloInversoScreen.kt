package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.ItalianCurrencyFormatter
import com.example.ui.SimulatoreUiState
import com.example.ui.components.BreakdownLineItem
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.cassaLabel
import com.example.ui.theme.AmberTint
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.AmberWarningDark
import com.example.ui.theme.CoralRed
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

@Composable
fun CalcoloInversoScreen(
    uiState: SimulatoreUiState,
    onNettoChanged: (String) -> Unit,
    onNettoPreset: (BigDecimal) -> Unit,
    onSaveInvoice: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reverse = uiState.reverseResult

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
            Column {
                Text(
                    text = stringResource(R.string.inverso_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = SlateTextPrimary
                )
                Text(
                    text = stringResource(R.string.inverso_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateTextSecondary
                )
            }

            // Desired Net Input Card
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
                        text = stringResource(R.string.label_netto_desiderato),
                        style = MaterialTheme.typography.titleMedium,
                        color = SlateTextPrimary
                    )

                    OutlinedTextField(
                        value = uiState.nettoDesideratoText,
                        onValueChange = onNettoChanged,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("netto_desiderato_input"),
                        singleLine = true,
                        isError = uiState.nettoDesideratoError,
                        placeholder = { Text(stringResource(R.string.hint_netto_desiderato)) },
                        suffix = {
                            Text(
                                text = "€",
                                style = MaterialTheme.typography.titleMedium,
                                color = SlateTextSecondary
                            )
                        },
                        supportingText = if (uiState.nettoDesideratoError) {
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val presets = listOf(
                            BigDecimal("1000") to R.string.preset_netto_1000,
                            BigDecimal("2000") to R.string.preset_netto_2000,
                            BigDecimal("3500") to R.string.preset_netto_3500,
                            BigDecimal("5000") to R.string.preset_netto_5000
                        )
                        presets.forEach { (amount, labelRes) ->
                            val selected = reverse.nettoDesiderato.compareTo(amount) == 0
                            FilterChip(
                                selected = selected,
                                onClick = { onNettoPreset(amount) },
                                label = {
                                    Text(
                                        text = stringResource(labelRes),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("preset_netto_${amount.toPlainString()}"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepNavy,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }

            // Deep Navy Result Hero Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reverse_hero_card"),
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
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = stringResource(R.string.hero_lordo_da_fatturare),
                            style = MaterialTheme.typography.labelLarge,
                            color = OnNavyMuted
                        )
                        Text(
                            text = ItalianCurrencyFormatter.formatEuro(reverse.lordoDaFatturare),
                            style = NumericDisplayStyle,
                            color = EmeraldGreen,
                            modifier = Modifier.testTag("lordo_fattura_value")
                        )

                        Text(
                            text = stringResource(
                                R.string.inverso_accantonamento_info,
                                ItalianCurrencyFormatter.formatEuro(reverse.totaleAccantonamento),
                                ItalianCurrencyFormatter.formatPercent(reverse.percentualeAccantonamento)
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = OnNavyMuted
                        )

                        HorizontalDivider(color = DeepNavyBorder)

                        // Marca da Bollo Automatic Indicator
                        Surface(
                            color = if (reverse.hasMarcaDaBollo) {
                                AmberWarning.copy(alpha = 0.18f)
                            } else {
                                EmeraldGreen.copy(alpha = 0.16f)
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                if (reverse.hasMarcaDaBollo) {
                                    AmberWarning.copy(alpha = 0.55f)
                                } else {
                                    EmeraldGreen.copy(alpha = 0.45f)
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (reverse.hasMarcaDaBollo) {
                                        Icons.AutoMirrored.Filled.ReceiptLong
                                    } else {
                                        Icons.Default.Verified
                                    },
                                    contentDescription = stringResource(R.string.cd_bollo_icon),
                                    tint = if (reverse.hasMarcaDaBollo) AmberWarning else EmeraldGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (reverse.hasMarcaDaBollo) {
                                        stringResource(R.string.bollo_badge_active)
                                    } else {
                                        stringResource(R.string.bollo_badge_exempt)
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (reverse.hasMarcaDaBollo) AmberWarning else EmeraldGreen,
                                    modifier = Modifier.testTag("marca_bollo_badge")
                                )
                            }
                        }

                        if (reverse.hasMarcaDaBollo) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.hero_totale_documento),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = OnNavyText
                                )
                                Text(
                                    text = ItalianCurrencyFormatter.formatEuro(reverse.totaleDocumento),
                                    style = NumericMediumStyle,
                                    color = OnNavyText,
                                    modifier = Modifier.testTag("totale_documento_value")
                                )
                            }
                        }
                    }
                }
            }

            // Applied Profile Summary
            Surface(
                color = SlateSurfaceVariant,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = stringResource(R.string.inverso_profile_card_title),
                        style = MaterialTheme.typography.labelMedium,
                        color = SlateTextMuted
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(
                            R.string.inverso_profile_summary,
                            cassaLabel(uiState.input.cassaPrevidenziale),
                            uiState.input.atecoCategory.coefficientPercent,
                            if (uiState.input.isStartup5Percent) "5%" else "15%"
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        color = SlateTextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Breakdown Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, SlateBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.inverso_breakdown_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = SlateTextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    BreakdownLineItem(
                        label = stringResource(R.string.inverso_row_netto_target),
                        value = ItalianCurrencyFormatter.formatEuro(reverse.nettoDesiderato),
                        valueColor = EmeraldGreenDark
                    )
                    HorizontalDivider(color = SlateSurfaceVariant)
                    BreakdownLineItem(
                        label = stringResource(R.string.inverso_row_inps_stimato),
                        value = ItalianCurrencyFormatter.formatEuro(reverse.quotaInps),
                        valueColor = CoralRed
                    )
                    HorizontalDivider(color = SlateSurfaceVariant)
                    BreakdownLineItem(
                        label = stringResource(R.string.inverso_row_imposta_stimata),
                        value = ItalianCurrencyFormatter.formatEuro(reverse.quotaImposta),
                        valueColor = CoralRed
                    )
                    HorizontalDivider(color = SlateSurfaceVariant)
                    BreakdownLineItem(
                        label = stringResource(R.string.inverso_row_bollo),
                        value = ItalianCurrencyFormatter.formatEuro(reverse.marcaDaBollo),
                        valueColor = if (reverse.hasMarcaDaBollo) AmberWarningDark else SlateTextMuted
                    )
                }
            }

            if (reverse.hasMarcaDaBollo) {
                Surface(
                    color = AmberTint,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = stringResource(R.string.bollo_note_detail),
                        style = MaterialTheme.typography.bodySmall,
                        color = AmberWarningDark,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Save Reverse Invoice Button
            Button(
                onClick = onSaveInvoice,
                enabled = reverse.lordoDaFatturare > BigDecimal.ZERO,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_invoice_button"),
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
                    text = stringResource(R.string.btn_salva_fattura),
                    style = MaterialTheme.typography.labelLarge
                )
            }

            DisclaimerFooter()
        }
    }
}
