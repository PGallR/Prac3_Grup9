package interficiegrafica;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.*;

import excepcions.MaquinaNoValidException;
import excepcions.TreballNoValidException;

public class ActionBotons implements ActionListener {
	private FinestraPrincipal f;

	/**
     * Metode per assignar la finestra principal a l'acció dels botons
	 * @param finestra Finestra principal
     */
	public ActionBotons(FinestraPrincipal finestra) {
		f = finestra;
	}

	@Override
	/**
     * Metode per gestionar les accions dels botons i dels combos de tipus i laboratori
	 * @param e Event que es produeix quan es fa clic en un botó
     */
	public void actionPerformed(ActionEvent e) {
		Object origen = e.getSource();				// Obtenir botó o combo

		if (origen instanceof JButton) {			// Si es botó mostrar el detall
			JButton boto = (JButton) origen;
			try {
				int codi = Integer.parseInt(boto.getActionCommand());		// Obtenir el codi
				f.mostrarDetallMaquina(codi);
			} catch (NumberFormatException ex) {
				f.escriureDetall("Maquina seleccionada: " + boto.getText());
			} catch (MaquinaNoValidException ex) {
				f.escriureDetall("Error en mostrar el detall: " + ex.getMessage());
			} catch (TreballNoValidException ex) {
				f.escriureDetall("Error en mostrar el detall: " + ex.getMessage());
			}

		} else if (origen == f.getComboTipus() || origen == f.getComboLab()) {  // Si es combo actualitzar els filtres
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