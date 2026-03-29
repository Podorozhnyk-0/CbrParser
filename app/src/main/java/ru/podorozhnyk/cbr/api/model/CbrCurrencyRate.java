package ru.podorozhnyk.cbr.api.model;

import java.time.LocalDate;

public record CbrCurrencyRate(LocalDate date, CbrCurrency currency, int nominal, double rate) {
    public double toRuble() {
        return rate() / nominal();
    }

    public double rubleToThis() {
        return nominal() / rate();
    }

    public double toCurrency(CbrCurrencyRate other) {
        double thisRate = toRuble();
        double thatRate = other.toRuble();
        return thisRate / thatRate;
    }

    public double currencyToThis(CbrCurrencyRate other) {
        double thisRate = toRuble();
        double thatRate = other.toRuble();
        return thatRate / thisRate;
    }

    @Override
    public String toString() {
        return String.format(
                """
                For date: %s
                %s (%s) rate is %f with nominal %d
                """, date, currency.name(), currency.charCode(), rate, nominal);
    }
}
