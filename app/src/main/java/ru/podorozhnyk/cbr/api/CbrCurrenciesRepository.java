package ru.podorozhnyk.cbr.api;

import ru.podorozhnyk.cbr.api.model.CbrCurrency;
import ru.podorozhnyk.cbr.api.exceptions.CbrException;

import java.util.List;
import java.util.Optional;

public class CbrCurrenciesRepository {
    private List<CbrCurrency> currencies;
    private final CbrParser parser;

    public CbrCurrenciesRepository(CbrParser parser) {
        this.parser = parser;
    }

    public void load() throws CbrException {
        currencies = this.parser.parseCurrencies();
    }

    public Optional<CbrCurrency> byName(String name) {
        return currencies.stream().filter(x ->
                x.name().equals(name) || x.engName().equals(name)).findFirst();
    }

    public Optional<CbrCurrency> byId(String id) {
        return currencies.stream().filter(x ->
                x.id().equals(id)).findFirst();
    }

    public Optional<CbrCurrency> byNumCode(int code) {
        return currencies.stream().filter(x ->
                x.numCode() == code).findFirst();
    }

    public Optional<CbrCurrency> byCharCode(String code) {
        return currencies.stream().filter(x ->
                x.charCode().equals(code)).findFirst();
    }

    public List<CbrCurrency> getAllCurrencies() {
        return List.copyOf(currencies);
    }
}
