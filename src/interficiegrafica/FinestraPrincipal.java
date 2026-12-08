package interficiegrafica;

import java.awt.*;
import java.io.IOException;

import javax.swing.*;

import dades.Maquina;
import excepcions.MaquinaNoValidException;
import fitxers.FitxersMaquines;
import llistes.LlistaMaquines;

public class FinestraPrincipal extends JFrame {

	private static final long serialVersionUID = 1L;
	private static final int n_col = 3;
	private int n_maquines = 0;
	private String[] laboratoris = { "Tots" };
	private JButton b[];

	private JPanel panellFiltres = new JPanel();
	private JLabel etiquetaTipus = new JLabel("Tipus de maquina:");
	private String[] tipus = { "Tots", "Filament", "Resina", "Talladora laser" };
	private JComboBox<String> comboTipus = new JComboBox<String>(tipus);

	private JLabel etiquetaLab = new JLabel("Laboratori:");
	private JComboBox<String> comboLab = new JComboBox<String>(laboratoris);

	private JPanel panellGraella = new JPanel();
	/*private JButton b1 = new JButton("M1 (0)");			// FALTA CARREGAR MÀQUINES OFICIALS + INFO
	private JButton b2 = new JButton("M2 (2)");*/
	

	private JTextArea detall = new JTextArea();
	private JButton sortida = new JButton("Sortir");

	public FinestraPrincipal(String titol, LlistaMaquines llista) throws MaquinaNoValidException{
		super(titol);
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

		panellGraella.setLayout(new GridLayout(1, 2));
		add(panellGraella, BorderLayout.CENTER);

		detall.setEditable(false);
		add(detall, BorderLayout.EAST);
		add(sortida, BorderLayout.SOUTH);
		
		setVisible(true);

		ActionBotons accioBotons = new ActionBotons(this);
		for (int i=0; i<n_maquines; i++){
			b[i].addActionListener(accioBotons);
		}
		comboTipus.addActionListener(accioBotons);
		comboLab.addActionListener(accioBotons);

		ActionSortir surt = new ActionSortir();
		sortida.addActionListener(surt);

		setBotonsMaquines(llista, accioBotons);

		setVisible(true);
	}

	public void escriureDetall(String text) {
		detall.setText(text);
	}

	public void setNum(LlistaMaquines llista) {
		this.n_maquines = llista.getNumElem();
	}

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

	public void setMaquines(LlistaMaquines llista) throws MaquinaNoValidException {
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

	public void setBotonsMaquines(LlistaMaquines llista, ActionBotons accioBotons)
		throws MaquinaNoValidException {

		panellGraella.removeAll();
		b = new JButton[n_maquines];

		int columnes = n_col;
		int files = (int) Math.ceil((double) n_maquines / columnes);
		panellGraella.setLayout(new GridLayout(files > 0 ? files : 1, columnes));

		for (int i = 0; i < n_maquines; i++) {
			Maquina m = llista.getMaquina(i);
			String textBoto = m.getModel() + " (" + m.getCodi() + ")";
			b[i] = new JButton(textBoto);
			b[i].setActionCommand(String.valueOf(m.getCodi()));
			b[i].addActionListener(accioBotons);
			panellGraella.add(b[i]);
		}

		panellGraella.revalidate();
		panellGraella.repaint();
	}

	public static void main(String[] args) throws MaquinaNoValidException{
		LlistaMaquines llistaMaq;

		try {
            llistaMaq = FitxersMaquines.llegirMaquines();
        } catch (IOException | MaquinaNoValidException | NumberFormatException e) {
            System.out.println("No s'han pogut carregar les màquines: " + e.getMessage());
            llistaMaq = new LlistaMaquines();
        }

		new FinestraPrincipal("Estat del taller", llistaMaq);
		
	}

}
