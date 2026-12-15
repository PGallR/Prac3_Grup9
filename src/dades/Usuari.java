package dades;
import excepcions.UsuariNoValidException;
import java.io.Serializable;

/**
 * Classe abstracta que representa un usuari del taller de fabricació digital
 * Guarda la informació comuna de tots els col·lectius (àlies, nom i correu)
 * i defineix els mètodes abstractes per calcular imports i límits de treballs
 */
public abstract class Usuari implements Serializable{

    private static final long serialVersionUID = 1;

    // Atributs comuns
    private String alias; 
    private String nom;
    private String correu;

    
    /**
     * 
     * Constructor de la classe Usuari.
     *
     * @param alias àlies identificador de l'usuari
     * @param nom nom de l'usuari
     * @param correu correu electrònic de l'usuari
     * @throws UsuariNoValidException Si alguna dada és nul·la o buida.
     */
    public Usuari(String alias, String nom, String correu)
        throws UsuariNoValidException {
         if (alias == null || alias.trim().isEmpty()) {
        throw new UsuariNoValidException("L'àlies no pot estar buit.");
    }

    if (nom == null || nom.trim().isEmpty()) {
        throw new UsuariNoValidException("El nom no pot estar buit.");
    }

    if (correu == null || correu.trim().isEmpty()) {
        throw new UsuariNoValidException("El correu no pot estar buit.");
    }

    this.alias = alias;
    this.nom = nom;
    this.correu = correu;
    }

    /**
     * Obte l'àlies identificador de l'usuari
     *
     * @return Àlies de l'usuari.
     */
    public String getAlias() {
        return alias;
    }

    /**
     * Obte el nom complet de l'usuari
     *
     * @return Nom de l'usuari.
     */
    public String getNom() {
        return nom;
    }

    /**
     * Obte l'adreça de correu electrònic de l'usuari
     *
     * @return Correu electrònic de l'usuari
     */
    public String getCorreu() {
        return correu;
    }


    /**
     * 
     * Calcula l'import final que ha de pagar l'usuari
     *
     * @param costUs cost d'ús de la màquina
     * @return import final
     */
    public abstract double calcularImport(double costUs);


    /**
     * Retorna el nombre màxim de treballs pendents que pot tenir l'usuari
     *
     * @return nombre màxim de treballs pendents
     */
    public abstract int getMaxTreballsPendents();

   /**
    * Retorna una còpia de l'usuari
    * @throws UsuariNoValidException Si les dades de la còpia no són vàlides.
    * @return còpia de l'usuari
     */
    public abstract Usuari copia() throws UsuariNoValidException;


    /**
     * Retorna una cadena de text amb les dades bàsiques de l'usuari
     *
     * @return representació textual de l'usuari
     */
    @Override
    public String toString() {
        return "Àlies: " + alias + ", nom: " + nom + ", correu: " + correu;
    }


}