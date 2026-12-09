package dades;

import java.io.Serializable;


public abstract class Maquina implements Serializable{
  

   //EXCEPCIONS


   //1. TRY/CATCH DE ILLEGAL ARGUMENT EXCEPTION
   //2. EXCEPCIO DE LIMIT DE VOLUM PER MAQUINES DE FILAMENT
   //3. I D'AREA PER MAQUINES DE LASER


   private int codi;   //codi id
   private String model;   //model de la maquina
   private int laboratori; //laboratori


   public Maquina(int codi, String model, int laboratori){

       //s'ha de comprovar en una enum que siguin vàlids el model i el laboratori?

       if(codi <0 || laboratori <0){
        throw new IllegalArgumentException("Tots els paràmetres han de ser positius\n");
       }

       this.codi = codi;
       this.model = model;
       this.laboratori = laboratori;
   }


   public Maquina(){
       codi = -1;
       model = "no especificat";
       laboratori = -1;
   }


   /**
    * Getters -> Obtenim el contingut d'atributs (no accessibles)
    * @return
    */
   public int getCodi(){
       return codi;
   }


   public String getModel(){
       return model;
   }


   public int getLaboratori(){
       return laboratori;
   }
  
    /**
    * Setters -> Determinem el contingut d'atributs (no accessibles)
    * @return
    */
   public void setCodi(int codi){
       this.codi=codi;
   }


   public void setModel(String model){
       this.model = model;
   }


   public void setLaboratori(int laboratori){
       this.laboratori=laboratori;
   }



   /**   (non-Javadoc)
    * toString retorna el contingut de la Maquina en format text 
    * @see java.lang.Object#toString()
    */
   @Override
   public String toString() {
       return "Màquina:\n\tCodi=>"+this.codi+"\n\tModel=>"+this.model+"\n\tLaboratori=>"+laboratori;
   }



   //public abstract Maquina creaCopiaMaquina();

   /**   (non-Javadoc)
    * Calcula el cost d;un treball a partir d'un temps i el preu del material
    * @see dades.Maquina#calcularCostMaquina(double, double)
    */
   public abstract double calcularCostMaquina(double temps, double material);




}

