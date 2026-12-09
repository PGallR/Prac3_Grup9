package dades;
import excepcions.UsuariNoValidException;

/**
 * Classe que representa un usuari investigador.
 */
public class Investigador extends Usuari {

    private String departament;
    private String codiProjecte;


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


    public String getDepartament() {
        return departament;
    }


    public String getCodiProjecte() {
        return codiProjecte;
    }


    /**
     * L'investigador paga el cost d'ús sense descompte.
     */
    @Override
    public double calcularImport(double costUs) {

        double importFinal;
        importFinal = costUs;

        return importFinal;
    }


    /**
     * Un investigador pot tenir com a màxim 5 treballs pendents.
     */
    @Override
    public int getMaxTreballsPendents() {
        return 5;
    }

    /**
     * Retorna una còpia de l'investigador.
     *
     * @return còpia de l'investigador
     */
    @Override
    public Investigador copia() throws UsuariNoValidException {


        return new Investigador(getAlias(), getNom(), getCorreu(),
                                departament, codiProjecte);
    }
    @Override
    public String toString() {
        return super.toString()
                + ", departament: " + departament
                + ", projecte: " + codiProjecte;
    }
}