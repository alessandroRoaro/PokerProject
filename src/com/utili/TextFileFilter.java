package com.utili;

import java.io.File;
import java.io.FileFilter;

/**
 * Un filtro che permette solo i file di estensione .txt oppure le directories.
 * @author alex
 *
 */
public class TextFileFilter implements FileFilter {
	
	
    @Override
    public boolean accept(File file) {
        // Allow only directories, or files with ".txt" extension
        return file.isDirectory() || file.getAbsolutePath().endsWith(".txt");
    }
    
}

