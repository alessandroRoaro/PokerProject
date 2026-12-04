package com.basic;

/**
 * Rappresenta attraverso costanti enumerative le differenti valute delle poker room.
 * La valuta primaria di default è USD.
 * @author alex
 *
 */
public enum Valuta {
	USD, EUR, GBP;

	
	private static Valuta valutaPrimaria = USD;
	
	
	
	public void setValutaPrimaria(Valuta nuova){
		valutaPrimaria = nuova;
	}
	
	public Valuta getValutaPrimaria(){
		return valutaPrimaria;
	}
	
	public String toString(){
		switch(this){
			case USD: 
				return "USD";
			case EUR:
				return "EUR";
			case GBP:
				return "GBP";
		}
		
		return null;
	}
}
