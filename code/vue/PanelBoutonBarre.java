package code.vue;

import javax.swing.JButton;
import javax.swing.JPanel;

import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class PanelBoutonBarre extends JPanel 
{
	private PanelBoutons panelBtn ;
	private PanelBarre  panelBarre ;  
	
	
	public PanelBoutonBarre()
	{
		this.setLayout(new BorderLayout());
		/*------------------------------------- */
		/*      Création des composants         */
		/*------------------------------------- */

		//this.panelBarre      = new PanelBarre(); 
		this.panelBtn 		 = new PanelBoutons();

		/*------------------------------------- */
		/*   Positionnement des composants      */
		/*------------------------------------- */

		this.add(this.panelBarre,BorderLayout.NORTH);
		this.add(this.panelBoutons,BorderLayout.SOUTH);

	}

}
