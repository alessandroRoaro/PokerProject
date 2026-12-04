package com.calculator;

import java.util.LinkedList;

import com.basic.Card;
import com.basic.CardValue;
import com.basic.Draw;
import com.basic.Holecards;
import com.basic.PokerHand;


/**
 * This class is used for calculating the poker hands during the calculation of the winning odds with
 * {@link OddsCalculator}. 
 * @author alex
 *
 */
public class HandCalculatorForOdds {

	
	
	public static PokerHand test(Holecards holecards, Card[] board){
    	if(holecards == null)
    		return null;
    	
        if(board[2] == null)
        	return null;
        if(board[3] == null)
        	return calculateFlop(holecards.firstCard(), holecards.secondCard(), board);
        if(board[4] == null){
        	PokerHand ptFlop = calculateFlop(holecards.firstCard(), holecards.secondCard(), board);
        	return calculateTurn(holecards.firstCard(), holecards.secondCard(), board, ptFlop);
        }
        else{
        	PokerHand ptOld = calculateFlop(holecards.firstCard(), holecards.secondCard(), board);
        	ptOld = calculateTurn(holecards.firstCard(), holecards.secondCard(), board, ptOld);
        	return calculateRiver(holecards.firstCard(), holecards.secondCard(), board, ptOld);
        }
    }
	
	

	public static PokerHand calculateFlop(Card c1, Card c2, Card[] board){
    	//contatori per le coppie
        int coppie1 = 1, coppie2 = 1;
    	Card[] arr = new Card[5];
    	int[] val = new int[5];//array con i valori delle carte
    	int value = -1, val1 = -1, val2 = -1, kicker = -1;
    	PokerHand pt = null;
    	
    	makeOrderedArray(c1, c2, board, arr);
    	makeValuesArray(val, arr);

        //conto le coppie
    	for(int i = 0; i < 4; i++){
            value = val[i];
            if(value == val[i + 1]){
                if(val1 == -1 || value == val1){
                    coppie1++;
                    if(val1 == -1)
                    	val1 = value;
                }
                else if(val2 == -1 || value == val2){
                	coppie2++;
                	if(val2 == -1)
                		val2=value;
            	}
            }
        }
        
        //***PAIR***
        if(coppie1 + coppie2 == 3){
            //i casi sono 4, a seconda della posizione della coppia
            //nell'array
            if(val[0] == val[1])
                pt = new PokerHand(PokerHand.PAIR, val1, val[2], val[3], val[4], -1, null);
            else if(val[1] == val[2])
                pt = new PokerHand(PokerHand.PAIR, val1, val[0], val[3], val[4], -1, null);
            else if(val[2] == val[3])
            	pt = new PokerHand(PokerHand.PAIR, val1, val[0], val[1], val[4], -1, null);
            else
            	pt  =new PokerHand(PokerHand.PAIR, val1, val[0], val[1], val[2], -1, null);
            
        }
        
        //****DOPPIA PAIR*****
        else if(coppie1 == 2 && coppie2 == 2){

            if(val[0] == val[1]){
                if(val[2] == val[3])
                    kicker = val[4];
                else
                    kicker = val[2];
            }
            else
                kicker=val[0];

            pt = new PokerHand(PokerHand.TWO_PAIRS, val1, val2, kicker, -1, -1, null);

        }

        //*****THREE_OF_A_KIND*****
        else if(coppie1 == 3 && coppie2 == 1){

            if(val[0] == val[1])
                pt = new PokerHand(PokerHand.THREE_OF_A_KIND, val1, val[3], val[4], -1, -1, null);
            else if(val[1] == val[2])
            	pt = new PokerHand(PokerHand.THREE_OF_A_KIND, val1, val[0], val[4], -1, -1, null);
            else
            	pt = new PokerHand(PokerHand.THREE_OF_A_KIND, val1, val[0], val[1], -1, -1, null);
            
        }
        
        
       //se la somma delle carte accoppiate è 5 può essere solo full o poker
        else if(coppie1 + coppie2 == 5){
        	
        	//****FULL_HOUSE **
            if(coppie1 == 3)
            	return pt = new PokerHand(PokerHand.FULL_HOUSE, val1, val2, -1, -1, -1, null);
            else if(coppie2 == 3)
            	return pt = new PokerHand(PokerHand.FULL_HOUSE, val2, val1, -1, -1, -1, null);
            
            
            //****  FOUR_OF_A_KIND***
            else{
                if(val[0] == val[3])
                    kicker = val[4];
                else
                    kicker = val[0];

                return pt = new PokerHand(PokerHand.FOUR_OF_A_KIND, val1, kicker, -1, -1, -1, null);
            }
        }
        
        
        //cerco la scala
    	boolean scala = false;
    	int maxScala = -1;
    	
    	if(coppie1 == 1){
    		if(val[0] == CardValue.ACE){
    			if(val[4] == CardValue.TEN){
    				scala = true;
    				maxScala = 4;
    			}
    			else if(val[4] + val[1] + val[2] + val[3] == 6){//straight to five
    				scala = true;
	    			maxScala = 3;
    			}
    		}
    		else{
    			if(val[0] - val[4] == 4){
    				scala = true;
	    			maxScala = 4;
    			}
    		}
    	}
    	
    	LinkedList<Draw> draws = null;
		
    	//look for a flush
    	int flushSuit = -1;
    	int flushCount = 0;
    	
    	for(int i = 0; i < 3; i++){
    		flushSuit = arr[i].getSuit();
        	flushCount = 0;
        	for(int h = i; h < 5; h++){
	        	if(arr[h].getSuit() == flushSuit)
	        		flushCount++;
        	}
        	if(flushCount > 2){
    			break;
        	}
        }
    	
    	if(scala == true){
    		
    		if(flushCount > 4){
    			if(val[maxScala] == CardValue.ACE)
            		return pt = new PokerHand(PokerHand.ROYAL_FLUSH,-1, -1, -1, -1, -1,null);

            	else
            		return pt = new PokerHand(PokerHand.STRAIGHT_FLUSH, val[maxScala], -1, -1, -1, -1,null);
    		}
    		
    		pt = new PokerHand(PokerHand.STRAIGHT, val[maxScala], -1, -1, -1, -1,draws);
    	}
    	else{
    		draws = new LinkedList<>();

    		//inizializzo scala con eventuale asso in testa e coda
        	int[] arrScala = null;
        	if(val[0] == CardValue.ACE){
            	arrScala = new int[6];
            	arrScala[5] = val[0];
            	
            	for(int i = 0; i < 5; i++){
            		arrScala[i] = val[i];
            	}
            }
            else
            	arrScala = val;

        	//cerca draw di scala
        	int ordinalA, ordinalB, ordinalDiff, holesCount, contScalaDraw = 1;
        	boolean backdoorFound = false, straightDrawAdded = false,
        			straightToFive = false;
        	
        	for(int j = 0; j < arrScala.length - 2; j++){
        		holesCount = 0;
        		straightToFive = false;
        		contScalaDraw = 1;
        		
        		for(int i = j; i < arrScala.length - 1; i++){
        			ordinalA = arrScala[i + 1];
            		ordinalB = arrScala[i];
            		
            		if(ordinalA > ordinalB){//è un asso
            			ordinalA = -1;
            			straightToFive = true;
            		}
            		
            		ordinalDiff = ordinalB - ordinalA;
            		
            		if(ordinalDiff > 3)
            			break;
            		if(ordinalDiff == 1)
            			contScalaDraw++;
            		else if(ordinalDiff == 2){
            			if(++holesCount > 2 || (holesCount == 2 && backdoorFound == true))
            				break;
            			else
            				contScalaDraw++;
            		}
            		else if(ordinalDiff == 3){
            			if(backdoorFound == false && holesCount == 0){
	            			contScalaDraw++;
	            			holesCount = 2;
            			}
            			else
            				break;
            		}
            		else //equal
            			continue;
            		
            		if(contScalaDraw == 4)
            			break;
            		else if(contScalaDraw == 3)
            			backdoorFound = true;
        		}
        		
    			if(contScalaDraw == 4){
            		if(holesCount == 1)
            			draws.add(Draw.GUTSHOT_STRAIGHT_DRAW);
            		else{
            			if(straightToFive)
            				draws.add(Draw.GUTSHOT_STRAIGHT_DRAW);
            			else
            				draws.add(Draw.OPENENDED_STRAIGHT_DRAW);
            		}
            		straightDrawAdded = true;
            		break;
    			}
        	}
        	
        	if(straightDrawAdded == false && backdoorFound == true)
        		draws.add(Draw.BACKDOOR_STRAIGHT_DRAW);
    	}

    	if(flushCount > 4)
    		return makeFlush(arr, flushSuit, draws);
    	
    	
    	if(draws == null)
    		draws = new LinkedList<>();
    	
    	//draws a colore
    	if(flushCount > 2){
    		if(flushCount == 4)
        		draws.add(Draw.FLUSH_DRAW);
        	else if(flushCount == 3)
        		draws.add(Draw.BACKDOOR_FLUSH_DRAW);
    	}
    	
    	
        // ****CARTA ALTA****
        if(pt == null){
        	pt = new PokerHand(PokerHand.HIGH_CARD, val[0],val[1],val[2],val[3],val[4], draws);
        }
        
        pt.setDraws(draws);
        
        return pt;
    	
    }
	
	
	
	
	
	
	/**
     * Calcola il Punto al turn a partire dal Punto ottenuto al flop.
     */
    public static PokerHand calculateTurn(Card c1, Card c2, Card[] board, PokerHand ptFlop){
    	if(ptFlop == null)
    		return null;
    	
    	int pokerHandFlop = ptFlop.getPokerHand();
    	
    	//contatori per le coppie
        int coppie1 = 1, coppie2 = 1;
    	Card[] arr = new Card[6];
    	int[] val = new int[6];//array con i valori delle carte
    	int value = -1, val1 = -1, val2 = -1, kicker = -1;
    	PokerHand pt = null;
    	
    	makeOrderedArray(c1, c2, board, arr);
    	makeValuesArray(val, arr);
        
        //se il PokerHando al flop non è scala, colore o scala colore, conto le coppie e cerco coppia, 
        //doppia coppia, tris, full o poker
        if(pokerHandFlop != PokerHand.FLUSH && pokerHandFlop != PokerHand.STRAIGHT
        		&& pokerHandFlop != PokerHand.STRAIGHT_FLUSH){

        	for(int i = 0; i < 5; i++){
                value = val[i];
                if(value == val[i + 1]){
                    if(val1 == -1 || value == val1){
                        coppie1++;
                        if(val1 == -1)
                        	val1 = value;
                    }
                    else if(val2 == -1 || value == val2){
                    	coppie2++;
                    	if(val2 == -1)
                    		val2=value;
                	}
                }
            }
	        
	      //***PAIR***
	        if(coppie1 + coppie2 == 3){
	            //i casi sono 4, a seconda della posizione della coppia
	            //nell'array
	            if(val[0] == val[1])
	                pt = new PokerHand(PokerHand.PAIR, val1, val[2], val[3], val[4], -1, null);
	            else if(val[1] == val[2])
	                pt = new PokerHand(PokerHand.PAIR, val1, val[0], val[3], val[4], -1, null);
	            else if(val[2] == val[3])
	            	pt = new PokerHand(PokerHand.PAIR, val1, val[0], val[1], val[4], -1, null);
	            else
	                pt  =new PokerHand(PokerHand.PAIR, val1, val[0], val[1], val[2], -1, null);
	        }
	        
	      //****DOPPIA PAIR*****
	        else if(coppie1 == 2 && coppie2 == 2){
	            //cerco kicker
	            if(val[0] == val[1]){
	                if(val[3] == val[2])
	                    kicker=val[4];
	                else
	                    kicker=val[2];}
	            else
	                kicker=val[0];

	            pt = new PokerHand(PokerHand.TWO_PAIRS, val1, val2, kicker, -1, -1, null);

	        }
	        
	      //*****THREE_OF_A_KIND*****
	        else if(coppie1 == 3 && coppie2 == 1){
	        	
	        	if(val[0] == val[1])
	        		pt = new PokerHand(PokerHand.THREE_OF_A_KIND, val1, val[3], val[4], -1, -1, null);
	            else if(val[1] == val[2])
	            	pt = new PokerHand(PokerHand.THREE_OF_A_KIND, val1, val[0], val[4], -1, -1, null);
	            else
	            	pt = new PokerHand(PokerHand.THREE_OF_A_KIND, val1, val[0], val[1], -1, -1, null);
	        	
	        }
	        
	        //se la somma delle carte accoppiate è più di 4 può essere solo full o poker
	        else if(pokerHandFlop > PokerHand.PAIR && (coppie1 + coppie2) > 4){
	        	
	        	//****FULL_HOUSE HOUSE **
	            if(coppie1 == 3 || coppie2 == 3){
	                if(coppie1 == 3)
	                	return pt = new PokerHand(PokerHand.FULL_HOUSE, val1, val2, -1, -1, -1, null);
	                
                	return pt = new PokerHand(PokerHand.FULL_HOUSE, val2, val1, -1, -1, -1, null);
	            }
	            
	            //****  FOUR_OF_A_KIND***
	            else{

	                if(val[0] == val[3])
	                    kicker = val[4];
	                else
	                    kicker = val[0];
	                
	                if(coppie1 == 4)
	                	return pt = new PokerHand(PokerHand.FOUR_OF_A_KIND, val1, kicker, -1, -1, -1, null);
	                
                	return pt = new PokerHand(PokerHand.FOUR_OF_A_KIND, val2, kicker, -1, -1, -1, null);
	            }
	        }
        }
    	
        LinkedList<Draw> drawsFlop = ptFlop.getDraws();
        LinkedList<Draw> draws = new LinkedList<Draw>();
        boolean scala = false;
        int carteInScala = 1;
        int minScala = -1; //valore più basso della scala
        int couples = 0;//è = 1 se c'è una coppia in mezzo alla scala
        int flushSuit = -1;
        Card[] arrScala = null;
        int ordinalA, ordinalB;
        int flushCount = 0;
        
        //cerca una scala solo se al flop c'erano draw
        if(coppie1 + coppie2 < 4 && (pokerHandFlop >= PokerHand.STRAIGHT  || 
        		drawsFlop.contains(Draw.GUTSHOT_STRAIGHT_DRAW) || drawsFlop.contains(Draw.OPENENDED_STRAIGHT_DRAW))){
        	
        	arrScala = initDoubleAceArray(arr, val);
            
            for(minScala = 0; minScala < arrScala.length - 1; minScala++){
            	
            	ordinalA = arrScala[minScala + 1].getValue();
            	ordinalB = arrScala[minScala].getValue();
            	
            	if(carteInScala == 5){
	        		if(ordinalA == ordinalB){
	        			couples++;
	        			continue;
	        		}
	        		else{
	        			break;
	        		}
	        	}
            	
            	if(ordinalA > ordinalB)//è un asso
            		ordinalA = -1;   //il due è 0, il tre 1 ecc.
            	
                if(ordinalA == ordinalB - 1){
                	carteInScala++;
                }
                else if(ordinalA == ordinalB){
                    couples++;
                }
                else{//resetta o esci
                	if(minScala > 2)
                		break;
                	carteInScala = 1;
                	couples = 0;
                }
            }
            //minScala--;

            if(carteInScala > 4){
                scala = true;
                
                //se la scala è al cinque e l'asso è accoppiato
                if(arrScala[minScala].getValue() == CardValue.ACE &&
                		arrScala[1].getValue() == CardValue.ACE){
                	couples++;
                }
            }
        }
	        
        //cerco colore
        if(coppie1 + coppie2 < 5 && (pokerHandFlop >= PokerHand.FLUSH ||
        		drawsFlop.contains(Draw.BACKDOOR_FLUSH_DRAW) || drawsFlop.contains(Draw.FLUSH_DRAW))){

        	//look for a flush
        	for(int i = 0; i < 3; i++){
        		flushSuit = arr[i].getSuit();
            	flushCount = 0;
            	for(int h = i; h < 6; h++){
    	        	if(arr[h].getSuit() == flushSuit)
    	        		flushCount++;
            	}
            	if(flushCount > 3){
        			break;
            	}
            }
        }
        
        if(scala == true){
    		
    		if(flushCount > 4){
    			carteInScala = 0;
            	int maxValue = -1;

                if(couples == 0){
                	
                	for(int i = minScala - 4; i <= minScala; i++){
                        if(arrScala[i].getSuit() == flushSuit)
                            carteInScala++;
                        else
                        	carteInScala = 0;
                    }
                	
                	if(carteInScala > 4)
                    	maxValue = arrScala[minScala - 4].getValue();
                	//cerca una scala più bassa di quella trovata finora
                    else if(carteInScala == 4 && minScala != arrScala.length - 1){
                    	ordinalA = arrScala[minScala + 1].getValue();
                    	ordinalB = arrScala[minScala].getValue();
                    	
                    	if(ordinalA > ordinalB)//è un asso
                    		ordinalA = -1;
                    	
                    	if(ordinalA == (ordinalB - 1) && arrScala[minScala + 1].getSuit() == flushSuit){
                    		carteInScala = 5;
                    		maxValue = arrScala[minScala - 3].getValue();
                    	}
                    }
                }
                else{
                	int[] res = searchStraightFlushWithPairedBoard(arrScala, flushSuit);
                	carteInScala = res[0];
                	maxValue = res[1];
                }
                
                //se carteInScala è > 4, significa che c'è una scala colore
                if(carteInScala > 4){
                	if(maxValue == CardValue.ACE)
                        return pt = new PokerHand(PokerHand.ROYAL_FLUSH, -1, -1, -1, -1, -1, null);
                    
                	else
                        return pt = new PokerHand(PokerHand.STRAIGHT_FLUSH, maxValue,-1, -1, -1, -1, null);
                }
                else
                	return makeFlush(arr, flushSuit, draws);
    		}
    		
    		if(arrScala[minScala].getValue() == CardValue.ACE)
        		pt = new PokerHand(PokerHand.STRAIGHT, CardValue.FIVE,-1,-1,-1,-1, null);
    		else
    			pt = new PokerHand(PokerHand.STRAIGHT, arrScala[minScala - 4 - couples].getValue(),
        			-1, -1, -1, -1, draws);
    	}
        else{
        	
        	//cerca draw di scala solo se c'era un backdoor straight draw
        	if(drawsFlop.contains(Draw.BACKDOOR_STRAIGHT_DRAW)){
            	
        		if(arrScala == null)
        			arrScala = initDoubleAceArray(arr, val);
        		
            	//cerca draw di scala
            	int ordinalDiff, contScalaDraw = 1;
            	boolean holeFound, straightToFive = false;
            	
            	for(int j = 0; j < arrScala.length - 2; j++){
            		holeFound = false;
            		straightToFive = false;
            		contScalaDraw = 1;
            		
            		for(int i = j; i < arrScala.length - 1; i++){
            			ordinalA = arrScala[i + 1].getValue();
                		ordinalB = arrScala[i].getValue();
                		
                		if(ordinalA > ordinalB){//è un asso
                			ordinalA = -1;
                			straightToFive = true;
                		}
                		
                		ordinalDiff = ordinalB - ordinalA;
                		
                		if(ordinalDiff > 2)
                			break;
                		if(ordinalDiff == 1)
                			contScalaDraw++;
                		else if(ordinalDiff != 0){//ordinalDiff == 2
                			if(holeFound == true){
                				contScalaDraw = 1;
                				break;
                			}
                			else{
                				contScalaDraw++;
                				holeFound = true;
                			}
                		}
                		else //equal
                			continue;
                		
                		if(contScalaDraw == 4){
                			if(holeFound)
                    			draws.add(Draw.GUTSHOT_STRAIGHT_DRAW);
                    		else{
                    			if(straightToFive)
                    				draws.add(Draw.GUTSHOT_STRAIGHT_DRAW);
                    			else
                    				draws.add(Draw.OPENENDED_STRAIGHT_DRAW);
                    		}
                			break;
                		}
            		}
            	}
        	}
        	else if(drawsFlop.contains(Draw.GUTSHOT_STRAIGHT_DRAW))
        		draws.add(Draw.GUTSHOT_STRAIGHT_DRAW);
        	else if(drawsFlop.contains(Draw.OPENENDED_STRAIGHT_DRAW))
        		draws.add(Draw.OPENENDED_STRAIGHT_DRAW);
        }
        
        if(flushCount > 4)
    		return makeFlush(arr, flushSuit, draws);
    	
    	//draws a colore
        if(flushCount == 4)
    		draws.add(Draw.FLUSH_DRAW);
        
        
        // ****CARTA ALTA****
        if(pt == null){
            pt = new PokerHand(PokerHand.HIGH_CARD, val[5],val[4],val[3],val[2],val[1], null);
        }
        
        pt.setDraws(draws);
        
        return pt;
    	
    }
    
    
    
    
    
    
    /**
     * Calcola il Punto al river a partire dal Punto ottenuto al turn. 
     * Nota: al river non possono essere presenti draw.
     */
    public static PokerHand calculateRiver(Card c1, Card c2, Card[] board, PokerHand ptTurn){
    	if(ptTurn == null)
    		return null;
    	
    	int pokerHandTurn = ptTurn.getPokerHand();
    	if(pokerHandTurn == PokerHand.ROYAL_FLUSH)
    		return ptTurn;
    	
    	//contatori per le coppie
        int coppie1 = 1, coppie2 = 1, coppie3 = 1;
    	Card[] arr = new Card[7];
    	int[] val = new int[7];//array con i valori delle carte
    	int value = -1, val1 = -1, val2 = -1, val3 = -1, kicker = -1;
    	PokerHand pt = null;
    	
    	makeOrderedArray(c1, c2, board, arr);
    	makeValuesArray(val, arr);
        
        //se la mano al flop non è scala, colore o scala colore, conto le coppie e cerco coppia, 
        //doppia coppia, tris, full o poker
        if(pokerHandTurn != PokerHand.FLUSH && pokerHandTurn != PokerHand.STRAIGHT &&
        		pokerHandTurn != PokerHand.STRAIGHT_FLUSH){
        	
        	//conto le coppie
            for(int i= 0; i < 6; i++){
                value = val[i];
                if(value == val[i + 1]){
                    if(val1 == -1 || value == val1){
                        coppie1++;
                        val1=value;
                    }
                    else if(val2==-1 || value == val2){
                        	coppie2++;
                          val2=value;
                    }
                    else{
                        coppie3++;
                        val3=value;
                    }
                }
            }
            
	      //***PAIR***
	        if(coppie1 + coppie2 == 3){
	            //i casi sono 4, a seconda della posizione della coppia
	            //nell'array
	        	if(val[0] == val[1])
	        		pt = new PokerHand(PokerHand.PAIR, val1, val[2], val[3], val[4], -1, null);
	        	else if(val[1] == val[2])
	                pt = new PokerHand(PokerHand.PAIR, val1, val[0], val[3], val[4], -1, null);
	            else if(val[2] == val[3])
	                pt = new PokerHand(PokerHand.PAIR, val1, val[0], val[1], val[4], -1, null);
	            else
	            	pt = new PokerHand(PokerHand.PAIR, val1, val[0], val[1], val[2], -1, null);
	        }
	        
	      //****DOPPIA PAIR*****
	        else if(coppie1 == 2 && coppie2 == 2 && coppie3 != 3){
	            //cerco kicker
	            if(val[0] == val[1]){
	                if(val[2] == val[3])
	                    kicker=val[4];
	                else
	                    kicker=val[2];}
	            else
	                kicker=val[0];

	            pt = new PokerHand(PokerHand.TWO_PAIRS, val1, val2, kicker, -1,  -1, null);

	        }
	        
	      //*****THREE_OF_A_KIND*****
	        else if(coppie1 == 3 && coppie2 == 1){
	        
	        	if(val[0] == val[1])
	        		pt = new PokerHand(PokerHand.THREE_OF_A_KIND, val1, val[3], val[4], -1,  -1, null);
	            else if(val[1] == val[2])
	            	pt = new PokerHand(PokerHand.THREE_OF_A_KIND, val1, val[0], val[4], -1,  -1, null);
	            else
	            	pt = new PokerHand(PokerHand.THREE_OF_A_KIND, val1, val[0], val[1], -1,  -1, null);
	        	
	        	
	        }
	        
	        //se la somma delle carte accoppiate è più di 5 può essere solo full o poker
	        else if(pokerHandTurn > PokerHand.PAIR && 
	        		(coppie1 + coppie2 + coppie3) > 5 && (coppie1 > 2 || coppie2 > 2 || coppie3 > 2)){
	        	
	        	//****  FOUR_OF_A_KIND***
	        	if(coppie1 == 4 || coppie2 == 4){
	        		//cerco kicker
	                if(val[0] == val[3])
	                    kicker = val[4];
	                else
	                    kicker = val[0];
	                
	                if(coppie1 == 4)
	                	return pt = new PokerHand(PokerHand.FOUR_OF_A_KIND, val1, kicker, -1, -1, -1, null);
	                
                	return pt = new PokerHand(PokerHand.FOUR_OF_A_KIND, val2, kicker, -1, -1, -1, null);
	        	}
	        	
	        	//****FULL_HOUSE HOUSE **
	        	else{
	                if(coppie1 == 3)
	                	return pt = new PokerHand(PokerHand.FULL_HOUSE, val1, val2, -1, -1, -1, null);
	                else if(coppie2 == 3)
	                	return pt = new PokerHand(PokerHand.FULL_HOUSE, val2, val1, -1, -1, -1, null);
	                
                	return pt = new PokerHand(PokerHand.FULL_HOUSE, val3, val1, -1, -1, -1, null);
	            }
	        }
        }
        
        LinkedList<Draw> drawsTurn = ptTurn.getDraws();
        int minScala = -1; //valore più basso della scala
        boolean scala = false;
        
        int carteInScala = 1; //contatore delle carte consecutive
        int couples = 0;//contatore delle coppie in mezzo alla scala
        Card[] arrScala = null;
        int ordinalA, ordinalB;
        	
    	//cerco scala solo se c'erano draw al turn 
        if(pokerHandTurn >= PokerHand.STRAIGHT || drawsTurn.contains(Draw.OPENENDED_STRAIGHT_DRAW) 
        		|| drawsTurn.contains(Draw.GUTSHOT_STRAIGHT_DRAW)){
	    	arrScala = initDoubleAceArray(arr, val);
	
	    	for(minScala = 0; minScala < arrScala.length - 1; minScala++){
	        	
	        	ordinalA = arrScala[minScala + 1].getValue();
	        	ordinalB = arrScala[minScala].getValue();
	        	
	        	if(carteInScala == 5){
	        		if(ordinalA == ordinalB){
	        			couples++;
	        			continue;
	        		}
	        		else{
	        			break;
	        		}
	        	}
	        	
	        	if(ordinalA > ordinalB)//è un asso
	        		ordinalA = -1;   //il due è 0, il tre 1 ecc.
	        	
	            if(ordinalA == ordinalB - 1)
	            	carteInScala++;
	            else if(ordinalA == ordinalB)
	                couples++;
	            else{//resetta
	            	if(minScala > 3)
	            		break;
	            	carteInScala = 1;
	            	couples = 0;
	            }
	        }
	        //minScala--;
	
	        if(carteInScala > 4){
	            scala = true;
	            
	            //se la scala è al cinque e l'asso è accoppiato
	            if(arrScala[minScala].getValue() == CardValue.ACE &&
	            		arrScala[1].getValue() == CardValue.ACE){
	            	couples++;
	            	
	            	if(arrScala[2].getValue() == CardValue.ACE)
	            		couples++;
	            }
	        }
        }
        
        int flushSuit = -1;
        int contColore = 0;
        
        //cerco il colore
        if(coppie1 + coppie2 < 5 && (pokerHandTurn >= PokerHand.FLUSH ||
        		drawsTurn.contains(Draw.BACKDOOR_FLUSH_DRAW) || drawsTurn.contains(Draw.FLUSH_DRAW))){
	        for(int i = 0; i < 3; i++){
	        	flushSuit = arr[i].getSuit();
	        	for(int h = i; h < 7; h++){
		        	if(arr[h].getSuit() == flushSuit)
		        		contColore++;
	        	}
	        	if(contColore > 4){
	        		break;
	        	}
	        	contColore = 0;	
	        }
        }
		
        
        if(contColore > 4){

            //se è stata trovata anche una scala, il punto può essere
            //scala colore o scala reale
            if(scala == true){
            	
            	carteInScala = 0;
            	int maxValue = -1;

                if(couples == 0){

                	for(int i = minScala - 4; i <= minScala; i++){
                        if(arrScala[i].getSuit() == flushSuit)
                            carteInScala++;
                        else
                        	carteInScala = 0;
                    }
                    
                    if(carteInScala > 4)
                    	maxValue = arrScala[minScala - 4].getValue();
                    //cerca una scala più bassa di quella trovata finora
                    else if(carteInScala == 4 && minScala != arrScala.length - 1){
                    	ordinalA = arrScala[minScala + 1].getValue();
                    	ordinalB = arrScala[minScala].getValue();
                    	
                    	if(ordinalA > ordinalB)//è un asso
                    		ordinalA = -1;

                    	if(ordinalA == (ordinalB - 1) && arrScala[minScala + 1].getSuit() == flushSuit){
                    		carteInScala = 5;
                    		maxValue = arrScala[minScala - 3].getValue();
                    	}
                    	//caso in cui le ultime due carte non considerate siano una coppia e si uniscano alla scala
                    	else if(minScala == arrScala.length - 3){
                    		int ordinalC = arrScala[arrScala.length - 1].getValue();
                    		if(ordinalA == (ordinalB -1) && ordinalC == ordinalA && 
                    				arrScala[arrScala.length - 1].getSuit() == flushSuit){
                    			carteInScala = 5;
                        		maxValue = arrScala[minScala - 3].getValue();
                    		}
                    	}
                    }
                    else if(carteInScala == 3 && minScala < arrScala.length - 2){
                    	ordinalA = arrScala[minScala + 2].getValue();
                    	ordinalB = arrScala[minScala + 1].getValue();
                    	int ordinalC = arrScala[minScala].getValue();
                    	
                    	if(ordinalA > ordinalB)//è un asso
                    		ordinalA = -1;

                    	if(ordinalB == (ordinalC - 1) && ordinalA == (ordinalC - 2) &&
                    			arrScala[minScala + 1].getSuit() == flushSuit &&
                    			arrScala[minScala + 2].getSuit() == flushSuit){
                    		carteInScala = 5;
                    		maxValue = arrScala[minScala - 2].getValue();
                    	}
                    }
                }
                else{
                	int[] res = searchStraightFlushWithPairedBoard(arrScala, flushSuit);
                	carteInScala = res[0];
                	maxValue = res[1];
                }
                
                //se carteInScala è > 4, significa che c'è una scala colore
                if(carteInScala > 4){
                	if(maxValue == CardValue.ACE){
                        return pt = new PokerHand(PokerHand.ROYAL_FLUSH, -1, -1, -1, -1, -1, null);
                    }
                    else{
                        return pt = new PokerHand(PokerHand.STRAIGHT_FLUSH, maxValue, -1, -1, -1, -1, null);
                    }
                }
                else{
                	return makeFlush(arr, flushSuit, null);
                }
            }
            
            else{//altrimenti setto il punto a colore
            	return makeFlush(arr, flushSuit, null);
            }
        }
        //se non è colore
        else if(scala == true){
        	if(arrScala[minScala].getValue() == CardValue.ACE)
        		return pt = new PokerHand(PokerHand.STRAIGHT, CardValue.FIVE,-1,-1,-1,-1, null);
        	
        	return pt = new PokerHand(PokerHand.STRAIGHT, arrScala[minScala - 4 - couples].getValue(),
        			-1, -1, -1, -1, null);
        }
      
        
        // ****CARTA ALTA****
        if(pt == null){
            pt = new PokerHand(PokerHand.HIGH_CARD, val[0],val[1],val[2],val[3],val[4], null);
        }
        
        return pt;
    	
    }
    
    
    
    private static void makeOrderedArray(Card c1, Card c2, Card[] board, Card[] arr){
    	
    	int dim = arr.length;
    	
    	//creo un array unendo le carte del board e le hole cards e lo ordino
        for(int i = 0; i < dim - 2; i++){
            arr[i] = board[i];
        }
        
        arr[dim - 2] = c1;
        arr[dim - 1] = c2;
        
        //ordino l'array in ordine crescente
        Card t;
        for(int i = dim - 2; i < dim; i++){
            for(int j = i; j > 0; j--){
                if(arr[j].isStronger(arr[j - 1])){
                     t = arr[j - 1];
                     arr[j - 1] = arr[j];
                     arr[j] = t;
                }
                else
                	break;
            }
        }
    }
    
    
    private static void makeValuesArray(int[] val, Card[] arr){
    	
    	//creo l'array con i valori delle carte
        for(int i = 0; i < arr.length; i++){
            val[i] = arr[i].getValue();
        }
    	
    }
	
    
    /**
     * Cerca una scala colore in un board con qualche carta accoppiata. 
     * @param arrScala
     * @param flushSuit
     * @return un array di int con nella posizione 0 un int che rappresenta il numero di carte in scala, 
     * e in posizione 1 un int che rappresenta il value massimo della scala
     */
    private static int[] searchStraightFlushWithPairedBoard(Card[] arrScala, int flushSuit){
    	LinkedList<Card> tempList = new LinkedList<Card>();
    	int carteInScala = 1, ordinalA, ordinalB;
    	int maxValue = -1;
    	
    	for(int i = 0; i < arrScala.length; i++){
    		if(arrScala[i].getSuit() == flushSuit)
    			tempList.add(arrScala[i]);
    	}
    	
    	Card first = tempList.getFirst();
    	if(first.getValue() == CardValue.ACE)
    		tempList.addLast(first);
    	
    	Card[] arrScalaColore = new Card[tempList.size()];
    	tempList.toArray(arrScalaColore);

    	for(int i = 0; i < arrScalaColore.length - 1; i++){
    		ordinalA = arrScalaColore[i + 1].getValue();
        	ordinalB = arrScalaColore[i].getValue();
        	
        	if(ordinalA > ordinalB)//è un asso
        		ordinalA = -1;   //il due è 0, il tre 1 ecc.
        	
            if(ordinalA == ordinalB - 1){
            	if(++carteInScala > 4){
            		maxValue = arrScalaColore[i - 3].getValue();
            		break;
            	}
            }
            else
            	carteInScala = 1;
    	}
    	
    	return new int[]{carteInScala, maxValue};
    }
    
    
    private static PokerHand makeFlush(Card[] arr, int flushSuit, LinkedList<Draw> draws){
    	int cont = 0;
    	int[] values = new int[5];
    	
    	for(int i = 0; i < arr.length; i++){
    		if(arr[i].getSuit() == flushSuit){
    			values[cont] = arr[i].getValue();
    			
    			if(++cont == 5)
    				break;
    		}
    	}
    	
    	return new PokerHand(PokerHand.FLUSH, values[0], values[1], values[2], values[3], values[4], draws);
    }
    
    
    private static Card[] initDoubleAceArray(Card[] arr, int[] val){
    	
    	if(val[0] == CardValue.ACE){
    		Card[] arrScala = new Card[arr.length + 1];
    		arrScala[arr.length] = arr[0];
        	
        	for(int i = 0; i < arr.length; i++){
        		arrScala[i] = arr[i];
        	}
        	return arrScala;
        }
        
    	return arr;
    }
	
}
