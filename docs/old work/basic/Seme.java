package com.basic;

public enum Seme{
	CUORI("h"), QUADRI("d"), FIORI("c"), PICCHE("s");

private String seme;

private Seme(String s){
	this.seme = s;
	}

    @Override
public String toString() {
	return seme;
		}
public boolean equals(Seme altro){
    return this.compareTo(altro) == 0;
}

public Seme successivo() {
	return Seme.values()[(this.ordinal() + 1) % 4];
	}
}