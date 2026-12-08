package fitxers;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;


import dades.*;
import excepcions.*;
import data.*;
import llistes.LlistaUsuaris;

public class FitxerUsuaris {
    
    private static final String SEPARADOR = ";";
    private Usuari[] llista;
    private int num_elem; 

    /**
     * Metode que llegeix el fitxer de text de usuaris i retorna una llistaUsuaris nova
     * 
     * @param rutaFitxer cami del fitxer de text
     * @return llistaUsuaris inicialitzada amb les dades del fitxer
     * @throws IOException 
     */
    public static LlistaUsuaris carregarFitxerText(String rutaFitxer) throws IOException {
        LlistaUsuaris novaLlista = new LlistaUsuaris();

        try (BufferedReader br = new BufferedReader(new FileReader(rutaFitxer))) {
            String linia;
            int numLinia = 0;

            while ((linia = br.readLine()) != null) {
                numLinia++;
                linia = linia.trim();

                if (!linia.isEmpty()) {
                    try {
                        Usuari u = parsejarLiniaUsuari(linia, numLinia);
                        novaLlista.afegirUsuari(u);
                    } catch (UsuariNoValidException e) {
                        System.err.println("Avís a la línia " + numLinia + " del fitxer d'usuaris: " + e.getMessage());
                    } catch (NumberFormatException e) {
                        System.err.println("Error de format numèric a la línia " + numLinia + ": " + e.getMessage());
                    }
                }
            }
        } catch (FileNotFoundException e) {
            throw new FileNotFoundException("No s'ha trobat el fitxer d'usuaris a la ruta: " + rutaFitxer);
        }

        return novaLlista;
    }


    /**
     * Metode que aguarda tots els usuaris de la llista en n fitxer de text, sobreescriu el contingut anterior
     * 
     * @param rutaFitxer cami del fitxer de sortida
     * @throws IOException
     */
    public static void guardarFitxerText(String rutaFitxer, LlistaUsuaris llista) throws IOException, UsuariNoValidException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(rutaFitxer, false))) {
            for (int i = 0; i < llista.getNumElem(); i++) {
                String linia = formatarLiniaUsuari(llista.getUsuari(i));
                if (linia != null) {
                    bw.write(linia);
                    bw.newLine();
                }
            }
        }
    }


    /**
     * Metode que converteix una linia del fitxer de text en un Objecte Estudiant, Investigador o Empresa
     * 
     * @param linia linia llegida del fitxer separda per ';'
     * @param numLinia numero de linia 
     * @return nova instancia de la subclasse d'usuari corresponent
     * @throws UsuariNoValidException
     * @throws NumberFormatException
     */
    private static Usuari parsejarLiniaUsuari(String linia, int numLinia)
            throws UsuariNoValidException, NumberFormatException {

        String[] camps = linia.split(SEPARADOR);

        if (camps.length < 6) {
            throw new UsuariNoValidException("Falten camps a la línia " + numLinia + " (s'esperaven 6 atributs).");
        }

        String tipus = camps[0].trim().toUpperCase();
        String alias = camps[1].trim();
        String nom = camps[2].trim();
        String correu = camps[3].trim();

        Usuari usuariCreat = null;

        if (tipus.equals("ESTUDIANT")) {
            String ensenyament = camps[4].trim();
            int anyInici = Integer.parseInt(camps[5].trim());
            usuariCreat = new Estudiant(alias, nom, correu, ensenyament, anyInici);

        } else if (tipus.equals("INVESTIGADOR")) {
            String departament = camps[4].trim();
            String codiProjecte = camps[5].trim();
            usuariCreat = new Investigador(alias, nom, correu, departament, codiProjecte);

        } else if (tipus.equals("EMPRESA")) {
            String cif = camps[4].trim();
            String personaContacte = camps[5].trim();
            usuariCreat = new Empresa(alias, nom, correu, cif, personaContacte);

        } else {
            throw new UsuariNoValidException("Tipus d'usuari desconegut '" + tipus + "' a la línia " + numLinia);
        }

        return usuariCreat;
    }


    /**
     * Metode que converteix un objecte Usuari en una linia de text amb els seus atributs
     * 
     * @param u objecte usuari a formatar
     * @return cadena que s'escriura al fitxer 
     */
    private static String formatarLiniaUsuari(Usuari u) {
        String linia = null;

        if (u instanceof Estudiant) {
            Estudiant est = (Estudiant) u;
            linia = "ESTUDIANT" + SEPARADOR
                    + est.getAlias() + SEPARADOR
                    + est.getNom() + SEPARADOR
                    + est.getCorreu() + SEPARADOR
                    + est.getEnsenyament() + SEPARADOR
                    + est.getAnyInici();

        } else if (u instanceof Investigador) {
            Investigador inv = (Investigador) u;
            linia = "INVESTIGADOR" + SEPARADOR
                    + inv.getAlias() + SEPARADOR
                    + inv.getNom() + SEPARADOR
                    + inv.getCorreu() + SEPARADOR
                    + inv.getDepartament() + SEPARADOR
                    + inv.getCodiProjecte();

        } else if (u instanceof Empresa) {
            Empresa emp = (Empresa) u;
            linia = "EMPRESA" + SEPARADOR
                    + emp.getAlias() + SEPARADOR
                    + emp.getNom() + SEPARADOR
                    + emp.getCorreu() + SEPARADOR
                    + emp.getCif() + SEPARADOR
                    + emp.getPersonaContacte();
        }

        return linia;
    }
}
