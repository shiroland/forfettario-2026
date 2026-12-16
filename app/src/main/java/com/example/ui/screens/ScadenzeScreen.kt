package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.F24LineItem
import com.example.domain.F24LineType
import com.example.domain.ItalianCurrencyFormatter
import com.example.ui.SimulatoreUiState
import com.example.ui.components.BreakdownLineItem
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.cassaLabel
import com.example.ui.theme.CoralRed
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.DeepNavyElevated
import com.example.ui.theme.EmeraldGreen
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
fun ScadenzeScreen(
    uiState: SimulatoreUiState,
    onPrimoAnnoChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val scadenze = uiState.scadenzeResult
    val fatturatoFormatted = ItalianCurrencyFormatter.formatWholeEuro(uiState.simulationResult.fatturatoAnnuo)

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
                    text = stringResource(R.string.scadenze_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = SlateTextPrimary
                )
                Text(
                    text = stringResource(R.string.scadenze_subtitle, fatturatoFormatted),
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateTextSecondary
                )
            }

            // Deep Navy Annual F24 Hero Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("scadenze_hero_card"),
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
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.scadenze_hero_totale),
                            style = MaterialTheme.typography.labelLarge,
                            color = OnNavyMuted
                        )
                        Text(
                            text = ItalianCurrencyFormatter.formatEuro(scadenze.totaleAnnuoF24),
                            style = NumericDisplayStyle,
                            color = if (scadenze.totaleAnnuoF24 > BigDecimal.ZERO) CoralRed else EmeraldGreen,
                            modifier = Modifier.testTag("totale_f24_value")
                        )
                        Text(
                            text = cassaLabel(scadenze.cassaPrevidenziale),
                            style = MaterialTheme.typography.labelMedium,
                            color = OnNavyText
                        )
                    }
                }
            }

            // First Year vs Standard Year Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !uiState.isPrimoAnno,
                    onClick = { onPrimoAnnoChanged(false) },
                    label = {
                        Text(
                            text = stringResource(R.string.toggle_anno_regime),
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chip_anno_regime"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DeepNavy,
                        selectedLabelColor = Color.White
                    )
                )
                FilterChip(
                    selected = uiState.isPrimoAnno,
                    onClick = { onPrimoAnnoChanged(true) },
                    label = {
                        Text(
                            text = stringResource(R.string.toggle_primo_anno),
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chip_primo_anno"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmeraldGreen,
                        selectedLabelColor = Color.White
                    )
                )
            }

            Surface(
                color = SlateSurfaceVariant,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, SlateBorder)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = SlateTextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (uiState.isPrimoAnno) {
                            stringResource(R.string.scadenze_primo_anno_note)
                        } else {
                            stringResource(R.string.scadenze_regime_note)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateTextSecondary
                    )
                }
            }

            // 30 Giugno Card
            DeadlineCard(
                title = stringResource(R.string.scadenza_30_giugno_title),
                subtitle = stringResource(R.string.scadenza_30_giugno_subtitle),
                totalAmount = scadenze.totale30Giugno,
                items = scadenze.voci30Giugno,
                isPrimoAnno = scadenze.isPrimoAnno,
                cardTag = "scadenza_30_giugno_card"
            )

            // 30 Novembre Card
            DeadlineCard(
                title = stringResource(R.string.scadenza_30_novembre_title),
                subtitle = stringResource(R.string.scadenza_30_novembre_subtitle),
                totalAmount = scadenze.totale30Novembre,
                items = scadenze.voci30Novembre,
                isPrimoAnno = scadenze.isPrimoAnno,
                cardTag = "scadenza_30_novembre_card"
            )

            // Quarterly Fixed INPS for Artigiani / Commercianti
            AnimatedVisibility(visible = scadenze.rateFisseTrimestrali.isNotEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rate_fisse_inps_card"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, SlateBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.EventRepeat,
                                contentDescription = stringResource(R.string.cd_calendar_icon),
                                tint = DeepNavy,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(
                                    R.string.section_rate_fisse_inps,
                                    cassaLabel(scadenze.cassaPrevidenziale)
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                color = SlateTextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        val rataTitles = listOf(
                            R.string.rata_1_title,
                            R.string.rata_2_title,
                            R.string.rata_3_title,
                            R.string.rata_4_title
                        )
                        scadenze.rateFisseTrimestrali.forEachIndexed { index, amount ->
                            if (index > 0) {
                                HorizontalDivider(color = SlateSurfaceVariant)
                            }
                            BreakdownLineItem(
                                label = stringResource(rataTitles[index]),
                                value = ItalianCurrencyFormatter.formatEuro(amount),
                                valueColor = CoralRed
                            )
                        }
                    }
                }
            }

            DisclaimerFooter()
        }
    }
}

@Composable
private fun DeadlineCard(
    title: String,
    subtitle: String,
    totalAmount: BigDecimal,
    items: List<F24LineItem>,
    isPrimoAnno: Boolean,
    cardTag: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(cardTag),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, SlateBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = DeepNavy,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = stringResource(R.string.cd_calendar_icon),
                            tint = Color.White,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            color = SlateTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateTextSecondary
                        )
                    }
                }
                Text(
                    text = ItalianCurrencyFormatter.formatEuro(totalAmount),
                    style = NumericMediumStyle,
                    color = if (totalAmount > BigDecimal.ZERO) CoralRed else EmeraldGreen
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = SlateSurfaceVariant)
            Spacer(modifier = Modifier.height(6.dp))

            if (items.isEmpty()) {
                Text(
                    text = if (isPrimoAnno) {
                        stringResource(R.string.scadenza_zero_primo_anno)
                    } else {
                        ItalianCurrencyFormatter.formatEuro(BigDecimal.ZERO)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateTextMuted,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            } else {
                items.forEachIndexed { idx, line ->
                    if (idx > 0) {
                        HorizontalDivider(color = SlateSurfaceVariant)
                    }
                    BreakdownLineItem(
                        label = f24LineLabel(line.labelResKey),
                        value = ItalianCurrencyFormatter.formatEuro(line.amount),
                        valueColor = CoralRed
                    )
                }
            }
        }
    }
}

@Composable
private fun f24LineLabel(type: F24LineType): String = when (type) {
    F24LineType.IMPOSTA_PRIMO_ACCONTO -> stringResource(R.string.scadenza_voce_imposta_saldo_acconto)
    F24LineType.IMPOSTA_SECONDO_ACCONTO -> stringResource(R.string.scadenza_voce_imposta_secondo_acconto)
    F24LineType.INPS_GS_SALDO -> stringResource(R.string.scadenza_voce_saldo_residuo)
    F24LineType.INPS_GS_PRIMO_ACCONTO -> stringResource(R.string.scadenza_voce_inps_gs_primo)
    F24LineType.INPS_GS_SECONDO_ACCONTO -> stringResource(R.string.scadenza_voce_inps_gs_secondo)
    F24LineType.INPS_ECCEDENZA_PRIMO_ACCONTO -> stringResource(R.string.scadenza_voce_eccedenza_ac_primo)
    F24LineType.INPS_ECCEDENZA_SECONDO_ACCONTO -> stringResource(R.string.scadenza_voce_eccedenza_ac_secondo)
}
