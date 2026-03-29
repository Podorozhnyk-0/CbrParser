package ru.podorozhnyk.cbr.impl;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;
import ru.podorozhnyk.cbr.api.exceptions.CbrDownloadException;
import ru.podorozhnyk.cbr.api.exceptions.CbrParseException;
import ru.podorozhnyk.cbr.api.model.CbrCurrency;
import ru.podorozhnyk.cbr.api.CbrParser;
import ru.podorozhnyk.cbr.api.model.DynamicRecord;
import ru.podorozhnyk.cbr.api.exceptions.CbrException;
import ru.podorozhnyk.cbr.api.model.RawCurrencyRate;
import ru.podorozhnyk.cbr.utils.CbrDownloader;
import ru.podorozhnyk.cbr.utils.CbrUtils;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class CbrOnlineParser implements CbrParser {
    private final DocumentBuilder db;
    private final CbrDownloader downloader;

    public CbrOnlineParser() {
        downloader = CbrDownloader.newInstance();
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newDefaultInstance();
        dbf.setIgnoringElementContentWhitespace(true);
        try {
            db = dbf.newDocumentBuilder();
        } catch (ParserConfigurationException e) {
            throw new AssertionError(e);
        }
    }

    @Override
    public Map<String, RawCurrencyRate> parseCurrencyRates(LocalDate queryDate)
            throws CbrDownloadException, CbrParseException {
        CbrUtils.requireValidDate(queryDate);
        Map<String, RawCurrencyRate> parsedRates = new HashMap<>();
        File temp;
        try {
            temp = downloader.downloadDailyXml(queryDate);
        } catch (IOException | InterruptedException e) {
            throw new CbrDownloadException("Couldn't download data from CBR.", e);
        }


        Document document;
        try {
            document = db.parse(temp);
        } catch (SAXException | IOException e) {
            throw new CbrParseException("Couldn't parse XML data.", e);
        }
        NodeList currencies = document.getElementsByTagName("Valute");
        for (int i = 0; i < currencies.getLength(); ++i) {
            Element element = (Element) currencies.item(i);
            String id = element.getAttribute("ID");
            int nominal = Integer.parseInt(element.getElementsByTagName("Nominal").item(0).getTextContent());
            double rate = Double.parseDouble(element.getElementsByTagName("Value").item(0)
                    .getTextContent().replace(',', '.'));

            RawCurrencyRate cbrRate = new RawCurrencyRate(nominal, rate);
            parsedRates.put(id, cbrRate);
        }
        return parsedRates;
    }

    @Override
    public List<CbrCurrency> parseCurrencies()
            throws CbrDownloadException, CbrParseException {
        List<CbrCurrency> currencies = new ArrayList<>();
        File temp;
        try {
            temp = downloader.downloadFullXml();
        } catch (IOException | InterruptedException e) {
            throw new CbrDownloadException("Couldn't download data from CBR.", e);
        }
        Document document;
        try {
            document = db.parse(temp);
        } catch (SAXException | IOException e) {
            throw new CbrParseException("Couldn't parse XML data.", e);
        }
        NodeList item = document.getElementsByTagName("Item");
        for (int i = 0; i < item.getLength(); ++i) {
            Element element = (Element)item.item(i);
            String id = element.getAttribute("ID");
            String name = element.getElementsByTagName("Name").item(0).getTextContent();
            String engName = element.getElementsByTagName("EngName").item(0).getTextContent();
            String charCode = element.getElementsByTagName("ISO_Char_Code").item(0).getTextContent();

            String nC = element.getElementsByTagName("ISO_Num_Code").item(0).getTextContent();
            int numCode = nC.isBlank()? 0 : Integer.parseInt(element.getElementsByTagName("ISO_Num_Code").item(0).getTextContent());

            CbrCurrency currency = new CbrCurrency(id, name, engName, charCode, numCode);
            currencies.add(currency);
        }
        return currencies;
    }

    @Override
    public List<DynamicRecord> parseCurrencyDynamicsById(String id, LocalDate date1, LocalDate date2)
            throws CbrDownloadException, CbrParseException {
        CbrUtils.requireValidDate(date1);
        CbrUtils.requireValidDate(date2);
        if (!date2.isAfter(date1)) throw new IllegalArgumentException("date2 must be after date1");

        File temp;
        try {
            temp = downloader.downloadDynamicXml(date1, date2, id);
        } catch (IOException | InterruptedException e) {
            throw new CbrDownloadException("Couldn't download currency dynamics", e);
        }

        List<DynamicRecord> dynamics = new ArrayList<>();
        Document document;
        try {
            document = db.parse(temp);
        } catch (SAXException | IOException e) {
            throw new CbrParseException("Couldn't parse XML data.", e);
        }
        NodeList entries = document.getElementsByTagName("Record");
        for (int i = 0; i < entries.getLength(); ++i) {
            Element element = (Element) entries.item(i);

            LocalDate date = LocalDate.parse(element.getAttribute("Date"),
                    DateTimeFormatter.ofPattern("dd.MM.yyyy"));
            double rate = Double.parseDouble(element.getElementsByTagName("Value").item(0)
                    .getTextContent().replace(',', '.'));

            DynamicRecord dynamicRecord = new DynamicRecord(id, date, rate);
            dynamics.add(dynamicRecord);
        }

        return List.copyOf(dynamics);
    }
}
