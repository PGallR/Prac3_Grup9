package tests;

import dades.*;
import excepcions.*;
import extras.Data;
import java.io.IOException;
import llistes.LlistaTreballs;
import fitxers.*;

/**
 * Joc de proves unitàries per validar el funcionament complet de les classes
 * Treball i LlistaTreball, incloent càlculs d'imports, ordenació, canvis d'estat,
 * control d'excepcions i persistència en fitxer serialitzat.
 */
public class TestUnitariTreball {

    private static int provesPassades = 0;
    private static int provesFallades = 0;

    public static void main(String[] args) {

        System.out.println("TEST UNITARI: TREBALL I LLISTATREBALL");

        try {
            // Preparació d'objectes base
            MaquinaFilament mf = new MaquinaFilament(101, "Prusa MK4", 1, 250, 210, 220, 1.75);
            MaquinaResina mr = new MaquinaResina(201, "Formlabs Form 3", 2, 500, 25); // Tanc de 500 ml
            MaquinaLaser ml = new MaquinaLaser(301, "Epilog Zing", 3, 60, 600, 300);

            Estudiant est = new Estudiant("est_test", "Estudiant Prova", "est@estudiants.urv.cat", "GEI", 2024); // Màx 2 pendents, 50% desc.
            Investigador inv = new Investigador("inv_test", "Investigador Prova", "inv@urv.cat", "DEIM", "PRJ-01"); // Màx 5 pendents, 0% desc.
            Empresa emp = new Empresa("emp_test", "Empresa Prova", "emp@empresa.cat", "B12345678", "Anna"); // Màx 3 pendents, +30% recàrrec

            // Validacions del constructor de Treball
            System.out.println(" BLOC 1: Validacions i Excepcions al Constructor de Treball");

            // Material incompatible amb màquina de filament
            comprovarExcepcioTreball("Material resina en màquina de filament", () -> {
                new Treball("E01", mf, est, Treball.MATERIAL_RESINA, new Data(1, 12, 2026, 10, 0), 2.0, 50);
            });

            //Durada superior al màxim (24h filament, 12h resina, 2h làser)
            comprovarExcepcioTreball("Durada > 24h en filament", () -> {
                new Treball("E02", mf, est, Treball.MATERIAL_FILAMENT, new Data(1, 12, 2026, 10, 0), 25.0, 50);
            });
            comprovarExcepcioTreball("Durada > 12h en resina", () -> {
                new Treball("E03", mr, inv, Treball.MATERIAL_RESINA, new Data(1, 12, 2026, 10, 0), 13.0, 100);
            });
            comprovarExcepcioTreball("Durada > 2h en talladora làser", () -> {
                new Treball("E04", ml, emp, Treball.MATERIAL_CAP, new Data(1, 12, 2026, 10, 0), 2.5, 0);
            });

            //Quantitat de resina superior a la capacitat del tanc (500 ml)
            comprovarExcepcioTreball("Quantitat resina > capacitat del tanc (600 ml > 500 ml)", () -> {
                new Treball("E05", mr, inv, Treball.MATERIAL_RESINA, new Data(1, 12, 2026, 10, 0), 4.0, 600);
            });

            //Talladora làser amb quantitat de material diferent de 0
            comprovarExcepcioTreball("Talladora làser amb quantitat > 0", () -> {
                new Treball("E06", ml, emp, Treball.MATERIAL_CAP, new Data(1, 12, 2026, 10, 0), 1.0, 10);
            });

            // Càlcul d'imports i dies d'espera
            System.out.println("\n BLOC 2: Càlculs d'Imports Finals i Dies d'Espera");

            // Filament: 10h * 1.50€ + 100g * 0.05€ = 15 + 5 = 20.00€. Amb estudiant (50%) = 10.00€
            Treball tEst = new Treball("T01", mf, est, Treball.MATERIAL_FILAMENT, new Data(5, 12, 2026, 10, 0), 10.0, 100);
            verificar("Import Estudiant (50% descompte sobre 20€ -> 10.0€)", Math.abs(tEst.calcularImportFinal() - 10.0) < 0.01);

            // Resina: 4h * 2.50€ + 100ml * 0.15€ = 10 + 15 = 25.00€. Amb investigador (sense desc.) = 25.00€
            Treball tInv = new Treball("T02", mr, inv, Treball.MATERIAL_RESINA, new Data(3, 12, 2026, 9, 0), 4.0, 100);
            verificar("Import Investigador (tarifa base 25.0€)", Math.abs(tInv.calcularImportFinal() - 25.0) < 0.01);

            // Laser: 1.5h * 15.00€ = 30.00€. Amb empresa (+30%) = 39.00€
            Treball tEmp = new Treball("T03", ml, emp, Treball.MATERIAL_CAP, new Data(4, 12, 2026, 14, 0), 1.5, 0);
            verificar("Import Empresa (+30% recàrrec sobre 22.50€ -> 29.25€)", Math.abs(tEmp.calcularImportFinal() - 29.25) < 0.01);

            // Dies d'espera des del 03/12/2026 fins al 08/12/2026 = 5 dies
            int diesEspera = tInv.calcularDiesEspera(new Data(8, 12, 2026, 12, 0));
            verificar("Càlcul dies d'espera (del 03/12 al 08/12 = 5 dies)", diesEspera == 5);

            // Ordenació cronològica i límits a LlistaTreball
            System.out.println("\n BLOC 3: Inserció Ordenada i Límits d'Usuari a LlistaTreball");

            LlistaTreballs llista = new LlistaTreballs();
            // inserim desordenats cronologicament: T01 (05/12), T02 (03/12), T03 (04/12)
            llista.afegirTreball(tEst);
            llista.afegirTreball(tInv);
            llista.afegirTreball(tEmp);

            verificar("Total elements inserits = 3", llista.getNumElements() == 3);
            verificar("Ordre cronològic: primer element és T02 (03/12)", llista.getTreball(0).getCodi().equals("T02"));
            verificar("Ordre cronològic: segon element és T03 (04/12)", llista.getTreball(1).getCodi().equals("T03"));
            verificar("Ordre cronològic: tercer element és T01 (05/12)", llista.getTreball(2).getCodi().equals("T01"));

            // codi duplicat
            comprovarExcepcioTreball("Rebuig de codi de treball duplicat (T01)", () -> {
                Treball dup = new Treball("T01", mf, inv, Treball.MATERIAL_FILAMENT, new Data(6, 12, 2026, 10, 0), 1.0, 20);
                llista.afegirTreball(dup);
            });

            // limit de treballs pendents per a estudiant (màx 2: ja te T01, afegim T04 i el 3r ha de fallar)
            Treball tEst2 = new Treball("T04", mf, est, Treball.MATERIAL_FILAMENT, new Data(6, 12, 2026, 11, 0), 2.0, 30);
            llista.afegirTreball(tEst2);
            comprovarExcepcioTreball("Límit màxim de 2 treballs pendents per a Estudiant", () -> {
                Treball tEst3 = new Treball("T05", mf, est, Treball.MATERIAL_FILAMENT, new Data(6, 12, 2026, 12, 0), 1.0, 10);
                llista.afegirTreball(tEst3);
            });

            //Cua de màquina, estats, cancel·lació i temps d'espera
            System.out.println("\n BLOC 4: Gestió d'Estats, Temps d'Espera i Cancel·lacions");

            // la maquina 101 (mf) té T01 (10h) i T04 (2h) pendents -> temps d'espera = 12.0h
            verificar("Temps d'espera màquina 101 = 12.0 hores",
                    Math.abs(llista.calcularTempsEsperaMaquina(101) - 12.0) < 0.01);

            // iniciem treball de la màquina 101 (ha de ser T01)
            Treball iniciat = llista.iniciarSeguentTreballMaquina(101);
            verificar("Iniciar següent treball màquina 101 inicia T01",
                    iniciat.getCodi().equals("T01") && iniciat.getEstat().equals(Treball.ESTAT_EN_CURS));

            // Intentar iniciar un altre treball a la màquina 101 mentre T01 esta en curs: ha de fallar
            comprovarExcepcioOperacio("Impedir iniciar segon treball simultani a la mateixa màquina", () -> {
                llista.iniciarSeguentTreballMaquina(101);
            });

            // intentar cancel·lar T01 (que esta EN CURS): ha de fallar
            comprovarExcepcioOperacio("Impedir cancel·lar treball que ja està EN CURS", () -> {
                llista.cancelarTreballPendent("T01");
            });

            // finalitzar T01 amb data anterior a la sol·licitud: ha de fallar
            comprovarExcepcioOperacio("Impedir finalitzar amb data anterior a sol·licitud", () -> {
                llista.finalitzarTreballActualMaquina(101, new Data(1, 12, 2026, 8, 0));
            });

            // finalitzar T01 correctament (el 05/12 a les 20:00)
            Treball finalitzat = llista.finalitzarTreballActualMaquina(101, new Data(5, 12, 2026, 20, 0));
            verificar("Finalitzar T01 el passa a estat ACABAT", finalitzat.getEstat().equals(Treball.ESTAT_ACABAT));

            // Ara el temps d'espera de la màquina 101 només és T04 (2.0h)
            verificar("Temps d'espera màquina 101 actualitzat a 2.0 hores",
                    Math.abs(llista.calcularTempsEsperaMaquina(101) - 2.0) < 0.01);

            // cancel·lar T04 (que està PENDENT): ha de funcionar
            llista.cancelarTreballPendent("T04");
            verificar("Cancel·lar treball pendent T04 l'elimina de la llista", llista.cercarCodi("T04") == null);

            //Consultes estadístiques i persistència serialitzada
            System.out.println("\n BLOC 5: Factures, Hores d'Ús i Fitxer Serialitzat");

            LlistaTreballs facturaDesembre = llista.obtenirTreballsAcabatsUsuariMes("est_test", 12, 2026);
            verificar("Factura desembre 2026 de est_test conté 1 treball acabat", facturaDesembre.getNumElements() == 1);

            double horesMaq101 = llista.calcularHoresUsMaquinaEntreDates(101,
                    new Data(1, 12, 2026, 0, 0), new Data(31, 12, 2026, 23, 59));
            verificar("Hores d'ús màquina 101 al desembre = 10.0h", Math.abs(horesMaq101 - 10.0) < 0.01);

            // serialització i deserialitzacio
            java.io.File fitxerReal = new java.io.File("src/data/treballs.ser");
            java.io.File fitxerBackup = new java.io.File("src/data/treballs_backup.ser");
            boolean teniaFitxerReal = fitxerReal.exists();

            if (teniaFitxerReal) {
                java.nio.file.Files.copy(fitxerReal.toPath(), fitxerBackup.toPath(),
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }

            FitxersTreballs.guardarTreballs(llista);
            LlistaTreballs llistaRecuperada = FitxersTreballs.llegirTreballs();

            verificar("Deserialització recupera el mateix nombre d'elements (" + llista.getNumElements() + ")",
                    llistaRecuperada.getNumElements() == llista.getNumElements());
            verificar("Deserialització conserva les dades del primer treball (T02)",
                    llistaRecuperada.getTreball(0).getCodi().equals("T02"));

            if (teniaFitxerReal) {
                java.nio.file.Files.move(fitxerBackup.toPath(), fitxerReal.toPath(),
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }


        } catch (IOException | FitxerTreballsException e) {
            System.err.println("[ERROR DE FITXER] " + e.getMessage());
            provesFallades++;
        } catch (Exception e) {
            System.err.println("[ERROR INESPERAT] " + e.getMessage());
            e.printStackTrace();
            provesFallades++;
        }

        System.out.println("   RESUM TEST: " + provesPassades + " PASSADES | " + provesFallades + " FALLADES");
    }

    //Metodes auxiliars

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
    private interface AccioTreball {
        void executar() throws TreballNoValidException, ValorInexistent;
    }

    @FunctionalInterface
    private interface AccioOperacio {
        void executar() throws OperacioTreballNoPermesaException, ValorInexistent;
    }

    private static void comprovarExcepcioTreball(String descripcio, AccioTreball accio) {
        try {
            accio.executar();
            System.err.println("[FAIL] No ha saltat TreballNoValidException en: " + descripcio);
            provesFallades++;
        } catch (TreballNoValidException e) {
            System.out.println("[OK]   Excepció capturada (" + descripcio + ") -> " + e.getMessage());
            provesPassades++;
        } catch (Exception e) {
            System.err.println("[FAIL] Excepció incorrecta (" + e.getClass().getSimpleName() + ") en: " + descripcio);
            provesFallades++;
        }
    }

    private static void comprovarExcepcioOperacio(String descripcio, AccioOperacio accio) {
        try {
            accio.executar();
            System.err.println("[FAIL] No ha saltat OperacioTreballNoPermesaException en: " + descripcio);
            provesFallades++;
        } catch (OperacioTreballNoPermesaException e) {
            System.out.println("[OK]   Excepció capturada (" + descripcio + ") -> " + e.getMessage());
            provesPassades++;
        } catch (Exception e) {
            System.err.println("[FAIL] Excepció incorrecta (" + e.getClass().getSimpleName() + ") en: " + descripcio);
            provesFallades++;
        }
    }
}