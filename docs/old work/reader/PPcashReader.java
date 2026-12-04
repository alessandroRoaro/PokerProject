package com.reader;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.Date;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.LinkedList;
import java.util.Locale;
import java.util.Queue;
import java.util.logging.Level;
import java.util.logging.Logger;
import com.basic.Carta;
import com.exceptions.NotaHHException;
import com.basic.Azione;
import com.basic.Giocatore;
import com.basic.Hero;
import com.basic.Mano;
import com.basic.ManoCash;
import com.basic.Puntata;
import com.basic.Punteggi;
import com.basic.Punto;
import com.basic.ValoriCarte;

public class PPcashReader implements Reader {

    private File file;

    /**
     * Crea un nuovo reader per il file dato come argomento.
     */
    public PPcashReader(File file){
        this.file = file;
    }

    public Mano[] read() throws FileNotFoundException, IOException, NotaHHException{
        //VARIABILI LOCALI
        String heronome; //la stringa che contiene il nome di hero
        String riga;
        int nPl; //numero di giocatori attivi
        Giocatore[] listaPl; //array contenente i giocatori
        Carta c1 = null, c2 = null;
        Hero hero = null;
        double bb = 0; //il big blind
        double sb = 0; //lo small blind
        double profit; //il profitto della mano
        int bottone; //la posizione del bottone (10 valore default)
        ValoriCarte val1 = null, val2 = null, kicker = null;
        Queue<Azione> coda;//la coda che contiene le azioni nei giri di puntate
        String nome;
        double amount = 0;
        int start, end;
        Date data = null;
        DateFormat dateFormat = new SimpleDateFormat("E, MMMMM dd, HH:mm:ss z yyyy", Locale.ENGLISH);

        /*Se non trova hero, lancia un'eccezione. Conta il numero di mani presenti
         * nella Hand History.
         */
        if((heronome = this.cercaHero()) == null)
            throw (new NotaHHException("The input file does not contain any hand."));
        int nMani = this.contaMani();
        Mano[] mani = new Mano[nMani];

        //creo il file reader e lo bufferizzo
        BufferedReader in = new BufferedReader(new FileReader(file));
/*
 * ciclo esterno che scorre ogni mano
 */
        for(int i = 0; i < nMani; i++ ){
            //inizializzo il board
            Carta[] board = {null, null, null, null, null};
            //inizializzo la coda delle azioni e il bottone
            coda = new LinkedList();
            bottone = 10;
            profit = 0;

            boolean hh = false;
            //scorre righe finché non trova quella contenente il numero di giocatori
            //legge la data
            do{
                if((riga = in.readLine()).startsWith("***** Hand History")){
                    hh = true;
                    riga = in.readLine();
                    
                    int ind = riga.indexOf("-");
                    try {
                        data = dateFormat.parse(riga.substring(ind + 2));
                    } catch (ParseException ex) {
                        Logger.getLogger(PPcashReader.class.getName()).log(Level.SEVERE, null, ex);
                    }
                    //se è la prima mano, legge il limite di gioco e quindi il bb
                    if(i == 0)
                        bb = Integer.parseInt(riga.substring(1, 3)) / 100.0;}//il limite di gioco/100}
            }while(!riga.startsWith("Total number"));
            
            if(hh == false){
                i--;
                continue;}
            
            if(riga.charAt(27) == '0'){//cioè se il tavolo è da 10
                //ottengo il numero di giocatori attivi
                nPl = Integer.parseInt(riga.substring(26,28));}
            else{
                nPl = Integer.parseInt(riga.substring(26,27));}

            listaPl = new Giocatore[nPl];

/*
 * ciclo interno per aggiungere i giocatori
 */
        boolean herofound;
        int j;
        double chips;
        Punto pt = null;

        //esce dal ciclo se hero è stato trovato e messo nella posizione
        //0 dell'array & se l'indice è uguale al numero di giocatori*/
        for(j = 1, herofound = false; herofound == false || j < nPl; j++){
            riga = in.readLine();
            boolean b = true;
            //conta la lunghezza del nome (cioè dove c'è lo spazio dopo)
            int n = 11;
            for(; b ; n++)
                if(riga.charAt(n) == ' ')
                    b = false;

            if(riga.charAt(6) == ':')
                nome = riga.substring(8,n-1);
            else
                nome = riga.substring(9,n-1);

            b = true;
            int k = n+3;
            for(; b ; k++)
                if(riga.charAt(k) == ' ')
                     b = false;

            //legge stack
            String s =(riga.substring(n+3, k-1));
            //devo togliere la virgola dalla stringa
            int nVirgole = 0; //contatore virgole
            String sChips = ""; //la stringa senza virgole
            char c;
            for(int h = 0; h < s.length(); h++){
                if((c = s.charAt(h)) == ',')
                    nVirgole++;
                else
                    sChips += Character.toString(c);
            }
            chips = Double.parseDouble(sChips);

            //se "nome" è uguale al nome di hero, mette il giocatore
            //nella posizione 0 dell'array
            if(!nome.equals(heronome)){
                 listaPl[j] = new Giocatore(chips, c1, c2, pt,false,
                         nome);
            }
            else{
                listaPl[0] = new Hero(chips, c1, c2, pt,false,
                        heronome , 0);
                hero = (Hero) listaPl[0];
                herofound = true;
                j--;}
        }
        /*
         * Legge chi paga i bui, e legge lo sb se è la prima mano e quindi non
         * è ancora stato inizializzato
         */
        do{
            riga = in.readLine();
            //se la riga non è di chat
            if(riga.contains("[") && !riga.contains(":")){
                start = riga.indexOf("[");
                end = riga.indexOf("]");
                if(riga.contains(" small")){
                    nome = riga.substring(0, start-19);
                    if(sb == 0)
                        sb = Double.parseDouble(riga.substring(start+2,end-3));
                    coda.offer(new Azione(Puntata.SMALL_BLIND, nome, sb));
                    if(heronome.equals(nome)){
                        
                        profit -= sb;}}
                else{
                    nome = riga.substring(0, start-17);
                    coda.offer(new Azione(Puntata.BIG_BLIND, nome, bb));
                    if(nome.equals(heronome))
                        profit -= bb;
                }}
            
        }while(!riga.startsWith("** Dealing down"));
/*
 * legge le HOLE CARDS di hero
 */
        riga = in.readLine();
        j = riga.indexOf("[");
        c1 = Carta.parseCarta(riga.substring(j+3,j+5));//legge le
        c2 = Carta.parseCarta(riga.substring(j+6,j+8));//HOLE CARDS
        listaPl[0].setCarte(c1,c2);

        int cont = 0;
        /*
         * ciclo che scorre le righe finché non arriva alla fine dell'azione della mano
         */
        while(!(riga = in.readLine()).contains(" show") || riga.contains(":")){
            //se la riga è di time banking, di chat, oppure perché un giocatore
            //ha lasciato il tavolo, vai alla prossima riga
            if(riga.contains(":") || riga.endsWith("hand.") || riga.endsWith("table."))
                continue;
            
            /*
             * Se la riga contiene il nome di hero aggiungo la sua azione alla coda,
             * e se ha foldato o è andato all-in imposto la sua action (vedi Hero).
             * Calcolo il profitto di hero in base all'importo delle puntate.
             * Inoltre se è il primo giro di puntate calcolo anche il bottone 
             * (Se hero si trova sul grande o piccolo buio, il valore sarà rispettivamente -2 o
             *  -1, se hero è sul bottone il valore sarà 0.)
             * 
             */
            if(riga.startsWith(heronome)){
                //se è il primo giro di puntate e bottone ha ancora il valore di default
                if(bottone == 10)
                    bottone = nPl - cont - 3;
                
                if(riga.contains(" folds")){
                         if(board[0] == null) //preflop
                            hero.setAction(-1);
                         else
                            if(board[3] == null)//flop
                                hero.setAction(-2);
                            else
                                if(board[4] == null)//turn
                                    hero.setAction(-3);
                                else
                                    hero.setAction(-4);//river
                         
                         coda.offer(new Azione(Puntata.FOLD, heronome, 0));}
                     
                else{
                        if(riga.contains(" all-In")){
                            if(board[0] == null) //preflop
                                hero.setAction(1);
                            else
                                if(board[3] == null)//flop
                                    hero.setAction(2);
                                else
                                    if(board[4] == null)//turn
                                        hero.setAction(3);
                            amount = hero.getChips();
                            profit -= amount;
                            coda.offer(new Azione(Puntata.ALLIN, heronome,amount));}
                        
                        else{
                            start = riga.indexOf("[");
                            end = riga.indexOf("]");
                            if(riga.contains(" calls")){
                                amount = Double.parseDouble(riga.substring(start+2,end-3));
                                profit -= amount;
                                coda.offer(new Azione(Puntata.CALL, heronome, amount));}
                            else{
                                if(riga.contains(" raise")){
                                    amount = Double.parseDouble(riga.substring(start+2,end-3));
                                    profit -= amount;
                                    coda.offer(new Azione(Puntata.RAISE, heronome, amount));}
                                else{
                                    if(riga.contains(" bet")){
                                        amount = Double.parseDouble(riga.substring(start+2,end-3));
                                        profit -= amount;
                                        coda.offer(new Azione(Puntata.BET, heronome, amount));
                                    }
                                    else
                                        coda.offer(new Azione(Puntata.CHECK, heronome, 0));
                                }}}}
                continue;
            }
            
            /*
             * Altrimenti il giocatore non è hero, aggiungi la sua azione
             * alla coda, se la riga non è della distribuzione di flop turn o river.
             */
            if(!riga.startsWith("** ")){
                if(bottone == 10)//se bottone ha ancora il valore di default
                    cont++;
                if(riga.contains(" folds")){
                        nome = riga.substring(0, riga.length() - 6);
                        coda.offer(new Azione(Puntata.FOLD,nome,0));
                    }
                    else{
                        start = riga.indexOf("[");
                        end = riga.indexOf("]");
                        if(riga.contains(" calls")){
                            nome = riga.substring(0, start - 7);
                            amount = Double.parseDouble(riga.substring(start+2,end-3));
                            coda.offer(new Azione(Puntata.CALL, nome, amount));
                        }
                        else{
                            if(riga.contains(" raise")){
                                nome = riga.substring(0, start - 8);
                                amount = Double.parseDouble(riga.substring(start+2,end-3));
                                coda.offer(new Azione(Puntata.RAISE, nome, amount));
                            }
                            else{
                                if(riga.contains(" all-In")){
                                    nome = riga.substring(0, start - 12);
                                    amount = Double.parseDouble(riga.substring(start+2,end-3));
                                    coda.offer(new Azione(Puntata.ALLIN, nome, amount));}
                                else{
                                    if(riga.contains(" bet")){
                                        nome = riga.substring(0, start - 5);
                                        amount = Double.parseDouble(riga.substring(start+2,end-3));
                                        coda.offer(new Azione(Puntata.BET, nome, amount));
                                    }
                                    nome = riga.substring(0, riga.length() - 7);
                                    coda.offer(new Azione(Puntata.CHECK, nome, 0));}}}}
                continue;
            }
            
   
            //legge le carte del flop
            if(riga.startsWith("** Dealing Flop")){
                coda.offer(new Azione(Puntata.FLOP,"",0));
                board[0] = Carta.parseCarta(riga.substring(21, 23));
                board[1] = Carta.parseCarta(riga.substring(25, 27));
                board[2] = Carta.parseCarta(riga.substring(29, 31));
                continue;
                                }
            //legge la carta del turn
            if(riga.startsWith("** Dealing Turn")){
                coda.offer(new Azione(Puntata.TURN,"",0));
                board[3] = Carta.parseCarta(riga.substring(21, 23));
                continue;
            }
            //legge la carta del river
            if(riga.startsWith("** Dealing River")){
                coda.offer(new Azione(Puntata.RIVER,"",0));
                board[4] = Carta.parseCarta(riga.substring(22, 24));
                continue;
            }
        }//fine primo while

        
        /*
         * Ciclo che scorre le righe finché non arriva in fondo alla mano.
         * Vengono letti i punti mostrati dai giocatori.
         */
        do{
            //controlla se non ci sono i due punti nella riga, per evitare
            //"interferenze" dovute alla chat
            if(riga.contains(" shows ") && !riga.contains(":")){
                int n = 1; //viene memorizzata la posizione del giocatore
                val1= null;
                val2= null;
                kicker= null;
                int l = riga.indexOf("[");
                c1 = Carta.parseCarta(riga.substring(l+2,l+4));
                c2 = Carta.parseCarta(riga.substring(l+6,l+8));

                boolean f = false;
                //il ciclo scorre l'array dei giocatori cercando quello a cui
                //corrisponde il nome all'inizio della stringa e gli assegna
                //le carte. (parte da 1 perché 0 è hero)
                for(; (f == false) && (listaPl.length > n); n++){//n=1
                    if(riga.startsWith(listaPl[n].getNome())){
                        listaPl[n].setCarte(c1, c2);
                        f = true;
                    }
                }
                l = l+10;//setta l'indice al char dopo la parentesi ]
            //dopo "shows" è indicato il punto corrispondente alla mano,
            //lo valuto con una serie di if-else e grazie al metodo parseValore
                //CARTA ALTA
                if(riga.substring(l, l+4).equals("high")){
                    val1 = ValoriCarte.parseValore(riga.substring(l+10,l+12));
                    pt = new Punto(Punteggi.CARTA_ALTA, val1, val2, kicker);
                    listaPl[n-1].setPunto(pt);
                    continue;
                }
                //COPPIA
                if(riga.substring(l, l+6).equals("a pair")){
                    val1 = ValoriCarte.parseValore(riga.substring(l+10,l+12));
                //cerco il kicker usando il metodo indexOf
                //se esiste "with" dopo l il metodo ritorna la posizione di
                //'w', quindi converto il kicker, altrimenti
                //il metodo indexOf ritorna -1
                    if((l = riga.indexOf("with", l)) != -1){
                       kicker = ValoriCarte.parseValore(riga.substring(l+5,l+7));
                    }
                    pt = new Punto(Punteggi.COPPIA, val1, val2, kicker);
                    listaPl[n-1].setPunto(pt);
                    continue;
                }
                //DOPPIA COPPIA
                if(riga.substring(l,l+3).equals("two")){
                    val1 = ValoriCarte.parseValore(riga.substring(l+11,l+13));
                    //per cercare l'altra coppia uso il metodo indexOf e vedo
                    //dove c'è "and"
                    l = riga.indexOf("and",l);
                    val2 = ValoriCarte.parseValore(riga.substring(l+4,l+6));
                    //cerco il kicker
                    if((l = riga.indexOf("with", l)) != -1){
                       kicker = ValoriCarte.parseValore(riga.substring(l+5,l+7));
                    }
                    pt = new Punto(Punteggi.DOPPIA_COPPIA, val1, val2, kicker);
                    listaPl[n-1].setPunto(pt);
                    continue;
                }
                //TRIS
                if(riga.substring(l, l+5).equals("three")){
                    val1 = ValoriCarte.parseValore(riga.substring(l+17,l+19));
                    //cerco il kicker
                    if((l = riga.indexOf("with", l)) != -1){
                       kicker = ValoriCarte.parseValore(riga.substring(l+5,l+7));
                    }
                    pt = new Punto(Punteggi.TRIS, val1, val2, kicker);
                    listaPl[n-1].setPunto(pt);
                    continue;
                }
                //SCALA
                //memorizza solo il valore più alto della scala
                if(riga.substring(l+2, l+11).equals("straight,")){
                    l = riga.indexOf("to", l);
                    val1 = ValoriCarte.parseValore(riga.substring(l+3,l+5));
                    pt = new Punto(Punteggi.SCALA, val1, val2, kicker);
                    listaPl[n-1].setPunto(pt);
                    continue;
                }
                //COLORE
                if(riga.substring(l, l+7).equals("a flush")){
                    val1 = ValoriCarte.parseValore(riga.substring(l+9,l+11));
                    pt = new Punto(Punteggi.COLORE, val1, val2, kicker);
                    listaPl[n-1].setPunto(pt);
                    continue;
                }
                //FULL
                if(riga.substring(l, l+6).equals("a full")){
                    val1 = ValoriCarte.parseValore(riga.substring(l+14,l+16));
                    //per cercare il secondo valore cerco l'indice di "of"
                    l = riga.indexOf("of", l);
                    val2 = ValoriCarte.parseValore(riga.substring(l+3,l+5));
                    pt = new Punto(Punteggi.FULL, val1, val2, kicker);
                    listaPl[n-1].setPunto(pt);
                    continue;
                }
                //SCALA COLORE
                if(riga.substring(l+2, l+10).equals("straight")){
                    val1 = ValoriCarte.parseValore(riga.substring(l+18,l+20));
                    pt = new Punto(Punteggi.SCALA_COLORE, val1, val2, kicker);
                    listaPl[n-1].setPunto(pt);
                    continue;
                }
                //POKER
                if(riga.substring(l, l+4).equals("four")){
                    val1 = ValoriCarte.parseValore(riga.substring(l+16,l+18));
                    //cerco un improbabilissimo kicker
                    if((l = riga.indexOf("with", l)) != -1){
                       kicker = ValoriCarte.parseValore(riga.substring(l+5,l+7));
                    }
                    pt = new Punto(Punteggi.POKER, val1, val2, kicker);
                    listaPl[n-1].setPunto(pt);
                    continue;
                }
                //SCALA REALE
                if(riga.substring(l, l+5).equals("royal")){
                    pt = new Punto(Punteggi.SCALA_REALE, val1, val2, kicker);
                    listaPl[n-1].setPunto(pt);
                    continue;
                }

            }
            /*
             * Se hero non ha foldato, vengono settati i vincitori
             */
            if(riga.contains(" wins") && hero.getAction() >= 0){
                if(riga.contains(heronome)){
                    start = riga.indexOf(" ") + 7;
                    end = riga.indexOf(" ", start);
                    profit += Double.parseDouble(riga.substring(start,end));
                }
                else{
                    boolean f = false;
                    //cerca il nome del vincitore nell'array 
                    for(int n = 0; (f == false) && (listaPl.length > n); n++){
                        if(riga.startsWith(listaPl[n].getNome())){
                            listaPl[n].setWinner();
                            f = true;}
                        }
                    }
                }

        }while((riga = in.readLine()) != null && !riga.equals(""));

        
        
        mani[i] = new ManoCash(board, listaPl, coda, bb, bottone, profit, data);
        }


        in.close();
        return mani;
    }








    /*Scorre il file finché non trova una riga che cominci per "Dealt to",
       * al quale segue il nome di hero. Restituisce il nome
       */
      private String cercaHero() throws FileNotFoundException, IOException{
        BufferedReader in = new BufferedReader(new FileReader(file));
        String riga = null;
        boolean found = false;

        while(((riga = in.readLine()) != null) && (found == false)){
            if(!riga.equals("")){//altrimenti se la riga è vuota da errore
                if((riga.substring(0,8)).equals("Dealt to")){
                    found = true;
                    //conta la lunghezza del nome (cioè cerca dov'è lo spazio dopo)
                    for(int i = 12; ; i++)
                        if(riga.charAt(i) == ' '){
                            in.close();
                            return riga.substring(9, i);
                        }

                }
            }
        }
        return null;
    }

      /*
     * Conta il numero di mani presenti nella Hand History.
     */
    private int contaMani() throws FileNotFoundException, IOException{
        int cont = 0; 

        //creo il file reader e lo bufferizzo
        BufferedReader in = new BufferedReader(new FileReader(file));
        String riga;

        while((riga = in.readLine()) != null){
            if( riga.startsWith("***** Hand History"))
                cont++;
            }
        in.close();

        
        return cont;
        }

    
}
