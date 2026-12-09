package dades;




public class MaquinaResina extends Maquina{
   private double capacitat;
   private int resolucio;
   private static final double PREU_HORA = 2.5;
   private static final double PREU_GRAM = 0.15;
   private static final double MAX_HORES = 12;


   //quantitat de resina no pot superar la capacitat del tanc


   //CONSTRUCTOR
   public MaquinaResina(int codi, String model, int laboratori, double cap, int res){
       super(codi, model, laboratori);
      
       if(cap<=0||res<=0){
           throw new IllegalArgumentException("Tots els paràmetres han de ser positius\n");
       }
      
       capacitat=cap;
       resolucio=res;
   }


   public MaquinaResina(){
       super();
       capacitat=0;
       resolucio=0;
   }


   /**
    * Getters -> Obtenim el contingut d'atributs (no accessibles)
    * @return
    */
   public double getCapacitat(){
       return this.capacitat;
   }
   public double getResolucio(){
       return this.resolucio;
   }


   /**
    * Setters -> Determinem el contingut d'atributs (no accessibles)
    * @return
    */
   public void setCapacitat(int cap){
        if(cap<=0){
            throw new IllegalArgumentException("La capacitat ha de tenir un valor positiu");
        }
        capacitat=cap;
   }
   public void setResolucio(int res){
        if(res<=0){
            throw new IllegalArgumentException("La resolucio ha de tenir un valor positiu");
        }
        resolucio=res;
   }




   //CREA COPIA
   public MaquinaResina creaCopiaMaquina(){
       return new MaquinaResina(this.getCodi(), this.getModel(), this.getLaboratori(), this.capacitat, this.resolucio);
   }


   //TO STRING
   public String toString(){
       return (super.toString()+"\n\tCapacitat: "+capacitat+"\n\tResolucio: "+resolucio);
   }


   //SON IGUALS
   //comparem codi? Atributs??


   //COST
   @Override
   public double calcularCostMaquina(double hores, double material){
       if(hores>MAX_HORES){
           throw new IllegalArgumentException("màxim d'hores = 12\n");
       }
       if(material>capacitat){
           throw new IllegalArgumentException("capacitat màxima:"+capacitat+"\n");
       }
       return hores*PREU_HORA+material*PREU_GRAM;
   }


}

