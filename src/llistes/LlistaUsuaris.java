package llistes;

import dades.*;
import excepcions.*;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class LlistaUsuaris {
    
    private static final int MIDA_STANDARD = 50;
    private static final String SEPARADOR = ";";
    
    private Usuari[] llista;   // llista de dades de màquines
    private int num_elem;       // punter al final de la llista


    /**
     * Constructor de llista d'usuaris
     */
    public LlistaUsuaris(){
        llista = new Usuari[MIDA_STANDARD];
        num_elem = 0;   
    }
    
    /**
     * Constructor de llista d'usuaris'
     * @param mida indica la mida de la llista
     */
    public LlistaUsuaris(int mida){
        llista = new Usuari[mida];
        num_elem = 0;   
    }

    /**
     * Retorna el nombre d'elements dins la llista
     * @return nombre d'elements enregistrats a la llista
     */
    public int getNumElem(){
        return num_elem;
    }

   /**
     * Permet obtenir l'Nessim element de la llista de usuaris
     * @param index rep posicio de les dades que es vol consultar
     * @return retorna les dades
     */
    public Usuari getUsuari(int index) throws UsuariNoValidException{
        if(index>=0 && index<num_elem){
            return llista[index];
        }
        else{
            throw new UsuariNoValidException("No hi ha cap usuari que correspon.\n"); 
        }
    }

    /**
     * Afegeix una usuari nou a la llista
     * @param nou usuari
     */
    public void afegirUsuari(Usuari nova) throws UsuariNoValidException{
    int i=0;

    if (nova == null){
        throw new UsuariNoValidException("No hi ha cap usuari que correspon.\n"); 
    }else{
        if (llistaPlena()) {
            ampliarCapacitat();
        }

        if((trobarUsuari(nova.getAlias()))==-1){
            i=0;

            while((i<num_elem)&&(llista[i].getAlias().compareTo(nova.getAlias())<0)){         //ordenar llista segons el codi
                i++;
            }
        }

        for (int j = num_elem; j > i; j--) {       //desplaçar elements
            llista[j] = llista[j - 1];
        }

        llista[i] = nova; //.copia();
        num_elem++;
        }
    
    }

    
    /**
     * Escriu les dades de un tipus d'usuari especific
     * @param tipus: 0=tot, 1=estudiants, 2=investigador i 3=empresa
     * @return llista de dades en format text segons el tipus triat
     */
    public String mostrarDadesUsuaris(int tipus){
        String aux = "LLISTA D'USUARIS, amb elements: " + num_elem + " i mida maxima: "+llista.length+"\n";
        
        switch (tipus){
            case 0:	
                for (int i=0; i<num_elem; i++){
                    aux = aux + "\nIndex: "+i+" "+llista[i];
                }
                break;

            case 1:
                for (int i=0; i<num_elem; i++){
                    if(llista[i] instanceof Estudiant){
                        aux = aux + "\nIndex: "+i+" "+llista[i];
                    }     
                }
                break;

            case 2:
                for (int i=0; i<num_elem; i++){
                    if(llista[i] instanceof Investigador){
                        aux = aux + "\nIndex: "+i+" "+llista[i];
                    }     
                }
                break;

            case 3:
                for (int i=0; i<num_elem; i++){
                    if(llista[i] instanceof Empresa){
                        aux = aux + "\nIndex: "+i+" "+llista[i];
                    }     
                }
                break;
        }
        
        return aux;
    }

    /**
     * Mostra les dades d'un usuari segons el seu alias
     * @param alias de l'usuari que es vol tractar
     * @return dades de l'usuari
     */
    public String mostrarUsuari(String alias) throws UsuariNoValidException{
        String aux = null;

        int index = trobarUsuari(alias);
        if(index != -1){                     
            aux = "USUARI: " +llista[index]+"\n";
        }else{
            throw new UsuariNoValidException("No s'ha pogut trobar l'usuari.\n");
        }
              
        return aux;
    }

    /**
     * Mostra el usuari d'un tipus que més hores ha fet servir les màquines
     * @param alias de l'usuari que es vol tractar
     * @return dades de l'usuari
     */
    /*public Usuari mesHores(int tipus){
        Usuari max = null;
        
        FORMA PART DEL MAIN??
              
        return max;
    }*/


    /*------------------------------------- PRIVATES ----------------------------------------------- */

    /**
     * Comprova si la mida de la llista és igual al nombre d'elements
     * @return si la llista està plena
     */
    private boolean llistaPlena(){
        return (llista.length==num_elem);
    }

    /**
     * Comprova si hi ha un usuari a la llista amb el alias
     * @param alias de l'usuari a tractar
     * @return index de la posicio de l'usuari
     */
    private int trobarUsuari(String alias){
        int i = 0;
        boolean trobat = false;

        while(i<num_elem && !trobat){
            if(llista[i].getAlias().equalsIgnoreCase(alias)){
                trobat = true;
            }
            else{i++;}
        }
        if (!trobat){i=-1;}                 
        
        return i;
    }

    /**
     * Amplia la capacitat d'una llista d'usuaris al doble
     */
    private void ampliarCapacitat(){
        Usuari[] nova = new Usuari[llista.length * 2];      //augmenta la capacitat al doble
        
        for (int i = 0; i < num_elem; i++) {
            nova[i] = llista[i];
        }
        
        llista = nova;
    }

    /**
     * Metode que llegeix el fitxer de text de usuaris i retorna una llistaUsuaris nova
     * 
     * @param rutaFitxer cami del fitxer de text
     * @return llistaUsuaris inicialitzada amb les dades del fitxer
     * @throws IOException 
     */
    public static LlistaUsuaris carregarFitxerText(String rutaFitxer) throws IOException {
        LlistaUsuaris novaLlista = new LlistaUsuaris();

        try (BufferedReader br = new BufferedReader(new FileReader(rutaFitxer))) {
            String linia;
            int numLinia = 0;

            while ((linia = br.readLine()) != null) {
                numLinia++;
                linia = linia.trim();

                if (!linia.isEmpty()) {
                    try {
                        Usuari u = parsejarLiniaUsuari(linia, numLinia);
                        novaLlista.afegirUsuari(u);
                    } catch (UsuariNoValidException e) {
                        System.err.println("Avís a la línia " + numLinia + " del fitxer d'usuaris: " + e.getMessage());
                    } catch (NumberFormatException e) {
                        System.err.println("Error de format numèric a la línia " + numLinia + ": " + e.getMessage());
                    }
                }
            }
        } catch (FileNotFoundException e) {
            throw new FileNotFoundException("No s'ha trobat el fitxer d'usuaris a la ruta: " + rutaFitxer);
        }

        return novaLlista;
    }


    /**
     * Metode que aguarda tots els usuaris de la llista en n fitxer de text, sobreescriu el contingut anterior
     * 
     * @param rutaFitxer cami del fitxer de sortida
     * @throws IOException
     */
    public void guardarFitxerText(String rutaFitxer) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(rutaFitxer, false))) {
            for (int i = 0; i < num_elem; i++) {
                String linia = formatarLiniaUsuari(llista[i]);
                if (linia != null) {
                    bw.write(linia);
                    bw.newLine();
                }
            }
        }
    }


    /**
     * Metode que converteix una linia del fitxer de text en un Objecte Estudiant, Investigador o Empresa
     * 
     * @param linia linia llegida del fitxer separda per ';'
     * @param numLinia numero de linia 
     * @return nova instancia de la subclasse d'usuari corresponent
     * @throws UsuariNoValidException
     * @throws NumberFormatException
     */
    private static Usuari parsejarLiniaUsuari(String linia, int numLinia)
            throws UsuariNoValidException, NumberFormatException {

        String[] camps = linia.split(SEPARADOR);

        if (camps.length < 6) {
            throw new UsuariNoValidException("Falten camps a la línia " + numLinia + " (s'esperaven 6 atributs).");
        }

        String tipus = camps[0].trim().toUpperCase();
        String alias = camps[1].trim();
        String nom = camps[2].trim();
        String correu = camps[3].trim();

        Usuari usuariCreat = null;

        if (tipus.equals("ESTUDIANT")) {
            String ensenyament = camps[4].trim();
            int anyInici = Integer.parseInt(camps[5].trim());
            usuariCreat = new Estudiant(alias, nom, correu, ensenyament, anyInici);

        } else if (tipus.equals("INVESTIGADOR")) {
            String departament = camps[4].trim();
            String codiProjecte = camps[5].trim();
            usuariCreat = new Investigador(alias, nom, correu, departament, codiProjecte);

        } else if (tipus.equals("EMPRESA")) {
            String cif = camps[4].trim();
            String personaContacte = camps[5].trim();
            usuariCreat = new Empresa(alias, nom, correu, cif, personaContacte);

        } else {
            throw new UsuariNoValidException("Tipus d'usuari desconegut '" + tipus + "' a la línia " + numLinia);
        }

        return usuariCreat;
    }


    /**
     * Metode que converteix un objecte Usuari en una linia de text amb els seus atributs
     * 
     * @param u objecte usuari a formatar
     * @return cadena que s'escriura al fitxer 
     */
    private static String formatarLiniaUsuari(Usuari u) {
        String linia = null;

        if (u instanceof Estudiant) {
            Estudiant est = (Estudiant) u;
            linia = "ESTUDIANT" + SEPARADOR
                    + est.getAlias() + SEPARADOR
                    + est.getNom() + SEPARADOR
                    + est.getCorreu() + SEPARADOR
                    + est.getEnsenyament() + SEPARADOR
                    + est.getAnyInici();

        } else if (u instanceof Investigador) {
            Investigador inv = (Investigador) u;
            linia = "INVESTIGADOR" + SEPARADOR
                    + inv.getAlias() + SEPARADOR
                    + inv.getNom() + SEPARADOR
                    + inv.getCorreu() + SEPARADOR
                    + inv.getDepartament() + SEPARADOR
                    + inv.getCodiProjecte();

        } else if (u instanceof Empresa) {
            Empresa emp = (Empresa) u;
            linia = "EMPRESA" + SEPARADOR
                    + emp.getAlias() + SEPARADOR
                    + emp.getNom() + SEPARADOR
                    + emp.getCorreu() + SEPARADOR
                    + emp.getCif() + SEPARADOR
                    + emp.getPersonaContacte();
        }

        return linia;
    }
}