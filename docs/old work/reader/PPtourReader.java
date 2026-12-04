package com.reader;

import com.basic.Punteggi;
import com.basic.Punto;
import com.basic.ValoriCarte;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.LinkedList;
import java.util.Queue;
import com.basic.Carta;
import com.exceptions.NotaHHException;
import com.basic.Azione;
import com.basic.Giocatore;
import com.basic.Hero;
import com.basic.Mano;
import com.basic.ManoTour;

/*
 * IMPORTANTE: LA CLASSE NON IMPORTA ANCORA LE AZIONI DEI GIOCATORI E LA DATA
 * 
 * 
 * 
 * 
 * 
 * 
 * 
 * 
 * 
 * 
 * 
 * 
 * 
 * 
 * 
 * 
 */
public class PPtourReader implements Reader {
        
    private File file;


    /**
     * Crea un nuovo reader per il file dato come argomento.
     */
    public PPtourReader(File file){
        this.file = file;
    }

    /**
     * Il metodo <code>read</code> riceve in input una hand history di Party Poker
     * e ritorna una LinkedList di {@link Mano}. Legge il numero di giocatori attivi,
     * nome, chips, hole cards, punto di ogni giocatore e se questo ha vinto la mano.
     * Inoltre per hero (posizione 0 nell'array di giocatori della mano) legge
     * anche l'azione compiuta (cioè se ha foldato o se è andato all in e
    * quando) e la posizione rispetto al bottone (campo di Mano). Calcola inoltre
    * la media di chips per giocatore (campo di Mano).
     * @return una lista di mani contenente tutte le mani della hand history.
     * @throws FileNotFoundException
     * @throws IOException
     * @throws NotaHHException se il file non contiene mani e qunidi non è una
     * hand history.
     */
    public Mano[] read() throws FileNotFoundException, IOException, NotaHHException{

        //VARIABILI LOCALI
        String heronome; //la stringa che contiene il nome di hero
        Carta c1 = null;
        Carta c2 = null;
        ValoriCarte val1 = null;
        ValoriCarte val2 = null;
        ValoriCarte kicker = null;
        String riga;
        Giocatore[] listaPl = null;
        int action;
        boolean first = true; //true se è non si è ancora letta la prima mano
        Hero hero = null;
        int bottone = 0; //la posizione del bottone
        int avg = 0; //la media delle chips
        int blinds = 0; //i bui (bb+sb+antes)
        Queue<Azione> coda;

        if((heronome = this.cercaHero()) == null)
            throw (new NotaHHException("The input file does not contain any hand."));
        int nMani = this.contaMani();
        Mano[] mani = new Mano[nMani];

        //creo il file reader e lo bufferizzo
        BufferedReader in = new BufferedReader(new FileReader(file));

        //ciclo esterno che scorre ogni mano
        for(int i = 0; i < nMani; i++ ){
          Carta[] board = {null, null, null, null, null};
          coda = new LinkedList();
          avg = 0;
            //ciclo interno che scorre ogni riga
            while((riga = in.readLine()) != null){



                if( riga.equals(""))//se la riga letta è vuota, esci dal while
                                    //e aumenta l'indice della mano
                    break;

/*leggo il numero di giocatori attivi, i loro nomi e le loro chips*/
                if(riga.startsWith("Total number ")){
                    int nPl = 0;
                    if(riga.charAt(27) == '0'){
                        //ottengo il numero di giocatori attivi
                        nPl = Integer.parseInt(riga.substring(26,28));}
                    else{
                        nPl = Integer.parseInt(riga.substring(26,27));}
                    listaPl = new Giocatore[nPl];
                    //leggo i nomi dei giocatori e le loro chips
                    int chips = 0;
                    String nome = null;
                    Punto pt = null;
                    boolean herofound;
                    int j;
                    action = 0;

/*ciclo interno per aggiungere i giocatori
                    //esce dal ciclo se l'eroe è stato trovato e messo nella posizione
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

                        String s =(riga.substring(n+2, k-1));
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
                        chips = Integer.parseInt(sChips);
                        avg += chips;//alla fine del ciclo la divide per il nPl

                        //se "nome" è uguale al nome di hero, mette il giocatore
                        //nella posizione 0 dell'array
                        if(!nome.equals(heronome)){
                             listaPl[j] = new Giocatore(chips, c1, c2, pt,false,
                                     nome);
                        }
                        else{
                            listaPl[0] = new Hero(chips, c1, c2, pt,false,
                                    heronome , action);
                            hero = (Hero) listaPl[0];
                            herofound = true;
                            j--;}
                    }
                    avg = avg / nPl;
                    riga = in.readLine(); //legge la riga con i bui
                    riga = in.readLine();
                    int h = riga.indexOf('(', 5);
                    int l = riga.indexOf('/', h);
                    int m = riga.indexOf(')', l );
                    int n = riga.indexOf('-', h);//ritorna -1 se non c'è
                    blinds = Integer.parseInt(riga.substring(h+1, l));
                    //se la riga contiene un trattino ci sono anche le ante
                    if(n != -1){
                        blinds += Integer.parseInt(riga.substring(l+1, n-1));
                        blinds += Integer.parseInt(riga.substring(n+1, m)) * nPl;
                    }
                    else
                        blinds += (Integer.parseInt(riga.substring(l+1, m)));

/*se non ci sono le ante la prossima riga sarà "** Dealing down cards **", seguito
 * dalle carte di hero, altrimenti la prossima riga conterrà "nome_giocatore"
 * posts x ante. Nel primo caso salta una riga, legge le carte di hero e poi conta
 * in quanti parlano prima di hero e in base a ciò determina la sua posizione
 * rispetto a btn. Nel secondo caso salta le righe delle
 * ante e poi legge le HOLE CARDS.
 */
                   if((riga = in.readLine()).equals("** Dealing down cards **")){
                       riga = in.readLine();//salta una riga
                       l = riga.indexOf("[");
                    c1 = Carta.parseCarta(riga.substring(l+3,l+5));//legge le
                    c2 = Carta.parseCarta(riga.substring(l+6,l+8));//HOLE CARDS
                    listaPl[0].setCarte(c1,c2);
                    

                    boolean bo = false;
                    riga = in.readLine();//salta una riga
                    for(l = 0; bo == false && l<listaPl.length;l++){

                         if(!riga.contains(":") && !riga.endsWith("hand.")){//se la riga non è di chat
                            if(riga.startsWith(heronome)){//e non contiene il time banking
                                 bo = true;
                                 if(riga.contains(" folds"))
                                     hero.setAction(-1);
                                 else{
                                    if(riga.contains(" all-In"))
                                        hero.setAction(1);}}
                             else
                                 riga = in.readLine();//salta una riga
                    }
                        else{//diminuisci il contatore e vai alla riga successiva
                            l--;
                            riga=in.readLine();
                        }

                   
                   }
                     bottone = nPl - l - 2; //è una "l", non un 1....
                    }
                   else{
                        riga=in.readLine();
                    while(!riga.startsWith("Dealt to"))
                        riga=in.readLine();
                    l = riga.indexOf("[");
                    c1 = Carta.parseCarta(riga.substring(l+3,l+5));
                    c2 = Carta.parseCarta(riga.substring(l+6,l+8));
                    listaPl[0].setCarte(c1,c2);

                     boolean bo = false;
                    riga = in.readLine();//salta una riga
                    
                    for(l = 0; bo == false && l<listaPl.length;l++){
                        
                         if(!riga.contains(":") && !riga.endsWith("hand.")){//se la riga non è di chat
                            if(riga.startsWith(heronome)){//e non contiene il time banking
                                 bo = true;
                                 if(riga.contains(" folds"))
                                     hero.setAction(-1);
                                    else{
                                    if(riga.contains(" all-In"))
                                        hero.setAction(1);}}
                             else
                                 riga = in.readLine();//salta una riga
                    }
                        else{
                            l--;
                            riga=in.readLine();
                        }
                         
                   }
                    bottone = nPl - l - 2;
                   }
                    
                }
//verifico se hero folda
                if(riga.startsWith(heronome + " folds") && hero.getAction()!=-1
                        && hero.getAction()!=1){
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

                }
//verifico se hero è all in
                if(riga.startsWith(heronome + " is all-In")){
                    if(board[0] == null) //preflop
                        hero.setAction(1);
                    else
                        if(board[3] == null)//flop
                            hero.setAction(2);
                        else
                            if(board[4] == null)//turn
                                hero.setAction(3);
                }
                //legge le carte del flop
                if(riga.startsWith("** Dealing Flop")){
                    board[0] = Carta.parseCarta(riga.substring(21, 23));
                    board[1] = Carta.parseCarta(riga.substring(25, 27));
                    board[2] = Carta.parseCarta(riga.substring(29, 31));
                    continue;
                                    }
                //legge la carta del turn
                if(riga.startsWith("** Dealing Turn")){
                    board[3] = Carta.parseCarta(riga.substring(21, 23));
                    continue;
                }
                //legge la carta del river
                if(riga.startsWith("** Dealing River")){
                    board[4] = Carta.parseCarta(riga.substring(22, 24));
                    continue;
                }

                //legge le carte mostrate dai giocatori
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
                        Punto pt = new Punto(Punteggi.CARTA_ALTA, val1, val2, kicker);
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
                        Punto pt = new Punto(Punteggi.COPPIA, val1, val2, kicker);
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
                        Punto pt = new Punto(Punteggi.DOPPIA_COPPIA, val1, val2, kicker);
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
                        Punto pt = new Punto(Punteggi.TRIS, val1, val2, kicker);
                        listaPl[n-1].setPunto(pt);
                        continue;
                    }
                    //SCALA
                    //memorizza solo il valore più alto della scala
                    if(riga.substring(l+2, l+11).equals("straight,")){
                        l = riga.indexOf("to", l);
                        val1 = ValoriCarte.parseValore(riga.substring(l+3,l+5));
                        Punto pt = new Punto(Punteggi.SCALA, val1, val2, kicker);
                        listaPl[n-1].setPunto(pt);
                        continue;
                    }
                    //COLORE
                    if(riga.substring(l, l+7).equals("a flush")){
                        val1 = ValoriCarte.parseValore(riga.substring(l+9,l+11));
                        Punto pt = new Punto(Punteggi.COLORE, val1, val2, kicker);
                        listaPl[n-1].setPunto(pt);
                        continue;
                    }
                    //FULL
                    if(riga.substring(l, l+6).equals("a full")){
                        val1 = ValoriCarte.parseValore(riga.substring(l+14,l+16));
                        //per cercare il secondo valore cerco l'indice di "of"
                        l = riga.indexOf("of", l);
                        val2 = ValoriCarte.parseValore(riga.substring(l+3,l+5));
                        Punto pt = new Punto(Punteggi.FULL, val1, val2, kicker);
                        listaPl[n-1].setPunto(pt);
                        continue;
                    }
                    //SCALA COLORE
                    if(riga.substring(l+2, l+10).equals("straight")){
                        val1 = ValoriCarte.parseValore(riga.substring(l+18,l+20));
                        Punto pt = new Punto(Punteggi.SCALA_COLORE, val1, val2, kicker);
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
                        Punto pt = new Punto(Punteggi.POKER, val1, val2, kicker);
                        listaPl[n-1].setPunto(pt);
                        continue;
                    }
                    //SCALA REALE
                    if(riga.substring(l, l+5).equals("royal")){
                        Punto pt = new Punto(Punteggi.SCALA_REALE, val1, val2, kicker);
                        listaPl[n-1].setPunto(pt);
                        continue;
                    }

                }
                if(riga.contains("wins")){
                    boolean f = false;
                    //il ciclo scorre l'array dei giocatori cercando quello a cui
                    //corrisponde il nome all'inizio della stringa e lo setta
                    //come vincitore
                    for(int n = 0; (f == false) && (listaPl.length > n); n++){
                        if(riga.startsWith(listaPl[n].getNome())){
                            listaPl[n].setWinner();
                            f = true;
                        }
                    }
                }
            }
            //all'inizio del file c'è una riga vuota, ignora questa iterazione
            //e setta l'indice i a -1 in modo che verrà incrementato a 0
           if(first){
               first = false;
               i = -1;
               continue;
           }

           mani[i] = new ManoTour(board, listaPl, coda, avg, blinds, bottone, null);
        }

        return mani;
    }






    /*
     * Conta il numero di mani presenti nella Hand History.
     */
    private int contaMani() throws FileNotFoundException, IOException{
        int cont = 0; //contatore, viene aumentato quando la stringa letta è vuota
                      //(ogni mano è preceduta da una stringa vuota)
       
        //creo il file reader e lo bufferizzo
        BufferedReader in = new BufferedReader(new FileReader(file));
        String riga;

        while((riga = in.readLine()) != null){
            if( riga.equals(""))
                cont++;
            }
        in.close();
           
           return cont;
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
    }