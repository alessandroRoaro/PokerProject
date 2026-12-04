package com.basic;

import java.util.Date;
import java.util.LinkedList;

/**
 * @version 1.1
 * Nuovo metodo: addMani, toString
 * costruttore modificato, come parametro le mani anziché la data di inizio
 * @author alex
 *
 */
public class SessioneCash extends Sessione {

	private double limiteMax;//limite espresso in bb (es. NL50 --> 0.50)
	
	
	/**
	 * Crea una sessione di cash game, a partire da una lista di mani.
	 */
	public SessioneCash(LinkedList<Mano> mani){
		
		durata = 0;
		profitto = 0;
		oraInizio = null;
		rake = 0;
		limiteMax = 0;
		this.mani = new LinkedList<Mano>();
		addMani(mani);
		
	}


	public double getLimiteMax() {
		return limiteMax;
	}


	public void setLimiteMax(double limiteMax) {
		this.limiteMax = limiteMax;
	}


	
	
	
	/**
	 * Aggiunge le mani fornite come parametro alla sessione.
	 * Aggiorna automaticamente i dati relativi alla sessione, quali profitto, rake, durata e limite massimo
	 * di gioco.
	 * @param mani
	 */
	public void addMani(LinkedList<Mano> mani) {
		
		Date start = mani.getFirst().getDate();
		
		if(this.oraInizio == null || start.before(oraInizio))
			oraInizio = start;

		//if(this.mani.size() == 0 || (mani.getFirst().getDate().after(this.mani.getLast().getDate()))){
			this.mani.addAll(mani);
		//}
		//else{
			this.mani.addAll(mani);
			//Collections.sort(mani, HandDateComparator.getInstance());
		//}
		
		ManoCash mano;
		for(Mano m : mani){
			mano  = (ManoCash) m;
			profitto += m.getProfitto();
			rake += mano.getRake();
		}
		
		ManoCash ultima = (ManoCash) mani.getLast();
		if(limiteMax < ultima.getBb())
			limiteMax = ultima.getBb();
		
		durata += ((ultima.getDate().getTime()/60000) - (start.getTime()/60000));
	}
	
	
	public String toString(){
		return "Sessione "+id+" || "+ oraInizio + " || durata: "+durata + "|| mani: "+mani.size()
				+ "\nProfitto: "+profitto + " || rake: "+ rake + " || limiteMax: "+limiteMax;
	}
	
	
}
