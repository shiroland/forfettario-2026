package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SavedRecordEntity
import com.example.data.SavedRecordType
import com.example.domain.CassaPrevidenziale
import com.example.domain.ItalianCurrencyFormatter
import com.example.ui.HistoryFilter
import com.example.ui.components.DisclaimerFooter
import com.example.ui.components.cassaLabel
import com.example.ui.theme.AmberTint
import com.example.ui.theme.AmberWarningDark
import com.example.ui.theme.CoralRed
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenDark
import com.example.ui.theme.EmeraldTint
import com.example.ui.theme.NumericRowStyle
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateSurfaceVariant
import com.example.ui.theme.SlateTextMuted
import com.example.ui.theme.SlateTextPrimary
import com.example.ui.theme.SlateTextSecondary
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StoricoScreen(
    records: List<SavedRecordEntity>,
    activeFilter: HistoryFilter,
    onFilterChanged: (HistoryFilter) -> Unit,
    onRecordClick: (SavedRecordEntity) -> Unit,
    onDeleteRecord: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredRecords = remember(records, activeFilter) {
        when (activeFilter) {
            HistoryFilter.TUTTE -> records
            HistoryFilter.SIMULAZIONI -> records.filter {
                SavedRecordType.fromCode(it.recordType) == SavedRecordType.SIMULAZIONE
            }
            HistoryFilter.FATTURE -> records.filter {
                SavedRecordType.fromCode(it.recordType) == SavedRecordType.FATTURA_INVERSA
            }
        }
    }

    val dateFormatter = remember {
        SimpleDateFormat("dd/MM/yyyy • HH:mm", Locale.ITALY)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.storico_title),
                style = MaterialTheme.typography.headlineMedium,
                color = SlateTextPrimary
            )
            Text(
                text = stringResource(R.string.storico_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = SlateTextSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Filter Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = activeFilter == HistoryFilter.TUTTE,
                    onClick = { onFilterChanged(HistoryFilter.TUTTE) },
                    label = { Text(stringResource(R.string.filter_tutte)) },
                    modifier = Modifier.testTag("filter_tutte"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DeepNavy,
                        selectedLabelColor = Color.White
                    )
                )
                FilterChip(
                    selected = activeFilter == HistoryFilter.SIMULAZIONI,
                    onClick = { onFilterChanged(HistoryFilter.SIMULAZIONI) },
                    label = { Text(stringResource(R.string.filter_simulazioni)) },
                    modifier = Modifier.testTag("filter_simulazioni"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DeepNavy,
                        selectedLabelColor = Color.White
                    )
                )
                FilterChip(
                    selected = activeFilter == HistoryFilter.FATTURE,
                    onClick = { onFilterChanged(HistoryFilter.FATTURE) },
                    label = { Text(stringResource(R.string.filter_fatture)) },
                    modifier = Modifier.testTag("filter_fatture"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmeraldGreen,
                        selectedLabelColor = Color.White
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (filteredRecords.isEmpty()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        color = SlateSurfaceVariant,
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, SlateBorder)
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = stringResource(R.string.cd_empty_history),
                            tint = SlateTextMuted,
                            modifier = Modifier
                                .padding(20.dp)
                                .size(44.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.storico_empty_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = SlateTextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.storico_empty_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateTextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
                DisclaimerFooter(modifier = Modifier.padding(bottom = 14.dp))
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredRecords, key = { it.id }) { record ->
                        SavedRecordCard(
                            record = record,
                            formattedDate = dateFormatter.format(Date(record.createdAtMillis)),
                            onClick = { onRecordClick(record) },
                            onDelete = { onDeleteRecord(record.id) }
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        DisclaimerFooter()
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedRecordCard(
    record: SavedRecordEntity,
    formattedDate: String,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val type = SavedRecordType.fromCode(record.recordType)
    val isSimulation = type == SavedRecordType.SIMULAZIONE
    val netto = record.nettoAmount.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val lordo = record.lordoAmount.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val cassa = CassaPrevidenziale.fromCode(record.cassaCode)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("storico_card_${record.id}")
            .clickable(onClick = onClick),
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = if (isSimulation) DeepNavy else EmeraldTint,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isSimulation) {
                                stringResource(R.string.storico_badge_simulazione)
                            } else {
                                stringResource(R.string.storico_badge_fattura)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSimulation) Color.White else EmeraldGreenDark,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateTextMuted
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_record_${record.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = stringResource(R.string.storico_delete_cd),
                        tint = CoralRed,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Text(
                text = record.atecoTitle,
                style = MaterialTheme.typography.titleSmall,
                color = SlateTextPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(
                    R.string.inverso_profile_summary,
                    cassaLabel(cassa),
                    record.coefficientPercent,
                    if (record.isStartup5Percent) "5%" else "15%"
                ),
                style = MaterialTheme.typography.bodySmall,
                color = SlateTextSecondary
            )

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = SlateSurfaceVariant)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isSimulation) {
                        stringResource(
                            R.string.storico_item_fatturato,
                            ItalianCurrencyFormatter.formatEuro(lordo)
                        )
                    } else {
                        stringResource(
                            R.string.storico_item_netto_target,
                            ItalianCurrencyFormatter.formatEuro(netto)
                        )
                    },
                    style = NumericRowStyle,
                    color = SlateTextPrimary
                )
                Text(
                    text = if (isSimulation) {
                        stringResource(
                            R.string.storico_item_netto,
                            ItalianCurrencyFormatter.formatEuro(netto)
                        )
                    } else {
                        stringResource(
                            R.string.storico_item_lordo_fattura,
                            ItalianCurrencyFormatter.formatEuro(lordo)
                        )
                    },
                    style = NumericRowStyle.copy(fontWeight = FontWeight.Bold),
                    color = EmeraldGreenDark
                )
            }

            if (!isSimulation && record.hasMarcaDaBollo) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = AmberTint,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.bollo_badge_active),
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberWarningDark,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.storico_load_hint),
                style = MaterialTheme.typography.labelSmall,
                color = SlateTextMuted
            )
        }
    }
}
