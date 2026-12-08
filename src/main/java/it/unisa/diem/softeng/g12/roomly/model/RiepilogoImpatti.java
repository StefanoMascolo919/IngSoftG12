package it.unisa.diem.softeng.g12.roomly.model;

/**
 * @brief Riepilogo immutabile degli impatti di una cancellazione o di un'indisponibilità (RF01, RF03, RF14).
 * 
 * Restituito ai controller: la view lo usa per scegliere il messaggio di conferma per l'Operatore (RNF01).
 */
public final class RiepilogoImpatti {
    private final int prenotazioniCoinvolte;
    private final int richiesteCoinvolte;

    /**
     * @brief Crea un riepilogo impatti con i relativi conteggi.
     * @param prenotazioniCoinvolte Numero di prenotazioni future che verrebbero cancellate.
     * @param richiesteCoinvolte Numero di richieste in attesa che verrebbero rifiutate.
     */
    public RiepilogoImpatti(int prenotazioniCoinvolte, int richiesteCoinvolte){
        this.prenotazioniCoinvolte = prenotazioniCoinvolte;
        this.richiesteCoinvolte = richiesteCoinvolte;
    }

    /**
     * @brief Restituisce il numero di prenotazioni coinvolte.
     * @return Conteggio prenotazioni.
     */
    public int getPrenotazioniCoinvolte() {
        return prenotazioniCoinvolte;
    }

    /**
     * @brief Restituisce il numero di richieste in attesa coinvolte.
     * @return Conteggio richieste.
     */
    public int getRichiesteCoinvolte() {
        return richiesteCoinvolte;
    }

    /**
     * @brief Indica se l'operazione comporta almeno un effetto a cascata.
     * @return true se esiste almeno una prenotazione o richiesta coinvolta, false altrimenti.
     */
    public boolean hasImpatti() {
        return prenotazioniCoinvolte > 0 || richiesteCoinvolte > 0;
    }

    /**
     * @brief Rappresentazione testuale per i messaggi e il debug.
     * @return Una descrizione leggibile.
     */
    @Override
    public String toString() {
        return "Prenotazioni coinvolte: " + prenotazioniCoinvolte
                + ", richieste in attesa coinvolte: " + richiesteCoinvolte;
    }

}
