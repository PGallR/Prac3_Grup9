package dades;

import java.io.Serializable;

import excepcions.*;
import extras.Data;

public class Treball implements Serializable {
    
    public static final String MATERIAL_FILAMENT = "filament";
    public static final String MATERIAL_RESINA = "resina";
    public static final String MATERIAL_CAP = "cap";

    public static final String ESTAT_PENDENT = "pendent";
    public static final String ESTAT_EN_CURS = "en curs";
    public static final String ESTAT_ACABAT = "acabat";

    private String codi;
    private String material;
    private String estat;
    private Data dataSolicitud;
    private Data dataFinalitzacio;
    private double duradaH;
    private double quantitatMaterial;
    private Maquina maquina;
    private Usuari usuari;

    public Treball(String codi, Maquina maquina, Usuari usuari, String material, 
                    Data dataSolicitud, double duradaH, double quantitatMaterial) throws TreballNoValidException {
        
        if (codi == null || codi.trim().isEmpty()) {
            throw new TreballNoValidException("El treball ha de tenir una màquina i un usuari assignats.");
        }

        if (maquina == null || usuari == null) {
            throw new TreballNoValidException("El codi del treball no pot estar buit.");
        }

        if (material == null || (!material.equalsIgnoreCase(MATERIAL_FILAMENT)
                && !material.equalsIgnoreCase(MATERIAL_RESINA)
                && !material.equalsIgnoreCase(MATERIAL_CAP))) {
            throw new TreballNoValidException("Tipus de material no vàlid: " + material);
        }

        if (dataSolicitud == null) {
            throw new TreballNoValidException("La data de sol·licitud no pot ser nul·la.");
        }

        if (duradaH <= 0) {
            throw new TreballNoValidException("La durada del treball ha de ser superior a 0 hores.");
        }

        if (quantitatMaterial < 0) {
            throw new TreballNoValidException("La quantitat de material no pot ser negativa.");
        }

        validarCompatibilitatMaquina(maquina, material.toLowerCase(), duradaH, quantitatMaterial);

        this.codi = codi;
        this.maquina = maquina;
        this.usuari = usuari;
        this.material = material;
        this.dataSolicitud = dataSolicitud;
        this.duradaH = duradaH;
        this.quantitatMaterial = quantitatMaterial;
        this.estat = ESTAT_PENDENT;
        this.dataFinalitzacio = null;

    }


    /**
     * Metode que comprova que el material, la durada maxima i la quantitat siguin compatibles amb el tipus de maquina
     * @param m
     * @param mat
     * @param hores
     * @param quantitat
     * @throws TreballNoValidException
     */
    private void validarCompatibilitatMaquina(Maquina m, String mat, double hores, double quantitat)
            throws TreballNoValidException {
        if (m instanceof MaquinaFilament) {
            if (!mat.equals(MATERIAL_FILAMENT)) {
                throw new TreballNoValidException("Una impressora de filament nomes admet filament");
            }
            if (hores > 24) {
                throw new TreballNoValidException("La durada màxima en impressora de filament es de 24h");
            }
            if (quantitat <= 0) {
                throw new TreballNoValidException("Cal indicar una quantitat de filament superior a 0g");
            }
        } else if (m instanceof MaquinaResina) {
            MaquinaResina mr = (MaquinaResina) m;
            if (!mat.equals(MATERIAL_RESINA)) {
                throw new TreballNoValidException("Una impressora de resina només admet resina.");
            }
            if (hores > 12) {
                throw new TreballNoValidException("La durada màxima en impressora de resina és de 12 hores.");
            }
            if (quantitat <= 0) {
                throw new TreballNoValidException("Cal indicar una quantitat de resina superior a 0 ml.");
            }
            if (quantitat > mr.getCapacitat()) {
                throw new TreballNoValidException(
                        "La quantitat de resina (" + quantitat + " ml) supera la capacitat del tanc ("
                        + mr.getCapacitat() + " ml).");
            }
        } else if (m instanceof MaquinaLaser) {
            if (!mat.equals(MATERIAL_CAP)) {
                throw new TreballNoValidException("Una talladora laser no utilitza material del taller (ha de ser 'cap')");
            }
            if (hores > 2) {
                throw new TreballNoValidException("La durada màxima en talladora làser es de 2 hores");
            }
            if (quantitat != 0) {
                throw new TreballNoValidException("La quantitat de material en talladora laser ha de ser 0");
            }
        }
    }


    public void iniciarTreball() throws OperacioTreballNoPermesaException {
        if (!this.estat.equals(ESTAT_PENDENT)) {
            throw new OperacioTreballNoPermesaException("Nomes es pot iniciar un treball que estigui pendent. Estat actual: " + this.estat);
        }
        this.estat = ESTAT_EN_CURS;
    }

    public void finalitzarTreball(Data dataFi) throws OperacioTreballNoPermesaException {
        if (!this.estat.equals(ESTAT_EN_CURS)) {
            throw new OperacioTreballNoPermesaException("Nomes es pot finalitzar un treball que estigui en curs. Estat actual: " + this.estat);
        }
        if (dataFi == null || dataFi.esDataInferior(this.dataSolicitud)) {
            throw new OperacioTreballNoPermesaException("La data de finalitzacio no pot s er anterior a la data de sol·licitud");
        }

        this.estat = ESTAT_ACABAT;
        this.dataFinalitzacio = dataFi.copia();
    }

    public double calcularImportFinal() {
        double costUs = maquina.calcularCostMaquina(duradaH, quantitatMaterial);
        return usuari.calcularImport(costUs);
    }


    public int calcularDiesEspera(Data dataActual) {
        int diesEspera = 0;
        if (dataActual != null) {
            try {
                int dies = this.dataSolicitud.numDiesAData(dataActual);
                if (dies > 0) {
                    diesEspera = dies;
                }
            } catch (ValorInexistent e) {
            diesEspera = 0;
            }
        }
        return diesEspera;
    }
     
    // Getters

    public String getCodi() {
        return codi;
    }

    public Maquina getMaquina() {
        return maquina;
    }

    public Usuari getUsuari() {
        return usuari;
    }

    public String getMaterial() {
        return material;
    }

    public Data getDataSolicitud() {
        return dataSolicitud.copia();
    }

    public double getDuradaHores() {
        return duradaH;
    }

    public double getQuantitatMaterial() {
        return quantitatMaterial;
    }

    public String getEstat() {
        return estat;
    }

    public Data getDataFinalitzacio() {
        Data copiaData = null;
        if (dataFinalitzacio != null) {
            copiaData = dataFinalitzacio.copia();
        }
        return copiaData;
    }

    @Override 
    public String toString() {
        String infoFi = "";
        if (dataFinalitzacio != null) {
            infoFi = " Finalitzat: " + dataFinalitzacio.toString();
        }

        return "Treball [" + codi + "]  - Maquina: " + maquina.getCodi() + 
                " | Usuari: " + usuari.getAlias() + 
                " | Material: " + material + " (" + quantitatMaterial + ") " +
                " | Durada: " + duradaH + "h " + 
                " | Sol·licitat: " + dataSolicitud.toString() + 
                " | Estat: " + estat.toUpperCase() + infoFi;
    }
} 


