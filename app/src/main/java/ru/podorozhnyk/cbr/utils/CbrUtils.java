package ru.podorozhnyk.cbr.utils;

import ru.podorozhnyk.cbr.api.model.CbrCurrency;

import java.net.InetAddress;
import java.net.URI;
import java.net.URL;
import java.net.URLConnection;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public final class CbrUtils {
    private CbrUtils() {}

    public static LocalDate MIN_DATE = LocalDate.of(1992, 7, 1);
    public static final LocalDate MAX_DATE = LocalDate.now();

    public static final String DAILY_QUERY = "http://www.cbr.ru/scripts/XML_daily.asp?date_req=";
    public static final String DYNAMIC_QUERY = "http://www.cbr.ru/scripts/XML_dynamic.asp?date_req1=%s&date_req2=%s&VAL_NM_RQ=%s";
    public static final String FULL_QUERY = "https://www.cbr.ru/scripts/XML_valFull.asp";

    public static boolean isDateValid(LocalDate queryDate) {
        if(queryDate == null) throw new NullPointerException("Query date cannot be null");
        return (queryDate.isAfter(MIN_DATE) || queryDate.isEqual(MIN_DATE))
                && (queryDate.isBefore(MAX_DATE) || queryDate.isEqual(MAX_DATE));
    }

    public static void requireValidDate(LocalDate queryDate) {
        if (!isDateValid(queryDate)) throw new IllegalArgumentException("Query date is not valid date for CBR query");
    }

    public static URI createDailyQuery(LocalDate queryDate) {
        String dateFormat = queryDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        return URI.create(DAILY_QUERY + dateFormat);
    }

    public static URI createDynamicQuery(LocalDate date1, LocalDate date2, String id) {
        DateTimeFormatter pattern = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String date1Str = date1.format(pattern);
        String date2Str = date2.format(pattern);
        return URI.create(String.format(DYNAMIC_QUERY, date1Str, date2Str, id));
    }

    public static URI createFullQuery() {
        return URI.create(FULL_QUERY);
    }

    public static String getCurrencyRatesFileName(LocalDate queryDate) {
        return "R_" + queryDate + ".txt";
    }

    public static String getCurrencyDynamicsFileName(CbrCurrency currency, LocalDate date1, LocalDate date2) {
        return String.format("D_%s-%s_%s-%s.txt", currency.id(), currency.charCode(), date1, date2);
    }

    public static boolean isInternetConnected() {
        try {
            URL url = URI.create("https://google.com/").toURL();
            URLConnection connection = url.openConnection();
            connection.connect();

            return true;
        }
        catch (Exception e) {
            return false;
        }
    }
}
