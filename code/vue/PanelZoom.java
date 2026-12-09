package code.vue;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JSlider;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.JLabel;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionListener;


public class PanelZoom extends JPanel implements ChangeListener
{
	private JLabel lblPourcentage ; 
	private JSlider sbZoom; 


	public PanelZoom()
	{
		this.setLayout(new BorderLayout());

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
	

    public void stateChanged(ChangeEvent e) 
	{
        if (e.getSource() == this.sbZoom) {
            int valeur = this.sbZoom.getValue();
            this.lblPourcentage.setText(valeur + " %");
        }
    }
	
}
