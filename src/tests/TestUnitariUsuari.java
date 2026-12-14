package tests;

import dades.Usuari;
import dades.Estudiant;
import dades.Investigador;
import dades.Empresa;
import excepcions.UsuariNoValidException;
import llistes.LlistaUsuaris;
import fitxers.FitxersUsuaris;
import java.io.IOException;
import java.io.FileNotFoundException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Joc de proves unitàries de les classes d'usuaris,
 * LlistaUsuaris i FitxerUsuaris.
 */
public class TestUnitariUsuari {

    private static int provesPassades = 0;
    private static int provesFallades = 0;

    public static void main(String[] args) {

        System.out.println("TEST UNITARI: USUARI I LLISTAUSUARIS");

        try {

            // BLOC 1: Validacions dels constructors

            System.out.println("\n BLOC 1: Validacions dels constructors");

            comprovarExcepcioUsuari("Àlies nul", () -> {
                new Estudiant(null, "Maria", "est@urv.cat", "GEI", 2024);
            });

            comprovarExcepcioUsuari("Nom nul", () -> {
                new Estudiant("est_test", null, "est@urv.cat", "GEI", 2024);
            });

            comprovarExcepcioUsuari("Correu nul", () -> {
                new Estudiant("est_test", "Maria", null, "GEI", 2024);
            });

            comprovarExcepcioUsuari("Ensenyament nul", () -> {
                new Estudiant("est_test", "Maria", "est@urv.cat", null, 2024);
            });

            comprovarExcepcioUsuari("Any d'inici igual a zero", () -> {
                new Estudiant("est_test", "Maria", "est@urv.cat", "GEI", 0);
            });

            comprovarExcepcioUsuari("Any d'inici negatiu", () -> {
                new Estudiant("est_test", "Maria", "est@urv.cat", "GEI", -1);
            });

            comprovarExcepcioUsuari("Departament nul", () -> {
                new Investigador("inv_test", "Pere", "inv@urv.cat", null, "PRJ-01");
            });

            comprovarExcepcioUsuari("Codi de projecte nul", () -> {
                new Investigador("inv_test", "Pere", "inv@urv.cat", "DEIM", null);
            });

            comprovarExcepcioUsuari("CIF nul", () -> {
                new Empresa("emp_test", "Empresa Prova", "emp@empresa.cat", null, "Anna");
            });

            comprovarExcepcioUsuari("Persona de contacte nul·la", () -> {
                new Empresa("emp_test", "Empresa Prova", "emp@empresa.cat", "B12345678", null);
            });


            // BLOC 2: Getters dels usuaris

            System.out.println("\n BLOC 2: Getters dels usuaris");

            Estudiant est = new Estudiant("est_test", "Maria",
                    "est@urv.cat", "GEI", 2024);

            Investigador inv = new Investigador("inv_test", "Pere",
                    "inv@urv.cat", "DEIM", "PRJ-01");

            Empresa emp = new Empresa("emp_test", "Empresa Prova",
                    "emp@empresa.cat", "B12345678", "Anna");

            verificar("Dades de l'estudiant",
                    est.getAlias().equals("est_test")
                    && est.getNom().equals("Maria")
                    && est.getCorreu().equals("est@urv.cat")
                    && est.getEnsenyament().equals("GEI")
                    && est.getAnyInici() == 2024);

            verificar("Dades de l'investigador",
                    inv.getAlias().equals("inv_test")
                    && inv.getNom().equals("Pere")
                    && inv.getCorreu().equals("inv@urv.cat")
                    && inv.getDepartament().equals("DEIM")
                    && inv.getCodiProjecte().equals("PRJ-01"));

            verificar("Dades de l'empresa",
                    emp.getAlias().equals("emp_test")
                    && emp.getNom().equals("Empresa Prova")
                    && emp.getCorreu().equals("emp@empresa.cat")
                    && emp.getCif().equals("B12345678")
                    && emp.getPersonaContacte().equals("Anna"));


            // BLOC 3: Càlcul d'imports i límits

            System.out.println("\n BLOC 3: Càlcul d'imports i límits");

            // Estudiant: 50% de descompte
            verificar("Import estudiant: 100 -> 50",
                    Math.abs(est.calcularImport(100) - 50) < 0.000001);

            // Investigador: sense descompte
            verificar("Import investigador: 100 -> 100",
                    Math.abs(inv.calcularImport(100) - 100) < 0.000001);

            // Empresa: 30% de recàrrec
            verificar("Import empresa: 100 -> 130",
                    Math.abs(emp.calcularImport(100) - 130) < 0.000001);

            // Cost igual a zero
            verificar("Cost zero en els tres tipus",
                    est.calcularImport(0) == 0
                    && inv.calcularImport(0) == 0
                    && emp.calcularImport(0) == 0);

            // Càlcul d'imports amb decimals
            verificar("Imports amb decimals",
                    Math.abs(est.calcularImport(12.50) - 6.25) < 0.000001
                    && Math.abs(inv.calcularImport(12.50) - 12.50) < 0.000001
                    && Math.abs(emp.calcularImport(12.50) - 16.25) < 0.000001);

            // Límits de treballs pendents
            verificar("Estudiant: màxim 2 treballs",
                    est.getMaxTreballsPendents() == 2);

            verificar("Investigador: màxim 5 treballs",
                    inv.getMaxTreballsPendents() == 5);

            verificar("Empresa: màxim 3 treballs",
                    emp.getMaxTreballsPendents() == 3);


            // BLOC 4: Còpies dels usuaris

            System.out.println("\n BLOC 4: Còpies dels usuaris");

            Estudiant copiaEst = est.copia();
            Investigador copiaInv = inv.copia();
            Empresa copiaEmp = emp.copia();

            verificar("Còpia de l'estudiant",
                    copiaEst != est
                    && mateixesDades(est, copiaEst));

            verificar("Còpia de l'investigador",
                    copiaInv != inv
                    && mateixesDades(inv, copiaInv));

            verificar("Còpia de l'empresa",
                    copiaEmp != emp
                    && mateixesDades(emp, copiaEmp));


            // BLOC 5: Inserció i excepcions

            System.out.println("\n BLOC 5: Inserció ordenada i excepcions");

            LlistaUsuaris llista = new LlistaUsuaris(2);

            verificar("Llista inicialment buida",
                    llista.getNumElem() == 0);

            // Inserim els usuaris desordenats
            llista.afegirUsuari(est);
            llista.afegirUsuari(inv);
            llista.afegirUsuari(emp);

            // Comprovem que la llista s'amplia automàticament
            verificar("Llista de mida 2 admet 3 usuaris",
                    llista.getNumElem() == 3);

            // Comprovem l'ordre alfabètic dels àlies
            verificar("Ordre per àlies",
                    llista.getUsuari(0).getAlias().equals("emp_test")
                    && llista.getUsuari(1).getAlias().equals("est_test")
                    && llista.getUsuari(2).getAlias().equals("inv_test"));

            comprovarExcepcioUsuari("Usuari nul", () -> {
                llista.afegirUsuari(null);
            });

            comprovarExcepcioUsuari("Índex negatiu", () -> {
                llista.getUsuari(-1);
            });

            comprovarExcepcioUsuari("Índex fora de rang", () -> {
                llista.getUsuari(3);
            });

            // Llista independent per comprovar els duplicats


            LlistaUsuaris duplicats = new LlistaUsuaris();

            duplicats.afegirUsuari(est);

            comprovarExcepcioUsuari("Àlies duplicat", () -> {
                duplicats.afegirUsuari(est.copia());
            });

            comprovarExcepcioUsuari("Àlies duplicat amb majúscules", () -> {
                duplicats.afegirUsuari(new Estudiant("EST_TEST", "Maria",
                        "est@urv.cat", "GEI", 2024));
            });

            verificar("La llista de duplicats conserva un sol usuari",
                    duplicats.getNumElem() == 1);


            // BLOC 6: Consultes per àlies i tipus

            System.out.println("\n BLOC 6: Consultes per àlies i tipus");

            verificar("Consultar estudiant",
                    llista.mostrarUsuari("est_test").contains("Maria"));

            verificar("Consultar amb majúscules",
                    llista.mostrarUsuari("EST_TEST").contains("Maria"));

            comprovarExcepcioUsuari("Usuari inexistent", () -> {
                llista.mostrarUsuari("inexistent");
            });

            // Mostrar tots els usuaris
            String tots = llista.mostrarDadesUsuaris(0);

            verificar("Mostrar tots els usuaris",
                    tots.contains("est_test")
                    && tots.contains("inv_test")
                    && tots.contains("emp_test"));

            // Mostrar només estudiants
            String estudiants = llista.mostrarDadesUsuaris(1);

            verificar("Mostrar només estudiants",
                    estudiants.contains("est_test")
                    && !estudiants.contains("inv_test")
                    && !estudiants.contains("emp_test"));

            // Mostrar només investigadors
            String investigadors = llista.mostrarDadesUsuaris(2);

            verificar("Mostrar només investigadors",
                    investigadors.contains("inv_test")
                    && !investigadors.contains("est_test")
                    && !investigadors.contains("emp_test"));

            // Mostrar només empreses
            String empreses = llista.mostrarDadesUsuaris(3);

            verificar("Mostrar només empreses",
                    empreses.contains("emp_test")
                    && !empreses.contains("est_test")
                    && !empreses.contains("inv_test"));


            // BLOC 7: Fitxer de text d'usuaris

            System.out.println("\n BLOC 7: Fitxer de text d'usuaris");

            provarFitxer(llista);

        } catch (Exception e) {

            System.err.println("[ERROR INESPERAT] " + e.getMessage());
            e.printStackTrace();
            provesFallades++;
        }

        System.out.println("\n RESUM TEST: " + provesPassades
                + " PASSADES | " + provesFallades + " FALLADES");
    }


    // MÈTODES AUXILIARS

    /**
     * Comprova si una condició és certa i actualitza
     * el nombre de proves passades o fallades.
     *
     * @param descripcio descripció de la prova
     * @param condicio resultat de la comprovació
     */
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
    private interface AccioUsuari {

        void executar() throws UsuariNoValidException;
    }


    /**
     * Comprova que una acció provoca UsuariNoValidException.
     *
     * @param descripcio descripció de la prova
     * @param accio acció que es vol executar
     */
    private static void comprovarExcepcioUsuari(
            String descripcio, AccioUsuari accio) {

        try {

            accio.executar();

            System.err.println("[FAIL] No ha saltat "
                    + "UsuariNoValidException en: " + descripcio);

            provesFallades++;

        } catch (UsuariNoValidException e) {

            System.out.println("[OK]   Excepció capturada ("
                    + descripcio + ") -> " + e.getMessage());

            provesPassades++;

        } catch (Exception e) {

            System.err.println("[FAIL] Excepció incorrecta ("
                    + e.getClass().getSimpleName()
                    + ") en: " + descripcio);

            provesFallades++;
        }
    }


    /**
     * Compara les dades comunes i específiques de dos usuaris.
     *
     * @param a primer usuari
     * @param b segon usuari
     * @return true si tenen les mateixes dades
     */
    private static boolean mateixesDades(Usuari a, Usuari b) {

        boolean iguals = a.getClass() == b.getClass()
                && a.getAlias().equals(b.getAlias())
                && a.getNom().equals(b.getNom())
                && a.getCorreu().equals(b.getCorreu());

        if (iguals && a instanceof Estudiant) {

            Estudiant e1 = (Estudiant) a;
            Estudiant e2 = (Estudiant) b;

            iguals = e1.getEnsenyament().equals(e2.getEnsenyament())
                    && e1.getAnyInici() == e2.getAnyInici();

        } else if (iguals && a instanceof Investigador) {

            Investigador i1 = (Investigador) a;
            Investigador i2 = (Investigador) b;

            iguals = i1.getDepartament().equals(i2.getDepartament())
                    && i1.getCodiProjecte().equals(i2.getCodiProjecte());

        } else if (iguals && a instanceof Empresa) {

            Empresa e1 = (Empresa) a;
            Empresa e2 = (Empresa) b;

            iguals = e1.getCif().equals(e2.getCif())
                    && e1.getPersonaContacte().equals(e2.getPersonaContacte());
        }

        return iguals;
    }


    /**
     * Comprova la lectura i escriptura del fitxer de text
     * d'usuaris utilitzant un fitxer temporal.
     *
     * @param llista llista d'usuaris de prova
     * @throws IOException si es produeix un error de fitxer
     * @throws UsuariNoValidException si les dades no són vàlides
     */
    private static void provarFitxer(LlistaUsuaris llista)
            throws IOException, UsuariNoValidException {

        Path fitxer = Files.createTempFile("usuaris_test_", ".txt");

        String ruta = fitxer.toString();

        try {

            // Escriptura i lectura dels usuaris

            FitxersUsuaris.guardarFitxerText(ruta, llista);

            LlistaUsuaris recuperada =
                    FitxersUsuaris.carregarFitxerText(ruta);

            verificar("Lectura conserva el nombre d'usuaris",
                    recuperada.getNumElem() == llista.getNumElem());

            // Comprovació de les dades recuperades

            boolean iguals =
                    recuperada.getNumElem() == llista.getNumElem();

            int i = 0;

            while (iguals && i < llista.getNumElem()) {

                iguals = mateixesDades(
                        llista.getUsuari(i),
                        recuperada.getUsuari(i));

                i++;
            }

            verificar("Lectura conserva ordre, tipus i atributs",
                    iguals);

            // Fitxer amb dues línies incorrectes i una correcta

            Files.writeString(fitxer,
                    "DESCONEGUT;x;Nom;x@urv.cat;GEI;2024\n"
                    + "ESTUDIANT;y;Nom;y@urv.cat;GEI;abc\n"
                    + "ESTUDIANT;z;Nom;z@urv.cat;GEI;2024\n");

            LlistaUsuaris parcial =
                    FitxersUsuaris.carregarFitxerText(ruta);

            verificar("Ignora línies incorrectes i recupera la vàlida",
                    parcial.getNumElem() == 1
                    && parcial.getUsuari(0).getAlias().equals("z"));

        } finally {

            // Eliminem el fitxer temporal

            Files.deleteIfExists(fitxer);
        }

        // Comprovem la lectura d'un fitxer inexistent

        try {

            FitxersUsuaris.carregarFitxerText(ruta);

            verificar("Fitxer inexistent", false);

        } catch (FileNotFoundException e) {

            verificar("Fitxer inexistent: excepció capturada", true);
        }
    }
}