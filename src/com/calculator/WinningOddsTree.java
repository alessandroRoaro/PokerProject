package com.calculator;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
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


/**
 * The winning percentages of every possible combination of two hands are stored in a file: to retrieve them,
 * use the method getWinningOdds.
 * @author alex
 *
 */
/*
 * Il file è strutturato come segue:
 * 
 * - 1° livello: nodi che contengono int i quali rappresentano due valori di carte. Ogni nodo contiene un array 
 * di nodi figli.
 * - 2° livello: i nodi figli contengono int che rappresentano due valori di carte, di forza minore o uguale a 
 * quelle del padre. Ogni nodo figlio contiene una lista di risultati.
 * - 3° livello: la lista contiene tutte le probabilità di vittoria con risultati diversi per le combinazioni di
 * carte del padre e del figlio. Ogni combinazione è specificata da un pattern, dipendente dalla posizione dei 
 * diversi semi tra le carte. Per cercare la combinazione corrispondente alla mano desiderata, vengono effettuate
 * operazioni di pattern matching.
 */
public class WinningOddsTree {

	//the holecards of all the combinations of starting hands
	private static StartingHand[] startingHands;
	
	private static Node[] nodes;

	public static final File WINNING_ODDS_TREE_FILE = new File("odds.dll");
	
	
	/**
	 * Creates the file containing the winning odds.
	 * @param args
	 */
	public static void main(String[] args) {
		//makeTree();
		printTree();
	}

	
	private static void printTree(){
		readNodes();
		Node[] sons;
		Card a, b, c, d;
		WinOdds res;
		Holecards[] holecards;
		LinkedList<PairOdds> listOdds;
		
		try{
			File file = new File("tree.txt");
			FileWriter fw = new FileWriter(file);
			BufferedWriter bw = new BufferedWriter(fw);
			
			for(int q = 0; q < nodes.length; q++){
				sons = nodes[q].sons;
				bw.append("-"+CardValue.toString(nodes[q].firstVal)+CardValue.toString(nodes[q].secondVal)+"\n");
				
				for(int w = 0; w < sons.length; w++){
					bw.append("*"+CardValue.toString(sons[w].firstVal)+CardValue.toString(sons[w].secondVal)+"\n");
					listOdds = sons[w].resultsList;
					
					for(PairOdds odds : listOdds){
						bw.append(Arrays.toString(odds.pattern)+odds.odds[0]+"|"+odds.odds[1]+"\n");
					}
				}
			}
			
			bw.close();
		}catch(IOException e){
			e.printStackTrace();
		}
		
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

								res = OddsCalculator.calculate(holecards, null);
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
			StartingHand[] hands = { new StartingHand(holecards[0]), new StartingHand(holecards[1]) };
			byte[] pattern = createPattern(hands);
			listOdds.add(new PairOdds(pattern, percArg));
			/*
			//System.out.println("______________\n");
			//System.out.println("holecards: "+holecards[0].toString()+" vs "+holecards[1].toString());
			//System.out.println(res);*/
		}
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
		
		boolean isPair(){
			return firstValue == secondValue;
		}
	}
	
	
	
	/**
	 * Retrieves and returns the winning odds for 2 players.
	 * @param holecards the holecards of the two players.
	 * @return an object in which are stored the results. It's not garanteed that the results will have the same
	 * order as the given holecards. To get the correct result, use the method getWinningOdds of WinOdds.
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
	
	
	private static byte[] createPattern(StartingHand[] holecards){
		
		Card[] cards = {holecards[0].firstCard, holecards[0].secondCard, 
				holecards[1].firstCard, holecards[1].secondCard};
		byte[] pattern = {-1, -1, -1, -1};
		int suit;
		boolean patternUsed;
		byte contPatternsUsed = 0;
		
		for(byte i = 0; i < 4; i++){
			if(pattern[i] < 0)
				pattern[i] = i;
			else
				continue;
			
			patternUsed = false;
			suit = cards[i].getSuit();
			
			for(byte j = i; j < 4; j++){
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
	
	
	private static byte[] flipPairPattern(byte[] pattern, int numCouple){
		byte firstVal = pattern[0 + (2 * numCouple)];
		byte secondVal = pattern[1 + (2 * numCouple)];
		byte[] newPattern = new byte[4];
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
			byte temp = pattern[2];
			newPattern[2] = pattern[3];
			newPattern[3] = temp;
		}
		
		return newPattern;
	}
	
	
	private static boolean matchPatterns(byte[] patternA, byte[] patternB){
		if(patternA[0] == patternB[0] && patternA[1] == patternB[1] && 
				patternA[2] == patternB[2] && patternA[3] == patternB[3]){
			
			return true;
		}
		
		return false;
	}
	
	
	
	
	private static boolean patternsAreEqual(byte[] patternA, byte[] patternB, StartingHand[] entryCards,
							boolean onlyEqualPatterns){
		
		if(matchPatterns(patternA, patternB) == true)
			return true;
		
		//solo patterns identici e non anche simili
		if(onlyEqualPatterns == true)
			return false;
		
		
		if(entryCards[0].isPair() && entryCards[1].isPair()){//4 modi di flippare il pattern
			byte[] tempPattern = flipPairPattern(patternA, 0);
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
			byte[] tempPattern = flipPairPattern(patternA, 0);
			if(matchPatterns(tempPattern, patternB))
				return true;
		}
		else if(entryCards[1].isPair()){//inverti la posizione della seconda coppia
			byte[] tempPattern = flipPairPattern(patternA, 1);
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
				byte[] tempPattern = flipPairPattern(patternA, 0);
				if(matchPatterns(tempPattern, patternB))
					return true;
			}
			if(firstCards.firstValue > secondCards.firstValue && secondCards.secondValue > firstCards.secondValue){
				byte[] tempPattern = flipPairPattern(patternA, 1);
				if(matchPatterns(tempPattern, patternB))
					return true;
			}
		}
		
		return false;
	}
	
	
	
	private static float[] matchCardsInResultList(LinkedList<PairOdds> resList, Holecards[] holecards) {
		
		StartingHand[] hands = {new StartingHand(holecards[0]), new StartingHand(holecards[1])};
		byte[] holecardsPattern = createPattern(hands);
		
		//primo ciclo, cerca solo patterns identici
	   for(PairOdds pair : resList){
	    	if(patternsAreEqual(holecardsPattern, pair.pattern, hands, true))
	    		return pair.odds;
	    }

	    //secondo ciclo, cerca anche patterns simili
	    for(PairOdds pair : resList){
	    	if(patternsAreEqual(holecardsPattern, pair.pattern, hands, false))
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
		
		byte[] pattern;
		float[] odds;
		
		PairOdds(byte[] pattern, float[] odds){
			this.pattern = pattern;
			this.odds = odds;
		}
	}
	
}
