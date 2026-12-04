package com.basic;


/**
 * Rappresenta istanze del giocatore impersonato dall'utente.
 * @author Alex
 */
public class Hero extends Giocatore {
    
//    private double chips;
//    private Carta c1, c2;
//    private String nome;
//    private Punto punto;
//    private boolean won;
    private int action;
    
    /**
     * A differenza della superclasse {@link Giocatore}, ha un campo in più
         che memorizza l'azione di hero. Di standard e se hero
         arriva allo showdown è settato a 0.
         Se hero va all in preflop è 1, al flop è 2, al turn è 3.
         Se hero folda preflop è -1, al flop è -2, al turn -3, al river -4.
     */
    public Hero(double cc, Carta a, Carta b, Punto pt, boolean bo, String s,
                int i){
        super(cc, a, b, pt, bo, s);
//        chips = cc;
//        c1 = a;
//        c2 = b;
//        punto = pt;
//        won = bo;
//        nome = s;
        action = i;
    }
    
    public int getAction(){
            return this.action;
        }
    
    public void setAction(int i){
            this.action = i;
        }
}
