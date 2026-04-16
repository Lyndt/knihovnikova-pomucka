public class Kniha {
    private int id;
    private String nazev;
    private String autor;

    public Kniha(String nazev, String autor) {
        this(0, nazev, autor);
    }

    public Kniha(int id, String nazev, String autor) {
        this.id = id;
        setNazev(nazev);
        setAutor(autor);
    }

    @Override
    public String toString() {
        return nazev + " - " + autor;
    }

    public int getId() {
        return id;
    }

    public String getNazev() {
        return nazev;
    }

    public void setNazev(String nazev) {
        if (nazev == null || nazev.isBlank()) {
            throw new IllegalArgumentException("Název knihy nesmí být prázdný. Bezejmenné svazky patří do tajného archivu.");
        }
        this.nazev = nazev;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        if (autor == null || autor.isBlank()) {
            throw new IllegalArgumentException("Autor nesmí být prázdný. I anonymní hrdinové potřebují podpis.");
        }
        this.autor = autor;
    }
}
