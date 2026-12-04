package com.basic;

/**
 * Tipo enumerativo che rappresenta tipi di draw per scala o colore. Vengono considerati draw solo quelli
 * che includono almeno una carta delle hole cards.
 * @author alex
 *
 */
public enum Draw {
	
	FLUSH_DRAW, BACKDOOR_FLUSH_DRAW, OPENENDED_STRAIGHT_DRAW, GUTSHOT_STRAIGHT_DRAW, BACKDOOR_STRAIGHT_DRAW;
	
	@Override
	public String toString(){
		switch (this){
			case FLUSH_DRAW:
				return "flush draw";
			case BACKDOOR_FLUSH_DRAW:
				return "backdoor flush draw";
			case OPENENDED_STRAIGHT_DRAW:
				return "open-ended straight draw";
			case GUTSHOT_STRAIGHT_DRAW:
				return "gutshot straight draw";
			case BACKDOOR_STRAIGHT_DRAW:
				return "backdoor straight draw";
			default:
				return null;
		}
	}
	
	
}
