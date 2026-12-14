package dades;

import java.io.Serializable;

/**
 * Classe abstracta que representa una màquina del taller de fabricació digital.
 * Conté les dades comunes a totes les màquines (codi, model i laboratori)
 * i defineix el mètode abstracte per calcular el cost d'ús.
 */
public abstract class Maquina implements Serializable{

   private static final long serialVersionUID = 1;

   private int codi;   //codi id
   private String model;   //model de la maquina
   private int laboratori; //laboratori

   /**
    * Constructor complet de la classe Maquina.
    *
    * @param codi       Codi identificador únic de la màquina.
    * @param model      Nom o descripció del model de la màquina.
    * @param laboratori Número del laboratori on es troba ubicada.
    * @throws IllegalArgumentException Si el codi o el laboratori són negatius.
    */
   public Maquina(int codi, String model, int laboratori){

       if(codi <0 || laboratori <0){
        throw new IllegalArgumentException("Tots els paràmetres han de ser positius\n");
       }

       this.codi = codi;
       this.model = model;
       this.laboratori = laboratori;
   }

   /**
    * Constructor per defecte de la classe Maquina
    * Inicialitza els atributs amb valors no especificats
    */
   public Maquina(){
       this(0, "No especificat", 0);
   }


   /**
    * Getters -> Obtenim el contingut d'atributs (no accessibles)
    * @return
    */
   public int getCodi(){
       return codi;
   }

   /**
    * Obte el model de la màquina
    *
    * @return Model de la màquina
    */
   public String getModel(){
       return model;
   }

   /**
    * Obte el número del laboratori on es troba la màquina
    *
    * @return Número de laboratori
    */
   public int getLaboratori(){
       return laboratori;
   }
  
    /**
     * Setters -> Determinem el contingut d'atributs (no accessibles)
     * @return
    */
   /*public void setCodi(int codi){
       this.codi=codi;
   }*/

   /**
    * Estableix un nou model per a la màquina
    *
    * @param model Nou model de la màquina.
    */
   public void setModel(String model){
       this.model = model;
   }

   /**
    * Estableix un nou laboratori per a la màquina
    *
    * @param laboratori Nou número de laboratori.
    */
   /*public void setLaboratori(int laboratori){
       this.laboratori=laboratori;
   }*/



   /**   (non-Javadoc)
    * toString retorna el contingut de la Maquina en format text 
    * @see java.lang.Object#toString()
    */
   @Override
   public String toString() {
       return "Màquina:\nCodi=>"+this.codi+"\nModel=>"+this.model+"\nLaboratori=>"+laboratori;
   }



   /**   (non-Javadoc)
    * Crea i retorna una còpia exacta de la màquina
    * @see dades.Maquina#creaCopiaMaquina()
    */
   public abstract Maquina creaCopiaMaquina();

   /**   (non-Javadoc)
    * Calcula el cost d;un treball a partir d'un temps i el preu del material
    * @see dades.Maquina#calcularCostMaquina(double, double)
    */
   public abstract double calcularCostMaquina(double temps, double material);


}