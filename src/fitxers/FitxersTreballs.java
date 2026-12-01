package fitxers;

import java.io.EOFException;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import dades.Treball;
import excepcions.*;

public class FitxersTreballs {
    
    private static final String nom_fitxer = "treballs.ser";        // Nom del fitxer serialitzat de informació de treballs
    
    /*ENCARA FALTA REVISAR ALGUNS CASOS D'ERROR I FER JOC DE PROVES */

    /**
     * Mostra les dades de una maquina segons el seu codi
     * @param llista de treballs que es vol guardar al fitxer (treballs.ser)
     */
    public static void guardarTreballs (Treball[] llista) throws IOException, FitxerTreballsException{
        ObjectOutputStream outputFile;
        
        if(llista == null){
            throw new FitxerTreballsException("No hi ha cap llista de treballs per guardar.");
        }
        else{ 
            try {
                outputFile = new ObjectOutputStream(new FileOutputStream(nom_fitxer));
                
                for (int i=0; i<llista.length; i++) {
                    outputFile.writeObject(llista[i]);
                }
                outputFile.close();
            }
            catch (IOException e) {
                throw new FitxerTreballsException("Error en escriure el fitxer.");
            }
        }
    }

    /**
     * Mostra les dades de una maquina segons el seu codi
     * @param llista de treballs que es vol guardar al fitxer (treballs.ser)
     */
    public static void llegirTreballs (Treball[] llista) throws IOException, FitxerTreballsException{
        ObjectInputStream inputFile;
        inputFile = new ObjectInputStream(new FileInputStream(nom_fitxer));

        int num = inputFile.readInt();
        
        if(num < 0){
            throw new FitxerTreballsException("No s'ha trobat cap treball.");
        }
        else{
            try {                
                for (int i=0; i<llista.length; i++) {
                    llista[i]=(Treball)inputFile.readObject();
                }
                inputFile.close();
            }
            catch (FileNotFoundException e) {
                throw new FitxerTreballsException("No es troba el fitxer.");
            }
            catch (EOFException e) {
                throw new FitxerTreballsException("El fitxer està incomplet.");
            }
            catch (IOException e) {
                throw new FitxerTreballsException("Error en l'arxiu d'entrada.");
            }
            catch (ClassNotFoundException e) {
                throw new FitxerTreballsException("No es troba la classe Treball.");
            }
            catch (ClassCastException e){
                throw new FitxerTreballsException("El format de l'arxiu no és correcte.");
            }
        }
    }

}
