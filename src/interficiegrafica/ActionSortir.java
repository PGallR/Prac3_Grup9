package interficiegrafica;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ActionSortir implements ActionListener {

	@Override
	/**
     * Metode per sortir de l'aplicació quan es fa clic en el botó de sortir
	 * @param e Event que es produeix quan es fa clic en el botó
     */
	public void actionPerformed(ActionEvent e) {
		System.exit(1);
	}

}