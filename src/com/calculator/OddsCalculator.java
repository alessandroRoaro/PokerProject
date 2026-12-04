package com.calculator;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

import com.basic.Card;
import com.basic.Holecards;
import com.basic.PokerHand;
import com.basic.Range;
import com.basic.WinOdds;
import com.utili.Deck;

/**
 * This class is useful for calculating the winning odds for a certain number of players and a certain board,
 * which may be undefined.
 * @see WinOdds
 * @author alex
 *
 */
public class OddsCalculator {

	private static Card[] firstCards;
	private static Card[] secondCards;
	private static Card[] deck;
	private static int numPlayers;
	private static int[] contVittorie;
	private static double[] contSpare;
	private static PokerHand[] hands;
	private static PokerHand[] flopHands;
	private static PokerHand[] turnHands;
	
	private static final int CBN_TWOPLAYERS_NOBOARD = 1712304;
	private static final int CBN_THREEPLAYERS_NOBOARD = 1370754;
	private static final int CBN_FOURPLAYERS_NOBOARD = 1086008;
	
	private static Thread monteCarloThread;
	private static boolean isMonteCarloRunning = false;
	
	//variabili per monte carlo
	private static Card[] firstCardsMC;
	private static Card[] secondCardsMC;
	private static Card[] deckMC;
	private static int numPlayersMC;
	private static int[] winCountMC;
	private static double[] spareCountMC;
	private static PokerHand[] handsMC;
	private static Random random;
	private static int iterations;
	public static final int TRIALS_MONTE_CARLO = 50000;
	
	
	
	/**
	 * Returns a {@link WinOdds} object containing information about the winning odds.
	 * 
	 * @param holecards an array containing the holecards of each player
	 * @param board the common cards, <code>null</code> if there isn't any
	 * @param mode normal or monte carlo mode (use the constants defined in this class)
	 */
	public static WinOdds calculate(Holecards[] holecards, Card[] board){
		
		Card[] firstCards = new Card[holecards.length];
		Card[] secondCards = new Card[holecards.length];
		
		for(int i = 0; i < holecards.length; i++){
			firstCards[i] = holecards[i].firstCard();
			secondCards[i] = holecards[i].secondCard();
		}

		if(holecards.length == 2 && (board == null || board[0] == null))
			return WinningOddsTree.getWinningOdds(holecards);
		
		return calculate(firstCards, secondCards, board);
	}
	
	
	
	/**
	 * Calculates the winning odds for the given cards on the given board (which can be null therefore empty). 
	 * The results are sent periodically to the listener. The calculation goes on until you call the method 
	 * <code>stopMonteCarlo</code>.
	 * @param holecards
	 * @param board
	 * @param listener
	 */
	public static void calculateMonteCarlo(Holecards[] holecards, Card[] board, MonteCarloListener listener){
		
		if(listener == null)
			throw new NullPointerException("No listener found for monte carlo.");
		
		firstCardsMC = new Card[holecards.length];
		secondCardsMC = new Card[holecards.length];
		
		for(int i = 0; i < holecards.length; i++){
			firstCardsMC[i] = holecards[i].firstCard();
			secondCardsMC[i] = holecards[i].secondCard();
		}

		calculateMonteCarlo(firstCardsMC, secondCardsMC, board, listener);
		
	}
	
	/**
	 * Returns a {@link WinOdds} object containing information about the winning odds.
	 * @param firstCards an array containing the first cards of each player
	 * @param secondCards an array containing the second cards of each player
	 * @param board the common cards, <code>null</code> if there isn't any
	 */
    protected static WinOdds calculate(Card[] firstCards, Card[] secondCards, Card[] board){
    	numPlayers = firstCards.length;
    	
        if(numPlayers == 1){
            throw new NullPointerException("Can't calculate odds for only one player.");
        }
    	
        LinkedList<Card> cardsRemoved = new LinkedList<>();
        OddsCalculator.firstCards = firstCards;
        OddsCalculator.secondCards = secondCards;
        hands = new PokerHand[numPlayers];
        flopHands = new PokerHand[numPlayers];
        turnHands = new PokerHand[numPlayers];
        if(numPlayers > 2)
        	contSpare = new double[numPlayers];//cont pareggi
    	contVittorie = new int[numPlayers];//contatore delle vittorie
        double cbn;//coefficente binomiale
        int k = 5;
        
        //rimuovo le carte dal mazzo
        for(int i = 0; i < numPlayers; i++){
            cardsRemoved.add(firstCards[i]);
            cardsRemoved.add(secondCards[i]);
        }

        if(board != null){
	        for(int i = 0; i < board.length && board[i] != null; i++){
	            cardsRemoved.add(board[i]);
	            k--;
	        }
        }
        else
        	board = new Card[5];

        //n sono le carte rimaste nel mazzo
        int n = 52 - (numPlayers * 2) - (5 - k);
        
        if(k == 5){//ottimizzazione
        	if(numPlayers == 2)
        		cbn = CBN_TWOPLAYERS_NOBOARD;
        	else if(numPlayers == 3)
        		cbn = CBN_THREEPLAYERS_NOBOARD;
        	else if (numPlayers == 4)
        		cbn = CBN_FOURPLAYERS_NOBOARD;
        	else
        		cbn = factorial(n) / (factorial(k) * factorial(n-k));
        }
        else
        	cbn = factorial(n) / (factorial(k) * factorial(n-k));

        deck = Deck.createNewDeck(cardsRemoved);
       
        //se il board è vuoto
        //PREFLOP
        if(k == 5){
        	for(n--; n > 3; n--){
                board[0] = deck[n];
                for(int i = n-1; i > 2; i--){
                    board[1] = deck[i];
                    for(int j = i-1; j > 1; j--){
                        board[2] = deck[j];
                        calculateHandAtFlop(board);
                        
                        for(int p = j-1; p > 0; p--){
                            board[3] = deck[p];
                            calculateHandAtTurn(board);
                            
                            for(int h = p-1; h >= 0; h--){
                                board[4] = deck[h];
                                calculateHandAtRiver(board);
                                calculateWinners();
                            }
                        }
                    }
                }
            }
        }

        //FLOP
        else if(k == 2){
        	calculateHandAtFlop(board);
        	
            for(n--; n > 0; n--){
                board[3] = deck[n];
                
                calculateHandAtTurn(orderBoard(board));
                
                for(int i = n-1; i >= 0; i--){
                    board[4] = deck[i];
                    calculateHandAtRiver(orderBoard(board));
                    calculateWinners();
                }
            }
        }

        //TURN
        else if(k == 1){
        	Card[] arr;
        	
            for(n--; n >= 0; n--){
                board[4] = deck[n];
                arr = orderBoard(board);
                
                for(int npl = 0; npl < numPlayers; npl++){
                    hands[npl] = HandCalculator.calculateDirectly(firstCards[npl], 
                    		secondCards[npl], arr);
                }
                calculateWinners();
            }
        }
        
        WinOdds winningOdds = new WinOdds(contVittorie, contSpare, (int) cbn,
        		Holecards.buildHolecards(firstCards, secondCards));

        return winningOdds;
    }
    

    
    
    private static double factorial(double n){
        if (n == 0)
            return 1;
        return n*factorial(n-1);
    }
    
    
    private static void calculateHandAtFlop(Card[] board){
    	for(int npl = 0; npl < numPlayers; npl++){
            flopHands[npl] = HandCalculatorForOdds.calculateFlop(firstCards[npl], secondCards[npl], board);
        }
    }
    
    private static void calculateHandAtTurn(Card[] board){
    	for(int npl = 0; npl < numPlayers; npl++){
            turnHands[npl] = HandCalculatorForOdds.calculateTurn(firstCards[npl], 
            		secondCards[npl], board, flopHands[npl]);
        }
    }
    
    private static void calculateHandAtRiver(Card[] board){
    	
        for(int npl = 0; npl < numPlayers; npl++){
            hands[npl] = HandCalculatorForOdds.calculateRiver(firstCards[npl], 
            		secondCards[npl], board, turnHands[npl]);
        }
    	
    }
    
    
    
    private static void calculateWinners(){

        if(numPlayers == 2){
        	
        	int res = hands[0].compareTo(hands[1]);
        	
        	if(res > 0){
        		contVittorie[0]++;
        	}
        	else if(res < 0){
        		contVittorie[1]++;
        	}
        }
        else{//multi player
        	boolean greaterThan, greaterThanEqual;
        	boolean[] sparePlayers;
        	int numOfSpares;
        	
        	for(int playerA = 0; playerA < numPlayers; playerA++){
        		greaterThan = greaterThanEqual = true;
        		sparePlayers = null;
        		numOfSpares = 0;

        		for(int playerB = 0; playerB < numPlayers; playerB++){
        			if(playerB == playerA)
        				continue;
        			
        			int res = hands[playerA].compareTo(hands[playerB]);
        			
        			if(res < 0){
        				greaterThan = greaterThanEqual = false;
        				break;
        			}
        			else if(res == 0){
        				greaterThan = false;
        				if(sparePlayers == null)
        					sparePlayers = new boolean[numPlayers];
        				
        				if(sparePlayers[playerA] == false){
        					sparePlayers[playerA] = true;
        					numOfSpares++;
        				}
        				if(sparePlayers[playerB] == false){
        					sparePlayers[playerB] = true;
        					numOfSpares++;
        				}
        			}
        		}

        		if(greaterThan){
        			contVittorie[playerA]++;
        			break;
        		}
        		else if(greaterThanEqual){
        			double incr = 1.0 / numOfSpares;
        			for(int i = 0; i < numPlayers; i++){
        				if(sparePlayers[i] == true)
        					contSpare[i] += incr;
        			}

        			break;
        		}
        	}
        	
        }
    }
    
    
    
    private static void calculateWinnersMonteCarlo(){

        if(numPlayersMC == 2){
        	
        	int res = handsMC[0].compareTo(handsMC[1]);
        	
        	if(res > 0){
        		winCountMC[0]++;
        	}
        	else if(res < 0){
        		winCountMC[1]++;
        	}
        }
        else{//multi player
        	boolean greaterThan, greaterThanEqual;
        	boolean[] sparePlayers;
        	int numOfSpares;
        	
        	for(int playerA = 0; playerA < numPlayersMC; playerA++){
        		greaterThan = greaterThanEqual = true;
        		sparePlayers = null;
        		numOfSpares = 0;

        		for(int playerB = 0; playerB < numPlayersMC; playerB++){
        			if(playerB == playerA)
        				continue;
        			
        			int res = handsMC[playerA].compareTo(handsMC[playerB]);
        			
        			if(res < 0){
        				greaterThan = greaterThanEqual = false;
        				break;
        			}
        			else if(res == 0){
        				greaterThan = false;
        				if(sparePlayers == null)
        					sparePlayers = new boolean[numPlayersMC];
        				
        				if(sparePlayers[playerA] == false){
        					sparePlayers[playerA] = true;
        					numOfSpares++;
        				}
        				if(sparePlayers[playerB] == false){
        					sparePlayers[playerB] = true;
        					numOfSpares++;
        				}
        			}
        		}

        		if(greaterThan){
        			winCountMC[playerA]++;
        			break;
        		}
        		else if(greaterThanEqual){
        			double incr = 1.0 / numOfSpares;
        			for(int i = 0; i < numPlayersMC; i++){
        				if(sparePlayers[i] == true)
        					spareCountMC[i] += incr;
        			}

        			break;
        		}
        	}
        	
        }
    }
    
    
    
    private static Card[] orderBoard(Card[] board){

    	Card t;
    	Card[] arr = new Card[5];
    	System.arraycopy(board, 0, arr, 0, board.length);
    	
        for(int i = 1; i < arr.length; i++){
        	if(arr[i] == null)
        		return arr;
        	
            for(int j = i; j > 0; j--){
                if(arr[j].isStronger(arr[j-1])){
                     t = arr[j];
                     arr[j] = arr[j-1];
                     arr[j-1] = t;
                }
            }
        }
        
        return arr;
    	
    }
    
    /**
     * Calculates the winning odds for the given hands, using the Monte Carlo approach.
     * @param firstCards the first cards of the holecards
     * @param secondCards the second cards of the holecards
     * @return a OldWinOdds object containing the results of the calculation
     */
    private static void calculateMonteCarlo(Card[] firstCards, Card[] secondCards, Card[] board, 
    				MonteCarloListener listener){
    	
    	numPlayersMC = firstCards.length;
    	
    	//se il giocatore è uno solo ritorna 100
        if(numPlayersMC == 1){
            return;
        }
    	
        if(random == null)
        	random = new Random();
        
        LinkedList<Card> cardsRemoved = new LinkedList<>();
        handsMC = new PokerHand[numPlayersMC];
        winCountMC = new int[numPlayersMC];//contatore delle vittorie
        int knownCards = 0;
        
        //rimuovo le carte dal mazzo
        for(int i = 0; i < numPlayersMC; i++){
            cardsRemoved.add(firstCards[i]);
            cardsRemoved.add(secondCards[i]);
        }
        if(board != null){
	        for(int i = 0; i < board.length && board[i] != null; i++){
	            cardsRemoved.add(board[i]);
	            knownCards++;
	        }
        }
        else
        	board = new Card[5];
        
        deckMC = Deck.createNewDeck(cardsRemoved);
    	
        monteCarloThread = new MonteCarloThread(board, listener, knownCards, null);
        monteCarloThread.start();
    }
    
    
    
    /*
     * Genera un board random, che viene ordinato utilizzando il sorting networks. Algoritmo ottenuto da:
     * 	http://pages.ripco.net/~jgamble/nw.html
     */
    private static Card[] randomBoard(Card[] board, int knownCards){
    	
    	for(int i = knownCards; i < 5; i++){
    		board[i] = deckMC[random.nextInt(deckMC.length)];
    	}
    	
    	sort(board, 0, 1);
    	sort(board, 3, 4);
    	sort(board, 2, 4);
    	sort(board, 2, 3);
    	sort(board, 1, 4);
    	sort(board, 0, 3);
    	sort(board, 0, 2);
    	sort(board, 1, 3);
    	sort(board, 1, 2);

    	return board;
    	
    }
    
    
    
    
    
    private static void sort(Card[] board, int x, int y){
    	if(board[x].getValue() < board[y].getValue()){
    		Card t = board[x];
    		board[x] = board[y];
    		board[y] = t;
    	}
    }
    
    
    /**
     * Calculates the winning odds for the given ranges of cards on the given board. The results are periodically
     * sent to the listener. The calculation goes on until you call the method 
	 * <code>stopMonteCarlo</code>.
     * @param ranges
     * @param board
     * @param listener
     */
    public static void calculateRangesMonteCarlo(Range[] ranges, Card[] board, MonteCarloListener listener){
    	
    	if(listener == null)
    		throw new NullPointerException("No listener found for Monte Carlo.");
    	
    	Holecards[] holecards = new Holecards[ranges.length];
    	ArrayList<Holecards[]> combos = new ArrayList<>();
    	
    	iterateOverRange(ranges, 0, board, combos, holecards);
    	
    	int knownCards = 0;
    	if(board != null && board[0] != null){
    		if(board[3] == null)
    			knownCards = 3;
    		else
    			knownCards = 4;
    	}
    	
    	numPlayersMC = ranges.length;
    	
		//se il giocatore è uno solo ritorna 100
        if(numPlayersMC == 1)
            return;

        handsMC = new PokerHand[numPlayersMC];
        winCountMC = new int[numPlayersMC];//contatore delle vittorie
		spareCountMC = new double[numPlayersMC];
    	
    	monteCarloThread = new MonteCarloThread(board, listener, knownCards, combos);
        monteCarloThread.start();
    }
    
    
    //itera il range creando una lista di tutte le combinazioni di holecards 
    private static void iterateOverRange(Range[] ranges, int ind, Card[] board,
			ArrayList<Holecards[]> combos, Holecards[] holecards) {

    	LinkedList<Holecards> range = ranges[ind].getCards();
    	boolean lastLoop = (ind == ranges.length - 1);
    	
    	if(lastLoop == false){
	    	for(Holecards cc : range){
	    		holecards[ind] = cc;
	    		iterateOverRange(ranges, ind + 1, board, combos, holecards);
	    	}
    	}
    	else{
    		Card[] cards;
    		Holecards[] holecardsCopy;
    		
			if(board != null && board[0] != null){
				int cardsOfBoard = 0;
				for(int i = 0; i < 5; i++){
					if(board[i] == null)
						break;
					cardsOfBoard++;
				}
				
				cards = new Card[holecards.length * 2 + cardsOfBoard];
				cardsOfBoard = 0;

				for(int i = holecards.length * 2; i < cards.length; i++){
					cards[i] = board[cardsOfBoard++];
				}
			}
			else
				cards = new Card[holecards.length * 2];
			
    		for(Holecards cc : range){
    			holecards[ind] = cc;
    			
	    		if(allCardsDifferent(holecards, cards) == false)
    				continue;

	    		holecardsCopy = new Holecards[holecards.length];
	    		System.arraycopy(holecards, 0, holecardsCopy, 0, holecards.length);
	    		combos.add(holecardsCopy);
	    	}
    	}
	}
    
    
    /**
     * Calculates and returns the winning odds for the given ranges on the given board.
     * @param ranges
     * @param board
     * @return
     */
    public static WinOdds calculateRanges(Range[] ranges, Card[] board){
    	
    	float[] odds = new float[ranges.length];
    	float[] spareOdds = new float[ranges.length];
    	Holecards[] holecards = new Holecards[ranges.length];
    	iterations = 0;
    	
    	iterateOverRangeAndCalculate(ranges, 0, board, odds, spareOdds, holecards);
    	
    	for(int i = 0; i < odds.length; i++){
    		odds[i] /= iterations;
    		spareOdds[i] /= iterations;
    	}

    	return new WinOdds(odds, spareOdds, holecards);
    	
    }
    
    
    
	private static void iterateOverRangeAndCalculate(Range[] ranges, int ind, Card[] board,
			float[] odds, float[] spareOdds, Holecards[] holecards) {

    	LinkedList<Holecards> range = ranges[ind].getCards();
    	boolean lastLoop = (ind == ranges.length - 1);
    	
    	if(lastLoop == false){
	    	for(Holecards cc : range){
	    		holecards[ind] = cc;
	    		iterateOverRangeAndCalculate(ranges, ind + 1, board, odds, spareOdds, holecards);
	    	}
    	}
    	else{
    		WinOdds winOdds;
    		Card[] cards, boardCopy = null;

			if(board != null && board[0] != null){
				int cardsOfBoard = 0;
				for(int i = 0; i < 5; i++){
					if(board[i] == null)
						break;
					cardsOfBoard++;
				}
				
				cards = new Card[holecards.length * 2 + cardsOfBoard];
				cardsOfBoard = 0;

				for(int i = holecards.length * 2; i < cards.length; i++){
					cards[i] = board[cardsOfBoard++];
				}
			}
			else
				cards = new Card[holecards.length * 2];
			
    		for(Holecards cc : range){
    			holecards[ind] = cc;
    			
	    		if(allCardsDifferent(holecards, cards) == false)
    				continue;
	    		
	    		if(board != null && board[0] != null){
	    			boardCopy = new Card[5];
	    			for(int i = 0; i < 5; i++){
	    				if(board[i] == null)
	    					break;
	    				
	    				boardCopy[i] = board[i];
	    			}
	    		}
	    		
	    		winOdds = calculate(holecards, boardCopy);
	    		iterations++;
	    		for(int i = 0; i < odds.length; i++){
	    			odds[i] += winOdds.getWinningOdds(holecards[i]);
	    			spareOdds[i] += winOdds.getSpareOdds(holecards[i]);
	    		}
	    	}
    	}
		
	}


	/**
	 * 
	 * @param hands le mani dei giocatori
	 * @param cards le carte del board o un array vuoto
	 * @return
	 */
	private static boolean allCardsDifferent(Holecards[] hands, Card[] cards){
		
		for(int i = 0; i < hands.length; i++){
			cards[i * 2] = hands[i].firstCard();
			cards[(i * 2) + 1] = hands[i].secondCard();
		}
		
		Card c;

		for(int i = 0; i < cards.length - 1; i++){
			c = cards[i];
			for(int j = i + 1; j < cards.length; j++){
				if(c.equals(cards[j]))
					return false;
			}
		}
		
		return true;
	}
    
	
	
	/*
	 * Questo thread viene utilizzato per il calcolo dei range utilizzando monte carlo. Tutte le possibili
	 * combinazioni di holecards tra i range vengono memorizzate in un array. Ad ogni iterazione viene scelta
	 * casualmente una combinazione, e vengono iterati n board.
	 * I risultati vengono inviati periodicamente al listener utilizzando un timer.
	 */
	private static class MonteCarloThread extends Thread {
		
		Card[] board;
		MonteCarloListener listener;
		int knownCards;//le carte del board
		ArrayList<Holecards[]> combos;
		boolean isRangeCalculation;
		
		/**
		 * 
		 * @param board
		 * @param listener un listener a cui notificare i risultati periodicamente
		 * @param knownCards il numero di carte conosciute del board
		 * @param combos nel caso del calcolo di range, contiene tutte le combinazioni di holecards
		 */
		MonteCarloThread(Card[] board, MonteCarloListener listener, int knownCards,
				ArrayList<Holecards[]> combos) {
			isMonteCarloRunning = true;
			this.board = board;
			this.listener = listener;
			this.knownCards = knownCards;
			this.combos = combos;
			isRangeCalculation = combos != null;
		}
		
		public void run(){
			
			Timer timer = new Timer();
			timer.schedule(new MonteCarloResultsTask(), 50, 200);
			int rnd;
			int dim = 0;
			Holecards[] combo;
			
			if(isRangeCalculation){
				dim = combos.size();
				if(dim == 0)
					return;
				
				int length = combos.get(0).length;
				firstCardsMC = new Card[length];
				secondCardsMC = new Card[length];
			}
			
			
			while(isMonteCarloRunning){
				
				//get a random combination and iterate over it for n times
				if(isRangeCalculation){
					if(random == null)
			        	random = new Random();
					rnd = random.nextInt(dim);
					combo = combos.get(rnd);
					
					for(int i = 0; i < combo.length; i++){
						firstCardsMC[i] = combo[i].firstCard();
						secondCardsMC[i] = combo[i].secondCard();
					}
					
			        LinkedList<Card> cardsRemoved = new LinkedList<>();
			        
			        //rimuovo le carte dal mazzo
			        for(int i = 0; i < numPlayersMC; i++){
			            cardsRemoved.add(firstCardsMC[i]);
			            cardsRemoved.add(secondCardsMC[i]);
			        }
			        
			        Card[] boardCopy = new Card[5];
			        if(knownCards != 0){ 
				        for(int i = 0; i < board.length && board[i] != null; i++){
				            cardsRemoved.add(board[i]);
				            boardCopy[i] = board[i];
				        }
			        }
			        
			        deckMC = Deck.createNewDeck(cardsRemoved);
					
					for(int i = 0; i < TRIALS_MONTE_CARLO; i++){
						iterations++;
			    		board = randomBoard(boardCopy, knownCards);
			    		for(int npl = 0; npl < numPlayersMC; npl++){
			                handsMC[npl] = HandCalculator.calculateDirectly(firstCardsMC[npl], 
			                		secondCardsMC[npl], boardCopy);
			            }
			            calculateWinnersMonteCarlo();
					}
				}
				else{//singola coppia di holecards
				
					iterations++;
		    		board = randomBoard(board, knownCards);
		    		for(int npl = 0; npl < numPlayersMC; npl++){
		                handsMC[npl] = HandCalculator.calculateDirectly(firstCardsMC[npl], 
		                		secondCardsMC[npl], board);
		            }
		            calculateWinnersMonteCarlo();
				}
			}
			timer.cancel();
			
		}
		
		
		private class MonteCarloResultsTask extends TimerTask {

			@Override
			public void run() {
				float[] odds = new float[numPlayersMC];
				float[] spareOdds = new float[numPlayersMC];
				for(int i = 0; i < numPlayersMC; i++){
		            odds[i] = (float) ((100.0 * winCountMC[i]) / iterations);
		            spareOdds[i] = (float) ((100.0 * spareCountMC[i]) / iterations);
		        }
		 
		        WinOdds winningOdds = new WinOdds(odds, spareOdds, 
		        		Holecards.buildHolecards(firstCardsMC, secondCardsMC));
		        listener.onResultsReceived(winningOdds);
			}
			
		}
	}
	
	
    
	
	public static abstract class MonteCarloListener {
		
		public abstract void onResultsReceived(WinOdds winningOdds);
		
	}
	
    /**
     * This method must be called in order to stop the calculation of the winning odds 
     * using the monte carlo approach.
     */
	public static void stopMonteCarlo() {
		
		isMonteCarloRunning = false; 
		
	}
}
