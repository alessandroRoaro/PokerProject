package com.basic;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.StringTokenizer;
import java.util.Comparator;

import com.exceptions.CardFormatException;
import com.exceptions.InvalidInputException;

/**
 * A range represents a set of cards.
 * @author alex
 *
 */
public class Range {

	private LinkedList<Holecards> cards;
	private static Holecards[] handsRanking;
	
	public static final String HAND_RANKING_FILE = "HandRankings.txt";
	
	/**
	 * Creates a range for the given set of cards.
	 * @param cards a list of the combinations of cards
	 */
	public Range(LinkedList<Holecards> cards){
		this.cards = cards;
	}
	
	/**
	 * Create a range for a single couple of cards.
	 * @param card
	 */
	public Range(Holecards card){
		cards = new LinkedList<Holecards>();
		cards.add(card);
	}
	
	
	/**
	 * Returns a range made of the best x% of cards excluded the best y%, where x and y are the parameters
	 * endPerc and startPerc.
	 * @param startPerc
	 * @param endPerc
	 * @return
	 */
	public static Range getRangeFromPercentile(double startPerc, double endPerc){

		if(handsRanking == null){
			try{
				initHandsRanking();
			}catch(IOException e){
				e.printStackTrace();
			}
		}

		int start, end;
		if(startPerc == 0)
			start = 0;
		else
			start = (int) (startPerc * 1325 / 100);
		
		end = (int) (endPerc * 1325 / 100);
		
		if(start < 0 || start > 1325 || end < 0 || end > 1325 || start > end)
			throw new InvalidInputException("Wrong parameters from percentile: start "+startPerc+" end "+endPerc);
		
		LinkedList<Holecards> handsCombos = new LinkedList<Holecards>();
		
		for(int i = start; i < end; i++){
			handsCombos.add(handsRanking[i]);
		}
		
		if(handsCombos.size() == 0)
			return new Range(handsCombos);

		//controlla che le prime combinazioni in testa siano complete, altrimenti rimuovile
		CardsCouple cc = handsCombos.getFirst().toCardsCouple();
		boolean remove = false;
		int size = handsCombos.size();
		
		if(cc.isPair()){
			if(size < 6 || !cc.equals(handsCombos.get(5)))
				remove = true;
		}
		else if(cc.isSuited()){
			if(size < 4 || !cc.equals(handsCombos.get(3)))
				remove = true;
		}
		else{
			if(size < 12 || !cc.equals(handsCombos.get(11)))
				remove = true;
		}
		
		while(remove){
			if(handsCombos.getFirst().toCardsCouple().equals(cc))
				handsCombos.remove();
			else
				remove = false;
		}
		
		//controlla che le combinazioni in coda siano complete, altrimenti aggiungile
		cc = handsCombos.getLast().toCardsCouple();
		boolean add = false;
		size = handsCombos.size();

		if(cc.isPair()){
			if(size < 6 || !cc.equals(handsCombos.get(size - 6)))
				add = true;
		}
		else if(cc.isSuited()){
			if(size < 4 || !cc.equals(handsCombos.get(size - 4)))
				add = true;
		}
		else{
			if(size < 12 || !cc.equals(handsCombos.get(size - 12)))
				add = true;
		}
		
		CardsCouple temp;
		while(add == true && end < 1326){
			temp = handsRanking[end].toCardsCouple();
			
			if(temp.equals(cc))
				handsCombos.add(handsRanking[end]);
			else
				add = false;
			end++;
		}
		
		return new Range(handsCombos);
		
	}
	
	
	/**
	 * Reads a range of cards from a string. The input string can contain one or more tokens, which sintax must be
	 * like one of the following examples; each token must be separated by a comma:
	 * <ul>
	 * <li>KhTd: specific hand
	 * <li>QQ: all the 6 combinations of the pair
	 * <li>T9s: the 4 suited combinations of T9
	 * <li>T9o: 12 offsuited combinations
	 * <li>T9: all the suited combinations + the offsuited combinations
	 * <li>JJ+: all the pairs greater than or equal to JJ
	 * <li>Q4s+: all the suited queens from Q4 to QJ
	 * <li>Q4o+: all the offsuited queens from Q4 to QJ
	 * <li>Q4+: all the suited queens + all the offsuited queens from Q4 to QJ
	 * <li>QQ-99: all the pairs from QQ to 99
	 * <li>T7s-T3s: all the suited tens from T7 to T3
	 * <li>T7o-T3o: all the offsuited tens from T7 to T3
	 * <li>T7-T3: all the suited tens + all the offsuited tens from T7 to T3
	 * <li>98s-65s: all the suited connectors from 98 to 65
	 * <li>T8o-53o: all the offsuited one-gappers from T8 to 53
	 * <li>96-52: all the suited + offsuited two-gappers from 96 to 52
	 * <li>10%: the best 10% of the hands
	 * <li>10%-20%: the best 20% of the hands, excluded the best 10%
	 * </ul>
	 * <br>
	 * The returned <code>Range</code> object contains an ordered list of CardsCouple without duplicates.
	 * @param s the input string
	 * @return
	 * @throws CardFormatException if the input string contains an invalid token
	 */
	public static Range parseRange(String s) throws CardFormatException{

		s = s.replaceAll(" ", "");
		StringTokenizer tokenizer = new StringTokenizer(s, ",");
		String token;
		LinkedList<Holecards> range = new LinkedList<>();
		int val1, val2, val3, length, div;
		boolean suited = false, all;
		char c0, c1;
		
		while(tokenizer.hasMoreTokens()){
			
			token = tokenizer.nextToken();
			length = token.length();
			all = false;
			
			if((div = token.indexOf('%')) != -1){//es. 10%-20%
				if(token.contains("-")){
					int start, end;
					try{
						start = Integer.parseInt(token.substring(0, div));
						end = Integer.parseInt(token.substring(div + 2, token.length() - 1));
					}catch(NumberFormatException e){
						throw new CardFormatException("Parsing error for: "+s);
					}
					
					if(start > end || start > 100 || start < 0 || end > 100 || end < 0)
						throw new CardFormatException("Parsing error for: "+s);
					
					return getRangeFromPercentile(start, end);
				}
				else{//es. 20%
					int end;
					try{
						end = Integer.parseInt(token.substring(0, div));
					}catch(NumberFormatException e){
						throw new CardFormatException("Parsing error for: "+s);
					}
					
					if(end <= 0 || end > 100)
						throw new CardFormatException("Parsing error for: "+s);
					
					return getRangeFromPercentile(0, end);
				}
			}
			
			c0 = token.charAt(0);
			c1 = token.charAt(1);
			val1 = CardValue.parseValue(c0);
			
			if(token.charAt(length - 1) == '+'){
				
				if(c0 == c1){//es. QQ+
					if(length != 3)
						throw new CardFormatException("Parsing error for: "+s);
					
					for(int i = val1; i <= CardValue.ACE; i++)
						addCombos(range, i, i, false);
				}
				else if(length == 3)//es. T7+
					all = true;
				else if(token.charAt(2) == 's')//es. T7s+
					suited = true;
				else if(token.charAt(2) == 'o')//es. T7o+
					suited = false;
				else
					throw new CardFormatException("Parsing error for: "+s);
				
				val2 = CardValue.parseValue(c1);
				
				if(all || suited){
					for(int i = val2; i < val1; i++)
						addCombos(range, val1, i, true);
				}
				if(all || suited == false){
					for(int i = val2; i < val1; i++)
						addCombos(range, val1, i, false);
				}
				
				continue;
			}
			else if((div = token.indexOf('-')) > 0){
				
				if(c0 == c1){//es. QQ-99
					if(length != 5 || token.charAt(2) != '-')
						throw new CardFormatException("Parsing error for: "+s);
					
					val2 = CardValue.parseValue(token.charAt(3));
					
					if(token.charAt(3) != token.charAt(4) || val2 >= val1)
						throw new CardFormatException("Parsing error for: "+s);
						
					for(int i = val2; i <= val1; i++)
						addCombos(range, i, i, false);
					
					continue;
				}
				else if(c0 == token.charAt(div + 1)){//es. T7-T3
					if(length == 5){
						val2 = CardValue.parseValue(token.charAt(1));
						val3 = CardValue.parseValue(token.charAt(4));
						
						all = true;
					}
					else if(length == 7){
						if(token.charAt(2) == token.charAt(6)){
							if(token.charAt(2) == 's')
								suited = true;
							else if(token.charAt(2) == 'o')
								suited = false;
							else
								throw new CardFormatException("Parsing error for: "+s);
							
							val2 = CardValue.parseValue(token.charAt(1));
							val3 = CardValue.parseValue(token.charAt(5));
						}
						else
							throw new CardFormatException("Parsing error for: "+s);
					}
					else
						throw new CardFormatException("Parsing error for: "+s);
					
					if(val2 > val1 || val3 == val1 || val3 >= val2)
						throw new CardFormatException("Parsing error for: "+s);
					
					if(all || suited){
						for(int i = val3; i <= val2; i++)
							addCombos(range, val1, i, true);
					}
					if(all || suited == false){
						for(int i = val3; i <= val2; i++)
							addCombos(range, val1, i, false);
					}
					
					continue;
				}
				
				//es. T9-87
				val2 = CardValue.parseValue(c1);
				val3 = CardValue.parseValue(token.charAt(div + 1));
				int diff = val1 - val2;
				
				if(diff < 0 || val1 == val3 || diff != (val3 - CardValue.parseValue(token.charAt(div + 2))))
					throw new CardFormatException("Parsing error for: "+s);
				
				if(length == 5)
					all = true;
				else if(length == 7){
					if(token.charAt(2) == token.charAt(6)){
						if(token.charAt(2) == 's')
							suited = true;
						else if(token.charAt(2) == 'o')
							suited = false;
						else
							throw new CardFormatException("Parsing error for: "+s);
					}
					else
						throw new CardFormatException("Parsing error for: "+s);
				}
				else
					throw new CardFormatException("Parsing error for: "+s);
				
				if(all || suited){
					for(int i = val3; i <= val1; i++)
						addCombos(range, i, i - diff, true);
				}
				if(all || suited == false){
					for(int i = val3; i <= val1; i++)
						addCombos(range, i, i - diff, false);
				}
				
				continue;
			}
			else if(length == 4){//es. 8d7c
				Card first = Card.parseCarta(token.substring(0, 2));
				Card second = Card.parseCarta(token.substring(2, 4));
				Holecards cc = new Holecards(first, second);
				range.add(cc);
				
				continue;
			}
			else{
				if(c0 == c1){//es. KK
					if(length != 2)
						throw new CardFormatException("Parsing error for: "+s);
					
					addCombos(range, val1, val1, false);
				}
				else{
					val2 = CardValue.parseValue(c1);
					
					if(length == 3){
						c0 = token.charAt(2);
						
						if(val2 > val1 || !(c0 == 's' || c0 == 'o'))
							throw new CardFormatException("Parsing error for: "+s);
						
						if(c0 == 's')
							suited = true;
						else if(c0 == 'o')
							suited = false;
					}
					else if(length == 2)
						all = true;
					else
						throw new CardFormatException("Parsing error for: "+s);
					
					if(all || suited)
						addCombos(range, val1, val2, true);
					if(all || suited == false)
						addCombos(range, val1, val2, false);
					
					continue;
				}
			}
		}

		sortAndRemoveDuplicates(range);

		return new Range(range);
		
	}
	
	/**
	 * Returns a string representing this range.
	 */
	public String toString(){
		
		LinkedList<CardsCouple> hands = new LinkedList<>();
		LinkedList<CardsCouple> temp = new LinkedList<>();
		int count = 1;
		CardsCouple hand = null;
		boolean group = false;

		//raggruppo le mani dove possibile
		for(Holecards cc : cards){
			if(hand == null || !cc.equalValues(hand)){
				group = false;
				hand = cc;
				count = 1;
				
				if(temp.size() != 0){
					hands.addAll(temp);
					temp.clear();
				}
				temp.add(hand);
			}
			else{
				hand = cc;
				count++;
				if(count < 4){
					temp.add(hand);
					continue;
				}
				if(hand.isPair() && count == 6)
					group = true;
				else if(hand.isSuited() && count == 4)
					group = true;
				else if(!hand.isSuited() && count == 12)
					group = true;
				
				if(group == true){
					hands.add(new CardsCouple(hand.getFirstValue(), hand.getSecondValue(), hand.isSuited()));
					temp.clear();
					count = 1;
				}
			}
		}
		
		if(temp.size() != 0)
			hands.addAll(temp);

		StringBuilder builder = new StringBuilder();
		String token = "";
		CardsCouple startHand = null;
		hand = null;

		//leggo le coppie
		for(CardsCouple cc : hands){
			if(cc.isPair()){
				if(hand == null){
					hand = cc;
					token = hand.toString();
					startHand = hand;
				}
				else if(cc.getFirstValue() == hand.getFirstValue() - 1){
					hand = cc;
					if(startHand.getFirstValue() == CardValue.ACE)
						token = hand+"+";
					else
						token = startHand+"-"+hand;
				}
				else{
					builder.append(token+", ");
					hand =  cc;
					token = hand.toString();
					startHand = hand;
				}
			}
		}
		
		if(token.length() != 0)
			builder.append(token+", ");
		
		CardsCouple handOffsuit, startHandOffsuit = null;
		String tokenOffsuit;
		
		//ogni valore, suited e non
		for(int i = CardValue.ACE; i >= 0; i--){
			hand = null;
			handOffsuit = null;
			token = "";
			tokenOffsuit = "";
			
			for(CardsCouple cc : hands){
				if(cc.getFirstValue() < i)
					break;
				if(cc.getFirstValue() != i || cc.isPair())
					continue;
				if(cc.isSuited()){
					if(hand == null){
						hand = cc;
						token = hand.toString();
						startHand = hand;
					}
					else if(cc.getSecondValue() == hand.getSecondValue() - 1){
						hand = cc;
						if(startHand.getSecondValue() == i - 1)
							token = hand+"+";
						else
							token = startHand+"-"+hand;
					}
					else{
						builder.append(token+", ");
						hand = cc;
						token = hand.toString();
						startHand = hand;
					}
				}
				else{
					if(handOffsuit == null){
						handOffsuit = cc;
						tokenOffsuit = handOffsuit.toString();
						startHandOffsuit = handOffsuit;
					}
					else if(cc.getSecondValue() == handOffsuit.getSecondValue() - 1){
						handOffsuit = cc;
						if(startHandOffsuit.getSecondValue() == i - 1)
							tokenOffsuit = handOffsuit+"+";
						else
							tokenOffsuit = startHandOffsuit+"-"+handOffsuit;
					}
					else{
						builder.append(tokenOffsuit+", ");
						handOffsuit = cc;
						tokenOffsuit = handOffsuit.toString();
						startHandOffsuit = handOffsuit;
					}
				}
			}
			
			if(token.length() != 0)
				builder.append(token+", ");
			if(tokenOffsuit.length() != 0)
				builder.append(tokenOffsuit+", ");
		}
		
		String s = builder.toString();
		return s.substring(0, s.length() - 2);
	}
	
	
	/**
	 * Returns a string containing all the single combination of hands of this range.
	 * @return
	 */
	public String debugRange(){
		
		String s = "";
		
		for(CardsCouple cc : cards)
			s += cc.toString()+", ";
		
		return cards.size()+": "+s;
		
	}
	
	
	
	/**
	 * Returns the cards of the range.
	 * @return
	 */
	public LinkedList<Holecards> getCards(){
		
		return cards;
		
	}
	
	
	
	private static void addCombos(LinkedList<Holecards> range, int val1, int val2, boolean suited){
		
		Holecards cc;
		
		if(val1 == val2){
			for(int i = 0; i < 3; i++){
				for(int j = i + 1; j < 4; j++){
					cc = new Holecards(new Card(val1, i), new Card(val1, j));
					range.add(cc);
				}
			}
		}
		else{
			if(suited){
				for(int i = 0; i < 4; i++){
					cc = new Holecards(new Card(val1, i), new Card(val2, i));
					range.add(cc);
				}
			}
			else{
				for(int i = 0; i < 4; i++){
					for(int j = 0; j < 4; j++){
						if(i == j)
							continue;
						
						cc = new Holecards(new Card(val1, i), new Card(val2, j));
						range.add(cc);
					}
				}
			}
		}
		
	}
	
	
	
	private static void sortAndRemoveDuplicates(LinkedList<Holecards> list){
		
		//ordina e rimuovi duplicati
		HashSet<Holecards> h = new HashSet<Holecards>(list);
		list.clear();
		list.addAll(h);
		
		Collections.sort(list, new Comparator<CardsCouple>(){

			@Override
			public int compare(CardsCouple c1, CardsCouple c2) {
				if(c1.getFirstValue() == c2.getFirstValue()){
					if(c1.getSecondValue() == c2.getSecondValue()){
						if(c1.isSuited())
							return - 1;
						if(c2.isSuited())
							return 1;
						return 0;
					}
					return c1.getSecondValue() > c2.getSecondValue() ? -1 : 1;
		        }
				
				return c1.getFirstValue() > c2.getFirstValue() ? -1 : 1;
			}
			
		});
		
	}
	
	
	
	private static void initHandsRanking() throws IOException{
		
		FileInputStream fis;
		BufferedReader in;
		StringTokenizer tokenizer;
		fis = new FileInputStream(HAND_RANKING_FILE);
		InputStreamReader isr = new InputStreamReader(fis, "UTF-8"); 
        in = new BufferedReader(isr);
        tokenizer = new StringTokenizer(in.readLine(), ",");
        String token;
        int val1, val2;
        handsRanking = new Holecards[1326];
        int ind = 0;
        
		while(tokenizer.hasMoreTokens()){
			
			token = tokenizer.nextToken();
			val1 = CardValue.parseValue(token.charAt(0));
			val2 = CardValue.parseValue(token.charAt(1));
			
			if(val1 == val2){
				for(int i = 0; i < 3; i++){
					for(int j = i + 1; j < 4; j++)
						handsRanking[ind++] = new Holecards(new Card(val1, i), new Card(val1, j));
				}
			}
			else if(token.length() != 3){
				in.close();
				throw new IOException("File "+HAND_RANKING_FILE+" corrupted.");
			}
			else if(token.charAt(2) == 'o'){
				for(int i = 0; i < 4; i++){
					for(int j = 0; j < 4; j++){
						if(i == j)
							continue;
						
						handsRanking[ind++] = new Holecards(new Card(val1, i), new Card(val2, j));
					}
				}
			}
			else if(token.charAt(2) == 's'){
				for(int i = 0; i < 4; i++)
					handsRanking[ind++] = new Holecards(new Card(val1, i), new Card(val2, i));
			}
			else{
				in.close();
				throw new IOException("File "+HAND_RANKING_FILE+" corrupted.");
			}
			
		}
		
		in.close();
	}
	
}
