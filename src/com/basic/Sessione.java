package com.basic;

import java.util.Date;
import java.util.LinkedList;

/**
 * Una rappresentazione astratta di una sessione. Il contatore è unico per le 
 * sottoclassi e va inizializzato ottenendo il valore più alto memorizzato tra gli
 * ID di SessioneCash e SessioneTour.
 * La durata è un valore espresso in minuti.
 * @version 1.0.1
 * 1.0.1 Nuovi metodi: getDateLastHand, getMani e setMani
 * @author alex
 *
 */
public abstract class Sessione {

	protected Date oraInizio;
	protected double durata;
	protected double profitto;
	protected double rake;
	protected int id;
	protected LinkedList<Mano> mani;
	
	
	
	public Date getOraInizio() {
		return oraInizio;
	}
	public void setOraInizio(Date oraInizio) {
		this.oraInizio = oraInizio;
	}
	public double getDurata() {
		return durata;
	}
	public void setDurata(double durata) {
		this.durata = durata;
	}
	public double getProfitto() {
		return profitto;
	}
	public void setProfitto(double profitto) {
		this.profitto = profitto;
	}
	public double getRake() {
		return rake;
	}
	public void setRake(double rake) {
		this.rake = rake;
	}
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	
	
	/**
	 * Restituisce la data dell'ultima mano giocata.
	 */
	public Date getDateLastHand(){
		return mani.getLast().getDate();
	}
	
	
	public LinkedList<Mano> getMani() {
		return mani;
	}


	public void setMani(LinkedList<Mano> mani) {
		this.mani = mani;
	}
	
}
