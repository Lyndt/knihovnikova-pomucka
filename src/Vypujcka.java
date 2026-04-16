public class Vypujcka {
    private int id;
    private Kniha kniha;
    private String zakaznik;
    private String datum;

    public Vypujcka(Kniha kniha, String zakaznik, String datum) {
        this(0, kniha, zakaznik, datum);
    }

    public Vypujcka(int id, Kniha kniha, String zakaznik, String datum) {
        this.id = id;
        setKniha(kniha);
        setZakaznik(zakaznik);
        setDatum(datum);
    }

    @Override
    public String toString() {
        return "Vypujcka{" +
                "kniha=" + kniha +
                ", zakaznik='" + zakaznik + '\'' +
                ", datum='" + datum + '\'' +
                '}';
    }

    public Kniha getKniha() {
        return kniha;
    }

    public int getId() {
        return id;
    }

    public void setKniha(Kniha kniha) {
        if (kniha == null) {
            throw new IllegalArgumentException("Kniha nesmí být null. Vzduch zatím nepůjčujeme.");
        }
        this.kniha = kniha;
    }

    public String getZakaznik() {
        return zakaznik;
    }

    public void setZakaznik(String zakaznik) {
        if (zakaznik == null || zakaznik.isBlank()) {
            throw new IllegalArgumentException("Zákazník nesmí být prázdný. Duchové knihy nevracejí.");
        }
        this.zakaznik = zakaznik;
    }

    public String getDatum() {
        return datum;
    }

    public void setDatum(String datum) {
        if (datum == null || datum.isBlank()) {
            throw new IllegalArgumentException("Datum nesmí být prázdné. Stroj času není součástí knihovny.");
        }
        this.datum = datum;
    }
}
