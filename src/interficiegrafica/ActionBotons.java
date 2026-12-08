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
		} else if (origen == f.getComboTipus()) {
			String tipusSeleccionat = (String) f.getComboTipus().getSelectedItem();
			f.escriureDetall("Filtre seleccionat: " + tipusSeleccionat);
			try {
				f.filtrarPerTipus(tipusSeleccionat);
			} catch (MaquinaNoValidException ex) {
				f.escriureDetall("Error en filtrar per tipus: " + ex.getMessage());
			}
		} else if (origen == f.getComboLab()) {
			String labSeleccionat = (String) f.getComboLab().getSelectedItem();
			f.escriureDetall("Filtre seleccionat: " + labSeleccionat);
			try {
				f.filtrarPerLaboratori(labSeleccionat);
			} catch (MaquinaNoValidException ex) {
				f.escriureDetall("Error en filtrar per laboratori: " + ex.getMessage());
			}
		} else if (origen instanceof JComboBox) {
			JComboBox<?> cb = (JComboBox<?>) origen;
			f.escriureDetall("Filtre seleccionat: " + cb.getSelectedItem());
		}
	}
}