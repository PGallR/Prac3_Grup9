package dades;

/**
 * Classe que representa una impressora 3D de filament
 * Hereta de Maquina i incorpora les dimensions màximes d'impressió
 * i el diàmetre del filament.
 */
public class MaquinaFilament extends Maquina{
   private double amplada;
   private double alcada;
   private double profunditat;
   private double diametre;
   private static final double PREU_HORA = 1.5;
   private static final double PREU_GRAM = 0.05;
   private static final double MAX_HORES = 24;
  
   //volum màxim d'impressió


   /**
    * Constructor complet de la classe MaquinaFilament
    *
    * @param codi       Codi identificador únic de la màquina
    * @param model      Model de la impressora
    * @param laboratori Número del laboratori on es troba
    * @param amp        Amplada màxima d'impressió en mm
    * @param alc        Alçada màxima d'impressió en mm
    * @param prof       Profunditat màxima d'impressió en mm
    * @param diam       Diàmetre del filament en mm
    * @throws IllegalArgumentException Si algun dels paràmetres dimensionals o el diametre no es positiu
    */
   public MaquinaFilament(int codi, String model, int laboratori, double amp, double alc, double prof, double diam){
       super(codi, model, laboratori);


       if(amp<=0||alc<=0||prof<=0||diam<=0){
           throw new IllegalArgumentException("Tots els paràmetres han de ser positius\n");//POSAR EL TRY/CATCH
       }


       amplada=amp;
       alcada=alc;
       profunditat=prof;
       diametre=diam;
   }

   /**
    * Constructor per defecte de la classe MaquinaFilament
    */
   public MaquinaFilament(){
       super();
       amplada=0;
       alcada=0;
       profunditat=0;
       diametre=0;
   }


   /**
    * Getters -> Obtenim el contingut d'atributs (no accessibles)
    * @return
    */
   public double getAmplada(){
       return this.amplada;
   }

   /**
    * Obte l'alçada màxima d'impressio
    *
    * @return Alçada en mm.
    */
   public double getAlcada(){
       return this.alcada;
   }

   /**
    * Obte la profunditat màxima d'impressio
    *
    * @return Profunditat en mm.
    */
   public double getProfunditat(){
       return this.profunditat;
   }

   /**
    * Obte el diàmetre del filament admes
    *
    * @return Diàmetre en mm.
    */
   public double getDiametre(){
       return this.diametre;
   }


   /**
    * Setters -> Determinem el contingut d'atributs (no accessibles)
    * @return
    */
   public void setAmplada(double a){
       this.amplada=a;
   }

   /**
    * Estableix una nova alçada màxima d'impressió
    *
    * @param alc Nova alçada en mm
    */
   public void setAlcada(double alc){
       this.alcada=alc;
   }

   /**
    * Estableix una nova profunditat màxima d'impressio
    *
    * @param prof Nova profunditat en mm
    */
   public void setProfunditat(double prof){
       this.profunditat=prof;
   }

   /**
    * Estableix un nou diàmetre del filament.
    *
    * @param diam Nou diàmetre en mm.
    */
   public void setDiametre(double diam){
       this.diametre=diam;
   }


   /**
    * Crea i retorna una còpia exacta de la impressora de filament
    *
    * @return Nova instància de MaquinaFilament amb les mateixes dades
    */
   public MaquinaFilament creaCopiaMaquina(){
       return new MaquinaFilament(this.getCodi(), this.getModel(), this.getLaboratori(), this.amplada, this.alcada, this.profunditat, this.diametre);
   }


   /**
    * Retorna una cadena de text amb tota la informació de la impressora de filament
    *
    * @return Representació textual de la màquina
    */
   public String toString(){
       return (super.toString()+"\nAmplada: "+amplada+"\nAlçada: "+alcada+"\nProfunditat: "+profunditat+"\nDiametre: "+diametre);
   }


   //SON IGUALS
   //comparem codi? Atributs??


   /**
    * Calcula el cost d'ús de la impressora de filament a partir de les hores i els grams consumits
    *
    * @param hores    Durada del treball en hores (màxim 24h)
    * @param material Quantitat de filament en grams
    * @return Cost total d'ús en euros
    * @throws IllegalArgumentException Si les hores superen el màxim permès de 24 hores
    */
   @Override
   public double calcularCostMaquina(double hores, double material){
       if(hores>MAX_HORES || hores <=0 || material <=0){
           throw new IllegalArgumentException("màxim d'hores = 24 i hores i material han de ser positius\n");
       }
       return hores*PREU_HORA+material*PREU_GRAM;
   }
}