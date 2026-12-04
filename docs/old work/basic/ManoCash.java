package com.basic;

import java.util.Date;
import java.util.Collection;
import com.exceptions.GameTypeException;

public class ManoCash extends Mano{
    
    private Carta[] board;
    private Giocatore[] players;
    private int btn;
    private double profit;
    private double bb;
    private Collection<Azione> action;
    private Date data;
    
    /**
     * L'oggetto ManoCash rappresenta una mano di una hand history di una partita
     * cash di NLHE.
     * @param board - un array di {@link Carta}, grande da 0 a 5
     * @param players - un array di {@link Giocatore}, che contiene i giocatori attivi
     * @param bb - double che rappresenta il Big Blind (es. NL50 -> 0.50)
     * @param btn - int che rappresenta la posizione di hero rispetto al bottone. Se hero
     *     si trova sul grande o piccolo buio, il valore sarà rispettivamente -2 o
     *     -1, se hero è sul bottone il valore sarà 0.
     * @param gain - double che rappresenta il profitto della mano.
     * @param data la data in cui si è svolta la mano
     */
    public ManoCash(Carta[] board, 
                    Giocatore[] players, 
                    Collection<Azione> action, 
                    double bb, 
                    int btn, 
                    double profit,
                    Date data){
        this.board = board;
        this.players = players;
        this.bb = bb;
        this.btn = btn;
        this.profit = profit;
        this.action = action;
        this.data = data;
    }
    
    public double getBB(){
        return bb;
    }

    public Carta[] getBoard() {
        return board;
    }

    public Giocatore[] getPlayers() {
        return players;
    }

    public int getButton() {
        return btn;
    }
    
    public Collection<Azione> getAction() {
        return action;
    }
    
    public double getProfit(){
        return profit;
    }
    
    @Override
    public String toString(){
        String s = "\nBoard: ";
        for(int i = 0; (i < board.length) && (board[i] != null); i++)
            s += board[i].toString() + " ";
        for(int i = 0; (i < players.length); i++){
            s += "\n" + players[i].getNome() + " (" + players[i].getChips() + ")";}
        s+="\nBottone: "+btn;

        return s;

    }

    /**
     * 
     * @return le hole cards di hero.
     */
    public CoppiaCarte getHoleCards() {
        return this.players[0].getCarte();
    }

    /**
     * Il metodo restituisce sempre true. E' una mano di cash game.
     * @return 
     */
    public boolean isCash() {
        return true;
    }

    /**
     * Se il metodo viene invocato su un oggetto di tipo ManoCash, viene sollevata
     * l'eccezione GameTypeException. Utilizzare invece getBB(), per ottenere il valore
     * del grande buio.
     */
    public double getBlinds() throws GameTypeException{
        throw new GameTypeException("Il metodo getBlinds() non puo' essere invocato "
                + "su un oggetto ManoTour");
    }
    
    public int getAverage() throws GameTypeException{
        throw new GameTypeException("Il metodo non e' disponibile per oggetti di"
                + " tipo ManoCash");
    }

    @Override
    public Date getDate() {
        return data;
    }
    
}
