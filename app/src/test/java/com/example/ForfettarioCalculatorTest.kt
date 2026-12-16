package com.example

import com.example.domain.AtecoCatalog
import com.example.domain.CassaPrevidenziale
import com.example.domain.ForfettarioCalculator
import com.example.domain.ForfettarioInput
import com.example.domain.ItalianCurrencyFormatter
import com.example.domain.ThresholdStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class ForfettarioCalculatorTest {

    private val calculator = ForfettarioCalculator()

    @Test
    fun `gestione separata 78 percent ordinary 15 percent calculates exact net`() {
        val input = ForfettarioInput(
            fatturatoAnnuo = BigDecimal("50000.00"),
            atecoCategory = AtecoCatalog.defaultCategory, // 78%
            isStartup5Percent = false,
            cassaPrevidenziale = CassaPrevidenziale.GESTIONE_SEPARATA,
            riduzioneContributiva = false
        )

        val result = calculator.calculate(input)

        // redditoLordo = 50000 * 0.78 = 39000.00
        assertEquals(BigDecimal("39000.00"), result.redditoLordo)
        // inps = 39000 * 0.2607 = 10167.30
        assertEquals(BigDecimal("10167.30"), result.contributiInps)
        // imponibile = 39000 - 10167.30 = 28832.70
        assertEquals(BigDecimal("28832.70"), result.redditoImponibile)
        // imposta = 28832.70 * 0.15 = 4324.905 -> 4324.91
        assertEquals(BigDecimal("4324.91"), result.impostaSostitutiva)
        // netto = 50000 - 10167.30 - 4324.91 = 35507.79
        assertEquals(BigDecimal("35507.79"), result.nettoAnnuale)
        assertEquals(ThresholdStatus.SICURO, result.thresholdStatus)
    }

    @Test
    fun `gestione separata with reduction applies 24 percent and startup 5 percent`() {
        val input = ForfettarioInput(
            fatturatoAnnuo = BigDecimal("40000.00"),
            atecoCategory = AtecoCatalog.defaultCategory, // 78%
            isStartup5Percent = true,
            cassaPrevidenziale = CassaPrevidenziale.GESTIONE_SEPARATA,
            riduzioneContributiva = true
        )

        val result = calculator.calculate(input)

        // redditoLordo = 31200.00
        assertEquals(BigDecimal("31200.00"), result.redditoLordo)
        // inps = 31200 * 0.24 = 7488.00
        assertEquals(BigDecimal("7488.00"), result.contributiInps)
        // imponibile = 23712.00
        assertEquals(BigDecimal("23712.00"), result.redditoImponibile)
        // imposta = 23712 * 0.05 = 1185.60
        assertEquals(BigDecimal("1185.60"), result.impostaSostitutiva)
    }

    @Test
    fun `artigiani calculates minimal plus excess and 35 percent discount`() {
        val commCategory = AtecoCatalog.categories.first { it.coefficientPercent == 67 }
        val input = ForfettarioInput(
            fatturatoAnnuo = BigDecimal("40000.00"),
            atecoCategory = commCategory, // 67% -> 26800.00
            isStartup5Percent = false,
            cassaPrevidenziale = CassaPrevidenziale.ARTIGIANI,
            riduzioneContributiva = true
        )

        val result = calculator.calculate(input)

        // redditoLordo = 26800.00; excess = 26800 - 18808 = 7992.00
        // raw = 4521.36 + (7992 * 0.24 = 1918.08) = 6439.44
        // discounted = 6439.44 * 0.65 = 4185.636 -> 4185.64
        assertEquals(BigDecimal("26800.00"), result.redditoLordo)
        assertEquals(BigDecimal("4185.64"), result.contributiInps)
    }

    @Test
    fun `commercianti under minimal clamps reddito imponibile at zero if needed`() {
        val commerce40 = AtecoCatalog.categories.first { it.coefficientPercent == 40 }
        val input = ForfettarioInput(
            fatturatoAnnuo = BigDecimal("10000.00"),
            atecoCategory = commerce40, // 4000.00 < 4611.64
            isStartup5Percent = false,
            cassaPrevidenziale = CassaPrevidenziale.COMMERCIANTI,
            riduzioneContributiva = false
        )

        val result = calculator.calculate(input)

        assertEquals(BigDecimal("4611.64"), result.contributiInps)
        assertEquals(BigDecimal("0.00"), result.redditoImponibile)
        assertEquals(BigDecimal("0.00"), result.impostaSostitutiva)
    }

    @Test
    fun `threshold status flags 75k attention and over 85k warning`() {
        val at75k = calculator.calculate(ForfettarioInput(fatturatoAnnuo = BigDecimal("75000.00")))
        assertEquals(ThresholdStatus.ATTENZIONE, at75k.thresholdStatus)

        val at86k = calculator.calculate(ForfettarioInput(fatturatoAnnuo = BigDecimal("86000.00")))
        assertEquals(ThresholdStatus.SUPERATA_85K, at86k.thresholdStatus)
    }

    @Test
    fun `reverse invoice detects marca da bollo above 77_47 and exempts below`() {
        val high = calculator.calculateReverseInvoice(BigDecimal("1000.00"), ForfettarioInput())
        assertTrue(high.hasMarcaDaBollo)
        assertEquals(BigDecimal("2.00"), high.marcaDaBollo)
        assertEquals(high.lordoDaFatturare.add(BigDecimal("2.00")), high.totaleDocumento)
        assertEquals(
            high.nettoDesiderato,
            high.lordoDaFatturare.subtract(high.quotaInps).subtract(high.quotaImposta)
        )

        val low = calculator.calculateReverseInvoice(BigDecimal("40.00"), ForfettarioInput())
        assertFalse(low.hasMarcaDaBollo)
        assertEquals(BigDecimal("0.00"), low.marcaDaBollo)
    }

    @Test
    fun `scadenze f24 handles primo anno vs anno regime and quarterly artigiani rates`() {
        val artigianiInput = ForfettarioInput(
            fatturatoAnnuo = BigDecimal("45000.00"),
            cassaPrevidenziale = CassaPrevidenziale.ARTIGIANI
        )
        val sim = calculator.calculate(artigianiInput)

        val primoAnno = calculator.calculateScadenzeF24(sim, isPrimoAnno = true)
        assertEquals(BigDecimal("0.00"), primoAnno.totale30Giugno)
        assertEquals(BigDecimal("0.00"), primoAnno.totale30Novembre)
        assertEquals(4, primoAnno.rateFisseTrimestrali.size)

        val regime = calculator.calculateScadenzeF24(sim, isPrimoAnno = false)
        assertTrue(regime.totale30Giugno > BigDecimal.ZERO)
        assertTrue(regime.totale30Novembre > BigDecimal.ZERO)
        assertEquals(4, regime.rateFisseTrimestrali.size)
    }

    @Test
    fun `italian currency formatter uses dots and commas properly`() {
        assertEquals("1.250,50 €", ItalianCurrencyFormatter.formatEuro(BigDecimal("1250.50")))
        assertEquals("85.000 €", ItalianCurrencyFormatter.formatWholeEuro(BigDecimal("85000.00")))
    }
}
