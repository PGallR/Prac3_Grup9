package tests;

import dades.*;
import excepcions.*;
import extras.Data;
import fitxers.*;
import llistes.*;

/**
 * Programa auxiliar per crear el fitxer binari "treballs.ser" amb dades reals
 * en tots els estats (acabat, en curs i pendent) per a les proves de l'aplicacio
 */
public class GeneradorDades {

    public static void main(String[] args) {
        try {

            String rutaUsuaris = "src/data/usuaris.txt";
            // Carreguem màquines i usuaris reals dels fitxers del projecte
            LlistaMaquines llistaMaq = FitxersMaquines.llegirMaquines();
            LlistaUsuaris llistaUsu;

            try {
                llistaUsu = FitxersUsuaris.carregarFitxerText(rutaUsuaris);
            } catch (java.io.FileNotFoundException e){
                llistaUsu = new LlistaUsuaris();
            }
            

            // Si els fitxers estan buits, creem dades reals de suport
            if (llistaMaq.getNumElem() == 0) {
                llistaMaq.afegirMaquinaFilament(new MaquinaFilament(101, "Prusa MK4", 1, 250, 210, 220, 1.75));
                llistaMaq.afegirMaquinaFilament(new MaquinaFilament(102, "Bambu Lab X1C", 1, 256, 256, 256, 1.75));
                llistaMaq.afegirMaquinaResina(new MaquinaResina(201, "Formlabs Form 3+", 2, 500, 25));
                llistaMaq.afegirMaquinaLaser(new MaquinaLaser(301, "Epilog Zing 24", 3, 60, 600, 300));
                FitxersMaquines.guardarMaquines(llistaMaq);
            }

            if (llistaUsu.getNumElem() == 0) {
                llistaUsu.afegirUsuari(new Estudiant("mgarcia", "Marc Garcia", "marc.garcia@estudiants.urv.cat", "GEI", 2023));
                llistaUsu.afegirUsuari(new Estudiant("lperez", "Laura Pérez", "laura.perez@estudiants.urv.cat", "GESST", 2024));
                llistaUsu.afegirUsuari(new Investigador("dr_soler", "Dr. Jordi Soler", "jordi.soler@urv.cat", "DEIM", "PRJ-ROB-26"));
                llistaUsu.afegirUsuari(new Empresa("prototech", "ProtoTech Tarragona SL", "info@prototech.cat", "B43987654", "Carla Vidal"));
                FitxersUsuaris.guardarFitxerText(rutaUsuaris, llistaUsu);
            }

            // seleccionem maquines i usuaris reals de les llistes carregades
            Maquina mf1 = buscarPrimerTipusMaquina(llistaMaq, MaquinaFilament.class, 0);
            Maquina mf2 = buscarPrimerTipusMaquina(llistaMaq, MaquinaFilament.class, 1);
            if (mf2 == null) mf2 = mf1;
            Maquina mr1 = buscarPrimerTipusMaquina(llistaMaq, MaquinaResina.class, 0);
            Maquina ml1 = buscarPrimerTipusMaquina(llistaMaq, MaquinaLaser.class, 0);

            Usuari est1 = buscarPrimerTipusUsuari(llistaUsu, Estudiant.class, 0);
            Usuari est2 = buscarPrimerTipusUsuari(llistaUsu, Estudiant.class, 1);
            if (est2 == null) est2 = est1;
            Usuari inv1 = buscarPrimerTipusUsuari(llistaUsu, Investigador.class, 0);
            Usuari emp1 = buscarPrimerTipusUsuari(llistaUsu, Empresa.class, 0);

            LlistaTreballs llistaTreb = new LlistaTreballs();

            // TREBALLS ACABATS 
            // Permeten provar factures mensuals, recaptació, hores i estadístiques
            Treball t1 = new Treball("T1", mf1, est1, Treball.MATERIAL_FILAMENT, new Data(10, 10, 2026, 9, 15), 5.5, 130.0);
            t1.iniciarTreball();
            t1.finalitzarTreball(new Data(10, 10, 2026, 14, 45));

            Treball t2 = new Treball("T2", mr1, inv1, Treball.MATERIAL_RESINA, new Data(18, 10, 2026, 10, 0), 6.0, 210.0);
            t2.iniciarTreball();
            t2.finalitzarTreball(new Data(18, 10, 2026, 16, 0));

            Treball t3 = new Treball("T3", ml1, emp1, Treball.MATERIAL_CAP, new Data(25, 10, 2026, 11, 30), 1.5, 0.0);
            t3.iniciarTreball();
            t3.finalitzarTreball(new Data(25, 10, 2026, 13, 0));

            Treball t4 = new Treball("T4", mf2, est2, Treball.MATERIAL_FILAMENT, new Data(5, 11, 2026, 8, 30), 9.0, 265.0);
            t4.iniciarTreball();
            t4.finalitzarTreball(new Data(5, 11, 2026, 17, 30));

            Treball t5 = new Treball("T5", mr1, emp1, Treball.MATERIAL_RESINA, new Data(14, 11, 2026, 9, 0), 8.0, 340.0);
            t5.iniciarTreball();
            t5.finalitzarTreball(new Data(14, 11, 2026, 17, 0));

            Treball t6 = new Treball("T6", ml1, inv1, Treball.MATERIAL_CAP, new Data(27, 11, 2026, 15, 0), 2.0, 0.0);
            t6.iniciarTreball();
            t6.finalitzarTreball(new Data(27, 11, 2026, 17, 0));

            // TREBALLS EN CURS
            // Màquines ocupades per provar l'opció 6, opció 11 (finalitzar) i SWING
            Treball t7 = new Treball("T7", mf1, inv1, Treball.MATERIAL_FILAMENT, new Data(11, 12, 2026, 9, 0), 6.0, 150.0);
            t7.iniciarTreball();

            Treball t8 = new Treball("T8", mr1, est1, Treball.MATERIAL_RESINA, new Data(12, 12, 2026, 10, 30), 4.5, 180.0);
            t8.iniciarTreball();

            // TREBALLS PENDENTS
            Treball t9 = new Treball("T9", mf1, est2, Treball.MATERIAL_FILAMENT, new Data(12, 12, 2026, 11, 45), 3.5, 95.0);
            Treball t10 = new Treball("T10", mf1, emp1, Treball.MATERIAL_FILAMENT, new Data(13, 12, 2026, 9, 15), 7.0, 210.0);
            Treball t11 = new Treball("T11", ml1, inv1, Treball.MATERIAL_CAP, new Data(13, 12, 2026, 10, 0), 1.5, 0.0);
            Treball t12 = new Treball("T12", mr1, emp1, Treball.MATERIAL_RESINA, new Data(13, 12, 2026, 12, 20), 5.0, 250.0);

            llistaTreb.afegirTreball(t1);
            llistaTreb.afegirTreball(t2);
            llistaTreb.afegirTreball(t3);
            llistaTreb.afegirTreball(t4);
            llistaTreb.afegirTreball(t5);
            llistaTreb.afegirTreball(t6);
            llistaTreb.afegirTreball(t7);
            llistaTreb.afegirTreball(t8);
            llistaTreb.afegirTreball(t9);
            llistaTreb.afegirTreball(t10);
            llistaTreb.afegirTreball(t11);
            llistaTreb.afegirTreball(t12);

            // Guardem al fitxer "treballs.ser" amb el mètode oficial del projecte
            FitxersTreballs.guardarTreballs(llistaTreb);

            System.out.println("Fitxer 'treballs.ser' creat correctament amb 12 treballs:");
            System.out.println(" - 6 ACABATS (T1..T6)");
            System.out.println(" - 2 EN CURS (T7, T8)");
            System.out.println(" - 4 PENDENTS (T9..T12)");

        } catch (Exception e) {
            System.err.println("Error en generar treballs.ser: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static Maquina buscarPrimerTipusMaquina(LlistaMaquines llista, Class<?> tipus, int saltar)
            throws MaquinaNoValidException {
        int trobats = 0;
        for (int i = 0; i < llista.getNumElem(); i++) {
            Maquina m = llista.getMaquina(i);
            if (tipus.isInstance(m)) {
                if (trobats == saltar) return m;
                trobats++;
            }
        }
        return null;
    }

    private static Usuari buscarPrimerTipusUsuari(LlistaUsuaris llista, Class<?> tipus, int saltar)
            throws UsuariNoValidException {
        int trobats = 0;
        for (int i = 0; i < llista.getNumElem(); i++) {
            Usuari u = llista.getUsuari(i);
            if (tipus.isInstance(u)) {
                if (trobats == saltar) return u;
                trobats++;
            }
        }
        return null;
    }
}