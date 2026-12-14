package code.vue;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import java.awt.BorderLayout;


public class PanelZoom extends JPanel implements ChangeListener
{
	private JLabel lblPourcentage ; 
	private JSlider sbZoom; 
	private PanelAffichage panelAffichage;


	public PanelZoom(PanelAffichage panelAffichage)
	{
		this.setLayout(new BorderLayout());
		this.panelAffichage = panelAffichage;

		/*------------------------------------- */
		/*      Création des composants         */
		/*------------------------------------- */

		this.sbZoom = new JSlider(50, 200, 100);

		this.lblPourcentage = new JLabel("100 %");

		JPanel panelZoom = new JPanel();
		

		/*------------------------------------- */
		/*   Positionnement des composants      */
		/*------------------------------------- */
		panelZoom.add(this.sbZoom);
		panelZoom.add(this.lblPourcentage);
		this.add(panelZoom, BorderLayout.EAST);

		/*------------------------------------- */
		/*     Activation des composants        */
		/*------------------------------------- */

		this.sbZoom.addChangeListener(this);
	
	}


	public void setValeurZoom(int pourcentage)
	{
		this.sbZoom.setValue(pourcentage);
	}
		

    public void stateChanged(ChangeEvent e) 
	{
		if (e.getSource() == this.sbZoom)
		{
            int valeur = this.sbZoom.getValue();
			this.lblPourcentage.setText(String.format("%-6s", valeur + " %"));

			double facteurZoom = valeur / 100.0;
			this.panelAffichage.setZoom(facteurZoom);
		}


    }
	
}
