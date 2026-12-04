package test;

import java.io.File;

import com.reader.ReaderManager;

public class TestAutoImport {

	
	public static void main(String[] args) {
		ReaderManager manager = new ReaderManager();
		manager.setAutoImportDirectories(new File[]{new File("/home/alex/Documenti/hh_varie/PokerStars")});
		manager.activateAutoImport();
	}

}
