package com;

import com.basic.Carta;
import java.util.Deque;
import java.util.LinkedList;
import com.basic.Punteggi;
import com.basic.Punto;
import com.basic.Seme;
import com.basic.ValoriCarte;

public class PokerhandCalculator {

    /**
     * Il metodo riceve come argomento le hole cards e un array di {@link Carta}
     * rappresentate il board, e restituisce la combinazione migliore risultante.
     * Negli aromenti del {@link Punto} restituito ci possono essere valori null come {@link ValoriCarte}
     * , a seconda del punteggio.
     * <ul>
     * 
     * <li> Carta Alta i 5 valori rappresentano le 5 carte più alte tra le 7.
     * <li> Coppia, il primo valore rappresenta la coppia, gli altri 3 le carte 
     * più alte, il 5 è null.
     * <li> Doppia Coppia, i primi due valori rappresentano le coppie, dalla più
     * grande alla più piccola, il 3 il kicker.
     * <li> Tris, il primo valore rappresenta il valore del tris, il 2 e il 3 i kicker,
     * 4 e 5 sono null.
     * <li>Scala e Scala Colore, il primo valore rappresenta la carta più alta della 
     * scala, gli altri 4 valori sono null.
     * <li>Colore, tutti e 5 i valori sono utilizzati e rappresentano le carte
     * dello stesso colore dalla più alta alla più bassa.
     * <li>Full House, il 1 valore rappresenta il valore del tris, il 2 il valore della 
     * coppia.
     * <li>Poker, il 1 valore rappresenta il valore del poker, il 2 il kicker.
     * <li>Scala Reale, tutti i valori sono null.
     * </ul>
     * @param c1 hole card
     * @param c2 hole card
     * @param board un array contenente le 5 carte del board
     * @return il Punto rappresentante la combinazione migliore
     */
    public static Punto calcola(Carta c1, Carta c2, Carta[] board){
        //contatori per le coppie
        int coppie1 = 1, coppie2 = 1, coppie3 = 1;
        //contatori per i semi
        int conth = 0, contd = 0, contc = 0, conts = 0;
        int minScala = -1; //valore più basso della scala
        boolean scala = false;
        boolean colore = false;
        Seme semecolore = null;
        Punto pt = null;
        Carta[] arr = null;
        Carta[] suited = null;
        ValoriCarte[] val = new ValoriCarte[7];//array con i valori delle carte
        ValoriCarte val1 = null, val2 = null, val3 = null, valore = null, kicker = null;

//creo un array unendo le carte del board e le hole cards e lo ordino
            arr = new Carta[7];
                    for(int i = 0; i < arr.length; i++){
                        if(i > 1)
                            arr[i] = board[i-2];
                        else{
                            arr[0] = c1;
                            arr[1] = c2;
                        }
                    }
                    //ordino l'array in ordine crescente
                    Carta t;
                    for(int i = 1; i < 7; i++){
                        for(int j = i; j > 0; j--){
                            if(arr[j-1].isStronger(arr[j])){
                                 t = arr[j-1];
                                    arr[j-1] = arr[j];
                                    arr[j] = t;
                }
            }
        }
                     //creo l'array con i valori delle carte
                    for(int i = 0; i < arr.length; i++){
                        val[i] = arr[i].getValore();
                    }
                //conto le coppie

                    int j;
                    for(int i=6;i > 0;i--){
                            j=i-1;
                            valore = val[i];
                            if(valore.equals(val[j])){
                                if(val1==null || valore.equals(val1)){
                                    coppie1++;
                                    val1=valore;}
                                else
                                    if(val2==null || valore.equals(val2)){
                                      coppie2++;
                                      val2=valore;}
                                    else{
                                        coppie3++;
                                        val3=valore;}
                            }
            }




//***COPPIA***

                    if(coppie1+coppie2+coppie3 == 4){
                        //i casi sono 4, a seconda della posizione della coppia
                        //nell'array
                            if(val[6].equals(val[5]))
                                pt=new Punto(Punteggi.COPPIA, val1, val[4], val[3], val[2], null);
                            else{
                                if(val[5].equals(val[4]))
                                    pt=new Punto(Punteggi.COPPIA, val1, val[6], val[3], val[2], null);
                                else{
                                    if(val[4].equals(val[3]))
                                        pt=new Punto(Punteggi.COPPIA, val1, val[6], val[5], val[2], null);
                                    else
                                        pt=new Punto(Punteggi.COPPIA, val1, val[6], val[5], val[4], null);
                                }
                            }
            }

//****DOPPIA COPPIA*****
                    if(coppie1+coppie2+coppie3 > 4 && (coppie1<3 && coppie2<3 && coppie3<3)){
                        //cerco kicker
                        if(val[6].equals(val[5])){
                            if(val[4].equals(val[3]))
                                kicker=val[2];
                            else
                                kicker=val[4];}
                        else
                            kicker=val[6];

                        pt = new Punto(Punteggi.DOPPIA_COPPIA, val1, val2, kicker, null, null);

                    }

//*****TRIS*****
                    if(coppie1==3 && (coppie1+coppie2 < 5)){

                        //i casi sono 3, a seconda della posizione del tris nell'array
                        if(val[6].equals(val[5]))
                            pt=new Punto(Punteggi.TRIS, val1, val[3], val[2], null,null);
                        else{
                            if(val[5].equals(val[4]))
                                pt=new Punto(Punteggi.TRIS, val1, val[6], val[2],null,null);
                            else
                                pt=new Punto(Punteggi.TRIS, val1, val[6], val[5],null,null);

                        }
                            
                    }

                    //se la somma delle carte accoppiate è più di 5 può
                    //essere solo full o poker
                    if((coppie1 + coppie2 + coppie3) > 5 && (coppie1 > 2 ||
                            coppie2 > 2 || coppie3 > 2)){
//****FULL HOUSE **
                        if(coppie1 == 3 || coppie2 == 3 || coppie3 == 3){
                            if(coppie1 == 3)
                                pt = new Punto(Punteggi.FULL, val1, val2, null,null,null);
                            else{
                                if(coppie2 == 3)
                                    pt = new Punto(Punteggi.FULL, val2, val1, null,null,null);
                                else
                                    pt = new Punto(Punteggi.FULL, val3, val1, null,null,null);
                        }
                    }
//****  POKER***
                        else{
                            //cerco kicker
                            if(val[6].equals(val[3]))
                                kicker = val[2];
                            else
                                kicker = val[6];
                            if(coppie1 == 4)
                                pt = new Punto(Punteggi.POKER, val1, kicker, null,null,null);
                            else
                                pt = new Punto(Punteggi.POKER, val2, kicker, null,null,null);
                        }
                }
//****se non c'è full o poker cerco scale e colori****
                    else{
                    //cerco la scala
                    int n = 1; //contatore delle carte consecutive

                    int p = 0; //contatore delle coppie in mezzo alla scala
                    for(minScala = 5; minScala >= 0 && n < 5; minScala--){
                        if(val[minScala].ordinal() == (val[minScala+1].ordinal()-1)){
                            n++;
                        if(val[minScala].equals(ValoriCarte.DUE))
                            if(val[6].equals(ValoriCarte.ASSO)){
                                n++;
                                minScala--;}}
                        else{
                            if(val[minScala].ordinal() == (val[minScala+1].ordinal())){
                                p++;}
                            else{
                                    n=1;}//resetta n
                        }
                    }
                    minScala++;

                    if(n > 4)
                        scala = true;
                    
                    //cerco il colore
                    Seme seme;
                    for(int i = 0; i < 7; i++){//scorro il board e conto i semi
                        seme = arr[i].getSeme();
                        if(seme.equals(Seme.CUORI))
                            conth++;
                        else{
                            if(seme.equals(Seme.QUADRI))
                                contd++;
                            else{
                                if(seme.equals(Seme.FIORI))
                                    contc++;
                                else
                                    conts++;
                            }
                        }
                    }//a seconda del contatore che è a 5, cerco il seme del colore
                    if(conth == 5){
                        colore = true;
                        semecolore = Seme.CUORI;
                    }
                    if(contd == 5){
                        colore = true;
                        semecolore = Seme.QUADRI;
                    }
                    if(contc == 5){
                        colore = true;
                        semecolore = Seme.FIORI;
                    }
                    if(conts ==5){
                        colore = true;
                        semecolore = Seme.PICCHE;
                    }
                    
                    if(colore == true){
                        //creo un array che contiene le carte suited in ordine 
                        //inverso, cioè la più forte è in posizione 0
                        suited = new Carta[7];
                        int ind = 0;
                        for(int i = 6; i >= 0; i--){
                            if(arr[i].getSeme().equals(semecolore)){
                                suited[ind] = arr[i];
                                ind++;
                            }}
                        //se è stata trovata anche una scala, il punto può essere
                        //scala colore o scala reale
                        int cont = 1;
                        if(scala == true){

                            //se la scala è da asso a cinque
                            if(val[minScala+4+p].equals(ValoriCarte.CINQUE)){
                                if(p==0){
                                    if(arr[6].getSeme().equals(arr[0].getSeme()))
                                        cont++;
                                    for(int i = 0; i < 4; i++){
                                            if(arr[i].getSeme().equals(arr[i+1].getSeme()))
                                                cont++;
                                        }
                                }
                                else{
                                //altrimenti se c'è una coppia all'interno della scal
                                //creo unacdoa con solo le carte del semecolore
                                Deque<Carta> temp = new LinkedList();
                                int m = 0;
                                //creo coda
                                for(int h = 0; h < 7; h++){
                                    if(arr[h].getSeme().equals(semecolore)){
                                        temp.offer(arr[h]);
                                        m++;}
                                    }
                                if(temp.pollLast().getValore().equals(ValoriCarte.ASSO)&&
                                        temp.getFirst().getValore().equals(ValoriCarte.DUE)){
                                    if(temp.pollLast().getValore().ordinal() == temp.getFirst()
                                            .getValore().ordinal()-1){
                                        if(temp.pollLast().getValore().ordinal() == temp.getFirst()
                                            .getValore().ordinal()-1){
                                            if(temp.pollLast().getValore().ordinal() == temp.getFirst()
                                            .getValore().ordinal()-1)
                                                cont=5;}}}}
                            }
                            else{
                            if(p==0){
                                for(int i = minScala; i < minScala+4; i++){
                                        if(arr[i].getSeme().equals(arr[i+1].getSeme()))
                                            cont++;
                                }
                            }
                            else{
                                for(int i = 0; i < 6; i++){
                                    if(suited[i+1]!=null)
                                        if(suited[i].getValore().ordinal() == suited[i+1].
                                            getValore().ordinal()-1)
                                                cont++;
                                }

                            }}
                        //se cont è > 4, significa che c'è una scala colore
                            if(cont > 4){
                                if(val[minScala+4+p].equals(ValoriCarte.ASSO))
                                    pt = new Punto(Punteggi.SCALA_REALE,null,null,null,null,null);
                                else
                                    pt = new Punto(Punteggi.SCALA_COLORE, 
                                            val[minScala+4+p], null, null,null,null);
                            }
                            else{
                                    pt = new Punto(Punteggi.COLORE, suited[0].getValore(),suited[1].getValore(),
                                            suited[2].getValore(),suited[3].getValore(),suited[4].getValore());

                            }
                        }
                        
                        else{//altrimenti setto il punto a colore
                            pt = new Punto(Punteggi.COLORE, suited[0].getValore(),suited[1].getValore(),
                                            suited[2].getValore(),suited[3].getValore(),suited[4].getValore());
                        }
                    }
                    //se non è colore
                    else{
                        if(scala == true){
                            pt = new Punto(Punteggi.SCALA, val[minScala+4+p],null,null,null,null);
                        }
                    }
                    
                    }
        //se fino ad ora non è stato trovato nessun punto, è carta alta
  // ****CARTA ALTA****
        if(pt == null){
            pt=new Punto(Punteggi.CARTA_ALTA, val[6],val[5],val[4],val[3],val[2]);
        }
        return pt;
            
    }
}
