package com.basic;

import com.utili.BottoneTabella;

/**
 * Le istanze della classe sono utilizzate da {@link MatriceCarte}.
 * @author Alex
 */
public class ElementoMatrice{
    /**
     * Ogni elemento della matrice è caratterizzato da una coppia di carte e 
     * tre double: due che memorizzano il profitto (uno in BB e l'altro in $) e il terzo
     * la percentuale di distribuzione (rispetto al contatore, che va aumentato 
     * ad ogni occorrenza della carta con <code>incrementa()</code>). 
     * 
     * Ad ogni elemento è associato nella matrice il bottone con la posizione
     * corrispondente nella griglia di bottoni; 
     */
        private CoppiaCarte carte;
        private double profitCash;
        private double profitBB;
        private double distr;
        private int cont;
        private BottoneTabella btn;
        
        /**
         * @param carte la coppia di carte relativa all'elemento
         */
        public ElementoMatrice(CoppiaCarte carte){
            this.carte = carte;
            profitCash = 0;
            profitBB = 0;
            cont = 0;
            distr = 0;
            
        }
        
        public CoppiaCarte getCarte(){
            return carte;
        }
        
        /**
         * Restituisce il profitto in Big Bets. 
         */
        public double getProfitBB(){
            return profitBB;
        }
        
        /**
         * Restituisce il profitto in $.
         */
        public double getProfitCash(){
            return profitCash;
        }
        
        public double getDistribution(){
            return distr;
        }
        
        /**
         * Imposta la selezione del bottone a cui si riferisce questo elemento.
         */
        public void setSelected(boolean b){
            btn.setSelected(b);
        }
        
        /**
         * <code>true</code> se il bottone a cui si riferisce questo elemento
         * è selezionato.
         * @return 
         */
        public boolean isSelected(){
            return btn.isSelected();
        }
        
        /**
         * 
         * @return il contatore delle occorrenze dell'elemento.
         */
        public int getContatore(){
            return cont;
        }
        
        public void setBottone(BottoneTabella btn){
            this.btn = btn;
        }
        
        public BottoneTabella getBottone(){
            return btn;
        }
        
        /**
         * Vengono aggiornati i campi del profitto, sia per il profitto in $ 
         * che in BB.
         * @param profit il guadagno in $
         * @param bb il big blind della mano (attenzione: non la big bet)
         */
        public void addProfit(double profit, double bb){
            profitCash += profit;
            profitBB += (profit / (bb*2));
        }
        
        /**
         * Viene incrementato il contatore delle occorrenze della mano, e viene 
         * calcolata la frequenza della mano rispetto al numero di mani, fornito
         * come argomento. La frequenza è ottenibile con <code>getDistribution()</code>.
         * @param length il numero di mani totale (da quando è stata inizializzata la matrice)
         */
        public void incrementa(int length){
            cont++;
                    
            double percDealt = cont*100.0 / length;
            distr = percDealt; 
        }
        
        /**
         * <code>true</code> se la coppia di carte fornita come argomento
         * è uguale a quella propria dell'elemento.
         */
        public boolean equals(CoppiaCarte altre){
        return altre.equals(this.carte);
    }
        
    @Override
        public String toString(){
            return carte +
                     "           || profit: "+profitCash+" ("+profitBB+")"+" distribuzione: "+distr+ 
                    "("+cont+")";
        }
        
    }