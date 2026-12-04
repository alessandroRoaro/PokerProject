package com;

import com.basic.Carta;
import com.basic.CoppiaCarte;
import com.basic.Giocatore;
import com.basic.Mano;
import com.basic.ManoTour;
import com.basic.ValoriCarte;

public class PreflopCalculator {

    private Mano[] mani;
    
    /*
     * arrValues contiene i punteggi di ogni mano presente in "mani", rispettando
     * l'ordine.
     */
    private CoppiaCarte[] arrValues;

/*COSTRUTTORE*/
    public PreflopCalculator(Mano[] arr){
        this.mani = arr;
        arrValues = null;
    }

    
    /*
     * IMPORTANTE: METTERE A POSTO
     * 
     * 
     * 
     * 
     * 
     * 
     */
/*Il metodo analizza le hole cards di hero (posizione 0 dell'listaay
 * mani), assegnando un punteggio ad ognuna di esse e restituendo la media.
 * I punteggi delle carte sono assegnati nel seguente modo:
 * +17 per l'asso
 * +15 per il re
 * +13 per la donna
 * +12 per il jack
 * +11 per il dieci
 * 
 * tutte le altre carte hanno valore nominale. 
 * Inoltre se le carte sono connesse aggiunge +3, se sono 1-gap o 2-gap connected
 * aggiunge +2 o +1. 
 * Moltiplica la somma per 1/2 se la carta più alta è un asso, per 1/3 se è un re,
 * per 1/4 se è una donna è per 1/6 se è un fante. Infine se le carte sono suited
 * moltiplica la somma per 1/7.
 *
 * Il metodo ritorna la media dei punteggi delle mani attuali in percentuale
    in rapporto alla media
 * rispetto al punteggio medio delle mani, relazionato al fattore M.
 */

    /**
     * Assegna un punteggio ad ogni mano presente nell'listaay con cui è costruito
     * l'oggetto PreflopCalculator, ritorna il punteggio medio.
     *
     * @return un double che rappresenta la media.
     */
    public double calcValueTour(){
        Giocatore hero;
        Carta c1;
        Carta c2;
        ValoriCarte val1;
        ValoriCarte val2;
        Mano mano;
        int dim = mani.length;
        double somma = 0, pt = 0, sommaavg = 0;
        arrValues = new CoppiaCarte[dim];//inizializzazione

        for(int i = 0; i < dim; i++){
            mano = mani[i];
            hero = (mano.getPlayers())[0];
            c1 = hero.getCarte().getPrimaCarta();
            c2 = hero.getCarte().getSecondaCarta();
            val1 = c1.getValore();
            val2 = c2.getValore();
            int n, m;
            if(val1.equals(val2)){
                pt = val1.getValore()*2 + 35;
//                System.out.println(c1.toString() + c2.toString() + " " + pt);
            }
            else{
                pt = val1.getValore() + val2.getValore();
                //guardo se sono connected
                if((n =val1.ordinal()) == (m= val2.ordinal()) + 1 ||
                        n == m - 1  )
                    pt += 3;
                else
                    if(n == m + 2 || n == m -2)
                        pt +=2;
                    else
                        if(n==m+3 || n == m -3)
                            pt +=1;
                //guardo qual è la maggiore delle due, e vedo se è A, K, Q o J
                if(c1.isStronger(c2)){//la prima è maggiore della seconda
                    if(val1.equals(ValoriCarte.ASSO))
                        pt = pt + pt/2;
                    else
                        if(val1.equals(ValoriCarte.RE))
                            pt = pt + pt/3;
                        else
                            if(val1.equals(ValoriCarte.DONNA))
                                pt = pt + pt/4;
                            else
                                if(val1.equals(ValoriCarte.FANTE))
                                    pt = pt + pt/6;
                                    
                }
                else {//la seconda è maggiore della prima
                    if(val2.equals(ValoriCarte.ASSO))
                        pt = pt + pt/2;
                    else
                        if(val2.equals(ValoriCarte.RE))
                            pt = pt + pt/3;
                        else
                            if(val2.equals(ValoriCarte.DONNA))
                                pt = pt + pt/4;
                            else
                                if(val2.equals(ValoriCarte.FANTE))
                                    pt = pt + pt/6;
                }
                if(c1.isSuited(c2))
                    pt = pt + pt/7;
//                System.out.println(c1.toString() + c2.toString() + " " + pt);
            }

            /*ottengo il fattore M dividendo lo stack di hero (in posizione 0
             * dell'listaay dei giocatori, campo di Mano)
             */
            double mfactor = mano.getPlayers()[0].getChips() / ((ManoTour) mano).getBlinds();
            double avg; //rappresenta il valore medio rispetto a M (la media con
                        //M > 20 è 24.66

//            System.out.println(mfactor);
            /* Il punteggio viene modificato tenendo conto del fattore M, cioè
             * delle chips del giocatore rispetto ai bui. Più il fattore M è piccolo,
             * e più il giocatore viene considerato fortunato. Con un M inferiore a
             * 7, la funzione di output è f(x) = M / ln(x), dove x viene ridimensionata
             * tra 1.4 e 2.718, per non assumere valori troppo discostanti dal punteggio
             * iniziale. Se M è minore di 2, x assume il valore minimo, cioè 1.4.
             * Se M è compreso tra 7 e 20, il risultato è M / log10(x), e se M è
             * maggiore di 20, pt è uguale al log10(20)
             */
            if(mfactor <= 2){
                double x = 1.4;
                pt = pt / (Math.log(x));
                avg = 24.66 / (Math.log(x));
            }
            else{
                if(mfactor <= 7){
                    double x = mfactor * 1.318 / 7;
                    x += 1.4;
                    pt = pt / (Math.log(x));
                    avg = 24.66 / (Math.log(x));
                }
                else{
                    if(mfactor < 20){
                        double x = mfactor;
                        pt = pt / ((Math.log(x)) / (Math.log(10)));
                        avg = 24.66 / ((Math.log(x)) / (Math.log(10)));
                    }
                    else{
                        double x = 20;
                        pt = pt / ((Math.log(x)) / (Math.log(10)));
                        avg = 24.66 / ((Math.log(x)) / (Math.log(10)));
                    }
                }
            }
            somma += pt;
            sommaavg += avg;

//            System.out.println("Dopo: "+pt);
//            System.out.println("M: " + mfactor);

            //crea una nuova CoppiaCarte ordinando le due carte (a sinsitra la più forte)
            if(val1.isStronger(val2))
                arrValues[i] = (new CoppiaCarte(val1, val2, c1.isSuited(c2), pt));
            else
                arrValues[i] = (new CoppiaCarte(val2, val1, c1.isSuited(c2), pt));
        }
        
            double rap = (somma/ dim) / (sommaavg/dim);
            double result = rap * 50;

            if(result > 100)
                return 100;
            else
                return result;
    }

    /**
     * Assegna un punteggio ad ogni mano presente nell'array con cui è costruito
     * l'oggetto PreflopCalculator, calcolando la media, che verrà poi confrontata
     * con il punteggio mediano.
     * @return Ritorna un valore che va da -100 a +100, dal valore
     * più "sfortunato" a quello più "fortunato".
     */
  public double calcValueCash(){
        Giocatore hero;
        Carta c1;
        Carta c2;
        ValoriCarte val1;
        ValoriCarte val2;
        Mano mano;
        double somma = 0, pt = 0;
        arrValues = new CoppiaCarte[mani.length];

        for(int i = 0; i < mani.length; i++){
            mano = mani[i];
            hero = (mano.getPlayers())[0];
            c1 = hero.getCarte().getPrimaCarta();
            c2 = hero.getCarte().getSecondaCarta();
            val1 = c1.getValore();
            val2 = c2.getValore();
            int n, m;
            if(val1.equals(val2)){
                pt = val1.getValore()*2 + 35;
            }
            else{
                pt = val1.getValore() + val2.getValore();
                //guardo se sono connected
                if((n =val1.ordinal()) == (m= val2.ordinal()) + 1 ||
                        n == m - 1  )
                    pt += 3;
                else
                    if(n == m + 2 || n == m -2)
                        pt +=2;
                    else
                        if(n==m+3 || n == m -3)
                            pt +=1;
                //guardo qual è la maggiore delle due, e vedo se è A, K, Q o J
                if(c1.isStronger(c2)){//la prima è maggiore della seconda
                    if(val1.equals(ValoriCarte.ASSO))
                        pt = pt + pt/2;
                    else
                        if(val1.equals(ValoriCarte.RE))
                            pt = pt + pt/3;
                        else
                            if(val1.equals(ValoriCarte.DONNA))
                                pt = pt + pt/4;
                            else
                                if(val1.equals(ValoriCarte.FANTE))
                                    pt = pt + pt/6;

                }
                else {//la seconda è maggiore della prima
                    if(val2.equals(ValoriCarte.ASSO))
                        pt = pt + pt/2;
                    else
                        if(val2.equals(ValoriCarte.RE))
                            pt = pt + pt/3;
                        else
                            if(val2.equals(ValoriCarte.DONNA))
                                pt = pt + pt/4;
                            else
                                if(val2.equals(ValoriCarte.FANTE))
                                    pt = pt + pt/6;
                }
                if(c1.isSuited(c2))
                    pt = pt + pt/7;
            }
            somma += pt;

            //crea una nuova CoppiaCarte ordinando le due carte (a sinsitra la più forte)
            if(val1.isStronger(val2))
                arrValues[i] = new CoppiaCarte(val1, val2, c1.isSuited(c2), pt);
            else
                arrValues[i] = new CoppiaCarte(val2, val1, c1.isSuited(c2), pt);
      }
        double avg = somma / mani.length;
        CoppiaCarte[] scala = PreflopCalculator.scalaPunteggi();
        //cerco il valore a cui si avvicina di più la media nella scala dei punteggi
        int i = 0;
        boolean found = false;
        for(; i < 169 && found == false; i++){
            if(avg >= scala[i].getPunteggio())
                if(avg <= scala[i+1].getPunteggio())
                    found = true;
        }
       
        i--;
        //determino la percentuale approssimando al valore più vicino nella scala
        double perc;
        if((scala[i+1].getPunteggio() - avg) < (avg - scala[i].getPunteggio()))
            perc = ((double)(i+1)/169)*100;
        else
            perc = ((double)(i+2)/169)*100;

        return (perc - 50) * 2; //la percentuale rispetto alla media, cioè al 50%
  }




/**
   * Calcola il punteggio di una singola mano.
   * @param val1 il valore della prima carta
   * @param val2 il valore della seconda carta
   * @param suited <code>true</code> se le carte sono suited
   * @return un double rappresentante il punteggio
   */
   public static double calcValue(ValoriCarte val1, ValoriCarte val2, boolean suited){
        double pt = 0;
            int n, m;
            //se le due carte sono una coppia
            if(val1.equals(val2)){
                pt = val1.getValore()*2 + 35;
            }
            else{
                pt = val1.getValore() + val2.getValore();
                //guardo se sono connected
                if((n =val1.ordinal()) == (m= val2.ordinal()) + 1 ||
                        n == m - 1  )
                    pt += 3;
                else
                    if(n == m + 2 || n == m -2)
                        pt +=2;
                    else
                        if(n==m+3 || n == m -3)
                            pt +=1;
                //guardo qual è la maggiore delle due, e vedo se è A, K, Q o J
                if(val1.isStronger(val2)){//la prima è maggiore della seconda
                    if(val1.equals(ValoriCarte.ASSO))
                        pt = pt + pt/2;
                    else
                        if(val1.equals(ValoriCarte.RE))
                            pt = pt + pt/3;
                        else
                            if(val1.equals(ValoriCarte.DONNA))
                                pt = pt + pt/4;
                            else
                                if(val1.equals(ValoriCarte.FANTE))
                                    pt = pt + pt/6;
                }
                else {//la seconda è maggiore della prima
                    if(val2.equals(ValoriCarte.ASSO))
                        pt = pt + pt/2;
                    else
                        if(val2.equals(ValoriCarte.RE))
                            pt = pt + pt/3;
                        else
                            if(val2.equals(ValoriCarte.DONNA))
                                pt = pt + pt/4;
                            else
                                if(val2.equals(ValoriCarte.FANTE))
                                    pt = pt + pt/6;
                }
                if(suited == true)
                    pt = pt + pt/7;
            }
        
            return pt;
        
    }


   /**
    * Il metodo restituisce un listaay di {@link CoppiaCarte}, ordinato dalla carta
    * più debole a quella più forte. Il valore di una mano viene calcolato in base
    * al suo punteggio.
    */
   
   public static CoppiaCarte[] scalaPunteggi(){
       //il metodo andrebbe aggiustato sostituendo a Carta ValoriCarte...
        double somma = 0;
        double pt = 0;
        int cont = 0;
        CoppiaCarte[] lista = new CoppiaCarte[169];
        Carta a = new Carta(ValoriCarte.ASSO, null);
        Carta b;
        CoppiaCarte cc;
        for(int i = 0; i < 13; i++){
            b = new Carta(a.getValore(), null);
            a = new Carta(a.getValore().successivo(), null);

            for(int j = 0; j < 13 - i; j++){
                b = new Carta(b.getValore().successivo(), null);
                pt = calcValue(a.getValore(), b.getValore(), false);
                cc = new CoppiaCarte(a.getValore(), b.getValore(), false, pt);
                lista[cont++] = cc;
                //se è una coppia moltiplico il punteggio per 6, altrimenti per 12
                if(a.getValore().equals(b.getValore()))
                    somma = somma + (pt * 6);
                else{
                    somma = somma + (pt * 12);
                //le metto suited
                    a = new Carta(a.getValore(), null);
                    b = new Carta(b.getValore(), null);
                    pt = calcValue(a.getValore(), b.getValore() , true);
                    cc = new CoppiaCarte(a.getValore(), b.getValore(), true, pt);
                    somma = somma + (pt * 4);
                    lista[cont++] = cc;
                }

            }
        }

        //ordino l'listaay secondo il punteggio
        CoppiaCarte cc2;
        for(int i = 1; i < 169; i++){
            for(int j = i; j > 0; j--){
                if(lista[j-1].isStronger(lista[j])){
                    cc2 = lista[j-1];
                    lista[j-1] = lista[j];
                    lista[j] = cc2;
                }
            }
        } 
        //stampo l'listaay
//        double perc;
//        for(int i = 0; i < 169; i++){
//            perc = ((double)(i+1)/169)*100;
//            System.out.println(lista[i].toString() + "   ("+(100-perc)+"%)");
//       }
//        System.out.println("Il punteggio medio è "+somma/1326);

        return lista;
}
}