package fitxers;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import dades.Maquina;
import dades.MaquinaFilament;
import dades.MaquinaResina;
import dades.MaquinaLaser;
import llistes.LlistaMaquines;
import excepcions.MaquinaNoValidException;

/**
 * Classe que permet llegir i guardar les dades de les
 * màquines en un fitxer de text.
 */
public class FitxersMaquines {

    private static final String nom_fitxer = "src/data/maquines.txt";


    /**
     * Llegeix les dades de les màquines del fitxer de text
     * i les guarda a la llista.
     *
     * @return llista de màquines llegides
     * @throws IOException Si es produeix un error de lectura del fitxer.
     * @throws MaquinaNoValidException Si les dades o el format no són vàlids.
     */
    public static LlistaMaquines llegirMaquines()
            throws IOException, MaquinaNoValidException {

        LlistaMaquines llista = new LlistaMaquines();   //llista on es guardaran les dades de les màquines llegides del fitxer
        BufferedReader inputFile;

        inputFile = new BufferedReader(new FileReader(nom_fitxer)); //obrir fitxer de text per llegir les dades de les màquines

        try {

            String linia = inputFile.readLine();    //llegir la primera línia del fitxer

            while (linia != null) { //si la línia no és null, es tracta la línia i es llegeix la següent
            try {
                tractarLinia(linia, llista);
            } catch (IllegalArgumentException e) {
                throw new MaquinaNoValidException(
                        "Dades incorrectes: " + e.getMessage());
            }
                linia = inputFile.readLine();
            }

        } finally {
            inputFile.close();  //tancar fitxer de text
        }

        return llista;
    }


    /**
     * Separa les dades de la línia i crea la màquina
     * corresponent segons el seu tipus.
     *
     * @param linia línia llegida del fitxer
     * @param llista llista on es vol afegir la màquina
     * @throws MaquinaNoValidException Si les dades o el format no són vàlids.
     */
    private static void tractarLinia(String linia, LlistaMaquines llista)
            throws MaquinaNoValidException {

        String[] trossos = linia.split(";", -1);    //separar les dades de la línia segons el caràcter ';'

        if (trossos.length < 4) {   //si hi ha menys de 4 camps, les dades no són vàlides
            throw new MaquinaNoValidException("Format incorrecte.");
        }

        String tipus = trossos[0];  //guardem tipus
        int codi = Integer.parseInt(trossos[1]);    //guardem codi
        String model = trossos[2];  //guardem model
        int laboratori = Integer.parseInt(trossos[3]);  //guardem lab


        if (tipus.equals("FILAMENT") && trossos.length == 8) {  //si es MaquinaFilament

            double amplada = Double.parseDouble(trossos[4]);
            double alcada = Double.parseDouble(trossos[5]);
            double profunditat = Double.parseDouble(trossos[6]);
            double diametre = Double.parseDouble(trossos[7]);

            MaquinaFilament nova = new MaquinaFilament(codi, model, //creem la instancia
                    laboratori, amplada, alcada, profunditat, diametre);

            llista.afegirMaquinaFilament(nova); //l'afegim a la llista de màquines

        } else if (tipus.equals("RESINA") && trossos.length == 6) { //si es MaquinaResina

            double capacitat = Integer.parseInt(trossos[4]);
            int resolucio = Integer.parseInt(trossos[5]);

            MaquinaResina nova = new MaquinaResina(codi, model,
                    laboratori, capacitat, resolucio);

            llista.afegirMaquinaResina(nova);

        } else if (tipus.equals("LASER") && trossos.length == 7) {  //si es MaquinaLaser

            double potencia = Double.parseDouble(trossos[4]);
            double amplada = Double.parseDouble(trossos[5]);
            double profunditat = Double.parseDouble(trossos[6]);

            MaquinaLaser nova = new MaquinaLaser(codi, model,
                    laboratori, potencia, amplada, profunditat);

            llista.afegirMaquinaLaser(nova);

        } else {
            throw new MaquinaNoValidException(
                    "Tipus de màquina o format incorrecte.");
        }
    }


    /**
     * Guarda les dades de les màquines en un fitxer de text.
     *
     * @param llista llista de màquines que es vol guardar
     * @throws MaquinaNoValidException Si les dades o el format no són vàlids.
     * @throws IOException Si es produeix un error de lectura del fitxer.
     */
    public static void guardarMaquines(LlistaMaquines llista)
            throws IOException, MaquinaNoValidException {

        BufferedWriter outputFile;  //obrir fitxer de text per escriure les dades de les màquines

        if (llista == null) {
            throw new MaquinaNoValidException("La llista no existeix.");
        }

        outputFile = new BufferedWriter(new FileWriter(nom_fitxer));

        try {

            for (int i = 0; i < llista.getNumElem(); i++) {

                Maquina maquina = llista.getMaquina(i);

                outputFile.write(prepararLinia(maquina));   //escriure les dades de la màquina en una línia del fitxer
                outputFile.newLine();   //salt del cursor a la línia següent
            }

        } finally {
            outputFile.close();
        }
    }


    /**
     * Transforma les dades d'una màquina en una cadena
     * de text amb els atributs separats per ';'.
     *
     * @param maquina màquina que es vol guardar
     * @return dades de la màquina en format de text
     * @throws MaquinaNoValidException Si el tipus de màquina és desconegut.
     */
    private static String prepararLinia(Maquina maquina)
            throws MaquinaNoValidException {

        String linia;
        String dadesComunes = maquina.getCodi() + ";"
                + maquina.getModel() + ";"
                + maquina.getLaboratori();


        if (maquina instanceof MaquinaFilament) {

            MaquinaFilament m = (MaquinaFilament) maquina;

            linia = "FILAMENT;" + dadesComunes + ";"
                    + m.getAmplada() + ";"
                    + m.getAlcada() + ";"
                    + m.getProfunditat() + ";"
                    + m.getDiametre();

        } else if (maquina instanceof MaquinaResina) {

            MaquinaResina m = (MaquinaResina) maquina;

            linia = "RESINA;" + dadesComunes + ";"
                    +  m.getCapacitat() + ";"
                    +  m.getResolucio();

        } else if (maquina instanceof MaquinaLaser) {

            MaquinaLaser m = (MaquinaLaser) maquina;

            linia = "LASER;" + dadesComunes + ";"
                    + m.getPotencia() + ";"
                    + m.getAmplada() + ";"
                    + m.getProfunditat();

        } else {
            throw new MaquinaNoValidException(
                    "Tipus de màquina desconegut.");
        }

        return linia;
    }
}