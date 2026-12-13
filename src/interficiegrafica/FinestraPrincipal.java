package interficiegrafica;

import java.awt.*;
import javax.swing.*;

import dades.Maquina;
import dades.MaquinaFilament;
import dades.MaquinaLaser;
import dades.MaquinaResina;
import dades.Treball;
import excepcions.FitxerTreballsException;
import excepcions.MaquinaNoValidException;
import excepcions.TreballNoValidException;

import java.io.IOException;

import fitxers.FitxersMaquines;
import fitxers.FitxersTreballs;

import llistes.LlistaMaquines;
import llistes.LlistaTreballs;

public class FinestraPrincipal extends JFrame {

	private static final long serialVersionUID = 1L;
	private static final int n_col = 3;
	private int n_maquines = 0;
	private LlistaMaquines llista;
	private LlistaTreballs llistaTreballs = null;
	private String[] laboratoris = { "Tots" };
	private JButton b[];

	private JPanel panellFiltres = new JPanel();
	private JLabel etiquetaTipus = new JLabel("Tipus de maquina:");
	private String[] tipus = { "Tots", "Filament", "Resina", "Talladora laser" };
	private JComboBox<String> comboTipus = new JComboBox<String>(tipus);

	private JLabel etiquetaLab = new JLabel("Laboratori:");
	private JComboBox<String> comboLab = new JComboBox<String>(laboratoris);

	private JPanel panellGraella = new JPanel();	

	private JTextArea detall = new JTextArea();
	private JButton sortida = new JButton("Sortir");

	private ActionBotons accioBotons;

	/**
     * Constructor de finestra principal
	 * @param titol Titol de la finestra
	 * @param llista Llista de màquines
	 * @param llistaTreballs Llista de treballs
     */
	public FinestraPrincipal(String titol, LlistaMaquines llista, LlistaTreballs llistaTreballs) throws MaquinaNoValidException{
		super(titol);
		this.llista = llista;
		this.llistaTreballs = llistaTreballs;
		setSize(800, 450);
		setLayout(new BorderLayout());

		panellFiltres.setLayout(new FlowLayout());
		panellFiltres.add(etiquetaTipus);
		panellFiltres.add(comboTipus);
		
		setNum(llista);
		setLaboratoris(llista);
		panellFiltres.add(etiquetaLab);
		panellFiltres.add(comboLab);
		add(panellFiltres, BorderLayout.NORTH);

		add(panellGraella, BorderLayout.CENTER);

		detall.setEditable(false);
		add(detall, BorderLayout.EAST);
		add(sortida, BorderLayout.SOUTH);

		this.accioBotons = new ActionBotons(this);
		comboTipus.addActionListener(this.accioBotons);
		comboLab.addActionListener(this.accioBotons);

		ActionSortir surt = new ActionSortir();
		sortida.addActionListener(surt);

		setBotonsMaquines(llista, accioBotons);

		setVisible(true);
	}

	/**
     * Metode per escriure el detall de la maquina seleccionada
	 * @param text Text a escriure
     */
	public void escriureDetall(String text) {
		detall.setText(text);
	}

	/**
     * metode per mostrar el detall d'una maquina segons el codi
	 * @param codi Codi de la maquina a mostrar
     */
	public void mostrarDetallMaquina(int codi) throws MaquinaNoValidException, TreballNoValidException {
		for (int i = 0; i < llista.getNumElem(); i++) {
			Maquina m = llista.getMaquina(i);
			if (m.getCodi() == codi) {
				String info = m.toString() + "\n\n";

				if (llistaTreballs != null) {
					Treball enCurs = llistaTreballs.obtenirTreballEnCurs(codi);
					double tempsEspera = llistaTreballs.calcularTempsEsperaMaquina(codi);

					if (enCurs != null) {
						info += "Treball en curs:\n" + enCurs.toString() + "\n\n";
					} else {
						info += "Treball en curs: Cap (màquina lliure)\n\n";
					}

					info += String.format("Temps d'espera estimat: %.2f hores\n\n", tempsEspera);

					info += "Treballs pendents:";
					LlistaTreballs pendents = llistaTreballs.obtenirPendentsMaquina(codi);
					if (pendents.getNumElements() == 0) {
						info += "Cap (cua lliure)\n";
					}else {
						for (int j = 0; j < pendents.getNumElements(); j++) {
							info += "\n" + pendents.getTreball(j) + "\n\n";
						}
					}
				}

				escriureDetall(info);
				return;
			}
		}
		escriureDetall("No s'ha trobat cap màquina amb codi " + codi + ".");
	}

	/**
     * Setter del nombre de màquines
	 * @param llista Llista de màquines
     */
	public void setNum(LlistaMaquines llista) {
		this.n_maquines = llista.getNumElem();
	}

	/**
     * Setter dels laboratoris segons les màquines de la llista
	 * @param llista Llista de màquines
     */
	public void setLaboratoris(LlistaMaquines llista) throws MaquinaNoValidException {
		String[] auxLabs = new String[n_maquines];
		int numLabs = 0;

		for (int i = 0; i < n_maquines; i++) {
			Maquina m = llista.getMaquina(i);
			int lab = m.getLaboratori();
			String labActual = Integer.toString(lab);		//Tenint en compte que l'atribut laboratori és enter

			if (labActual != null) {
				boolean trobat = false;
				int j = 0;
				
				while (!trobat && j < numLabs) {
					if (auxLabs[j].equals(labActual)) {
						trobat = true;
					}
					j++;
				}

				if (!trobat) {
					auxLabs[numLabs] = labActual;
					numLabs++;
				}
			}
		}

		laboratoris = new String[numLabs + 1];
		laboratoris[0] = "Tots";
		for (int i = 0; i < numLabs; i++) {
			laboratoris[i + 1] = auxLabs[i];
		}

		comboLab.removeAllItems();
		for (int i = 0; i < laboratoris.length; i++) {
			comboLab.addItem(laboratoris[i]);
		}
	}

	/**
     * Setter dels botons de les màquines segons la llista i l'acció dels botons
	 * @param llista Llista de màquines
	 * @param accioBotons Acció dels botons
     */
	public void setBotonsMaquines(LlistaMaquines llista, ActionBotons accioBotons) throws MaquinaNoValidException {

		setNum(llista);
		panellGraella.removeAll();
		b = new JButton[n_maquines];

		int columnes = n_col;
		int files = (int) Math.ceil((double) n_maquines / columnes);
		panellGraella.setLayout(new GridLayout(files > 0 ? files : 1, columnes));

		for (int i = 0; i < n_maquines; i++) {
			Maquina m = llista.getMaquina(i);
			int numTreballs = (llistaTreballs != null) ? llistaTreballs.comptarTreballsMaquina(m.getCodi()) : 0;
			String textBoto = m.getCodi() + " " + m.getModel() + " (" + numTreballs + ")";

			b[i] = new JButton(textBoto);
			if(llistaTreballs.obtenirTreballEnCurs(m.getCodi()) == null) {
				b[i].setBackground(Color.GREEN);
			} else {
				b[i].setBackground(Color.RED);
			}
			b[i].setActionCommand(String.valueOf(m.getCodi()));
			b[i].addActionListener(accioBotons);
			panellGraella.add(b[i]);
		}

		panellGraella.revalidate();
		panellGraella.repaint();
	}

	/*	TIPUS */
	/**
     * Getter del combo de tipus de màquina
	 * @return comboTipus Combo de tipus de màquina
     */
	public JComboBox<String> getComboTipus() {
		return comboTipus;
	}

	/*public void filtrarPerTipus(String tipus) throws MaquinaNoValidException {
		panellGraella.removeAll();

		int num = 0;
		for (int i = 0; i < llista.getNumElem(); i++) {
			Maquina m = llista.getMaquina(i);
			if (coincideixTipus(m, tipus)) {
				num++;
			}
		}

		b = new JButton[num];
		int files = (int) Math.ceil((double) num / n_col);
		panellGraella.setLayout(new GridLayout(files > 0 ? files : 1, n_col));

		int index = 0;
		for (int i = 0; i < llista.getNumElem(); i++) {
			Maquina m = llista.getMaquina(i);
			if (coincideixTipus(m, tipus)) {
				String textBoto = m.getCodi() + " " + m.getModel() + " (" + m.getCodi() + ")";
				b[index] = new JButton(textBoto);
				b[index].setActionCommand(String.valueOf(m.getCodi()));
				b[index].addActionListener(accioBotons);
				panellGraella.add(b[index]);
				index++;
			}
		}

		panellGraella.revalidate();
		panellGraella.repaint();
	}*/


	/* LABORATORI */
	/**
     * Getter del combo de laboratoris
	 * @return comboLab Combo de laboratoris
     */
	public JComboBox<String> getComboLab() {
		return comboLab;
	}

	/*public void filtrarPerLaboratori(String lab) throws MaquinaNoValidException {
		panellGraella.removeAll();

		int num = 0;
		for (int i = 0; i < llista.getNumElem(); i++) {
			Maquina m = llista.getMaquina(i);
			if (coincideixLaboratori(m, lab)) {
				num++;
			}
		}

		b = new JButton[num];
		int files = (int) Math.ceil((double) num / n_col);
		panellGraella.setLayout(new GridLayout(files > 0 ? files : 1, n_col));

		int index = 0;
		for (int i = 0; i < llista.getNumElem(); i++) {
			Maquina m = llista.getMaquina(i);
			if (coincideixLaboratori(m, lab)) {
				String textBoto = m.getCodi() + " " + m.getModel() + " (" + m.getCodi() + ")";
				b[index] = new JButton(textBoto);
				b[index].setActionCommand(String.valueOf(m.getCodi()));
				b[index].addActionListener(accioBotons);
				panellGraella.add(b[index]);
				index++;
			}
		}

		panellGraella.revalidate();
		panellGraella.repaint();
	}*/

	/**
     * Metode per actualitzar els filtres de tipus i laboratori
     */
	public void actualitzarFiltres() throws MaquinaNoValidException {
		String tipusSeleccionat = (String) comboTipus.getSelectedItem();
		String labSeleccionat = (String) comboLab.getSelectedItem();

		panellGraella.removeAll();

		int num = 0;
		for (int i = 0; i < llista.getNumElem(); i++) {
			Maquina m = llista.getMaquina(i);
			if (coincideixTipus(m, tipusSeleccionat) && coincideixLaboratori(m, labSeleccionat)) {
				num++;
			}
		}

		b = new JButton[num];
		int files = (int) Math.ceil((double) num / n_col);
		panellGraella.setLayout(new GridLayout(files > 0 ? files : 1, n_col));

		int index = 0;
		for (int i = 0; i < llista.getNumElem(); i++) {
			Maquina m = llista.getMaquina(i);
			if (coincideixTipus(m, tipusSeleccionat) && coincideixLaboratori(m, labSeleccionat)) {
				int numTreballs = (llistaTreballs != null) ? llistaTreballs.comptarTreballsMaquina(m.getCodi()) : 0;
				String textBoto = m.getCodi() + " " + m.getModel() + " (" + numTreballs + ")";
				
				b[index] = new JButton(textBoto);
				if(llistaTreballs.obtenirTreballEnCurs(m.getCodi()) == null) {
					b[index].setBackground(Color.GREEN);
				} else {
					b[index].setBackground(Color.RED);
				}
				b[index].setActionCommand(String.valueOf(m.getCodi()));
				b[index].addActionListener(accioBotons);
				panellGraella.add(b[index]);
				index++;
			}
		}

		panellGraella.revalidate();
		panellGraella.repaint();
	}

	/*	MAIN  */
	public static void main(String[] args) throws MaquinaNoValidException{
		LlistaMaquines llistaMaq;
		LlistaTreballs llistaTreballs;

		try {
            llistaMaq = FitxersMaquines.llegirMaquines();
        } catch (IOException | MaquinaNoValidException | NumberFormatException e) {
            System.out.println("No s'han pogut carregar les màquines: " + e.getMessage());
            llistaMaq = new LlistaMaquines();
        }

		try {
            llistaTreballs = FitxersTreballs.llegirTreballs();
        } catch (IOException | FitxerTreballsException e) {
            System.out.println("No s'han pogut carregar els treballs: " + e.getMessage());
            llistaTreballs = new LlistaTreballs();
        }

		new FinestraPrincipal("Estat del taller", llistaMaq, llistaTreballs);
		
	}

	
	/*		PRIVATES	 */
	/**
     * Metode per comprovar si una màquina coincideix amb el tipus seleccionat
	 * @param m Maquina a comprovar
	 * @param tipus Tipus seleccionat
     */
	private boolean coincideixTipus(Maquina m, String tipus) {
		if ("Tots".equals(tipus)) {
			return true;
		}
		if ("Filament".equals(tipus)) {
			return m instanceof MaquinaFilament;
		}
		if ("Resina".equals(tipus)) {
			return m instanceof MaquinaResina;
		}
		if ("Talladora laser".equals(tipus)) {
			return m instanceof MaquinaLaser;
		}
		return false;
	}

	/**
     * Metode per comprovar si una màquina coincideix amb el laboratori seleccionat
	 * @param m Maquina a comprovar
	 * @param lab Laboratori seleccionat
     */
	private boolean coincideixLaboratori(Maquina m, String lab) {
		if (lab == null || "Tots".equals(lab)) {
			return true;
		}
		return Integer.toString(m.getLaboratori()).equals(lab);
	}

}
