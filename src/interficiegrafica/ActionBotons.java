package interficiegrafica;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import java.awt.*;
import javax.swing.*;

import excepcions.MaquinaNoValidException;

public class ActionBotons implements ActionListener {
	private FinestraPrincipal f;

	public ActionBotons(FinestraPrincipal finestra) {
		f = finestra;
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		Object origen = e.getSource();

		if (origen instanceof JButton) {
			JButton b = (JButton) origen;
			f.escriureDetall("Maquina seleccionada: " + b.getText());
		} else if (origen == f.getComboTipus() || origen == f.getComboLab()) {
			String tipus = (String) f.getComboTipus().getSelectedItem();
			String lab = (String) f.getComboLab().getSelectedItem();
			
			f.escriureDetall("Filtre -> Tipus: " + tipus + " | Laboratori: " + lab);
			try {
				f.actualitzarFiltres();
			} catch (MaquinaNoValidException ex) {
				f.escriureDetall("Error en actualitzar els filtres: " + ex.getMessage());
			}
		}
	}
}