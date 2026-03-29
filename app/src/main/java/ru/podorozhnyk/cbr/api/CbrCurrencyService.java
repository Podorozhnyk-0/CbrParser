package ru.podorozhnyk.cbr.api;

import ru.podorozhnyk.cbr.api.exceptions.CbrException;
import ru.podorozhnyk.cbr.api.model.*;
import ru.podorozhnyk.cbr.utils.CbrUtils;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.util.*;

public final class CbrCurrencyService {
    private final CbrCurrenciesRepository list;
    private final CbrParser parser;
    private final CbrSaver saver;

    private LocalDate lastParsedDate;
    private final Map<String, RawCurrencyRate> lastParsedCurrencyRates;

    public CbrCurrencyService(CbrParser parser, CbrSaver saver) throws CbrException {
        this.parser = parser;
        this.saver = saver;
        list = new CbrCurrenciesRepository(this.parser);
        lastParsedCurrencyRates = new HashMap<>();
        lastParsedDate = null;

        try {
            list.load();
        } catch (CbrException e) {
            throw new CbrException("Couldn't load currency list: " + e.getMessage(), e);
        }
    }

    public CbrCurrencyService(CbrParser parser) throws CbrException {
        this(parser, null);
    }

    public Optional<CbrCurrency> getCurrency(String searchBy) {
        try {
            int numericId = Integer.parseInt(searchBy);
            return getCurrency(numericId);
        } catch (NumberFormatException e) {
            return list.byId(searchBy)
                    .or(() -> list.byCharCode(searchBy))
                    .or(() -> list.byName(searchBy));
        }
    }

    public Optional<CbrCurrency> getCurrency(int searchBy) {
        return list.byNumCode(searchBy);
    }

    public List<CbrCurrency> getAllCurrencies() {
        return list.getAllCurrencies();
    }

    public CbrCurrencyRate getRate(String searchBy, LocalDate queryDate) {
        CbrUtils.requireValidDate(queryDate);
        prepareCurrencyRates(queryDate);

        CbrCurrency currency = getCurrency(searchBy).orElseThrow();
        RawCurrencyRate rawData = lastParsedCurrencyRates.get(currency.id());
        if (rawData == null) {
            throw new NoSuchElementException("Currency with id = " + currency.id() + " not found in rates for date = " + queryDate);
        }
        return new CbrCurrencyRate(queryDate, currency, rawData.nominal(), rawData.rate());
    }

    public CbrCurrencyRate getRate(int searchBy, LocalDate queryDate) {
        CbrUtils.requireValidDate(queryDate);
        CbrCurrency currency = getCurrency(searchBy).orElseThrow();
        return getRate(currency.id(), queryDate);
    }

    public Map<CbrCurrency, List<DynamicRecord>> getCurrencyDynamics(String searchBy, LocalDate date1, LocalDate date2)  {
        if (!date2.isAfter(date1)) throw new IllegalArgumentException("date2 must be after date1");
        CbrCurrency currency = getCurrency(searchBy).orElseThrow();

        List<DynamicRecord> dynamicRecords;
        try {
            dynamicRecords = parser.parseCurrencyDynamicsById(currency.id(), date1, date2);
        } catch (CbrException e) {
            throw new RuntimeException("Couldn't parse currency dynamics", e);
        }
        Map<CbrCurrency, List<DynamicRecord>> map = new HashMap<>();
        map.put(currency, dynamicRecords);
        return Map.copyOf(map);
    }

    public Map<CbrCurrency, List<DynamicRecord>> getCurrencyDynamics(int searchBy, LocalDate date1, LocalDate date2)  {
        if (!date2.isAfter(date1)) throw new IllegalArgumentException("date2 must be after date1");
        CbrCurrency currency = getCurrency(searchBy).orElseThrow();
        return getCurrencyDynamics(currency.id(), date1, date2);
    }

    public List<CbrCurrencyRate> getCurrencyRates(LocalDate date) {
        CbrUtils.requireValidDate(date);
        prepareCurrencyRates(date);
        List<CbrCurrencyRate> rates = new ArrayList<>();
        for (Map.Entry<String, RawCurrencyRate> rateEntry : lastParsedCurrencyRates.entrySet()) {
            String id = rateEntry.getKey();
            CbrCurrencyRate rate = getRate(id, date);
            rates.add(rate);
        }
        return List.copyOf(rates);
    }

    public void saveCurrenciesList() {
        if (saver == null) throw new UnsupportedOperationException("Saving not supported.");
        try {
            saver.saveCurrenciesList(list.getAllCurrencies());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public void saveCurrencyRates(LocalDate date) {
        if (saver == null) throw new UnsupportedOperationException("Saving not supported.");
        try {
            saver.saveCurrencyRates(date, getCurrencyRates(date));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public void saveCurrencyDynamics(String searchBy, LocalDate date1, LocalDate date2) {
        saveDynamicsInternal(getCurrencyDynamics(searchBy, date1, date2), searchBy, date1, date2);
    }

    public void saveCurrencyDynamics(int searchBy, LocalDate date1, LocalDate date2) {
        saveDynamicsInternal(getCurrencyDynamics(searchBy, date1, date2), searchBy, date1, date2);
    }

    private void saveDynamicsInternal(Map<CbrCurrency, List<DynamicRecord>> currencyDynamics, Object searchBy, LocalDate date1, LocalDate date2) {
        if (saver == null) throw new UnsupportedOperationException("Saving not supported.");
        try {
            Map<CbrCurrency, List<DynamicRecord>> map = currencyDynamics;
            CbrCurrency currency = map.keySet().stream().findFirst().orElseThrow();
            saver.saveCurrencyDynamics(currency, map.get(currency));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private boolean shallParseCurrenciesRates(LocalDate queryDate) {
        if (lastParsedDate == null) return true;
        return !queryDate.isEqual(lastParsedDate);
    }

    private void prepareCurrencyRates(LocalDate queryDate) {
        if (shallParseCurrenciesRates(queryDate)) {
            lastParsedCurrencyRates.clear();
            try {
                lastParsedCurrencyRates.putAll((parser.parseCurrencyRates(queryDate)));
            } catch (CbrException e) {
                throw new RuntimeException("Couldn't parse currency rates!", e);
            }
            lastParsedDate = queryDate;
        }
    }
}
