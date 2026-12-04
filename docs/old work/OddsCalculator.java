package com;

import com.basic.Carta;
import com.basic.CoppiaCarte;
import com.basic.Giocatore;
import com.basic.Mazzo;
import com.basic.Punto;
import com.utili.Mat;

/**
 * La classe fornisce un metodo statico che permette di calcolare la percentuale 
 * di vittoria per ogni coppia di carte rispetto al board, che può contenere da 
 * 0 a 4 carte. Il metodo <code>calcola</code> scansiona tutte le combinazioni 
 * di board possibili, a partire da quello dato, e per ognuna valuta il vincitore.
 * 
 * 
 * @author Alex
 */
public class OddsCalculator {


    /** Il metodo restituisce un array contenente dalla posizione 1 alla posizione
     * pl.length la percentuale di vittoria per ogni mano fornita come argomento 
     * rispetto al board. Nella posizione 0 dell'array è
     * memorizzato il coefficente binomiale.
     */
    public static double[] calcola(CoppiaCarte[] pl, Carta[] board){

        Mazzo m = new Mazzo();
        Giocatore[] listaPl = new Giocatore[pl.length];
        int[] cont = new int[pl.length];//contatore delle vittorie
        int pari = 0;
        double cbn;

        //contatore per le vittorie: questo perché quando
        //c'è più di un giocatore, la partita può essere
        //vinta da più di un giocatore per volta
        int vittorie = 0;
        //rimuovo gli outs dal mazzo
        for(int i = 0; i < pl.length; i++){
            m.remove(pl[i].getPrimaCarta());
            m.remove(pl[i].getSecondaCarta());
    }
        for(int i = 0; i < board.length && board[i]!=null; i++){
                m.remove(board[i]);
        }
        //setto per ogni giocatore le carte
        for(int i = 0; i < pl.length; i++){
            listaPl[i] = new Giocatore(pl[i].getPrimaCarta(), pl[i].getSecondaCarta(),null);
        }

        //se il giocatore è uno solo ritorna 100
        if(pl.length == 1){
            double[] result = new double[1];
            result[0] = 100;
            return result;
        }

        else{
            //il coefficente binomiale rappresenta il numero di combinazioni
            //possibili su k carte del board ancora da scoprire, con n carte nel
            //mazzo rimaste, secondo la formula      n!/(k!(n-k)!)
            int k = 5;
            //conta le carte del board
            for(int i = 0; i < 5; i++){
                if(board[i] != null)
                    k--;}
            //n è le carte rimaste nel mazzo
            double n = 52 - (pl.length*2)-(5-k);
            cbn = Mat.fattoriale(n)/(Mat.fattoriale(k)*Mat.fattoriale(n-k));


            //converto mazzo in array
            Carta[] mazzo = new Carta[(int)n];
            mazzo = m.toArray(mazzo);
            

            //se il board è vuoto
            //PREFLOP
            if(k == 5){
                for(n--; n > 3; n--){
                    board[0] = mazzo[(int)n];
                    for(int i =(int) n-1; i > 2; i--){
                        board[1] = mazzo[i];
                        for(int j = i-1; j > 1; j--){
                            board[2] = mazzo[j];
                            for(int p = j-1; p > 0; p--){
                                board[3] = mazzo[p];
                                for(int h = p-1; h >= 0; h--){
                                    board[4] = mazzo[h];

                                    
                                    //ciclo che setta il punto ad ogni giocatore
                                    for(int npl = 0; npl < pl.length; npl++){
                                        listaPl[npl].setPunto(PokerhandCalculator
                                                .calcola(listaPl[npl].prima(),
                                                listaPl[npl].seconda(), board));}

                                    
                                    Punto heropt;
                                    int oppo, hero, res;
                                    //zero memorizza quanti confronti sono finiti pari
                                    //se a fine ciclo è uguale al numero di giocatori
                                    //incrementa il contatore dei pareggi
                                    int zero = 1;
                                    //se è stato vinto almeno un confronto, uno = true
                                    boolean uno = false;

                                    boolean[] loser = new boolean[pl.length];//memorizza true se il player i ha perso
                                    //ciclo esterno che scorre i giocatori
                                    for(hero = 0; hero < pl.length-1; hero++){
                                        heropt = listaPl[hero].getPunto();
                                        //ciclo interno che scorre gli oppo
                                        //esce dal ciclo quando trova -1, assegna
                                        //a hero la posizione di oppo
                                        for(oppo = hero+1; oppo < pl.length; oppo++){
                                            res = heropt.compareTo(listaPl[oppo].getPunto());
                                            if(res < 0){
                                                loser[hero] = true;
                                                hero = oppo;
                                                uno = true;
                                                break;}
                                            if(res == 1){
                                                loser[oppo] = true;
                                                uno = true;}
                                            else
                                                zero++;
                                        }
                                        if(oppo == pl.length)
                                            break;
                                        hero--;
                                    }
                                    if(uno == true){
                                        for(int c = 0; c < pl.length; c++){
                                            if(loser[c] == false){
                                                cont[c]++;
                                                vittorie++;
                                            }
                                        }}
                                    //incremento contatore pareggi
                                    if(zero == pl.length)
                                        pari++;
                                    

                                }
                            }

                        }
                    }
                }

            }




            //FLOP
            if(k == 2){
                for(n--; n > 0; n--){
                    board[3] = mazzo[(int)n];
                    for(int i =(int) n-1; i >= 0; i--){
                        board[4] = mazzo[i];

                    //ciclo che setta il punto ad ogni giocatore
                    for(int npl = 0; npl < pl.length; npl++){
                        listaPl[npl].setPunto(PokerhandCalculator
                                .calcola(listaPl[npl].prima(),
                                listaPl[npl].seconda(), board));}

                    Punto heropt;
                    int oppo, hero, res;
                    //zero memorizza quanti confronti sono finiti pari
                    //se a fine ciclo è uguale al numero di giocatori
                    //incrementa il contatore dei pareggi
                    int zero = 1;
                    //se è stato vinto almeno un confronto, uno = true
                    boolean uno = false;

                    boolean[] loser = new boolean[pl.length];//memorizza true se il player i ha perso
                    //ciclo esterno che scorre i giocatori
                    for(hero = 0; hero < pl.length-1; hero++){
                        heropt = listaPl[hero].getPunto();
                        //ciclo interno che scorre gli oppo
                        //esce dal ciclo quando trova -1, assegna
                        //a hero la posizione di oppo
                        for(oppo = hero+1; oppo < pl.length; oppo++){
                            res = heropt.compareTo(listaPl[oppo].getPunto());
                            if(res < 0){
                                loser[hero] = true;
                                hero = oppo;
                                uno = true;
                                break;}
                            if(res == 1){
                                loser[oppo] = true;
                                uno = true;}
                            else
                                zero++;
                        }
                        if(oppo == pl.length)
                            break;
                        hero--;
                    }
                    if(uno == true){
                        for(int c = 0; c < pl.length; c++){
                            if(loser[c] == false){
                                cont[c]++;
                                vittorie++;}
                        }}
                    //incremento contatore pareggi
                    if(zero == pl.length)
                        pari++;
                    }
                }
            }


            
            //TURN
            if(k == 1){
                for(n--; n > 0; n--){
                    board[4] = mazzo[(int)n];
                    
                //ciclo che setta il punto ad ogni giocatore
                for(int npl = 0; npl < pl.length; npl++){
                    listaPl[npl].setPunto(PokerhandCalculator
                            .calcola(listaPl[npl].prima(),
                            listaPl[npl].seconda(), board));}

                Punto heropt;
                int oppo, hero, res;
                //zero memorizza quanti confronti sono finiti pari
                //se a fine ciclo è uguale al numero di giocatori
                //incrementa il contatore dei pareggi
                int zero = 1;
                //se è stato vinto almeno un confronto, uno = true
                boolean uno = false;

                boolean[] loser = new boolean[pl.length];//memorizza true se il player i ha perso
                //ciclo esterno che scorre i giocatori
                for(hero = 0; hero < pl.length-1; hero++){
                    heropt = listaPl[hero].getPunto();
                    //ciclo interno che scorre gli oppo
                    //esce dal ciclo quando trova -1, assegna
                    //a hero la posizione di oppo
                    for(oppo = hero+1; oppo < pl.length; oppo++){
                        res = heropt.compareTo(listaPl[oppo].getPunto());
                        if(res < 0){
                            loser[hero] = true;
                            hero = oppo;
                            uno = true;
                            break;}
                        if(res == 1){
                            loser[oppo] = true;
                            uno = true;}
                        else
                            zero++;
                    }
                    if(oppo == pl.length)
                        break;
                    hero--;
                }
                if(uno == true){
                    for(int c = 0; c < pl.length; c++){
                        if(loser[c] == false){
                            cont[c]++;
                            vittorie++;}
                    }}
                //incremento contatore pareggi
                if(zero == pl.length)
                    pari++;
            }
            }

        }
        //stampo le percentuali
        double spare = (double)pari*100/cbn; //cbn : 100 = pari : x
        double[] result = new double[pl.length+1];

        result[0] = cbn;

        for(int i = 0; i < pl.length; i++){
            //la percentuale di vittorie sul numero di vittorie totali
            //esclusa la percentuale di pareggi
            double odd = ((double)cont[i] / (vittorie))* (100-spare);
            String str = Double.toString(odd);
            if(str.length() > 3){
                //arrotondamento
                if(str.charAt(3) >= '5')
                    odd++;}
            result[i+1] = odd;
        }


        
        return result;
}
}

