package com.basic;

/**
 * La classe rappresenta un'azione compiuta da un giocatore, come letta dalla
 * hand history. L'azione è caratterizzata da una {@link Puntata}, dal nome del
 * giocatore che agisce, e dal numero di chips "coinvolte".
 * Viene impropriamente considerata "azione" anche la distribuzione del flop, del turn
 * e del river.
 * @author Alex
 */
public class Azione {
    
    private Puntata act;
    private String player;
    private double chips; 
    
    /**
     * @param act l'azione effettuata 
     * @param player il nome del giocatore che agisce
     * @param chips le chips coinvolte
     */
    public Azione(Puntata act, String player, double chips){
        this.act = act;
        this.player = player;
        this.chips = chips;
    }
    
    public double getChips(){
        return chips;
    }
    
    public String getPlayer(){
        return player;
    }
    
    public Puntata getPuntata(){
        return act;
    }
    
    public void setChips(double d){
        chips = d;
    }
    
    public void setPlayer(String s){
        player = s;
    }
    
    public void setPuntata(Puntata p){
        act = p;
    }
    
    @Override
    public String toString(){
        return player+" "+act.toString()+" "+chips;
    }
}
