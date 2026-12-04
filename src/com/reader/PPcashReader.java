package com.reader;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Date;
import java.util.Locale;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.LinkedList;
import java.util.logging.Level;
import java.util.logging.Logger;
import com.basic.Card;
import com.exceptions.CardFormatException;
import com.exceptions.NotaHHException;
import com.basic.Alias;
import com.basic.Azione;
import com.basic.Player;
import com.basic.PlayerStreet;
import com.basic.Mano;
import com.basic.ManoCash;
import com.basic.PokerRoom;
import com.basic.PokerHand;
import com.basic.Street;
import com.basic.TipoAzione;
import com.basic.Valuta;
import com.calculator.HandCalculator;



/**
 * Lettore di hand history per partite cash game di Party Poker.
 * @version 1.0.1
 * lettura rake
 * @author alex
 *
 */
public class PPcashReader extends Reader {

    private File file;
    private static SimpleDateFormat dateFormat = 
    		new SimpleDateFormat("E, MMMMM dd, HH:mm:ss z yyyy",Locale.ENGLISH);
    private Alias alias;
    
    
    private Player[] listaPl;//array contenente i giocatori per ogni mano
    private Street street;//la street che sta venendo letta
    
    

    
    
    /**
     * Crea un nuovo reader per il file dato come argomento.
     */
    public PPcashReader(File file){
        this.file = file;
    }

    
    
    
    
    public LinkedList<Mano> read() throws FileNotFoundException, IOException, NotaHHException{

    	
        String heronome; //la stringa che contiene il nome di hero
        String riga;
        int nPl; //numero di giocatori attivi
        Card c1 = null, c2 = null;
        double bb = 0; //il big blind
        double sb = 0; //lo small blind
        double profit; //il profitto della mano
        int bottone; //la posizione di hero rispetto al bottone
        String nome;
        double amount = 0;
        int start, end;
        Date data = null;
        int heroAction;
        LinkedList<Street> listaStreets;
        boolean firstHand = true;
        ManoCash nuovaMano;
        int seats = 0, seat;
        long numMano = 0;
        
        //variabili per calcolare la rake
        boolean lastBetCalled;
        boolean lastRaiseCalled = false;
        double totInvest;
        double heroInvest;
        double potWon;
        double amountLastBet;
        double amountNotCalledLastRaise;
        boolean lastBetIsHero = false;
        double highestStackAllin;
        boolean bothBlinds;
        
        
        /*Se non trova hero, lancia un'eccezione. Conta il numero di mani presenti
         * nella Hand History.
         */
        if((heronome = this.cercaHero()) == null)
            throw (new NotaHHException("The input file does not contain any hand."));
        if(alias == null)
        	throw new NotaHHException("No currency found for the input hand history.");
        
        LinkedList<Mano> mani = new LinkedList<Mano>();
        
        //creo il reader e lo bufferizzo
        FileInputStream fis = new FileInputStream(file);
        InputStreamReader isr = new InputStreamReader(fis, "UTF-8"); 
        BufferedReader in = new BufferedReader(isr);
        
        
		/*
		 * ciclo esterno che scorre ogni mano
		 */
        while(in.readLine() != null){
            //inizializzo il board
            Card[] board = {null, null, null, null, null};
            //inizializzo la coda delle azioni e il bottone
            bottone = 10;
            profit = 0;
            heroAction = 0;
            listaStreets = new LinkedList<Street>();
            street = null;
            totInvest = 0;
            heroInvest = 0;
            lastBetCalled = true;
            lastRaiseCalled = true;
            boolean hh = false;
            potWon = 0;
            amountNotCalledLastRaise = 0;
            highestStackAllin = 0;
            bothBlinds = false;
            
            
            //scorre righe finché non trova quella contenente il numero di giocatori
            //legge la data
            do{
                if((riga = in.readLine()).startsWith("***** Hand History")){
                    hh = true;
                    
                    riga = riga.substring(28);
                    end = riga.indexOf('*');
                    numMano = Long.parseLong(riga.substring(0, end - 1));
                    
                    riga = in.readLine();
                    
                    int ind = riga.indexOf("-");
                    try {
                        data = dateFormat.parse(riga.substring(ind + 2));
                    } catch (ParseException ex) {
                        Logger.getLogger(PPcashReader.class.getName()).log(Level.SEVERE, null, ex);
                    }
                    
                    
                    //se è la prima mano, legge il limite di gioco, bb e seats
                    //e se è una partita a soldi finti, lancia eccezione
                    if(firstHand){
                    	String temp = riga.substring(1, riga.indexOf(' '));
                    	temp.replace(",", "");
                        bb = Integer.parseInt(temp) / 100.0;
                        riga = in.readLine();
                	}
                    
                    
                    }//il limite di gioco/100}
                
            amountLastBet = bb;
            
            }while(!riga.startsWith("Total number"));
            
            if(hh == false){
                continue;}
            
            //ottengo il numero di posti a sedere
            if(firstHand == true){
            	if(riga.length() >= 31 && (riga.charAt(29) == '0' 
            			|| riga.charAt(30) == '0')){//10-seat
                    seats = 10;}
                else{
                	String temp = riga.substring(28, 29);
                	temp.replace(",", "");
                    seats = Integer.parseInt(temp);
                }
            }
            
            if(riga.charAt(27) == '0'){//10 giocatori
                //ottengo il numero di giocatori attivi
            	String temp = riga.substring(26, 28);
            	temp.replace(",", "");
                nPl = Integer.parseInt(temp);
            }
            else{
            	String temp = riga.substring(26, 27);
            	temp.replace(",", "");
                nPl = Integer.parseInt(temp);
            }

            listaPl = new Player[nPl];

		/*
		 * ciclo interno per aggiungere i giocatori
		 */
        boolean herofound;
        int j;
        double chips;
        PokerHand pt = null;

        //esce dal ciclo se hero è stato trovato e messo nella posizione
        //0 dell'array & se l'indice è uguale al numero di giocatori*/
        for(j = 1, herofound = false; herofound == false || j < nPl; j++){
        	riga = in.readLine();

        	if(riga.charAt(6) == ':')
            	seat = Character.getNumericValue(riga.charAt(5));
            else
                seat = 10;
        	
            start = riga.indexOf('(');
            end = riga.indexOf(')');

            if(riga.charAt(6) == ':')
                nome = riga.substring(8, start-1);
            else
                nome = riga.substring(9, start-1);

            //legge stack
            String stack = riga.substring(start + 3, end - 4);
            stack  = stack.replaceAll(",", "");
            
            chips = Double.parseDouble(stack);

            //se "nome" è uguale al nome di hero, mette il giocatore
            //nella posizione 0 dell'array
            if(!nome.equals(heronome)){
                 listaPl[j] = new Player(chips, null, null, pt,false, nome, seat);
            }
            else{
            	listaPl[0] = new Player(chips, null, null, pt,false, nome, seat);
            	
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
                	street = new Street(Street.PREFLOP, listaPl);
                	listaStreets.add(street);
                	
                    nome = riga.substring(0, start-19);
                    if(sb == 0)
                        sb = Double.parseDouble(riga.substring(start+2,end-3));
                    addActionToPlayer(nome, TipoAzione.SMALL_BLIND, sb, street, listaPl);
                    bothBlinds = true;
                    totInvest += sb;
                    
                    if(heronome.equals(nome)){
                        heroInvest += sb;
                        profit -= sb;
                        bottone = -1;
                        }
                    }
                else{
                	//se non c'è lo sb, crea la street
                	if(street == null){
                		street = new Street(Street.PREFLOP, listaPl);
                    	listaStreets.add(street);
                	}
                	
                    nome = riga.substring(0, start-17);
                    addActionToPlayer(nome, TipoAzione.BIG_BLIND, bb, street, listaPl);
                    totInvest += bb;
                    
                    if(nome.equals(heronome)){
                    	heroInvest += bb;
                        profit -= bb;
                        bottone = -2;
                    }
                }
            }
            
        }while(!riga.startsWith("Dealt to"));
        
        
		/*
		 * legge le HOLE CARDS di hero
	 	*/
        j = riga.indexOf("[");
        c1 = Card.parseCarta(riga.substring(j+3,j+5));//legge le
        c2 = Card.parseCarta(riga.substring(j+6,j+8));//HOLE CARDS
        listaPl[0].setCards(c1,c2);
        
        int contPosizione;
        
        if(bothBlinds == true){
        	contPosizione = listaPl.length - 3;
        }
        else
        	contPosizione = listaPl.length - 2;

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
            	
            	//se è il primo giro di puntate, imposta la posizione di hero
            	if(bottone == 10)
            		bottone = contPosizione;
                
                if(riga.contains(" folds")){
                         if(board[0] == null) //preflop
                            heroAction = -1;
                         else
                            if(board[3] == null)//flop
                               heroAction = -2;
                            else
                                if(board[4] == null)//turn
                                	heroAction = -3;
                                else
                                	heroAction = -4;//river
                         
                         addActionToPlayer(heronome, TipoAzione.FOLD, 0, street, listaPl);
                         }
                     
                else{
                        if(riga.contains(" all-In")){
                        	start = riga.indexOf("[");
                            end = riga.indexOf("]");
                            String s = riga.substring(start+2,end-3);
                        	s.replace(",", "");
                            amount = Double.parseDouble(s);
                            
                            if(board[0] == null) //preflop
                            	heroAction = 1;
                            else
                                if(board[3] == null)//flop
                                	heroAction = 2;
                                else
                                    if(board[4] == null)//turn
                                    	heroAction = 3;
                                    else
                                    	heroAction = 4;
                            
                            profit -= amount;
                            addActionToPlayer(heronome, TipoAzione.ALLIN, amount, street, listaPl);
                            
                            
                            if(amountLastBet == 0){//se non c'è ancora stata una bet
                            	lastBetCalled = false;
                                amountLastBet = amount;
                                lastBetIsHero = true;
                                highestStackAllin = amount;
                            }
                            //se l'all-in segue una bet ma non un raise
                            else if(amountLastBet != 0 && amountNotCalledLastRaise == 0){
                            	if(amount >= amountLastBet){
                            		lastRaiseCalled = false;
                            		lastBetCalled = true;
                            		amountNotCalledLastRaise = amount - amountLastBet;
                            		amountLastBet = amount;
                            		highestStackAllin = listaPl[0].getChips();
                            		lastBetIsHero = true;
                            	}
                            	else{
                            		lastRaiseCalled = false;
                            		lastBetCalled = true;
                					amountNotCalledLastRaise = amountLastBet - amount;
                            	}
                            }
                            //l'all-in segue un altro all-in
                            else if(highestStackAllin != 0){
                            	double stack = listaPl[0].getChips();
                            	if(stack >= highestStackAllin){
                            		lastRaiseCalled = false;
                            		lastBetCalled = true;
                            		amountNotCalledLastRaise = stack - highestStackAllin;
                            		amountLastBet = amount;
                            		lastBetIsHero = true;
                            	}
                            	else{
                            		lastRaiseCalled = false;
                    				lastBetCalled = true;
                    				double temp = highestStackAllin - stack;
                    				if(temp < amountNotCalledLastRaise)
                    					amountNotCalledLastRaise = temp;
                            	}
                            }
                            //altrimenti segue un raise
                            else{

                            	double investAllin = 0, investLastRaiser = 0, chip, temp;
                            	boolean lastRaiserFound = false;
                            	for(PlayerStreet g : street.getGiocatori()){
                            		temp = 0;
                            		if(g.getName().equals(heronome)){
                            			for(Azione act : g.getActions())
                            				investAllin += act.getChips();
                            		}
                            		else{
                            			for(Azione act : g.getActions()){
                            				chip = act.getChips();
                            				temp += chip;
                            				if(lastRaiserFound == false && chip == amountLastBet)
                            					lastRaiserFound = true;
                            			}
                            			if(lastRaiserFound = true)
                            				investLastRaiser = temp;
                            		}
                            	}


                            	if(investAllin >= investLastRaiser){
                            		lastBetIsHero = true;
                            		lastRaiseCalled = false;
                            		lastBetCalled = true;
                            		amountNotCalledLastRaise = investAllin - investLastRaiser;
                            		amountLastBet = amount;
                            		highestStackAllin = listaPl[0].getChips();
                            	}
                            	else{
                            		lastRaiseCalled = false;
                            		lastBetCalled = true;
                            		temp = investLastRaiser - investAllin;
                            		if(temp < amountNotCalledLastRaise)
                            			amountNotCalledLastRaise = temp;
                            	}
                            }
                        }
                        else{
                            start = riga.indexOf("[");
                            end = riga.indexOf("]");
                            if(riga.contains(" calls")){
                            	String s = riga.substring(start+2,end-3);
                            	s.replace(",", "");
                                amount = Double.parseDouble(s);
                                profit -= amount;
                                addActionToPlayer(heronome, TipoAzione.CALL, amount, street, listaPl);
                                
                                lastBetCalled = true;
                                lastRaiseCalled = true;
                                highestStackAllin = 0;
                                }
                        else if(riga.contains(" raise")){
	                        	String s = riga.substring(start+2,end-3);
	                        	s.replace(",", "");
	                            amount = Double.parseDouble(s);
                                profit -= amount;
                                addActionToPlayer(heronome, TipoAzione.RAISE, amount, street, listaPl);
                                
                                lastRaiseCalled = false;
                                lastBetCalled = true;
                                lastBetIsHero = true;
                                amountNotCalledLastRaise = amount - amountLastBet;
                                amountLastBet = amount;
                                highestStackAllin = 0;
                                }
                        else if(riga.contains(" bet")){
	                        	String s = riga.substring(start+2,end-3);
	                        	s.replace(",", "");
	                            amount = Double.parseDouble(s);
                                profit -= amount;
                                addActionToPlayer(heronome, TipoAzione.BET, amount, street, listaPl);
                                
                                lastBetCalled = false;
                                lastBetIsHero = true;
                                amountLastBet = amount;
                                highestStackAllin = 0;
                            }
                        else if(riga.contains(" check")){
                        	amount = 0;
                        	addActionToPlayer(heronome, TipoAzione.CHECK, 0, street, listaPl);
                        }
                    }
                        
                    	heroInvest += amount;
                    	totInvest += amount;
                        
                }
                continue;
            }
            
            
            /*
             * Altrimenti il giocatore non è hero, aggiungi la sua azione
             * alla coda, se la riga non è della distribuzione di flop turn o river.
             */
            else if(!riga.startsWith("** ")){
            	if(bottone == 10)//se bottone ha ancora il valore di default
                    contPosizione--;
            	
                if(riga.contains(" folds")){
                        nome = riga.substring(0, riga.length() - 6);
                        addActionToPlayer(nome, TipoAzione.FOLD, 0, street, listaPl);
                    }
                    else{
                        start = riga.indexOf("[");
                        end = riga.indexOf("]");
                        if(riga.contains(" calls")){
                            nome = riga.substring(0, start - 7);
                            String s = riga.substring(start+2,end-3);
                        	s.replace(",", "");
                            amount = Double.parseDouble(s);
                            addActionToPlayer(nome, TipoAzione.CALL, amount, street, listaPl);
                            
                            lastBetCalled = true;
                            lastRaiseCalled = true;
                            highestStackAllin = 0;
                        }
                        else if(riga.contains(" raise")){
                                nome = riga.substring(0, start - 8);
                                String s = riga.substring(start+2,end-3);
                            	s.replace(",", "");
                                amount = Double.parseDouble(s);
                                addActionToPlayer(nome, TipoAzione.RAISE, amount, street, listaPl);
                                
                                lastRaiseCalled = false;
                                lastBetIsHero = false;
                                lastBetCalled = true;
                                amountNotCalledLastRaise = amount - amountLastBet;
                                amountLastBet = amount;
                                highestStackAllin = 0;
                            }
                        else if(riga.contains(" all-In")){
                                nome = riga.substring(0, start - 12);
                                String s = riga.substring(start+2,end-3);
                            	s.replace(",", "");
                                amount = Double.parseDouble(s);
                                addActionToPlayer(nome, TipoAzione.ALLIN, amount, street, listaPl);
                                
                                
                                
                                if(amountLastBet == 0){//se non c'è ancora stata una bet
                                	lastBetCalled = false;
                                    amountLastBet = amount;
                                    lastBetIsHero = false;
                                    highestStackAllin = amount;
                                }
                                //se l'all-in segue una bet ma non un raise
                                else if(amountLastBet != 0 && amountNotCalledLastRaise == 0){
                                	if(amount >= amountLastBet){
                                		lastRaiseCalled = false;
                                		lastBetCalled = true;
                                		amountNotCalledLastRaise = amount - amountLastBet;
                                		amountLastBet = amount;
                                		highestStackAllin = listaPl[indexOfPlayer(nome)].getChips();
                                		lastBetIsHero = false;
                                	}
                                	else{
                                		lastRaiseCalled = false;
                                		lastBetCalled = true;
                    					amountNotCalledLastRaise = amountLastBet - amount;
                                	}
                                }
                                //l'all-in segue un altro all-in
                                else if(highestStackAllin != 0){
                                	double stack = listaPl[0].getChips();
                                	if(stack >= highestStackAllin){
                                		lastRaiseCalled = false;
                                		lastBetCalled = true;
                                		amountNotCalledLastRaise = stack - highestStackAllin;
                                		amountLastBet = amount;
                                		lastBetIsHero = false;
                                	}
                                	else{
                                		lastRaiseCalled = false;
                        				lastBetCalled = true;
                        				double temp = highestStackAllin - stack;
                        				if(temp < amountNotCalledLastRaise)
                        					amountNotCalledLastRaise = temp;
                                	}
                                }
                                //altrimenti segue un raise
                                else{

                                	double investAllin = 0, investLastRaiser = 0, chip, temp;
                                	boolean lastRaiserFound = false;
                                	for(PlayerStreet g : street.getGiocatori()){
                                		temp = 0;
                                		if(g.getName().equals(nome)){
                                			for(Azione act : g.getActions())
                                				investAllin += act.getChips();
                                		}
                                		else{
                                			for(Azione act : g.getActions()){
                                				chip = act.getChips();
                                				temp += chip;
                                				if(lastRaiserFound == false && chip == amountLastBet)
                                					lastRaiserFound = true;
                                			}
                                			if(lastRaiserFound = true)
                                				investLastRaiser = temp;
                                		}
                                	}


                                	if(investAllin >= investLastRaiser){
                                		lastRaiseCalled = false;
                                		lastBetCalled = true;
                                		amountNotCalledLastRaise = investAllin - investLastRaiser;
                                		amountLastBet = amount;
                                		highestStackAllin = listaPl[indexOfPlayer(nome)].getChips();
                                		lastBetIsHero = false;
                                	}
                                	else{
                                		lastRaiseCalled = false;
                                		lastBetCalled = true;
                                		temp = investLastRaiser - investAllin;
                                		if(temp < amountNotCalledLastRaise)
                                			amountNotCalledLastRaise = temp;
                                	}
                                }
                        }
                        else if(riga.contains(" bet")){
                                nome = riga.substring(0, start - 6);
                                String s = riga.substring(start+2,end-3);
                            	s.replace(",", "");
                                amount = Double.parseDouble(s);
                                addActionToPlayer(nome, TipoAzione.BET, amount, street, listaPl);
                                lastBetCalled = false;
                                lastBetIsHero = false;
                                amountLastBet = amount;
                                highestStackAllin = 0;
                            }
                        else if(riga.contains(" check")){
                                nome = riga.substring(0, riga.length() - 7);
                                amount = 0;
                                addActionToPlayer(nome, TipoAzione.CHECK, 0, street, listaPl);
                            }
                        
                        totInvest += amount;
                    }
                continue;
            }
            
   
            //legge le carte del flop
            else if(riga.startsWith("** Dealing Flop")){
                street = new Street(Street.FLOP);
                listaStreets.add(street);
                board[0] = Card.parseCarta(riga.substring(21, 23));
                board[1] = Card.parseCarta(riga.substring(25, 27));
                board[2] = Card.parseCarta(riga.substring(29, 31));
                
                amountLastBet = 0;
                if(lastRaiseCalled == true)
                	amountNotCalledLastRaise = 0;
                continue;
                                }
            //legge la carta del turn
            else if(riga.startsWith("** Dealing Turn")){
                street = new Street(Street.TURN);
                listaStreets.add(street);
                board[3] = Card.parseCarta(riga.substring(21, 23));
                
                amountLastBet = 0;
                if(lastRaiseCalled == true)
                	amountNotCalledLastRaise = 0;
                continue;
            }
            //legge la carta del river
            else if(riga.startsWith("** Dealing River")){
                street = new Street(Street.RIVER);
                listaStreets.add(street);
                board[4] = Card.parseCarta(riga.substring(22, 24));
                
                amountLastBet = 0;
                if(lastRaiseCalled == true)
                	amountNotCalledLastRaise = 0;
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
                int l = riga.indexOf("[");
                
                try{
	                c1 = Card.parseCarta(riga.substring(l+2,l+4));
	                c2 = Card.parseCarta(riga.substring(l+6,l+8));
	
	                //il ciclo scorre l'array dei giocatori cercando quello a cui
	                //corrisponde il nome all'inizio della stringa e gli assegna
	                //le carte. (parte da 1 perché 0 è hero)
	                for(int n = 1; listaPl.length > n; n++){
	                    if(riga.startsWith(listaPl[n].getName())){
	                        listaPl[n].setCards(c1, c2);
	                        break;
	                    }
	                }
                }catch(CardFormatException e){}
            }
            
            /*
             * vengono settati i vincitori e viene calcolata la rake
             */
            else if(riga.contains(" wins")){
            	start = riga.indexOf(" wins");
            	String temp = riga.substring(start + 7);
            	end = temp.indexOf(' ');
            	amount = Double.parseDouble(temp.substring(0, end));
            	potWon += amount;
            	
                if(riga.contains(heronome)){
                    start = riga.indexOf(" ") + 7;
                    end = riga.indexOf(" ", start);
                    profit += Double.parseDouble(riga.substring(start,end));
                    listaPl[0].setWinner(true);
                }
                else{
                    //cerca il nome del vincitore nell'array 
                    for(int n = 0; listaPl.length > n; n++){
                        if(riga.startsWith(listaPl[n].getName())){
                            listaPl[n].setWinner(true);
                            break;
                            }
                        }
                    }
                }

        }while((riga = in.readLine()) != null && !riga.equals(""));

        double rake = 0;
        if(street.getStreet() != Street.PREFLOP){
        	if(lastBetCalled == false){
        		potWon -= amountLastBet;
        		totInvest -= amountLastBet;
        		if(lastBetIsHero == true){
        			heroInvest -= amountLastBet;
        		}
        	}
        	else if(lastRaiseCalled == false){
        		potWon -= amountNotCalledLastRaise;
        		totInvest -= amountNotCalledLastRaise;
        		if(lastBetIsHero == true){
        			heroInvest -= amountNotCalledLastRaise;;
        		}
        	}
        	
	        double totRake = totInvest - potWon;
			rake = (heroInvest * totRake) / totInvest;
			
			/* DEBUGGING RAKE
			System.out.println("\npot won: "+potWon);
			System.out.println("tot invest: " + totInvest);
			System.out.println("heroInvest: " + heroInvest);
			System.out.println("tot rake: "+totRake);
			System.out.println("rake: "+rake);
			System.out.println("last bet: "+amountLastBet);
			System.out.println("last raise: "+amountNotCalledLastRaise);
			*/
        }
		
        nuovaMano = new ManoCash(board, listaPl, bb, bottone, heroAction, listaStreets, 
        		data, rake, alias, profit, seats, numMano);
        mani.add(nuovaMano);
        
        HandCalculator.calculate(nuovaMano);
        
        System.out.println(nuovaMano);
		System.out.println("\n__________________________\n");
        
        if(firstHand == true)
        	firstHand = false;
        }


        in.close();
        return mani;
    }




    

    /*
     * Aggiunge un'azione al giocatore il cui nome corrisponde a quello fornito come parametro.
     * Se l'azione è la prima che il giocatore effettua nella street, crea un nuovo GiocatoreStreet.
     */


	/*Scorre il file finché non trova una riga che cominci per "Dealt to",
       * al quale segue il nome di hero. Restituisce il nome.
       * Crea inoltre l'alias.
       */
      private String cercaHero() throws FileNotFoundException, IOException{
        BufferedReader in = new BufferedReader(new FileReader(file));
        String riga = null;
        boolean found = false;
        boolean valutaFound = false;
        Valuta valuta = Valuta.USD;

        while(((riga = in.readLine()) != null) && (found == false)){
        	if(valutaFound == false){
        		if(riga.contains(" EUR ")){
        			valuta = Valuta.EUR;
        			valutaFound = true;
        		}
        		else if(riga.contains(" USD ")){
        			valuta = Valuta.USD;
        			valutaFound = true;
        		}
        		else if(riga.contains(" GBP ")){
        			valuta = Valuta.GBP;
        			valutaFound = true;
        		}
        	}
            if(riga.length() >= 9 && (riga.substring(0,8)).equals("Dealt to")){
                found = true;
                //conta la lunghezza del nome (cioè cerca dov'è lo spazio dopo)
                for(int i = 12; ; i++)
                    if(riga.charAt(i) == ' '){
                        in.close();
                        String nome = riga.substring(9, i);
                        
                        //creazione alias
                        if(valuta != null)
                        	alias = new Alias(nome, PokerRoom.PARTYPOKER, valuta);
                        /*DBManager db = DBManager.getObject();
                        if(db.searchAlias(alias) == false)
                        	db.createAlias(alias);*/
                        
                        return nome;
                    }

            }
        }
        
        in.close();
        return null;
    }

      
      
      private int indexOfPlayer(String nome){
    	  for(int i = 0; i < listaPl.length; i++){
    		  if(listaPl[i].getName().equals(nome))
    			  return i;
    	  }
    	  
    	  return -1;
      }
}