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

        ara = new Data(1, 1, 2027, 0, 0);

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
        if (fitxerTreballs.exists() && fitxerTreballs.length() > 0) {   //que hi hagi treballs
            try {
                llistaTreb = FitxersTreballs.llegirTreballs();  //treballs
            } catch (IOException | FitxerTreballsException e) {
                System.out.println("No s'han pogut carregar els treballs: " + e.getMessage());
                llistaTreb = new LlistaTreballs();
            }
        } else {
            llistaTreb = new LlistaTreballs();  //sense inicialitzar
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
                    System.out.println("Sortint de l'aplicació");
                    System.out.print("Vols desar la informació als fitxers? (s/n): ");

                    if (teclat.nextLine().trim().equalsIgnoreCase("s")) {

                        try {
                            FitxersMaquines.guardarMaquines(llistaMaq); //desem dades
                            FitxersUsuaris.guardarFitxerText("src/data/usuaris.txt", llistaUsu);
                            FitxersTreballs.guardarTreballs(llistaTreb);
                            System.out.println("Dades desades correctament.");

                        } catch (IOException | MaquinaNoValidException | FitxerTreballsException | UsuariNoValidException e) {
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

    /*========OPCIO 1======*/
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

    /*========OPCIO 2======*/
    /**
     * Imprimeix les dades de les llistes, demanant quin tipus de dades en els casos necessaris
     * @param t variable scanner per on s'indicarà el tipus de dades a mostrar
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
                        System.out.println("No vàlida: nombre entre 0 i 3\n");  //imprimim directament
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
                    System.out.println("LLISTA DE TREBALLS, amb elements: " + llistaTreb.getNumElements()); //no te tipus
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

    /*========OPCIO 3========*/
    /**
     * Afegeix una nova impressora 3D de filament, despres de demanar-ne les dades per teclat
     * @param t variable scanner, per on es rebran els par`àmetres de la nova impressora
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
                    throw new MaquinaNoValidException("Ja existeix una màquina amb el codi " + codi);   //comprovacio de codi repetit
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

    /*========OPCIO 4========*/
    /**
     * Afegir una nova impressora 3D de resina, despres de demanar-ne les dades per teclat
     * @param t variable scanner, per on es rebran els par`àmetres de la nova impressora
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

    /*========OPCIO 5========*/
    /**
     * Afegir una nova talladora làser, despres de demanar-ne les dades per teclat
     * @param t variable scanner, per on es rebran els par`àmetres de la nova talladora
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

    /*========OPCIO 6========*/
    /**
     * Mostra les dades d'una màquina, el treball en curs
     * i els treballs pendents ordenats, amb el temps
     * d'espera estimat de cadascun.
     *
     * @param t Scanner utilitzat llegir el codi de la maquina a consultar.
     */
    private static void mostrarDetallMaquina(Scanner t) {

        try {

            System.out.print("Codi de la màquina: "); //obtenim el codi de la maquina a consultar
            int codi = Integer.parseInt(t.nextLine().trim());

            System.out.println(llistaMaq.mostrarMaquina(codi)); //si no existeix

            double espera = 0; 

            Treball enCurs = llistaTreb.obtenirTreballEnCurs(codi);
            if (enCurs != null) { //si hi ha treb en curs, es mostra
                System.out.println("\nTreball en curs:\n" + enCurs);
                espera = enCurs.getDuradaHores();
            } else {    //si no hi ha treb en curs, es mostra un missatge
                System.out.println("\nCap treball en curs.");
            }

            LlistaTreballs pendents = llistaTreb.obtenirPendentsMaquina(codi);  //lista de treballs pendents
            if (pendents.getNumElements() == 0) {   //si no hi ha treb pendents, es mostra un missatge
                System.out.println("Cap treball pendent.");
            } else {
                System.out.println("Treballs pendents:");   //si hi ha treb pendents, es mostren amb el temps d'espera estimat acumulat
                for (int i = 0; i < pendents.getNumElements(); i++) {
                    Treball p = pendents.getTreball(i);
                    System.out.println(p + "\nTemps d'espera estimat: " + espera + " h");
                    espera += p.getDuradaHores();
                }
            }

        } catch (NumberFormatException e) {
            System.out.println("Error: el codi ha de ser un nombre.");  //format de codi incorrecte

        } catch (MaquinaNoValidException | TreballNoValidException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    /*========OPCIO 7========*/
    /**
     * Mostra detall d'un usuari a partir del seu àlies
     * @param t Scanner utilitzat llegir l'àlies de l'usuari a consultar.
     */
    private static void mostrarDetallUsuari(Scanner t) {

        try {

            System.out.print("Àlies de l'usuari: ");    
            String alies = t.nextLine().trim(); //llegeix alies

            System.out.println(llistaUsu.mostrarUsuari(alies)); //mostra dades de l'usuari

            LlistaTreballs pendents = llistaTreb.obtenirPendentsUsuari(alies);  //lista de treballs pendents de l'usuari
            if (pendents.getNumElements() == 0) {   //si no hi ha treb pendents, es mostra un missatge
                System.out.println("No té cap treball pendent.");
            } else {    //si hi ha treb pendents, es mostren
                System.out.println("Treballs pendents:");
                for (int i = 0; i < pendents.getNumElements(); i++) {
                    System.out.println(pendents.getTreball(i));
                }
            }

        } catch (UsuariNoValidException | TreballNoValidException e) {  //usuari no existeix o treball no valid
            System.out.println("Error: " + e.getMessage());
        }
    }

    /*========OPCIO 8========*/
    /**
     * Enviar un treball a una maquina. Si l'usuari ja es troba a la llista, nomes s'indica el seu alies
     * Si no hi és, es demana la resta d'informació per afegir-lo
     *
     * @param t variable scanner per llegir les dades del treball i de l'usuari (si és nou)
     */
    private static void enviarTreball(Scanner t) {

        try {
            
            System.out.print("Àlies de l'usuari: ");
            String alies = t.nextLine().trim(); //es llegeix l'alies

            if (alies.isEmpty()) {
                throw new UsuariNoValidException("L'àlies de l'usuari no pot estar buit."); //que no sigui buit
            }

            Usuari usuari = buscarUsuari(alies);    //busca l'usuari a la llista
            boolean usuariNou = false;

            if (usuari == null) {   //si no hi és, es crea un nou usuari
                usuariNou = true;
                usuari = crearUsuari(t, alies);
            }

        
            System.out.print("Codi de la màquina: ");
            int codiMaq = Integer.parseInt(t.nextLine().trim());    //es llegeix el codi de la maquina
            Maquina maquina = buscarMaquina(codiMaq);   //busca la maquina a la llista

            
            String material = demanarMaterial(t);   //demanar material (FILAMENT, RESINA o CAP)

            System.out.print("Durada (hores): ");   //demanar durada
            double hores = Double.parseDouble(t.nextLine().trim());

            double quantitat = 0;
            if (!material.equals(Treball.MATERIAL_CAP)) {   //si hi ha material, es demana la quantitat
                System.out.print("Quantitat de material (g de filament o ml de resina): ");
                quantitat = Double.parseDouble(t.nextLine().trim());    //demanar la quantitat
            }

            int n = llistaTreb.getNumElements() + 1;
            while (llistaTreb.cercarCodi("T" + n) != null) {
                n++;
            }
            String codiTreball = "T" + n; //es crea un codi de treball nou, buscant el primer codi disponible

            
            Treball nou = new Treball(codiTreball, maquina, usuari, material, ara.copia(), hores, quantitat);   //es construeix el nou treball 


            double espera = llistaTreb.calcularTempsEsperaMaquina(codiMaq); //calcul temps d'espera estimat

            llistaTreb.afegirTreball(nou);  //afegim el treball a la llista de treballs pendents
            
            if (usuariNou) {    //si l'usuari era nou, s'afegeix a la llista d'usuaris
                llistaUsu.afegirUsuari(usuari);
            }

            //s'imprimeix 
            System.out.println("Treball enviat amb codi " + codiTreball);// codi
            System.out.println("Temps d'espera estimat: " + espera + " h");// temps d'espera
            System.out.printf("Import per a l'usuari: %.2f €%n", nou.calcularImportFinal());// import final

        } catch (NumberFormatException e) {

            System.out.println("Error: cal introduir un valor numèric.");   //error de format

        } catch (MaquinaNoValidException | TreballNoValidException
                | UsuariNoValidException | IllegalArgumentException e) {    //error de parametres no valids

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

    /*==========OPCIO 9==========*/
    /**
     * Mètode que elimina un treball de la llista de treballs pendents
     * @param t variable scanner utilitzada per llegir el codi del treball a cancelar
     */
    private static void cancelarTreball(Scanner t) {

        System.out.print("Codi del treball: ");
        String codi = t.nextLine().trim();  //legim codi del treball a cancelar

        try {

            llistaTreb.cancelarTreballPendent(codi); //cancel.lar el treball
            System.out.println("Treball cancel·lat.");

        } catch (OperacioTreballNoPermesaException e) { //si el treball no es pot cancel.lar

            System.out.println("Error: " + e.getMessage());
        }
    }

    /*==========OPCIO 10==========*/
    /**
     * Metodes que posa en curs el primer treball de la llista de treballs pendents, 
     * en cas que no hi hagi cap treblla en curs
     * @param t variable scanner utilitzada per llegir el codi de la maquina
     */
    private static void iniciarSeguentTreball(Scanner t) {
        try {

            System.out.print("Codi de la màquina: ");
            int codi = Integer.parseInt(t.nextLine().trim()); //legir codi de la maquina
            Treball iniciat = llistaTreb.iniciarSeguentTreballMaquina(codi); //posar en curs el primer treball pendent de la maquina
            System.out.println("Iniciat el treball " + iniciat.getCodi());

        } catch (NumberFormatException e) { //codi de la maquina no es un nombre

            System.out.println("Error: el codi ha de ser un nombre.");

        } catch (OperacioTreballNoPermesaException e) { //si no es pot iniciar el treball

            System.out.println("Error: " + e.getMessage());
        }
    }

    /*==========OPCIO 11==========*/
    /**
     * Mètode que finalitza el treball en curs d'una màquina
     * @param t variable scanner utilitzada per llegir el codi de la màquina
     */
    private static void finalitzarTreballEnCurs(Scanner t) {
        try {

            System.out.print("Codi de la màquina: ");
            int codi = Integer.parseInt(t.nextLine().trim());   //legir codi de la maquina
            Treball acabat = llistaTreb.finalitzarTreballActualMaquina(codi, ara.copia());  //finalitzar el treball en curs de la maquina
            System.out.println("Finalitzat el treball " + acabat.getCodi() + " a" + ara);

        } catch (NumberFormatException e) {

            System.out.println("Error: el codi ha de ser un nombre.");

        } catch (OperacioTreballNoPermesaException e) {

            System.out.println("Error: " + e.getMessage());
        }
    }

    /*==========OPCIO 12==========*/
    /**
     * Mètode que mostra els treballs pendents de tot el taller, agrupats per tipus de màquina
     */
    private static void mostrarTreballsPendentsTaller() {

        LlistaTreballs pendents = llistaTreb.obtenirTotsPendents(); //llista de tots els treballs pendents
        String[] noms = {"Impressores de filament", "Impressores de resina", "Talladores làser"};

        try {

            for (int tipus = 0; tipus < 3; tipus++) {

                System.out.println("\n--- " + noms[tipus] + " ---");
                boolean hiHaTreballs = false;

                for (int i = 0; i < pendents.getNumElements(); i++) {

                    Treball treb = pendents.getTreball(i);
                    Maquina maquina = treb.getMaquina();
                    boolean coincideix = (tipus == 0 && maquina instanceof MaquinaFilament)|| 
                    (tipus == 1 && maquina instanceof MaquinaResina)|| (tipus == 2 && maquina instanceof MaquinaLaser);
                    
                    if (coincideix) {   //si el treball es igual al tipus de maquina, es mostra

                        if (ara.esDataInferior(treb.getDataSolicitud())) {  //data de sol.licitud posterior a la data actual

                            System.out.println(treb + "\n   -> Pendent: data de sol·licitud posterior a la data actual");

                        } else {    //data de sol.licitud anterior o igual a la data actual
                            System.out.println(treb + "\n   -> Fa " + treb.calcularDiesEspera(ara) + " dies que es va sol·licitar");
                        }
                        hiHaTreballs = true;
                    }
                }

                if (!hiHaTreballs) {    //si no hi ha treballs
                    System.out.println("Cap treball pendent.");
                }
            }

        } catch (TreballNoValidException e) {

            System.out.println("Error: " + e.getMessage());
        }
    }

    /*==========OPCIO 13==========*/
    /**
     * Mètode que calcula la factura mensual de l'usuari a partir del seu àlies, el mes i l'any indicats
     * @param t scanner utilitzat per llegir l'àlies de l'usuari, el mes i l'any
     */
    private static void calcularFacturaMensual(Scanner t) {

        try {

            System.out.print("Àlies de l'usuari: ");
            String alies = t.nextLine().trim(); //llegir alies
            System.out.println(llistaUsu.mostrarUsuari(alies));

            System.out.print("Mes (1-12): ");
            int mes = Integer.parseInt(t.nextLine().trim()); //llegir mes

            System.out.print("Any: ");
            int any = Integer.parseInt(t.nextLine().trim()); //llegir any

            if (mes < 1 || mes > 12) {
                System.out.println("Mes no vàlid.");
                return;
            }

            LlistaTreballs acabats = llistaTreb.obtenirTreballsAcabatsUsuariMes(alies, mes, any); //llista de treballs acabats de l'usuari en el mes i any indicats
            
            double total = 0;

            for (int i = 0; i < acabats.getNumElements(); i++) {

                Treball treb = acabats.getTreball(i);
                double importTreball = treb.calcularImportFinal(); //per cada treball pendent, sumem l'import final
                System.out.printf("Treball %s | Màquina %d | %.1f h | %.2f €%n",
                        treb.getCodi(), treb.getMaquina().getCodi(), treb.getDuradaHores(), importTreball);
                total += importTreball; 
            }

            if (acabats.getNumElements() == 0) {    //si no hi ha treballs acabats 
                System.out.println("Cap treball acabat en aquest mes.");
            }
            System.out.printf("TOTAL %02d/%d: %.2f €%n", mes, any, total);

        } catch (NumberFormatException e) {

            System.out.println("Error: cal introduir un nombre.");

        } catch (UsuariNoValidException | TreballNoValidException e) {

            System.out.println("Error: " + e.getMessage());
        }
    }

    /*==========OPCIO 14==========*/
    /**
     * Mètode que mostra la captació del taller entre dues dates, per tipus de màquina i tipus d'usuari
     * @param t scanner utilitzat per llegir les dues dates
     */
    private static void mostrarRecaptacio(Scanner t) {
        try {

            System.out.print("Data inicial (dd/mm/aaaa hh:mm): ");
            String[] p = t.nextLine().trim().split("[ /:]+");
            Data inici = new Data(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3]), Integer.parseInt(p[4])); //lectura de les dates
            
            System.out.print("Data final (dd/mm/aaaa hh:mm): ");
            String[] q = t.nextLine().trim().split("[ /:]+");
            Data fi = new Data(Integer.parseInt(q[0]), Integer.parseInt(q[1]), Integer.parseInt(q[2]), Integer.parseInt(q[3]), Integer.parseInt(q[4])); 

            LlistaTreballs acabats = llistaTreb.obtenirTreballsAcabatsEntreDates(inici, fi); //llista de treballs acabats entre les dues dates

            if (fi.esDataInferior(inici)) { //si les dates no tenen sentit cronologic
                throw new ValorInexistent("La data final no pot ser anterior a la data inicial.");     //error
            }

            double[][] rec = new double[3][3];  //matriu per guardar la recaptacio per tipus de maquina i tipus d'usuari
            for (int i = 0; i < acabats.getNumElements(); i++) {
                
                Treball tr = acabats.getTreball(i); //treball acabat

                int tm = 2; //tipus maquina: 0=filament, 1=resina, 2=laser
                if (tr.getMaquina() instanceof MaquinaFilament) {
                    tm = 0;
                } else if (tr.getMaquina() instanceof MaquinaResina) {
                    tm = 1;
                }

                int tu = 2; //tipus usuari: 0=estudiant, 1=investigador, 2=empresa
                if (tr.getUsuari() instanceof Estudiant) {
                    tu = 0;
                } else if (tr.getUsuari() instanceof Investigador) {
                    tu = 1;
                }
                rec[tm][tu] += tr.calcularImportFinal();    //calcul de la recaptacio per tipus de maquina i tipus d'usuari
            }

            String[] nomsMaq = {"Impressores de filament", "Impressores de resina", "Talladores làser"};
            String[] nomsUsu = {"Estudiants", "Investigadors", "Empreses"};
            double total = 0;

            for (int m = 0; m < 3; m++) {

                double subtotal = 0;
                System.out.println("\n" + nomsMaq[m] + ":");

                for (int u = 0; u < 3; u++) {
                    System.out.printf("   %-14s %8.2f €%n", nomsUsu[u], rec[m][u]);
                    subtotal += rec[m][u];  //sumem el subtotal per cada maquina 
                }
                System.out.printf("   %-14s %8.2f €%n", "Subtotal", subtotal);
                total += subtotal;  //sumem el total per tipus de maquina i usuari
            }
            System.out.printf("%nRECAPTACIÓ TOTAL: %.2f €%n", total);

        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {

            System.out.println("Format incorrecte. Usa dd/mm/aaaa hh:mm");

        } catch (ValorInexistent | TreballNoValidException e) {

            System.out.println("Error: " + e.getMessage());
        }
    }

    /*==========OPCIO 15==========*/
    /**
     * Mètode que mostre, per cada màquina, les hores d'ús entre dues dates
     * @param t scanner utilitzat per llegir les dues dates
     */
    private static void mostrarHoresUsMaquines(Scanner t) {
        try {

            System.out.print("Data inicial (dd/mm/aaaa hh:mm): ");
            String[] p = t.nextLine().trim().split("[ /:]+");   //lectura de les dates
            Data inici = new Data(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3]), Integer.parseInt(p[4]));

            System.out.print("Data final (dd/mm/aaaa hh:mm): ");
            String[] q = t.nextLine().trim().split("[ /:]+");   
            Data fi = new Data(Integer.parseInt(q[0]), Integer.parseInt(q[1]), Integer.parseInt(q[2]), Integer.parseInt(q[3]), Integer.parseInt(q[4]));

            if (fi.esDataInferior(inici)) {     //si les dates no tenen sentit cronologic
                throw new ValorInexistent("La data final no pot ser anterior a la data inicial.");
            }

            if (llistaMaq.getNumElem() == 0) {  //si no hi ha maquines registrades al taller, es mostra un missatge
                System.out.println("No hi ha cap màquina registrada al taller.");
                return;
            }
            
            for (int i = 0; i < llistaMaq.getNumElem(); i++) {  //per cada maquina, es calcula les hores d'ús entre les dues dates
                Maquina m = llistaMaq.getMaquina(i);
                double hores = llistaTreb.calcularHoresUsMaquinaEntreDates(m.getCodi(), inici, fi); //calcul de les hores d'ús entre les dues dates
                System.out.printf("Màquina %d (%s): %.1f h%n", m.getCodi(), m.getModel(), hores);
            }

        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            System.out.println("Format incorrecte. Usa dd/mm/aaaa hh:mm (ex. 15/03/2026 10:30)");

        } catch (ValorInexistent | MaquinaNoValidException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    /*==========OPCIO 16==========*/
    /**
     * Calcula quin usuari d'un tipus determinat ha fet servir més hores de màquina.
     * @param t scanner utilitzat per llegir l'usuari i el tipus d'usuari
     */
    private static void calcularUsuariMesHores(Scanner t) {
        try {

            System.out.print("Tipus d'usuari (1. Estudiant, 2. Investigador, 3. Empresa): ");
            int tipus = Integer.parseInt(t.nextLine().trim());  //llegir tipus d'usuari
            if (tipus < 1 || tipus > 3) {   //rang de tipus d'usuari no valid
                System.out.println("No vàlida: nombre entre 1 i 3\n");
                return;
            }

            Usuari millor = null; //Usuari amb més hores d'ús
            double maxHores = -1;

            for (int i = 0; i < llistaUsu.getNumElem(); i++) {  //recorregut per tots els usuaris de la llista

                Usuari usu = llistaUsu.getUsuari(i);
                if (usu != null){
                    boolean coincideix = (tipus == 1 && usu instanceof Estudiant)|| //valid?
                                         (tipus == 2 && usu instanceof Investigador)|| 
                                         (tipus == 3 && usu instanceof Empresa);
                    
                    if (coincideix) {
                        double hores = llistaTreb.calcularHoresTotalsUsuari(usu.getAlias());
                        if (hores > maxHores) { //ens quedem amb el primer que trobem 
                            maxHores = hores;
                            millor = usu;
                        }
                    }
                }
            }

            if (millor == null) {   //si no hi ha cap usuari d'aquest tipus, es mostra un missatge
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

