package ru.podorozhnyk.cbr.api;

import ru.podorozhnyk.cbr.api.model.CbrCurrency;
import ru.podorozhnyk.cbr.api.model.CbrCurrencyRate;
import ru.podorozhnyk.cbr.api.model.DynamicRecord;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public interface CbrSaver {
    void saveCurrenciesList(List<CbrCurrency> list) throws IOException;
    void saveCurrencyDynamics(CbrCurrency currency, List<DynamicRecord> records) throws IOException;
    void saveCurrencyRates(LocalDate date, List<CbrCurrencyRate> rates) throws IOException;
}
