package com.basic;

import java.util.Date;
import java.util.LinkedList;


/**
 * @version 1.0.1
 * 1.0.1: Costruttore modificato, parametro Torneo invece che la data di inizio. 
 * <br>Aggiunta metodo: addTorneo, toString
 * @author alex
 *
 */
public class SessioneTour extends Sessione {

	private double roi;
	private double vincita;
	private double buyins;
	private double avgBuyin;
	private LinkedList<Torneo> tornei;
	
	
	/**
	 * Crea una sessione di tornei, a partire da un torneo.
	 */
	public SessioneTour(Torneo tour){
		
		mani = new LinkedList<Mano>();
		oraInizio = null;
		roi = 0;
		vincita = 0;
		buyins = 0;
		avgBuyin = 0;
		tornei = new LinkedList<>();
		durata = 0;
		profitto = 0;
		rake = 0;
		addTorneo(tour);
	}

	
	public double getRoi() {
		return roi;
	}

	public void setRoi(double roi) {
		this.roi = roi;
	}

	public double getVincita() {
		return vincita;
	}

	public void setVincita(double vincita) {
		this.vincita = vincita;
	}

	public double getBuyins() {
		return buyins;
	}

	public void setBuyins(double buyins) {
		this.buyins = buyins;
	}

	public double getAvgBuyin() {
		return avgBuyin;
	}

	public void setAvgBuyin(double avgBuyin) {
		this.avgBuyin = avgBuyin;
	}

	public LinkedList<Torneo> getTornei() {
		return tornei;
	}

	public void setTornei(LinkedList<Torneo> tornei) {
		this.tornei = tornei;
	}
	
	
	/**
	 * Aggiunge il torneo fornito come parametro alla sessione, aggiornando automaticamente i dati
	 * relativi alla sessione e le mani in essa contenute.
	 * @param tour
	 */
	public void addTorneo(Torneo tour){
		
		LinkedList<Mano> maniTorneo = tour.getMani();
		
		//if(tornei.size() == 0 || (mani.getLast().getDate().before(tour.getDataInizio()))){
			tornei.add(tour);
			mani.addAll(maniTorneo);
		//}
		
		Date start = tour.getDataInizio();
		
		if(oraInizio == null || start.before(oraInizio))
			oraInizio = start;
		
		Date end = maniTorneo.getLast().getDate();
		durata = (end.getTime() / 60000) - (start.getTime() / 60000);
		
		profitto += tour.getProfitto();
		rake += tour.getRake();
		vincita += tour.getVincita();
		buyins += tour.getBuyin();
		avgBuyin = buyins / tornei.size();
		roi = (profitto / buyins) * 100;
		
	}
	
	
	
	public String toString(){
		return "Sessione "+id+" || "+ oraInizio + " || durata: "+durata + "|| mani: "+mani.size()
				+ "\nProfitto: "+profitto + " || rake: "+ rake + " || vincita: "+vincita 
				+ "\nBuyins: "+buyins + " || avgBuyin: "+ avgBuyin + " || roi: "+roi;
	}
	
	
}
