package com.basic;

import java.util.Date;
import java.util.LinkedList;


/**
 * @version 1.0.2
 * 1.0.2: Modifica campo numeroTorneo da int a long e modifica costruttore, nuovo metodo toString
 * 1.0.1: Aggiunta campo numeroTorneo e modifica costruttore
 * @author alex
 *
 */
public class Torneo {

	private LinkedList<Mano> mani;
	private Alias alias;
	private double buyin;
	private Date dataInizio;
	private double durata;
	private int entrees;
	private double vincita;
	private double profitto;
	private int posFinale;
	private int id;
	private double rake;
	private double roi;
	private int seats;
	private long numeroTorneo;
	
	
	

	/**
	 * Costruttore utilizzato da hand history.
	 * @param mani
	 * @param alias
	 * @param buyin
	 * @param dataInizio
	 * @param entrees i partecipanti al torneo (il dato può non essere preciso)
	 * @param vincita la vincita finale di hero
	 * @param posFinale la posizione finale di hero
	 * @param rake la rake del torneo, se non è possibile leggerla --> 0
	 * @param seats i posti a sedere del tavolo
	 * @param numeroTorneo il numero del torneo come indicato su hh
	 */
	public Torneo(LinkedList<Mano> mani, Alias alias, double buyin,
			Date dataInizio, int entrees, double vincita, int posFinale,
			double rake, int seats, long numeroTorneo) {
		
		this.mani = mani;
		this.alias = alias;
		this.buyin = buyin;
		this.dataInizio = dataInizio;
		this.entrees = entrees;
		this.vincita = vincita;
		this.posFinale = posFinale;
		this.rake = rake;
		this.seats = seats;
		this.numeroTorneo = numeroTorneo;
		
		calcolaDatiTorneo();
	}





	public long getNumeroTorneo() {
		return numeroTorneo;
	}



	public void setNumeroTorneo(long numeroTorneo) {
		this.numeroTorneo = numeroTorneo;
	}



	public LinkedList<Mano> getMani() {
		return mani;
	}



	public void setMani(LinkedList<Mano> mani) {
		this.mani = mani;
		
		calcolaDatiTorneo();
	}



	public Alias getAlias() {
		return alias;
	}



	public void setAlias(Alias alias) {
		this.alias = alias;
	}



	public double getBuyin() {
		return buyin;
	}



	public void setBuyin(double buyin) {
		this.buyin = buyin;
		
		calcolaDatiTorneo();
	}



	public Date getDataInizio() {
		return dataInizio;
	}



	public double getDurata() {
		return durata;
	}




	public int getEntrees() {
		return entrees;
	}



	public void setEntrees(int entrees) {
		this.entrees = entrees;
	}



	public double getVincita() {
		return vincita;
	}



	public void setVincita(double vincita) {
		this.vincita = vincita;
		
		calcolaDatiTorneo();
	}



	public double getProfitto() {
		return profitto;
	}




	public int getPosFinale() {
		return posFinale;
	}



	public void setPosFinale(int posFinale) {
		this.posFinale = posFinale;
	}



	public int getId() {
		return id;
	}



	public void setId(int id) {
		this.id = id;
	}



	public double getRake() {
		return rake;
	}



	public void setRake(double rake) {
		this.rake = rake;
	}



	public double getRoi() {
		return roi;
	}



	public int getSeats() {
		return seats;
	}



	public void setSeats(int seats) {
		this.seats = seats;
	}
	
	
	private void calcolaDatiTorneo(){
		long start = dataInizio.getTime();
		long end = mani.getLast().getDate().getTime();
		
		durata = (end / 60000) - (start / 60000);
		
		profitto = vincita - buyin;
		
		roi = (profitto / buyin) * 100;
	}
	
	
	public String toString(){
		return "Torneo: "+this.numeroTorneo + " || mani: " + mani.size() + " || Buy-in: "+ buyin + " ("+rake+")"
				+ "\nInizio: " + dataInizio + " || Durata: " + durata + " || Entrees: "+ entrees 
				+ "\nVincita: "+ vincita + " || Profitto: "+profitto + " || posFinale: "+posFinale+" || roi: "+roi;
	}
	
	
}
