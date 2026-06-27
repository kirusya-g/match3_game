package match3.galat.engine;

/**
 * Rozhranie pre herný cieľ, ktorý musí hráč splniť.
 */
public interface Goal {
    boolean isSatisfied(Match3Engine engine); // Skontroluje či bol cieľ splnený
    String description();// Vráti textový popis cieľa
    String status(Match3Engine engine); // Vráti aktuálny stav plnenia cieľa
}
