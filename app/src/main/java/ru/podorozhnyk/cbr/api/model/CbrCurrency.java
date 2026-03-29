package ru.podorozhnyk.cbr.api.model;

public record CbrCurrency(String id, String name, String engName, String charCode, int numCode) {
    @Override
    public String toString() {
        return String.format("""
                ID: %s, Name: %s, EngName: %s
                NumCode: %d, CharCode: %s
                """, id, name, engName, numCode, charCode);
    }
}
