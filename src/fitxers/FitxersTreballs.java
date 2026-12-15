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
import llistes.LlistaTreballs;

public class FitxersTreballs {
    
    private static final String nom_fitxer = "src/data/treballs.ser";        // Nom del fitxer serialitzat de informació de treballs
    
    /**
     * Mostra les dades de una maquina segons el seu codi
     * @param llista de treballs que es vol guardar al fitxer (treballs.ser)
     */
    public static void guardarTreballs(LlistaTreballs llista) throws FitxerTreballsException {
        if (llista == null) {   //no treballs
            throw new FitxerTreballsException("No hi ha cap llista de treballs per guardar.");
        }

        try (ObjectOutputStream outputFile = new ObjectOutputStream(new FileOutputStream(nom_fitxer))) {
            
            outputFile.writeInt(llista.getNumElements());
            for (int i = 0; i < llista.getNumElements(); i++) {
                outputFile.writeObject(llista.getTreball(i));
            }
        }
        catch (IOException e) {
            throw new FitxerTreballsException("Error en escriure el fitxer.");
        }
        catch (TreballNoValidException e) {
            throw new FitxerTreballsException("Hi ha un treball no vàlid a la llista.");
        }
    }

    /**
     * Mostra les dades de una maquina segons el seu codi
     * @param llista de treballs que es vol guardar al fitxer (treballs.ser)
     */
    public static LlistaTreballs llegirTreballs() throws IOException, FitxerTreballsException{
        LlistaTreballs llista = new LlistaTreballs();

        
        try (ObjectInputStream inputFile = new ObjectInputStream(new FileInputStream(nom_fitxer))) {
            int num = inputFile.readInt();

            if (num < 0) {
                throw new FitxerTreballsException("Fitxer malmès: nombre de treballs negatiu.");
            }
            for (int i = 0; i < num; i++) {
                llista.afegirTreball((Treball) inputFile.readObject());
            }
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
        catch (TreballNoValidException e) {
            throw new FitxerTreballsException("El fitxer conté un treball no vàlid.");
        }
        return llista;
    }

}
