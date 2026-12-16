package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class SavedRecordType(val code: String) {
    SIMULAZIONE("SIMULAZIONE"),
    FATTURA_INVERSA("FATTURA_INVERSA");

    companion object {
        fun fromCode(code: String): SavedRecordType =
            entries.firstOrNull { it.code == code } ?: SIMULAZIONE
    }
}

@Entity(tableName = "saved_records")
data class SavedRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recordType: String,
    val atecoId: String,
    val atecoTitle: String,
    val coefficientPercent: Int,
    val isStartup5Percent: Boolean,
    val cassaCode: String,
    val riduzioneContributiva: Boolean,
    val primaryInputAmount: String,
    val nettoAmount: String,
    val lordoAmount: String,
    val inpsAmount: String,
    val impostaAmount: String,
    val hasMarcaDaBollo: Boolean,
    val createdAtMillis: Long = System.currentTimeMillis()
)
