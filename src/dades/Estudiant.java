package dades;
import excepcions.UsuariNoValidException;


/**
 * Classe que representa un usuari de tipus Estudiant
 */
public class Estudiant extends Usuari {

    private String ensenyament;
    private int anyInici;

    private static final int MAX_TREBALLS = 2;
    private static final long serialVersionUID = 1L;

    /**
     * Constructor complet de la classe Estudiant
     *
     * @param alias       Àlies identificador únic de l'estudiant
     * @param nom         Nom complet de l'estudiant
     * @param correu      Adreça de correu electrònic institucional
     * @param ensenyament Nom de l'ensenyament en què està matriculat
     * @param anyInici    Any d'inici dels estudis
     * @throws UsuariNoValidException Si alguna dada comuna és invàlida, o si l'ensenyament és nul o buit, o l'any d'inici no es positiu
     */
    public Estudiant(String alias, String nom, String correu,
                     String ensenyament, int anyInici) 
                     throws UsuariNoValidException {

        super(alias, nom, correu);

        if (ensenyament == null || ensenyament.trim().isEmpty()) {
        throw new UsuariNoValidException("L'ensenyament no pot estar buit.");
}

         if (anyInici <= 0) {
        throw new UsuariNoValidException("L'any d'inici ha de ser positiu.");
        }


        this.ensenyament = ensenyament;
        this.anyInici = anyInici;
    }

    /**
     * Retorna l'ensenyament de l'estudiant.
     *
     * @return Nom de l'ensenyament.
     */
    public String getEnsenyament() {
        return ensenyament;
    }

    /**
     * Retorna l'any d'inici dels estudis.
     *
     * @return Any d'inici dels estudis.
     */
    public int getAnyInici() {
        return anyInici;
    }


    /**
     * Calcula l'import final que ha de pagar l'estudiant aplicant un descompte del 50% sobre el cost d'ús
     *
     * @param costUs Cost base d'ús de la màquina
     * @return Import final amb el descompte aplicat
     */
    @Override
    public double calcularImport(double costUs) {

        double importFinal;

        importFinal = costUs * 0.50;

        return importFinal;
    }


    /**
     * Un estudiant pot tenir com a màxim 2 treballs pendents
     * @return Nombre màxim de treballs pendents.
     */
    @Override
    public int getMaxTreballsPendents() {
        return MAX_TREBALLS;
    }


    /**
     * Retorna una còpia de l'estudiant.
     *
     * @return còpia de l'estudiant
     */
    @Override
    public Estudiant copia() throws UsuariNoValidException {

        return new Estudiant(getAlias(), getNom(), getCorreu(),
                            ensenyament, anyInici);
    }


    /**
     * Retorna una cadena de text amb tota la informació de l'estudiant
     *
     * @return Representació textual de l'estudiant
     */
    @Override
    public String toString() {
        return super.toString() + ", ensenyament: " + ensenyament + ", any d'inici: " + anyInici;
    }
}