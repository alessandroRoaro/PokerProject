package com.basic;

import java.util.Date;
import java.util.Collection;
import com.exceptions.GameTypeException;

public class ManoTour extends Mano {
    private Carta[] board;
    private Giocatore[] players;
    private int avg;
    private int btn;
    private double blinds;
    private Collection<Azione> action;
    private Date data;


    /**
     * L'oggetto ManoTour rappresenta una mano di una hand history di un torneo NLHE.
     * @param board - un array di {@link Carta}, grande da 0 a 5
     * @param players - un array di {@link Giocatore}, che contiene i giocatori attivi
     * @param avg - int che rappresenta l'average di chips per giocatore al tavolo
     * @param blinds - double che rappresenta i bui (BB + SB + antes)
     * @param btn - int che rappresenta la posizione di hero rispetto al bottone. Se hero
     *     si trova sul grande o piccolo buio, il valore sarà rispettivamente -2 o
     *     -1, se hero è sul bottone il valore sarà 0.
     * @param data la data in cui si è svolta la mano
     */
    public ManoTour(Carta[] board, 
                    Giocatore[] players, 
                    Collection<Azione> action,
                    int avg, 
                    double blinds, 
                    int btn,
                    Date data){
        
        this.board = board;
        this.players = players;
        this.avg = avg;
        this.btn = btn;
        this.blinds = blinds;
        this.data = data;
    }
    
    public double getBlinds(){
        return blinds;
    }
    
    public int getAverage(){
        return avg;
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
     * Il metodo restituisce sempre false. Non e' una mano di cash game.
     * @return 
     */
    public boolean isCash() {
        return false;
    }

    /**
     * Se il metodo viene invocato su un oggetto di tipo ManoTour, viene sollevata 
     * l'eccezione <code>GameTypeException</code>. Utilizzare invece getBlinds(), per
     * ottenere i bui.
     */
    public double getBB() throws GameTypeException {
        throw new GameTypeException("Il metodo getBB() non puo' essere invocato "
                + "su un oggetto ManoTour");
    }

    public double getProfit() throws GameTypeException{
        throw new GameTypeException("Il metodo non e' disponibile per oggetti di "
                + "tipo ManoTour.");
    }

    @Override
    public Date getDate() {
        return data;
    }


    
}
