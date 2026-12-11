package code.vue;

import code.Controleur;

import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

import javax.swing.*;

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
import java.awt.Point;


public class PanelAffichage extends JPanel implements AdjustmentListener 
{
	private static final Font POLICE_NORMALE    = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
	private static final Font POLICE_TITRE      = new Font(Font.SANS_SERIF, Font.BOLD , 16);
	private static final int  MARGE             = 5;
	private static final Stroke TRAIT_POINTILLE = new BasicStroke(1.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, new float[]{5.0f, 5.0f}, 0.0f);
	private static final int ECART_LIENS        = 15;  // décalage entre deux liens sur un même côté
	private static final int MARGE_COIN         = 8;   // un lien ne s'accroche pas à moins de 8 px d'un coin
	private static final int DISTANCE_COULOIR   = 20;  // distance entre un obstacle et le couloir qui le contourne
	private static final int DISTANCE_VIRAGE    = 15;  // distance entre un obstacle et le virage avant/après
		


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
		

		this.nomSelection   = "";
		this.estSelectionne = false ; 

		GererSouris gereSouris = new GererSouris();
		this.addMouseListener      (gereSouris);
		this.addMouseMotionListener(gereSouris);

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
		Graphics2D g2d;
		int        dX;
		int        dY;

		//Instruction
		super.paintComponent(g);

		g2d    = (Graphics2D) g.create();
		dX = this.sbHorizontale.getValue();
		dY = this.sbVerticale  .getValue();

		g2d.translate( - dX , - dY );

		this.dessinerRectangle(g2d);
		this.dessinerLien(g2d);

		g2d.dispose();
	}


	public void dessinerRectangle(Graphics2D g)
	{
		this.lstBoites.clear();

		FontMetrics metriquesNormales = g.getFontMetrics(POLICE_NORMALE);
		FontMetrics metriquesTitre    = g.getFontMetrics(POLICE_TITRE);
		int hauteurLigne = metriquesNormales.getHeight();
		int hauteurTitre = metriquesTitre   .getHeight();

		this.lstNomClasse = this.ctrl.getNomClasse();

		for (String nomClasse : this.lstNomClasse)
		{
			this.lstNomAttributs = this.ctrl.getNomAttribut(nomClasse);
			this.lstNomMethodes  = this.ctrl.getNomMethode (nomClasse);

			//Trois petit points ... si un membre n'est pas afficher 
			if (this.lstNomAttributs.size() < this.ctrl.getTousLesAttributs(nomClasse).size())
				this.lstNomAttributs.add("...");

			if (this.lstNomMethodes.size() < this.ctrl.getToutesLesMethodes(nomClasse).size())
				this.lstNomMethodes.add("...");
	
			// Largeur du texte le plus large (titre, attributs ou méthodes)
			int largeurTexteMax = metriquesTitre.stringWidth(nomClasse);
			
			for (String attribut : this.lstNomAttributs)
				largeurTexteMax = Math.max(largeurTexteMax, metriquesNormales.stringWidth(attribut));
			
			for (String methode : this.lstNomMethodes)
				largeurTexteMax = Math.max(largeurTexteMax, metriquesNormales.stringWidth(methode));

			int xBoite = this.ctrl.getPosX(nomClasse);
			int yBoite = this.ctrl.getPosY(nomClasse);

			int hauteurZoneAttributs = this.lstNomAttributs.size() * hauteurLigne;
			int hauteurZoneMethodes  = this.lstNomMethodes .size() * hauteurLigne;

			int largeurBoite = largeurTexteMax + 2 * MARGE;
			int hauteurBoite = hauteurTitre + hauteurZoneAttributs + hauteurZoneMethodes + 2 * MARGE;

			// Sélection
			this.estSelectionne = nomClasse.equals(this.nomSelection);

			// Cadre
			g.setColor(this.estSelectionne ? Color.BLUE : Color.BLACK);
			g.setStroke(new BasicStroke(2.5f));
			g.drawRect(xBoite, yBoite, largeurBoite, hauteurBoite);
			g.setStroke(new BasicStroke(1.0f));
			g.setColor(Color.BLACK);

			this.lstBoites.add(new Rectangle(xBoite, yBoite, largeurBoite, hauteurBoite));

			// Titre centré
			int xTitre = xBoite + (largeurBoite - metriquesTitre.stringWidth(nomClasse)) / 2;
			int yTitre = yBoite + metriquesTitre.getAscent();
			g.setFont(POLICE_TITRE);
			g.drawString(nomClasse, xTitre, yTitre);

			// Séparateur titre / attributs
			int ySeparateurTitre = yBoite + hauteurTitre;
			g.drawLine(xBoite, ySeparateurTitre, xBoite + largeurBoite, ySeparateurTitre);

			// Attributs
			g.setFont(POLICE_NORMALE);
			this.dessinerListe(g, metriquesNormales, this.lstNomAttributs, xBoite, ySeparateurTitre);

			// Séparateur attributs / méthodes
			int ySeparateurMethodes = ySeparateurTitre + hauteurZoneAttributs;
			g.drawLine(xBoite, ySeparateurMethodes, xBoite + largeurBoite, ySeparateurMethodes);

			// Méthodes
			this.dessinerListe(g, metriquesNormales, this.lstNomMethodes, xBoite, ySeparateurMethodes);
		}
	}

	private void dessinerListe(Graphics2D g, FontMetrics metriques, List<String> lstTextes, int xBoite, int yDebutZone)
	{
		int yLigne = yDebutZone + metriques.getAscent();
		for (String texte : lstTextes)
		{
			g.drawString(texte, xBoite + MARGE, yLigne);
			yLigne += metriques.getHeight();
		}
	}

	public void dessinerLien(Graphics2D g2)
	{
		// [indexBoite][0:Haut, 1:Bas, 2:Gauche, 3:Droite] : nombre de liens déjà accrochés à chaque côté
		int[][] nbLiensParCote = new int[this.lstBoites.size()][4];

		// Couloirs déjà pris, pour que deux liens ne se superposent pas
		List<Integer> couloirsX = new ArrayList<Integer>();
		List<Integer> couloirsY = new ArrayList<Integer>();

		for (int i = 0; i < this.ctrl.getNbRelations(); i++)
		{
			int indexDepart  = this.lstNomClasse.indexOf(this.ctrl.getRelationDepart (i));
			int indexArrivee = this.lstNomClasse.indexOf(this.ctrl.getRelationArrivee(i));
			
			if (indexDepart == -1 || indexArrivee == -1) 
				continue;

			String typeRelation = this.ctrl.getRelationType(i);
			String multDepart   = this.ctrl.getRelationMultDepart(i);
			String multArrivee  = this.ctrl.getRelationMultArrive(i);

			// Une relation 1 -- 1 n'affiche pas ses multiplicités
			if (this.estUn(multDepart) && this.estUn(multArrivee))
			{
				multDepart  = null;
				multArrivee = null;
			}

			boolean estReflexive = (indexDepart == indexArrivee);

			List<Point> chemin = estReflexive
				? this.calculerCheminReflexif(this.lstBoites.get(indexDepart), nbLiensParCote[indexDepart])
				: this.calculerCheminEntreDeuxClasses(indexDepart, indexArrivee, nbLiensParCote, couloirsX, couloirsY);

			this.dessinerChemin(g2, chemin, typeRelation, multDepart, multArrivee);

			if (!estReflexive)
				this.dessinerLienClasseAssociation(g2, i, this.milieuDuChemin(chemin));
		}
	}

	/* ------------------------------------------------------------ */
	/*                     CALCUL DES CHEMINS                       */
	/* ------------------------------------------------------------ */

	/** Boucle qui sort à droite de la boîte et revient par le haut. */
	private List<Point> calculerCheminReflexif(Rectangle boite, int[] nbLiensParCote)
	{
		int rangDroite = nbLiensParCote[3]++;
		int rangHaut   = nbLiensParCote[0]++;

		int margeBoucle = 25 + rangDroite * 12;

		int xDepart  = boite.x + boite.width;
		int yDepart  = Math.min(boite.y + boite.height - MARGE_COIN, boite.y + 15 + rangDroite * 12);
		int xArrivee = Math.max(boite.x + MARGE_COIN, boite.x + boite.width - (15 + rangHaut * 12));
		int yArrivee = boite.y;

		int xBoucle = xDepart  + margeBoucle;
		int yBoucle = yArrivee - margeBoucle;

		return Arrays.asList( new Point(xDepart , yDepart), new Point(xBoucle , yDepart), new Point(xBoucle , yBoucle), 
		                      new Point(xArrivee, yBoucle), new Point(xArrivee, yArrivee));
	}

	/**
	 * Lien entre deux classes différentes.
	 * Un lien vertical est ramené à un lien horizontal en échangeant x et y,
	 * le calcul n'est donc écrit qu'une seule fois.
	 */
	private List<Point> calculerCheminEntreDeuxClasses(int indexDepart, int indexArrivee, int[][] nbLiensParCote, List<Integer> couloirsX, List<Integer> couloirsY )
	{
		Rectangle boiteDepart  = this.lstBoites.get(indexDepart);
		Rectangle boiteArrivee = this.lstBoites.get(indexArrivee);

		double dx = boiteArrivee.getCenterX() - boiteDepart.getCenterX();
		double dy = boiteArrivee.getCenterY() - boiteDepart.getCenterY();

		boolean horizontal  = Math.abs(dx) > Math.abs(dy);
		boolean sensPositif = horizontal ? dx > 0 : dy > 0;   // vers la droite ou vers le bas

		// 0:Haut 1:Bas 2:Gauche 3:Droite
		int premierCote = horizontal ? 2 : 0;
		int rangDepart  = nbLiensParCote[indexDepart ][premierCote + (sensPositif ? 1 : 0)]++;
		int rangArrivee = nbLiensParCote[indexArrivee][premierCote + (sensPositif ? 0 : 1)]++;

		// Toutes les autres boîtes sont des obstacles possibles
		List<Rectangle> obstacles = new ArrayList<Rectangle>();
		for (Rectangle boite : this.lstBoites)
			if (boite != boiteDepart && boite != boiteArrivee)
				obstacles.add(horizontal ? boite : this.transposer(boite));

		List<Point> chemin = this.calculerCheminHorizontal(	horizontal ? boiteDepart  : this.transposer(boiteDepart),
			                                                horizontal ? boiteArrivee : this.transposer(boiteArrivee),
			                                                obstacles, sensPositif, rangDepart, rangArrivee,
			                                                horizontal ? couloirsX : couloirsY,    // couloirs dans le sens du lien
			                                                horizontal ? couloirsY : couloirsX);   // couloirs en travers du lien

		// Retour au repère d'origine pour un lien vertical
		if (!horizontal)
			for (int cpt = 0; cpt < chemin.size(); cpt++)
				chemin.set(cpt, this.transposer(chemin.get(cpt)));

		return chemin;
	}

	/**
	 * Chemin d'un lien horizontal : ligne droite si possible, sinon 3 segments,
	 * et dans les deux cas contournement s'il y a un obstacle sur le trajet.
	 */
	private List<Point> calculerCheminHorizontal(Rectangle boiteDepart, Rectangle boiteArrivee, List<Rectangle> obstacles,
												boolean versLaDroite, int rangDepart, int rangArrivee,
												List<Integer> couloirsX, List<Integer> couloirsY)
	{
		int xDepart  = versLaDroite ? boiteDepart.x + boiteDepart.width : boiteDepart.x;
		int xArrivee = versLaDroite ? boiteArrivee.x : boiteArrivee.x + boiteArrivee.width;
		int yDepart  = this.positionSurCote(boiteDepart , rangDepart );
		int yArrivee = this.positionSurCote(boiteArrivee, rangArrivee);

		// Premiers liens des deux côtés et départ en face de l'arrivée : on aligne pour avoir un trait droit
		if (rangDepart == 0 && rangArrivee == 0 && yDepart >= boiteArrivee.y + MARGE_COIN && yDepart <= boiteArrivee.y + boiteArrivee.height - MARGE_COIN )
		{
			yArrivee = yDepart;
		}

		Point depart  = new Point(xDepart , yDepart );
		Point arrivee = new Point(xArrivee, yArrivee);

		// 1) Chemin direct : ligne droite, ou 3 segments avec un couloir au milieu
		boolean ligneDroite = (yDepart == yArrivee) && !this.estProche(couloirsY, yDepart, 10);
		int     xMilieu     = 0;
		List<Point> chemin;

		if (ligneDroite)
		{
			chemin = Arrays.asList(depart, arrivee);
		}
		else
		{
			xMilieu = this.trouverCouloirLibre((xDepart + xArrivee) / 2, couloirsX, obstacles, true, yDepart, yArrivee);
			couloirsX.add(xMilieu);
			chemin = Arrays.asList(depart, new Point(xMilieu, yDepart), new Point(xMilieu, yArrivee), arrivee);
		}

		Rectangle obstacle = this.trouverObstacleSurChemin(obstacles, chemin);
		if (obstacle == null)
		{
			if (ligneDroite) couloirsY.add(yDepart);
			return chemin;
		}

		// 2) Il y a un obstacle : on le contourne par le haut ou par le bas
		boolean contournerParLeHaut = obstacle.getCenterY() > (yDepart + yArrivee) / 2.0;
		int yInitial = contournerParLeHaut ? obstacle.y - DISTANCE_COULOIR : obstacle.y + obstacle.height + DISTANCE_COULOIR;

		int yContournement = this.trouverCouloirLibre(yInitial, couloirsY, obstacles, false, xDepart, xArrivee);
		couloirsY.add(yContournement);

		// Sans couloir milieu (ligne droite), on se base sur le centre de l'obstacle : on longe l'obstacle
		int xReference = ligneDroite ? (int) obstacle.getCenterX() : xMilieu;

		int xAvantObstacle = versLaDroite ? Math.min(xReference, obstacle.x - DISTANCE_VIRAGE) : Math.max(xReference, obstacle.x + obstacle.width + DISTANCE_VIRAGE);
		int xApresObstacle = versLaDroite ? Math.max(xReference, obstacle.x + obstacle.width + DISTANCE_VIRAGE)	: Math.min(xReference, obstacle.x - DISTANCE_VIRAGE);

		return Arrays.asList(depart, new Point(xAvantObstacle, yDepart)       , new Point(xAvantObstacle, yContournement),
							         new Point(xApresObstacle, yContournement), new Point(xApresObstacle, yArrivee), arrivee);
	}

	/** Position du point d'accroche sur un côté : au centre, puis en alternant haut/bas pour chaque lien suivant. */
	private int positionSurCote(Rectangle boite, int rang)
	{
		int decalage = ((rang + 1) / 2) * ECART_LIENS * (rang % 2 == 0 ? -1 : 1);

		return Math.max(boite.y + MARGE_COIN, Math.min(boite.y + boite.height - MARGE_COIN, (int) boite.getCenterY() + decalage));
	}

	/* ------------------------------------------------------------ */
	/*                  OBSTACLES ET COULOIRS                       */
	/* ------------------------------------------------------------ */

	private Rectangle trouverObstacle(List<Rectangle> obstacles, int x1, int y1, int x2, int y2)
	{
		for (Rectangle obstacle : obstacles)
			if (obstacle.intersectsLine(x1, y1, x2, y2)) return obstacle;
		return null;
	}

	private Rectangle trouverObstacleSurChemin(List<Rectangle> obstacles, List<Point> chemin)
	{
		for (int cpt = 0; cpt < chemin.size() - 1; cpt++)
		{
			Point a = chemin.get(cpt);
			Point b = chemin.get(cpt + 1);

			Rectangle obstacle = this.trouverObstacle(obstacles, a.x, a.y, b.x, b.y);
			if (obstacle != null) 
				return obstacle;
		}
		return null;
	}

	/**
	 * Cherche un couloir libre autour de valeurInitiale (0, +14, -14, +28, -28...).
	 * couloirVertical = true  : couloir à x = valeur, de y = debut à y = fin
	 * couloirVertical = false : couloir à y = valeur, de x = debut à x = fin
	 */
	private int trouverCouloirLibre(int valeurInitiale, List<Integer> couloirsPris, List<Rectangle> obstacles, boolean couloirVertical, int debut, int fin)
	{
		int valeur = valeurInitiale;
		int essai  = 0;

		while (essai < 30 && !this.couloirEstLibre(valeur, couloirsPris, obstacles, couloirVertical, debut, fin))
		{
			int signe = (essai % 2 == 0) ? 1 : -1;
			valeur    = valeurInitiale + signe * ((essai / 2) + 1) * 14;
			essai++;
		}
		return valeur;
	}

	private boolean couloirEstLibre(int valeur, List<Integer> couloirsPris, List<Rectangle> obstacles, boolean couloirVertical, int debut, int fin)
	{
		if (this.estProche(couloirsPris, valeur, 12)) return false;

		return couloirVertical ? this.trouverObstacle(obstacles, valeur, debut, valeur, fin) == null : this.trouverObstacle(obstacles, debut, valeur, fin, valeur) == null;
	}

	/* ------------------------------------------------------------ */
	/*                          DESSIN                              */
	/* ------------------------------------------------------------ */

	/** Trace le chemin, puis l'embout au bout et les multiplicités aux deux extrémités. */
	private void dessinerChemin(Graphics2D g2, List<Point> chemin, String typeRelation, String multDepart, String multArrivee)
	{
		Stroke traitPrecedent = g2.getStroke();
		if (this.typeContient(typeRelation, "IMPLEMENTATION", "REALISATION", "DEPENDANCE"))
			g2.setStroke(TRAIT_POINTILLE);

		for (int cpt = 0; cpt < chemin.size() - 1; cpt++)
		{
			Point a = chemin.get(cpt);
			Point b = chemin.get(cpt + 1);
			g2.drawLine(a.x, a.y, b.x, b.y);
		}

		g2.setStroke(traitPrecedent);

		Point depart       = chemin.get(0);
		Point apresDepart  = chemin.get(1);
		Point arrivee      = chemin.get(chemin.size() - 1);
		Point avantArrivee = chemin.get(chemin.size() - 2);

		this.dessinerEmbout       (g2, avantArrivee.x, avantArrivee.y, arrivee.x, arrivee.y, typeRelation);
		this.dessinerMultiplicite (g2, depart.x , depart.y , apresDepart .x, apresDepart .y, multDepart );
		this.dessinerMultiplicite (g2, arrivee.x, arrivee.y, avantArrivee.x, avantArrivee.y, multArrivee);
	}

	/** Trait pointillé entre le milieu du lien et la classe-association (s'il y en a une). */
	private void dessinerLienClasseAssociation(Graphics2D g2, int indexRelation, Point milieuLien)
	{
		String nomAssociation = this.ctrl.getRelationClassAssoc(indexRelation);
		if (nomAssociation == null) return;

		int indexAssociation = this.lstNomClasse.indexOf(nomAssociation);
		if (indexAssociation == -1) return;

		Rectangle boite = this.lstBoites.get(indexAssociation);
		double dx = boite.getCenterX() - milieuLien.x;
		double dy = boite.getCenterY() - milieuLien.y;

		Point cible;
		if (Math.abs(dx) > Math.abs(dy))
			cible = new Point(dx > 0 ? boite.x : boite.x + boite.width, (int) boite.getCenterY());
		else
			cible = new Point((int) boite.getCenterX(), dy > 0 ? boite.y : boite.y + boite.height);

		Stroke traitPrecedent = g2.getStroke();
		g2.setStroke(TRAIT_POINTILLE);
		g2.drawLine(milieuLien.x, milieuLien.y, cible.x, cible.y);
		g2.setStroke(traitPrecedent);
	}

	private void dessinerEmbout(Graphics2D g2, int xOrigine, int yOrigine, int xPointe, int yPointe, String type)
	{
		boolean estTriangle = this.typeContient(type, "HERITAGE", "GENERALISATION", "IMPLEMENTATION", "REALISATION");
		boolean estFleche   = this.typeContient(type, "UNIDIRECTIONNEL", "DEPENDANCE", "NAVIGABLE");
		
		if (!estTriangle && !estFleche) 
			return;

		double angle  = Math.atan2(yPointe - yOrigine, xPointe - xOrigine);
		int    taille = 12;

		int xGauche = (int) (xPointe - taille * Math.cos(angle - Math.PI / 6));
		int yGauche = (int) (yPointe - taille * Math.sin(angle - Math.PI / 6));
		int xDroite = (int) (xPointe - taille * Math.cos(angle + Math.PI / 6));
		int yDroite = (int) (yPointe - taille * Math.sin(angle + Math.PI / 6));

		if (estTriangle)
		{
			Polygon triangle = new Polygon(new int[]{xPointe, xGauche, xDroite}, new int[]{yPointe, yGauche, yDroite}, 3);
			Color couleurPrecedente = g2.getColor();
			g2.setColor(Color.WHITE);
			g2.fillPolygon(triangle);
			g2.setColor(couleurPrecedente);
			g2.drawPolygon(triangle);
		}
		else
		{
			g2.drawLine(xPointe, yPointe, xGauche, yGauche);
			g2.drawLine(xPointe, yPointe, xDroite, yDroite);
		}
	}

	/* ------------------------------------------------------------ */
	/*                    PETITS OUTILS                             */
	/* ------------------------------------------------------------ */

	/** Milieu du segment central du chemin : c'est là que s'accroche le lien vers la classe-association. */
	private Point milieuDuChemin(List<Point> chemin)
	{
		int indexSegment = (chemin.size() - 1) / 2;
		Point a = chemin.get(indexSegment);
		Point b = chemin.get(indexSegment + 1);
		return new Point((a.x + b.x) / 2, (a.y + b.y) / 2);
	}

	/** Échange x et y : sert à traiter un lien vertical comme un lien horizontal. */
	private Rectangle transposer(Rectangle r) { return new Rectangle(r.y, r.x, r.height, r.width); }
	private Point     transposer(Point p)     { return new Point(p.y, p.x); }

	private boolean typeContient(String type, String... motsCles)
	{
		String typeMajuscules = type.toUpperCase();
		for (String mot : motsCles)
			if (typeMajuscules.contains(mot)) return true;
		return false;
	}

	private boolean estUn(String multiplicite)
	{
		return multiplicite != null && multiplicite.trim().equals("1");
	}


	private boolean estProche(List<Integer> liste, int valeur, int marge)
	{
		for (int v : liste)
		{
			if (Math.abs(v - valeur) < marge) return true;
		}
		return false;
	}

	public String getNomClasseClique ()
	{
		return this.nomSelection;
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
			// Conversion des coordonnées écran vers les coordonnées du diagramme
			int xReel = e.getX() + PanelAffichage.this.sbHorizontale.getValue();
			int yReel = e.getY() + PanelAffichage.this.sbVerticale  .getValue();

			PanelAffichage.this.nomSelection = null;

			// On cherche la boîte sous la souris avec les coordonnées réelles
			for (int cpt = 0; cpt < PanelAffichage.this.lstBoites.size(); cpt++)
			{
				if (PanelAffichage.this.lstBoites.get(cpt).contains(xReel, yReel))
				{
					PanelAffichage.this.nomSelection = PanelAffichage.this.lstNomClasse.get(cpt);
					PanelAffichage.this.ctrl.setNomClasseSelected(PanelAffichage.this.nomSelection);
				}
			}

			this.posX = xReel;
			this.posY = yReel;


			PanelAffichage.this.repaint();
		}

		public void mouseDragged(MouseEvent e)
		{
			if (PanelAffichage.this.nomSelection != null)
			{
				int xReel = e.getX() + PanelAffichage.this.sbHorizontale.getValue();
				int yReel = e.getY() + PanelAffichage.this.sbVerticale  .getValue();

				PanelAffichage.this.ctrl.deplacerClasse(PanelAffichage.this.nomSelection,
														xReel - this.posX,
														yReel - this.posY);
				this.posX = xReel;
				this.posY = yReel;

				PanelAffichage.this.repaint();
			}
		}
	}
}