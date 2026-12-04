package com.basic;

import java.util.Stack;

public class Mazzo extends Stack<Carta>{
	private Stack<Carta> scarti = new Stack<Carta>();

	public Mazzo(){
		super();
		Seme s = Seme.PICCHE;
		ValoriCarte v = ValoriCarte.ASSO;
                //due cicli, uno per il seme l'altro per il valore
		for(int i = 0; i < 13; i++){
			v = v.successivo();
			for(int j = 0; j < 4; j++){
				Carta c = new Carta(v, s = s.successivo());
				this.push(c);
				}
			}
		}


	public void combina(Stack<Carta> altro){
		while(!altro.isEmpty()){
			Carta c = altro.pop();
			this.push(c);
			}
		}

    @Override
	public String toString(){
		String s = "";
		while(!this.empty()){
			Carta c = this.pop();
			s += c.toString() + "\n";
			scarti.push(c);
		}
		this.combina(scarti);
		return s;
	}

        public void remove(Carta c){
                Stack<Carta> sc = new Stack<Carta>();
                while(!this.isEmpty()){
                    Carta pop = this.deal();
                    if(pop.equals(c)){
                        this.combina(sc);
                        return;
                    }
                    else{
                        sc.push(pop);
                    }

                }
                this.combina(sc);
        }


	public void mescola(){
                Carta c;
                Carta[] arr = new Carta[52];
                arr = this.toArray(arr);
                int sel;
                //RIPETE TUTTO 500 VOLTE
                for(int j = 0; j < 500; j++){
                //primo ciclo: divide il mazzo in due e mischia
                for(int i = 0; i < 26; i++){
                    c = arr[i];
                    sel = (int)(26*Math.random()+26);
                    arr[i] = arr[sel];
                    arr[sel] = c;}
                //secondo ciclo: divide il mazzo in quattro e mischia
                for(int i = 0; i < 26; i++){
                    if(i < 13){
                        c = arr[i];
                        sel = (int)(13*Math.random()+13);
                        arr[i] = arr[sel];
                        arr[sel] = c;
                    }
                    else{
                        c = arr[i+13];
                        sel = (int)(13*Math.random()+13);
                        arr[i+13] = arr[sel];
                        arr[sel] = c;
                    }
                }
            }
                //converto array in stack
                for(int i = 0; i < 52; i++){
                    this.push(arr[i]);
                }

		}

	public void rimescola(){
		this.combina(scarti);
		this.mescola();}

        //
	public Carta deal(){
		Carta c = this.pop();
		return c;}


	public static final long serialVersionUID = 24362462L;

	}