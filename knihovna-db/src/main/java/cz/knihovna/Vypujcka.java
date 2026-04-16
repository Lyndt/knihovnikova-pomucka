package cz.knihovna;

import java.time.LocalDate;

public class Vypujcka {
    private final int id;
    private final Kniha kniha;
    private final String zakaznik;
    private final LocalDate datum;

    public Vypujcka(int id, Kniha kniha, String zakaznik, LocalDate datum) {
        if (kniha == null) {
            throw new IllegalArgumentException("Kniha nesmí být null. Vzduch zatím nepůjčujeme.");
        }
        if (zakaznik == null || zakaznik.isBlank()) {
            throw new IllegalArgumentException("Zákazník nesmí být prázdný. Duchové knihy nevracejí.");
        }
        if (datum == null) {
            throw new IllegalArgumentException("Datum nesmí být prázdné. Stroj času není součástí knihovny.");
        }
        this.id = id;
        this.kniha = kniha;
        this.zakaznik = zakaznik.trim();
        this.datum = datum;
    }

    public int getId() {
        return id;
    }

    public Kniha getKniha() {
        return kniha;
    }

    public String getZakaznik() {
        return zakaznik;
    }

    public LocalDate getDatum() {
        return datum;
    }
}
