package tests;

import dades.*;
import excepcions.*;
import fitxers.*;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import llistes.LlistaMaquines;

/**
 * Joc de proves unitàries per validar el funcionament de les classes Maquina
 * (MaquinaFilament, MaquinaResina i MaquinaLaser) i LlistaMaquines, incloent
 * càlcul de costos, límits, ordenació, control d'excepcions i fitxer de text.
 */
public class TestUnitariMaquina {

    private static int provesPassades = 0;
    private static int provesFallades = 0;

    public static void main(String[] args) {

        System.out.println("TEST UNITARI: MAQUINA I LLISTAMAQUINES");

        try {

            // BLOC 1: Validacions del constructor de les maquines
            /* Comprova els paràmetres 0 i negatius */
            System.out.println(" BLOC 1: Validacions i Excepcions als Constructors de Maquina");

            comprovarExcepcioIllegal("Filament amb amplada 0", () -> {
                new MaquinaFilament(1, "MaquinaTest Filament", 1, 0, 210, 220, 1.75);
            });
            comprovarExcepcioIllegal("Resina amb capacitat del tanc 0", () -> {
                new MaquinaResina(2, "MaquinaTest Resina", 1, 0, 25);
            });
            comprovarExcepcioIllegal("Làser amb potència negativa", () -> {
                new MaquinaLaser(3, "MaquinaTest Laser", 1, -60, 600, 300);
            });
            comprovarExcepcioIllegal("Màquina amb codi negatiu", () -> {
                new MaquinaFilament(-1, "MaquinaTest Filament", 1, 250, 210, 220, 1.75);
            });

            // Getters de les maquines base
            /*Compara els valors de la instància amb aquells retornats pels getters */
            MaquinaFilament mf = new MaquinaFilament(101, "MaquinaTest Filament Base", 1, 250, 210, 220, 1.75);
            MaquinaResina mr = new MaquinaResina(201, "MaquinaTest Resina Base", 2, 500, 25); //capacitat del tanc 500 ml
            MaquinaLaser ml = new MaquinaLaser(301, "MaquinaTest Laser Base", 3, 60, 600, 300);
            
            verificar("Filament guarda correctament codi, model i laboratori",
                    mf.getCodi() == 101 && mf.getModel().equals("MaquinaTest Filament Base") && mf.getLaboratori() == 1);
            verificar("Resina guarda correctament capacitat i resolució",
                    mr.getCapacitat() == 500 && mr.getResolucio() == 25);
            verificar("Làser guarda correctament potència i àrea de treball",
                    ml.getPotencia() == 60 && ml.getAmplada() == 600 && ml.getProfunditat() == 300);

            // Càlcul de costos i límits de cada maquina
            /*Calcula els costos i els compara amb el resultat esperat. Comprova que el càlcul es faci de manera correcta 
            Si hi ha excepcions, comprova que es llencin correctament */
            System.out.println("\n BLOC 2: Càlcul de Costos i Límits d'Hores/Material");

            // Càlculs estàndard amb precisií de 0.01 per evitar problemes de precisió amb doubles
            verificar("Cost filament (10h i 100g -> 20.0€)", Math.abs(mf.calcularCostMaquina(10.0, 100) - 20.0) < 0.01);

            verificar("Cost resina (4h i 100ml -> 25.0€)", Math.abs(mr.calcularCostMaquina(4.0, 100) - 25.0) < 0.01);

            verificar("Cost làser (2h -> 30.0€, sense cobrar material)", Math.abs(ml.calcularCostMaquina(2.0, 500) - 30.0) < 0.01);

            // Durada superior al màxim de cada tipus de màquina
            comprovarExcepcioIllegal("Durada > 24h en filament", () -> {
                mf.calcularCostMaquina(25.0, 50);
            });
            comprovarExcepcioIllegal("Durada > 12h en resina", () -> {
                mr.calcularCostMaquina(13.0, 100);
            });
            comprovarExcepcioIllegal("Durada > 2h en talladora làser", () -> {
                ml.calcularCostMaquina(2.5, 1000);
            });

            // Quantitat de resina superior a la capacitat del tanc en maquinaResina (500 ml)
            comprovarExcepcioIllegal("Quantitat resina > capacitat del tanc (600 ml > 500 ml)", () -> {
                mr.calcularCostMaquina(4.0, 600);
            });

            // Valors límit i no positius d'hores i material (el límit exacte sí és vàlid)
            verificar("Cost filament al límit de durada (24h exactes i 10g -> 36.5€)", Math.abs(mf.calcularCostMaquina(24.0, 10) - 36.5) < 0.01);
            comprovarExcepcioIllegal("Filament amb 0 hores", () -> {
                mf.calcularCostMaquina(0, 100);
            });
            comprovarExcepcioIllegal("Filament amb hores negatives", () -> {
                mf.calcularCostMaquina(-1.0, 100);
            });
            comprovarExcepcioIllegal("Filament amb 0 grams de material", () -> {
                mf.calcularCostMaquina(10.0, 0);
            });
            comprovarExcepcioIllegal("Filament amb material negatiu", () -> {
                mf.calcularCostMaquina(10.0, -5);
            });

            verificar("Cost resina amb el tanc just ple (1h i 500ml -> 77.5€)", Math.abs(mr.calcularCostMaquina(1.0, 500) - 77.5) < 0.01);
            comprovarExcepcioIllegal("Resina amb 0 hores", () -> {
                mr.calcularCostMaquina(0, 100);
            });
            comprovarExcepcioIllegal("Resina amb 0 ml de material", () -> {
                mr.calcularCostMaquina(4.0, 0);
            });
            comprovarExcepcioIllegal("Resina amb material negatiu", () -> {
                mr.calcularCostMaquina(4.0, -5);
            });

            comprovarExcepcioIllegal("Làser amb 0 hores", () -> {
                ml.calcularCostMaquina(0, 0);
            });
            comprovarExcepcioIllegal("Làser amb hores negatives", () -> {
                ml.calcularCostMaquina(-1.0, 0);
            });
            verificar("Cost làser amb 0 de material és vàlid (1h -> 15.0€)", Math.abs(ml.calcularCostMaquina(1.0, 0) - 15.0) < 0.01);

            // creaCopiaMaquina, mirem que la modificacio no afecti l'original
            MaquinaFilament copia = mf.creaCopiaMaquina();
            copia.setModel("MaquinaTest Copia");
            verificar("La còpia té les mateixes dades però és un objecte diferent",
                    copia != mf && copia.getCodi() == mf.getCodi() && copia.getAmplada() == mf.getAmplada());
            verificar("Modificar la còpia no canvia la màquina original", mf.getModel().equals("MaquinaTest Filament Base"));

            // Inserció ordenada i límits a LlistaMaquines
            System.out.println("\n BLOC 3: Inserció Ordenada i Excepcions a LlistaMaquines");

            LlistaMaquines llista = new LlistaMaquines();
            // Inserim desordenats per codi: 30 (làser), 10 (filament), 20 (resina)
            llista.afegirMaquinaLaser(new MaquinaLaser(30, "MaquinaTest Laser 30", 3, 40, 400, 400));
            llista.afegirMaquinaFilament(new MaquinaFilament(10, "MaquinaTest Filament 10", 1, 220, 250, 220, 1.75));
            llista.afegirMaquinaResina(new MaquinaResina(20, "MaquinaTest Resina 20", 2, 600, 50));

            verificar("Total elements inserits = 3", llista.getNumElem() == 3);
            verificar("Ordre per codi: primer element és 10", llista.getMaquina(0).getCodi() == 10);
            verificar("Ordre per codi: segon element és 20", llista.getMaquina(1).getCodi() == 20);
            verificar("Ordre per codi: tercer element és 30", llista.getMaquina(2).getCodi() == 30);

            // Codi duplicat
            comprovarExcepcioMaquina("Rebuig de codi de màquina duplicat (10)", () -> {
                llista.afegirMaquinaFilament(new MaquinaFilament(10, "MaquinaTest Duplicada", 1, 100, 100, 100, 1.75));
            });
            comprovarExcepcioMaquina("Rebuig de codi duplicat en un altre tipus (resina amb codi 30)", () -> {
                llista.afegirMaquinaResina(new MaquinaResina(30, "MaquinaTest Duplicada", 1, 500, 25));
            });
            verificar("Després dels duplicats la llista continua tenint 3 elements", llista.getNumElem() == 3);

            // Màquina nul·la i índex fora de rang
            comprovarExcepcioMaquina("Rebuig d'una màquina nul·la", () -> {
                llista.afegirMaquinaLaser(null);
            });
            comprovarExcepcioMaquina("Índex fora de rang a getMaquina", () -> {
                llista.getMaquina(3);
            });

            // La llista s'amplia sola quan s'omple (mida inicial 2)
            LlistaMaquines petita = new LlistaMaquines(2);
            petita.afegirMaquinaLaser(new MaquinaLaser(3, "MaquinaTest 3", 1, 40, 400, 400));
            petita.afegirMaquinaLaser(new MaquinaLaser(1, "MaquinaTest 1", 1, 40, 400, 400));
            petita.afegirMaquinaLaser(new MaquinaLaser(2, "MaquinaTest 2", 1, 40, 400, 400));
            verificar("Llista de mida 2 s'amplia i guarda 3 elements ordenats",
                    petita.getNumElem() == 3 && petita.getMaquina(0).getCodi() == 1 && petita.getMaquina(2).getCodi() == 3);

            // Consultes
            System.out.println("\n BLOC 4: Consultes per Codi i per Tipus");

            verificar("mostrarMaquina(20) mostra les dades de la resina", llista.mostrarMaquina(20).contains("MaquinaTest Resina 20"));
            comprovarExcepcioMaquina("Consultar una màquina que no existeix (codi 99)", () -> {
                llista.mostrarMaquina(99);
            });

            String filaments = llista.mostrarDadesMaquines(1);
            verificar("Mostrar només filament no inclou resina ni làser",
                    filaments.contains("MaquinaTest Filament 10") && !filaments.contains("MaquinaTest Resina 20") && !filaments.contains("MaquinaTest Laser 30"));
            String resines = llista.mostrarDadesMaquines(2);
            verificar("Mostrar només resina no inclou filament ni làser",
                    resines.contains("MaquinaTest Resina 20") && !resines.contains("MaquinaTest Filament 10") && !resines.contains("MaquinaTest Laser 30"));
            String lasers = llista.mostrarDadesMaquines(3);
            verificar("Mostrar només làser no inclou filament ni resina",
                    lasers.contains("MaquinaTest Laser 30") && !lasers.contains("MaquinaTest Filament 10") && !lasers.contains("MaquinaTest Resina 20"));
            String totes = llista.mostrarDadesMaquines(0);
            verificar("Mostrar-les totes inclou els 3 tipus",
                    totes.contains("MaquinaTest Filament 10") && totes.contains("MaquinaTest Resina 20") && totes.contains("MaquinaTest Laser 30"));

            // Fitxer de text
            System.out.println("\n BLOC 5: Fitxer de Text (maquines.txt)");

            // FitxersMaquines sempre treballa amb src/data/maquines.txt; en fem una còpia i la restaurem al final
            String fitxer = "src/data/maquines.txt";
            String fitxerCopia = "src/data/maquines_copia_prova.txt";
            Files.copy(new File(fitxer).toPath(), new File(fitxerCopia).toPath(), StandardCopyOption.REPLACE_EXISTING);

            try {
                FitxersMaquines.guardarMaquines(llista);
                LlistaMaquines llistaRecuperada = FitxersMaquines.llegirMaquines();

                verificar("Lectura recupera el mateix nombre de màquines (" + llista.getNumElem() + ")",
                        llistaRecuperada.getNumElem() == llista.getNumElem());
                verificar("Lectura conserva l'ordre i el tipus (10 filament, 20 resina, 30 làser)",
                        llistaRecuperada.getMaquina(0) instanceof MaquinaFilament
                                && llistaRecuperada.getMaquina(1) instanceof MaquinaResina
                                && llistaRecuperada.getMaquina(2) instanceof MaquinaLaser);
                verificar("Lectura conserva les dades de la resina (tanc 600 ml)",
                        ((MaquinaResina) llistaRecuperada.getMaquina(1)).getCapacitat() == 600);

                // Línia amb dades incorrectes
                PrintWriter escriptor = new PrintWriter(fitxer);
                escriptor.println("PLASMA;1;MaquinaTest Error;1;100;100");
                escriptor.close();
                comprovarExcepcioMaquina("Fitxer amb un tipus de màquina desconegut", () -> {
                    FitxersMaquines.llegirMaquines();
                });
            } finally {
                Files.move(new File(fitxerCopia).toPath(), new File(fitxer).toPath(), StandardCopyOption.REPLACE_EXISTING);
            }

        } catch (IOException | MaquinaNoValidException e) {
            System.err.println("[ERROR DE FITXER] " + e.getMessage());
            provesFallades++;
        } catch (Exception e) {
            System.err.println("[ERROR INESPERAT] " + e.getMessage());
            e.printStackTrace();
            provesFallades++;
        }

        System.out.println("   RESUM TEST: " + provesPassades + " PASSADES | " + provesFallades + " FALLADES");
    }

    // Mètodes auxiliars

    private static void verificar(String descripcio, boolean condicio) {
        if (condicio) {
            System.out.println("[OK]   " + descripcio);
            provesPassades++;
        } else {
            System.err.println("[FAIL] " + descripcio);
            provesFallades++;
        }
    }

    @FunctionalInterface
    private interface AccioNoValida {
        void executar();
    }

    @FunctionalInterface
    private interface AccioMaquina {
        void executar() throws MaquinaNoValidException, IOException;
    }

    private static void comprovarExcepcioIllegal(String descripcio, AccioNoValida accio) {
        try {
            accio.executar();
            System.err.println("[FAIL] No ha saltat IllegalArgumentException en: " + descripcio);
            provesFallades++;
        } catch (IllegalArgumentException e) {
            System.out.println("[OK]   Excepció capturada (" + descripcio + ") -> " + e.getMessage().trim());
            provesPassades++;
        } catch (Exception e) {
            System.err.println("[FAIL] Excepció incorrecta (" + e.getClass().getSimpleName() + ") en: " + descripcio);
            provesFallades++;
        }
    }

    private static void comprovarExcepcioMaquina(String descripcio, AccioMaquina accio) {
        try {
            accio.executar();
            System.err.println("[FAIL] No ha saltat MaquinaNoValidException en: " + descripcio);
            provesFallades++;
        } catch (MaquinaNoValidException e) {
            System.out.println("[OK]   Excepció capturada (" + descripcio + ") -> " + e.getMessage().trim());
            provesPassades++;
        } catch (Exception e) {
            System.err.println("[FAIL] Excepció incorrecta (" + e.getClass().getSimpleName() + ") en: " + descripcio);
            provesFallades++;
        }
    }
}