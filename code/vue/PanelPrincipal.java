package code.vue;

import code.Controleur;

import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.BorderLayout;


public class PanelPrincipal extends JPanel
{
	private PanelBoutons panelBtn; 
	private PanelZoom panelZoom ; 
	private PanelEdition panelEdition ;
	private PanelAffichage panelAffichage ; 
	private Boolean estInverse ; 
	private Controleur ctrl; 


	public PanelPrincipal(Controleur ctrl)
	{
		this.ctrl = ctrl;
		this.estInverse = false ; 
		this.setLayout(new BorderLayout());

		/*------------------------------------- */
		/*      Création des composants         */
		/*------------------------------------- */

		this.panelBtn      		 = new PanelBoutons(this.ctrl)  ;
		this.panelEdition        = new PanelEdition( this.ctrl )      ;
		this.panelAffichage      = new PanelAffichage(this.ctrl)    ;
		this.panelZoom           = new PanelZoom( this.panelAffichage)         ; 

		/*------------------------------------- */
		/*   Positionnement des composants      */
		/*------------------------------------- */

		this.add(this.panelBtn, BorderLayout.NORTH)   ;
		this.add(this.panelZoom,BorderLayout.SOUTH)       ; 
		this.add(this.panelEdition,BorderLayout.WEST)     ; 
		this.add(this.panelAffichage,BorderLayout.CENTER) ;
		
	}
	public void inverserCote()
	{
		this.remove(this.panelEdition);   // on enlève le panel...

		if (this.estInverse)
			this.add(this.panelEdition, BorderLayout.WEST);   // ...et on le remet à gauche
		else
			this.add(this.panelEdition, BorderLayout.EAST);   // ...ou à droite

		this.estInverse = !this.estInverse;

		this.revalidate();   // recalcule la mise en page
		this.repaint();      // redessine
	}
	
}
