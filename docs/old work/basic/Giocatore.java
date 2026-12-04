package com.basic;

/**
 * La classe rappresenta istanze di giocatori, con dati letti dalle hand history.
 * @author Alex
 */
public class Giocatore{
	private double chips;
	private Carta c1;
	private Carta c2;
	private String nome;
	private Punto punto;
        private boolean won;

        /** 
        L'oggetto Giocatore ha 6 campi: un double per le chips, due Carta che
        rappresentano il valore e il seme delle carte date al giocatore
        (possono essere null), un campo che rappresenta il Punto della mano,
        un campo che memorizza se il giocatore ha vinto il piatto della mano, e
        il nome del giocatore.

         */
	public Giocatore(double cc, Carta a, Carta b, Punto pt, boolean bo, String nome){
		chips = cc;
		c1 = a;
		c2 = b;
		punto = pt;
                won = bo;
                this.nome = nome;
		}

        /**
         * Costruttore utilizzato dalla classe {@link OddsCalculator}
         */
        public Giocatore(Carta a, Carta b, Punto p){
            this.c1 = a;
            this.c2 = b;
            this.punto = p;
        }

    @Override
	public String toString(){
		return this.nome + "|| chips: " + this.chips + " || dealt: " + 
                       this.c1 + " " + this.c2 +"\n"+punto.toString();
		}

        public String getNome(){
            return this.nome;
        }

        public double getChips(){
            return this.chips;
        }

        public Punto getPunto(){
            return this.punto;
        }

        /**
         * Ritorna la prima delle due hole cards.
         */
        public Carta prima(){
            return this.c1;
        }
        
        /**
         * Ritorna la seconda delle due hole cards.
         */
        public Carta seconda(){
            return this.c2;
        }
        
        /**
         * Ritorna entrambe le hole cards.
         */
        public CoppiaCarte getCarte(){
            return new CoppiaCarte(c1, c2);
        }
        
        public boolean isWinner(){
            return (this.won);
        }


	public void setNome(String nuovonome){
		this.nome = nuovonome;
		}

	public void setChips(double cc){
		this.chips = cc;
		}
        
	public void setCarte(Carta a, Carta b){
		this.c1 = a;
		this.c2 = b;
		}

        public void setPunto(Punto pt){
                this.punto = pt;
        }

        public void setWinner(){
                this.won = true;
        }

	/**
         * Ritorna true se le carte dei due giocatori sono uguali.
         * @see Carta
         */
	public boolean equals(Giocatore altro){
		return ((this.c1.equals(altro.c1)) && (this.c2.equals(altro.c2))) || ((this.c1.equals(altro.c2)) && (this.c2.equals(altro.c1)));
		}

	/**
         * Modifica il campo chips di <code>this</code> e <code>altro</code>
         * spostando le chips da this ad altro.
         * @param cc le chips da spostare.
         */
	public void versaChips(double cc, Giocatore altro){
		if(this.chips < cc){
			altro.setChips(this.chips);
			this.setChips(0);
			}

		else{
			altro.setChips(altro.chips + cc);
			this.setChips(this.chips - cc);
			}
		}


}