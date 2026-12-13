package dades;

import java.io.Serializable;

import excepcions.*;
import extras.Data;

/**
 * Representa un treball enviat a una màquina del taller de fabricació digital.
 * Emmagatzema la informació del sol·licitant, la màquina assignada, el material,
 * la durada, les dates de sol·licitud i finalització, i el seu estat d'execució.
 * Implementa Serializable per a la seva persistència en fitxer binari.
 */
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

    /**
     * Constructor complet de la classe {@code Treball}. Inicialitza el treball en estat "pendent"
     * i valida que tots els paràmetres i límits de la màquina siguin correctes.
     *
     * @param codi              Codi identificador únic del treball.
     * @param maquina           Màquina del taller on s'executarà el treball.
     * @param usuari            Usuari que realitza la sol·licitud.
     * @param material          Tipus de material ("filament", "resina" o "cap").
     * @param dataSolicitud     Data i hora en què es registra la sol·licitud.
     * @param duradaH           Durada estimada del treball en hores.
     * @param quantitatMaterial Quantitat de material necessari (grams, ml o 0).
     * @throws TreballNoValidException Si algun paràmetre és nul, fora de rang o incompatible amb la màquina.
     */
    public Treball(String codi, Maquina maquina, Usuari usuari, String material, 
                    Data dataSolicitud, double duradaH, double quantitatMaterial) throws TreballNoValidException {
        
        if (codi == null || codi.trim().isEmpty()) {
            throw new TreballNoValidException("El codi del treball no pot estar buit.");
        }

        if (maquina == null || usuari == null) {
            throw new TreballNoValidException("El treball ha de tenir una màquina i un usuari assignats.");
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
     * Mètode intern que comprova que el material, la durada màxima i la quantitat de material
     * siguin compatibles amb el tipus de màquina assignada.
     *
     * @param m         Màquina assignada al treball.
     * @param mat       Nom del material en minúscules.
     * @param hores     Durada del treball en hores.
     * @param quantitat Quantitat de material sol·licitada.
     * @throws TreballNoValidException Si s'incompleix alguna restricció pròpia del tipus de màquina.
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

    /**
     * Canvia l'estat del treball de "pendent" a "en curs".
     *
     * @throws OperacioTreballNoPermesaException Si el treball no es troba en estat "pendent".
     */
    public void iniciarTreball() throws OperacioTreballNoPermesaException {
        if (!this.estat.equals(ESTAT_PENDENT)) {
            throw new OperacioTreballNoPermesaException("Nomes es pot iniciar un treball que estigui pendent. Estat actual: " + this.estat);
        }
        this.estat = ESTAT_EN_CURS;
    }

    /**
     * Canvia l'estat del treball d'"en curs" a "acabat" i registra la seva data i hora de finalització.
     *
     * @param dataFi Data i hora en què s'ha finalitzat el treball.
     * @throws OperacioTreballNoPermesaException Si el treball no està "en curs" o {@code dataFi} és nul·la o anterior a la sol·licitud.
     */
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

    /**
     * Calcula l'import econòmic final que ha de pagar l'usuari pel treball,
     * combinant el cost d'ús de la màquina amb el descompte o recàrrec del tipus d'usuari.
     *
     * @return Import final del treball en euros (€).
     */
    public double calcularImportFinal() {
        double costUs = maquina.calcularCostMaquina(duradaH, quantitatMaterial);
        return usuari.calcularImport(costUs);
    }

    /**
     * Calcula quants dies han passat des de la data de sol·licitud del treball fins a la data actual indicada.
     *
     * @param dataActual Data i hora actual simulada del taller.
     * @return Nombre de dies d'espera transcorreguts, o {@code 0} si la data és nul·la o anterior.
     */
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

    /**
     * Obté el codi identificador del treball.
     *
     * @return Codi del treball.
     */
    public String getCodi() {
        return codi;
    }

    /**
     * Obté la màquina assignada al treball.
     *
     * @return Objecte {@code Maquina} associat al treball.
     */
    public Maquina getMaquina() {
        return maquina;
    }

    /**
     * Obté l'usuari que ha sol·licitat el treball.
     *
     * @return Objecte {@code Usuari} sol·licitant.
     */
    public Usuari getUsuari() {
        return usuari;
    }

    /**
     * Obté el tipus de material utilitzat en el treball.
     *
     * @return Tipus de material ("filament", "resina" o "cap").
     */
    public String getMaterial() {
        return material;
    }

    /**
     * Obté una còpia de la data i hora en què es va sol·licitar el treball.
     *
     * @return Còpia de {@code dataSolicitud}.
     */
    public Data getDataSolicitud() {
        return dataSolicitud.copia();
    }

    /**
     * Obté la durada estimada del treball en hores.
     *
     * @return Durada en hores.
     */
    public double getDuradaHores() {
        return duradaH;
    }

    /**
     * Obté la quantitat de material emprada en el treball.
     *
     * @return Quantitat de material (grams de filament, ml de resina o 0).
     */
    public double getQuantitatMaterial() {
        return quantitatMaterial;
    }

    /**
     * Obté l'estat actual del treball.
     *
     * @return Estat del treball ("pendent", "en curs" o "acabat").
     */
    public String getEstat() {
        return estat;
    }

    /**
     * Obté una còpia de la data i hora de finalització del treball.
     *
     * @return Còpia de {@code dataFinalitzacio}, o {@code null} si el treball encara no ha acabat.
     */
    public Data getDataFinalitzacio() {
        Data copiaData = null;
        if (dataFinalitzacio != null) {
            copiaData = dataFinalitzacio.copia();
        }
        return copiaData;
    }

    /**
     * Retorna una cadena de text descriptiva amb totes les dades rellevants del treball.
     *
     * @return Representació textual del treball.
     */
    @Override 
    public String toString() {
        String infoFi = "";
        if (dataFinalitzacio != null) {
            infoFi = " Finalitzat: " + dataFinalitzacio.toString();
        }

        return "Treball [" + codi + "]  - Maquina: " + maquina.getCodi() + 
                " \n| Usuari: " + usuari.getAlias() + 
                " \n| Material: " + material + " (" + quantitatMaterial + ") " +
                " \n| Durada: " + duradaH + "h " + 
                " \n| Sol·licitat: " + dataSolicitud.toString() + 
                " \n| Estat: " + estat.toUpperCase() + infoFi;
    }
}