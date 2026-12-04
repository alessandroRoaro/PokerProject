package com.basic;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.LinkedList;
import java.util.ListIterator;
import java.util.logging.Level;
import java.util.logging.Logger;
import com.utili.Coordinate;

/**
 * Gli oggetti Categoria rappresentano categorie di carte, cioè un insieme di 
 * combinazioni di carte. 
 * Ogni categoria è definita da un nome e dalle carte appartenenti ad essa.
 * 
 * Le categorie di default sono 10 e sono le seguenti:
 * * "High pairs": monster pairs (AA, QQ, KK)
 * "AK": AK
* "Medium pairs": medium pairs (JJ, TT, 99)
* "AQ, AJ": AQ, AJ
* "Small pairs": other pairs (88-22)
* "High face cards": good hands (any face cards, any face + T, A9: AT, KQ, JQ, TQ, A9...)
* "Suited": suited connectors (T9s - 32s, J9s - 42s, J8s, T7s)
* "Unsuited": unsuited connectors (T9 - 65, J9 - 86)
* "Ace-rag and others": ace rag (A8 - A2) + K9, K8, Q9
* "Garbage": garbage
 * @author Alex
 */
public class Categoria implements Serializable {
    
    /**
	 * 
	 */
	private static final long serialVersionUID = -2769585741860184041L;
	private String nome;
    private LinkedList<Coordinate> posizioni;
    
    /*
     * La lista contenente le categorie custom. Le categorie nuove vengono automaticamente
     * aggiunte alla lista nel costruttore.
     */
    private static LinkedList<Categoria> categorieCustom = new LinkedList<Categoria>();
    
    /*
     * vengono inizializzate le categorie attribuendo ad ogni posizione solamente il nome
     * della categoria, le coordinate di ogni bottone vengono attribuete in 
     * initDefault.
     * 
     */
    private static final Categoria[] categorieDefault = {new Categoria("High pairs"),
        new Categoria("AK"), new Categoria("Medium pairs"), new Categoria("AQ, AJ"),
        new Categoria("Small pairs"),new Categoria("High face cards"),new Categoria("Suited"),
        new Categoria("Unsuited"), new Categoria("Ace-rag and others"),new Categoria("Garbage")
    };
    
    /*
     * Costruttore utilizzato per inizializzare le categorie default. 
     */
    private Categoria(String nome){
        this.nome = nome;
    }
    
    /*
     * Utilizzando questo costruttore la nuova categoria custom verrà automaticamente
     * aggiunta alla lista di categorie custom.
     */
    /**
     * Costruisce una nuova Categoria custom, con il nome dato e con le carte 
     * i cui rispettivi bottoni nella tabella del MainFrame si trovano nelle posizioni
     * date.
     * @param nome Il nome della categoria
     * @param posizioni la lista contente le posizioni dei bottoni appartenenti alla categoria
     */
    public Categoria(String nome, LinkedList<Coordinate> posizioni){
        this.nome = nome;
        this.posizioni = posizioni;
        categorieCustom.add(this);
        salva();//salva le categorie su file
    }
    
    /**
     * Viengono inzializzate le categorie di default, cioè quelle mostrate nel JTree
     * del MainFrame. Il metodo deve essere chiamato nel costruttore del MainFrame.
     */
    public static void initDefault(){
        String[] tokens;
        LinkedList<Coordinate> lista;
        int virgola, end;
        String x, y, t;
        
        for(int i = 0; i < CATEGORIE_PREINIT.length; i++){
            tokens = CATEGORIE_PREINIT[i].split(" ");
            
            lista = new LinkedList<Coordinate>();
            
            
            for(int j = 0; j < tokens.length; j++){
                t = tokens[j];
                virgola = t.indexOf(",");
                end = t.indexOf(")");
                x = t.substring(1, virgola);
                y = t.substring(virgola+1, end);
                lista.add(new Coordinate(Integer.parseInt(x), Integer.parseInt(y)));
            }
            categorieDefault[i].setPosizioni(lista);
        }
    }
    
    @Override
    public String toString(){
        return nome+": "+posizioni;
    }
    
    public boolean equals(Categoria altra){
        return this.nome.equals(altra.nome);
    }

    /**
     * Viene restituito l'array di categorie contenente le 10 categorie di Default,
     */
    public static Categoria[] getDefault(){
        return categorieDefault;
    }
    
    /**
     * Viene restituita la lista di categorie custom.
     */
    public static LinkedList<Categoria> getCustom(){
        return categorieCustom;
    }
    
    public void setNome(String nome){
        this.nome = nome;
    }
    
    public void setPosizioni(LinkedList<Coordinate> lista) {
        posizioni = lista;
    }

    public String getNome() {
        return nome;
    }

    public LinkedList<Coordinate> getPosizioni() {
        return posizioni;
    }
    
    /**
     * Passa in rassegna le categorie di default in cerca di quella a cui appartengono
     * le carte con la posizione fornita come parametro. 
     * @param pos
     * @return la categoria appartenente
     */
    public static Categoria getCategoria(Coordinate pos){
        //scorre le categorie default
        for(int i = 0; i < categorieDefault.length; i++){
            ListIterator<Coordinate> iter = categorieDefault[i].posizioni.listIterator();
            
            //scorre le posizioni di ogni categoria
            while(iter.hasNext()){
                //se trova una corrispondenza, restituisce il nome della categoriaa
                if(pos.equals(iter.next())){
                    return categorieDefault[i];}
            }
        }
        
        return null;
    }
    
    /**
     * Vengono serializzate e salvate su file le categorie custom.
     */
    public static void salva(){
        ObjectOutputStream out = null;
        try {
            FileOutputStream fileOut = new FileOutputStream("catcustom.bin");
            out = new ObjectOutputStream(fileOut);
            out.writeObject(categorieCustom);
        } catch (IOException ex) {
            Logger.getLogger(Categoria.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            try {
                out.close();
            } catch (IOException ex) {
                Logger.getLogger(Categoria.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }
    
    /**
     * Vengono deserializzate le categorie custom salvate.
     * @return una lista contenente le categorie custom.
     */
    public static LinkedList<Categoria> caricaCategorie(){
        ObjectInputStream in = null;
        try {
            FileInputStream fileIn = new FileInputStream("catcustom.bin");
            in = new ObjectInputStream(fileIn);
            try {
                categorieCustom = (LinkedList<Categoria>) in.readObject();
            } catch (ClassNotFoundException ex) {
                Logger.getLogger(Categoria.class.getName()).log(Level.SEVERE, null, ex);
            }
        } catch (IOException ex) {
            Logger.getLogger(Categoria.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            try {
                in.close();
            } catch (IOException ex) {
                Logger.getLogger(Categoria.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        return categorieCustom;
    }
    
     /*
     * Attenzione: questa variabile è collegata a CategorieDefault.
     */
    private static final String[] CATEGORIE_PREINIT = 
    {"(0,0), (1,1), (2,2)",
    "(1,0), (0,1)",
    "(3,3), (4,4), (5,5)",
    "(0,2), (0,3), (2,0), (3,0)",
    "(6,6), (7,7), (8,8), (9,9), (10,10), (11,11), (12,12)",
    "(0,4), (0,5), (1,2), (1,3), (1,4), (2,1), (2,3), (2,4), "
            + "(3,1), (3,2), (3,4), (4,0), (4,1), (4,2), (4,3), (5,0)",
    "(5,3), (5,4), (6,3), (6,4), (6,5), (7,4), (7,5), (7,6), (8,6), "
            + "(8,7), (9,7), (9,8), (10,8), (10,9), (11,9), (11,10), (12,10), (12,11)",
    "(3,5), (4,5), (4,6), (5,6), (5,7), (6,7), (6,8), (7,8), (8,9)",
    "(0,6), (0,7), (0,8), (0,9), (0,10), (0,11), (0,12), (1,5), "
            + "(1,6), (2,5), (5,1), (5,2), (6,0), (6,1), (7,0), (8,0), (9,0), (10,0), (11,0), (12,0)",
    "(1,7), (1,8), (1,9), (1,10), (1,11), (1,12), (2,6), (2,7), (2,8), (2,9), (2,10), (2,11), "
            + "(2,12), (3,6), (3,7), (3,8), (3,9), (3,10), (3,11), (3,12), (4,7), (4,8), (4,9), "
            + "(4,10), (4,11), (4,12), (5,8), (5,9), (5,10), (5,11), (5,12), (6,2), (6,9), (6,10), "
            + "(6,11), (6,12), (7,1), (7,2), (7,3), (7,9), (7,10), (7,11), (7,12), (8,1), (8,2), (8,3), "
            + "(8,4), (8,5), (8,10), (8,11), (8,12), (9,1), (9,2), (9,3), (9,4), (9,5), (9,6), (9,10), "
            + "(9,11), (9,12), (10,1), (10,2), (10,3), (10,4), (10,5), (10,6), (10,7), (10,11), (10,12), "
            + "(11,1), (11,2), (11,3), (11,4), (11,5), (11,6), (11,7), (11,8), (11,12), (12,1), (12,2), "
            + "(12,3), (12,4), (12,5), (12,6), (12,7), (12,8), (12,9)"
    };
}
