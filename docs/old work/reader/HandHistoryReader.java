package com.reader;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.LinkedList;
import com.exceptions.NotaHHException;
import com.basic.Mano;

/**
 * L'oggetto HandHistoryReader legge hand history di poker room diverse, delegando
 * il compito ad altri reader a seconda della poker room.
 * @author Alex
 */
public class HandHistoryReader {

    private File file;
    private Mano[] mani;

    /**
     * Il costruttore prende come argomento il file contenente la hand history
     * da leggere.
     * @param file - la hand history
     * @throws FileNotFoundException
     * @throws IOException
     * @throws NotaHHException - qualora il file non contenga alcuna mano
     */
    public HandHistoryReader(File file) throws FileNotFoundException, IOException, NotaHHException {
        this.file = file;}

    /**
     * Il metodo principale. Legge la hand history.
     * @return un array contenente le mani lette.
     * @throws IOException
     * @throws FileNotFoundException
     * @throws NotaHHException - qualora il file non contenga alcuna mano
     */
    public Mano[] read() throws IOException, FileNotFoundException, NotaHHException{
        
        BufferedReader in = new BufferedReader(new FileReader(file));
        String riga = null;

        /*
         * Può capitare che se la connessione è saltata all'inizio della hh, questa
         * inizi con una riga vuota. Se è vuota anche la seconda, lancia errore
         */
        if((riga = in.readLine()).equals(""))
            if((riga = in.readLine()).equals(""))
                throw (new NotaHHException("The input file does not contain any hand."));

/*
 * **************************
 * Hand History di Party Poker
 * **************************
 */
        if(riga.startsWith("Game #")){
            //salta 4 righe
            riga = in.readLine();
            riga = in.readLine();
            riga = in.readLine();
            riga = in.readLine();

            //TORNEO
            if(riga.contains("Trny")){
                PPtourReader reader = new PPtourReader(file);
                mani = reader.read();
                if(mani == null){
                    throw (new NotaHHException("The input file does not contain any hand."));
                }
                return mani;
            }

            //CASH
            else{
                PPcashReader reader = new PPcashReader(file);
                mani = reader.read();
                if(mani == null){
                    throw (new NotaHHException("The input file does not contain any hand."));
                }
                return mani;
            }
        }
        throw (new NotaHHException("The input file does not contain any hand."));
    }

        

    }

