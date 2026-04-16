import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Knihovna {
    public Knihovna() {
        Database.initialize();
        vlozUkazkovaDataPokudJeDatabazePrazdna();
    }

    public List<Kniha> getKnihy() {
        String sql = "SELECT id, nazev, autor FROM knihy ORDER BY nazev, autor";
        List<Kniha> knihy = new ArrayList<>();

        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                knihy.add(nactiKnihu(resultSet));
            }
            return knihy;
        } catch (SQLException e) {
            throw new IllegalStateException("Nepodařilo se načíst knihy. Regál se tváří tajemně.", e);
        }
    }

    public List<Vypujcka> getVypujcky() {
        String sql = """
                SELECT v.id AS vypujcka_id, v.zakaznik, v.datum,
                       k.id AS kniha_id, k.nazev, k.autor
                FROM vypujcky v
                JOIN knihy k ON k.id = v.kniha_id
                ORDER BY v.datum DESC, v.id DESC
                """;
        List<Vypujcka> vypujcky = new ArrayList<>();

        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Kniha kniha = new Kniha(
                        resultSet.getInt("kniha_id"),
                        resultSet.getString("nazev"),
                        resultSet.getString("autor")
                );
                vypujcky.add(new Vypujcka(
                        resultSet.getInt("vypujcka_id"),
                        kniha,
                        resultSet.getString("zakaznik"),
                        resultSet.getString("datum")
                ));
            }
            return vypujcky;
        } catch (SQLException e) {
            throw new IllegalStateException("Nepodařilo se načíst výpůjčky. Papírování stávkuje.", e);
        }
    }

    public void pridejKnihu(String nazev, String autor) {
        Kniha kniha = new Kniha(nazev, autor);
        String sql = "INSERT INTO knihy (nazev, autor) VALUES (?, ?)";

        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, kniha.getNazev());
            statement.setString(2, kniha.getAutor());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Nepodařilo se přidat knihu. Regál odmítl spolupracovat.", e);
        }
    }

    public void vytvorVypujcku(Kniha kniha, String zakaznik, String datum) {
        if (jeKnihaVypujcena(kniha)) {
            throw new IllegalArgumentException("Vybraná kniha už je vypůjčená. Právě je někde na dobrodružství.");
        }
        Vypujcka vypujcka = new Vypujcka(kniha, zakaznik, datum);
        LocalDate.parse(vypujcka.getDatum());
        String sql = "INSERT INTO vypujcky (kniha_id, zakaznik, datum) VALUES (?, ?, ?)";

        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, vypujcka.getKniha().getId());
            statement.setString(2, vypujcka.getZakaznik());
            statement.setString(3, vypujcka.getDatum());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Nepodařilo se vytvořit výpůjčku. Razítko se zaseklo.", e);
        }
    }

    public void vratVypujcku(int index) {
        List<Vypujcka> vypujcky = getVypujcky();
        if (index < 0 || index >= vypujcky.size()) {
            throw new IllegalArgumentException("Není vybraná platná výpůjčka. Tohle kouzlo potřebuje konkrétní knihu.");
        }

        String sql = "DELETE FROM vypujcky WHERE id = ?";
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, vypujcky.get(index).getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Nepodařilo se vrátit výpůjčku. Kniha se brání návratu.", e);
        }
    }

    public boolean jeKnihaVypujcena(Kniha kniha) {
        if (kniha == null) {
            throw new IllegalArgumentException("Kniha nesmí být null. Vzduch zatím nepůjčujeme.");
        }

        String sql = "SELECT COUNT(*) FROM vypujcky WHERE kniha_id = ?";
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, kniha.getId());
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && resultSet.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Nepodařilo se ověřit výpůjčku. Evidence si dala pauzu.", e);
        }
    }

    public List<Kniha> getDostupneKnihy() {
        String sql = """
                SELECT k.id, k.nazev, k.autor
                FROM knihy k
                LEFT JOIN vypujcky v ON v.kniha_id = k.id
                WHERE v.id IS NULL
                ORDER BY k.nazev, k.autor
                """;
        List<Kniha> knihy = new ArrayList<>();

        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                knihy.add(nactiKnihu(resultSet));
            }
            return knihy;
        } catch (SQLException e) {
            throw new IllegalStateException("Nepodařilo se načíst dostupné knihy. Regál si hraje na schovávanou.", e);
        }
    }

    private void vlozUkazkovaDataPokudJeDatabazePrazdna() {
        String countSql = "SELECT COUNT(*) FROM knihy";

        try (Connection connection = Database.connect();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(countSql)) {
            if (resultSet.next() && resultSet.getInt(1) > 0) {
                return;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Nepodařilo se zkontrolovat databázi. Datový šuplík vrže.", e);
        }

        pridejKnihu("Harry Potter", "J. K. Rowling");
        pridejKnihu("Pan prstenu", "J. R. R. Tolkien");
        pridejKnihu("1984", "George Orwell");
    }

    private Kniha nactiKnihu(ResultSet resultSet) throws SQLException {
        return new Kniha(
                resultSet.getInt("id"),
                resultSet.getString("nazev"),
                resultSet.getString("autor")
        );
    }

    public String getDatabazeInfo() {
        return Database.getDatabasePath().toString();
    }

    public int getPocetKnih() {
        return getKnihy().size();
    }

    public int getPocetVypujcek() {
        return getVypujcky().size();
    }
}
