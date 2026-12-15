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
import java.awt.BasicStroke;
import java.awt.Stroke;
import java.awt.Color;
import java.awt.event.*;
import java.awt.geom.Rectangle2D;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.awt.geom.Path2D;
//Fichier pdf 
import java.awt.print.PageFormat;
import java.awt.print.Printable;

public class PanelAffichage extends JPanel implements AdjustmentListener, Printable 
{
	private static final Font   POLICE_NORMALE    = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
	private static final Font   POLICE_TITRE      = new Font(Font.SANS_SERIF, Font.BOLD , 16);
	private static final int    MARGE             = 5;
	private static final Stroke TRAIT_POINTILLE   = new BasicStroke(1.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, new float[]{5.0f, 5.0f}, 0.0f);
	private static final int    ECART_LIENS       = 15;  // décalage entre deux liens sur un même côté
	private static final int    MARGE_COIN        = 8;   // un lien ne s'accroche pas à moins de 8 px d'un coin
	private static final int    DISTANCE_COULOIR  = 20;  // distance entre un obstacle et le couloir qui le contourne
	private static final int    DISTANCE_VIRAGE   = 15;  // distance entre un obstacle et le virage avant/après

	private Controleur               ctrl            ;
	private PanelZoom                panelZoom       ;
	private List<String>             lstNomClasse    ; 
	private List<String>             lstNomAttributs ;
	private List<String>             lstNomMethodes  ;
	private List<Rectangle2D.Double> lstBoites       ;

	private String  nomSelection   ; // nom de la classe cliquée 
	private boolean estSelectionne ; 

	private JScrollBar sbHorizontale ; 
	private JScrollBar sbVerticale   ;

	private double zoom = 1.0;

	public PanelAffichage(Controleur ctrl)
	{
		/*------------------------------------- */
		/*      Création des composants         */
		/*------------------------------------- */

		this.ctrl = ctrl; 
		this.setLayout(new BorderLayout());
		this.lstBoites = new ArrayList<Rectangle2D.Double>();
		
		this.sbHorizontale = new JScrollBar(JScrollBar.HORIZONTAL, 0, 40, 0, 1500);
		this.sbVerticale   = new JScrollBar(JScrollBar.VERTICAL  , 0, 40, 0, 1500);

		this.nomSelection   = "";
		this.estSelectionne = false; 

		GererSouris gereSouris = new GererSouris();
		this.addMouseListener      (gereSouris);
		this.addMouseMotionListener(gereSouris);
		this.addMouseWheelListener (gereSouris);

		/*------------------------------------- */
		/*     Activation des composants        */
		/*------------------------------------- */

		this.add(this.sbHorizontale, BorderLayout.SOUTH);
		this.add(this.sbVerticale  , BorderLayout.EAST);

		this.sbHorizontale.addAdjustmentListener(this);
		this.sbVerticale  .addAdjustmentListener(this);
	}

	public void setZoom(double zoom)
	{
		this.zoom = zoom;
		this.repaint();
	}

	public void setPanelZoom(PanelZoom panelZoom)
	{
		this.panelZoom = panelZoom;
	}

	public void adjustmentValueChanged(AdjustmentEvent e) 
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
		Graphics2D g2d;
		int        dX;
		int        dY;

		super.paintComponent(g);

		g2d = (Graphics2D) g.create();
		dX  = this.sbHorizontale.getValue();
		dY  = this.sbVerticale  .getValue();

		g2d.translate(-dX, -dY);
		g2d.scale(this.zoom, this.zoom);

		this.dessinerRectangle(g2d);
		this.dessinerLien(g2d);

		g2d.dispose();
	}

	/* ------------------------------------------------------------ */
	/*                 DISPOSITION AUTOMATIQUE                      */
	/* ------------------------------------------------------------ */

	/**
	 * Replace toutes les classes pour limiter les croisements de liens.
	 * À appeler depuis un bouton (via le contrôleur).
	 */
	public void organiserAutomatiquement()
	{
		List<String> lstNoms = this.ctrl.getNomClasse();
		int          nb      = lstNoms.size();

		if (nb == 0) 
			return;

		FontMetrics metriquesNormales = this.getFontMetrics(POLICE_NORMALE);
		FontMetrics metriquesTitre    = this.getFontMetrics(POLICE_TITRE);

		// 1) Taille réelle de chaque boîte (la même que celle utilisée pour le dessin)
		double[] largeurs = new double[nb];
		double[] hauteurs = new double[nb];

		for (int i = 0; i < nb; i++)
		{
			MesuresBoite mesures = this.mesurerBoite(lstNoms.get(i), metriquesTitre, metriquesNormales);

			largeurs[i] = mesures.largeur;
			hauteurs[i] = mesures.hauteur;
		}

		// 2) Les liens : l'héritage impose une hiérarchie, les autres relations servent à ordonner
		DispositionAuto disposition = new DispositionAuto(largeurs, hauteurs);

		for (int i = 0; i < this.ctrl.getNbRelations(); i++)
		{
			int indexDepart  = lstNoms.indexOf(this.ctrl.getRelationDepart (i));
			int indexArrivee = lstNoms.indexOf(this.ctrl.getRelationArrivee(i));

			if (indexDepart == -1 || indexArrivee == -1 || indexDepart == indexArrivee) 
				continue;

			// Le triangle est dessiné côté arrivée : l'arrivée est donc le parent
			if (this.typeContient(this.ctrl.getRelationType(i), "HERITAGE", "GENERALISATION", "IMPLEMENTATION", "REALISATION"))
				disposition.ajouterHeritage(indexDepart, indexArrivee);
			else
				disposition.ajouterAssociation(indexDepart, indexArrivee);

			// Une classe-association se place près des deux classes qu'elle relie
			String nomAssociation = this.ctrl.getRelationClassAssoc(i);
			if (nomAssociation != null)
			{
				int indexAssociation = lstNoms.indexOf(nomAssociation);

				if (indexAssociation != -1)
				{
					disposition.ajouterAssociation(indexAssociation, indexDepart );
					disposition.ajouterAssociation(indexAssociation, indexArrivee);
				}
			}
		}

		// 3) Calcul puis déplacement de chaque classe (le contrôleur ne sait déplacer que de façon relative)
		double[][] positions = disposition.calculer();

		for (int i = 0; i < nb; i++)
		{
			String nomClasse = lstNoms.get(i);

			this.ctrl.deplacerClasse(nomClasse, positions[i][0] - this.ctrl.getPosX(nomClasse),
			                                    positions[i][1] - this.ctrl.getPosY(nomClasse));
		}

		this.sbHorizontale.setValue(0);
		this.sbVerticale  .setValue(0);
		this.repaint();
	}

	/* ------------------------------------------------------------ */
	/*                     DESSIN DES CLASSES                       */
	/* ------------------------------------------------------------ */

	/** Tout ce qui est nécessaire pour dessiner une boîte, calculé au même endroit pour le dessin et pour la disposition. */
	private static class MesuresBoite
	{
		String[]     lignesTitre      ;
		List<String> attributs        ;
		List<String> methodes         ;
		double       hauteurTitre     ;
		double       hauteurAttributs ;
		double       hauteurMethodes  ;
		double       largeur          ;
		double       hauteur          ;
	}

	private MesuresBoite mesurerBoite(String nomClasse, FontMetrics metriquesTitre, FontMetrics metriquesNormales)
	{
		MesuresBoite mesures = new MesuresBoite();

		String titre = this.ctrl.getTitreClasse(nomClasse);
		mesures.lignesTitre  = titre.split("\n", -1);
		mesures.hauteurTitre = mesures.lignesTitre.length * metriquesTitre.getHeight();

		// Copies : on ne modifie pas les listes du contrôleur en ajoutant "..." ou " "
		mesures.attributs = new ArrayList<String>(this.ctrl.getNomAttribut(nomClasse));
		mesures.methodes  = new ArrayList<String>(this.ctrl.getNomMethode (nomClasse));

		// Trois petits points si un membre n'est pas affiché
		if (mesures.attributs.size() < this.ctrl.getTousLesAttributs(nomClasse).size())
			mesures.attributs.add("...");

		if (mesures.methodes.size() < this.ctrl.getToutesLesMethodes(nomClasse).size())
			mesures.methodes.add("...");

		// Compartiment vide : une ligne "invisible" pour qu'il reste visible
		if (mesures.attributs.isEmpty())
			mesures.attributs.add(" ");

		if (mesures.methodes.isEmpty())
			mesures.methodes.add(" ");

		// Largeur du texte le plus large (titre, attributs ou méthodes)
		int largeurTexteMax = this.largeurMaxLigne(metriquesTitre, titre);

		for (String attribut : mesures.attributs)
			largeurTexteMax = Math.max(largeurTexteMax, this.largeurMaxLigne(metriquesNormales, attribut));

		for (String methode : mesures.methodes)
			largeurTexteMax = Math.max(largeurTexteMax, this.largeurMaxLigne(metriquesNormales, methode));

		int hauteurLigne = metriquesNormales.getHeight();

		mesures.hauteurAttributs = this.compterLignes(mesures.attributs) * hauteurLigne;
		mesures.hauteurMethodes  = this.compterLignes(mesures.methodes ) * hauteurLigne;

		mesures.largeur = largeurTexteMax + 2 * MARGE;
		mesures.hauteur = mesures.hauteurTitre + mesures.hauteurAttributs + mesures.hauteurMethodes + 2 * MARGE;

		return mesures;
	}

	public void dessinerRectangle(Graphics2D g)
	{
		this.lstBoites.clear();

		FontMetrics metriquesNormales = g.getFontMetrics(POLICE_NORMALE);
		FontMetrics metriquesTitre    = g.getFontMetrics(POLICE_TITRE);

		this.lstNomClasse = this.ctrl.getNomClasse();

		for (String nomClasse : this.lstNomClasse)
		{
			MesuresBoite mesures = this.mesurerBoite(nomClasse, metriquesTitre, metriquesNormales);

			this.lstNomAttributs = mesures.attributs;
			this.lstNomMethodes  = mesures.methodes ;

			double xBoite = this.ctrl.getPosX(nomClasse);
			double yBoite = this.ctrl.getPosY(nomClasse);

			// Sélection
			this.estSelectionne = nomClasse.equals(this.nomSelection);

			// Cadre
			Rectangle2D.Double boite = new Rectangle2D.Double(xBoite, yBoite, mesures.largeur, mesures.hauteur);
			g.setColor(this.estSelectionne ? Color.BLUE : Color.BLACK);
			g.setStroke(new BasicStroke(2.5f));
			g.draw(boite);
			g.setStroke(new BasicStroke(1.0f));
			g.setColor(Color.BLACK);

			this.lstBoites.add(boite);

			// Titre centré
			g.setFont(POLICE_TITRE);

			double yTitre = yBoite + metriquesTitre.getAscent();

			for (String ligne : mesures.lignesTitre)
			{
				double xTitre = xBoite + (mesures.largeur - metriquesTitre.stringWidth(ligne)) / 2.0;

				g.drawString(ligne, (float) xTitre, (float) yTitre);
				yTitre += metriquesTitre.getHeight();
			}

			// Séparateur titre / attributs
			double ySeparateurTitre = yBoite + mesures.hauteurTitre;
			g.draw(new Line2D.Double(xBoite, ySeparateurTitre, xBoite + mesures.largeur, ySeparateurTitre));

			// Attributs
			g.setFont(POLICE_NORMALE);
			this.dessinerListe(g, metriquesNormales, this.lstNomAttributs, xBoite, ySeparateurTitre);

			// Séparateur attributs / méthodes
			double ySeparateurMethodes = ySeparateurTitre + mesures.hauteurAttributs;
			g.draw(new Line2D.Double(xBoite, ySeparateurMethodes, xBoite + mesures.largeur, ySeparateurMethodes));

			// Méthodes
			this.dessinerListe(g, metriquesNormales, this.lstNomMethodes, xBoite, ySeparateurMethodes);

		}

		this.majScrollBars();
	}

	private void majScrollBars()
	{
		double maxX = 0;
		double maxY = 0;

		for (Rectangle2D.Double boite : this.lstBoites)
		{
			maxX = Math.max(maxX, boite.x + boite.width  + 30);
			maxY = Math.max(maxY, boite.y + boite.height + 30);
		}

		int largeurContenu = (int) Math.ceil(maxX * this.zoom);
		int hauteurContenu = (int) Math.ceil(maxY * this.zoom);
		int largeurPanel   = this.getWidth();
		int hauteurPanel   = this.getHeight();

		// Scrollbar horizontale
		boolean besoinH = largeurContenu > largeurPanel && largeurPanel > 0;
		if (this.sbHorizontale.isVisible() != besoinH)
		{
			this.sbHorizontale.setVisible(besoinH);
			this.revalidate();
		}

		if (besoinH)
		{
			int valH = Math.max(0, Math.min(this.sbHorizontale.getValue(), largeurContenu - largeurPanel));
			if (this.sbHorizontale.getMaximum() != largeurContenu || this.sbHorizontale.getVisibleAmount() != largeurPanel || this.sbHorizontale.getValue() != valH)
				this.sbHorizontale.setValues(valH, largeurPanel, 0, largeurContenu);
		}
		else if (this.sbHorizontale.getValue() != 0)
		{
			this.sbHorizontale.setValue(0);
		}

		// Scrollbar verticale
		boolean besoinV = hauteurContenu > hauteurPanel && hauteurPanel > 0;
		if (this.sbVerticale.isVisible() != besoinV)
		{
			this.sbVerticale.setVisible(besoinV);
			this.revalidate();
		}

		if (besoinV)
		{
			int valV = Math.max(0, Math.min(this.sbVerticale.getValue(), hauteurContenu - hauteurPanel));
			if (this.sbVerticale.getMaximum() != hauteurContenu || this.sbVerticale.getVisibleAmount() != hauteurPanel || this.sbVerticale.getValue() != valV)
				this.sbVerticale.setValues(valV, hauteurPanel, 0, hauteurContenu);
		}
		else if (this.sbVerticale.getValue() != 0)
		{
			this.sbVerticale.setValue(0);
		}
	}

	private void dessinerListe(Graphics2D g, FontMetrics metriques, List<String> lstTextes, double xBoite, double yDebutZone)
	{
		double yLigne = yDebutZone + metriques.getAscent();

		for (String texte : lstTextes)
		{
			String[] lignes = texte.split("\n", -1);

			for (String ligne : lignes)
			{
				g.drawString(ligne, (float) (xBoite + MARGE), (float) yLigne);
				yLigne += metriques.getHeight();
			}
		}
	}

	private int compterLignes(List<String> textes)
	{
		int total = 0;

		for (String texte : textes)
			total += texte.split("\n", -1).length;

		return total;
	}

	private int largeurMaxLigne(FontMetrics fm, String texte)
	{
		int largeurMax = 0;

		String[] lignes = texte.split("\n", -1);

		for (String ligne : lignes)
			largeurMax = Math.max(largeurMax, fm.stringWidth(ligne));

		return largeurMax;
	}

	public void dessinerLien(Graphics2D g2)
	{
		// [indexBoite][0:Haut, 1:Bas, 2:Gauche, 3:Droite] : nombre de liens déjà accrochés à chaque côté
		int[][] nbLiensParCote = new int[this.lstBoites.size()][4];

		// Couloirs déjà pris, pour que deux liens ne se superposent pas
		List<Double> couloirsX = new ArrayList<Double>();
		List<Double> couloirsY = new ArrayList<Double>();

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

			List<Point2D.Double> chemin = estReflexive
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
	private List<Point2D.Double> calculerCheminReflexif(Rectangle2D.Double boite, int[] nbLiensParCote)
	{
		int rangDroite = nbLiensParCote[3]++;
		int rangHaut   = nbLiensParCote[0]++;

		double margeBoucle = 25 + rangDroite * 12;

		double xDepart  = boite.x + boite.width;
		double yDepart  = Math.min(boite.y + boite.height - MARGE_COIN, boite.y + 15 + rangDroite * 12);
		double xArrivee = Math.max(boite.x + MARGE_COIN, boite.x + boite.width - (15 + rangHaut * 12));
		double yArrivee = boite.y;

		double xBoucle = xDepart  + margeBoucle;
		double yBoucle = yArrivee - margeBoucle;

		return Arrays.asList(new Point2D.Double(xDepart , yDepart), new Point2D.Double(xBoucle , yDepart), new Point2D.Double(xBoucle , yBoucle), 
		                     new Point2D.Double(xArrivee, yBoucle), new Point2D.Double(xArrivee, yArrivee));
	}

	/**
	 * Lien entre deux classes différentes.
	 * Un lien vertical est ramené à un lien horizontal en échangeant x et y,
	 * le calcul n'est donc écrit qu'une seule fois.
	 */
	private List<Point2D.Double> calculerCheminEntreDeuxClasses(int indexDepart, int indexArrivee, int[][] nbLiensParCote, List<Double> couloirsX, List<Double> couloirsY)
	{
		Rectangle2D.Double boiteDepart  = this.lstBoites.get(indexDepart);
		Rectangle2D.Double boiteArrivee = this.lstBoites.get(indexArrivee);

		double dx = boiteArrivee.getCenterX() - boiteDepart.getCenterX();
		double dy = boiteArrivee.getCenterY() - boiteDepart.getCenterY();

		boolean horizontal  = Math.abs(dx) > Math.abs(dy);
		boolean sensPositif = horizontal ? dx > 0 : dy > 0;   // vers la droite ou vers le bas

		// 0:Haut 1:Bas 2:Gauche 3:Droite
		int premierCote = horizontal ? 2 : 0;
		int rangDepart  = nbLiensParCote[indexDepart ][premierCote + (sensPositif ? 1 : 0)]++;
		int rangArrivee = nbLiensParCote[indexArrivee][premierCote + (sensPositif ? 0 : 1)]++;

		// Toutes les autres boîtes sont des obstacles possibles
		List<Rectangle2D.Double> obstacles = new ArrayList<Rectangle2D.Double>();
		for (Rectangle2D.Double boite : this.lstBoites)
			if (boite != boiteDepart && boite != boiteArrivee)
				obstacles.add(horizontal ? boite : this.transposer(boite));

		List<Point2D.Double> chemin = this.calculerCheminHorizontal(horizontal ? boiteDepart  : this.transposer(boiteDepart),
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
	private List<Point2D.Double> calculerCheminHorizontal(Rectangle2D.Double boiteDepart, Rectangle2D.Double boiteArrivee, List<Rectangle2D.Double> obstacles,
												          boolean versLaDroite, int rangDepart, int rangArrivee,
												          List<Double> couloirsX, List<Double> couloirsY)
	{
		double xDepart  = versLaDroite ? boiteDepart.x + boiteDepart.width : boiteDepart.x;
		double xArrivee = versLaDroite ? boiteArrivee.x : boiteArrivee.x + boiteArrivee.width;
		double yDepart  = this.positionSurCote(boiteDepart , rangDepart );
		double yArrivee = this.positionSurCote(boiteArrivee, rangArrivee);

		// Premiers liens des deux côtés et départ en face de l'arrivée : on aligne pour avoir un trait droit
		if (rangDepart == 0 && rangArrivee == 0 && yDepart >= boiteArrivee.y + MARGE_COIN && yDepart <= boiteArrivee.y + boiteArrivee.height - MARGE_COIN)
		{
			yArrivee = yDepart;
		}

		Point2D.Double depart  = new Point2D.Double(xDepart , yDepart );
		Point2D.Double arrivee = new Point2D.Double(xArrivee, yArrivee);

		// 1) Chemin direct : ligne droite, ou 3 segments avec un couloir au milieu
		boolean ligneDroite = (yDepart == yArrivee) && !this.estProche(couloirsY, yDepart, 10);
		double  xMilieu     = 0;
		List<Point2D.Double> chemin;

		if (ligneDroite)
		{
			chemin = Arrays.asList(depart, arrivee);
		}
		else
		{
			xMilieu = this.trouverCouloirLibre((xDepart + xArrivee) / 2.0, couloirsX, obstacles, true, yDepart, yArrivee);
			couloirsX.add(xMilieu);
			chemin = Arrays.asList(depart, new Point2D.Double(xMilieu, yDepart), new Point2D.Double(xMilieu, yArrivee), arrivee);
		}

		Rectangle2D.Double obstacle = this.trouverObstacleSurChemin(obstacles, chemin);
		if (obstacle == null)
		{
			if (ligneDroite) couloirsY.add(yDepart);
			return chemin;
		}

		// 2) Il y a un obstacle : on le contourne par le haut ou par le bas
		boolean contournerParLeHaut = obstacle.getCenterY() > (yDepart + yArrivee) / 2.0;
		double yInitial = contournerParLeHaut ? obstacle.y - DISTANCE_COULOIR : obstacle.y + obstacle.height + DISTANCE_COULOIR;

		double yContournement = this.trouverCouloirLibre(yInitial, couloirsY, obstacles, false, xDepart, xArrivee);
		couloirsY.add(yContournement);

		// Sans couloir milieu (ligne droite), on se base sur le centre de l'obstacle : on longe l'obstacle
		double xReference = ligneDroite ? obstacle.getCenterX() : xMilieu;

		double xAvantObstacle = versLaDroite ? Math.min(xReference, obstacle.x - DISTANCE_VIRAGE) : Math.max(xReference, obstacle.x + obstacle.width + DISTANCE_VIRAGE);
		double xApresObstacle = versLaDroite ? Math.max(xReference, obstacle.x + obstacle.width + DISTANCE_VIRAGE) : Math.min(xReference, obstacle.x - DISTANCE_VIRAGE);

		return Arrays.asList(depart, new Point2D.Double(xAvantObstacle, yDepart)       , new Point2D.Double(xAvantObstacle, yContournement),
							         new Point2D.Double(xApresObstacle, yContournement), new Point2D.Double(xApresObstacle, yArrivee), arrivee);
	}

	/** Position du point d'accroche sur un côté : au centre, puis en alternant haut/bas pour chaque lien suivant. */
	private double positionSurCote(Rectangle2D.Double boite, int rang)
	{
		double decalage = ((rang + 1) / 2) * ECART_LIENS * (rang % 2 == 0 ? -1 : 1);

		return Math.max(boite.y + MARGE_COIN, Math.min(boite.y + boite.height - MARGE_COIN, boite.getCenterY() + decalage));
	}

	/* ------------------------------------------------------------ */
	/*                  OBSTACLES ET COULOIRS                       */
	/* ------------------------------------------------------------ */

	private Rectangle2D.Double trouverObstacle(List<Rectangle2D.Double> obstacles, double x1, double y1, double x2, double y2)
	{
		for (Rectangle2D.Double obstacle : obstacles)
			if (obstacle.intersectsLine(x1, y1, x2, y2)) return obstacle;
		return null;
	}

	private Rectangle2D.Double trouverObstacleSurChemin(List<Rectangle2D.Double> obstacles, List<Point2D.Double> chemin)
	{
		for (int cpt = 0; cpt < chemin.size() - 1; cpt++)
		{
			Point2D.Double a = chemin.get(cpt);
			Point2D.Double b = chemin.get(cpt + 1);

			Rectangle2D.Double obstacle = this.trouverObstacle(obstacles, a.x, a.y, b.x, b.y);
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
	private double trouverCouloirLibre(double valeurInitiale, List<Double> couloirsPris, List<Rectangle2D.Double> obstacles, boolean couloirVertical, double debut, double fin)
	{
		double valeur = valeurInitiale;
		int    essai  = 0;

		while (essai < 30 && !this.couloirEstLibre(valeur, couloirsPris, obstacles, couloirVertical, debut, fin))
		{
			int signe = (essai % 2 == 0) ? 1 : -1;
			valeur    = valeurInitiale + signe * ((essai / 2) + 1) * 14;
			essai++;
		}
		return valeur;
	}

	private boolean couloirEstLibre(double valeur, List<Double> couloirsPris, List<Rectangle2D.Double> obstacles, boolean couloirVertical, double debut, double fin)
	{
		if (this.estProche(couloirsPris, valeur, 12)) return false;

		return couloirVertical ? this.trouverObstacle(obstacles, valeur, debut, valeur, fin) == null : this.trouverObstacle(obstacles, debut, valeur, fin, valeur) == null;
	}

	/* ------------------------------------------------------------ */
	/*                          DESSIN                              */
	/* ------------------------------------------------------------ */

	/** Trace le chemin, puis l'embout au bout et les multiplicités aux deux extrémités. */
	private void dessinerChemin(Graphics2D g2, List<Point2D.Double> chemin, String typeRelation, String multDepart, String multArrivee)
	{
		Stroke traitPrecedent = g2.getStroke();
		if (this.typeContient(typeRelation, "IMPLEMENTATION", "REALISATION", "DEPENDANCE"))
			g2.setStroke(TRAIT_POINTILLE);

		for (int cpt = 0; cpt < chemin.size() - 1; cpt++)
		{
			Point2D.Double a = chemin.get(cpt);
			Point2D.Double b = chemin.get(cpt + 1);
			g2.draw(new Line2D.Double(a.x, a.y, b.x, b.y));
		}

		g2.setStroke(traitPrecedent);

		Point2D.Double depart       = chemin.get(0);
		Point2D.Double apresDepart  = chemin.get(1);
		Point2D.Double arrivee      = chemin.get(chemin.size() - 1);
		Point2D.Double avantArrivee = chemin.get(chemin.size() - 2);

		this.dessinerEmbout      (g2, avantArrivee.x, avantArrivee.y, arrivee.x, arrivee.y, typeRelation);
		this.dessinerMultiplicite(g2, depart.x , depart.y , apresDepart .x, apresDepart .y, multDepart );
		this.dessinerMultiplicite(g2, arrivee.x, arrivee.y, avantArrivee.x, avantArrivee.y, multArrivee);
	}

	/** Trait pointillé entre le milieu du lien et la classe-association (s'il y en a une). */
	private void dessinerLienClasseAssociation(Graphics2D g2, int indexRelation, Point2D.Double milieuLien)
	{
		String nomAssociation = this.ctrl.getRelationClassAssoc(indexRelation);
		if (nomAssociation == null) return;

		int indexAssociation = this.lstNomClasse.indexOf(nomAssociation);
		if (indexAssociation == -1) return;

		Rectangle2D.Double boite = this.lstBoites.get(indexAssociation);
		double dx = boite.getCenterX() - milieuLien.x;
		double dy = boite.getCenterY() - milieuLien.y;

		Point2D.Double cible;
		if (Math.abs(dx) > Math.abs(dy))
			cible = new Point2D.Double(dx > 0 ? boite.x : boite.x + boite.width, boite.getCenterY());
		else
			cible = new Point2D.Double(boite.getCenterX(), dy > 0 ? boite.y : boite.y + boite.height);

		Stroke traitPrecedent = g2.getStroke();
		g2.setStroke(TRAIT_POINTILLE);
		g2.draw(new Line2D.Double(milieuLien.x, milieuLien.y, cible.x, cible.y));
		g2.setStroke(traitPrecedent);
	}

	private void dessinerEmbout(Graphics2D g2, double xOrigine, double yOrigine, double xPointe, double yPointe, String type)
	{
		boolean estTriangle = this.typeContient(type, "HERITAGE", "GENERALISATION", "IMPLEMENTATION", "REALISATION");
		boolean estFleche   = this.typeContient(type, "UNIDIRECTIONNEL", "DEPENDANCE", "NAVIGABLE");
		
		if (!estTriangle && !estFleche) 
			return;

		double angle  = Math.atan2(yPointe - yOrigine, xPointe - xOrigine);
		double taille = 12;

		double xGauche = xPointe - taille * Math.cos(angle - Math.PI / 6);
		double yGauche = yPointe - taille * Math.sin(angle - Math.PI / 6);
		double xDroite = xPointe - taille * Math.cos(angle + Math.PI / 6);
		double yDroite = yPointe - taille * Math.sin(angle + Math.PI / 6);

		if (estTriangle)
		{
			Path2D.Double triangle = new Path2D.Double();
			triangle.moveTo(xPointe, yPointe);
			triangle.lineTo(xGauche, yGauche);
			triangle.lineTo(xDroite, yDroite);
			triangle.closePath();

			Color couleurPrecedente = g2.getColor();
			g2.setColor(Color.WHITE);
			g2.fill(triangle);
			g2.setColor(couleurPrecedente);
			g2.draw(triangle);
		}
		else
		{
			g2.draw(new Line2D.Double(xPointe, yPointe, xGauche, yGauche));
			g2.draw(new Line2D.Double(xPointe, yPointe, xDroite, yDroite));
		}
	}

	/* ------------------------------------------------------------ */
	/*                    PETITS OUTILS                             */
	/* ------------------------------------------------------------ */

	/** Milieu du segment central du chemin : c'est là que s'accroche le lien vers la classe-association. */
	private Point2D.Double milieuDuChemin(List<Point2D.Double> chemin)
	{
		int indexSegment = (chemin.size() - 1) / 2;
		Point2D.Double a = chemin.get(indexSegment);
		Point2D.Double b = chemin.get(indexSegment + 1);
		return new Point2D.Double((a.x + b.x) / 2.0, (a.y + b.y) / 2.0);
	}

	/** Échange x et y : sert à traiter un lien vertical comme un lien horizontal. */
	private Rectangle2D.Double transposer(Rectangle2D.Double r) { return new Rectangle2D.Double(r.y, r.x, r.height, r.width); }
	private Point2D.Double     transposer(Point2D.Double p)     { return new Point2D.Double(p.y, p.x); }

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

	private boolean estProche(List<Double> liste, double valeur, double marge)
	{
		for (double v : liste)
		{
			if (Math.abs(v - valeur) < marge) return true;
		}
		return false;
	}

	/* Appelée par Java pour imprimer : dessine TOUT le diagramme sur la page */
	public int print(Graphics g, PageFormat format, int numPage)
	{
		if (numPage > 0 || this.lstBoites.isEmpty())
			return Printable.NO_SUCH_PAGE;

		// 1. Taille du diagramme : la boîte qui va le plus loin à droite et en bas
		double largeur = 0;
		double hauteur = 0;
		for (Rectangle2D.Double boite : this.lstBoites)
		{
			largeur = Math.max(largeur, boite.x + boite.width  + 40);
			hauteur = Math.max(hauteur, boite.y + boite.height + 40);
		}

		// 2. On réduit pour que tout rentre dans la page
		double echelle = Math.min(format.getImageableWidth () / largeur,
								format.getImageableHeight() / hauteur);

		Graphics2D g2 = (Graphics2D) g;
		g2.translate(format.getImageableX(), format.getImageableY());
		g2.scale(echelle, echelle);

		// 3. On dessine
		this.dessinerRectangle(g2);
		this.dessinerLien(g2);

		return Printable.PAGE_EXISTS;
	}
	public String getNomClasseClique()
	{
		return this.nomSelection;
	}

	private void dessinerMultiplicite(Graphics2D g2, double xAncre, double yAncre, double xVers, double yVers, String mult)
	{
		if (mult == null || mult.trim().isEmpty()) return;

		double dx    = xVers - xAncre;
		double dy    = yVers - yAncre;
		double norme = Math.hypot(dx, dy);
		if (norme == 0) return;

		FontMetrics fm = g2.getFontMetrics();
		int largeurTexte = fm.stringWidth(mult);

		// Avancer de seulement 5 px depuis le bord de la boîte pour rester collé à l'origine du trait
		double xSurLigne = xAncre + (dx / norme) * 5;
		double ySurLigne = yAncre + (dy / norme) * 5;

		double xTexte, yTexte;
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

		g2.drawString(mult, (float) xTexte, (float) yTexte);
	}

	private class GererSouris extends MouseAdapter
	{
		double posX, posY;

		public void mousePressed(MouseEvent e)
		{
			// Conversion des coordonnées écran vers les coordonnées du diagramme
			double xReel = (e.getX() + PanelAffichage.this.sbHorizontale.getValue()) / PanelAffichage.this.zoom;
			double yReel = (e.getY() + PanelAffichage.this.sbVerticale  .getValue()) / PanelAffichage.this.zoom;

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

			if (PanelAffichage.this.nomSelection == null) { PanelAffichage.this.ctrl.fermerPanelEdition() ;}

			this.posX = xReel;
			this.posY = yReel;

			PanelAffichage.this.repaint();
		}

		public void mouseDragged(MouseEvent e)
		{

			if (PanelAffichage.this.nomSelection != null)
			{
				double xReel = (e.getX() + PanelAffichage.this.sbHorizontale.getValue()) / PanelAffichage.this.zoom;
				double yReel = (e.getY() + PanelAffichage.this.sbVerticale  .getValue()) / PanelAffichage.this.zoom;

				PanelAffichage.this.ctrl.deplacerClasse(PanelAffichage.this.nomSelection,
														xReel - this.posX,
														yReel - this.posY);
				this.posX = xReel;
				this.posY = yReel;

				PanelAffichage.this.repaint();
			}
		}

		public void mouseWheelMoved(MouseWheelEvent e)
		{
			double pas         = (e.getWheelRotation() < 0) ? 0.1 : -0.1;
			double nouveauZoom = Math.max(0.5, Math.min(2.0, PanelAffichage.this.zoom + pas));

			if (PanelAffichage.this.panelZoom != null)
			{
				PanelAffichage.this.panelZoom.setValeurZoom((int) Math.round(nouveauZoom * 100));
			}
			else
			{
				PanelAffichage.this.setZoom(nouveauZoom);
			}
		}
	}
}