package extras;

import enumeracions.DiaSetmana;
import excepcions.ValorInexistent;
import java.io.Serializable;

/**
 * Classe per guardar dates i hores, amb validació i operacions de càlcul.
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
     * Constructor sense hora (inicialitza a 00:00).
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
     * Constructor amb data i hora. Llança ValorInexistent si la data o l'hora no són vàlides.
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

    public int getDia() { 
        return dia; 
    }
    public int getMes() { 
        return mes; 
    }
    public int getAny() { 
        return any; 
    }
    public int getHora() { 
        return hora; 
    }
    public int getMinuts() { 
        return minuts; 
    }

    /**
     * Setter conjunt per modificar la data validant que existeixi.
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
     * Setter conjunt per modificar l'hora validant que existeixi.
     */
    public void setHora(int hora, int minuts) throws ValorInexistent {
        if (horaExisteix(hora, minuts)) {
            this.hora = hora;
            this.minuts = minuts;
        } else {
            throw new ValorInexistent("Hora incorrecta: " + hora + ":" + minuts);
        }
    }

    public boolean esIgual(Data data) {
        return data != null && this.dia == data.getDia() && this.mes == data.getMes() && this.any == data.getAny();
    }

    /**
     * Retorna una nova instància amb el dia següent (controlant finals de mes, anys de traspàs i canvi d'any).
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
     * Retrocedeix un dia sobre la instància actual.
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
     * Suma una quantitat de dies (o en resta si és negatiu) sense generar mai dies invàlids.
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
     * Suma hores i minuts avançant de dia correctament mitjançant diaSeguent()
     * (evita dies com 32 de gener o hores >= 24).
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

    public boolean esDataAnyTraspas() {
        return esAnyTraspas(this.any);
    }

    @Override
    public String toString() {
        return String.format("%02d/%02d/%04d %02d:%02d", dia, mes, any, hora, minuts);
    }

    public Data copia() {
        try {
            return new Data(dia, mes, any, hora, minuts);
        } catch (ValorInexistent e) {
            return null;
        }
    }

    private static boolean esDataCorrecta(int dia, int mes, int any) {
        if (any < 1 || mes < 1 || mes > 12 || dia < 1) {
            return false;
        }
        return dia <= diesMes(mes, any);
    }

    private static boolean esAnyTraspas(int any) {
        return (any % 4 == 0) && ((any % 100 != 0) || (any % 400 == 0));
    }

    private static int diesMes(int mes, int any) {
        if (mes == 2) {
            return esAnyTraspas(any) ? 29 : 28;
        }
        if (mes == 4 || mes == 6 || mes == 9 || mes == 11) {
            return 30;
        }
        return 31;
    }

    private static boolean horaExisteix(int hora, int minutos) {
        return (hora >= 0 && hora <= 23) && (minutos >= 0 && minutos <= 59);
    }

    public boolean teHora() {
        return hora >= 0 && minuts >= 0;
    }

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