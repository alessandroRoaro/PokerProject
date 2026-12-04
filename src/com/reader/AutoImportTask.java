package com.reader;

import java.io.File;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.TimerTask;

import com.basic.Mano;
import com.utili.TextFileFilter;


/**
 * Task utilizzato dal meccanismo di importazione automatica per importare le mani scansionando le 
 * directories pre-impostate per l'auto-import.
 * @author alex
 *
 */
public class AutoImportTask extends TimerTask {

	
	private LinkedList<File> files;
	private LinkedList<File> filesToRead;
	private ReaderManager manager;
	private static TextFileFilter filter = new TextFileFilter();
	
	/**
	 * Costruttore di default.
	 * @param files le directories da scansionare, contenenti le hand histories
	 * @param manager un'istanza di ReaderManager a cui notificare l'avvenuta lettura delle mani
	 */
	public AutoImportTask(File[] files, ReaderManager manager){
		this.files = new LinkedList<File>(Arrays.asList(files));
		this.manager = manager;
	}

	
	
	@Override
	public void run() {
		
		LinkedList<Mano> mani = new LinkedList<>();
		LinkedList<Mano> lettura = new LinkedList<>();
		filesToRead = new LinkedList<>();
		
		for(File f : files){
			getFilesToRead(f);
		}
		
		for(File f : filesToRead){
			System.out.println("Reading hh from file: "+f);
			try{
				lettura = manager.read(f);
			}catch(Exception e){
				System.out.println("Error while parsing hh from file "+f);
				e.printStackTrace();
				continue;
			}
			if(lettura != null)
				mani.addAll(lettura);
		}
		
		manager.manageNewHands(mani);
			
	}
	
	
	private void getFilesToRead(File f){
		
		if(f.isDirectory() == false){
			filesToRead.add(f);
			return;
		}
		
		File[] figli = f.listFiles(filter);
		if(figli != null && figli.length != 0){
			for(File figlio : figli)
				getFilesToRead(figlio);
		}
		
	}
	
	

}
