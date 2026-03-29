package ru.podorozhnyk.cbr.api;

import ru.podorozhnyk.cbr.api.exceptions.CbrDownloadException;
import ru.podorozhnyk.cbr.api.exceptions.CbrException;
import ru.podorozhnyk.cbr.api.model.CbrCurrency;
import ru.podorozhnyk.cbr.api.model.DynamicRecord;
import ru.podorozhnyk.cbr.api.model.RawCurrencyRate;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface CbrParser {

    Map<String, RawCurrencyRate> parseCurrencyRates(LocalDate queryDate) throws CbrException;
    List<CbrCurrency> parseCurrencies() throws CbrException;
    List<DynamicRecord> parseCurrencyDynamicsById(String id, LocalDate date1, LocalDate date2) throws CbrException;
}
