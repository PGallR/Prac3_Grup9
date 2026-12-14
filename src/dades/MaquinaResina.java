package dades;

/**
 * Classe que representa una impressora 3D de resina
 * Hereta de Maquina i incorpora la capacitat del tanc i la resolució d'impressio
 */
public class MaquinaResina extends Maquina{
   private double capacitat;
   private int resolucio;
   private static final double PREU_HORA = 2.5;
   private static final double PREU_GRAM = 0.15;
   private static final double MAX_HORES = 12;


   //quantitat de resina no pot superar la capacitat del tanc


   /**
    * Constructor complet de la classe MaquinaResina
    *
    * @param codi       Codi identificador únic de la màquina
    * @param model      Model de la impressora de resina
    * @param laboratori Número del laboratori on es troba
    * @param cap        Capacitat max del tanc de resina en ml
    * @param res        Resolució d'impressió en micres
    * @throws IllegalArgumentException Si la capacitat o la resolució no son positives
    */
   public MaquinaResina(int codi, String model, int laboratori, double cap, int res){
       super(codi, model, laboratori);
      
       if(cap<=0||res<=0){
           throw new IllegalArgumentException("Tots els paràmetres han de ser positius\n");
       }
      
       capacitat=cap;
       resolucio=res;
   }

   /**
    * Constructor per defecte de la classe MaquinaResina
    */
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

   /**
    * Obte la resolució d'impressió de la màquina
    *
    * @return Resolució en micres.
    */
   public int getResolucio(){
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

   /**
    * Estableix una nova resolució d'impressio
    *
    * @param res Nova resolució en micres
    * @throws IllegalArgumentException Si la resolució no és positiva
    */
   public void setResolucio(int res){
        if(res<=0){
            throw new IllegalArgumentException("La resolucio ha de tenir un valor positiu");
        }
        resolucio=res;
   }




   /**
    * Crea i retorna una còpia exacta de la impressora de resina
    *
    * @return Nova instància de maquinaResina amb les mateixes dades
    */
   public MaquinaResina creaCopiaMaquina(){
       return new MaquinaResina(this.getCodi(), this.getModel(), this.getLaboratori(), this.capacitat, this.resolucio);
   }


   /**
    * Retorna una cadena de text amb tota la informació de la impressora de resina
    *
    * @return Representació textual de la maquina
    */
   public String toString(){
       return (super.toString()+"\nCapacitat: "+capacitat+"\nResolucio: "+resolucio);
   }


   //SON IGUALS
   //comparem codi? Atributs??


   /**
    * Calcula el cost d'ús de la impressora de resina a partir de les hores i els ml de resina utilitzats
    *
    * @param hores    Durada del treball en hores (max 12h)
    * @param material Quantitat de resina en ml (no pot superar la capacitat del tanc)
    * @return Cost total d'ús en euros
    * @throws IllegalArgumentException Si les hores superen el màxim o el material supera la capacitat del tanc
    */
   @Override
   public double calcularCostMaquina(double hores, double material){
       if(hores>MAX_HORES || hores<=0 || material <=0){
           throw new IllegalArgumentException("màxim d'hores = 12 i hores i material han de ser positius\n");
       }
       if(material>capacitat){
           throw new IllegalArgumentException("capacitat màxima:"+capacitat+"\n");
       }
       return hores*PREU_HORA+material*PREU_GRAM;
   }


}