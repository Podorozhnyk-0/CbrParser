package ru.podorozhnyk.cbr.api.model;

import java.time.LocalDate;

public record DynamicRecord(String id, LocalDate date, double rate) {
    @Override
    public String toString() {
        return String.format("%s: %s -> %f", id, date, rate);
    }
}
