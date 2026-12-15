package code.metier;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Calcule une position pour chaque classe afin de limiter les croisements de liens.
 * Principe (méthode de Sugiyama simplifiée) :
 *   1) chaque classe reçoit une couche (le parent est au-dessus de l'enfant)
 *   2) on réordonne chaque couche avec la méthode du barycentre
 *   3) on calcule les coordonnées en tenant compte de la taille réelle des boîtes
 *
 * Cette classe ne dépend ni de Swing ni du Controleur : elle ne manipule que des index.
 * L'index i correspond à la i-ème classe de la liste donnée par le contrôleur.
 */
public class DispositionAuto
{
	private static final double MARGE          = 30;  // marge autour du diagramme
	private static final double ECART_X        = 60;  // espace horizontal minimal entre deux boîtes d'une même couche
	private static final double ECART_Y        = 90;  // espace vertical entre deux couches (laisse la place aux liens)
	private static final int    NB_BALAYAGES   = 12;  // nombre maximal de balayages (bas puis haut) du barycentre
	private static final int    NB_AFFINAGES   = 4;   // nombre de passes pour rapprocher les boîtes de leurs voisines

	private int      nb;
	private double[] largeurs;
	private double[] hauteurs;

	private List<int[]>        lstHeritages;    // {enfant, parent}
	private List<List<Integer>> voisins;        // liens (héritages + associations), dans les deux sens

	private int[]                niveau;        // numéro de couche de chaque classe
	private List<List<Integer>>  couches;       // couches.get(n) = classes de la couche n, de gauche à droite
	private int[]                rang;          // position de chaque classe dans sa couche

	public DispositionAuto(double[] largeurs, double[] hauteurs)
	{
		this.nb       = largeurs.length;
		this.largeurs = largeurs;
		this.hauteurs = hauteurs;

		this.lstHeritages = new ArrayList<int[]>();
		this.voisins      = new ArrayList<List<Integer>>();

		for (int i = 0; i < this.nb; i++)
			this.voisins.add(new ArrayList<Integer>());
	}

	/** Un héritage / une implémentation : le parent sera placé au-dessus de l'enfant. */
	public void ajouterHeritage(int enfant, int parent)
	{
		if (!this.indexValide(enfant) || !this.indexValide(parent) || enfant == parent)
			return;

		this.lstHeritages.add(new int[] {enfant, parent});
		this.voisins.get(enfant).add(parent);
		this.voisins.get(parent).add(enfant);
	}

	/** Une association (ou toute autre relation) : sert à ordonner les classes, sans imposer de hiérarchie. */
	public void ajouterAssociation(int a, int b)
	{
		if (!this.indexValide(a) || !this.indexValide(b) || a == b)
			return;

		this.voisins.get(a).add(b);
		this.voisins.get(b).add(a);
	}

	/**
	 * Lance le calcul.
	 * @return tableau [index de la classe][0 = x, 1 = y] : coin haut-gauche de chaque boîte
	 */
	public double[][] calculer()
	{
		double[][] positions = new double[this.nb][2];

		if (this.nb == 0)
			return positions;

		this.affecterCouches();
		this.reduireCroisements();
		this.calculerCoordonnees(positions);

		return positions;
	}

	/* ------------------------------------------------------------ */
	/*                   ÉTAPE 1 : LES COUCHES                      */
	/* ------------------------------------------------------------ */

	private void affecterCouches()
	{
		this.niveau = new int[this.nb];

		// 1) Classes liées par héritage : couche = 1 + couche la plus basse de leurs parents
		List<List<Integer>> parents = new ArrayList<List<Integer>>();
		boolean[] dansHierarchie = new boolean[this.nb];

		for (int i = 0; i < this.nb; i++)
			parents.add(new ArrayList<Integer>());

		for (int[] h : this.lstHeritages)
		{
			parents.get(h[0]).add(h[1]);
			dansHierarchie[h[0]] = true;
			dansHierarchie[h[1]] = true;
		}

		int[] etat = new int[this.nb]; // 0 = pas vu, 1 = en cours (détecte les cycles), 2 = terminé
		for (int i = 0; i < this.nb; i++)
			if (dansHierarchie[i])
				this.calculerNiveau(i, parents, etat);

		// 2) Les autres classes se placent sous une classe déjà placée à laquelle elles sont liées
		boolean[] place = new boolean[this.nb];
		List<Integer> file = new ArrayList<Integer>();

		for (int i = 0; i < this.nb; i++)
		{
			if (dansHierarchie[i])
			{
				place[i] = true;
				file.add(i);
			}
		}

		this.propagerParAssociations(file, place);

		// Composantes qui ne contiennent aucun héritage : on démarre à la couche 0
		for (int i = 0; i < this.nb; i++)
		{
			if (!place[i] && !this.voisins.get(i).isEmpty())
			{
				place[i]  = true;
				niveau[i] = 0;
				file.add(i);
				this.propagerParAssociations(file, place);
			}
		}

		// Classes sans aucun lien : une couche à part tout en bas
		int niveauMax = -1;
		for (int i = 0; i < this.nb; i++)
			if (place[i]) niveauMax = Math.max(niveauMax, this.niveau[i]);

		for (int i = 0; i < this.nb; i++)
			if (!place[i]) this.niveau[i] = niveauMax + 1;

		// 3) Construction des couches (ordre de départ = ordre de la liste de classes)
		int nbCouches = 0;
		for (int i = 0; i < this.nb; i++)
			nbCouches = Math.max(nbCouches, this.niveau[i] + 1);

		this.couches = new ArrayList<List<Integer>>();
		for (int n = 0; n < nbCouches; n++)
			this.couches.add(new ArrayList<Integer>());

		for (int i = 0; i < this.nb; i++)
			this.couches.get(this.niveau[i]).add(i);

		this.rang = new int[this.nb];
		this.majRangs();
	}

	/** Couche d'une classe = 1 + couche max de ses parents (un cycle est ignoré au lieu de boucler). */
	private int calculerNiveau(int i, List<List<Integer>> parents, int[] etat)
	{
		if (etat[i] == 2) return this.niveau[i];
		if (etat[i] == 1) return -1;           // cycle : on ignore ce lien

		etat[i] = 1;
		int max = -1;

		for (int parent : parents.get(i))
			max = Math.max(max, this.calculerNiveau(parent, parents, etat));

		this.niveau[i] = max + 1;
		etat[i] = 2;

		return this.niveau[i];
	}

	/** Parcours en largeur : une classe non placée va une couche sous la classe à laquelle elle est liée. */
	private void propagerParAssociations(List<Integer> file, boolean[] place)
	{
		int tete = 0;

		while (tete < file.size())
		{
			int courant = file.get(tete++);

			for (int voisin : this.voisins.get(courant))
			{
				if (!place[voisin])
				{
					place[voisin]  = true;
					this.niveau[voisin] = this.niveau[courant] + 1;
					file.add(voisin);
				}
			}
		}
	}

	/* ------------------------------------------------------------ */
	/*              ÉTAPE 2 : RÉDUCTION DES CROISEMENTS             */
	/* ------------------------------------------------------------ */

	private void reduireCroisements()
	{
		List<List<Integer>> meilleur = this.copier(this.couches);
		int meilleurScore = this.compterCroisements();

		for (int essai = 0; essai < NB_BALAYAGES && meilleurScore > 0; essai++)
		{
			// Balayage vers le bas : chaque couche suit la couche du dessus
			for (int n = 1; n < this.couches.size(); n++)
				this.trierParBarycentre(n, n - 1);

			// Balayage vers le haut : chaque couche suit la couche du dessous
			for (int n = this.couches.size() - 2; n >= 0; n--)
				this.trierParBarycentre(n, n + 1);

			int score = this.compterCroisements();
			if (score < meilleurScore)
			{
				meilleurScore = score;
				meilleur      = this.copier(this.couches);
			}
		}

		this.couches = meilleur;
		this.majRangs();
	}

	/** Trie une couche selon la position moyenne (barycentre) des voisines situées dans la couche de référence. */
	private void trierParBarycentre(int numCouche, int numReference)
	{
		final double[] barycentre = new double[this.nb];

		for (int classe : this.couches.get(numCouche))
		{
			double somme = 0;
			int    nbVoisins = 0;

			for (int voisin : this.voisins.get(classe))
			{
				if (this.niveau[voisin] == numReference)
				{
					somme += this.rang[voisin];
					nbVoisins++;
				}
			}

			// Sans voisine dans la couche de référence, la classe garde sa place
			barycentre[classe] = (nbVoisins == 0) ? this.rang[classe] : somme / nbVoisins;
		}

		// Collections.sort est stable : à barycentre égal, l'ordre actuel est conservé
		Collections.sort(this.couches.get(numCouche), new Comparator<Integer>()
		{
			public int compare(Integer a, Integer b)
			{
				return Double.compare(barycentre[a], barycentre[b]);
			}
		});

		this.majRangs();
	}

	/** Nombre de croisements entre couches voisines (les liens qui sautent des couches sont ignorés). */
	private int compterCroisements()
	{
		int total = 0;

		for (int n = 0; n < this.couches.size() - 1; n++)
		{
			List<int[]> liens = new ArrayList<int[]>();

			for (int haut : this.couches.get(n))
				for (int bas : this.voisins.get(haut))
					if (this.niveau[bas] == n + 1)
						liens.add(new int[] {haut, bas});

			for (int i = 0; i < liens.size(); i++)
			{
				for (int j = i + 1; j < liens.size(); j++)
				{
					int ecartHaut = this.rang[liens.get(i)[0]] - this.rang[liens.get(j)[0]];
					int ecartBas  = this.rang[liens.get(i)[1]] - this.rang[liens.get(j)[1]];

					if (ecartHaut * ecartBas < 0) total++;
				}
			}
		}

		return total;
	}

	/* ------------------------------------------------------------ */
	/*                 ÉTAPE 3 : LES COORDONNÉES                    */
	/* ------------------------------------------------------------ */

	private void calculerCoordonnees(double[][] positions)
	{
		int nbCouches = this.couches.size();

		// y : on empile les couches en tenant compte de la boîte la plus haute de chaque couche
		double[] yCouche = new double[nbCouches];
		double   y       = MARGE;

		for (int n = 0; n < nbCouches; n++)
		{
			yCouche[n] = y;

			double hauteurMax = 0;
			for (int classe : this.couches.get(n))
				hauteurMax = Math.max(hauteurMax, this.hauteurs[classe]);

			y += hauteurMax + ECART_Y;
		}

		// x : chaque couche est d'abord centrée par rapport à la plus large
		double[] largeurCouche = new double[nbCouches];
		double   largeurMax    = 0;

		for (int n = 0; n < nbCouches; n++)
		{
			largeurCouche[n] = this.largeurDeCouche(n);
			largeurMax       = Math.max(largeurMax, largeurCouche[n]);
		}

		double[] centreX = new double[this.nb];

		for (int n = 0; n < nbCouches; n++)
		{
			double x = (largeurMax - largeurCouche[n]) / 2.0;

			for (int classe : this.couches.get(n))
			{
				centreX[classe] = x + this.largeurs[classe] / 2.0;
				x += this.largeurs[classe] + ECART_X;
			}
		}

		// Affinage : chaque boîte se rapproche de la moyenne de ses voisines, sans chevauchement
		for (int passe = 0; passe < NB_AFFINAGES; passe++)
		{
			for (int n = 1; n < nbCouches; n++)
				this.rapprocherDesVoisines(n, n - 1, centreX);

			for (int n = nbCouches - 2; n >= 0; n--)
				this.rapprocherDesVoisines(n, n + 1, centreX);
		}

		// On décale tout pour que la boîte la plus à gauche soit à la marge
		double xMin = Double.MAX_VALUE;
		for (int i = 0; i < this.nb; i++)
			xMin = Math.min(xMin, centreX[i] - this.largeurs[i] / 2.0);

		for (int i = 0; i < this.nb; i++)
		{
			positions[i][0] = centreX[i] - this.largeurs[i] / 2.0 - xMin + MARGE;
			positions[i][1] = yCouche[this.niveau[i]];
		}
	}

	private void rapprocherDesVoisines(int numCouche, int numReference, double[] centreX)
	{
		List<Integer> couche = this.couches.get(numCouche);
		double[] souhait = new double[couche.size()];
		double[] x       = new double[couche.size()];

		// Position souhaitée = moyenne des centres des voisines de la couche de référence
		for (int i = 0; i < couche.size(); i++)
		{
			int    classe = couche.get(i);
			double somme  = 0;
			int    nbVoisins = 0;

			for (int voisin : this.voisins.get(classe))
			{
				if (this.niveau[voisin] == numReference)
				{
					somme += centreX[voisin];
					nbVoisins++;
				}
			}

			souhait[i] = (nbVoisins == 0) ? centreX[classe] : somme / nbVoisins;
			x[i]       = souhait[i];
		}

		// On repousse vers la droite les boîtes qui se chevauchent
		for (int i = 1; i < x.length; i++)
		{
			double ecartMin = (this.largeurs[couche.get(i - 1)] + this.largeurs[couche.get(i)]) / 2.0 + ECART_X;
			x[i] = Math.max(x[i], x[i - 1] + ecartMin);
		}

		// Le paquet repoussé a dérivé vers la droite : on le recentre sur les positions souhaitées
		double decalage = 0;
		for (int i = 0; i < x.length; i++)
			decalage += souhait[i] - x[i];
		decalage /= x.length;

		for (int i = 0; i < x.length; i++)
			centreX[couche.get(i)] = x[i] + decalage;
	}

	/* ------------------------------------------------------------ */
	/*                       PETITS OUTILS                          */
	/* ------------------------------------------------------------ */

	private double largeurDeCouche(int numCouche)
	{
		double largeur = 0;
		List<Integer> couche = this.couches.get(numCouche);

		for (int classe : couche)
			largeur += this.largeurs[classe];

		return largeur + Math.max(0, couche.size() - 1) * ECART_X;
	}

	private void majRangs()
	{
		for (List<Integer> couche : this.couches)
			for (int i = 0; i < couche.size(); i++)
				this.rang[couche.get(i)] = i;
	}

	private List<List<Integer>> copier(List<List<Integer>> source)
	{
		List<List<Integer>> copie = new ArrayList<List<Integer>>();

		for (List<Integer> couche : source)
			copie.add(new ArrayList<Integer>(couche));

		return copie;
	}

	private boolean indexValide(int i)
	{
		return i >= 0 && i < this.nb;
	}
}