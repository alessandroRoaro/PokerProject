package com.reader;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedList;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.basic.Alias;
import com.basic.Card;
import com.basic.Player;
import com.basic.Mano;
import com.basic.ManoTour;
import com.basic.PokerRoom;
import com.basic.Street;
import com.basic.TipoAzione;
import com.basic.Torneo;
import com.basic.Valuta;
import com.calculator.HandCalculator;
import com.exceptions.CardFormatException;
import com.exceptions.NotaHHException;

public class PStourReader extends Reader {

	private File file;
    private static SimpleDateFormat dateFormat = 
    		new SimpleDateFormat("yyyy/MM/dd HH:mm:ss z",Locale.ENGLISH);
    private Alias alias;
    private long numeroTorneo;
    private double buyin;
    private Date dataInizio;
    private double rake;
    private int seats;
    
    private Player[] giocatori;//array contenente i giocatori per ogni mano
    private Street street;//la street che sta venendo letta
	
    
	public PStourReader(File file) {
		this.file = file;
	}


	/*
	 * Il profitto viene calcolato sottraendo al pot vinto (oppure 0) l'investimento di hero per ogni street.
	 * L'investimento di ogni street viene calcolato riga per riga: quando c'è una bet o un call, l'ammontare
	 * di questi viene sommato all'investimento della street, altrimenti quando viene letto un raise o un all-in,
	 * l'investimento della street assume il valore totale dell'ultimo raise/all-in.
	 */
	@Override
	public LinkedList<Mano> read() throws FileNotFoundException, IOException,
			NotaHHException {
		
		
		String heronome; //la stringa che contiene il nome di hero
        String riga;
        Card c1 = null, c2 = null;
        double profit, amount = 0, chips; //il profitto della mano
        int bottone; //la posizione di hero rispetto al bottone
        String nome;
        int start, end, cont, seat;
        Date data = null;
        int heroAction;//l'azione di hero
        LinkedList<Street> listaStreets;
        boolean firstHand = true;
        ManoTour nuovaMano;
        int bb = 0, sb = 0, ante = 0;
        int entrees = 0, posFinaleHero = 0;
        long numMano = 0;
        int ultimaPosFinale = 0;//la posizione dell'ultimo giocatore che ha finito
        Player[] giocatoriTemp;
        Player nuovoGiocatore;
        boolean bothBlinds;
        double investimentoStreet = 0;
        
        
        if((heronome = cercaHero()) == null)
            throw (new NotaHHException("The input file does not contain any hand."));
		
        LinkedList<Mano> mani = new LinkedList<Mano>();

        //creo il reader e lo bufferizzo
        FileInputStream fis = new FileInputStream(file);
        InputStreamReader isr = new InputStreamReader(fis, "UTF-8"); 
        BufferedReader in = new BufferedReader(isr);
        
        
        /*
		 * ciclo esterno che scorre ogni mano
		 */
        do{
        	
        	Card[] board = {null, null, null, null, null};
            bottone = 10;
            profit = 0;
            heroAction = 0;
            listaStreets = new LinkedList<Street>();
            street = null;
            boolean hh = false;
            ante = 0;
            sb = 0;
            bb = 0;
            bothBlinds = false;
            
            while((riga = in.readLine()) != null && riga.equals("")){}
            
            if(riga == null)
            	break;
            
            /*
             * Salta righe fino ad arrivare alla dichiarazione dei giocatori.
             * Legge numero della mano, data e bui
             */
            do{
            	start = riga.indexOf("Game #");
            	
            	if(start != -1){
            		hh = true;
            		
            		end = riga.indexOf(':');
            		numMano = Long.parseLong(riga.substring(start + 6, end));
            		
            		riga = riga.substring(riga.indexOf('('));
            		end = riga.indexOf(')');
            		int div = riga.indexOf('/');
            		sb = Integer.parseInt(riga.substring(1, div));
            		bb = Integer.parseInt(riga.substring(div + 1, end));
            		
            		riga = riga.substring(riga.indexOf('-'));
            		end = riga.indexOf('[');
            		try {
                        data = dateFormat.parse(riga.substring(2, end - 1));
                    } catch (ParseException ex) {
                        Logger.getLogger(PPcashReader.class.getName()).log(Level.SEVERE, null, ex);
                    }
            	}
            	
            }while(!(riga = in.readLine()).startsWith("Seat "));
        	
            if(hh == false)
            	continue;
            
            giocatoriTemp = new Player[seats];
            cont = 0;//contatore del # di giocatori
            
            //ciclo per leggere i giocatori
            do{
            	if(riga.charAt(6) == ':')
                	seat = Character.getNumericValue(riga.charAt(5));
                else
                    seat = 10;
            	
            	cont++;
            	start = riga.indexOf('(');
                end = riga.indexOf(')');
                
            	if(riga.charAt(6) == ':')
                    nome = riga.substring(8, start-1);
                else
                    nome = riga.substring(9, start-1);
            	
                chips = Double.parseDouble(riga.substring(start + 1, end - 9));
            	
                nuovoGiocatore = new Player(chips, null, null, null, false, nome, seat);
                
                if(nome.equals(heronome)){
                	giocatoriTemp[0] = nuovoGiocatore;
                	cont--;
                }
                else
                	giocatoriTemp[cont] = nuovoGiocatore;
                
            }while((riga = in.readLine()).startsWith("Seat "));
            
            giocatori = new Player[cont + 1];
            System.arraycopy(giocatoriTemp, 0, giocatori, 0, giocatori.length);
           
            
            //lettura dei bui
            do{
            	
            	if(riga.contains(" posts") && !riga.contains("\"")){
            		
            		if(street == null){
	            		street = new Street(Street.PREFLOP, giocatori);
	            		investimentoStreet = 0;
	                    listaStreets.add(street);
            		}
                    
            		if(ante == 0){
            			start = riga.indexOf(" ante");
            			
            			if(start != -1){
            				ante = Integer.parseInt(riga.substring(start + 6));
            				
            				for(int i = 0; i < giocatori.length; i++){
            					addActionToPlayer(giocatori[i].getName(), TipoAzione.ANTE, 
            							ante, street, giocatori);
            					
            					if(i != 0)
            						riga = in.readLine();
            				}
            				
            				investimentoStreet += ante;
            			}
            		}
            		
            		start = riga.indexOf(" small");
            		
            		if(start != -1){
            			nome = riga.substring(0, riga.indexOf(':'));
            			bothBlinds = true;
            			addActionToPlayer(nome, TipoAzione.SMALL_BLIND, sb, street, giocatori);
            			riga = in.readLine();
            			
            			if(nome.equals(heronome)){
            				bottone = -1;
            				investimentoStreet += sb;
            			}
            		}
            		
            		start = riga.indexOf(" big");
            		if(start != -1){
            			nome = riga.substring(0, riga.indexOf(':'));
            			addActionToPlayer(nome, TipoAzione.BIG_BLIND, bb, street, giocatori);
            			
            			if(nome.equals(heronome)){
            				bottone = -2;
            				investimentoStreet += bb;
            			}
            		}
            	}
            	
            }while(!(riga = in.readLine()).startsWith("*** "));
            
            
            do{
                riga = in.readLine();
            }while(!riga.startsWith("Dealt to"));
            
            //lettura hole cards 
            start = riga.indexOf('[');
            c1 = Card.parseCarta(riga.substring(start + 1, start + 3));
            c2 = Card.parseCarta(riga.substring(start + 4, start + 6));
            giocatori[0].setCards(c1, c2);
            
            int contPosizione;
            
            if(bothBlinds == true){
            	contPosizione = giocatori.length - 3;
            }
            else
            	contPosizione = giocatori.length - 2;
            
            //lettura azione della mano
            do{
            	
            	if(riga.indexOf(':') == -1 && riga.charAt(0) != '*')
            		continue;
            	
            	if(riga.startsWith(heronome)){
            		
            		//se è il primo giro di puntate, imposta la posizione di hero
                	if(bottone == 10)
                		bottone = contPosizione;
                    
                    if(riga.contains(" folds")){
                    	if(board[0] == null)//preflop
                    		heroAction = -1;
                    	else if(board[3] == null)//flop
                    		heroAction = -2;
                    	else if(board[4] == null)//turn
                    		heroAction = -3;
                    	else
                    		heroAction = -4;
                        
                        addActionToPlayer(heronome, TipoAzione.FOLD, 0, street, giocatori);
                    }
                    else if((end = riga.indexOf(" all-in")) != -1){
                    	end = end - 8;
                    	
                    	for(start = end; start > 0; start--){
                    		if(!Character.isDigit(riga.charAt(start)))
                    			break;
                    	}

                        amount = Double.parseDouble(riga.substring(start, end + 1));
                        
                        if(board[0] == null) //preflop
                        	heroAction = 1;
                        else if(board[3] == null)//flop
                        	heroAction = 2;
                        else if(board[4] == null)//turn
                        	heroAction = 3;
                        else
                        	heroAction = 4;
                        
                        investimentoStreet = amount;
                        addActionToPlayer(heronome, TipoAzione.ALLIN, amount, street, giocatori);
                    }
                    else{
                    	if(!riga.contains(" check")){
                    		for(start = riga.length() - 1; start > 0; start--){
                    			if(!Character.isDigit(riga.charAt(start)))
                        			break;
                        	}
                    	}
                    	else{
                    		amount = 0;
	                    	addActionToPlayer(heronome, TipoAzione.CHECK, 0, street, giocatori);
                    	}
                    	if(riga.contains(" calls")){
                            amount = Double.parseDouble(riga.substring(start));
                            investimentoStreet += amount;
                            addActionToPlayer(heronome, TipoAzione.CALL, amount, street, giocatori);
                        }
                    	else if(riga.contains(" raise")){
                    		amount = Double.parseDouble(riga.substring(start));
                    		investimentoStreet = amount;
                            addActionToPlayer(heronome, TipoAzione.RAISE, amount, street, giocatori);
                        }
	                    else if(riga.contains(" bet")){
	                    	amount = Double.parseDouble(riga.substring(start));
	                    	investimentoStreet += amount;
                            addActionToPlayer(heronome, TipoAzione.BET, amount, street, giocatori);
                        }
                    }
                    
                    continue;
            	}
            	/*
                 * Altrimenti il giocatore non è hero, aggiungi la sua azione
                 * alla coda, se la riga non è della distribuzione di flop turn o river.
                 */
                else if(!riga.startsWith("*** ")){
                	if(bottone == 10)//se bottone ha ancora il valore di default
                        contPosizione--;
                    
                    nome = riga.substring(0, riga.indexOf(':'));
                    
                    if(riga.contains(" folds")){
                        addActionToPlayer(nome, TipoAzione.FOLD, 0, street, giocatori);
                    }
                    else if((end = riga.indexOf(" all-in")) != -1){
                    	end = end - 8;
                    	
                    	for(start = end; start > 0; start--){
                    		if(!Character.isDigit(riga.charAt(start)))
                    			break;
                    	}
                        amount = Double.parseDouble(riga.substring(start, end + 1));
                        addActionToPlayer(nome, TipoAzione.ALLIN, amount, street, giocatori);
                    }
                    else{
                    	if(!riga.contains(" check")){
                    		for(start = riga.length() - 1; start > 0; start--){
                    			if(!Character.isDigit(riga.charAt(start)))
                        			break;
                        	}
                    	}
                    	else{
                    		amount = 0;
	                    	addActionToPlayer(nome, TipoAzione.CHECK, 0, street, giocatori);
                    	}
                    	if(riga.contains(" calls")){
                            amount = Double.parseDouble(riga.substring(start));
                            addActionToPlayer(nome, TipoAzione.CALL, amount, street, giocatori);
                        }
                    	else if(riga.contains(" raise")){
                    		amount = Double.parseDouble(riga.substring(start));
                            addActionToPlayer(nome, TipoAzione.RAISE, amount, street, giocatori);
                        }
	                    else if(riga.contains(" bet")){
	                    	amount = Double.parseDouble(riga.substring(start));
                            addActionToPlayer(nome, TipoAzione.BET, amount, street, giocatori);
                        }
                    }
                    
                    continue;
                }
            	
                else if(riga.startsWith("*** FLOP")){
                    street = new Street(Street.FLOP);
                    listaStreets.add(street);

                    profit -= investimentoStreet;
                    investimentoStreet = 0;
                    
                    board[0] = Card.parseCarta(riga.substring(14, 16));
                    board[1] = Card.parseCarta(riga.substring(17, 19));
                    board[2] = Card.parseCarta(riga.substring(20, 22));
                    
                    continue;
                }
                else if(riga.startsWith("*** TURN")){
                    street = new Street(Street.TURN);
                    listaStreets.add(street);

                    profit -= investimentoStreet;
                    investimentoStreet = 0;
                    
                    board[3] = Card.parseCarta(riga.substring(25, 27));
                    
                    continue;
                }
                else if(riga.startsWith("*** RIVER")){
                    street = new Street(Street.RIVER);
                    listaStreets.add(street);

                    profit -= investimentoStreet;
                    investimentoStreet = 0;
                    
                    board[4] = Card.parseCarta(riga.substring(29, 31));
                    
                    continue;
                }
            	
            }while(!(riga = in.readLine()).startsWith("*** S"));
            
            
            /*
             * Ciclo che termina la mano, leggendo i vincitori ed eventuali players out
             */
            while((riga = in.readLine()) != null && !riga.equals("")){

            	if(riga.contains("\""))
            		continue;
            	
            	int posPlayer = -1;
            	
            	if(riga.contains(" show")){
            		
            		start= riga.indexOf("[");
            		
            		try{
	                    c1 = Card.parseCarta(riga.substring( start+1, start+3));
	                    c2 = Card.parseCarta(riga.substring( start+4, start+6));
	
	                    for(int i = 1; giocatori.length > i; i++){
	                        if(riga.startsWith(giocatori[i].getName())){
	                            giocatori[i].setCards(c1, c2);
	                            posPlayer = i;
	                            break;
	                        }
	                    }
	                    
	                    if(posPlayer == -1)
	                    	posPlayer = 0;
            		}catch(CardFormatException e){}
            		
            	}
            	
            	int ind = riga.indexOf(" won ");
            	
                if(ind != -1){
                	
                	if(riga.charAt(6) == '0')
                		start = 9;
                	else
                		start = 8;
                	
                	end = riga.indexOf(' ', start);
                	nome = riga.substring(start, end);
                	
                    if(nome.equals(heronome)){
                    	start = ind + 6;
                        end = riga.indexOf(')', start);
                        profit += Double.parseDouble(riga.substring(start, end));
                        giocatori[0].setWinner(true);
                    }
                    else{
                    	if(posPlayer == -1){
	                        //cerca il nome del vincitore nell'array 
	                        for(int n = 0; giocatori.length > n; n++){
	                            if(nome.equals(giocatori[n].getName())){
	                                giocatori[n].setWinner(true);
	                                break;
	                            }
	                        }
                    	}
                    	else
                    		giocatori[posPlayer].setWinner(true);
                    }
                	
                }
                else if((ind = riga.indexOf(" collected ")) != -1 && riga.contains(":")){
                	
                	if(riga.charAt(6) == '0')
                		start = 9;
                	else
                		start = 8;

                	end = riga.indexOf(' ', start);
                	nome = riga.substring(start, end);
                	
                	if(nome.equals(heronome)){
                    	start = ind + 12;
                        profit += Double.parseDouble(riga.substring(start, riga.length() - 1));
                        giocatori[0].setWinner(true);
                    }
                    else{
                    	if(posPlayer == -1){
	                        //cerca il nome del vincitore nell'array 
	                        for(int n = 0; giocatori.length > n; n++){
	                            if(nome.equals(giocatori[n].getName())){
	                                giocatori[n].setWinner(true);
	                                break;
	                            }
	                        }
                    	}
                    	else
                    		giocatori[posPlayer].setWinner(true);
                    }
                }
                //posizione finale
                else if(riga.contains(" finished ")){
                	start = riga.indexOf(" in ") + 4;
                	
                	ind = riga.indexOf(" received ");
                	if(ind != -1)
                		end = ind - 12;
            		else
            			end = riga.length() - 8;
                	ultimaPosFinale = Integer.parseInt(riga.substring(start, end));
                	
                	if(entrees <= 0)
                		entrees = ultimaPosFinale;
                }
            }
            
            nuovaMano = new ManoTour(board, giocatori, bb, sb, ante, bottone, heroAction, listaStreets, 
            		data, profit, numMano);
            mani.add(nuovaMano);
            
            HandCalculator.calculate(nuovaMano);
            
            //System.out.println(nuovaMano);
    		//System.out.println("\n__________________________\n");
            
            if(firstHand == true)
            	firstHand = false;
        }while(riga != null);//fine ciclo che scorre le mani
		
        //creazione torneo
        //se l'ultima posizione finale letta è 2 e hero ha vinto l'ultima mano, hero è 1
        if(ultimaPosFinale == 2 && giocatori[0].isWinner())
        	posFinaleHero = 1;
        else if(ultimaPosFinale >= 0)
        	posFinaleHero = ultimaPosFinale - 1;
        
        Torneo tour = new Torneo(mani, alias, buyin, dataInizio, entrees, 0, posFinaleHero, rake, 
        		seats, numeroTorneo);
        TournamentManager.setTorneo(tour);
        
        in.close();
        return mani;
	}

	
	
	
	/*Scorre il file finché non trova una riga che cominci per "Dealt to",
     * al quale segue il nome di hero. Restituisce il nome.
     * Crea inoltre l'alias e legge numero torneo, buyin, rake, seats e data di inizio
     */
    private String cercaHero() throws FileNotFoundException, IOException, NotaHHException{
    	
      FileInputStream fis = new FileInputStream(file);
      InputStreamReader isr = new InputStreamReader(fis, "UTF-8"); 
      BufferedReader in = new BufferedReader(isr);
      String riga = null;
      boolean found = false;
      boolean valutaFound = false;
      Valuta valuta = Valuta.USD;
      int ind;

      while(((riga = in.readLine()) != null) && (found == false)){
    	  
      	if(valutaFound == false){
      		
      		ind = riga.indexOf("Tournament");
      		
      		if(ind != -1){
      			
      			int end = riga.indexOf(',');
      			numeroTorneo = Long.parseLong(riga.substring(ind + 12, end));
      			
      			riga = riga.substring(end + 3);
      			ind = riga.indexOf("+");
      			buyin = Double.parseDouble(riga.substring(0, ind));
      			end = riga.indexOf(" ");
      			rake = Double.parseDouble(riga.substring(ind + 2, end));
      			
      			String valutaStr = riga.substring(end + 1, end + 4);
      			if(valutaStr.equals("EUR")){
      				valuta = Valuta.EUR;
      				valutaFound = true;
      			}
      			else if(valutaStr.equals("USD")){
      				valuta = Valuta.USD;
      				valutaFound = true;
      			}
      			else if(valutaStr.equals("GBP")){
      				valuta = Valuta.GBP;
      				valutaFound = true;
      			}
      			else{
      				in.close();
      				throw new NotaHHException("No currency found for the input hand history.");
      			}
      			
      			riga = riga.substring(riga.indexOf(']') + 4);
      			end = riga.indexOf('[');
      			try {
					dataInizio = dateFormat.parse(riga.substring(0, end - 1));
				} catch (ParseException e) {
					e.printStackTrace();
				}
      			
      			riga = in.readLine();
      			ind = riga.indexOf("max");
      			if(ind != -1){
      				char c = riga.charAt(ind - 2);
      				if(c == '0')
      					seats = 10;
      				else
      					seats = Character.getNumericValue(c);
      			}
      			else{
      				in.close();
      				throw new NotaHHException("Impossible to read # of seats.");
      			}
      				
      			
      			/*DEBUG
      			System.out.println(numeroTorneo);
      			System.out.println(buyin);
      			System.out.println(rake);
      			System.out.println(dataInizio);
      			System.out.println(c);
      			*/
      			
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
                      alias = new Alias(nome, PokerRoom.POKERSTARS, valuta);
                      /*DBManager db = DBManager.getObject();
                      if(db.searchAlias(alias) == false)
                      	db.createAlias(alias);*/
                      
                      //System.out.println(alias);DEBUG
                      
                      return nome;
                  }
          }
      }
      
      in.close();
      return null;
  }   

}
