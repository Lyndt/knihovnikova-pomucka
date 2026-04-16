package cz.knihovna;

public class Kniha {
    private final int id;
    private final String nazev;
    private final String autor;
    private final boolean vypujcena;

    public Kniha(int id, String nazev, String autor) {
        this(id, nazev, autor, false);
    }

    public Kniha(int id, String nazev, String autor, boolean vypujcena) {
        if (nazev == null || nazev.isBlank()) {
            throw new IllegalArgumentException("Název knihy nesmí být prázdný. Bezejmenné svazky patří do tajného archivu.");
        }
        if (autor == null || autor.isBlank()) {
            throw new IllegalArgumentException("Autor nesmí být prázdný. I anonymní hrdinové potřebují podpis.");
        }
        this.id = id;
        this.nazev = nazev.trim();
        this.autor = autor.trim();
        this.vypujcena = vypujcena;
    }

    public int getId() {
        return id;
    }

    public String getNazev() {
        return nazev;
    }

    public String getAutor() {
        return autor;
    }

    public boolean isVypujcena() {
        return vypujcena;
    }

    @Override
    public String toString() {
        return nazev + " - " + autor;
    }
}
