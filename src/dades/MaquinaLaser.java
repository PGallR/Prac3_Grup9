package dades;

/**
 * Classe que representa una talladora làser del taller
 * Hereta de Maquina i incorpora la potència i les dimensions de l'àrea de treball
 */
public class MaquinaLaser extends Maquina{
   private double potencia;
   private double amplada;
   private double profunditat;
   private static final double PREU_HORA = 15;
   private static final double MAX_HORES = 2;


   /**
    * Constructor complet de la classe MaquinaLaser.
    *
    * @param codi       Codi identificador únic de la màquina
    * @param model      Model de la talladora làser
    * @param laboratori Número del laboratori on es troba
    * @param pot        Potència del làser en Watts (W)
    * @param amp        Amplada de l'àrea de treball en mm
    * @param prof       Profunditat de l'àrea de treball en mm
    * @throws IllegalArgumentException Si la potència, l'amplada o la profunditat no son positives
    */
   public MaquinaLaser(int codi, String model, int laboratori, double pot, double amp, double prof){
       super(codi, model, laboratori);
      
       if(pot<=0||amp<=0||prof<=0){
           throw new IllegalArgumentException("Tots els paràmetres han de ser positius\n");
       }
      
       amplada=amp;
       potencia=pot;
       profunditat=prof;
   }

   /**
    * Constructor per defecte de la classe MaquinaLaser
    */
   public MaquinaLaser(){
       super();
       potencia=0;
       amplada=0;
       profunditat=0;
   }


   /**
    * Getters -> Obtenim el contingut d'atributs (no accessibles)
    * @return
    */
   public double getAmplada(){
       return this.amplada;
   }

   /**
    * Obté la profunditat de l'àrea de treball
    *
    * @return Profunditat en mm
    */
   public double getProfunditat(){
       return this.profunditat;
   }

   /**
    * Obté la potència de la talladora laser
    *
    * @return Potència en W
    */
   public double getPotencia(){
       return this.potencia;
   }


   /**
    * setters -> Determinem el contingut d'atributs (no accessibles)
    * @return 
    */
   public void setAmplada(double amp){
       this.amplada=amp;
   }

   /**
    * Estableix una nova potència per a la talladora làser
    *
    * @param pot Nova potència en W
    */
   public void setPotencia(double pot){
       this.potencia=pot;
   }

   /**
    * Estableix una nova profunditat de l'àrea de treball
    *
    * @param prof Nova profunditat en mm
    */
   public void setProfunditat(double prof){
       this.profunditat=prof;
   }


   /**
    * Crea i retorna una còpia exacta de la talladora làser
    *
    * @return Nova instància de MaquinaLaser amb les mateixes dades
    */
   public MaquinaLaser creaCopiaMaquina(){
       return new MaquinaLaser(this.getCodi(), this.getModel(), this.getLaboratori(), this.potencia, this.amplada, this.profunditat);
   }


   /**
    * Retorna una cadena de text amb tota la informació de la talladora làser
    *
    * @return Representació textual de la màquina
    */
   public String toString(){
       return (super.toString()+"\nPotencia: "+potencia+"\nAmplada: "+amplada+"\nProfunditat: "+profunditat);
   }


   //SON IGUALS
   //comparem codi? Atributs??


   /**
    * Calcula el cost d'ús de la talladora làser a partir de les hores d'ús (sense cost de material)
    *
    * @param hores    Durada del treball en hores (max 2h)
    * @param material Quantitat de material (no s'aplica cost en aquesta màquina)
    * @return Cost total d'ús en euros
    * @throws IllegalArgumentException Si les hores superen el max permes de 2 hores
    */
   @Override
   public double calcularCostMaquina(double hores, double material){
       if(hores>MAX_HORES || hores <= 0){
           throw new IllegalArgumentException("màxim d'hores = 2 i hores han de ser positives\n");
       }
       return hores*PREU_HORA;
   }
}