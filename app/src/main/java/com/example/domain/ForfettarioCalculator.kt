package com.example.domain

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

class ForfettarioCalculator {

    companion object {
        val MAX_FATTURATO = BigDecimal("100000.00")
        val SOGLIA_ATTENZIONE = BigDecimal("75000.00")
        val SOGLIA_FORFETTARIO = BigDecimal("85000.00")

        val MINIMALE_ARTIGIANI_COMMERCIANTI = BigDecimal("18808.00")
        val FISSO_ARTIGIANI = BigDecimal("4521.36")
        val FISSO_COMMERCIANTI = BigDecimal("4611.64")
        val ALIQUOTA_ECCEDENZA_ARTIGIANI = BigDecimal("0.24")
        val ALIQUOTA_ECCEDENZA_COMMERCIANTI = BigDecimal("0.2448")
        val SCONTO_ARTIGIANI_COMMERCIANTI = BigDecimal("0.65") // 35% reduction

        val ALIQUOTA_GS_ORDINARIA = BigDecimal("0.2607")
        val ALIQUOTA_GS_RIDOTTA = BigDecimal("0.24")

        val ALIQUOTA_IMPOSTA_STARTUP = BigDecimal("0.05")
        val ALIQUOTA_IMPOSTA_ORDINARIA = BigDecimal("0.15")

        val SOGLIA_BOLLO = BigDecimal("77.47")
        val IMPORTO_BOLLO = BigDecimal("2.00")

        private val SOGLIA_ACCONTO_MINIMO = BigDecimal("51.65")
        private val SOGLIA_ACCONTO_UNICO = BigDecimal("257.52")
        private val HUNDRED = BigDecimal("100")
        private val TWELVE = BigDecimal("12")
        private val CALC_CONTEXT = MathContext(12, RoundingMode.HALF_UP)
    }

    fun calculate(input: ForfettarioInput): ForfettarioResult {
        val fatturato = input.fatturatoAnnuo
            .max(BigDecimal.ZERO)
            .min(MAX_FATTURATO)
            .setScale(2, RoundingMode.HALF_UP)

        val coeff = input.atecoCategory.coefficientDecimal
        val redditoLordo = fatturato.multiply(coeff).setScale(2, RoundingMode.HALF_UP)

        var inpsFissi = BigDecimal.ZERO
        var inpsEccedenza = BigDecimal.ZERO

        val contributiInps = when (input.cassaPrevidenziale) {
            CassaPrevidenziale.GESTIONE_SEPARATA -> {
                val aliquotaGs = if (input.riduzioneContributiva) {
                    ALIQUOTA_GS_RIDOTTA
                } else {
                    ALIQUOTA_GS_ORDINARIA
                }
                redditoLordo.multiply(aliquotaGs).setScale(2, RoundingMode.HALF_UP)
            }

            CassaPrevidenziale.ARTIGIANI -> {
                val excessBase = redditoLordo.subtract(MINIMALE_ARTIGIANI_COMMERCIANTI)
                    .max(BigDecimal.ZERO)
                val rawFixed = FISSO_ARTIGIANI
                val rawExcess = excessBase.multiply(ALIQUOTA_ECCEDENZA_ARTIGIANI)
                val factor = if (input.riduzioneContributiva) SCONTO_ARTIGIANI_COMMERCIANTI else BigDecimal.ONE
                inpsFissi = rawFixed.multiply(factor).setScale(2, RoundingMode.HALF_UP)
                inpsEccedenza = rawExcess.multiply(factor).setScale(2, RoundingMode.HALF_UP)
                rawFixed.add(rawExcess).multiply(factor).setScale(2, RoundingMode.HALF_UP)
            }

            CassaPrevidenziale.COMMERCIANTI -> {
                val excessBase = redditoLordo.subtract(MINIMALE_ARTIGIANI_COMMERCIANTI)
                    .max(BigDecimal.ZERO)
                val rawFixed = FISSO_COMMERCIANTI
                val rawExcess = excessBase.multiply(ALIQUOTA_ECCEDENZA_COMMERCIANTI)
                val factor = if (input.riduzioneContributiva) SCONTO_ARTIGIANI_COMMERCIANTI else BigDecimal.ONE
                inpsFissi = rawFixed.multiply(factor).setScale(2, RoundingMode.HALF_UP)
                inpsEccedenza = rawExcess.multiply(factor).setScale(2, RoundingMode.HALF_UP)
                rawFixed.add(rawExcess).multiply(factor).setScale(2, RoundingMode.HALF_UP)
            }
        }

        val redditoImponibile = redditoLordo.subtract(contributiInps)
            .max(BigDecimal.ZERO)
            .setScale(2, RoundingMode.HALF_UP)

        val aliquotaImposta = if (input.isStartup5Percent) {
            ALIQUOTA_IMPOSTA_STARTUP
        } else {
            ALIQUOTA_IMPOSTA_ORDINARIA
        }
        val impostaSostitutiva = redditoImponibile.multiply(aliquotaImposta)
            .setScale(2, RoundingMode.HALF_UP)

        val totaleTrattenute = contributiInps.add(impostaSostitutiva)
            .setScale(2, RoundingMode.HALF_UP)

        val nettoAnnuale = fatturato.subtract(contributiInps).subtract(impostaSostitutiva)
            .setScale(2, RoundingMode.HALF_UP)

        val nettoMensile = nettoAnnuale.divide(TWELVE, 2, RoundingMode.HALF_UP)

        val percentualeAccantonamento = if (fatturato > BigDecimal.ZERO) {
            totaleTrattenute.multiply(HUNDRED)
                .divide(fatturato, 1, RoundingMode.HALF_UP)
        } else {
            BigDecimal.ZERO.setScale(1, RoundingMode.HALF_UP)
        }

        val thresholdStatus = when {
            fatturato > SOGLIA_FORFETTARIO && fatturato >= MAX_FATTURATO -> ThresholdStatus.USCITA_IMMEDIATA_100K
            fatturato > SOGLIA_FORFETTARIO -> ThresholdStatus.SUPERATA_85K
            fatturato >= SOGLIA_ATTENZIONE -> ThresholdStatus.ATTENZIONE
            else -> ThresholdStatus.SICURO
        }

        val progress = (fatturato.toFloat() / SOGLIA_FORFETTARIO.toFloat()).coerceIn(0f, 1f)

        return ForfettarioResult(
            fatturatoAnnuo = fatturato,
            coefficienteAteco = coeff,
            redditoLordo = redditoLordo,
            contributiInps = contributiInps,
            contributiInpsFissi = inpsFissi,
            contributiInpsEccedenza = inpsEccedenza,
            redditoImponibile = redditoImponibile,
            impostaSostitutiva = impostaSostitutiva,
            totaleImposteEContributi = totaleTrattenute,
            nettoAnnuale = nettoAnnuale,
            nettoMensile = nettoMensile,
            percentualeAccantonamento = percentualeAccantonamento,
            thresholdStatus = thresholdStatus,
            thresholdProgress = progress,
            isStartup5Percent = input.isStartup5Percent,
            cassaPrevidenziale = input.cassaPrevidenziale
        )
    }

    fun calculateReverseInvoice(
        nettoDesiderato: BigDecimal,
        input: ForfettarioInput
    ): ReverseInvoiceResult {
        val cleanNetto = nettoDesiderato.max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP)
        if (cleanNetto == BigDecimal.ZERO) {
            return ReverseInvoiceResult(
                nettoDesiderato = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP),
                lordoDaFatturare = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP),
                quotaInps = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP),
                quotaImposta = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP),
                totaleAccantonamento = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP),
                percentualeAccantonamento = BigDecimal.ZERO.setScale(1, RoundingMode.HALF_UP),
                hasMarcaDaBollo = false,
                marcaDaBollo = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP),
                totaleDocumento = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
            )
        }

        val coeff = input.atecoCategory.coefficientDecimal
        val impostaRate = if (input.isStartup5Percent) ALIQUOTA_IMPOSTA_STARTUP else ALIQUOTA_IMPOSTA_ORDINARIA

        val (inpsShareOfGross, impostaShareOfGross) = when (input.cassaPrevidenziale) {
            CassaPrevidenziale.GESTIONE_SEPARATA -> {
                val gsRate = if (input.riduzioneContributiva) ALIQUOTA_GS_RIDOTTA else ALIQUOTA_GS_ORDINARIA
                val inpsRatio = coeff.multiply(gsRate, CALC_CONTEXT)
                val impostaRatio = coeff.multiply(BigDecimal.ONE.subtract(gsRate, CALC_CONTEXT), CALC_CONTEXT)
                    .multiply(impostaRate, CALC_CONTEXT)
                inpsRatio to impostaRatio
            }
            CassaPrevidenziale.ARTIGIANI, CassaPrevidenziale.COMMERCIANTI -> {
                val annualResult = calculate(input)
                if (annualResult.fatturatoAnnuo > BigDecimal.ZERO && annualResult.nettoAnnuale > BigDecimal.ZERO) {
                    val inpsRatio = annualResult.contributiInps
                        .divide(annualResult.fatturatoAnnuo, CALC_CONTEXT)
                        .min(BigDecimal("0.60"))
                    val impostaRatio = annualResult.impostaSostitutiva
                        .divide(annualResult.fatturatoAnnuo, CALC_CONTEXT)
                        .min(BigDecimal("0.20"))
                    inpsRatio to impostaRatio
                } else {
                    val baseInps = if (input.cassaPrevidenziale == CassaPrevidenziale.ARTIGIANI) {
                        ALIQUOTA_ECCEDENZA_ARTIGIANI
                    } else {
                        ALIQUOTA_ECCEDENZA_COMMERCIANTI
                    }
                    val effectiveInps = if (input.riduzioneContributiva) {
                        baseInps.multiply(SCONTO_ARTIGIANI_COMMERCIANTI, CALC_CONTEXT)
                    } else {
                        baseInps
                    }
                    val inpsRatio = coeff.multiply(effectiveInps, CALC_CONTEXT)
                    val impostaRatio = coeff.multiply(BigDecimal.ONE.subtract(effectiveInps, CALC_CONTEXT), CALC_CONTEXT)
                        .multiply(impostaRate, CALC_CONTEXT)
                    inpsRatio to impostaRatio
                }
            }
        }

        val totalTaxRatio = inpsShareOfGross.add(impostaShareOfGross, CALC_CONTEXT)
        val retentionRatio = BigDecimal.ONE.subtract(totalTaxRatio, CALC_CONTEXT)
            .max(BigDecimal("0.10"))

        val lordoDaFatturare = cleanNetto.divide(retentionRatio, 2, RoundingMode.HALF_UP)
        val totaleAccantonamento = lordoDaFatturare.subtract(cleanNetto).setScale(2, RoundingMode.HALF_UP)

        val quotaInps = if (totalTaxRatio > BigDecimal.ZERO) {
            totaleAccantonamento.multiply(inpsShareOfGross, CALC_CONTEXT)
                .divide(totalTaxRatio, 2, RoundingMode.HALF_UP)
        } else {
            BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
        }
        val quotaImposta = totaleAccantonamento.subtract(quotaInps).setScale(2, RoundingMode.HALF_UP)

        val percentualeAccantonamento = if (lordoDaFatturare > BigDecimal.ZERO) {
            totaleAccantonamento.multiply(HUNDRED)
                .divide(lordoDaFatturare, 1, RoundingMode.HALF_UP)
        } else {
            BigDecimal.ZERO.setScale(1, RoundingMode.HALF_UP)
        }

        val hasMarcaDaBollo = lordoDaFatturare > SOGLIA_BOLLO
        val marcaDaBollo = if (hasMarcaDaBollo) IMPORTO_BOLLO else BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
        val totaleDocumento = lordoDaFatturare.add(marcaDaBollo).setScale(2, RoundingMode.HALF_UP)

        return ReverseInvoiceResult(
            nettoDesiderato = cleanNetto,
            lordoDaFatturare = lordoDaFatturare,
            quotaInps = quotaInps,
            quotaImposta = quotaImposta,
            totaleAccantonamento = totaleAccantonamento,
            percentualeAccantonamento = percentualeAccantonamento,
            hasMarcaDaBollo = hasMarcaDaBollo,
            marcaDaBollo = marcaDaBollo,
            totaleDocumento = totaleDocumento
        )
    }

    fun calculateScadenzeF24(
        result: ForfettarioResult,
        isPrimoAnno: Boolean
    ): ScadenzeF24Result {
        val vociGiugno = mutableListOf<F24LineItem>()
        val vociNovembre = mutableListOf<F24LineItem>()

        if (!isPrimoAnno) {
            // Imposta sostitutiva acconti (50% / 50% if >= 257.52, or 100% Nov if 51.65..257.51)
            val imposta = result.impostaSostitutiva
            if (imposta >= SOGLIA_ACCONTO_UNICO) {
                val primoAcconto = imposta.multiply(BigDecimal("0.50")).setScale(2, RoundingMode.HALF_UP)
                val secondoAcconto = imposta.subtract(primoAcconto).setScale(2, RoundingMode.HALF_UP)
                vociGiugno += F24LineItem(F24LineType.IMPOSTA_PRIMO_ACCONTO, primoAcconto)
                vociNovembre += F24LineItem(F24LineType.IMPOSTA_SECONDO_ACCONTO, secondoAcconto)
            } else if (imposta >= SOGLIA_ACCONTO_MINIMO) {
                vociNovembre += F24LineItem(F24LineType.IMPOSTA_SECONDO_ACCONTO, imposta)
            }

            // INPS Gestione Separata vs Artigiani/Commercianti eccedenza
            when (result.cassaPrevidenziale) {
                CassaPrevidenziale.GESTIONE_SEPARATA -> {
                    val inps = result.contributiInps
                    if (inps > BigDecimal.ZERO) {
                        val saldo20 = inps.multiply(BigDecimal("0.20")).setScale(2, RoundingMode.HALF_UP)
                        val primo40 = inps.multiply(BigDecimal("0.40")).setScale(2, RoundingMode.HALF_UP)
                        val secondo40 = inps.subtract(saldo20).subtract(primo40).setScale(2, RoundingMode.HALF_UP)
                        vociGiugno += F24LineItem(F24LineType.INPS_GS_SALDO, saldo20)
                        vociGiugno += F24LineItem(F24LineType.INPS_GS_PRIMO_ACCONTO, primo40)
                        vociNovembre += F24LineItem(F24LineType.INPS_GS_SECONDO_ACCONTO, secondo40)
                    }
                }
                CassaPrevidenziale.ARTIGIANI, CassaPrevidenziale.COMMERCIANTI -> {
                    val eccedenza = result.contributiInpsEccedenza
                    if (eccedenza > BigDecimal.ZERO) {
                        val primo50 = eccedenza.multiply(BigDecimal("0.50")).setScale(2, RoundingMode.HALF_UP)
                        val secondo50 = eccedenza.subtract(primo50).setScale(2, RoundingMode.HALF_UP)
                        vociGiugno += F24LineItem(F24LineType.INPS_ECCEDENZA_PRIMO_ACCONTO, primo50)
                        vociNovembre += F24LineItem(F24LineType.INPS_ECCEDENZA_SECONDO_ACCONTO, secondo50)
                    }
                }
            }
        }

        val rateFisse = if (result.cassaPrevidenziale == CassaPrevidenziale.ARTIGIANI ||
            result.cassaPrevidenziale == CassaPrevidenziale.COMMERCIANTI
        ) {
            val fisso = result.contributiInpsFissi
            val q1 = fisso.divide(BigDecimal("4"), 2, RoundingMode.HALF_UP)
            val q4 = fisso.subtract(q1.multiply(BigDecimal("3"))).setScale(2, RoundingMode.HALF_UP)
            listOf(q1, q1, q1, q4)
        } else {
            emptyList()
        }

        val totaleGiugno = vociGiugno.fold(BigDecimal.ZERO) { acc, item -> acc.add(item.amount) }
            .setScale(2, RoundingMode.HALF_UP)
        val totaleNovembre = vociNovembre.fold(BigDecimal.ZERO) { acc, item -> acc.add(item.amount) }
            .setScale(2, RoundingMode.HALF_UP)
        val totaleRateFisse = rateFisse.fold(BigDecimal.ZERO) { acc, item -> acc.add(item) }
            .setScale(2, RoundingMode.HALF_UP)

        val totaleAnnuo = totaleGiugno.add(totaleNovembre).add(totaleRateFisse)
            .setScale(2, RoundingMode.HALF_UP)

        return ScadenzeF24Result(
            isPrimoAnno = isPrimoAnno,
            cassaPrevidenziale = result.cassaPrevidenziale,
            totale30Giugno = totaleGiugno,
            voci30Giugno = vociGiugno,
            totale30Novembre = totaleNovembre,
            voci30Novembre = vociNovembre,
            rateFisseTrimestrali = rateFisse,
            totaleAnnuoF24 = totaleAnnuo
        )
    }
}
