package ru.podorozhnyk.cbr.impl;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import ru.podorozhnyk.cbr.api.CbrSaver;
import ru.podorozhnyk.cbr.api.gson.adapter.GsonLocalDateAdapter;
import ru.podorozhnyk.cbr.api.model.CbrCurrency;
import ru.podorozhnyk.cbr.api.model.CbrCurrencyRate;
import ru.podorozhnyk.cbr.api.model.DynamicRecord;
import ru.podorozhnyk.cbr.utils.CbrUtils;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class CbrFileSaver implements CbrSaver {
    private final Path rootPath;
    private final Gson gson;

    public CbrFileSaver(Path rootPath) {
        this.rootPath = rootPath;
        if (Files.notExists(rootPath)) {
            try {
                createDirectory(rootPath);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        gson = new GsonBuilder().registerTypeAdapter(LocalDate.class, new GsonLocalDateAdapter()).create();
    }

    @Override
    public void saveCurrenciesList(List<CbrCurrency> list) throws IOException {
        File file = rootPath.resolve("currencyList").toFile();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            for (CbrCurrency currency : list) {
                String jsonStr = gson.toJson(currency);
                writer.write(jsonStr + "\n");
            }
        }
    }

    @Override
    public void saveCurrencyDynamics(CbrCurrency currency, List<DynamicRecord> records) {
        LocalDate firstDate = records.getFirst().date();
        LocalDate lastDate = records.getLast().date();

        String first = firstDate.toString().replace('-', '.');
        String last = lastDate.toString().replace('-', '.');
        String fileName = CbrUtils.getCurrencyDynamicsFileName(currency, firstDate, lastDate);
        try {
            Path dynamicsDir = createDirectory(rootPath.resolve("currencyDynamics/"));
            File file = dynamicsDir.resolve(fileName).toFile();

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {

                writer.write(String.format(
                        """
                        #Currency: %s (%s)
                        #Range: %s-%s
                        """, currency.id(), currency.charCode(),
                                    first, last));

                for (DynamicRecord record : records) {
                    String jsonStr = gson.toJson(record);
                    writer.write(jsonStr + "\n");
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void saveCurrencyRates(LocalDate date, List<CbrCurrencyRate> rates) {

        try {
            Path ratesDir = createDirectory(rootPath.resolve("currencyRates/"));
            File file = ratesDir.resolve(CbrUtils.getCurrencyRatesFileName(date)).toFile();

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                for (CbrCurrencyRate currency : rates) {
                    String jsonStr = gson.toJson(currency);
                    writer.write(jsonStr + "\n");
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    private Path createDirectory(Path path) throws IOException {
        if (Files.notExists(path))
            return Files.createDirectory(path);
        return path;
    }
}
