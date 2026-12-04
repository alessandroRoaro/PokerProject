package com.basic;

import java.util.Date;
import java.util.Collection;
import com.exceptions.GameTypeException;

/**
 * La classe definisce i metodi di base per gli oggetti {@link ManoCash} e {@link ManoTour}.
 * @author Alex
 */
public abstract class Mano implements Comparable<Mano> {

    /**
     * Compara le hole cards della mano <code>this</code> con quelle di un altra 
     * mano. Restituisce 1 se le carte di <code>this</code> sono più alte, 0 se sono 
     * uguali, -1 altrimenti.
     * @see Comparable
     * @see CoppiaCarte
     * @param altra
     * @return 
     */
    public int compareTo(Mano altra){
        return this.getHoleCards().compareTo(altra.getHoleCards());
    }
    /**
     * Restituisce un array di carte di dimensione 5 contenente le carte del board.
     */
    public abstract Carta[] getBoard();

    /**
     * Restituisce un array di giocatori contenente i giocatori attivi nella mano.
     * Hero si trova nella posizione 0.
     */
    public abstract Giocatore[] getPlayers();
    
    /**
     * Restituisce le due carte di hero.
     */
    public abstract CoppiaCarte getHoleCards();
        
    /**
     * Se la mano è di tipo cash, restitusce la BB, indicante il limite di gioco.
     * @throws GameTypeException se la mano non è di tipo cash.
     */
    public abstract double getBB() throws GameTypeException;
    
    /**
     * Se la mano è di tipo torneo, restituisce i bui (SB+ BB + antes).
     * @throws GameTypeException se la mano non è di tipo torneo
     */
    public abstract double getBlinds() throws GameTypeException;
    
    /**
     * Restituisce la posizione di hero rispetto al bottone.
     * Se hero si trova sul grande o piccolo buio, il valore sarà rispettivamente -2 o
     *  -1, se hero è sul bottone il valore sarà 0.
     */
    public abstract int getButton();
    
    /**
     * Se la mano è di tipo torneo, restituisce la media di chips per giocatore.
     * @throws GameTypeException se la mano non è di tipo torneo.
     */
    public abstract int getAverage() throws GameTypeException;
    
    /**
     * Se la mano è di tipo cash, restituisce il profitto di hero per la mano.
     * @throws GameTypeException se la mano non è di tipo cash.
     */
    public abstract double getProfit() throws GameTypeException;
    
    /**
     * Restituisce <code>true</code> se la mano è di tipo cash.
     */
    public abstract  boolean isCash();
    
    /**
     * Restituisce la data in cui si è svolta la mano. 
     */
    public abstract Date getDate();
    
    /**
     * Restituisce una coda contenente tutti i giri di puntate.
     * @see Puntata
     * @see Azione
     */
    public abstract Collection<Azione> getAction();
}
