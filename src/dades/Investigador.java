package dades;
import excepcions.UsuariNoValidException;

/**
 * Classe que representa un usuari investigador.
 */
public class Investigador extends Usuari {

    private String departament;
    private String codiProjecte;

    private static final int MAX_TREBALLS = 5;


    /**
     * Constructor complet de la classe Investigador
     *
     * @param alias        Àlies identificador únic de l'investigador
     * @param nom          Nom complet de l'investigador
     * @param correu       Adreça de correu electrònic institucional
     * @param departament  Nom del departament al qual pertany
     * @param codiProjecte Codi del projecte de recerca al qual s'imputen les despeses
     * @throws UsuariNoValidException Si alguna dada comuna és invàlida, o si el departament o el codi del projecte son nuls
     */
    public Investigador(String alias, String nom, String correu,
                        String departament, String codiProjecte)  
                        throws UsuariNoValidException {

        super(alias, nom, correu);

        if (departament == null) {
        throw new UsuariNoValidException("El departament no pot estar buit.");
        }

        if (codiProjecte == null) {
        throw new UsuariNoValidException("El codi del projecte no pot estar buit.");
        }

        this.departament = departament;
        this.codiProjecte = codiProjecte;
    }


    /**
     * Obte el nom del departament de l'investigador
     *
     * @return Departament de l'investigador
     */
    public String getDepartament() {
        return departament;
    }


    /**
     * Obte el codi del projecte de recerca de l'investigador
     *
     * @return Codi del projecte
     */
    public String getCodiProjecte() {
        return codiProjecte;
    }


    /**
     * L'investigador paga el cost d'ús sense descompte
     */
    @Override
    public double calcularImport(double costUs) {

        double importFinal;
        importFinal = costUs;

        return importFinal;
    }


    /**
     * Un investigador pot tenir com a màxim 5 treballs pendents
     */
    @Override
    public int getMaxTreballsPendents() {
        return MAX_TREBALLS;
    }

    /**
     * Retorna una còpia de l'investigador
     *
     * @return còpia de l'investigador
     */
    @Override
    public Investigador copia() throws UsuariNoValidException {


        return new Investigador(getAlias(), getNom(), getCorreu(),
                                departament, codiProjecte);
    }

    /**
     * Retorna una cadena de text amb tota la informacio de l'investigador
     *
     * @return Representació textual de l'investigador
     */
    @Override
    public String toString() {
        return super.toString()
                + ", departament: " + departament
                + ", projecte: " + codiProjecte;
    }
}