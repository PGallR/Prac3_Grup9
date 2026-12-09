package dades;
import excepcions.UsuariNoValidException;

/**
 * Classe que representa una empresa externa.
 */
public class Empresa extends Usuari {

    private String cif;
    private String personaContacte;


    public Empresa(String alias, String nom, String correu,
                   String cif, String personaContacte)   
                   throws UsuariNoValidException {


        super(alias, nom, correu);

        if (cif == null) {
        throw new UsuariNoValidException("El CIF no pot estar buit.");
        }

         if (personaContacte == null) {
        throw new UsuariNoValidException("La persona de contacte no pot estar buida.");
        }
        this.cif = cif;
        this.personaContacte = personaContacte;

    }


    public String getCif() {
        return cif;
    }


    public String getPersonaContacte() {
        return personaContacte;
    }


    /**
     * Aplica un recàrrec del 30% sobre el cost d'ús.
     */
    @Override
    public double calcularImport(double costUs) {

        double importFinal;

        importFinal = costUs * 1.30;

        return importFinal;
    }


    /**
     * Una empresa pot tenir com a màxim 3 treballs pendents.
     */
    @Override
    public int getMaxTreballsPendents() {
        return 3;
    }

    /**
     * Retorna una còpia de l'empresa.
     *
     * @return còpia de l'empresa
     */
    @Override
    public Empresa copia() throws UsuariNoValidException {

        return new Empresa(getAlias(), getNom(), getCorreu(),
                        cif, personaContacte);
    }

    @Override
    public String toString() {
        return super.toString()
                + ", CIF: " + cif
                + ", persona de contacte: " + personaContacte;
    }
}