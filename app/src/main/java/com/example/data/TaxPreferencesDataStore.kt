package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.AtecoCatalog
import com.example.domain.CassaPrevidenziale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "forfettario_settings")

data class UserTaxSettings(
    val fatturatoAnnuo: String = "45000.00",
    val atecoId: String = AtecoCatalog.defaultCategory.id,
    val isStartup5Percent: Boolean = false,
    val cassaPrevidenziale: CassaPrevidenziale = CassaPrevidenziale.GESTIONE_SEPARATA,
    val riduzioneContributiva: Boolean = false,
    val isPrimoAnno: Boolean = false
)

class TaxPreferencesDataStore(private val context: Context) {

    private object Keys {
        val FATTURATO_ANNUO = stringPreferencesKey("fatturato_annuo")
        val ATECO_ID = stringPreferencesKey("ateco_id")
        val IS_STARTUP = booleanPreferencesKey("is_startup_5_percent")
        val CASSA_CODE = stringPreferencesKey("cassa_code")
        val RIDUZIONE = booleanPreferencesKey("riduzione_contributiva")
        val PRIMO_ANNO = booleanPreferencesKey("is_primo_anno")
    }

    val settingsFlow: Flow<UserTaxSettings> = context.dataStore.data.map { prefs ->
        UserTaxSettings(
            fatturatoAnnuo = prefs[Keys.FATTURATO_ANNUO] ?: "45000.00",
            atecoId = prefs[Keys.ATECO_ID] ?: AtecoCatalog.defaultCategory.id,
            isStartup5Percent = prefs[Keys.IS_STARTUP] ?: false,
            cassaPrevidenziale = CassaPrevidenziale.fromCode(prefs[Keys.CASSA_CODE]),
            riduzioneContributiva = prefs[Keys.RIDUZIONE] ?: false,
            isPrimoAnno = prefs[Keys.PRIMO_ANNO] ?: false
        )
    }

    suspend fun saveSettings(settings: UserTaxSettings) {
        context.dataStore.edit { prefs ->
            prefs[Keys.FATTURATO_ANNUO] = settings.fatturatoAnnuo
            prefs[Keys.ATECO_ID] = settings.atecoId
            prefs[Keys.IS_STARTUP] = settings.isStartup5Percent
            prefs[Keys.CASSA_CODE] = settings.cassaPrevidenziale.code
            prefs[Keys.RIDUZIONE] = settings.riduzioneContributiva
            prefs[Keys.PRIMO_ANNO] = settings.isPrimoAnno
        }
    }
}
