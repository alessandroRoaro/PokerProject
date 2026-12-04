package com.basic;

import java.awt.Color;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.ToolTipManager;
import com.PreflopCalculator;
import com.exceptions.GameTypeException;
import com.utili.BottoneTabella;
import com.utili.Coordinate;

/**
 * L'oggetto rappresenta una matrice 13x13 contenente le 169 combinazioni di carte.
 * nella diagonale  che parte dall'angolo in alto a sinistra ci sono le coppie,
 * nel triangolo in basso così formato ci sono le carte unsuited, in quello alto 
 * le carte suited. Utilizzare il metodo <code>toString()</code> per un'idea più chiara.
 * 
 * La matrice deve essere istanziata tra le prime righe del {@link MainFrame}.
 * 
 * Il suo scopo principale è quello di fornire una struttura dati che mette in 
 * relazione la "tabella" di bottoni con il tree. 
 * 
 * Gli elementi della matrice sono istanze di {@link ElementoMatrice}.
 * @author Alex
 */
public class MatriceCarte {
    private ElementoMatrice[][] matrice;
    private int contMani;//conta il numero di mani che hanno aggiornato la matrice
    
    /**
     * Valore costante per quando è selezionata la visualizzazione del profitto in $.
     */
    public final int PROFIT_CASH_VIEW = 1;
    /**
     * Valore costante per quando è selezionata la visualizzazione del profitto in Big Bets.
     */
    public final int PROFIT_BB_VIEW = 0;
    
    private double profittoCashTot = 0;//memorizza il profitto totale di tutte le mani in $
    private double profittoBBTot = 0;//memorizza il profitto totale in Big Bets (2x big blind)
    private int profitViewMode = PROFIT_CASH_VIEW;
    
    
    public static final int PROFIT = 0;
    public static final int FREQUENCY = 1;
    
    public MatriceCarte(){
        matrice = new ElementoMatrice[13][13];
        contMani = 0;
        
        ValoriCarte val1 = ValoriCarte.ASSO;
        ValoriCarte val2; 
        CoppiaCarte cc;
        
        //prima coppia di cicli che inserisce nella matrice le carte UNSUITED 
        for(int i = 0; i < 13; i++){
           val2 = val1;
           val1 = val1.successivo();
            
             for(int j = 0; j < 13 - i; j++){
                val2 = val2.successivo();
                cc = new CoppiaCarte(val2, val1, false, PreflopCalculator.calcValue(val2, val1, false));
                matrice[12 - j -i][12 - i] = new ElementoMatrice(cc);}}
        
        //seconda coppia di cicli che inserisce nella matrice le carte SUITED
        for(int i = 0; i < 13; i++){
           val2 = val1;
           val1 = val1.successivo();
            
             for(int j = 0; j < 13 - i; j++){
                val2 = val2.successivo();
                cc = new CoppiaCarte(val2, val1, true, PreflopCalculator.calcValue(val2, val1, true));
                matrice[12 - i][12- j -i] = new ElementoMatrice(cc);}}
        
    }
    
    
    
    /**
     * Tutti i bottoni della matrice vengono deselezionati
     */
    public void deseleziona(){
        for(int i = 0; i < 13; i++){
            for(int j = 0; j < 13; j++){
                (matrice[i][j].getBottone()).setSelected(false);
                    }
        }
    }
    
    /**
     * Viene scansionata la matrice, restituendo le coordinate dei bottoni selezionati.
     * @return una lista contenente le coordinate di ogni bottone.
     */
    public LinkedList<Coordinate> getPosizioniSelezionate(){
        LinkedList<Coordinate> lista = new LinkedList<Coordinate>();
        
        for(int i = 0; i < 13; i++){
            for(int j = 0; j < 13; j++){
                if(get(i,j).isSelected())
                    lista.add(new Coordinate(i, j));
            }
        }
        
        return lista;
    }
    /**
     * Controlla se tutti i bottoni corrispondenti alla categoria siano selezionati.
     * @return <code>true</code> se la categoria e' selezionata.
     */
    public boolean categoriaIsSelected(Categoria cat){
        ListIterator<Coordinate> iter = cat.getPosizioni().listIterator();
        
        //per ogni posizione controlla che il bottone corrispondente sia selezionato
        while(iter.hasNext()){
            if(!get(iter.next()).getBottone().isSelected())
                return false;
        }
        return true;
    }
    
    
    /**
     * Viene aggiornata la visualizzazione della matrice, colorando i bottoni
     * a seconda del profitto della mano relativa, e vengono aggiunti tooltip.
     * Il testo dei bottoni diventa nero.
     * @param <code> true</code> se il profitto deve essere mostrato in Big Bets,
     * <code>false</code> se deve essere mostrato in $.
     */
    public void showProfit(){
        double profit;
        ElementoMatrice el;
        BottoneTabella btn;
        
        //controllo se il testo dei bottoni era nero
        if(!BottoneTabella.getTextColor().equals(Color.BLACK))
            BottoneTabella.setTextColor(Color.BLACK);
            
        //scorre la matrice
        for(int i = 0; i < 13; i++){
            for(int j = 0; j < 13; j++){
                el = get(i, j);
                
                if(el.getContatore() != 0){
                    profit = el.getProfitBB();
                    btn = el.getBottone();
                    
                    //colora il bottone a seconda del profitto
                    btn.setEnabled(true);
                    if(profit > 2){
                        if(profit >= 25)
                            btn.setBackground(BottoneTabella.PROFIT_POS3);
                        else if(profit >= 10)
                            btn.setBackground(BottoneTabella.PROFIT_POS2);
                        else if(profit >= 2)
                            btn.setBackground(BottoneTabella.PROFIT_POS1);}
                    else if(profit < (-2)){
                        if(profit <= -25)
                            btn.setBackground(BottoneTabella.PROFIT_NEG3);
                        else if(profit <= -10)
                            btn.setBackground(BottoneTabella.PROFIT_NEG2);
                        else if(profit <= -2)
                             btn.setBackground(BottoneTabella.PROFIT_NEG1);
                    }
                    else
                        btn.setBackground(Color.WHITE);

                    String tip = (profit >= 0) ? "+" : "";
                    //aggiunge tooltip al bottone
                    if(profitViewMode == PROFIT_CASH_VIEW){
                        tip += String.format("%.2f", el.getProfitCash());
                        tip += "$";}
                    else{
                        tip += String.format("%.2f", profit);
                    }
                    ToolTipManager.sharedInstance().setInitialDelay(0);
                    btn.setToolTipText(tip);
                }
            }
        }
    }
    
    /**
     * Viene aggiornata la visualizzazione della matrice, colorando i bottoni
     * a seconda della frequenza della mano relativa, e vengono aggiunti tooltip.
     * Il testo dei bottoni diventa bianco.
     */
    public void showFrequency(){
        double freq, percExp, rapp;
        CoppiaCarte carte;
        ElementoMatrice el;
        BottoneTabella btn;
        
        //controllo se il testo dei bottoni era bianco
        if(!BottoneTabella.getTextColor().equals(Color.WHITE))
            BottoneTabella.setTextColor(Color.WHITE);
        //scorre la matrice
        for(int i = 0; i < 13; i++){
            for(int j = 0; j < 13; j++){
                el = get(i, j);
                
                if(el.getContatore() != 0){
                    freq = el.getDistribution();
                    btn = el.getBottone();
                    carte = el.getCarte();
                    
                    //numero di combinazioni relative alla mano
                    double combo;
                    if(!carte.isSuited())
                        combo = 12;
                    else{
                        if(carte.isPair())
                            combo = 6;
                        else
                            combo = 4;}
                    
                     //percentuale "attesa" della mano
                    percExp = combo*100 / 1326.0;
                    //percentuale delle mani distribuite rispetto a quella attesa
                    rapp = freq/ percExp * 100 - 100;
                    
                    //colora il bottone a seconda della frequenza
                    btn.setEnabled(true);
                    if(rapp > 10){
                        if(rapp < 30)
                            btn.setBackground(BottoneTabella.FREQ_HIGH);
                        else //> 30
                            btn.setBackground(BottoneTabella.FREQ_VERYHIGH);}
                    else if(rapp < -10){
                        if(rapp > -30)
                            btn.setBackground(BottoneTabella.FREQ_LOW);
                        else 
                             btn.setBackground(BottoneTabella.FREQ_VERYLOW);
                    }
                    else // -10 < x < 10
                        btn.setBackground(BottoneTabella.FREQ_NORMAL);

                    //aggiunge tooltip al bottone
                    String tip = "";
                    tip += String.format("%.2f", freq);
                    tip += "% ("; 
                    tip += String.format("%.2f", percExp);
                    tip += "%)";
                    ToolTipManager.sharedInstance().setInitialDelay(0);
                    el.getBottone().setToolTipText(tip);
                }
            }
        }
    }
    
    
    /*
     * Il metodo funziona solo per partite cash.
     */
    /**
     * Gli elementi contenuti nella matrice vengono aggiornati con i dati
     * contenuti nell'array di mani fornita come argomento. Ciò che subisce modifiche è 
     * il profitto (relativo ai BB), la frequenza di ogni mano (relativa alla
     * percentuale di distribuzione attesa), e il tooltip del bottone aggiornato.
     * I bottoni vengono colorati a seconda del profitto o della frequenza, e viene
     * aggiunto il tooltip. 
     * @param bottoneSel PROFIT se è selezionato il bottone del profitto, FREQUENCY altrimenti.
     */
    public void aggiorna(Mano[] mani, int bottoneSel){
        ElementoMatrice el;
        ManoCash curr;
        double profit;
        double bb = 0;
        try {
            bb = mani[0].getBB();
        } catch (GameTypeException ex) {
            Logger.getLogger(MatriceCarte.class.getName()).log(Level.SEVERE, null, ex);
        }
        contMani += mani.length;
        
        //ciclo che scorre tutte le mani da aggiornare
        for(int i = 0; i < mani.length; i++){
            //aggiorna il profitto e la frequenza
            el = get((curr = (ManoCash) mani[i]).getHoleCards());
            profit = curr.getProfit();
            profittoCashTot += profit;
            profittoBBTot += profit / (bb*2);
            
            el.addProfit(profit, bb);
            el.incrementa(contMani);
        }
        
        if(bottoneSel == PROFIT)
            showProfit();
        else
            showFrequency();
        
    }
    
    
    
    /**
     * Restituisce l'elemento in posizione [x][y] nella matrice.
     */
    public ElementoMatrice get(int x, int y){
        return matrice[x][y];
    }
    
    /**
     * Restituisce l'elemento nella posizione indicata dalle coordinate.
     * @param coordinate x e y tra 0 e 12
     */
    public ElementoMatrice get(Coordinate coordinate){
        return get(coordinate.getX(),coordinate.getY());
    }
    
    /**
     * Cerca nella matrice l'elemento con carte corrispondenti a quelle fornite
     * come parametro.
     * La ricerca dell'elemento all'interno della matrice viene implementata
     * con una sorta di algoritmo divide et impera: la matrice viene divisa tra 
     * suited e unsuited, quindi tra carte maggiori di dieci e minori, e così via.
     * @return l'elemento corrispondente della matrice
     */
    public ElementoMatrice get(CoppiaCarte cc){
        //ordino le carte a seconda di qual è quella più alta
        CoppiaCarte carte;
        ValoriCarte val1 = cc.getPrimoValore();
        ValoriCarte val2 = cc.getSecondoValore();
        if(val1.isStronger(val2))
            carte = new CoppiaCarte(val1,val2,cc.isSuited());
        else
            carte = new CoppiaCarte(val2,val1,cc.isSuited());
        
        //se è una coppia, scansiona la diagonale
        if(carte.isPair()){
            for(int i = 0; i < 13; i++){
                if(matrice[i][i].equals(carte))
                    return matrice[i][i];
            }
        }
        val1 = carte.getPrimoValore();
        //se le carte sono unsuited
        if(!carte.isSuited()){
            //da jack in su
            if(val1.isStronger(ValoriCarte.DIECI)){
                //re o asso
                if(val1.isStronger(ValoriCarte.DONNA)){
                    
                    //asso
                    if(val1.equals(ValoriCarte.ASSO)){
                        for(int i = 1; i < 13; i++){
                            if(matrice[0][i].equals(carte))
                                return matrice[0][i];}
                    }
                    
                    //re
                    for(int i = 2; i < 13; i++){
                        if(matrice[1][i].equals(carte))
                            return matrice[1][i];}
                }
                //donna 
                if(val1.equals(ValoriCarte.DONNA)){
                    for(int i = 3; i < 13; i++){
                        if(matrice[2][i].equals(carte))
                            return matrice[2][i];}
                }
                //jack
                for(int i = 4; i < 13; i++){
                    if(matrice[3][i].equals(carte))
                        return matrice[3][i];}
            }
            
            //da dieci in giù
            
            //da dieci a otto
            if(val1.isStronger(ValoriCarte.SETTE)){
                
                //dieci
                if(val1.equals(ValoriCarte.DIECI)){
                    for(int i = 5; i < 13; i++){
                        if(matrice[4][i].equals(carte))
                            return matrice[4][i];}
                }
                
                //nove
                if(val1.equals(ValoriCarte.NOVE)){
                    for(int i = 6; i < 13; i++){
                        if(matrice[5][i].equals(carte))
                            return matrice[5][i];}
                }
                
                //otto
                for(int i = 7; i < 13; i++){
                        if(matrice[6][i].equals(carte))
                            return matrice[6][i];}
            }
            
            //da sette in giù
            
            //sette o sei
            if(val1.isStronger(ValoriCarte.CINQUE)){
                
                //sette
                if(val1.equals(ValoriCarte.SETTE)){
                    for(int i = 8; i < 13; i++){
                        if(matrice[7][i].equals(carte))
                            return matrice[7][i];}
                }
                
                //sei
                for(int i = 9; i < 13; i++){
                    if(matrice[8][i].equals(carte))
                        return matrice[8][i];}
            }
            
            //cinque in giù
            
            //cinque
            if(val1.equals(ValoriCarte.CINQUE)){
                for(int i = 10; i < 13; i++){
                    if(matrice[9][i].equals(carte))
                        return matrice[9][i];}
            }
            
            //quattro
            if(val1.equals(ValoriCarte.QUATTRO)){
                if(matrice[10][11].equals(carte))
                    return matrice[10][11];
                return matrice[10][12];
            }
            
            //tre
            if(val1.equals(ValoriCarte.TRE))
                return matrice[11][12];
            else
                return null;
        }
        
        
        
        //UNSUITED
        //da jack in su
            if(val1.isStronger(ValoriCarte.DIECI)){
                //re o asso
                if(val1.isStronger(ValoriCarte.DONNA)){
                    
                    //asso
                    if(val1.equals(ValoriCarte.ASSO)){
                        for(int i = 1; i < 13; i++){
                            if(matrice[i][0].equals(carte))
                                return matrice[i][0];}
                    }
                    
                    //re
                    for(int i = 2; i < 13; i++){
                        if(matrice[i][1].equals(carte))
                            return matrice[i][1];}
                }
                //donna 
                if(val1.equals(ValoriCarte.DONNA)){
                    for(int i = 3; i < 13; i++){
                        if(matrice[i][2].equals(carte))
                            return matrice[i][2];}
                }
                //jack
                for(int i = 4; i < 13; i++){
                    if(matrice[i][3].equals(carte))
                        return matrice[i][3];}
            }
            
            //da dieci in giù
            
            //da dieci a otto
            if(val1.isStronger(ValoriCarte.SETTE)){
                
                //dieci
                if(val1.equals(ValoriCarte.DIECI)){
                    for(int i = 5; i < 13; i++){
                        if(matrice[i][4].equals(carte))
                            return matrice[i][4];}
                }
                
                //nove
                if(val1.equals(ValoriCarte.NOVE)){
                    for(int i = 6; i < 13; i++){
                        if(matrice[i][5].equals(carte))
                            return matrice[i][5];}
                }
                
                //otto
                for(int i = 7; i < 13; i++){
                        if(matrice[i][6].equals(carte))
                            return matrice[i][6];}
            }
            
            //da sette in giù
            
            //sette o sei
            if(val1.isStronger(ValoriCarte.CINQUE)){
                
                //sette
                if(val1.equals(ValoriCarte.SETTE)){
                    for(int i = 8; i < 13; i++){
                        if(matrice[i][7].equals(carte))
                            return matrice[i][7];}
                }
                
                //sei
                for(int i = 9; i < 13; i++){
                    if(matrice[i][8].equals(carte))
                        return matrice[i][8];}
            }
            
            //cinque in giù
            
            //cinque
            if(val1.equals(ValoriCarte.CINQUE)){
                for(int i = 10; i < 13; i++){
                    if(matrice[i][9].equals(carte))
                        return matrice[i][9];}
            }
            
            //quattro
            if(val1.equals(ValoriCarte.QUATTRO)){
                if(matrice[10][11].equals(carte))
                    return matrice[11][10];
                return matrice[12][10];
            }
            
            //tre
            if(val1.equals(ValoriCarte.TRE))
                return matrice[12][11];
            else
                return null;
    }
    
    /**
     * Ritorna una stringa che rappresenta graficamente la matrice.
     */
    @Override
    public String toString(){
        String s = "";
        CoppiaCarte cc;
        for(int i = 0; i < 13; i++){
            for(int j = 0; j < 13; j++){
                cc = matrice[i][j].getCarte();
                s += "["+cc;
                if(cc.isSuited())
                    s+= "]";
                else
                    s+=" ]";
            }
            s+="\n";
        }
        
        return s;
    }

    /**
     * Vengono selezionati o deselezionati i bottoni nella tabella corrispondenti
     * alla categoria con nome uguale a quello fornito come parametro.
     * Il boolean dell'argomento deve essere <code>true</code> se la categoria
     * è stata selezionata, <code>false</code> altrimenti.
     * @param cat corrisponde al nome della categoria nel JTree
     * @param sel se la categoria è stata selezionata o deselezionata
     * @return una lista contenente le coppie di carte che hanno subito una modifica
     */
    public LinkedList<CoppiaCarte> selezionaCategoria(String cat, boolean sel){
        Categoria[] selezione = null;
        ElementoMatrice el;
        Categoria def[] = Categoria.getDefault();
        LinkedList<CoppiaCarte> modifica = new LinkedList<CoppiaCarte>();
        
        //cerco la categoria tra quelle default
        for(int i = 0; i < def.length; i++){
            if(def[i].getNome().equals(cat)){
                selezione = new Categoria[1];
                selezione[0] = def[i];
                break;}
        }
        //se non è tra le 10 di default
        if(selezione == null){
            if(cat.equals("Monster")){
                selezione = new Categoria[2];
                selezione[0] = def[0];//high pairs
                selezione[1] = def[1];//AK
            }
            else if(cat.equals("Premium")){
                selezione = new Categoria[2];
                selezione[0] = def[2];//medium pairs
                selezione[1] = def[3];//AQ, AJ
            }
            else if(cat.equals("Good")){
                selezione = new Categoria[2];
                selezione[0] = def[4];//small pairs
                selezione[1] = def[5];//high face cards
            }
            else if(cat.equals("Medium")){
                selezione = new Categoria[3];
                selezione[0] = def[6];//suited
                selezione[1] = def[7];//unsuited
                selezione[2] = def[8];//ace rag
            }
            else if(cat.equals("Connectors")){
                selezione = new Categoria[2];
                selezione[0] = def[6];//suited
                selezione[1] = def[7];//unsuited
            }
            else if(cat.equals("All hands")){//seleziona tutte le mani
                for(int i = 0; i < 13; i++){
                    for(int j = 0; j < 13; j++){
                        el = matrice[i][j];
                        el.getBottone().setSelected(sel);
                        modifica.add(el.getCarte());
                            }
                }
                return modifica;
            }
        }
        
        //seleziona la/le categorie 
        for(Categoria c : selezione){
            LinkedList<Coordinate> pos = c.getPosizioni();
            ListIterator iter = pos.listIterator();
            while(iter.hasNext()){
                el =  get((Coordinate)iter.next());
                el.getBottone().setSelected(sel);
                modifica.add(el.getCarte());
            }
        }
        
        return modifica;
    }
    
    
    /**
     * Viene scansionata la matrice, costruendo una stringa che rappresenti 
     * i range selezionati. 
     * es. A7-A3 (che significa A7, A6, A5, A4, A3), K9s+ (cioè K9s, KTs, KJs, KQs)
     * , 65...
     */
    public String rangeSelezionati() {
        StringBuilder str = new StringBuilder();
        CoppiaCarte start = null;
        ElementoMatrice el;
        CoppiaCarte top;
        
        /*
         * ciclo per le coppie
         */
        for(int i = 0; i < 12; i++){
            el = get(i, i);
            if(el.isSelected()){
                if(start == null){
                    if(!get(i+1, i+1).isSelected())
                        str.append(el.getCarte()).append(", ");
                    else
                        start = el.getCarte();
                }
                else{
                    if(!get(i+1, i+1).isSelected()){
                        if(start.toString().equals("AA"))
                            str.append(el.getCarte()).append("+, ");
                        else
                            str.append(start).append("-").append(el.getCarte()).append(", ");
                        start = null;
                    }
                }
            }
        }
        if(get(12, 12).isSelected()){
            if(start != null){
                if(start.toString().equals("AA"))
                    str.append("22+, ");
                else
                    str.append(start).append("-22, ");
            }
            else
                str.append("22, ");
        }
        start = null;
        
        /*
         * ciclo che scorre la metà inferiore della matrice
         */
        for(int i = 0; i < 12; i++){
            top = get(i, i+1).getCarte();
            for(int j = i+1; j < 12; j++){
                el = get(i, j);
                if(el.isSelected()){
                    if(start == null){
                        if(!get(i, j+1).isSelected())
                            str.append(el.getCarte()).append(", ");
                        else
                            start = el.getCarte();
                    }
                    else{
                        if(!get(i, j+1).isSelected()){
                            if(start.equals(top))
                                str.append(el.getCarte()).append("+, ");
                            else
                                str.append(start).append("-").append(el.getCarte()).append(", ");
                            start = null;
                        }
                    }
                }
            }
            //l'ultimo elemento della colonna
            if((el = get(i, 12)).isSelected()){
                if(start != null){
                    if(start.equals(top))
                        str.append(start.getPrimoValore()).append("2+, ");
                    else
                        str.append(start).append("-").append(start.getPrimoValore()).append("2, ");
                }
                else
                    str.append(top.getPrimoValore()).append("2, ");
            }
            start = null;
        }
        
        /*
         * ciclo che scorre la metà superiore della matrice (la parte suited)
         */
        for(int i = 0; i < 12; i++){
            top = get(i+1, i).getCarte();
            for(int j = i+1; j < 12; j++){
                el = get(j, i);
                if(el.isSelected()){
                    if(start == null){
                        if(!get(j+1, i).isSelected())
                            str.append(el.getCarte()).append(", ");
                        else
                            start = el.getCarte();
                    }
                    else{
                        if(!get(j+1, i).isSelected()){
                            if(start.equals(top))
                                str.append(el.getCarte()).append("+, ");
                            else
                                str.append(start).append("-").append(el.getCarte()).append(", ");
                            start = null;
                        }
                    }
                }
            }
            //l'ultimo elemento della colonna
            if((el = get(12, i)).isSelected()){
                if(start != null){
                    if(start.equals(top))
                        str.append(start.getPrimoValore()).append("2s+, ");
                    else
                        str.append(start).append("-").append(start.getPrimoValore()).append("2s, ");
                }
                else
                    str.append(top.getPrimoValore()).append("2s, ");
            }
            start = null;
        }
        
        
        return str.toString();
    }
    
    /**
     * Imposta la modalità di visualizzazione del profitto nei tooltip.
     * Se la modalità fornita come parametro è diversa da quella preesistente, viene
     * aggiornata la visualizzazione della matrice.
     * @param il valore corrispondente al campo PROFIT_CASH_VIEW se è selezionata
     * la visualizzazione del profitto in $, altrimenti PROFIT_BB_VIEW.
     */
    public void setProfitViewMode(int viewMode){
       if(profitViewMode == viewMode)
           return;
       
        profitViewMode = viewMode;
        
        double profit;
        ElementoMatrice el;
        BottoneTabella btn;
        
        //scorre la matrice
        for(int i = 0; i < 13; i++){
            for(int j = 0; j < 13; j++){
                el = get(i, j);
                
                if(el.getContatore() != 0){
                    profit = el.getProfitBB();
                    btn = el.getBottone();
                    
                    String tip = (profit >= 0) ? "+" : "";
                    //aggiunge tooltip al bottone
                    if(profitViewMode == PROFIT_CASH_VIEW){
                        tip += String.format("%.2f", el.getProfitCash());
                        tip += "$";}
                    else{
                        tip += String.format("%.2f", profit);
                    }
                    ToolTipManager.sharedInstance().setInitialDelay(0);
                    btn.setToolTipText(tip);
                }
            }
        }
    
    }
    
    /**
     * Calcola la frequenza con cui sono state distribuite le mani selezionate 
     * rispetto alla media, cioè la differenza tra la frequenza con cui sono state
     * distribuite e quella "attesa".
     * La percentuale di mani occupata dalla selezione, cioè il range, è calcolato
     * come x : 100 = mani : 1326, dove mani è il numero di combo selezionate;
     * invece la percentuale di mani distribuite è calcolata come x : 100 = n : nMani,
     * dove n è il contatore delle mani distribuite, e nMani il numero totale di mani
     * distribuite.
     * @param selezione una lista contenente le carte selezionate
     */
    public double getFrequenzaSelezione(List<CoppiaCarte> selezione){
        if(selezione.isEmpty() || selezione.size() == 169)
            return Double.NaN;
        
        int cont = 0;
        int comboCont = 0;
        ElementoMatrice el;
        
        for(CoppiaCarte coppia : selezione){
            el = get(coppia);
            cont += el.getContatore();
            if(!coppia.isSuited()){
                if(!coppia.isPair())
                    comboCont += 12;
                else
                    comboCont += 6;
            }
            else
                comboCont += 4;
        }
        //percentuale "attesa" delle mani selezionate
        double percExp = comboCont*100 / 1326.0;
        
        //percentuale delle mani distribuite rispetto al numero di mani 
        double percDealt = cont*100.0 / contMani;
        
        return percDealt - percExp;
        
    }
    
    /**
     * Restituisce la somma del profitto in $ di ogni mano selezionata.
     * @param selezione la lista contenente le mani selezionate. Se è vuota è considerata
     * come se fosse piena.
     * @return la somma del profitto in $
     */
    public double getSommaProfitto(List<CoppiaCarte> selezione){
        //se tutte le carte sono selezionate
        if(selezione.isEmpty() || selezione.size() == 169)
            return profittoCashTot;
        
        double profitto = 0;
        //altrimenti per ogni elemento nella lista cerca la corrispondenza nella matrice
        for(CoppiaCarte coppia : selezione){
            profitto += get(coppia).getProfitCash();
        }
        
        return profitto;
    }
         
    /**
     * Restituisce la somma del profitto in Big Bets per tutte le mani.
     * @return la somma del profitto in Big Bets (2x Big Blind)
     */
    public double getSommaBB(){
//        //se tutte le carte sono selezionate
//        if(selezione.isEmpty() || selezione.size() == 169)
          return profittoBBTot;
        
//        double profitto = 0;
//        //altrimenti per ogni elemento nella lista cerca la corrispondenza nella matrice
//        for(CoppiaCarte coppia : selezione){
//            profitto += get(coppia).getProfitBB();
//        }
//        
//        return profitto;
    }
}
