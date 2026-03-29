package ru.podorozhnyk.cbr.app;


import ru.podorozhnyk.cbr.api.CbrCurrencyService;
import ru.podorozhnyk.cbr.api.CbrParser;
import ru.podorozhnyk.cbr.api.exceptions.CbrException;
import ru.podorozhnyk.cbr.impl.CbrFileSaver;
import ru.podorozhnyk.cbr.impl.CbrOfflineParser;
import ru.podorozhnyk.cbr.impl.CbrOnlineParser;
import ru.podorozhnyk.cbr.utils.CbrUtils;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collection;

public class Launcher {
    static void main(String[] args) throws CbrException {
        IO.println("[DEMO]");

        CbrParser parser;
        CbrFileSaver saver = null;
        Path rootPath = Path.of("cbr_data");

        boolean hasConnection = CbrUtils.isInternetConnected();
        if (hasConnection) {
            IO.println("Running in online mode");
            parser = new CbrOnlineParser();
            saver = new CbrFileSaver(rootPath);
        } else {
            IO.println("Running in offline mode");
            parser = new CbrOfflineParser(rootPath);
        }
        CbrCurrencyService service = new CbrCurrencyService(parser, saver);

        IO.println("All currencies:");
        service.getAllCurrencies().forEach(IO::println);
        endBlock();

        LocalDate date = LocalDate.now().minusDays(15);
        IO.println("Currency rates for " + date);
        service.getCurrencyRates(date).forEach(IO::println);
        endBlock();

        IO.println("Currency dynamics for EUR from " + date + " to " + LocalDate.now());
        service.getCurrencyDynamics("EUR", date, LocalDate.now()).values().stream()
                .flatMap(Collection::stream).forEach(IO::println);

        endBlock();
        IO.println("If you're parsing from the same date, Cbr Service uses cached currency rates.");
        endBlock();


        if (hasConnection) {
            IO.println("In online mode you can save currency dynamics, currency list and currency rates");
            service.saveCurrenciesList();
            service.saveCurrencyRates(date);
            service.saveCurrencyDynamics("EUR", date, LocalDate.now());
        } else {
            IO.println("In offline mode you can only get previously saved rates. You can't save rates in offline mode");
            service.getCurrencyRates(date).forEach(IO::println);
        }

    }

    static void endBlock() {
        IO.println("-".repeat(50));
    }
}
