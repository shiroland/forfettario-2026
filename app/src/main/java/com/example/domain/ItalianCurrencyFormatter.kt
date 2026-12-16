package com.example.domain

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object ItalianCurrencyFormatter {
    private val italianSymbols = DecimalFormatSymbols(Locale.ITALY).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }

    private val currencyFormat = DecimalFormat("#,##0.00", italianSymbols)
    private val wholeEuroFormat = DecimalFormat("#,##0", italianSymbols)
    private val percentFormat = DecimalFormat("0.0", italianSymbols)

    fun formatEuro(amount: BigDecimal): String {
        val scaled = amount.setScale(2, RoundingMode.HALF_UP)
        return "${currencyFormat.format(scaled)} €"
    }

    fun formatWholeEuro(amount: BigDecimal): String {
        val scaled = amount.setScale(0, RoundingMode.HALF_UP)
        return "${wholeEuroFormat.format(scaled)} €"
    }

    fun formatPercent(percent: BigDecimal): String {
        val scaled = percent.setScale(1, RoundingMode.HALF_UP)
        return percentFormat.format(scaled)
    }
}
