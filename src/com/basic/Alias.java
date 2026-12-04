package com.basic;


/**
 * Rappresenta un Alias, ovvero un identificativo dell'utente in una determinata poker room.
 * @author alex
 *
 */
public class Alias {

	private String nome;
	private PokerRoom pokerRoom;
	private Valuta valuta;
	
	
	public Alias(String nome, PokerRoom pokerRoom, Valuta valuta) {
		super();
		this.nome = nome;
		this.pokerRoom = pokerRoom;
		this.valuta = valuta;
	}
	
	
	
	public String toString(){
		return nome + " " + pokerRoom + " " + valuta;
	}
	
	
	public String getNome() {
		return nome;
	}
	public void setNome(String nome) {
		this.nome = nome;
	}
	public PokerRoom getPokerRoom() {
		return pokerRoom;
	}
	public void setPokerRoom(PokerRoom pokerRoom) {
		this.pokerRoom = pokerRoom;
	}
	public Valuta getValuta() {
		return valuta;
	}
	public void setValuta(Valuta valuta) {
		this.valuta = valuta;
	}
	
}
