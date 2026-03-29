package ru.podorozhnyk.cbr.impl;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import ru.podorozhnyk.cbr.api.CbrParser;
import ru.podorozhnyk.cbr.api.exceptions.CbrDownloadException;
import ru.podorozhnyk.cbr.api.exceptions.CbrException;
import ru.podorozhnyk.cbr.api.gson.adapter.GsonLocalDateAdapter;
import ru.podorozhnyk.cbr.api.model.CbrCurrency;
import ru.podorozhnyk.cbr.api.model.CbrCurrencyRate;
import ru.podorozhnyk.cbr.api.model.DynamicRecord;
import ru.podorozhnyk.cbr.api.model.RawCurrencyRate;
import ru.podorozhnyk.cbr.utils.CbrUtils;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class CbrOfflineParser implements CbrParser {
    private final Path rootPath;
    private final Gson gson;

    public CbrOfflineParser(Path rootPath) {
        this.rootPath = rootPath;
        gson = new GsonBuilder().registerTypeAdapter(LocalDate.class, new GsonLocalDateAdapter()).create();
    }

    @Override
    public Map<String, RawCurrencyRate> parseCurrencyRates(LocalDate queryDate) throws CbrException {
        Path ratesPath = rootPath.resolve("currencyRates");
        if (Files.notExists(ratesPath)) throw new CbrDownloadException(ratesPath + " not found");

        File file = ratesPath.resolve(CbrUtils.getCurrencyRatesFileName(queryDate)).toFile();
        Map<String, RawCurrencyRate> rateMap = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            List<String> lines = reader.readAllLines();
            lines.forEach(line -> {
                CbrCurrencyRate rate = gson.fromJson(line, CbrCurrencyRate.class);
                RawCurrencyRate rawRate = new RawCurrencyRate(rate.nominal(), rate.rate());
                rateMap.put(rate.currency().id(), rawRate);
            });
        } catch (IOException e) {
            throw new CbrDownloadException(e);
        }
        return Map.copyOf(rateMap);
    }

    @Override
    public List<CbrCurrency> parseCurrencies() throws CbrException {
        Path currencyPath = rootPath.resolve("currencyList");
        if (Files.notExists(currencyPath)) throw new CbrDownloadException(currencyPath + " not found");

        List<CbrCurrency> list = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(currencyPath.toFile()))) {
            List<String> lines = reader.readAllLines();
            lines.forEach(line -> {
                CbrCurrency currency = gson.fromJson(line, CbrCurrency.class);
                list.add(currency);
            });

        } catch (IOException e) {
            throw new CbrDownloadException(e);
        }
        return List.copyOf(list);
    }

    @Override
    public List<DynamicRecord> parseCurrencyDynamicsById(String id, LocalDate date1, LocalDate date2) throws CbrException {
        return List.of();
    }
}
