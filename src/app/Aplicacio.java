package app;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.Scanner;

import dades.*;
import excepcions.*;
import extras.Data;
import fitxers.*;
import llistes.*;

public class Aplicacio {

    static Scanner teclat = new Scanner(System.in,
        System.console() != null ? System.console().charset() : Charset.defaultCharset());

    private static LlistaMaquines llistaMaq;
    private static LlistaUsuaris llistaUsu;
    private static LlistaTreballs llistaTreb;
    private static Data ara;

    public static void main(String[] args) throws Exception {

        int opcio = 0;

        ara = new Data(1, 1, 2026, 0, 0);

        //carreguem llistes, comprovant input/output exception 
        try {
            llistaMaq = FitxersMaquines.llegirMaquines();   //maquina
        } catch (IOException | MaquinaNoValidException | NumberFormatException e) {
            System.out.println("No s'han pogut carregar les màquines: " + e.getMessage());
            llistaMaq = new LlistaMaquines();
        }
        try {
            llistaUsu = FitxersUsuaris.carregarFitxerText("src/data/usuaris.txt");    //usuaris
        } catch (IOException e) {
            System.out.println("No s'han pogut carregar els usuaris: " + e.getMessage());
            llistaUsu = new LlistaUsuaris();
        }
        File fitxerTreballs = new File("src/data/treballs.ser");
        if (fitxerTreballs.exists() && fitxerTreballs.length() > 0) {
            try {
                llistaTreb = FitxersTreballs.llegirTreballs();  //treballs
            } catch (IOException | FitxerTreballsException e) {
                System.out.println("No s'han pogut carregar els treballs: " + e.getMessage());
                llistaTreb = new LlistaTreballs();
            }
        } else {
            llistaTreb = new LlistaTreballs();
        }

        do {
            mostrarMenu();
            try {
                opcio = Integer.parseInt(teclat.nextLine().trim());
            } catch (NumberFormatException e) { //si rebem un string o valor no numèric
                opcio = 0; //posem per defecte
            }

            switch (opcio) {
                case 1:
                    indicarDataHora(teclat);
                    break;

                case 2:
                    mostrarDadesLlistes(teclat);
                    break;

                case 3:
                    afegirImpressoraFilament(teclat);
                    break;

                case 4:
                    afegirImpressoraResina(teclat);
                    break;

                case 5:
                    afegirTalladoraLaser(teclat);
                    break;

                case 6:
                    mostrarDetallMaquina(teclat);
                    break;

                case 7:
                    mostrarDetallUsuari(teclat);
                    break;

                case 8:
                    enviarTreball(teclat);
                    break;

                case 9:
                    cancelarTreball(teclat);
                    break;

                case 10:
                    iniciarSeguentTreball(teclat);
                    break;

                case 11:
                    finalitzarTreballEnCurs(teclat);
                    break;

                case 12:
                    mostrarTreballsPendentsTaller();
                    break;

                case 13:
                    calcularFacturaMensual(teclat);
                    break;

                case 14:
                    mostrarRecaptacio(teclat);
                    break;

                case 15:
                    mostrarHoresUsMaquines(teclat);
                    break;

                case 16:
                    calcularUsuariMesHores(teclat);
                    break;

                case 17:
                    System.out.println("Sortint de l'aplicació...");
                    System.out.print("Vols desar la informació als fitxers? (s/n): ");
                    if (teclat.nextLine().trim().equalsIgnoreCase("s")) {
                        try {
                            FitxersMaquines.guardarMaquines(llistaMaq);
                            FitxersUsuaris.guardarFitxerText("src/data/usuaris.txt", llistaUsu);
                            FitxersTreballs.guardarTreballs(llistaTreb);
                            System.out.println("Dades desades correctament.");
                        } catch (IOException | MaquinaNoValidException | FitxerTreballsException e) {
                            System.out.println("Error en desar les dades: " + e.getMessage());
                        }
                    }
                    break;

                default:
                    System.out.println("Només s'accepten números entre l'1 i el 17\n"); //si es qualsevol valor fora de rang, indiquem
            }
        } while (opcio != 17);

        teclat.close(); //tanquem teclat
    }

    /**
     * Metode que imprimeix un menu amb les possibles opcions de l'aplicacio
     */
    private static void mostrarMenu() {
        System.out.println("\n========== MENÚ ==========");
        System.out.println("1. Indicar data d'avui i hora");
        System.out.println("2. Mostrar les dades de les llistes");
        System.out.println("3. Afegir una nova impressora 3D de filament");
        System.out.println("4. Afegir una nova impressora 3D de resina");
        System.out.println("5. Afegir una nova talladora làser");
        System.out.println("6. Mostrar el detall d'una màquina");
        System.out.println("7. Mostrar el detall d'un usuari");
        System.out.println("8. Enviar un treball a una màquina");
        System.out.println("9. Cancel·lar un treball pendent");
        System.out.println("10. Iniciar el següent treball d'una màquina");
        System.out.println("11. Finalitzar el treball en curs d'una màquina");
        System.out.println("12. Mostrar els treballs pendents del taller");
        System.out.println("13. Calcular la factura mensual d'un usuari");
        System.out.println("14. Mostrar la recaptació del taller entre dues dates");
        System.out.println("15. Mostrar les hores d'ús de cada màquina entre dues dates");
        System.out.println("16. Calcular l'usuari d'un tipus que ha fet servir més hores de màquina");
        System.out.println("17. Sortir");
        System.out.print("Tria una opció: ");
    }

    //OPCIO 1
    /**
     * Metode que indica la data actual i l'hora
     * @param t variable scanner
     */
    private static void indicarDataHora(Scanner t) {

        System.out.println("Data i hora actuals:" + ara);   
        System.out.print("Nova data i hora (dd/mm/aaaa hh:mm): ");

        try {

            String[] p = t.nextLine().trim().split("[ /:]+");   //legim per teclat
            ara = new Data(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3]), Integer.parseInt(p[4]));
            System.out.println("Ara som a:" + ara);

        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            System.out.println("Format incorrecte. Usa dd/mm/aaaa\n)");

        } catch (ValorInexistent e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    //OPCIO 2
    /**
     * Imprimeix les dades de les llistes, demanant quin tipus de dades en els casos necessaris
     * @param t variable scanner
     */
    private static void mostrarDadesLlistes(Scanner t) {
        System.out.println("Quina llista vols veure?\n1. Maquines\n2. Usuaris\n3. Treballs");
        try {

            int op = Integer.parseInt(t.nextLine().trim());

            switch (op) {
                case 1: {
                    System.out.println("0. Totes\n1. Filament\n2. Resina\n3. Làser");   //tipus
                    int tipus = Integer.parseInt(t.nextLine().trim());  //llegim tipus
                    if (tipus < 0 || tipus > 3) {   //comprovacio de rang
                        System.out.println("No vàlida: nombre entre 0 i 3\n");  //imprimim directament (no cal excepcio especifica)
                    } else {
                        System.out.println(llistaMaq.mostrarDadesMaquines(tipus));  //print
                    }
                    break;
                }
                case 2: {
                    System.out.println("0. Tots\n1. Estudiants\n2. Investigadors\n3. Empreses");  
                    int tipus = Integer.parseInt(t.nextLine().trim());  
                    if (tipus < 0 || tipus > 3) {
                        System.out.println("No vàlida: nombre entre 0 i 3\n");
                    } else {
                        System.out.println(llistaUsu.mostrarDadesUsuaris(tipus));
                    }
                    break;
                }
                case 3: {
                    System.out.println("LLISTA DE TREBALLS, amb elements: " + llistaTreb.getNumElements());
                    for (int i = 0; i < llistaTreb.getNumElements(); i++) {
                        System.out.println(llistaTreb.getTreball(i));
                    }
                    break;
                }
                default:
                    System.out.println("No vàlida: nombre entre 1 i 3\n");
            }

        } catch (NumberFormatException e) { //no rebem string
            System.out.println("Cal introduir un nombre.");

        } catch (TreballNoValidException e) {   //exc treball valid
            System.out.println("Error: " + e.getMessage());
        }
    }

    //OPCIO 3
    /**
     * Afegeix una nova impressora 3d de filament, despres de demanar-los per teclat
     * @param t
     */
    private static void afegirImpressoraFilament(Scanner t) {
        try {

            System.out.print("Codi: "); //llegim tots els paràmetres per teclat
            int codi = Integer.parseInt(t.nextLine().trim());  
            System.out.print("Model: ");
            String model = t.nextLine().trim();
            System.out.print("Laboratori: ");
            int laboratori = Integer.parseInt(t.nextLine().trim());
            System.out.print("Amplada màxima (mm): ");
            double amplada = Double.parseDouble(t.nextLine().trim());
            System.out.print("Alçada màxima (mm): ");
            double alcada = Double.parseDouble(t.nextLine().trim());
            System.out.print("Profunditat màxima (mm): ");
            double profunditat = Double.parseDouble(t.nextLine().trim());
            System.out.print("Diàmetre del filament (mm): ");
            double diametre = Double.parseDouble(t.nextLine().trim());

            for (int i = 0; i < llistaMaq.getNumElem(); i++) {  
                if (llistaMaq.getMaquina(i).getCodi() == codi) {
                    throw new MaquinaNoValidException("Ja existeix una màquina amb el codi " + codi);   //codi igual?
                }
            }

            llistaMaq.afegirMaquinaFilament(
                new MaquinaFilament(codi, model, laboratori, amplada, alcada, profunditat, diametre));  //afegim la impressora
            System.out.println("Impressora de filament afegida.");

        } catch (NumberFormatException e) { //comprovem numero
            System.out.println("Error: cal introduir un valor numèric.");

        } catch (IllegalArgumentException | MaquinaNoValidException e) {    //argument no valid o parametres no valids
            System.out.println("Error: " + e.getMessage());
        }
    }

    //OPCIO 4
    /**
     * Afegir una nova impressora 3D de resina.
     * @param t
     */
    private static void afegirImpressoraResina(Scanner t) {
        try {

            System.out.print("Codi: "); //llegim tots els paràmetres per teclat
            int codi = Integer.parseInt(t.nextLine().trim());
            System.out.print("Model: ");
            String model = t.nextLine().trim();
            System.out.print("Laboratori: ");
            int laboratori = Integer.parseInt(t.nextLine().trim());
            System.out.print("Capacitat del tanc (ml): ");
            double capacitat = Double.parseDouble(t.nextLine().trim());
            System.out.print("Resolució (micres): ");
            int resolucio = Integer.parseInt(t.nextLine().trim());

            for (int i = 0; i < llistaMaq.getNumElem(); i++) {
                if (llistaMaq.getMaquina(i).getCodi() == codi) {    //codi igual?
                    throw new MaquinaNoValidException("Ja existeix una màquina amb el codi " + codi);
                }
            }

            llistaMaq.afegirMaquinaResina(new MaquinaResina(codi, model, laboratori, capacitat, resolucio));    //afegir la impressora
            System.out.println("Impressora de resina afegida.");

        } catch (NumberFormatException e) {
            System.out.println("Error: cal introduir un valor numèric.");

        } catch (IllegalArgumentException | MaquinaNoValidException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    //OPCIO 5
    /**
     * Afegir una nova talladora làser.
     * @param t
     */
    private static void afegirTalladoraLaser(Scanner t) {
        try {

            System.out.print("Codi: ");
            int codi = Integer.parseInt(t.nextLine().trim());
            System.out.print("Model: ");
            String model = t.nextLine().trim();
            System.out.print("Laboratori: ");
            int laboratori = Integer.parseInt(t.nextLine().trim());
            System.out.print("Potència (W): ");
            double potencia = Double.parseDouble(t.nextLine().trim());
            System.out.print("Amplada de l'àrea (mm): ");
            double amplada = Double.parseDouble(t.nextLine().trim());
            System.out.print("Profunditat de l'àrea (mm): ");
            double profunditat = Double.parseDouble(t.nextLine().trim());

            for (int i = 0; i < llistaMaq.getNumElem(); i++) {
                if (llistaMaq.getMaquina(i).getCodi() == codi) {
                    throw new MaquinaNoValidException("Ja existeix una màquina amb el codi " + codi);
                }
            }

            llistaMaq.afegirMaquinaLaser(new MaquinaLaser(codi, model, laboratori, potencia, amplada, profunditat));    //afegir la talladora
            System.out.println("Talladora làser afegida.");

        } catch (NumberFormatException e) {
            System.out.println("Error: cal introduir un valor numèric.");

        } catch (IllegalArgumentException | MaquinaNoValidException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    //OPCIO 6
    //Mostrar el detall d'una màquina a partir del seu codi: les seves dades, el treball en curs i els
    //treballs pendents per ordre, amb el temps d'espera estimat de cadascun (la suma de les hores
    //dels treballs que té al davant, incloent-hi el que està en curs).
    private static void mostrarDetallMaquina(Scanner t) {
        try {

            System.out.print("Codi de la màquina: ");
            int codi = Integer.parseInt(t.nextLine().trim());

            System.out.println(llistaMaq.mostrarMaquina(codi)); // si no existeix

            double espera = 0;
            Treball enCurs = llistaTreb.obtenirTreballEnCurs(codi);
            if (enCurs != null) {//si hi ha treb en curs
                System.out.println("\nTreball en curs:\n" + enCurs);
                espera = enCurs.getDuradaHores();
            } else {
                System.out.println("\nCap treball en curs.");
            }

            LlistaTreballs pendents = llistaTreb.obtenirPendentsMaquina(codi);
            if (pendents.getNumElements() == 0) {
                System.out.println("Cap treball pendent.");
            } else {
                System.out.println("Treballs pendents:");
                for (int i = 0; i < pendents.getNumElements(); i++) {
                    Treball p = pendents.getTreball(i);
                    System.out.println(p + "\nTemps d'espera estimat: " + espera + " h");
                    espera += p.getDuradaHores();
                }
            }

        } catch (NumberFormatException e) {
            System.out.println("Error: el codi ha de ser un nombre.");

        } catch (MaquinaNoValidException | TreballNoValidException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    //OPCIO 7
    /**
     * Mostra detall d'un usuaria. partir del seu àlies
     * @param t
     */
    private static void mostrarDetallUsuari(Scanner t) {
        try {

            System.out.print("Àlies de l'usuari: ");
            String alies = t.nextLine().trim();

            System.out.println(llistaUsu.mostrarUsuari(alies)); 

            LlistaTreballs pendents = llistaTreb.obtenirPendentsUsuari(alies);
            if (pendents.getNumElements() == 0) {
                System.out.println("No té cap treball pendent.");
            } else {
                System.out.println("Treballs pendents:");
                for (int i = 0; i < pendents.getNumElements(); i++) {
                    System.out.println(pendents.getTreball(i));
                }
            }

        } catch (UsuariNoValidException | TreballNoValidException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    //OPCIO 8
    /**
     * Enviar un treball a una maquina. Si l'usuari ja es troba a la llista, nomes s'indica el seu alies
     * Si no hi és, es demana la resta d'informació per afegir-lo
     *
     * @param t variable scanner
     */
    private static void enviarTreball(Scanner t) {
        try {
            // Busca o preparar un nou usuari (només s'afegeix a la llista si el treball és vàlid)
            System.out.print("Àlies de l'usuari: ");
            String alies = t.nextLine().trim();
            if (alies.isEmpty()) {
                throw new UsuariNoValidException("L'àlies de l'usuari no pot estar buit.");
            }

            Usuari usuari = buscarUsuari(alies);
            boolean usuariNou = false;

            if (usuari == null) {
                usuariNou = true;
                usuari = crearUsuari(t, alies);
            }

            // Busca la maquina
            System.out.print("Codi de la màquina: ");
            int codiMaq = Integer.parseInt(t.nextLine().trim());
            Maquina maquina = buscarMaquina(codiMaq);

            // demanar el material, la durada i la quantitat
            String material = demanarMaterial(t);

            System.out.print("Durada (hores): ");
            double hores = Double.parseDouble(t.nextLine().trim());

            double quantitat = 0;
            if (!material.equals(Treball.MATERIAL_CAP)) {
                System.out.print("Quantitat de material (g de filament o ml de resina): ");
                quantitat = Double.parseDouble(t.nextLine().trim());
            }

            // Generar un codi únic per al treball
            int n = llistaTreb.getNumElements() + 1;
            while (llistaTreb.cercarCodi("T" + n) != null) {
                n++;
            }
            String codiTreball = "T" + n;

            // Crear el treball (Treball valida material, durada màxima i capacitat del tanc de resina)
            Treball nou = new Treball(codiTreball, maquina, usuari, material, ara.copia(), hores, quantitat);

            // Calcular el temps d'espera abans d'inserir el nou treball a la cua
            double espera = llistaTreb.calcularTempsEsperaMaquina(codiMaq);

            // Afegir el treball a la llista (valida límit de treballs pendents) i l'usuari si és nou
            llistaTreb.afegirTreball(nou);
            if (usuariNou) {
                llistaUsu.afegirUsuari(usuari);
            }

            // Mostrar els resultats
            System.out.println("Treball enviat amb codi " + codiTreball);
            System.out.println("Temps d'espera estimat: " + espera + " h");
            System.out.printf("Import per a l'usuari: %.2f €%n", nou.calcularImportFinal());

        } catch (NumberFormatException e) {
            System.out.println("Error: cal introduir un valor numèric.");
        } catch (MaquinaNoValidException | TreballNoValidException
                | UsuariNoValidException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }



    /**
     * Cerca un usuari a partir del seu àlies.
     * @param alies àlies de l'usuari
     * @return usuari trobat o null si no existeix
     */
    private static Usuari buscarUsuari(String alies)
            throws UsuariNoValidException {

        Usuari usuari = null;
        int i = 0;

        while (i < llistaUsu.getNumElem() && usuari == null) {

            if (llistaUsu.getUsuari(i).getAlias().equalsIgnoreCase(alies)) {
                usuari = llistaUsu.getUsuari(i);
            }

            i++;
        }

        return usuari;
    }

    /**
     * Demana les dades necessàries per crear un usuari nou.
     * @param t variable Scanner
     * @param alies àlies del nou usuari
     * @return usuari creat
     */
    private static Usuari crearUsuari(Scanner t, String alies)
            throws UsuariNoValidException {

        Usuari usuari;

        System.out.println("Usuari nou. Cal introduir la resta de dades.");

        System.out.print("Nom: ");
        String nom = t.nextLine().trim();

        System.out.print("Correu electrònic: ");
        String correu = t.nextLine().trim();

        System.out.print("Tipus (1. Estudiant, 2. Investigador, 3. Empresa): ");
        int tipus = Integer.parseInt(t.nextLine().trim());

        if (tipus == 1) {

            System.out.print("Ensenyament: ");
            String ensenyament = t.nextLine().trim();

            System.out.print("Any d'inici dels estudis: ");
            int any = Integer.parseInt(t.nextLine().trim());

            usuari = new Estudiant(alies, nom, correu, ensenyament, any);

        } else if (tipus == 2) {

            System.out.print("Departament: ");
            String departament = t.nextLine().trim();

            System.out.print("Codi del projecte: ");
            String projecte = t.nextLine().trim();

            usuari = new Investigador(alies, nom, correu, departament, projecte);

        } else if (tipus == 3) {

            System.out.print("CIF: ");
            String cif = t.nextLine().trim();

            System.out.print("Persona de contacte: ");
            String contacte = t.nextLine().trim();

            usuari = new Empresa(alies, nom, correu, cif, contacte);

        } else {

            throw new UsuariNoValidException("Tipus d'usuari no vàlid.");
        }

        return usuari;
    }


    /**
     * Cerca una màquina a partir del seu codi.
     * @param codi codi de la màquina
     * @return màquina trobada
     */
    private static Maquina buscarMaquina(int codi)
            throws MaquinaNoValidException {

        Maquina maquina = null;
        int i = 0;

        while (i < llistaMaq.getNumElem() && maquina == null) {

            if (llistaMaq.getMaquina(i).getCodi() == codi) {
                maquina = llistaMaq.getMaquina(i);
            }

            i++;
        }

        if (maquina == null) {
            throw new MaquinaNoValidException(
                    "No hi ha cap màquina amb el codi " + codi);
        }

        return maquina;
    }
    /**
     * Demana el tipus de material del treball.
     * @param t variable Scanner
     * @return material seleccionat
     */
    private static String demanarMaterial(Scanner t)
            throws TreballNoValidException {

        String material;

        System.out.print("Material (1. Filament, 2. Resina, 3. Cap): ");
        int opMaterial = Integer.parseInt(t.nextLine().trim());

        if (opMaterial == 1) {

            material = Treball.MATERIAL_FILAMENT;

        } else if (opMaterial == 2) {

            material = Treball.MATERIAL_RESINA;

        } else if (opMaterial == 3) {

            material = Treball.MATERIAL_CAP;

        } else {

            throw new TreballNoValidException("Material no vàlid.");
        }

        return material;
        }

    //OPCIO 9
    /**
     * Mètode que elimina un treball de la llista de treballs pendents
     * @param t variable scanner
     */
    private static void cancelarTreball(Scanner t) {

        System.out.print("Codi del treball: ");
        String codi = t.nextLine().trim();

        try {
            llistaTreb.cancelarTreballPendent(codi);
            System.out.println("Treball cancel·lat.");

        } catch (OperacioTreballNoPermesaException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    //OPCIO 10
    /**
     * Metodes que posa en curs el primer treball de la llista de treballs pendents, en cas que no hi hagi cap treblla en curs
     * @param t
     */
    private static void iniciarSeguentTreball(Scanner t) {
        try {

            System.out.print("Codi de la màquina: ");
            int codi = Integer.parseInt(t.nextLine().trim());
            Treball iniciat = llistaTreb.iniciarSeguentTreballMaquina(codi);
            System.out.println("Iniciat el treball " + iniciat.getCodi());

        } catch (NumberFormatException e) {
            System.out.println("Error: el codi ha de ser un nombre.");

        } catch (OperacioTreballNoPermesaException e) {
            System.out.println("Error: " + e.getMessage());//en curs?
        }
    }

    //OPCIO 11
    /**
     * Mètode que finalitza el treball en curs d'una màquina
     * @param t
     */
    private static void finalitzarTreballEnCurs(Scanner t) {
        try {

            System.out.print("Codi de la màquina: ");
            int codi = Integer.parseInt(t.nextLine().trim());
            Treball acabat = llistaTreb.finalitzarTreballActualMaquina(codi, ara.copia());
            System.out.println("Finalitzat el treball " + acabat.getCodi() + " a" + ara);

        } catch (NumberFormatException e) {
            System.out.println("Error: el codi ha de ser un nombre.");

        } catch (OperacioTreballNoPermesaException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    //OPCIO 12
    /**
     * Mètode que Mostra els treballs pendents de tot el taller, agrupats per tipus de màquina
     */
    private static void mostrarTreballsPendentsTaller() {

        LlistaTreballs pendents = llistaTreb.obtenirTotsPendents();
        String[] noms = {"Impressores de filament", "Impressores de resina", "Talladores làser"};

        try {
            for (int tipus = 0; tipus < 3; tipus++) {

                System.out.println("\n--- " + noms[tipus] + " ---");
                boolean hiHaTreballs = false;

                for (int i = 0; i < pendents.getNumElements(); i++) {

                    Treball tr = pendents.getTreball(i);
                    Maquina m = tr.getMaquina();
                    boolean coincideix = (tipus == 0 && m instanceof MaquinaFilament)|| (tipus == 1 && m instanceof MaquinaResina)|| (tipus == 2 && m instanceof MaquinaLaser);
                    
                    if (coincideix) {
                        if (ara.esDataInferior(tr.getDataSolicitud())) {
                            System.out.println(tr + "\n   -> Pendent: data de sol·licitud posterior a la data actual");
                        } else {
                            System.out.println(tr + "\n   -> Fa " + tr.calcularDiesEspera(ara) + " dies que es va sol·licitar");
                        }
                        hiHaTreballs = true;
                    }
                }
                if (!hiHaTreballs) {
                    System.out.println("Cap treball pendent.");
                }
            }
        } catch (TreballNoValidException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    //OPCIO 13
    /**
     * Mètode que calcula la factura mensual de l'usuari
     * @param t
     */
    private static void calcularFacturaMensual(Scanner t) {
        try {

            System.out.print("Àlies de l'usuari: ");
            String alies = t.nextLine().trim();
            System.out.println(llistaUsu.mostrarUsuari(alies));

            System.out.print("Mes (1-12): ");
            int mes = Integer.parseInt(t.nextLine().trim());
            System.out.print("Any: ");
            int any = Integer.parseInt(t.nextLine().trim());
            if (mes < 1 || mes > 12) {
                System.out.println("Mes no vàlid.");
                return;
            }

            LlistaTreballs acabats = llistaTreb.obtenirTreballsAcabatsUsuariMes(alies, mes, any);
            double total = 0;

            for (int i = 0; i < acabats.getNumElements(); i++) {
                Treball tr = acabats.getTreball(i);
                double importTreball = tr.calcularImportFinal();
                System.out.printf("Treball %s | Màquina %d | %.1f h | %.2f €%n",
                        tr.getCodi(), tr.getMaquina().getCodi(), tr.getDuradaHores(), importTreball);
                total += importTreball;
            }

            if (acabats.getNumElements() == 0) {
                System.out.println("Cap treball acabat en aquest mes.");
            }
            System.out.printf("TOTAL %02d/%d: %.2f €%n", mes, any, total);

        } catch (NumberFormatException e) {
            System.out.println("Error: cal introduir un nombre.");

        } catch (UsuariNoValidException | TreballNoValidException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    //OPCIO 14
    /**
     * Mètode que mostra la captació del taller entre dues dates, per tipus de màquina i tipus d'usuari
     * @param t
     */
    private static void mostrarRecaptacio(Scanner t) {
        try {

            System.out.print("Data inicial (dd/mm/aaaa hh:mm): ");
            String[] p = t.nextLine().trim().split("[ /:]+");
            Data inici = new Data(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3]), Integer.parseInt(p[4]));
            
            System.out.print("Data final (dd/mm/aaaa hh:mm): ");
            String[] q = t.nextLine().trim().split("[ /:]+");
            Data fi = new Data(Integer.parseInt(q[0]), Integer.parseInt(q[1]), Integer.parseInt(q[2]), Integer.parseInt(q[3]), Integer.parseInt(q[4]));

            LlistaTreballs acabats = llistaTreb.obtenirTreballsAcabatsEntreDates(inici, fi);

            if (fi.esDataInferior(inici)) {
                throw new ValorInexistent("La data final no pot ser anterior a la data inicial.");
            }

            double[][] rec = new double[3][3];
            for (int i = 0; i < acabats.getNumElements(); i++) {
                Treball tr = acabats.getTreball(i);
                int tm = 2;
                if (tr.getMaquina() instanceof MaquinaFilament) {
                    tm = 0;
                } else if (tr.getMaquina() instanceof MaquinaResina) {
                    tm = 1;
                }
                int tu = 2;
                if (tr.getUsuari() instanceof Estudiant) {
                    tu = 0;
                } else if (tr.getUsuari() instanceof Investigador) {
                    tu = 1;
                }
                rec[tm][tu] += tr.calcularImportFinal();
            }

            String[] nomsMaq = {"Impressores de filament", "Impressores de resina", "Talladores làser"};
            String[] nomsUsu = {"Estudiants", "Investigadors", "Empreses"};
            double total = 0;

            for (int m = 0; m < 3; m++) {
                double subtotal = 0;
                System.out.println("\n" + nomsMaq[m] + ":");
                for (int u = 0; u < 3; u++) {
                    System.out.printf("   %-14s %8.2f €%n", nomsUsu[u], rec[m][u]);
                    subtotal += rec[m][u];
                }
                System.out.printf("   %-14s %8.2f €%n", "Subtotal", subtotal);
                total += subtotal;
            }
            System.out.printf("%nRECAPTACIÓ TOTAL: %.2f €%n", total);

        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            System.out.println("Format incorrecte. Usa dd/mm/aaaa hh:mm (ex. 15/03/2026 10:30)");

        } catch (ValorInexistent | TreballNoValidException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    //OPCIO 15
    /**
     * Mètode que mostre, per cada màquina, les hores d'ús entre dues dates
     * @param t
     */
    private static void mostrarHoresUsMaquines(Scanner t) {
        try {

            System.out.print("Data inicial (dd/mm/aaaa hh:mm): ");
            String[] p = t.nextLine().trim().split("[ /:]+");
            Data inici = new Data(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3]), Integer.parseInt(p[4]));

            System.out.print("Data final (dd/mm/aaaa hh:mm): ");
            String[] q = t.nextLine().trim().split("[ /:]+");
            Data fi = new Data(Integer.parseInt(q[0]), Integer.parseInt(q[1]), Integer.parseInt(q[2]), Integer.parseInt(q[3]), Integer.parseInt(q[4]));

            if (fi.esDataInferior(inici)) {
                throw new ValorInexistent("La data final no pot ser anterior a la data inicial.");
            }

            if (llistaMaq.getNumElem() == 0) {
                System.out.println("No hi ha cap màquina registrada al taller.");
                return;
            }
            
            for (int i = 0; i < llistaMaq.getNumElem(); i++) {
                Maquina m = llistaMaq.getMaquina(i);
                double hores = llistaTreb.calcularHoresUsMaquinaEntreDates(m.getCodi(), inici, fi);
                System.out.printf("Màquina %d (%s): %.1f h%n", m.getCodi(), m.getModel(), hores);
            }

        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            System.out.println("Format incorrecte. Usa dd/mm/aaaa hh:mm (ex. 15/03/2026 10:30)");

        } catch (ValorInexistent | MaquinaNoValidException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // OPCIO 16
    /**
     * Calcula quin usuari d'un tipus determinat ha fet servir més hores de màquina.
     *
     * @param t scanner utilitzat per llegir l'entrada
     */
    private static void calcularUsuariMesHores(Scanner t) {
        try {
            System.out.print("Tipus d'usuari (1. Estudiant, 2. Investigador, 3. Empresa): ");
            int tipus = Integer.parseInt(t.nextLine().trim());
            if (tipus < 1 || tipus > 3) {
                System.out.println("No vàlida: nombre entre 1 i 3\n");
                return;
            }

            Usuari millor = null;
            double maxHores = -1;

            for (int i = 0; i < llistaUsu.getNumElem(); i++) {

                Usuari u = llistaUsu.getUsuari(i);
                if (u != null){
                    boolean coincideix = (tipus == 1 && u instanceof Estudiant)|| 
                                         (tipus == 2 && u instanceof Investigador)|| 
                                         (tipus == 3 && u instanceof Empresa);
                    
                    if (coincideix) {
                        double hores = llistaTreb.calcularHoresTotalsUsuari(u.getAlias());
                        if (hores > maxHores) { //ens quedem amb el primer que trobem 
                            maxHores = hores;
                            millor = u;
                        }
                    }
                }
            }

            if (millor == null) {
                System.out.println("No hi ha cap usuari d'aquest tipus.");
            } else {
                System.out.println(millor + "\nHores d'ús: " + maxHores);
            }

        } catch (NumberFormatException e) {
            System.out.println("Cal introduir un nombre.");
        } catch (UsuariNoValidException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}

