package code.vue;

import code.Controleur;

import java.util.List;
import java.util.ArrayList;

import javax.swing.JPanel;
import javax.swing.JScrollBar;

import java.awt.BorderLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Scrollbar;
import java.awt.FontMetrics;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import java.awt.event.AdjustmentEvent;
import java.awt.event.AdjustmentListener;


public class PanelAffichage extends JPanel implements AdjustmentListener 
{
	private Controleur ctrl           ;
	private List<String> lstNomClasse ; 
	private List<String> lstNomAttributs ;
	private List<String> lstNomMethodes  ; 

	private JScrollBar sbHorizontale;
	private JScrollBar sbVerticale;
	
	public PanelAffichage(Controleur ctrl )
	{
		this.ctrl = ctrl ; 
		this.setLayout(new BorderLayout());

		/*------------------------------------- */
		/*      Création des composants         */
		/*------------------------------------- */

		this.sbHorizontale = new JScrollBar ( Scrollbar.HORIZONTAL, 0 , 10 ,  0 , 500 );
		this.sbVerticale   = new JScrollBar ( Scrollbar.VERTICAL, 0 , 10 ,  0 , 500 );
		
		this.sbHorizontale.setUnitIncrement(20);
		this.sbHorizontale.setBlockIncrement(100);
		this.sbVerticale.setUnitIncrement(20);
		this.sbVerticale.setBlockIncrement(100);

		/*------------------------------------- */
		/*   Positionnement des composants      */
		/*------------------------------------- */

		this.add( this.sbHorizontale , BorderLayout.SOUTH );
		this.add( this.sbVerticale   , BorderLayout.EAST  );



		
		/*------------------------------------- */
		/*     Activation des composants        */
		/*------------------------------------- */

		this.sbHorizontale.addAdjustmentListener(this);
		this.sbVerticale  .addAdjustmentListener(this);

		

	
	}

	public void adjustmentValueChanged( AdjustmentEvent e )
	{
		if (e.getSource() == this.sbHorizontale)
		{
			this.repaint();
		}
		
		if (e.getSource() == this.sbVerticale)
		{
			this.repaint();
		}
	}





	public void paintComponent(Graphics g)
	{
		super.paintComponent(g);
		
		Graphics2D g2d = (Graphics2D) g;

		this.dessinerRectangle(g2d);
	}
	
	public void dessinerRectangle(Graphics2D g)
	{

		//On mesure la taille des rectangles 
		FontMetrics fm       =  g.getFontMetrics() ;
		int hLigne           =  fm.getHeight    () ; 
		this.lstNomClasse    =  this.ctrl.getNomClasse() ;
		this.lstNomAttributs =  new ArrayList<String>()  ;
		this.lstNomMethodes  =  new ArrayList<String>()  ;

		Font policeNormale = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
		Font policeTitre   = new Font(Font.SANS_SERIF, Font.BOLD, 16); // Plus grosse et en gras pour le nom de classe

		g.setFont(policeNormale);
		fm = g.getFontMetrics();
		
		 
		

		for (int cpt = 0; cpt < ctrl.getNbClasses(); cpt++)
		{
			//largeur du nom de la classe
			int largeur = fm.stringWidth(lstNomClasse.get(cpt));
			this.lstNomAttributs = this.ctrl.getNomAttribut(lstNomClasse.get(cpt));
			this.lstNomMethodes = this.ctrl.getNomMethode(lstNomClasse.get(cpt));

			

			for(String attributs : this.lstNomAttributs )
			{
				//largeur max des attributs de la classe
				largeur = Math.max(largeur, fm.stringWidth(attributs));	
			}

			for(String methode : this.lstNomMethodes )
			{
				//largeur max des methode de la classe
				largeur = Math.max(largeur, fm.stringWidth(methode));
			}

			int hNom  = hLigne;
			int hAtt  = lstNomAttributs.size() * hLigne;
			int hMeth = lstNomMethodes. size()  * hLigne;

			int x = this.ctrl.getPosX(lstNomClasse.get(cpt));
			int y = this.ctrl.getPosY(lstNomClasse.get(cpt));

			int largeurBox = largeur + 10;
			int hauteurBox = hNom + hAtt + hMeth + 10;

			g.drawRect(x, y, largeurBox, hauteurBox);

			String nomClasse = lstNomClasse.get(cpt);
			int largeurNom = fm.stringWidth(nomClasse);

			int xNom = x + (largeurBox - largeurNom) / 2;
			int yNom = y + ((hNom - fm.getHeight()) / 2) + fm.getAscent();

			g.setFont(policeTitre);
			fm = g.getFontMetrics();
			g.drawString(nomClasse, xNom, yNom);
			g.drawLine(x, y + hNom, x + largeurBox, y + hNom);

			g.setFont(policeNormale);
			fm = g.getFontMetrics();
			int yTexte = y + hNom + fm.getAscent();
			for (String attributs : this.lstNomAttributs)
			{
				g.drawString(attributs, x + 5, yTexte);
				yTexte += hLigne;
			}

			
			g.drawLine(x, y + hNom + hAtt, x + largeur + 10, y + hNom + hAtt);
			yTexte = y + hNom + hAtt + fm.getAscent();
			for (String methode : this.lstNomMethodes)
			{
				g.drawString(methode, x + 5, yTexte);
				yTexte += hLigne;
			}

			
		}
	}

	public void DessinerLien(Graphics2D g)
	{
		int xDepart = 0  ; 
		int yDepart = 0  ; 
		int xArrive = 0  ; 
		int yArrive = 0  ; 
		/*
		for (int cpt = 0; cpt < ctrl.getNbClasses(); cpt++)
		{
			for(String attributs : this.lstNomAttributs )
			{
				//largeur max des attributs de la classe
				largeur = Math.max(largeur, fm.stringWidth(attributs));	
			}

			for(String methode : this.lstNomMethodes )
			{
				//largeur max des methode de la classe
				largeur = Math.max(largeur, fm.stringWidth(methode));
			}
		}
		xDepart = 
		*/
			
	}

	private class GererSouris extends MouseAdapter
	{
		
	}

}
