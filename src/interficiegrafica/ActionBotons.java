package interficiegrafica;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import java.awt.*;
import javax.swing.*;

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
		} else if (origen instanceof JComboBox) {
			JComboBox<?> cb = (JComboBox<?>) origen;
			f.escriureDetall("Filtre seleccionat: " + cb.getSelectedItem());
		}
	}
}