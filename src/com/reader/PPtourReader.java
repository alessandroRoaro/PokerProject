package com.reader;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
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
import com.basic.Mano;
import com.basic.ManoTour;
import com.basic.PokerRoom;
import com.basic.Street;
import com.basic.TipoAzione;
import com.basic.Torneo;
import com.basic.Valuta;
import com.calculator.HandCalculator;



/**
 * @author alex
 *
 */
public class PPtourReader extends Reader {

	private File file;
    private static SimpleDateFormat dateFormat = 
    		new SimpleDateFormat("E, MMMMM dd, HH:mm:ss z yyyy",Locale.ENGLISH);
    private Alias alias;
    private long numeroTorneo;
    private double buyin;
    private Date dataInizio;
    
    private Player[] listaPl;//array contenente i giocatori per ogni mano
    private Street street;//la street che sta venendo letta
    
    
    
    /**
     * Crea un nuovo reader per il file dato come argomento.
     */
    public PPtourReader(File file){
        this.file = file;
    }
    

    public LinkedList<Mano> read() throws FileNotFoundException, IOException, NotaHHException{

    	
        String heronome; //la stringa che contiene il nome di hero
        String riga;
        int nPl; //numero di giocatori attivi
        Card c1 = null, c2 = null;
        double profit; //il profitto della mano
        int bottone; //la posizione di hero rispetto al bottone
        String nome = null;
        double amount = 0;
        int start, end;
        Date data = null;
        int heroAction;//l'azione di hero
        LinkedList<Street> listaStreets;
        boolean firstHand = true, buiLetti;
        ManoTour nuovaMano;
        int bb = 0, sb = 0, ante;
        int seats = 0;
        long numMano = 0;
        int entrees = 0;
        int ultimaPosFinale = 0;//la posizione dell'ultimo giocatore che ha finito
        int posFinaleHero = 0;
        double vincita = 0;
        int seatBtn = -1, seatBb, seatSb;
        String nomeBb = null, nomeSb = null;
        double investimentoStreet = 0;
        
        
        if((heronome = cercaHero()) == null)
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

            Card[] board = {null, null, null, null, null};

            bottone = 10;
            profit = 0;
            heroAction = 0;
            listaStreets = new LinkedList<Street>();
            street = null;
            boolean hh = false;
            ante = 0;
            buiLetti = false;
            nomeSb = null;
            nomeBb = null;
            
            //scorre righe finché non trova quella contenente il numero di giocatori
            //legge la data e numero della mano 
            do{
                if((riga = in.readLine()).startsWith("***** Hand History")){
                    hh = true;

                    riga = riga.substring(28);
                    end = riga.indexOf('*');
                    numMano = Long.parseLong(riga.substring(0, end - 1));
                    
                    riga = in.readLine();
                    start = riga.indexOf(')') + 4;
                    //lettura data
                    try {
                        data = dateFormat.parse(riga.substring(start));
                    } catch (ParseException ex) {
                        Logger.getLogger(PPcashReader.class.getName()).log(Level.SEVERE, null, ex);
                    }
                }
                //lettura seat del bottone
                else if(riga.startsWith("Seat ")){
                	if(riga.charAt(6) == '0')
                		seatBtn = 10;
                	else
                		seatBtn = Character.getNumericValue(riga.charAt(5));
                }
            }while(!riga.startsWith("Total number"));
            
            if(hh == false)
                continue;
            
            
          //ottengo il numero di posti a sedere
            if(firstHand == true){
            	if(riga.length() >= 31 && (riga.charAt(29) == '0' 
            			|| riga.charAt(30) == '0')){//10-seat
                    seats = 10;
                    }
                else{
                	String temp = riga.substring(28, 29);
                	temp.replace(",", "");
                    seats = Integer.parseInt(temp);
                }
            }
            
            if(riga.charAt(27) == '0'){//10 giocatori
                //ottengo il numero di giocatori attivi
                nPl = Integer.parseInt(riga.substring(26,28));}
            else{
                nPl = Integer.parseInt(riga.substring(26,27));}

            listaPl = new Player[nPl];

		/*
		 * ciclo per aggiungere i giocatori
		 */
        boolean herofound;
        int j, seat;
        double chips;

        //esce dal ciclo se hero è stato trovato e messo nella posizione
        //0 dell'array & se l'indice è uguale al numero di giocatori
        for(j = 1, herofound = false; herofound == false || j < nPl; j++){
            riga = in.readLine();

            if(riga.charAt(6) == ':')
            	seat = Character.getNumericValue(riga.charAt(5));
            else
                seat = 10;
            
            start = riga.indexOf('(');
            end = riga.indexOf(')');

            if(seat != 10)
                nome = riga.substring(8, start-1);
            else
                nome = riga.substring(9, start-1);

            //legge stack
            String stack = riga.substring(start + 1, end - 1);
            stack  = stack.replaceAll(",", "");
            
            chips = Double.parseDouble(stack);

            //se "nome" è uguale al nome di hero, mette il giocatore
            //nella posizione 0 dell'array
            if(!nome.equals(heronome)){
                 listaPl[j] = new Player(chips, null, null, null,false,nome, seat);
            }
            else{
            	listaPl[0] = new Player(chips, null, null, null,false, nome, seat);
            	
                herofound = true;
                j--;
            }
        }
        
        //lettura blinds
        do{
        	if((riga = in.readLine()).startsWith("Blinds-")){//con ante
        		//lettura bui
                start = riga.indexOf('(');
                end = riga.indexOf(')');
                int div = riga.indexOf('/');
                String s = riga.substring(start+1, div).replaceAll("\\.", "");
                sb = Integer.parseInt(s);
                
            	int tratt = riga.indexOf(" -");
            	
            	s = riga.substring(div + 1, tratt).replaceAll("\\.", "");
            	bb = Integer.parseInt(s);
            	s = riga.substring(tratt + 2, end).replaceAll("\\.", "");
            	ante = Integer.parseInt(s);
        	}
        	else if(riga.startsWith("Blinds(")){//senza
        		//lettura bui
                start = riga.indexOf('(');
                end = riga.indexOf(')');
                int div = riga.indexOf('/');
                String s = riga.substring(start+1, div).replaceAll("\\.", "");
                sb = Integer.parseInt(s);
                s = riga.substring(div + 1, end).replaceAll("\\.", "");
            	bb = Integer.parseInt(s);
        	}
        }while(!riga.startsWith("Dealt to"));
        
        
        street = new Street(Street.PREFLOP, listaPl);
        investimentoStreet = 0;
        listaStreets.add(street);
        
        if(ante != 0){
	        for(Player g : listaPl)
	        	addActionToPlayer(g.getName(), TipoAzione.ANTE, ante, street, listaPl);
	        
	        profit -= ante;
        }
        
        /*
         * Per leggere chi ha pagato i bui, ci si riferisce alla posizione del bottone. Dopodiché, durante la 
         * lettura del primo giro di puntate preflop, si ha la conferma della presenza o meno di entrambi i bui, 
         * e vengono aggiunti. 
         */
        //lettura posizione sb
        
         if(nPl == 2 && buiLetti == false){//HEADS UP
        	 buiLetti = true;
        	 seatSb = seatBtn;
        	 
        	 if(listaPl[0].getSeat() == seatSb)
        		 seatBb = listaPl[1].getSeat();
        	 else
        		 seatBb = listaPl[0].getSeat();
        	 
        	for(int i = 0; i < nPl; i++){
        		if(nomeSb == null && seatSb == listaPl[i].getSeat())
        			nomeSb = listaPl[i].getName();
        		if(nomeBb == null && seatBb == listaPl[i].getSeat())
        			nomeBb = listaPl[i].getName();
        	}
        	
        	addActionToPlayer(nomeSb, TipoAzione.SMALL_BLIND, sb, street, listaPl);
       	 	addActionToPlayer(nomeBb, TipoAzione.BIG_BLIND, bb, street, listaPl);
       	 	
       	 	if(nomeSb.equals(heronome))
       	 		profit -= sb;
       	 	else
       	 		profit -= bb;
         }
         else{
	         int indMin = -1, minDist = -1, tempDist = -1;
	         seatSb = -1;
	         seatBb = -1;
	         
	         for(int i = 0; i < nPl; i++){
	        	 tempDist = -1;
	        	 seat = listaPl[i].getSeat();
	        	 if(seat == seatBtn)
	        		 continue;
	        	 
	        	 if(indMin == -1){
	        		 indMin = i;
	        		 if(seat > seatBtn)
	        			 minDist = seat - seatBtn;
	        		 else
	        			 minDist = seat + seats - seatBtn;
	        	 }
	        	 else{ 
	        		 if(seat > seatBtn)
	        			 tempDist = seat - seatBtn;
	        		 else
	        			 tempDist = seat + seats - seatBtn;
	    		 	if(tempDist < minDist){
	            		 minDist = tempDist;
	            		 indMin = i;
	            	 }
	        	 }
	        	 
	        	 if(minDist == 1){
	        		 seatSb = seat;
	        		 nomeSb = listaPl[indMin].getName();
	        		 break;
	        	 }
	         }
	         
	         if(seatSb == -1){
	        	 seatSb = listaPl[indMin].getSeat();
	        	 nomeSb = listaPl[indMin].getName();
	         }
	         
	         indMin = -1;
	         minDist = -1;
	         //lettura posizione bb
	         for(int i = 0; i < nPl; i++){
	        	 tempDist = -1;
	        	 seat = listaPl[i].getSeat();
	        	 if(seat == seatSb || seat == seatBtn)
	        		 continue;
	        	 
	        	 if(indMin == -1){
	        		 indMin = i;
	        		 if(seat > seatSb)
	        			 minDist = seat - seatSb;
	        		 else
	        			 minDist = seat + seats - seatSb;
	        	 }
	        	 else{ 
	        		 if(seat > seatSb)
	        			 tempDist = seat - seatSb;
	        		 else
	        			 tempDist = seat + seats - seatSb;
	        		 
	        		 if(tempDist < minDist){
	            		 minDist = tempDist;
	            		 indMin = i;
	            	 }
	        	 }
	        	 
	        	 if(minDist == 1){
	        		 seatBb = seat;
	        		 nomeBb = listaPl[indMin].getName();
	        		 break;
	        	 }
	         }
	         
	         if(seatBb == -1){
	        	 seatBb = listaPl[indMin].getSeat();
	        	 nomeBb = listaPl[indMin].getName();
	         }
         }

        
    	
		/*
		 * legge le HOLE CARDS di hero
	 	*/
        j = riga.indexOf("[");
        c1 = Card.parseCarta(riga.substring(j+3,j+5));//legge le
        c2 = Card.parseCarta(riga.substring(j+6,j+8));//HOLE CARDS
        listaPl[0].setCards(c1,c2);

        int contPosizione;
        
        if(seatSb == -1){//c'è solo bb
        	contPosizione = listaPl.length - 2;
        }
        else
        	contPosizione = listaPl.length - 3;
        
        int contGiro = 0;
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
             * e se ha foldato o è andato all-in imposto la sua action.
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
                
                if(street.getStreet() == Street.PREFLOP && buiLetti == false){
                	if(contGiro == nPl - 2 && nomeSb.equals(heronome)){
                		addActionToPlayer(nomeSb, TipoAzione.SMALL_BLIND, sb, street, listaPl);
                		bottone = -1;
                		profit -= sb;
                	}
                	else if(contGiro == nPl - 1){
                		if(nomeBb.equals(heronome))
                			addActionToPlayer(nomeBb, TipoAzione.BIG_BLIND, bb, street, listaPl);
                		else
                			addActionToPlayer(nomeSb, TipoAzione.BIG_BLIND, bb, street, listaPl);
                		bottone = -2;
                		profit -= bb;
                		buiLetti = true;
                	}
                	
                	contGiro++;
                }
                
                if(riga.contains(" folds")){
                     if(board[0] == null) //preflop
                        heroAction = -1;
                     else if(board[3] == null)//flop
                        heroAction = -2;
                     else if(board[4] == null)//turn
                    	heroAction = -3;
                     else
                    	heroAction = -4;//river
                     
                     addActionToPlayer(heronome, TipoAzione.FOLD, 0, street, listaPl);
                 }
                     
                else if(riga.contains(" all-In")){
                        	start = riga.indexOf("[");
                            end = riga.indexOf("]");
                            String s = riga.substring(start+1,end).replaceAll(",", "");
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
                            
                            investimentoStreet += amount;
                            addActionToPlayer(heronome, TipoAzione.ALLIN, amount, street, listaPl);
                            
                        }
                        else{
                            start = riga.indexOf("[");
                            end = riga.indexOf("]");
                            if(riga.contains(" calls")){
                            	String s = riga.substring(start+1,end).replaceAll(",", "");
                                amount = Double.parseDouble(s);
                                investimentoStreet += amount;
                                addActionToPlayer(heronome, TipoAzione.CALL, amount, street, listaPl);
                                }
                        else if(riga.contains(" raise")){
	                        	String s = riga.substring(start+1,end).replaceAll(",", "");
	                            amount = Double.parseDouble(s);
	                            investimentoStreet = amount;
                                addActionToPlayer(heronome, TipoAzione.RAISE, amount, street, listaPl);
                                }
                        else if(riga.contains(" bet")){
	                        	String s = riga.substring(start+1,end).replaceAll(",", "");
	                            amount = Double.parseDouble(s);
	                            investimentoStreet += amount;
                                addActionToPlayer(heronome, TipoAzione.BET, amount, street, listaPl);
                            }
                        else if(riga.contains(" check")){
                        	amount = 0;
                        	addActionToPlayer(heronome, TipoAzione.CHECK, 0, street, listaPl);
                        }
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
            	
            	nome = null;
                
                if(riga.contains(" folds")){
                        nome = riga.substring(0, riga.length() - 6);
                        addActionToPlayer(nome, TipoAzione.FOLD, 0, street, listaPl);
                }
                else{
                    start = riga.indexOf("[");
                    end = riga.indexOf("]");
                    if(riga.contains(" calls")){
                        nome = riga.substring(0, start - 7);
                        String s = riga.substring(start+1,end).replaceAll(",", "");
                        amount = Double.parseDouble(s);
                        addActionToPlayer(nome, TipoAzione.CALL, amount, street, listaPl);
                    }
                    else if(riga.contains(" raise")){
                            nome = riga.substring(0, start - 8);
                            String s = riga.substring(start+1,end).replaceAll(",", "");
                            amount = Double.parseDouble(s);
                            addActionToPlayer(nome, TipoAzione.RAISE, amount, street, listaPl);
                    }
                    else if(riga.contains(" all-In")){
                            nome = riga.substring(0, start - 12);
                            String s = riga.substring(start+1,end).replaceAll(",", "");
                            amount = Double.parseDouble(s);
                            addActionToPlayer(nome, TipoAzione.ALLIN, amount, street, listaPl);
                    }
                    else if(riga.contains(" bet")){
                            nome = riga.substring(0, start - 6);
                            String s = riga.substring(start+1,end).replaceAll(",", "");
                            amount = Double.parseDouble(s);
                            addActionToPlayer(nome, TipoAzione.BET, amount, street, listaPl);
                    }
                    else if(riga.contains(" check")){
                            nome = riga.substring(0, riga.length() - 7);
                            amount = 0;
                            addActionToPlayer(nome, TipoAzione.CHECK, 0, street, listaPl);
                    }
                }
                
                if(nome != null && street.getStreet() == Street.PREFLOP && buiLetti == false){
                	int ind = -1;
                	
                	if(contGiro == nPl - 2 && nomeSb.equals(nome)){
                		ind = addActionToPlayer(nomeSb, TipoAzione.SMALL_BLIND, sb, street, listaPl);
                	}
                	else if(contGiro == nPl - 1){
                		if(nomeBb.equals(nome))
                			ind = addActionToPlayer(nomeBb, TipoAzione.BIG_BLIND, bb, street, listaPl);
                		else
                			ind = addActionToPlayer(nomeSb, TipoAzione.BIG_BLIND, bb, street, listaPl);
                		buiLetti = true;
                	}
                	contGiro++;
                	
                	//riordina le azioni: infatti i bui sono stati messi in fondo
                	if(ind != -1){
                		LinkedList<Azione> azioni = street.getGiocatori().get(ind).getActions();
                		Azione act = azioni.removeLast();
                		if(azioni.getFirst().getTipoAzione().equals(TipoAzione.ANTE))
                			azioni.add(1, act);
                		else
                			azioni.addFirst(act);
                	}
                }
                
                
                continue;
            }
            
   
            //legge le carte del flop
            else if(riga.startsWith("** Dealing Flop")){
                street = new Street(Street.FLOP);
                listaStreets.add(street);

                profit -= investimentoStreet;
                investimentoStreet = 0;
                
                board[0] = Card.parseCarta(riga.substring(21, 23));
                board[1] = Card.parseCarta(riga.substring(25, 27));
                board[2] = Card.parseCarta(riga.substring(29, 31));
                
                continue;
            }
            //legge la carta del turn
            else if(riga.startsWith("** Dealing Turn")){
                street = new Street(Street.TURN);
                listaStreets.add(street);

                profit -= investimentoStreet;
                investimentoStreet = 0;
                
                board[3] = Card.parseCarta(riga.substring(21, 23));
                
                continue;
            }
            //legge la carta del river
            else if(riga.startsWith("** Dealing River")){
                street = new Street(Street.RIVER);
                listaStreets.add(street);

                profit -= investimentoStreet;
                investimentoStreet = 0;
                
                board[4] = Card.parseCarta(riga.substring(22, 24));
                
                continue;
            }
        }//fine primo while

        if(buiLetti == false){//c'è stato un walk e il big blind non è stato letto
        	addActionToPlayer(nomeBb, TipoAzione.BIG_BLIND, bb, street, listaPl);

        	if(nomeBb.equals(heronome)){
        		bottone = -2;
        		investimentoStreet += bb;
        	}
        	
        	buiLetti = true;
        }
        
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
             * vengono settati i vincitori
             */
            else if(riga.contains(" wins")){
            	start = riga.indexOf(" wins");
            	
                if(riga.contains(heronome)){
                    start = riga.indexOf(" ") + 6;
                    end = riga.indexOf(" ", start);
                    String temp = riga.substring(start,end).replace(",", "");
                    profit += Double.parseDouble(temp);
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
            //posizione finale
            else if(riga.contains("finished in")){
            	start = riga.indexOf(" in ") + 4;
            	
            	if(riga.endsWith("place.")){//sng
            		end = riga.length() - 7;
            		ultimaPosFinale = Integer.parseInt(riga.substring(start, end));
            	}
            	else{//mtt
            		if(riga.length() > 50){//c'è un premio
            			end = riga.indexOf(" place and");
            			ultimaPosFinale = Integer.parseInt(riga.substring(start, end));
            		}
            		else{
            			end = riga.length() - 1;
                		ultimaPosFinale = Integer.parseInt(riga.substring(start, end));
            		}
            	}
            	
            	if(entrees <= 0)
            		entrees = ultimaPosFinale;
            	if(riga.contains(heronome)){
            		posFinaleHero = ultimaPosFinale;
            		
            		int posVincita = riga.indexOf(" and received");
            		if(posVincita > 0){
            			start = posVincita + 15;
            			end = riga.length() - 5;
            			String cash = riga.substring(start, end).replaceAll(",", "");
            			vincita = Double.parseDouble(cash);
            		}
            	}
            }

        }while((riga = in.readLine()) != null && !riga.equals(""));

    	profit -= investimentoStreet;
        
        nuovaMano = new ManoTour(board, listaPl, bb, sb, ante, bottone, heroAction, listaStreets, 
        		data, profit, numMano);
        mani.add(nuovaMano);
        
        HandCalculator.calculate(nuovaMano);
        
        System.out.println(nuovaMano);
		System.out.println("\n__________________________\n");
        
        if(firstHand == true)
        	firstHand = false;
        
        }//fine ciclo che scorre le mani
        
        
        //creazione torneo
        //se l'ultima posizione finale letta è 2 e hero ha vinto l'ultima mano, hero è 1
        if(ultimaPosFinale == 2 && listaPl[0].isWinner())
        	posFinaleHero = 1;
        
        Torneo tour = new Torneo(mani, alias, buyin, dataInizio, entrees, vincita, posFinaleHero, 0, 
        		seats, numeroTorneo);
        TournamentManager.setTorneo(tour);
        
        in.close();
        return mani;
    }
    
    






	 /*Scorre il file finché non trova una riga che cominci per "Dealt to",
     * al quale segue il nome di hero. Restituisce il nome.
     * Crea inoltre l'alias e legge numero torneo, buyin e data di inizio
     */
    private String cercaHero() throws FileNotFoundException, IOException{
      FileInputStream fis = new FileInputStream(file);
      InputStreamReader isr = new InputStreamReader(fis, "UTF-8"); 
      BufferedReader in = new BufferedReader(isr);
      String riga = null;
      boolean found = false;
      boolean valutaFound = false;
      Valuta valuta = Valuta.USD;
      

      while(((riga = in.readLine()) != null) && (found == false)){
    	  
      	if(valutaFound == false){
      		if(riga.contains("Trny")){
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
      			
      			int ind = riga.indexOf(':');
      			numeroTorneo = Long.parseLong(riga.substring(ind + 2, riga.indexOf("Level") - 1));
      			buyin = Double.parseDouble(riga.substring(18, ind - 16));
      			ind = riga.indexOf(" - ");
      			try {
					dataInizio = dateFormat.parse(riga.substring(ind + 3));
				} catch (ParseException e) {
					e.printStackTrace();
				}
      			
      			continue;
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
}