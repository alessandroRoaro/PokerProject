package com.basic;

import com.exceptions.CardFormatException;

/**
 * La classe rappresenta la coppia di carte utilizzata nel gioco del poker alla 
 * texana.
 * @author Alex
 */
public class CoppiaCarte implements Comparable<CoppiaCarte>{

    private ValoriCarte val1;
    private ValoriCarte val2;
    private double pt;
    private boolean suited;
    private Carta c1;
    private Carta c2;
    
    /**
     * 
     * @param a il valore della prima carta
     * @param b il valore della seconda carta
     * @param bo <code>true</code> se sono suited, <code>false</code> altrimenti
     * @param d il punteggio della mano (secondo {@link PreflopCalculator})
     */
    public CoppiaCarte(ValoriCarte a, ValoriCarte b, boolean suited, double d){
        val1=a;
        val2=b;
        if(a.equals(b))
            suited = false;
        else
            this.suited=suited;
        pt=d;
    }
    
    /**
     * 
     * @param a il valore della prima carta
     * @param b il valore della seconda carta
     * @param suited se le carte sono suited oppure no
     */
    public CoppiaCarte(ValoriCarte a, ValoriCarte b, boolean suited){
        val1=a;
        val2=b;
        if(a.equals(b))
            suited = false;
        else
            this.suited=suited;
    }
        
    public CoppiaCarte(Carta a, Carta b){
        c1 = a;
        c2 = b;
        val1 = c1.getValore();
        val2 = c2.getValore();
        suited = c1.isSuited(c2);
    }
    
    /**
     * Verifica se i valori delle due carte sono una coppia, cioè se sono uguali.
     * @return true se sono una coppia, false altrimenti
     */
    public boolean isPair(){
        return val1.equals(val2);
    }


    public boolean isSuited(){
        return suited;
    }

    public Carta getPrimaCarta(){
        return c1;
    }

    public ValoriCarte getPrimoValore(){
        return val1;
    }


    public Carta getSecondaCarta(){
        return c2;
    }

    public ValoriCarte getSecondoValore(){
        return val2;
    }

    public double getPunteggio(){
        return pt;
    }

    /**
     * Ritorna true se il punteggio di <code>this</code> è maggiore di quello di 
     * <code>altra</code>.
     */
    public boolean isStronger(CoppiaCarte altra){
        return this.pt >= altra.pt;
    }

    /**
     * Dato una stringa di input, restituisce la coppia di carte corrispondente.
     * Il formato della stringa deve essere del tipo 88, 78s, TT, AJ..
     */
    public static CoppiaCarte parseCoppiaCarte(String s){
        ValoriCarte a, b;
        boolean suited = false;
        if(s.length() > 3)
            throw new CardFormatException("Stringa di input troppo lunga.");
        a = ValoriCarte.parseValore(s.charAt(0));
        b = ValoriCarte.parseValore(s.charAt(1));
        if(s.length() == 3){
            if(s.charAt(2) == 's')
                suited = true;
        }
        return new CoppiaCarte(a, b, suited);
    }
    /**
     * Ritorna true se le carte di <code>this</code> hanno lo stesso valore di quelle
     * di <code>altra</code>, e se hanno lo stesso valore di <code>suited</code>.
     */
    public boolean equals(CoppiaCarte altra){
        return (this.val1 == altra.val1) && (this.val2 == altra.val2) && 
                (this.suited == altra.suited);
    }
    @Override
    public String toString(){
        if(suited == false){
            return val1.toString()+val2.toString();
        }
        else
            return val1.toString()+val2.toString()+"s";
    }


    public int compareTo(CoppiaCarte altra) {
        if(this.val1.equals(altra.val1)){
            return val2.compareTo(altra.val2);
        }
        return this.val1.isStronger(altra.val1) ? 1 : -1;
    }

}
