package cz.knihovna;

import java.time.LocalDate;
import java.util.List;

public class KnihovnaService {
    private final KnihovnaRepository repository;

    public KnihovnaService(KnihovnaRepository repository) {
        this.repository = repository;
    }

    public List<Kniha> getKnihy() {
        return repository.najdiVsechnyKnihy();
    }

    public List<Kniha> getDostupneKnihy() {
        return repository.najdiDostupneKnihy();
    }

    public List<Vypujcka> getVypujcky() {
        return repository.najdiVsechnyVypujcky();
    }

    public void pridejKnihu(String nazev, String autor) {
        repository.pridejKnihu(nazev, autor);
    }

    public void vytvorVypujcku(Kniha kniha, String zakaznik, LocalDate datum) {
        repository.vytvorVypujcku(kniha, zakaznik, datum);
    }

    public void vratVypujcku(int vypujckaId) {
        repository.vratVypujcku(vypujckaId);
    }
}
