package com.basic;

/**
 * La classe rappresenta un'azione compiuta da un giocatore, come letta dalla
 * hand history. L'azione è caratterizzata da un {@link TipoAzione} e dal numero di chips coinvolte (0 se nessuna).
 * La classe può rappresentare anche la distribuzione di flop, turn e river.
 * @author Alex
 */
public class Azione {
    
    private TipoAzione act;
    private double puntata; 
    
    /**
     * @param act l'azione effettuata 
     * @param puntata le chips relative alla puntata, 0 se nessuna
     */
    public Azione(TipoAzione act, double puntata){
        this.act = act;
        this.puntata = puntata;
    }
    
    public double getChips(){
        return puntata;
    }
    
    
    public TipoAzione getTipoAzione(){
        return act;
    }
    
    public void setChips(double d){
        puntata = d;
    }
    
    
    public void setTipoAzione(TipoAzione p){
        act = p;
    }
    
    @Override
    public String toString(){
        return act.toString()+" "+puntata;
    }
}
