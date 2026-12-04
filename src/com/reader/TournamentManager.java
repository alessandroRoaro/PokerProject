package com.reader;

import java.io.IOException;
import java.util.LinkedList;

import com.basic.Mano;
import com.basic.SessioneTour;
import com.basic.Torneo;
import com.exceptions.NotaHHException;

/**
 * Gestisce la lettura di una hand history di un torneo, facendo da intermediario tra ReaderManager e il 
 * Reader delegato. Il suo compito specifico è la gestione del Torneo letto: se questo non esiste ancora nel DB
 * viene creato, altrimenti le mani del nuovo torneo e di quello esistente vengono unite, e le mani ordinate 
 * cronologicamente
 * <br>
 * Per comunicare il Torneo letto, utilizzare durante la lettura il metodo <code>setTorneo</code>.
 * @author alex
 *
 */
public class TournamentManager {

	private Reader reader;
	private static Torneo tour;
	
	/**
	 * La posizione dell'oggetto <code>Torneo</code> nell'array restituito dal metodo <code>read()</code>
	 */
	public static final int POS_OBJECT_TORNEO = 0;
	
	/**
	 * La posizione dell'oggetto <code>LinkedList<Mano></code> nell'array restituito dal metodo <code>read()</code>
	 */
	public static final int POS_OBJECT_MANI = 1;
	
	
	/**
	 * Crea una nuova istanza utilizzando come Reader per la hh quello fornito come parametro.
	 */
	public TournamentManager(Reader reader){
		this.reader = reader;
	}
	
	
	
	/**
	 * Legge la hand history utilizzando il Reader fornito come parametro nel costruttore.
	 * @return un array di Object di dimensione 2, che ha nella prima posizione un oggetto di tipo <code>
	 * Torneo</code> al quale appartengono le mani lette, e nella seconda posizione un oggetto di tipo
	 * <code>LinkedList<Mano></code> contenente le mani lette.
	 */
	public Object[] read(){
		
		Object[] res = new Object[2];
		
		LinkedList<Mano> nuoveMani = null;
		try {
			nuoveMani = reader.read();
		} catch (IOException | NotaHHException e) {
			e.printStackTrace();
		}
		
		//TODO interroga DB per sapere se il torneo esiste già
		Torneo existingTour = null;
		
		if(existingTour == null){
			//TODO crea torneo nel DB
			res[POS_OBJECT_TORNEO] = tour;
		}
		else{
			//unisce e ordina le mani
			LinkedList<Mano> maniTorneo = existingTour.getMani();
			
			if(maniTorneo.getLast().getDate().before(nuoveMani.getFirst().getDate())){
				maniTorneo.addAll(nuoveMani);
				existingTour.setMani(maniTorneo);
			}
			else{
				nuoveMani.addAll(maniTorneo);
				existingTour.setMani(nuoveMani);
			}
			
			//TODO aggiorna torneo nel DB
			res[POS_OBJECT_TORNEO] = existingTour;
		}
		
		res[POS_OBJECT_MANI] = nuoveMani;
		
		return res;
	}
	
	
	/**
	 * Comunica al manager il torneo letto nella hh.
	 * @param tour
	 */
	protected static void setTorneo(Torneo tour){
		TournamentManager.tour = tour;
	}
	
	
}
