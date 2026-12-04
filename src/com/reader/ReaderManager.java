package com.reader;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.ObjectInputStream;
import java.util.LinkedList;
import java.util.Timer;

import com.basic.Mano;
import com.basic.ManoCash;
import com.basic.SessioneCash;
import com.basic.SessioneTour;
import com.basic.Torneo;
import com.exceptions.NotaHHException;


/**
 * Gestisce la lettura di una hand history, delegando il compito a un certo <code>Reader</code> 
 * a seconda della poker room e della tipologia di mani del file letto.
 * @author alex
 *
 */
public class ReaderManager{

	private static SessioneCash currSessioneCash = null;
	private static SessioneTour currSessioneTour = null;
	
	public static int MAX_MINUTES_PAUSE_SESSION = 30;
	public static int DELAY_AUTOIMPORT = 5000;
	
	private Timer timer;
	private File[] directoriesAutoImport;
	
	private Torneo ultimoTorneoLetto;
	
	
	
	
	//TODO creare costruttore che passi il frame al quale notificare le nuove mani
	
	
	
	/**
	 * Legge uno o più file contenti hand history. Se nessuna mani è stata lette viene restituito null, altrimenti
	 * una lista contenente le mani lette.
	 * @param files i file contenenti le hand history
	 * @return
	 */
	public LinkedList<Mano> read(File[] files){
		LinkedList<Mano> mani = new LinkedList<>();
		LinkedList<Mano> lettura;
		
		try {
			
			for(File f : files){
					lettura = read(f);
				if(lettura != null)
					mani.addAll(lettura);
			}
			
		} catch (IOException | NotaHHException e) {
			e.printStackTrace();
		}
		
		if(mani.size() == 0)
			return null;
		else
			return mani;
	}
	
	
	
	/**
	 * Legge un file contenente hand history, restituendo una lista contenente le mani lette.
	 * @param file
	 * @return
	 * @throws FileNotFoundException
	 * @throws IOException
	 * @throws NotaHHException
	 */
	public LinkedList<Mano> read(File file) throws FileNotFoundException, IOException,
			NotaHHException {
		
		LinkedList<Mano> mani = manageReading(file);
		
        if(mani == null)
            throw (new NotaHHException("The input file does not contain any hand."));
        
        manageSessions(mani);
        
        return mani;
	}

	
	
	
	
	/*
	 * Gestisce la lettura dell'hand history, delegando il compito a un certo reader a seconda del tipo della hh
	 * e della poker room.
	 */
	@SuppressWarnings({ "unchecked" })
	private LinkedList<Mano> manageReading(File file) throws IOException, NotaHHException {
		
		FileInputStream fis = new FileInputStream(file);
        InputStreamReader isr = new InputStreamReader(fis, "UTF-8"); 
        BufferedReader in = new BufferedReader(isr);
        LinkedList<Mano> mani = null;
        String riga = null;

        //TODO controllo mani già lette
        
        //salta righe vuote
        while((riga = in.readLine()) != null && riga.equals(""))
        	riga = in.readLine();
        
        if(riga == null){
        	in.close();
        	return null;
        }
        	
        Reader reader = null;
        boolean isCashGame = false;
		/*
		 * **************************
		 * 		  Party Poker
		 * **************************
		 */
        if(riga.startsWith("Game #")){
            riga = in.readLine();
            riga = in.readLine();
            riga = in.readLine();
            riga = in.readLine();

            if(riga.contains("Trny")){
                reader = new PPtourReader(file);
                isCashGame = false;
            }
            else{
                reader = new PPcashReader(file);
                isCashGame = true;
            }
        }
        /*
		 * **************************
		 * 		  Poker Stars
		 * **************************
		 */
        else if(riga.contains("PokerStars")){
        	
        	if(riga.contains("Tournament")){
        		reader = new PStourReader(file);
        		isCashGame = false;
        	}
        	else{
        		reader = new PScashReader(file);
        		isCashGame = true;
        	}
        }
        
        if(reader == null){
        	in.close();
        	throw new NotaHHException("It was impossible to read from the hand history, unknown Poker Room");
        }
        
        
        if(isCashGame){
        	mani = reader.read();
        }
        else{
        	Object[] res = new TournamentManager(reader).read();
            ultimoTorneoLetto = (Torneo) res[TournamentManager.POS_OBJECT_TORNEO];
            mani = (LinkedList<Mano>) res[TournamentManager.POS_OBJECT_MANI];
        }
        
        
        in.close();
        
        return mani;
	}



	/**
	 * Attiva il meccanismo di auto-import, attivando il timer che ogni n secondi crea un AutoImportTask.
	 */
	public void activateAutoImport(){
		
		readDirectoriesAutoImport();
		
		AutoImportTask task = new AutoImportTask(directoriesAutoImport, this);
		
		timer = new Timer();
		timer.schedule(task, 0, DELAY_AUTOIMPORT);;
	}
	
	
	
	private void readDirectoriesAutoImport(){
		
		//lettura directories da leggere
		File file = new File("auto_import_directories.txt");
		if(file.exists() == false)
			return;
		
		try {
			
			ObjectInputStream in = new ObjectInputStream(new FileInputStream(file));
			directoriesAutoImport = (File[]) in.readObject();
			in.close();
			
		} catch (ClassNotFoundException | IOException e) {
			e.printStackTrace();
		} 
	}
	
	
	
	/**
	 * Aggiorna le directories di auto import con quelle fornite come parametro, resettando il timer.
	 * @param files
	 */
	public void setAutoImportDirectories(File[] files){
		directoriesAutoImport = files;
		
		AutoImportTask task = new AutoImportTask(directoriesAutoImport, this);
		timer = new Timer();
		timer.schedule(task, DELAY_AUTOIMPORT);
	}



	public void manageNewHands(LinkedList<Mano> mani) {
		// TODO aggiornamento DB, calcolo statistiche, aggiornamento GUI
		
	}
	
	public static SessioneCash getCurrentCashSession(){
		return currSessioneCash;
	}
	
	public static SessioneTour getCurrentTourSession(){
		return currSessioneTour;
	}
	
	
	
	private void manageSessions(LinkedList<Mano> mani){
		Mano first = mani.getFirst();
        
        if(first instanceof ManoCash){
        	
        	if(currSessioneCash == null){
        		currSessioneCash = new SessioneCash(mani);
        	}
        	else{
        		
        		long sessionStart = currSessioneCash.getMani().getFirst().getDate().getTime() / 60000;
        		long sessionEnd = currSessioneCash.getDateLastHand().getTime()/60000;
        		long maniStart = first.getDate().getTime()/60000;
        				
        		if(maniStart >= sessionEnd){
        			if((maniStart - sessionEnd) < MAX_MINUTES_PAUSE_SESSION)
        				currSessioneCash.addMani(mani);
        			else
        				currSessioneCash = new SessioneCash(mani);
        		}
        		if(maniStart <= sessionEnd && maniStart >= sessionStart){
        			currSessioneCash.addMani(mani);
        		}
        		else if((sessionStart - mani.getLast().getDate().getTime() / 60000) < MAX_MINUTES_PAUSE_SESSION){
        			currSessioneCash.addMani(mani);
        		}
        		else{
        			//TODO aggiungi al DB e bon
        		}
        	}
        }
        //altrimenti torneo
        else{
        	if(currSessioneTour == null){
        		currSessioneTour = new SessioneTour(ultimoTorneoLetto);
        	}
        	else{
        		
        		long sessionStart = currSessioneTour.getMani().getFirst().getDate().getTime() / 60000;
        		long sessionEnd = currSessioneTour.getDateLastHand().getTime()/60000;
        		long maniStart = first.getDate().getTime()/60000;
        				
        		if(maniStart >= sessionEnd){
        			if((maniStart - sessionEnd) < MAX_MINUTES_PAUSE_SESSION)
        				currSessioneTour.addTorneo(ultimoTorneoLetto);
        			else
        				currSessioneTour = new SessioneTour(ultimoTorneoLetto);
        		}
        		if(maniStart <= sessionEnd && maniStart >= sessionStart){
        			currSessioneTour.addTorneo(ultimoTorneoLetto);
        		}
        		else if((sessionStart - mani.getLast().getDate().getTime() / 60000) < MAX_MINUTES_PAUSE_SESSION){
        			currSessioneTour.addTorneo(ultimoTorneoLetto);
        		}
        		else{
        			//TODO aggiungi al DB e bon
        		}
        	}
        }
	}
	
	
	

}
