package es.unirioja.proyecto.model;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

public class ValidadorUtf8 {

	public static boolean esUtf8Valido(String ruta) {
		return esUtf8Valido(new File(ruta));
	}

	public static boolean esUtf8Valido(File fichero) {
		if (fichero == null || !fichero.exists() || !fichero.isFile()) {
			return false;
		}

		try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(fichero))) {
			byte[] buff = new byte[2048];
			int leidos;
			int pendientes = 0;

			while ((leidos = bis.read(buff)) != -1) {
				for (int i = 0; i < leidos; i++) {
					int b = buff[i] & 0xFF;

					if (pendientes == 0) {
						if ((b & 0x80) == 0x00) {
							pendientes = 0;
						} else if ((b & 0xE0) == 0xC0) {
							if (b < 0xC2) {
								return false;
							}
							pendientes = 1;
						} else if ((b & 0xF0) == 0xE0) {
							pendientes = 2;
						} else if ((b & 0xF8) == 0xF0) {
							if (b > 0xF4) {
								return false;
							}
							pendientes = 3;
						} else {
							return false;
						}
					} else {
						if ((b & 0xC0) != 0x80) {
							return false;
						}
						pendientes--;
					}
				}
			}

			return pendientes == 0;
		} catch (IOException ex) {
			ex.printStackTrace();
			return false;
		}
	}

}
