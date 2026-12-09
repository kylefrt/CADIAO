package code.vue;

import code.Controleur;

import java.util.List;
import java.util.ArrayList;

import javax.swing.JPanel;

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


public class PanelAffichage extends JPanel
{
	private Controleur      ctrl            ;
	private List<String>    lstNomClasse    ; 
	private List<String>    lstNomAttributs ;
	private List<String>    lstNomMethodes  ;
	private List<Rectangle> lstBoites       ;
	
	public PanelAffichage(Controleur ctrl )
	{
		this.ctrl = ctrl ; 
		this.setLayout(new BorderLayout());
		this.lstBoites = new ArrayList<Rectangle>();

		/*------------------------------------- */
		/*      Création des composants         */
		/*------------------------------------- */

		
		

		/*------------------------------------- */
		/*   Positionnement des composants      */
		/*------------------------------------- */



		
		/*------------------------------------- */
		/*     Activation des composants        */
		/*------------------------------------- */

		

	
	}



	public void paintComponent(Graphics g)
	{
		super.paintComponent(g);
		
		Graphics2D g2d = (Graphics2D) g;

		this.dessinerRectangle(g2d);
		this.dessinerLien(g2d);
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
		
		 
		
		this.lstBoites.clear();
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
			int hMeth = lstNomMethodes.size()  * hLigne;

			int x = this.ctrl.getPosX(lstNomClasse.get(cpt));
			int y = this.ctrl.getPosY(lstNomClasse.get(cpt));

			int largeurBox = largeur + 10;
			int hauteurBox = hNom + hAtt + hMeth + 10;

			g.drawRect(x, y, largeurBox, hauteurBox);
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
		// [indexBoite][0:Haut, 1:Bas, 2:Gauche, 3:Droite]
		int[][] nbLiensParCote = new int[this.lstBoites.size()][4];

		for (int i = 0; i < this.ctrl.getNbRelations(); i++)
		{
			String nomDep  = this.ctrl.getRelationDepart(i);
			String nomArr  = this.ctrl.getRelationArrivee(i);
			String typeRel = this.ctrl.getRelationType(i);
			String multDep = this.ctrl.getRelationMultDepart(i);
			String multArr = this.ctrl.getRelationMultArrive(i);

			// Si la multiplicité est 1 de chaque côté, on ne les affiche pas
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

			// Gestion du trait pointillé pour les implémentations ou dépendances
			String t = typeRel.toUpperCase();
			boolean estPointille = t.contains("IMPLEMENTATION") || t.contains("REALISATION") || t.contains("DEPENDANCE");
			Stroke traitPrecedent = g2.getStroke();
			if (estPointille)
			{
				g2.setStroke(new BasicStroke(1.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
											 10.0f, new float[]{5.0f, 5.0f}, 0.0f));
			}

			// CAS 1 : La classe a un lien vers ELLE-MÊME (association réflexive)
			if (idxDep == idxArr)
			{
				int nDroit = nbLiensParCote[idxDep][3]++;
				int nHaut  = nbLiensParCote[idxDep][0]++;

				int decSortie   = 15 + nDroit * 12;
				int decEntree   = 15 + nHaut * 12;
				int margeBoucle = 25 + nDroit * 10;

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

			if (Math.abs(dx) > Math.abs(dy))
			{
				int coteA = (dx > 0) ? 3 : 2; // 3 = Droite, 2 = Gauche
				int coteB = (dx > 0) ? 2 : 3;

				int nA = nbLiensParCote[idxDep][coteA]++;
				int nB = nbLiensParCote[idxArr][coteB]++;

				int decY_A = ((nA + 1) / 2) * 15 * (nA % 2 == 0 ? -1 : 1);
				int decY_B = ((nB + 1) / 2) * 15 * (nB % 2 == 0 ? -1 : 1);

				xDep = (dx > 0) ? (boxA.x + boxA.width) : boxA.x;
				yDep = Math.max(boxA.y + 8, Math.min(boxA.y + boxA.height - 8, (int) boxA.getCenterY() + decY_A));

				xArr = (dx > 0) ? boxB.x : (boxB.x + boxB.width);
				yArr = Math.max(boxB.y + 8, Math.min(boxB.y + boxB.height - 8, (int) boxB.getCenterY() + decY_B));
			}
			else
			{
				int coteA = (dy > 0) ? 1 : 0; // 1 = Bas, 0 = Haut
				int coteB = (dy > 0) ? 0 : 1;

				int nA = nbLiensParCote[idxDep][coteA]++;
				int nB = nbLiensParCote[idxArr][coteB]++;

				int decX_A = ((nA + 1) / 2) * 15 * (nA % 2 == 0 ? -1 : 1);
				int decX_B = ((nB + 1) / 2) * 15 * (nB % 2 == 0 ? -1 : 1);

				xDep = Math.max(boxA.x + 8, Math.min(boxA.x + boxA.width - 8, (int) boxA.getCenterX() + decX_A));
				yDep = (dy > 0) ? (boxA.y + boxA.height) : boxA.y;

				xArr = Math.max(boxB.x + 8, Math.min(boxB.x + boxB.width - 8, (int) boxB.getCenterX() + decX_B));
				yArr = (dy > 0) ? boxB.y : (boxB.y + boxB.height);
			}

			// 1. Chercher d'abord si une boîte coupe le segment [Dep -> Arr]
			Rectangle obstacle = null;
			for (Rectangle box : this.lstBoites)
			{
				if (box == boxA || box == boxB) continue;

				if (box.intersectsLine(xDep, yDep, xArr, yArr))
				{
					obstacle = box;
					break;
				}
			}

			// 2. Tracer le lien, son embout et ses multiplicités
			int xCentreLien, yCentreLien;

			if (obstacle == null)
			{
				g2.drawLine(xDep, yDep, xArr, yArr);
				g2.setStroke(traitPrecedent);

				this.dessinerEmbout(g2, xDep, yDep, xArr, yArr, typeRel);
				this.dessinerMultiplicite(g2, xDep, yDep, xArr, yArr, multDep);
				this.dessinerMultiplicite(g2, xArr, yArr, xDep, yDep, multArr);

				xCentreLien = (xDep + xArr) / 2;
				yCentreLien = (yDep + yArr) / 2;
			}
			else
			{
				int xMilieu, yMilieu;
				if (Math.abs(dx) > Math.abs(dy))
				{
					xMilieu = (xDep + xArr) / 2;
					yMilieu = (obstacle.getCenterY() > (yDep + yArr) / 2.0)
							  ? (obstacle.y - 20)
							  : (obstacle.y + obstacle.height + 20);
				}
				else
				{
					xMilieu = (obstacle.getCenterX() > (xDep + xArr) / 2.0)
							  ? (obstacle.x - 20)
							  : (obstacle.x + obstacle.width + 20);
					yMilieu = (yDep + yArr) / 2;
				}

				g2.drawLine(xDep, yDep, xMilieu, yMilieu);
				g2.drawLine(xMilieu, yMilieu, xArr, yArr);
				g2.setStroke(traitPrecedent);

				this.dessinerEmbout(g2, xMilieu, yMilieu, xArr, yArr, typeRel);
				this.dessinerMultiplicite(g2, xDep, yDep, xMilieu, yMilieu, multDep);
				this.dessinerMultiplicite(g2, xArr, yArr, xMilieu, yMilieu, multArr);

				xCentreLien = xMilieu;
				yCentreLien = yMilieu;
			}

			// CAS 3 : Classe-association (trait pointillé depuis le milieu du lien vers boxAssoc)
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
		else if (t.contains("AGREGATION") || t.contains("COMPOSITION"))
		{
			int xArriere = (int) (x2 - 2 * taille * Math.cos(angle));
			int yArriere = (int) (y2 - 2 * taille * Math.sin(angle));

			Polygon losange = new Polygon(
				new int[]{x2, xGauche, xArriere, xDroite},
				new int[]{y2, yGauche, yArriere, yDroite},
				4
			);

			Color ancien = g2.getColor();
			g2.setColor(t.contains("COMPOSITION") ? ancien : Color.WHITE);
			g2.fillPolygon(losange);
			g2.setColor(ancien);
			g2.drawPolygon(losange);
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

		// Avancer de 16 px le long du lien depuis le bord de la boîte
		int xSurLigne = (int) (xAncre + (dx / norme) * 16);
		int ySurLigne = (int) (yAncre + (dy / norme) * 16);

		int xTexte, yTexte;
		if (Math.abs(dx) >= Math.abs(dy))
		{
			// Ligne horizontale ou oblique : toujours AU-DESSUS de la ligne (y - 6)
			xTexte = xSurLigne;
			yTexte = ySurLigne - 6;
		}
		else
		{
			// Ligne verticale : juste à droite du trait
			xTexte = xSurLigne + 6;
			yTexte = ySurLigne;
		}

		g2.drawString(mult, xTexte, yTexte);
	}
}