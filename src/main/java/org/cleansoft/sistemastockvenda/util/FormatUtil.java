package org.cleansoft.sistemastockvenda.util;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Classe utilitária para formatação de dados
 * Formata datas, valores monetários e outros dados
 *
 * @author Sistema de Gestão de Vendas
 */
public class FormatUtil {

    /** Formatador de moeda brasileira */
    private static final NumberFormat CURRENCY_FORMAT =
        NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    /** Formatador de data e hora */
    private static final DateTimeFormatter DATE_TIME_FORMAT =
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    /** Formatador de data simples */
    private static final DateTimeFormatter DATE_FORMAT =
        DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /**
     * Formata um valor double como moeda brasileira
     *
     * @param valor Valor a ser formatado
     * @return String formatada (ex: R$ 10,50)
     */
    public static String formatCurrency(double valor) {
        return CURRENCY_FORMAT.format(valor);
    }

    /**
     * Formata uma data e hora
     *
     * @param dateTime Data e hora a ser formatada
     * @return String formatada (ex: 25/11/2025 14:30:00)
     */
    public static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) return "";
        return dateTime.format(DATE_TIME_FORMAT);
    }

    /**
     * Formata apenas a data
     *
     * @param dateTime Data a ser formatada
     * @return String formatada (ex: 25/11/2025)
     */
    public static String formatDate(LocalDateTime dateTime) {
        if (dateTime == null) return "";
        return dateTime.format(DATE_FORMAT);
    }

    /**
     * Formata um número de telefone
     *
     * @param telefone Telefone a ser formatado
     * @return Telefone formatado
     */
    public static String formatTelefone(String telefone) {
        if (telefone == null || telefone.isEmpty()) return "";
        // Remove caracteres não numéricos
        String numeros = telefone.replaceAll("[^0-9]", "");

        // Formata conforme o tamanho
        if (numeros.length() == 11) {
            return String.format("(%s) %s-%s",
                numeros.substring(0, 2),
                numeros.substring(2, 7),
                numeros.substring(7));
        } else if (numeros.length() == 10) {
            return String.format("(%s) %s-%s",
                numeros.substring(0, 2),
                numeros.substring(2, 6),
                numeros.substring(6));
        }
        return telefone;
    }

    /**
     * Converte string de moeda para double
     *
     * @param valor String com valor monetário
     * @return Valor em double
     */
    public static double parseDouble(String valor) {
        if (valor == null || valor.isEmpty()) return 0.0;
        try {
            // Remove símbolos de moeda e espaços
            String cleanValue = valor.replaceAll("[^0-9,.-]", "");
            // Substitui vírgula por ponto
            cleanValue = cleanValue.replace(",", ".");
            return Double.parseDouble(cleanValue);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}

