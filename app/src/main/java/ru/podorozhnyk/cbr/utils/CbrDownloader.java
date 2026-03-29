package ru.podorozhnyk.cbr.utils;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.time.LocalDate;

public final class CbrDownloader {
    private final HttpClient client;
    private CbrDownloader() {
        client = HttpClient.newHttpClient();
    }

    public static CbrDownloader newInstance() {
        return new CbrDownloader();
    }

    private String downloadAsString(URI query) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder().uri(query).GET().build();
        HttpResponse<String> response;
        response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return changeEncodingToUtf8(response.body());
    }

    private File writeResult(String prefix, String result) throws IOException {
        File file = Files.createTempFile(prefix, null).toFile();
        file.deleteOnExit();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))){
            writer.write(result);
        }
        return file;
    }

    private String changeEncodingToUtf8(String rawStr) {
        String splitStr = rawStr.substring(rawStr.lastIndexOf('?') + 2);
        return "<?xml version=\"1.0\" encoding=\"utf-8\"?>" + splitStr;
    }

    public File downloadDailyXml(LocalDate queryDate) throws IOException, InterruptedException {
        CbrUtils.requireValidDate(queryDate);

        URI query = CbrUtils.createDailyQuery(queryDate);
        String result = downloadAsString(query);
        return writeResult("daily_" + queryDate, result);
    }

    public File downloadDynamicXml(LocalDate date1, LocalDate date2, String id) throws IOException, InterruptedException {
        CbrUtils.requireValidDate(date1);
        CbrUtils.requireValidDate(date2);

        URI query = CbrUtils.createDynamicQuery(date1, date2, id);
        String result = downloadAsString(query);
        return writeResult("dynamic_" + id + date1 + "_" + date2, result);
    }

    public File downloadFullXml() throws IOException, InterruptedException {
        URI query = CbrUtils.createFullQuery();
        String result = downloadAsString(query);
        return writeResult("full", result);
    }
}
