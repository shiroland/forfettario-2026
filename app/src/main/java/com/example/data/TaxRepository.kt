package com.example.data

import com.example.domain.ForfettarioInput
import com.example.domain.ForfettarioResult
import com.example.domain.ReverseInvoiceResult
import kotlinx.coroutines.flow.Flow

class TaxRepository(
    private val savedRecordDao: SavedRecordDao,
    private val preferencesDataStore: TaxPreferencesDataStore
) {
    val savedRecords: Flow<List<SavedRecordEntity>> = savedRecordDao.getAllRecords()
    val userSettings: Flow<UserTaxSettings> = preferencesDataStore.settingsFlow

    suspend fun updateSettings(settings: UserTaxSettings) {
        preferencesDataStore.saveSettings(settings)
    }

    suspend fun saveSimulation(input: ForfettarioInput, result: ForfettarioResult) {
        savedRecordDao.insertRecord(
            SavedRecordEntity(
                recordType = SavedRecordType.SIMULAZIONE.code,
                atecoId = input.atecoCategory.id,
                atecoTitle = input.atecoCategory.title,
                coefficientPercent = input.atecoCategory.coefficientPercent,
                isStartup5Percent = input.isStartup5Percent,
                cassaCode = input.cassaPrevidenziale.code,
                riduzioneContributiva = input.riduzioneContributiva,
                primaryInputAmount = result.fatturatoAnnuo.toPlainString(),
                nettoAmount = result.nettoAnnuale.toPlainString(),
                lordoAmount = result.fatturatoAnnuo.toPlainString(),
                inpsAmount = result.contributiInps.toPlainString(),
                impostaAmount = result.impostaSostitutiva.toPlainString(),
                hasMarcaDaBollo = false
            )
        )
    }

    suspend fun saveReverseInvoice(input: ForfettarioInput, result: ReverseInvoiceResult) {
        savedRecordDao.insertRecord(
            SavedRecordEntity(
                recordType = SavedRecordType.FATTURA_INVERSA.code,
                atecoId = input.atecoCategory.id,
                atecoTitle = input.atecoCategory.title,
                coefficientPercent = input.atecoCategory.coefficientPercent,
                isStartup5Percent = input.isStartup5Percent,
                cassaCode = input.cassaPrevidenziale.code,
                riduzioneContributiva = input.riduzioneContributiva,
                primaryInputAmount = result.nettoDesiderato.toPlainString(),
                nettoAmount = result.nettoDesiderato.toPlainString(),
                lordoAmount = result.lordoDaFatturare.toPlainString(),
                inpsAmount = result.quotaInps.toPlainString(),
                impostaAmount = result.quotaImposta.toPlainString(),
                hasMarcaDaBollo = result.hasMarcaDaBollo
            )
        )
    }

    suspend fun deleteRecord(id: Long) {
        savedRecordDao.deleteRecordById(id)
    }
}
