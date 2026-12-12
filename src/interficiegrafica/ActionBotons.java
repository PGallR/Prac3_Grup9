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
			JButton boto = (JButton) origen;
			try {
				int codi = Integer.parseInt(boto.getActionCommand());
				f.mostrarDetallMaquina(codi);
			} catch (NumberFormatException ex) {
				f.escriureDetall("Maquina seleccionada: " + boto.getText());
			} catch (MaquinaNoValidException ex) {
				f.escriureDetall("Error en mostrar el detall: " + ex.getMessage());
			}
			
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