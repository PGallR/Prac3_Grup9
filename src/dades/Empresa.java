package dades;
import excepcions.UsuariNoValidException;

/**
 * Classe que representa una empresa externa.
 */
public class Empresa extends Usuari {

    private String cif;
    private String personaContacte;
    private static final long serialVersionUID = 1L;

    
    private static final int MAX_TREBALLS = 3;

    /**
     * Constructor complet de la classe
     *
     * @param alias alies identificador unic de l'empresa
     * @param nom nom comercial de l'empresa.
     * @param correu adreça de correu electrònic de contacte
     * @param cif codi d'identificacio fiscal (CIF) de l'empresa
     * @param personaContacte Nom de la persona de contacte responsable
     * @throws UsuariNoValidException Si alguna de les dades comunes es invalida, o si cif o personaContacte son nuls
     */
    public Empresa(String alias, String nom, String correu,
                   String cif, String personaContacte)   
                   throws UsuariNoValidException {


        super(alias, nom, correu);

        if (cif == null || cif.trim().isEmpty()) {
        throw new UsuariNoValidException("El CIF no pot estar buit.");
        }

        if (personaContacte == null || personaContacte.trim().isEmpty()) {
         throw new UsuariNoValidException("La persona de contacte no pot estar buida.");
        }

        this.cif = cif;
        this.personaContacte = personaContacte;

    }

    /**
     * Obte el CIF de l'empresa
     *
     * @return CIF de l'empresa
     */
    public String getCif() {
        return cif;
    }

    /**
     * Obte el nom de la persona de contacte de l'empresa
     *
     * @return Persona de contacte
     */
    public String getPersonaContacte() {
        return personaContacte;
    }

    /**
     * Calcula l'import final que ha de pagar l'empresa aplicant un recàrrec del 30% sobre el cost d'ús
     *
     * @param costUs Cost base d'ús de la màquina en euros
     * @return import final amb el recarrec aplicat
     */
    @Override
    public double calcularImport(double costUs) {

        double importFinal;

        importFinal = costUs * 1.30;

        return importFinal;
    }

    /**
     * Retorna el nombre màxim de treballs pendents o en curs que pot tenir simultàniament una empresa (3 treballs)
     *
     * @return Nombre màxim de treballs pendents
     */
    @Override
    public int getMaxTreballsPendents() {
        return MAX_TREBALLS;
    }

    /**
     * Crea i retorna una còpia exacta de la instància actual d'Empresa
     *
     * @return Nova instància d'Empresa amb les mateixes dades
     * @throws UsuariNoValidException Si es produeix un error de validació en crear la còpia
     */
    @Override
    public Empresa copia() throws UsuariNoValidException {

        return new Empresa(getAlias(), getNom(), getCorreu(),
                        cif, personaContacte);
    }

    /**
     * Retorna una cadena de text amb tota la informació de l'empresa
     *
     * @return Representació textual de l'empresa
     */
    @Override
    public String toString() {
        return super.toString()
                + ", CIF: " + cif
                + ", persona de contacte: " + personaContacte;
    }
}