package com.example.analisedevendasapp;

import java.text.NumberFormat;
import java.util.Locale;

/** Formatação de valores em real (pt-BR) usada em todo o app. */
public final class Moeda {

    public static final Locale LOCALE_BR = new Locale("pt", "BR");

    private Moeda() {
    }

    /** Ex.: 1234.5 -> "R$ 1.234,50" */
    public static String formatar(double valor) {
        return NumberFormat.getCurrencyInstance(LOCALE_BR).format(valor);
    }

    /** Ex.: 12.345 -> "12,3%" */
    public static String formatarPercentual(double valor) {
        return String.format(LOCALE_BR, "%.1f%%", valor);
    }
}
