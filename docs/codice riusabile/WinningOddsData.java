package com.calculator;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Arrays;
import java.util.LinkedList;

import com.basic.Card;
import com.basic.CardValue;
import com.basic.CardsCouple;
import com.basic.Holecards;
import com.basic.WinOdds;
import com.utili.Deck;

public class WinningOddsData {

	//the holecards of all the combinations of starting hands
	private static StartingHand[] startingHands;
	
	private static Node[] nodes;

	public static final File WINNING_ODDS_TREE_FILE = new File("odds.dll");
	
	
	/**
	 * Creates the file containing the winning odds.
	 * @param args
	 */
	public static void main(String[] args) {
		makeTree();
	}

	private static void makeTree(){
		initStartingHands();
		initNodes();
		
		Node[] sons;
		Card a, b, c, d;
		WinOdds res;
		Holecards[] holecards;
		LinkedList<PairOdds> listOdds;
		
		for(int q = 0; q < nodes.length; q++){
			sons = nodes[q].sons;
			
			for(int w = 0; w < sons.length; w++){
				listOdds = new LinkedList<>();
				
				for(int i = 0; i < 4; i++){
					a = new Card(nodes[q].firstVal, i);
					for(int j = 0; j < 4; j++){
						b = new Card(nodes[q].secondVal, j);
						for(int h = 0; h < 4; h++){
							c = new Card(sons[w].firstVal, h);
							for(int k = 0; k < 4; k++){
								d = new Card(sons[w].secondVal, k);
								holecards = (new Holecards[]
										{new Holecards(a, b), new Holecards(c, d)});
								
								if(allCardsDifferent(holecards) == false)
									continue;

								res = OddsCalculator.calculate(holecards, null, 0, 0);
								matchRes(res, holecards, listOdds);
							}
						}
					}
				}
				sons[w].resultsList = listOdds;
			}
		}
		
		try {
			ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(new File("newodds.dll")));
			out.writeObject(nodes);
			out.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	
	private static void matchRes(WinOdds res, Holecards[] holecards, LinkedList<PairOdds> listOdds){
		boolean found = false;
		float[] perc;
		float[] percArg = res.getWinningOdds();
		
	    for(PairOdds pair : listOdds) {
			perc = pair.odds;
			
			float diff = perc[0] - percArg[0];
			
			if(diff == 0 || (diff > 0 && diff <= 0.00001) || (diff < 0 && diff >= -0.00001)){
				 diff = perc[1] - percArg[1];
				 
				 if(diff == 0 || (diff > 0 && diff <= 0.00001) || (diff < 0 && diff >= -0.0001)){
					 found = true;
					 break;
				 }
			}
		}
		
		if(found == false){
			short[] indexes = new short[]{indexOfCards(holecards[0]), indexOfCards(holecards[1])};
			listOdds.add(new PairOdds(indexes, percArg));
			/*
			//System.out.println("______________\n");
			//System.out.println("holecards: "+holecards[0].toString()+" vs "+holecards[1].toString());
			//System.out.println(res);*/
		}
	}
	
	
	private static short indexOfCards(Holecards cards){
		StartingHand hand = new StartingHand(cards);
		int ind = Arrays.binarySearch(startingHands, hand);
		
		if(ind < 0){
			hand.invert();
			ind = Arrays.binarySearch(startingHands, hand);
			
			if(ind < 0)
				throw new NullPointerException("Hand not found: "+cards);
		}
		
		return (short) ind;
	}
	
	
	
	private static boolean allCardsDifferent(Holecards[] hands){
		
		Card[] cards = new Card[hands.length * 2];
		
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
	
	
	
	private static void initStartingHands(){
		
		Card[] deck = Deck.getDefaultDeck();
		Card a, b;
		int cont = 0;
		startingHands = new StartingHand[1326];
		
		for(int i = 51; i > 0; i--){
			a = deck[i];
			for(int j = i-1; j >= 0; j--){
				b = deck[j];
				
				if(!a.equals(b)){
					startingHands[cont] = new StartingHand(a, b);
					cont++;
				}
			}
		}
	}
	
	
	private static void initNodes(){
		nodes = new Node[91];
		int cont = 0;
		
		for(int i = CardValue.ACE; i >= 0; i--){
			for(int j = i; j >= 0; j--){
				nodes[cont++] = new Node(i, j, true);
				//System.out.println("padre: "+CardValue.toString(i)+CardValue.toString(j));
			}
		}
	}
	
	
	private static class Node implements Serializable, Comparable{
		
		private static final long serialVersionUID = -8062674733342137204L;
		
		byte firstVal, secondVal;
		Node[] sons;//solo se il nodo è padre
		LinkedList<PairOdds> resultsList;//solo se il nodo è figlio
		
		Node(int val1, int val2, boolean isFather){
			firstVal = (byte) val1;
			secondVal = (byte) val2;
			
			if(isFather){

				LinkedList<Node> sonsList = new LinkedList<>();
				Node n;

				for(int i = val2; i >= 0; i--){
					n = new Node(val1, i, false);
					//System.out.println("------  "+CardValue.toString(val1)+CardValue.toString(i));
					sonsList.add(n);
				}
				val1--;
				
				for(int i = val1; i >= 0; i--){
					for(int j = i; j >= 0; j--){
						n = new Node(i, j, false);
						//System.out.println("------  "+CardValue.toString(i)+CardValue.toString(j));
						sonsList.add(n);
					}
				}
				
				sons = sonsList.toArray(new Node[sonsList.size()]);
			}
			else
				resultsList = new LinkedList<PairOdds>();
		}

		@Override
		public int compareTo(Object other) {
			CardsCouple cc = (CardsCouple) other;
			int otherFirstVal = cc.getFirstValue();
			
			if(firstVal == otherFirstVal){
				return Integer.compare(cc.getSecondValue(), secondVal);
	        }
			
			return firstVal > otherFirstVal ? -1 : 1;
		}
		
		public String toString(){
			return CardValue.toString(firstVal) + CardValue.toString(secondVal);
		}
		
	}
	
	
	
	private static class StartingHand implements Comparable<StartingHand>{

		Card firstCard, secondCard;
		int firstValue, secondValue;
		
		StartingHand(Card a, Card b){
			firstCard = a;
			secondCard = b;
			firstValue = a.getValue();
			secondValue = b.getValue();
		}
		
		StartingHand(Holecards cards){
			firstCard = cards.firstCard();
			secondCard = cards.secondCard();
			firstValue = firstCard.getValue();
			secondValue = secondCard.getValue();
		}
		
		
		@Override
		public int compareTo(StartingHand other) {

			if(this.firstValue == other.firstValue){
				if(this.firstCard.getSuit() == other.firstCard.getSuit()){
					if(this.secondValue == other.secondValue){
						 return Integer.compare(other.secondCard.getSuit(), this.secondCard.getSuit());
					}

					return other.secondValue > this.secondValue ? 1 : -1;
				}
				return other.firstCard.getSuit() > this.firstCard.getSuit() ? 1 : -1;
	        }
			
			return other.firstValue > this.firstValue ? 1 : -1;
		}
		
		public String toString(){
			return firstCard.toString()+secondCard;
		}
		
		void invert(){
			Card temp = firstCard;
			int tempVal = firstValue;
			
			firstCard = secondCard;
			secondCard = temp;
			firstValue = secondValue;
			secondValue = tempVal;
		}
		
		boolean isPair(){
			return firstValue == secondValue;
		}
	}
	
	
	
	/**
	 * Retrieves and returns the winning odds for 2 players.
	 * @param holecards the holecards of the two players.
	 * @return
	 */
	public static WinOdds getWinningOdds(Holecards[] holecards){
		
		if(holecards.length != 2)
			throw new NullPointerException("The method must be called only for 2 players.");
		
		if(startingHands == null)
			initStartingHands();
		
		if(nodes == null)
			readNodes();
		
		boolean inverted = !holecards[0].isStronger(holecards[1]);
		Holecards[] cards = new Holecards[2];
		if(inverted){
			cards[0] = holecards[1];
			cards[1] = holecards[0];
		}
		else{
			cards[0] = holecards[0];
			cards[1] = holecards[1];
		}

		int indFirst = Arrays.binarySearch(nodes, cards[0]);
		
		if(indFirst < 0)
			throw new NullPointerException("Hand not found: "+cards[0]);
		
		Node[] sons = nodes[indFirst].sons;
		int indSecond = Arrays.binarySearch(sons, cards[1]);
		
		if(indSecond < 0)
			throw new NullPointerException("Hand not found: "+cards[1]);
		
		LinkedList<PairOdds> resList = sons[indSecond].resultsList;
		float[] res = matchCardsInResultList(resList, cards);
		
		return new WinOdds(res, cards);
	}
	
	
	private static int[] createPattern(StartingHand[] holecards){
		
		Card[] cards = {holecards[0].firstCard, holecards[0].secondCard, 
				holecards[1].firstCard, holecards[1].secondCard};
		int[] pattern = {-1, -1, -1, -1};
		int suit;
		boolean patternUsed;
		int contPatternsUsed = 0;
		
		for(int i = 0; i < 4; i++){
			if(pattern[i] < 0)
				pattern[i] = i;
			else
				continue;
			
			patternUsed = false;
			suit = cards[i].getSuit();
			
			for(int j = i; j < 4; j++){
				if(suit == cards[j].getSuit()){
					pattern[j] = contPatternsUsed;
					patternUsed = true;
				}
			}
			
			if(patternUsed == true)
				contPatternsUsed++;
		}
		//System.out.println(Arrays.toString(pattern));
		return pattern;
	}
	
	
	private static int[] flipPairPattern(int[] pattern, int numCouple){
		int firstVal = pattern[0 + (2 * numCouple)];
		int secondVal = pattern[1 + (2 * numCouple)];
		int[] newPattern = new int[4];
		System.arraycopy(pattern, 0, newPattern, 0, 4);
		
		if(numCouple == 0){
			for(int i = 2; i < 4; i++){
				if(pattern[i] == firstVal)
					newPattern[i] = secondVal;
				else if(pattern[i] == secondVal)
					newPattern[i] = firstVal;
			}
		}
		else{
			int temp = pattern[2];
			newPattern[2] = pattern[3];
			newPattern[3] = temp;
		}
		
		return newPattern;
	}
	
	
	private static boolean matchPatterns(int[] patternA, int[] patternB){
		if(patternA[0] == patternB[0] && patternA[1] == patternB[1] && 
				patternA[2] == patternB[2] && patternA[3] == patternB[3]){
			
			return true;
		}
		
		return false;
	}
	
	
	
	
	private static boolean patternsAreEqual(int[] patternA, int[] patternB, StartingHand[] entryCards,
							boolean onlyEqualPatterns){
		
		if(matchPatterns(patternA, patternB) == true)
			return true;
		
		//solo patterns identici e non anche simili
		if(onlyEqualPatterns == true)
			return false;
		
		
		if(entryCards[0].isPair() && entryCards[1].isPair()){//4 modi di flippare il pattern
			int[] tempPattern = flipPairPattern(patternA, 0);
			if(matchPatterns(tempPattern, patternB))
				return true;
			
			tempPattern = flipPairPattern(tempPattern, 1);
			if(matchPatterns(tempPattern, patternB))
				return true;
			
			tempPattern = flipPairPattern(patternA, 1);
			if(matchPatterns(tempPattern, patternB))
				return true;
			
			tempPattern = flipPairPattern(tempPattern, 0);
			if(matchPatterns(tempPattern, patternB))
				return true;
		}
		else if(entryCards[0].isPair()){//inverti la posizione della prima coppia
			int[] tempPattern = flipPairPattern(patternA, 0);
			if(matchPatterns(tempPattern, patternB))
				return true;
		}
		else if(entryCards[1].isPair()){//inverti la posizione della seconda coppia
			int[] tempPattern = flipPairPattern(patternA, 1);
			if(matchPatterns(tempPattern, patternB))
				return true;
			
			StartingHand firstCards = entryCards[0];
			StartingHand secondCards = entryCards[1];
			
			if(firstCards.firstValue > secondCards.firstValue 
					&& firstCards.secondValue > secondCards.firstValue){
				tempPattern = flipPairPattern(patternA, 0);
				if(matchPatterns(tempPattern, patternB))
					return true;
				
				tempPattern = flipPairPattern(tempPattern, 1);
				if(matchPatterns(tempPattern, patternB))
					return true;
			}
		}
		else{ 
			StartingHand firstCards = entryCards[0];
			StartingHand secondCards = entryCards[1];
			
			if(firstCards.firstValue > secondCards.firstValue 
					&& firstCards.secondValue > secondCards.firstValue){
				int[] tempPattern = flipPairPattern(patternA, 0);
				if(matchPatterns(tempPattern, patternB))
					return true;
			}
			if(firstCards.firstValue > secondCards.firstValue && secondCards.secondValue > firstCards.secondValue){
				int[] tempPattern = flipPairPattern(patternA, 1);
				if(matchPatterns(tempPattern, patternB))
					return true;
			}
		}
		
		return false;
	}
	
	
	
	private static float[] matchCardsInResultList(LinkedList<PairOdds> resList, Holecards[] holecards) {
		
		StartingHand[] hands = {new StartingHand(holecards[0]), new StartingHand(holecards[1])};
		int[] holecardsPattern = createPattern(hands);
		int[] entryPattern;
		StartingHand[] entryCards;
		int[][] patterns = new int[resList.size()][];
		int ind = 0;
		
		//primo ciclo, cerca solo patterns identici
	   for(PairOdds pair : resList){
	    	entryCards = pair.getStartingHands();
	    	entryPattern = createPattern(entryCards);
	    	patterns[ind++] = entryPattern;
	    	//System.out.println(entryCards[0]+" "+entryCards[1]);
	    	//System.out.println(Arrays.toString(pair.odds)+"\n_______");
	    	
	    	if(patternsAreEqual(holecardsPattern, entryPattern, entryCards, true))
	    		return pair.odds;
	    }

	    ind = 0;
	    //secondo ciclo, cerca anche patterns simili
	    for(PairOdds pair : resList){
	    	entryCards = pair.getStartingHands();
	    	entryPattern = patterns[ind++];
	    	//System.out.println(entryCards[0]+" "+entryCards[1]);
	    	//System.out.println(Arrays.toString(pair.odds)+"\n_______");
	    	
	    	if(patternsAreEqual(holecardsPattern, entryPattern, entryCards, false))
	    		return pair.odds;
    		
	    }
	   
	   
	    throw new NullPointerException("No match found for "+holecards[0]+" vs "+holecards[1]);
	}

	
	//reads the nodes from file
	private static void readNodes(){
		try{
			InputStream is = new FileInputStream(WINNING_ODDS_TREE_FILE);
			ObjectInputStream in = new ObjectInputStream(is);
			nodes = (Node[]) in.readObject();
			in.close();
			
		}catch(IOException e){
			e.printStackTrace();
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		}
	}
	
	
	private static class PairOdds implements Serializable{
		
		private static final long serialVersionUID = -4827294110849062154L;
		
		short[] indexes;
		float[] odds;
		
		PairOdds(short[] indexes, float[] odds){
			this.indexes = indexes;
			this.odds = odds;
		}
		
		StartingHand[] getStartingHands(){
			StartingHand first = startingHands[indexes[0]];
			StartingHand second = startingHands[indexes[1]];
	    	return new StartingHand[]{first, second};
		}
		
	}
	
}
