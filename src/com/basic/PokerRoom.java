package com.basic;

public enum PokerRoom {
	POKERSTARS("PokerStars"), PARTYPOKER("PartyPoker");
	
	
	private String nome;
	
	private PokerRoom(String nome){
		this.nome = nome;
	}
	
	public String toString(){
		return nome;
	}
	
	
	
}
