package com.example.ui

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.SavedRecordEntity
import com.example.data.SavedRecordType
import com.example.data.TaxRepository
import com.example.data.UserTaxSettings
import com.example.domain.AtecoCatalog
import com.example.domain.AtecoCategory
import com.example.domain.CassaPrevidenziale
import com.example.domain.ForfettarioCalculator
import com.example.domain.ForfettarioInput
import com.example.domain.ForfettarioResult
import com.example.domain.ReverseInvoiceResult
import com.example.domain.ScadenzeF24Result
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode

enum class MainTab {
    SIMULATORE,
    INVERSO,
    SCADENZE,
    STORICO
}

enum class HistoryFilter {
    TUTTE,
    SIMULAZIONI,
    FATTURE
}

data class SimulatoreUiState(
    val activeTab: MainTab = MainTab.SIMULATORE,
    val input: ForfettarioInput = ForfettarioInput(),
    val fatturatoText: String = "45000",
    val fatturatoError: Boolean = false,
    val simulationResult: ForfettarioResult,
    val nettoDesideratoText: String = "2000",
    val nettoDesideratoError: Boolean = false,
    val reverseResult: ReverseInvoiceResult,
    val isPrimoAnno: Boolean = false,
    val scadenzeResult: ScadenzeF24Result,
    val historyFilter: HistoryFilter = HistoryFilter.TUTTE
)

class SimulatoreViewModel(
    private val repository: TaxRepository,
    private val calculator: ForfettarioCalculator = ForfettarioCalculator()
) : ViewModel() {

    private val initialInput = ForfettarioInput()
    private val initialResult = calculator.calculate(initialInput)

    private val _uiState = MutableStateFlow(
        SimulatoreUiState(
            input = initialInput,
            simulationResult = initialResult,
            reverseResult = calculator.calculateReverseInvoice(BigDecimal("2000.00"), initialInput),
            scadenzeResult = calculator.calculateScadenzeF24(initialResult, isPrimoAnno = false)
        )
    )
    val uiState: StateFlow<SimulatoreUiState> = _uiState.asStateFlow()

    val savedRecords: StateFlow<List<SavedRecordEntity>> = repository.savedRecords
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _snackbarEvents = MutableSharedFlow<Int>()
    val snackbarEvents: SharedFlow<Int> = _snackbarEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            val saved = repository.userSettings.first()
            val fatturato = parseDecimalOrNull(saved.fatturatoAnnuo)
                ?.coerceIn(BigDecimal.ZERO, ForfettarioCalculator.MAX_FATTURATO)
                ?: BigDecimal("45000.00")

            val loadedInput = ForfettarioInput(
                fatturatoAnnuo = fatturato,
                atecoCategory = AtecoCatalog.findById(saved.atecoId),
                isStartup5Percent = saved.isStartup5Percent,
                cassaPrevidenziale = saved.cassaPrevidenziale,
                riduzioneContributiva = saved.riduzioneContributiva
            )
            recalculate(
                newInput = loadedInput,
                newFatturatoText = formatInputNumber(fatturato),
                newIsPrimoAnno = saved.isPrimoAnno,
                persist = false
            )
        }
    }

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun onFatturatoSliderChanged(sliderValue: Float) {
        val rounded = BigDecimal(sliderValue.toDouble())
            .setScale(0, RoundingMode.HALF_UP)
            .coerceIn(BigDecimal.ZERO, ForfettarioCalculator.MAX_FATTURATO)
        val newInput = _uiState.value.input.copy(fatturatoAnnuo = rounded)
        recalculate(
            newInput = newInput,
            newFatturatoText = rounded.toPlainString(),
            fatturatoError = false
        )
    }

    fun onFatturatoPresetSelected(amount: BigDecimal) {
        val newInput = _uiState.value.input.copy(fatturatoAnnuo = amount)
        recalculate(
            newInput = newInput,
            newFatturatoText = amount.setScale(0, RoundingMode.HALF_UP).toPlainString(),
            fatturatoError = false
        )
    }

    fun onFatturatoTextChanged(rawText: String) {
        val sanitized = sanitizeNumericInput(rawText)
        if (sanitized.isEmpty()) {
            val newInput = _uiState.value.input.copy(fatturatoAnnuo = BigDecimal.ZERO)
            recalculate(
                newInput = newInput,
                newFatturatoText = "",
                fatturatoError = false,
                persist = false
            )
            return
        }

        val parsed = parseDecimalOrNull(sanitized)
        if (parsed == null || parsed < BigDecimal.ZERO || parsed > ForfettarioCalculator.MAX_FATTURATO) {
            _uiState.update { it.copy(fatturatoText = sanitized, fatturatoError = true) }
            return
        }

        val newInput = _uiState.value.input.copy(fatturatoAnnuo = parsed)
        recalculate(
            newInput = newInput,
            newFatturatoText = sanitized,
            fatturatoError = false
        )
    }

    fun onAtecoSelected(category: AtecoCategory) {
        val newInput = _uiState.value.input.copy(atecoCategory = category)
        recalculate(newInput = newInput)
    }

    fun onAliquotaStartupChanged(isStartup: Boolean) {
        val newInput = _uiState.value.input.copy(isStartup5Percent = isStartup)
        recalculate(newInput = newInput)
    }

    fun onCassaSelected(cassa: CassaPrevidenziale) {
        val newInput = _uiState.value.input.copy(cassaPrevidenziale = cassa)
        recalculate(newInput = newInput)
    }

    fun onRiduzioneChanged(enabled: Boolean) {
        val newInput = _uiState.value.input.copy(riduzioneContributiva = enabled)
        recalculate(newInput = newInput)
    }

    fun onNettoDesideratoChanged(rawText: String) {
        val sanitized = sanitizeNumericInput(rawText)
        if (sanitized.isEmpty()) {
            _uiState.update { state ->
                state.copy(
                    nettoDesideratoText = "",
                    nettoDesideratoError = false,
                    reverseResult = calculator.calculateReverseInvoice(BigDecimal.ZERO, state.input)
                )
            }
            return
        }

        val parsed = parseDecimalOrNull(sanitized)
        if (parsed == null || parsed < BigDecimal.ZERO || parsed > ForfettarioCalculator.MAX_FATTURATO) {
            _uiState.update { it.copy(nettoDesideratoText = sanitized, nettoDesideratoError = true) }
            return
        }

        _uiState.update { state ->
            state.copy(
                nettoDesideratoText = sanitized,
                nettoDesideratoError = false,
                reverseResult = calculator.calculateReverseInvoice(parsed, state.input)
            )
        }
    }

    fun onNettoPresetSelected(amount: BigDecimal) {
        _uiState.update { state ->
            state.copy(
                nettoDesideratoText = amount.setScale(0, RoundingMode.HALF_UP).toPlainString(),
                nettoDesideratoError = false,
                reverseResult = calculator.calculateReverseInvoice(amount, state.input)
            )
        }
    }

    fun onPrimoAnnoChanged(isPrimoAnno: Boolean) {
        recalculate(newIsPrimoAnno = isPrimoAnno)
    }

    fun onHistoryFilterChanged(filter: HistoryFilter) {
        _uiState.update { it.copy(historyFilter = filter) }
    }

    fun saveCurrentSimulation() {
        val current = _uiState.value
        viewModelScope.launch {
            repository.saveSimulation(current.input, current.simulationResult)
            emitMessage(R.string.msg_simulazione_salvata)
        }
    }

    fun saveCurrentReverseInvoice() {
        val current = _uiState.value
        if (current.reverseResult.lordoDaFatturare <= BigDecimal.ZERO) return
        viewModelScope.launch {
            repository.saveReverseInvoice(current.input, current.reverseResult)
            emitMessage(R.string.msg_fattura_salvata)
        }
    }

    fun deleteSavedRecord(id: Long) {
        viewModelScope.launch {
            repository.deleteRecord(id)
            emitMessage(R.string.msg_elemento_eliminato)
        }
    }

    fun loadSavedRecord(record: SavedRecordEntity) {
        val ateco = AtecoCatalog.findById(record.atecoId)
        val cassa = CassaPrevidenziale.fromCode(record.cassaCode)
        val type = SavedRecordType.fromCode(record.recordType)
        val primaryAmount = parseDecimalOrNull(record.primaryInputAmount) ?: BigDecimal("45000.00")

        val current = _uiState.value
        when (type) {
            SavedRecordType.SIMULAZIONE -> {
                val restoredInput = ForfettarioInput(
                    fatturatoAnnuo = primaryAmount.coerceIn(BigDecimal.ZERO, ForfettarioCalculator.MAX_FATTURATO),
                    atecoCategory = ateco,
                    isStartup5Percent = record.isStartup5Percent,
                    cassaPrevidenziale = cassa,
                    riduzioneContributiva = record.riduzioneContributiva
                )
                recalculate(
                    newInput = restoredInput,
                    newFatturatoText = formatInputNumber(restoredInput.fatturatoAnnuo),
                    fatturatoError = false
                )
                _uiState.update { it.copy(activeTab = MainTab.SIMULATORE) }
            }
            SavedRecordType.FATTURA_INVERSA -> {
                val restoredInput = current.input.copy(
                    atecoCategory = ateco,
                    isStartup5Percent = record.isStartup5Percent,
                    cassaPrevidenziale = cassa,
                    riduzioneContributiva = record.riduzioneContributiva
                )
                recalculate(
                    newInput = restoredInput,
                    newNettoDesideratoText = formatInputNumber(primaryAmount)
                )
                _uiState.update { it.copy(activeTab = MainTab.INVERSO) }
            }
        }
        viewModelScope.launch {
            emitMessage(R.string.msg_elemento_caricato)
        }
    }

    private fun recalculate(
        newInput: ForfettarioInput = _uiState.value.input,
        newFatturatoText: String = _uiState.value.fatturatoText,
        fatturatoError: Boolean = _uiState.value.fatturatoError,
        newNettoDesideratoText: String = _uiState.value.nettoDesideratoText,
        newIsPrimoAnno: Boolean = _uiState.value.isPrimoAnno,
        persist: Boolean = true
    ) {
        val simResult = calculator.calculate(newInput)
        val nettoTarget = parseDecimalOrNull(newNettoDesideratoText) ?: BigDecimal.ZERO
        val revResult = calculator.calculateReverseInvoice(nettoTarget, newInput)
        val scadenzeResult = calculator.calculateScadenzeF24(simResult, newIsPrimoAnno)

        _uiState.update { state ->
            state.copy(
                input = newInput,
                fatturatoText = newFatturatoText,
                fatturatoError = fatturatoError,
                simulationResult = simResult,
                nettoDesideratoText = newNettoDesideratoText,
                reverseResult = revResult,
                isPrimoAnno = newIsPrimoAnno,
                scadenzeResult = scadenzeResult
            )
        }

        if (persist) {
            viewModelScope.launch {
                repository.updateSettings(
                    UserTaxSettings(
                        fatturatoAnnuo = newInput.fatturatoAnnuo.toPlainString(),
                        atecoId = newInput.atecoCategory.id,
                        isStartup5Percent = newInput.isStartup5Percent,
                        cassaPrevidenziale = newInput.cassaPrevidenziale,
                        riduzioneContributiva = newInput.riduzioneContributiva,
                        isPrimoAnno = newIsPrimoAnno
                    )
                )
            }
        }
    }

    private suspend fun emitMessage(@StringRes resId: Int) {
        _snackbarEvents.emit(resId)
    }

    private fun sanitizeNumericInput(raw: String): String {
        val filtered = raw.filter { it.isDigit() || it == ',' || it == '.' }
        val normalized = filtered.replace(',', '.')
        val firstDot = normalized.indexOf('.')
        return if (firstDot >= 0) {
            val intPart = normalized.substring(0, firstDot).take(6)
            val decPart = normalized.substring(firstDot + 1).replace(".", "").take(2)
            if (filtered.contains(',')) "$intPart,$decPart" else "$intPart.$decPart"
        } else {
            filtered.take(6)
        }
    }

    private fun parseDecimalOrNull(text: String): BigDecimal? {
        val normalized = text.trim().replace(',', '.')
        if (normalized.isEmpty() || normalized == ".") return null
        return normalized.toBigDecimalOrNull()
    }

    private fun formatInputNumber(value: BigDecimal): String {
        val stripped = value.stripTrailingZeros()
        return if (stripped.scale() <= 0) {
            value.setScale(0, RoundingMode.HALF_UP).toPlainString()
        } else {
            value.setScale(2, RoundingMode.HALF_UP).toPlainString().replace('.', ',')
        }
    }

    class Factory(private val repository: TaxRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(SimulatoreViewModel::class.java)) {
                return SimulatoreViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
