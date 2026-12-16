package com.example.domain

import java.math.BigDecimal

enum class CassaPrevidenziale(val code: String) {
    GESTIONE_SEPARATA("GESTIONE_SEPARATA"),
    ARTIGIANI("ARTIGIANI"),
    COMMERCIANTI("COMMERCIANTI");

    companion object {
        fun fromCode(code: String?): CassaPrevidenziale =
            entries.firstOrNull { it.code == code } ?: GESTIONE_SEPARATA
    }
}

enum class ThresholdStatus {
    SICURO,
    ATTENZIONE,
    SUPERATA_85K,
    USCITA_IMMEDIATA_100K
}

data class AtecoCategory(
    val id: String,
    val atecoCode: String,
    val title: String,
    val description: String,
    val coefficientPercent: Int
) {
    val coefficientDecimal: BigDecimal
        get() = BigDecimal(coefficientPercent).divide(BigDecimal("100"))
}

object AtecoCatalog {
    val defaultCategory = AtecoCategory(
        id = "it_consulenza_78",
        atecoCode = "62.01 / 70.22",
        title = "Consulenti, Sviluppatori & Professionisti",
        description = "Attività professionali, scientifiche, tecniche, IT e consulenza",
        coefficientPercent = 78
    )

    val categories: List<AtecoCategory> = listOf(
        defaultCategory,
        AtecoCategory(
            id = "design_marketing_78",
            atecoCode = "73.11 / 74.10",
            title = "Marketing, Grafica & Design",
            description = "Agenzie pubblicitarie, social media manager, designer",
            coefficientPercent = 78
        ),
        AtecoCategory(
            id = "sanita_78",
            atecoCode = "86.90",
            title = "Professioni Sanitarie & Formazione",
            description = "Psicologi, fisioterapisti, formatori e docenti privati",
            coefficientPercent = 78
        ),
        AtecoCategory(
            id = "commercio_40",
            atecoCode = "47.91",
            title = "Commercio, E-commerce & Ristorazione",
            description = "Commercio al dettaglio/ingrosso, e-commerce, alloggio e ristorazione",
            coefficientPercent = 40
        ),
        AtecoCategory(
            id = "ambulanti_alimentari_40",
            atecoCode = "47.81",
            title = "Commercio Ambulante Alimentari",
            description = "Commercio ambulante di prodotti alimentari e bevande",
            coefficientPercent = 40
        ),
        AtecoCategory(
            id = "ambulanti_altro_54",
            atecoCode = "47.89",
            title = "Commercio Ambulante Altri Prodotti",
            description = "Commercio ambulante di articoli non alimentari",
            coefficientPercent = 54
        ),
        AtecoCategory(
            id = "intermediari_62",
            atecoCode = "46.19",
            title = "Agenti e Intermediari di Commercio",
            description = "Agenti di commercio, procacciatori d'affari e rappresentanti",
            coefficientPercent = 62
        ),
        AtecoCategory(
            id = "artigiani_servizi_67",
            atecoCode = "96.02 / 81.21",
            title = "Artigiani, Manutenzione & Servizi",
            description = "Elettricisti, idraulici, parrucchieri, estetica e altre attività",
            coefficientPercent = 67
        ),
        AtecoCategory(
            id = "manifattura_alimentare_67",
            atecoCode = "10.71",
            title = "Industrie Alimentari e Artigianato",
            description = "Produzione alimentare, laboratori artigiani e manifattura",
            coefficientPercent = 67
        ),
        AtecoCategory(
            id = "costruzioni_immobiliare_86",
            atecoCode = "41.20 / 68.31",
            title = "Costruzioni & Attività Immobiliari",
            description = "Imprese edili, ristrutturazioni e intermediazione immobiliare",
            coefficientPercent = 86
        )
    )

    fun findById(id: String?): AtecoCategory =
        categories.firstOrNull { it.id == id } ?: defaultCategory
}

data class ForfettarioInput(
    val fatturatoAnnuo: BigDecimal = BigDecimal("45000.00"),
    val atecoCategory: AtecoCategory = AtecoCatalog.defaultCategory,
    val isStartup5Percent: Boolean = false,
    val cassaPrevidenziale: CassaPrevidenziale = CassaPrevidenziale.GESTIONE_SEPARATA,
    val riduzioneContributiva: Boolean = false
)

data class ForfettarioResult(
    val fatturatoAnnuo: BigDecimal,
    val coefficienteAteco: BigDecimal,
    val redditoLordo: BigDecimal,
    val contributiInps: BigDecimal,
    val contributiInpsFissi: BigDecimal,
    val contributiInpsEccedenza: BigDecimal,
    val redditoImponibile: BigDecimal,
    val impostaSostitutiva: BigDecimal,
    val totaleImposteEContributi: BigDecimal,
    val nettoAnnuale: BigDecimal,
    val nettoMensile: BigDecimal,
    val percentualeAccantonamento: BigDecimal,
    val thresholdStatus: ThresholdStatus,
    val thresholdProgress: Float,
    val isStartup5Percent: Boolean,
    val cassaPrevidenziale: CassaPrevidenziale
)

data class ReverseInvoiceResult(
    val nettoDesiderato: BigDecimal,
    val lordoDaFatturare: BigDecimal,
    val quotaInps: BigDecimal,
    val quotaImposta: BigDecimal,
    val totaleAccantonamento: BigDecimal,
    val percentualeAccantonamento: BigDecimal,
    val hasMarcaDaBollo: Boolean,
    val marcaDaBollo: BigDecimal,
    val totaleDocumento: BigDecimal
)

data class F24LineItem(
    val labelResKey: F24LineType,
    val amount: BigDecimal
)

enum class F24LineType {
    IMPOSTA_PRIMO_ACCONTO,
    IMPOSTA_SECONDO_ACCONTO,
    INPS_GS_SALDO,
    INPS_GS_PRIMO_ACCONTO,
    INPS_GS_SECONDO_ACCONTO,
    INPS_ECCEDENZA_PRIMO_ACCONTO,
    INPS_ECCEDENZA_SECONDO_ACCONTO
}

data class ScadenzeF24Result(
    val isPrimoAnno: Boolean,
    val cassaPrevidenziale: CassaPrevidenziale,
    val totale30Giugno: BigDecimal,
    val voci30Giugno: List<F24LineItem>,
    val totale30Novembre: BigDecimal,
    val voci30Novembre: List<F24LineItem>,
    val rateFisseTrimestrali: List<BigDecimal>,
    val totaleAnnuoF24: BigDecimal
)
