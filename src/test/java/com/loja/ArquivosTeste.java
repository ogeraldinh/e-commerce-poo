package com.loja;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class ArquivosTeste {
    public static String ler(File arquivo) throws IOException {
        try (FileInputStream entrada = new FileInputStream(arquivo)) {
            return new String(entrada.readAllBytes(), "UTF-8");
        }
    }

    public static void escrever(File arquivo, String texto) throws IOException {
        try (FileOutputStream saida = new FileOutputStream(arquivo)) {
            saida.write(texto.getBytes("UTF-8"));
        }
    }
}
