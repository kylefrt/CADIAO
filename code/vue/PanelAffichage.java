package code.vue;

import code.Controleur;

import java.util.List;
import java.util.ArrayList;

import javax.swing.JPanel;
import javax.swing.JScrollBar;

import java.awt.BorderLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.FontMetrics;
import java.awt.Font;
import java.awt.Rectangle;
import java.awt.BasicStroke;
import java.awt.Stroke;
import java.awt.Color;
import java.awt.Polygon;
import java.awt.event.*;
import javax.swing.*;



public class PanelAffichage extends JPanel implements AdjustmentListener 
{
	private Controleur      ctrl            ;
	private List<String>    lstNomClasse    ; 
	private List<String>    lstNomAttributs ;
	private List<String>    lstNomMethodes  ;
	private List<Rectangle> lstBoites       ;

	private String nomSelection;   // nom de la classe cliquée 
	private boolean estSelectionne ; 


	private JScrollBar      sbHorizontale ; 
	private JScrollBar      sbVerticale   ;

	public PanelAffichage(Controleur ctrl )
	{
	

		/*------------------------------------- */
		/*      Création des composants         */
		/*------------------------------------- */

		this.ctrl = ctrl ; 
		this.setLayout(new BorderLayout());
		this.lstBoites = new ArrayList<Rectangle>();
		
		sbHorizontale = new JScrollBar ( JScrollBar.HORIZONTAL, 0 , 40 , 0 , 1500 );
		sbVerticale   = new JScrollBar ( JScrollBar.VERTICAL  , 0 , 40 , 0 , 1500 );
		

		this.nomSelection = "";
		this.estSelectionne = false ; 

		GererSouris gereSouris = new GererSouris();
		this.addMouseListener      (gereSouris);
		this.addMouseMotionListener(gereSouris);

		/*------------------------------------- */
		/*   Positionnement des composants      */
		/*------------------------------------- */


		/*------------------------------------- */
		/*     Activation des composants        */
		/*------------------------------------- */

		this.add( this.sbHorizontale , BorderLayout.SOUTH);
		this.add( this.sbVerticale   , BorderLayout.EAST);

		this.sbHorizontale.addAdjustmentListener(this);
		this.sbVerticale  .addAdjustmentListener(this);

	}

	public void adjustmentValueChanged( AdjustmentEvent e) 
	{

		if (e.getSource() == this.sbHorizontale) 
		{
			this.repaint();
		}
		if (e.getSource() == this.sbVerticale) 
		{
			//System.out.println("Scrollbar : " + this.sbVerticale.getValue()); 
			this.repaint();
		}
	}

	public void paintComponent(Graphics g)
	{
		//Données
		Graphics2D g2d;
		int        decalX;
		int        decalY;

		//Instruction
		super.paintComponent(g);

		g2d    = (Graphics2D) g.create();
		decalX = this.sbHorizontale.getValue();
		decalY = this.sbVerticale  .getValue();

		g2d.translate( - decalX , - decalY );

		this.dessinerRectangle(g2d);
		this.dessinerLien(g2d);

		g2d.dispose();
	}
	
	public void dessinerRectangle(Graphics2D g)
	{
		FontMetrics fm       =  g.getFontMetrics() ;
		int hLigne           =  fm.getHeight    () ; 
		this.lstNomClasse    =  this.ctrl.getNomClasse() ;
		this.lstNomAttributs =  new ArrayList<String>()  ;
		this.lstNomMethodes  =  new ArrayList<String>()  ;

		Font policeNormale = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
		Font policeTitre   = new Font(Font.SANS_SERIF, Font.BOLD, 16);

		g.setFont(policeNormale);
		fm = g.getFontMetrics();
		
		if ( this.ctrl.getNbClasses() == 0 )
		{
			this.lstBoites.clear();
			return;
		}

		this.lstBoites.clear();
		for (int cpt = 0; cpt < ctrl.getNbClasses(); cpt++)
		{
			int largeur = fm.stringWidth(lstNomClasse.get(cpt));
			this.lstNomAttributs = this.ctrl.getNomAttribut(lstNomClasse.get(cpt));
			this.lstNomMethodes = this.ctrl.getNomMethode(lstNomClasse.get(cpt));

			for(String attributs : this.lstNomAttributs )
			{
				largeur = Math.max(largeur, fm.stringWidth(attributs));	
			}

			for(String methode : this.lstNomMethodes )
			{
				largeur = Math.max(largeur, fm.stringWidth(methode));
			}

			int hNom  = hLigne;
			int hAtt  = lstNomAttributs.size() * hLigne;
			int hMeth = lstNomMethodes.size()  * hLigne;

			int x = this.ctrl.getPosX(lstNomClasse.get(cpt));
			int y = this.ctrl.getPosY(lstNomClasse.get(cpt));

			int largeurBox = largeur + 10;
			int hauteurBox = hNom + hAtt + hMeth + 10;

			if (lstNomClasse.get(cpt).equals(this.nomSelection))
			{
					g.setColor(Color.BLUE);
					this.estSelectionne = true ; 
			}
			else
			{
				g.setColor(Color.BLACK);
			}

			g.setStroke( new BasicStroke(2.5f));
			g.drawRect(x, y, largeurBox, hauteurBox);
			g.setStroke( new BasicStroke(1.0f));
			
			g.setColor(Color.BLACK);
			
			this.lstBoites.add(new Rectangle(x, y, largeur + 10, hNom + hAtt + hMeth + 10));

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

	public void dessinerLien(Graphics2D g2)
	{
		if ( this.ctrl.getNbRelations() == 0 )
			return;
		
		// [indexBoite][0:Haut, 1:Bas, 2:Gauche, 3:Droite]
		int[][] nbLiensParCote = new int[this.lstBoites.size()][4];

		// Mémorise les couloirs centraux déjà pris pour éviter que deux liens ne se superposent
		List<Integer> couloirsX = new ArrayList<Integer>();
		List<Integer> couloirsY = new ArrayList<Integer>();

		for (int i = 0; i < this.ctrl.getNbRelations(); i++)
		{
			String nomDep  = this.ctrl.getRelationDepart(i);
			String nomArr  = this.ctrl.getRelationArrivee(i);
			String typeRel = this.ctrl.getRelationType(i);
			String multDep = this.ctrl.getRelationMultDepart(i);
			String multArr = this.ctrl.getRelationMultArrive(i);

			if (multDep != null && multArr != null &&
				multDep.trim().equals("1") && multArr.trim().equals("1"))
			{
				multDep = null;
				multArr = null;
			}

			int idxDep = this.lstNomClasse.indexOf(nomDep);
			int idxArr = this.lstNomClasse.indexOf(nomArr);

			if (idxDep == -1 || idxArr == -1) continue;

			Rectangle boxA = this.lstBoites.get(idxDep);

			String t = typeRel.toUpperCase();
			boolean estPointille = t.contains("IMPLEMENTATION") || t.contains("REALISATION") || t.contains("DEPENDANCE");
			Stroke traitPrecedent = g2.getStroke();
			if (estPointille)
			{
				g2.setStroke(new BasicStroke(1.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
											 10.0f, new float[]{5.0f, 5.0f}, 0.0f));
			}

			// CAS 1 : Association réflexive
			if (idxDep == idxArr)
			{
				int nDroit = nbLiensParCote[idxDep][3]++;
				int nHaut  = nbLiensParCote[idxDep][0]++;

				int decSortie   = 15 + nDroit * 12;
				int decEntree   = 15 + nHaut * 12;
				int margeBoucle = 25 + nDroit * 12;

				int xDep = boxA.x + boxA.width;
				int yDep = Math.min(boxA.y + boxA.height - 8, boxA.y + decSortie);

				int xArr = Math.max(boxA.x + 8, boxA.x + boxA.width - decEntree);
				int yArr = boxA.y;

				g2.drawLine(xDep, yDep, xDep + margeBoucle, yDep);
				g2.drawLine(xDep + margeBoucle, yDep, xDep + margeBoucle, yArr - margeBoucle);
				g2.drawLine(xDep + margeBoucle, yArr - margeBoucle, xArr, yArr - margeBoucle);
				g2.drawLine(xArr, yArr - margeBoucle, xArr, yArr);

				g2.setStroke(traitPrecedent);
				this.dessinerEmbout(g2, xArr, yArr - margeBoucle, xArr, yArr, typeRel);
				this.dessinerMultiplicite(g2, xDep, yDep, xDep + margeBoucle, yDep, multDep);
				this.dessinerMultiplicite(g2, xArr, yArr, xArr, yArr - margeBoucle, multArr);
				continue;
			}

			// CAS 2 : Lien entre DEUX classes différentes
			Rectangle boxB = this.lstBoites.get(idxArr);

			double dx = boxB.getCenterX() - boxA.getCenterX();
			double dy = boxB.getCenterY() - boxA.getCenterY();

			int xDep, yDep, xArr, yArr;
			int xCentreLien, yCentreLien;

			
			if (Math.abs(dx) > Math.abs(dy))
			{
				// LIEN HORIZONTAL (Gauche <-> Droite)
				int coteA = (dx > 0) ? 3 : 2;
				int coteB = (dx > 0) ? 2 : 3;

				int nA = nbLiensParCote[idxDep][coteA]++;
				int nB = nbLiensParCote[idxArr][coteB]++;

				int decY_A = ((nA + 1) / 2) * 15 * (nA % 2 == 0 ? -1 : 1);
				int decY_B = ((nB + 1) / 2) * 15 * (nB % 2 == 0 ? -1 : 1);

				xDep = (dx > 0) ? (boxA.x + boxA.width) : boxA.x;
				yDep = Math.max(boxA.y + 8, Math.min(boxA.y + boxA.height - 8, (int) boxA.getCenterY() + decY_A));

				xArr = (dx > 0) ? boxB.x : (boxB.x + boxB.width);
				yArr = Math.max(boxB.y + 8, Math.min(boxB.y + boxB.height - 8, (int) boxB.getCenterY() + decY_B));

				if (nA == 0 && nB == 0 && yDep >= boxB.y + 8 && yDep <= boxB.y + boxB.height - 8)
				{
					yArr = yDep;
				}

				// Trait droit horizontal uniquement si yDep == yArr ET qu'aucun autre lien horizontal n'est déjà à ce Y
				boolean ligneYPrise = estProche(couloirsY, yDep, 10);

				if (yDep == yArr && !ligneYPrise)
				{
					Rectangle obstacle = trouverObstacle(xDep, yDep, xArr, yArr, boxA, boxB);

					if (obstacle == null)
					{
						couloirsY.add(yDep);
						g2.drawLine(xDep, yDep, xArr, yArr);
						g2.setStroke(traitPrecedent);

						this.dessinerEmbout(g2, xDep, yDep, xArr, yArr, typeRel);
						this.dessinerMultiplicite(g2, xDep, yDep, xArr, yArr, multDep);
						this.dessinerMultiplicite(g2, xArr, yArr, xDep, yDep, multArr);

						xCentreLien = (xDep + xArr) / 2;
						yCentreLien = yDep;
					}
					else
					{
						int yContournement = trouverCouloirLibreY(
							(obstacle.getCenterY() > yDep) ? (obstacle.y - 20) : (obstacle.y + obstacle.height + 20),
							couloirsY
						);
						couloirsY.add(yContournement);

						int xAvant = (dx > 0) ? (obstacle.x - 15) : (obstacle.x + obstacle.width + 15);
						int xApres = (dx > 0) ? (obstacle.x + obstacle.width + 15) : (obstacle.x - 15);

						g2.drawLine(xDep, yDep, xAvant, yDep);
						g2.drawLine(xAvant, yDep, xAvant, yContournement);
						g2.drawLine(xAvant, yContournement, xApres, yContournement);
						g2.drawLine(xApres, yContournement, xApres, yArr);
						g2.drawLine(xApres, yArr, xArr, yArr);
						g2.setStroke(traitPrecedent);

						this.dessinerEmbout(g2, xApres, yArr, xArr, yArr, typeRel);
						this.dessinerMultiplicite(g2, xDep, yDep, xAvant, yDep, multDep);
						this.dessinerMultiplicite(g2, xArr, yArr, xApres, yArr, multArr);

						xCentreLien = (xAvant + xApres) / 2;
						yCentreLien = yContournement;
					}
				}
				else
				{
					// 3 segments orthogonaux avec couloir X unique (évite tout chevauchement)
					int xMilieu = trouverCouloirLibreX((xDep + xArr) / 2, yDep, yArr, boxA, boxB, couloirsX);
					couloirsX.add(xMilieu);

					Rectangle obstacle = trouverObstacle(xDep, yDep, xMilieu, yDep, boxA, boxB);
					if (obstacle == null) obstacle = trouverObstacle(xMilieu, yDep, xMilieu, yArr, boxA, boxB);
					if (obstacle == null) obstacle = trouverObstacle(xMilieu, yArr, xArr, yArr, boxA, boxB);

					if (obstacle == null)
					{
						g2.drawLine(xDep, yDep, xMilieu, yDep);
						g2.drawLine(xMilieu, yDep, xMilieu, yArr);
						g2.drawLine(xMilieu, yArr, xArr, yArr);
						g2.setStroke(traitPrecedent);

						this.dessinerEmbout(g2, xMilieu, yArr, xArr, yArr, typeRel);
						this.dessinerMultiplicite(g2, xDep, yDep, xMilieu, yDep, multDep);
						this.dessinerMultiplicite(g2, xArr, yArr, xMilieu, yArr, multArr);

						xCentreLien = xMilieu;
						yCentreLien = (yDep + yArr) / 2;
					}
					else
					{
						int yContournement = trouverCouloirLibreY(
							(obstacle.getCenterY() > (yDep + yArr) / 2.0) ? (obstacle.y - 20) : (obstacle.y + obstacle.height + 20),
							couloirsY
						);
						couloirsY.add(yContournement);

						int xAvant = (dx > 0) ? Math.min(xMilieu, obstacle.x - 15) : Math.max(xMilieu, obstacle.x + obstacle.width + 15);
						int xApres = (dx > 0) ? Math.max(xMilieu, obstacle.x + obstacle.width + 15) : Math.min(xMilieu, obstacle.x - 15);

						g2.drawLine(xDep, yDep, xAvant, yDep);
						g2.drawLine(xAvant, yDep, xAvant, yContournement);
						g2.drawLine(xAvant, yContournement, xApres, yContournement);
						g2.drawLine(xApres, yContournement, xApres, yArr);
						g2.drawLine(xApres, yArr, xArr, yArr);
						g2.setStroke(traitPrecedent);

						this.dessinerEmbout(g2, xApres, yArr, xArr, yArr, typeRel);
						this.dessinerMultiplicite(g2, xDep, yDep, xAvant, yDep, multDep);
						this.dessinerMultiplicite(g2, xArr, yArr, xApres, yArr, multArr);

						xCentreLien = (xAvant + xApres) / 2;
						yCentreLien = yContournement;
					}
				}
			}
			else
			{
				// LIEN VERTICAL (Haut <-> Bas)
				int coteA = (dy > 0) ? 1 : 0;
				int coteB = (dy > 0) ? 0 : 1;

				int nA = nbLiensParCote[idxDep][coteA]++;
				int nB = nbLiensParCote[idxArr][coteB]++;

				int decX_A = ((nA + 1) / 2) * 15 * (nA % 2 == 0 ? -1 : 1);
				int decX_B = ((nB + 1) / 2) * 15 * (nB % 2 == 0 ? -1 : 1);

				xDep = Math.max(boxA.x + 8, Math.min(boxA.x + boxA.width - 8, (int) boxA.getCenterX() + decX_A));
				yDep = (dy > 0) ? (boxA.y + boxA.height) : boxA.y;

				xArr = Math.max(boxB.x + 8, Math.min(boxB.x + boxB.width - 8, (int) boxB.getCenterX() + decX_B));
				yArr = (dy > 0) ? boxB.y : (boxB.y + boxB.height);

				if (nA == 0 && nB == 0 && xDep >= boxB.x + 8 && xDep <= boxB.x + boxB.width - 8)
				{
					xArr = xDep;
				}

				boolean ligneXPrise = estProche(couloirsX, xDep, 10);

				if (xDep == xArr && !ligneXPrise)
				{
					Rectangle obstacle = trouverObstacle(xDep, yDep, xArr, yArr, boxA, boxB);

					if (obstacle == null)
					{
						couloirsX.add(xDep);
						g2.drawLine(xDep, yDep, xArr, yArr);
						g2.setStroke(traitPrecedent);

						this.dessinerEmbout(g2, xDep, yDep, xArr, yArr, typeRel);
						this.dessinerMultiplicite(g2, xDep, yDep, xArr, yArr, multDep);
						this.dessinerMultiplicite(g2, xArr, yArr, xDep, yDep, multArr);

						xCentreLien = xDep;
						yCentreLien = (yDep + yArr) / 2;
					}
					else
					{
						int xContournement = trouverCouloirLibreX(
							(obstacle.getCenterX() > xDep) ? (obstacle.x - 20) : (obstacle.x + obstacle.width + 20),
							yDep, yArr, boxA, boxB, couloirsX
						);
						couloirsX.add(xContournement);

						int yAvant = (dy > 0) ? (obstacle.y - 15) : (obstacle.y + obstacle.height + 15);
						int yApres = (dy > 0) ? (obstacle.y + obstacle.height + 15) : (obstacle.y - 15);

						g2.drawLine(xDep, yDep, xDep, yAvant);
						g2.drawLine(xDep, yAvant, xContournement, yAvant);
						g2.drawLine(xContournement, yAvant, xContournement, yApres);
						g2.drawLine(xContournement, yApres, xArr, yApres);
						g2.drawLine(xArr, yApres, xArr, yArr);
						g2.setStroke(traitPrecedent);

						this.dessinerEmbout(g2, xArr, yApres, xArr, yArr, typeRel);
						this.dessinerMultiplicite(g2, xDep, yDep, xDep, yAvant, multDep);
						this.dessinerMultiplicite(g2, xArr, yArr, xArr, yApres, multArr);

						xCentreLien = xContournement;
						yCentreLien = (yAvant + yApres) / 2;
					}
				}
				else
				{
					// 3 segments orthogonaux avec couloir Y unique (évite tout chevauchement)
					int yMilieu = trouverCouloirLibreY((yDep + yArr) / 2, couloirsY);
					couloirsY.add(yMilieu);

					Rectangle obstacle = trouverObstacle(xDep, yDep, xDep, yMilieu, boxA, boxB);
					if (obstacle == null) obstacle = trouverObstacle(xDep, yMilieu, xArr, yMilieu, boxA, boxB);
					if (obstacle == null) obstacle = trouverObstacle(xArr, yMilieu, xArr, yArr, boxA, boxB);

					if (obstacle == null)
					{
						g2.drawLine(xDep, yDep, xDep, yMilieu);
						g2.drawLine(xDep, yMilieu, xArr, yMilieu);
						g2.drawLine(xArr, yMilieu, xArr, yArr);
						g2.setStroke(traitPrecedent);

						this.dessinerEmbout(g2, xArr, yMilieu, xArr, yArr, typeRel);
						this.dessinerMultiplicite(g2, xDep, yDep, xDep, yMilieu, multDep);
						this.dessinerMultiplicite(g2, xArr, yArr, xArr, yMilieu, multArr);

						xCentreLien = (xDep + xArr) / 2;
						yCentreLien = yMilieu;
					}
					else
					{
						int xContournement = trouverCouloirLibreX(
							(obstacle.getCenterX() > (xDep + xArr) / 2.0) ? (obstacle.x - 20) : (obstacle.x + obstacle.width + 20),
							yDep, yArr, boxA, boxB, couloirsX
						);
						couloirsX.add(xContournement);

						int yAvant = (dy > 0) ? Math.min(yMilieu, obstacle.y - 15) : Math.max(yMilieu, obstacle.y + obstacle.height + 15);
						int yApres = (dy > 0) ? Math.max(yMilieu, obstacle.y + obstacle.height + 15) : Math.min(yMilieu, obstacle.y - 15);

						g2.drawLine(xDep, yDep, xDep, yAvant);
						g2.drawLine(xDep, yAvant, xContournement, yAvant);
						g2.drawLine(xContournement, yAvant, xContournement, yApres);
						g2.drawLine(xContournement, yApres, xArr, yApres);
						g2.drawLine(xArr, yApres, xArr, yArr);
						g2.setStroke(traitPrecedent);

						this.dessinerEmbout(g2, xArr, yApres, xArr, yArr, typeRel);
						this.dessinerMultiplicite(g2, xDep, yDep, xDep, yAvant, multDep);
						this.dessinerMultiplicite(g2, xArr, yArr, xArr, yApres, multArr);

						xCentreLien = xContournement;
						yCentreLien = (yAvant + yApres) / 2;
					}
				}
			}

			// CAS 3 : Classe-association
			String nomAssoc = this.ctrl.getRelationClassAssoc(i);
			if (nomAssoc != null)
			{
				int idxAssoc = this.lstNomClasse.indexOf(nomAssoc);
				if (idxAssoc != -1)
				{
					Rectangle boxAssoc = this.lstBoites.get(idxAssoc);

					double dxAssoc = boxAssoc.getCenterX() - xCentreLien;
					double dyAssoc = boxAssoc.getCenterY() - yCentreLien;

					int xArrAssoc, yArrAssoc;
					if (Math.abs(dxAssoc) > Math.abs(dyAssoc))
					{
						xArrAssoc = (dxAssoc > 0) ? boxAssoc.x : (boxAssoc.x + boxAssoc.width);
						yArrAssoc = (int) boxAssoc.getCenterY();
					}
					else
					{
						xArrAssoc = (int) boxAssoc.getCenterX();
						yArrAssoc = (dyAssoc > 0) ? boxAssoc.y : (boxAssoc.y + boxAssoc.height);
					}

					Stroke traitNormal = g2.getStroke();
					g2.setStroke(new BasicStroke(1.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
												 10.0f, new float[]{5.0f, 5.0f}, 0.0f));
					g2.drawLine(xCentreLien, yCentreLien, xArrAssoc, yArrAssoc);
					g2.setStroke(traitNormal);
				}
			}
		}
	}

	private boolean estProche(List<Integer> liste, int valeur, int marge)
	{
		for (int v : liste)
		{
			if (Math.abs(v - valeur) < marge) return true;
		}
		return false;
	}

	private Rectangle trouverObstacle(int x1, int y1, int x2, int y2, Rectangle boxA, Rectangle boxB)
	{
		for (Rectangle box : this.lstBoites)
		{
			if (box == boxA || box == boxB) continue;
			if (box.intersectsLine(x1, y1, x2, y2)) return box;
		}
		return null;
	}

	private int trouverCouloirLibreX(int xInitial, int y1, int y2, Rectangle boxA, Rectangle boxB, List<Integer> couloirsX)
	{
		int x = xInitial;
		int essai = 0;
		while (essai < 30 && (estProche(couloirsX, x, 12) || trouverObstacle(x, y1, x, y2, boxA, boxB) != null))
		{
			int signe = (essai % 2 == 0) ? 1 : -1;
			int pas   = ((essai / 2) + 1) * 14;
			x = xInitial + signe * pas;
			essai++;
		}
		return x;
	}

	private int trouverCouloirLibreY(int yInitial, List<Integer> couloirsY)
	{
		int y = yInitial;
		int essai = 0;
		while (essai < 30 && estProche(couloirsY, y, 12))
		{
			int signe = (essai % 2 == 0) ? 1 : -1;
			int pas   = ((essai / 2) + 1) * 14;
			y = yInitial + signe * pas;
			essai++;
		}
		return y;
	}

	private void dessinerEmbout(Graphics2D g2, int x1, int y1, int x2, int y2, String type)
	{
		double angle  = Math.atan2(y2 - y1, x2 - x1);
		int    taille = 12;

		int xGauche = (int) (x2 - taille * Math.cos(angle - Math.PI / 6));
		int yGauche = (int) (y2 - taille * Math.sin(angle - Math.PI / 6));
		int xDroite = (int) (x2 - taille * Math.cos(angle + Math.PI / 6));
		int yDroite = (int) (y2 - taille * Math.sin(angle + Math.PI / 6));

		String t = type.toUpperCase();

		if (t.contains("HERITAGE") || t.contains("GENERALISATION") || t.contains("IMPLEMENTATION") || t.contains("REALISATION"))
		{
			Polygon triangle = new Polygon(new int[]{x2, xGauche, xDroite}, new int[]{y2, yGauche, yDroite}, 3);
			Color ancien = g2.getColor();
			g2.setColor(Color.WHITE);
			g2.fillPolygon(triangle);
			g2.setColor(ancien);
			g2.drawPolygon(triangle);
		}
		else if (t.contains("UNIDIRECTIONNEL") || t.contains("DEPENDANCE") || t.contains("NAVIGABLE"))
		{
			g2.drawLine(x2, y2, xGauche, yGauche);
			g2.drawLine(x2, y2, xDroite, yDroite);
		}
	}

	private void dessinerMultiplicite(Graphics2D g2, int xAncre, int yAncre, int xVers, int yVers, String mult)
	{
		if (mult == null || mult.trim().isEmpty()) return;

		double dx    = xVers - xAncre;
		double dy    = yVers - yAncre;
		double norme = Math.hypot(dx, dy);
		if (norme == 0) return;

		FontMetrics fm = g2.getFontMetrics();
		int largeurTexte = fm.stringWidth(mult);

		// Avancer de seulement 5 px depuis le bord de la boîte pour rester collé à l'origine du trait
		int xSurLigne = (int) (xAncre + (dx / norme) * 5);
		int ySurLigne = (int) (yAncre + (dy / norme) * 5);

		int xTexte, yTexte;
		if (Math.abs(dx) >= Math.abs(dy))
		{
			// Si le lien part vers la gauche (dx < 0), décaler de la largeur du texte pour ne pas rentrer dans la boîte
			xTexte = (dx >= 0) ? xSurLigne : (xSurLigne - largeurTexte);
			// Posé juste 2 px au-dessus de la ligne
			yTexte = ySurLigne - 2;
		}
		else
		{
			// Ligne verticale : collé à 3 px à droite du trait
			xTexte = xSurLigne + 3;
			// Si le lien descend (dy > 0), on ajoute l'ascent pour ne pas mordre sur le bord bas de la boîte
			yTexte = (dy >= 0) ? (ySurLigne + fm.getAscent() - 2) : ySurLigne;
		}

		g2.drawString(mult, xTexte, yTexte);
	}

	private class GererSouris extends MouseAdapter
	{
		int posX, posY;

		public void mousePressed(MouseEvent e)
		{
			PanelAffichage.this.nomSelection = null;

			// on cherche la boîte sous la souris
			for (int cpt = 0; cpt < PanelAffichage.this.lstBoites.size(); cpt++)
				if (PanelAffichage.this.lstBoites.get(cpt).contains(e.getX() + PanelAffichage.this.sbHorizontale.getValue(), e.getY()+ PanelAffichage.this.sbVerticale.getValue()))
					PanelAffichage.this.nomSelection = PanelAffichage.this.lstNomClasse.get(cpt);
			
			PanelAffichage.this.ctrl.setNomClasseSelected( PanelAffichage.this.nomSelection);
			PanelAffichage.this.repaint();   // pour afficher la nouvelle couleur

			this.posX = e.getX()+ PanelAffichage.this.sbHorizontale.getValue();
			this.posY = e.getY()+ PanelAffichage.this.sbVerticale.getValue();

			PanelAffichage.this.repaint();   // pour afficher la nouvelle couleur
		}

		public void mouseDragged(MouseEvent e)
		{
			if (PanelAffichage.this.nomSelection != null)
			{
				PanelAffichage.this.ctrl.deplacerClasse(PanelAffichage.this.nomSelection,
														e.getX() - this.posX + PanelAffichage.this.sbHorizontale.getValue(),
														e.getY() - this.posY + PanelAffichage.this.sbVerticale.getValue());
				this.posX = e.getX() + PanelAffichage.this.sbHorizontale.getValue();
				this.posY = e.getY()+ PanelAffichage.this.sbVerticale.getValue();
				PanelAffichage.this.repaint();
			}
		}
	}


}