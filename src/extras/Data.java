package extras;

import enumeracions.DiaSetmana;
import excepcions.ValorInexistent;
import java.io.Serializable;

/**
 * Classe per guardar dates i hores, amb validació de rangs i operacions de càlcul temporal.
 * Implementa Serializable per permetre la persistència d'objectes que contenen dates.
 */
public class Data implements Serializable {
    private static final long serialVersionUID = 1L;

    private int dia;
    private int mes;
    private int any;
    private int hora;
    private int minuts;

    private static int diaGuia = 1;
    private static int mesGuia = 9;
    private static int anyGuia = 2025;

    /**
     * Constructor sense hora que inicialitza l'hora a 00:00.
     *
     * @param dia Dia del mes (1-31 segons el mes i l'any).
     * @param mes Mes de l'any (1-12).
     * @param any Any de la data.
     * @throws ValorInexistent Si la combinació de dia, mes i any no correspon a una data vàlida.
     */
    public Data(int dia, int mes, int any) throws ValorInexistent {
        if (esDataCorrecta(dia, mes, any)) {
            this.dia = dia;
            this.mes = mes;
            this.any = any;
            this.hora = 0;
            this.minuts = 0;
        } else {
            throw new ValorInexistent("Data incorrecta: " + dia + "/" + mes + "/" + any);
        }
    }

    /**
     * Constructor complet amb data i hora.
     *
     * @param dia    Dia del mes (1-31 segons el mes i l'any).
     * @param mes    Mes de l'any (1-12).
     * @param any    Any de la data.
     * @param hora   Hora del dia (0-23).
     * @param minuts Minuts de l'hora (0-59).
     * @throws ValorInexistent Si la data o l'hora no són vàlides.
     */
    public Data(int dia, int mes, int any, int hora, int minuts) throws ValorInexistent {
        if (!esDataCorrecta(dia, mes, any)) {
            throw new ValorInexistent("Data incorrecta: " + dia + "/" + mes + "/" + any);
        }
        if (!horaExisteix(hora, minuts)) {
            throw new ValorInexistent("Hora incorrecta: " + hora + ":" + minuts);
        }
        this.dia = dia;
        this.mes = mes;
        this.any = any;
        this.hora = hora;
        this.minuts = minuts;
    }

    /**
     * Obté el dia del mes.
     *
     * @return Dia de la data.
     */
    public int getDia() { 
        return dia; 
    }

    /**
     * Obté el mes de l'any.
     *
     * @return Mes de la data (1-12).
     */
    public int getMes() { 
        return mes; 
    }

    /**
     * Obté l'any de la data.
     *
     * @return Any de la data.
     */
    public int getAny() { 
        return any; 
    }

    /**
     * Obté l'hora del dia.
     *
     * @return Hora de la data (0-23).
     */
    public int getHora() { 
        return hora; 
    }

    /**
     * Obté els minuts de l'hora.
     *
     * @return Minuts de la data (0-59).
     */
    public int getMinuts() { 
        return minuts; 
    }

    /**
     * Setter conjunt per modificar la data validant que existeixi al calendari.
     *
     * @param dia Nou dia del mes.
     * @param mes Nou mes de l'any.
     * @param any Nou any.
     * @throws ValorInexistent Si la data indicada no existeix.
     */
    public void setData(int dia, int mes, int any) throws ValorInexistent {
        if (esDataCorrecta(dia, mes, any)) {
            this.dia = dia;
            this.mes = mes;
            this.any = any;
        } else {
            throw new ValorInexistent("Data incorrecta: " + dia + "/" + mes + "/" + any);
        }
    }

    /**
     * Setter conjunt per modificar l'hora validant que estigui dins el rang horari.
     *
     * @param hora   Nova hora (0-23).
     * @param minuts Nous minuts (0-59).
     * @throws ValorInexistent Si l'hora o els minuts estan fora de rang.
     */
    public void setHora(int hora, int minuts) throws ValorInexistent {
        if (horaExisteix(hora, minuts)) {
            this.hora = hora;
            this.minuts = minuts;
        } else {
            throw new ValorInexistent("Hora incorrecta: " + hora + ":" + minuts);
        }
    }

    /**
     * Comprova si la data actual coincideix en dia, mes i any amb la data rebuda per paràmetre.
     *
     * @param data Data amb la qual es vol comparar.
     * @return {@code true} si coincideixen dia, mes i any; {@code false} en cas contrari.
     */
    public boolean esIgual(Data data) {
        return data != null && this.dia == data.getDia() && this.mes == data.getMes() && this.any == data.getAny();
    }

    /**
     * Calcula i retorna una nova instància amb el dia següent, controlant els finals de mes,
     * els anys de traspàs i els canvis d'any.
     *
     * @return Nova instància de {@code Data} corresponent al dia següent.
     */
    public Data diaSeguent() {
        Data novaData = this.copia();

        novaData.dia++;
        if (novaData.dia > diesMes(novaData.mes, novaData.any)) {
            novaData.dia = 1;
            novaData.mes++;
            if (novaData.mes > 12) {
                novaData.mes = 1;
                novaData.any++;
            }
        }
        return novaData;
    }

    /**
     * Retrocedeix un dia modificant directament la instància actual.
     */
    public void diaAnterior() {
        this.dia--;
        if (this.dia < 1) {
            this.mes--;
            if (this.mes < 1) {
                this.mes = 12;
                this.any--;
            }
            this.dia = diesMes(this.mes, this.any);
        }
    }

    /**
     * Suma (o resta, si el valor és negatiu) una quantitat de dies a la data actual
     * retornant una nova instància sense modificar l'original.
     *
     * @param dies Nombre de dies a sumar (positiu) o restar (negatiu).
     * @return Nova instància de {@code Data} amb els dies aplicats.
     */
    public Data dataPlusDies(int dies) {
        Data res = this.copia();
        if (dies >= 0) {
            for (int i = 0; i < dies; i++) {
                res = res.diaSeguent();
            }
        } else {
            for (int i = 0; i < Math.abs(dies); i++) {
                res.diaAnterior();
            }
        }
        return res;
    }

    /**
     * Suma una quantitat d'hores i minuts a la data actual, avançant de dia correctament
     * mitjançant {@code diaSeguent()} quan se superen les 24 hores.
     *
     * @param horesSumar Hores a sumar (ha de ser major o igual que 0).
     * @param minSumar   Minuts a sumar (ha de ser major o igual que 0).
     * @return Nova instància de {@code Data} amb el temps afegit.
     * @throws ValorInexistent Si les hores o els minuts a sumar són negatius.
     */
    public Data sumarTemps(int horesSumar, int minSumar) throws ValorInexistent {
        if (horesSumar < 0 || minSumar < 0) {
            throw new ValorInexistent("No es pot sumar un temps negatiu.");
        }
        Data nova = this.copia();

        int totalMinuts = nova.minuts + minSumar;
        nova.minuts = totalMinuts % 60;
        int horesExtra = totalMinuts / 60;

        int totalHores = nova.hora + horesSumar + horesExtra;
        nova.hora = totalHores % 24;
        int diesExtra = totalHores / 24;

        for (int i = 0; i < diesExtra; i++) {
            nova = nova.diaSeguent();
        }

        return nova;
    }

    /**
     * Calcula el nombre de dies que hi ha des de la data actual fins a la data de destí
     * (sense tenir en compte l'hora).
     *
     * @param data Data de destí fins a la qual es compten els dies.
     * @return Nombre de dies transcorreguts si {@code data} és igual o posterior; {@code -1} si és anterior.
     * @throws ValorInexistent Si la data de destí és nul·la.
     */
    public int numDiesAData(Data data) throws ValorInexistent {
        if (data == null) {
            throw new ValorInexistent("La data de destí no pot ser nul·la.");
        }
        Data dataTemp = new Data(dia, mes, any, hora, minuts);
        int contador;
        if (dataTemp.esDataInferiorOigual(data)) {
            contador = 0;
            while (!dataTemp.esIgual(data)) {
                dataTemp = dataTemp.diaSeguent();
                contador++;
            }
        } else {
            contador = -1;
        }
        return contador;
    }

    /**
     * Comprova si la data actual (dia, mes i any) és anterior o igual a la passada per paràmetre.
     *
     * @param nova Data amb la qual es compara.
     * @return {@code true} si la data actual és inferior o igual a {@code nova}; {@code false} altrament.
     */
    public boolean esDataInferiorOigual(Data nova) {
        boolean esInferior;
        if (any < nova.any) esInferior = true;
        else if (any > nova.any) esInferior = false;
        else {
            if (mes < nova.mes) esInferior = true;
            else if (mes > nova.mes) esInferior = false;
            else {
                esInferior = (dia <= nova.dia);
            }
        }
        return esInferior;
    }

    /**
     * Comprova si l'any de la data actual és un any de traspàs.
     *
     * @return {@code true} si és any de traspàs; {@code false} en cas contrari.
     */
    public boolean esDataAnyTraspas() {
        return esAnyTraspas(this.any);
    }

    /**
     * Retorna una representació textual formatada de la data i l'hora (dd/mm/aaaa hh:mm).
     *
     * @return Cadena de text amb la data i l'hora.
     */
    @Override
    public String toString() {
        return String.format("%02d/%02d/%04d %02d:%02d", dia, mes, any, hora, minuts);
    }

    /**
     * Crea i retorna una còpia exacta de la instància actual de {@code Data}.
     *
     * @return Nou objecte {@code Data} amb els mateixos valors, o {@code null} si hi ha un error intern.
     */
    public Data copia() {
        try {
            return new Data(dia, mes, any, hora, minuts);
        } catch (ValorInexistent e) {
            return null;
        }
    }

    /**
     * Valida si una combinació de dia, mes i any correspon a una data existent.
     *
     * @param dia Dia a comprovar.
     * @param mes Mes a comprovar.
     * @param any Any a comprovar.
     * @return {@code true} si la data és vàlida; {@code false} altrament.
     */
    private static boolean esDataCorrecta(int dia, int mes, int any) {
        if (any < 1 || mes < 1 || mes > 12 || dia < 1) {
            return false;
        }
        return dia <= diesMes(mes, any);
    }

    /**
     * Determina si un any concret és de traspàs.
     *
     * @param any Any a avaluar.
     * @return {@code true} si és de traspàs; {@code false} altrament.
     */
    private static boolean esAnyTraspas(int any) {
        return (any % 4 == 0) && ((any % 100 != 0) || (any % 400 == 0));
    }

    /**
     * Calcula el nombre de dies que té un mes concret d'un any determinat.
     *
     * @param mes Mes (1-12).
     * @param any Any (necessari per comprovar el febrer de traspàs).
     * @return Nombre de dies del mes (28, 29, 30 o 31).
     */
    private static int diesMes(int mes, int any) {
        if (mes == 2) {
            return esAnyTraspas(any) ? 29 : 28;
        }
        if (mes == 4 || mes == 6 || mes == 9 || mes == 11) {
            return 30;
        }
        return 31;
    }

    /**
     * Comprova si una combinació d'hora i minuts està dins dels límits vàlids (00:00 - 23:59).
     *
     * @param hora    Hora a comprovar.
     * @param minutos Minuts a comprovar.
     * @return {@code true} si l'hora és vàlida; {@code false} altrament.
     */
    private static boolean horaExisteix(int hora, int minutos) {
        return (hora >= 0 && hora <= 23) && (minutos >= 0 && minutos <= 59);
    }

    /**
     * Indica si la instància té una hora i minuts assignats vàlids.
     *
     * @return {@code true} si té hora assignada; {@code false} altrament.
     */
    public boolean teHora() {
        return hora >= 0 && minuts >= 0;
    }

    /**
     * Comprova si aquesta data (incloent-hi l'hora i els minuts) és estrictament anterior a una altra.
     *
     * @param altra Data amb la qual es compara.
     * @return {@code true} si aquesta data és estrictament anterior a {@code altra}; {@code false} altrament.
     */
    public boolean esDataInferior(Data altra) {
        if (this.any != altra.any) {
            return this.any < altra.any;
        }
        if (this.mes != altra.mes) {
            return this.mes < altra.mes;
        }
        if (this.dia != altra.dia) {
            return this.dia < altra.dia;
        }

        if (this.teHora() && altra.teHora()) {
            if (this.hora != altra.hora) {
                return this.hora < altra.hora;
            }
            if (this.minuts != altra.minuts) {
                return this.minuts < altra.minuts;
            }
        }
        return false;
    }

    /**
     * Calcula el dia de la setmana corresponent a aquesta data prenent com a referència
     * el dilluns 1 de setembre de 2025.
     *
     * @return Valor de l'enumeració {@code DiaSetmana}, o {@code null} si la data és anterior a la guia.
     */
    public DiaSetmana diaSetmana() {
        try {
            Data guia = new Data(diaGuia, mesGuia, anyGuia);
            int op = guia.numDiesAData(this);
            if (op < 0) return null;

            switch (op % 7) {
                case 0: 
                    return DiaSetmana.DILLUNS;
                case 1: 
                    return DiaSetmana.DIMARTS;
                case 2: 
                    return DiaSetmana.DIMECRES;
                case 3: 
                    return DiaSetmana.DIJOUS;
                case 4: 
                    return DiaSetmana.DIVENDRES;
                case 5: 
                    return DiaSetmana.DISSABTE;
                case 6: 
                    return DiaSetmana.DIUMENGE;
                default: 
                    return null;
            }
        } catch (ValorInexistent e) {
            return null;
        }
    }
}