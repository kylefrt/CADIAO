package code.metier;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * SAE 3.01 - Développement d'une application
 *
 * <p>
 * Classe permettant de positionner automatiquement les classes du diagramme.
 * Cette classe suit les étapes de l'algorithme de Sugiyama, avec la méthode du
 * barycentre pour réordonner les classes et limiter les croisements de liens.
 *
 * <p>
 * Dans ce code, chaque classe UML est représentée par un numéro (son indice)
 * allant de 0 à {@code nb - 1}.
 *
 * Date     : 07/12/2026
 * @author  : BASSAM YOUSSIF Youssif , FOREST Kyle , NACEF Malek , RICHARD Jenny
 * @version 1.0
 */
public class DispositionAuto
{
	/*- - - - - - - - - - - - - - */
	/*  Constantes de la classe   */
	/*- - - - - - - - - - - - - - */

	/** Marge autour du diagramme pour éviter que les classes se collent au bord de la fenêtre. */
	private static final double MARGE        = 30;

	/** Espace horizontal minimum entre deux classes situées sur la même ligne. */
	private static final double ECART_X      = 60;

	/** Espace vertical entre deux étages de classes pour laisser de la place aux flèches d'héritage et d'association. */
	private static final double ECART_Y      = 90;

	/** Nombre maximum d'allers-retours faits pour démêler les flèches qui se croisent (barycentre). */
	private static final int    NB_BALAYAGES = 12;

	/** Nombre de passes faites à la fin pour aligner proprement les boîtes les unes sous les autres. */
	private static final int    NB_AFFINAGES = 4;


	/*- - - - - - - - - - - - - - */
	/*  Attributs de la classe    */
	/*- - - - - - - - - - - - - - */

	/** Nombre total de classes dans le diagramme. */
	private int                 nb;

	/** Tableau contenant la largeur en pixels de chaque classe (largeurs[2] = largeur de la classe n°2). */
	private double[]            largeurs;

	/** Tableau contenant la hauteur en pixels de chaque classe (hauteurs[2] = hauteur de la classe n°2). */
	private double[]            hauteurs;

	/** Liste des relations d'héritage. Chaque élément est un tableau de 2 cases {enfant, parent}. */
	private List<int[]>         lstHeritages;

	/** Carnet d'adresses des liens : voisins.get(2) contient la liste de toutes les classes reliées à la classe n°2. */
	private List<List<Integer>> voisins;

	/** Indique l'étage (la ligne horizontale, 0 tout en haut) de chaque classe. */
	private int[]               niveau;

	/** Organisation par étages : couches.get(0) est la liste des classes de la ligne du haut, rangées de gauche à droite. */
	private List<List<Integer>> couches;

	/** Indique la colonne d'une classe dans sa ligne. */
	private int[]               rang;


	/*- - - - - - - - - - - - - - -*/
	/*  Constructeur de la classe  */
	/*- - - - - - - - - - - - - - -*/

	/**
	 * Initialise l'algorithme de disposition automatique avec les dimensions des boîtes à placer.
	 *
	 * @param largeurs Tableau des largeurs (en pixels) de toutes les boîtes à placer.
	 * @param hauteurs Tableau des hauteurs (en pixels) de toutes les boîtes à placer.
	 */
	public DispositionAuto(double[] largeurs, double[] hauteurs)
	{
		this.nb       = largeurs.length; // Récupère le nombre total de classes
		this.largeurs = largeurs;        // Mémorise le tableau des largeurs
		this.hauteurs = hauteurs;        // Mémorise le tableau des hauteurs

		this.lstHeritages = new ArrayList<int[]>();         // Initialise la liste vide des héritages
		this.voisins      = new ArrayList<List<Integer>>(); // Initialise la liste globale des voisins

		// Crée une liste de voisins vide pour chacune des classes
		for (int cpt = 0; cpt < this.nb; cpt++)
			this.voisins.add(new ArrayList<Integer>());
	}


	/*- - - - - - - - - - - - - - */
	/*          Méthodes          */
	/*- - - - - - - - - - - - - - */

	/**
	 * Enregistre une relation d'héritage ou d'implémentation entre deux classes.
	 * Le parent sera placé sur un étage supérieur à celui de l'enfant.
	 *
	 * @param enfant Indice de la sous-classe.
	 * @param parent Indice de la classe ou de l'interface (celle qui doit être au-dessus).
	 */
	public void ajouterHeritage(int enfant, int parent)
	{
		// Ignore la relation si un indice n'existe pas ou si une classe hérite d'elle-même
		if (!this.indexValide(enfant) || !this.indexValide(parent) || enfant == parent)
			return;

		this.lstHeritages.add(new int[] {enfant, parent}); // Enregistre le sens de l'héritage {enfant, parent}
		this.voisins.get(enfant).add(parent);              // Ajoute le parent aux voisins de l'enfant
		this.voisins.get(parent).add(enfant);              // Ajoute l'enfant aux voisins du parent
	}

	/**
	 * Enregistre une association (ou toute autre relation non hiérarchique) entre deux classes.
	 * Sert à rapprocher les classes horizontalement sans imposer d'ordre vertical.
	 *
	 * @param a Indice de la première classe associée.
	 * @param b Indice de la seconde classe associée.
	 */
	public void ajouterAssociation(int a, int b)
	{
		// Ignore la relation si un indice n'existe pas ou si une classe est associée à elle-même
		if (!this.indexValide(a) || !this.indexValide(b) || a == b)
			return;

		this.voisins.get(a).add(b); // Ajoute b aux voisins de a
		this.voisins.get(b).add(a); // Ajoute a aux voisins de b
	}

	/**
	 * Lance le calcul complet des positions (Sugiyama en 3 étapes).
	 *
	 * @return Un tableau {@code double[nb][2]} où {@code positions[i][0]} est la coordonnée X
	 *         et {@code positions[i][1]} est la coordonnée Y du coin haut-gauche de la classe
	 *         (ou un tableau vide de taille {@code [0][2]} s'il n'y a aucune classe).
	 */
	public double[][] calculer()
	{
		double[][] positions = new double[this.nb][2]; // Prépare le tableau résultat [classe][x, y]

		// Si le diagramme est vide, renvoie directement le tableau vide
		if (this.nb == 0)
			return positions;

		this.affecterCouches();              // Étape 1 : détermine l'étage (niveau) de chaque classe
		this.reduireCroisements();           // Étape 2 : ordonne chaque ligne de gauche à droite
		this.calculerCoordonnees(positions); // Étape 3 : convertit étages et colonnes en coordonnées (x, y)

		return positions; // Renvoie les coordonnées finales de toutes les classes
	}


	/* ------------------------------------------------------------ */
	/*                   ÉTAPE 1 : LES COUCHES                      */
	/* ------------------------------------------------------------ */

	/**
	 * Répartit toutes les classes sur des couches (étages horizontaux) :
	 * d'abord les hiérarchies d'héritage, puis les classes liées par association,
	 * et enfin les classes isolées tout en bas.
	 */
	private void affecterCouches()
	{
		this.niveau = new int[this.nb]; // Initialise le tableau des étages de chaque classe

		// --- 1) Placement des classes impliquées dans un héritage ---
		List<List<Integer>> parents        = new ArrayList<List<Integer>>(); // Liste des parents de chaque classe
		boolean[]           dansHierarchie = new boolean[this.nb];           // Indique si la classe a un héritage

		// Prépare une liste vide de parents pour chaque classe
		for (int i = 0; i < this.nb; i++)
			parents.add(new ArrayList<Integer>());

		// Remplit la liste des parents et repère les classes concernées par l'héritage
		for (int[] h : this.lstHeritages)
		{
			parents.get(h[0]).add(h[1]); // h[1] (parent) est ajouté comme parent de h[0] (enfant)
			dansHierarchie[h[0]] = true; // L'enfant fait partie d'une hiérarchie
			dansHierarchie[h[1]] = true; // Le parent fait partie d'une hiérarchie
		}

		int[] etat = new int[this.nb]; // État de visite : 0 = non vu, 1 = en cours (détecte les cycles), 2 = terminé

		// Calcule récursivement le niveau de chaque classe appartenant à une hiérarchie
		for (int i = 0; i < this.nb; i++)
			if (dansHierarchie[i])
				this.calculerNiveau(i, parents, etat);

		// --- 2) Placement des autres classes par associations ---
		boolean[]     place = new boolean[this.nb];    // Indique si une classe a déjà reçu un étage
		List<Integer> file  = new ArrayList<Integer>(); // File d'attente pour le parcours en largeur

		// Toutes les classes d'héritage sont déjà placées et servent de point de départ
		for (int i = 0; i < this.nb; i++)
		{
			if (dansHierarchie[i])
			{
				place[i] = true; // Marque la classe comme placée
				file.add(i);     // Ajoute la classe dans la file de propagation
			}
		}

		// Propage les étages aux classes liées par association aux hiérarchies
		this.propagerParAssociations(file, place);

		// Traite les groupes de classes liées entre elles sans aucun héritage
		for (int i = 0; i < this.nb; i++)
		{
			// Si la classe n'est pas encore placée mais possède des voisins
			if (!place[i] && !this.voisins.get(i).isEmpty())
			{
				place[i]  = true;                          // Marque la classe comme placée
				niveau[i] = 0;                             // La place tout en haut (couche 0)
				file.add(i);                               // L'ajoute à la file
				this.propagerParAssociations(file, place); // Place ses voisins en dessous d'elle
			}
		}

		// --- 3) Placement des classes complètement isolées (sans aucun lien) ---
		int niveauMax = -1; // Cherche l'indice de la couche la plus basse déjà utilisée

		for (int i = 0; i < this.nb; i++)
			if (place[i])
				niveauMax = Math.max(niveauMax, this.niveau[i]);

		// Place toutes les classes sans lien sur une nouvelle couche tout en bas
		for (int i = 0; i < this.nb; i++)
			if (!place[i])
				this.niveau[i] = niveauMax + 1;

		// --- 4) Construction des listes de couches ---
		int nbCouches = 0; // Calcule le nombre total d'étages nécessaires

		for (int i = 0; i < this.nb; i++)
			nbCouches = Math.max(nbCouches, this.niveau[i] + 1);

		this.couches = new ArrayList<List<Integer>>(); // Initialise la liste des couches

		// Crée une liste vide pour chaque étage
		for (int n = 0; n < nbCouches; n++)
			this.couches.add(new ArrayList<Integer>());

		// Range chaque classe dans la couche correspondant à son niveau
		for (int i = 0; i < this.nb; i++)
			this.couches.get(this.niveau[i]).add(i);

		this.rang = new int[this.nb]; // Initialise le tableau des positions horizontales (rangs)
		this.majRangs();              // Calcule le rang initial de chaque classe
	}

	/**
	 * Calcule récursivement le niveau (étage) d'une classe dans une hiérarchie d'héritage :
	 * {@code niveau = 1 + niveau maximum de ses parents}.
	 *
	 * @param i       Indice de la classe dont on veut calculer le niveau.
	 * @param parents Liste des parents de chaque classe.
	 * @param etat    Tableau d'état de visite ({@code 0} = non vu, {@code 1} = en cours, {@code 2} = terminé).
	 * @return Le numéro de la couche attribuée à la classe {@code i} (ou {@code -1} en cas de cycle détecté).
	 */
	private int calculerNiveau(int i, List<List<Integer>> parents, int[] etat)
	{
		if (etat[i] == 2) return this.niveau[i]; // Si déjà calculé, renvoie directement le résultat
		if (etat[i] == 1) return -1;             // Si déjà en cours de visite, il y a un cycle : on ignore ce lien

		etat[i] = 1;    // Marque la classe comme en cours de traitement
		int max = -1;   // Si la classe n'a aucun parent, max restera -1 (donc niveau = 0)

		// Cherche le niveau le plus bas parmi tous les parents de la classe i
		for (int parent : parents.get(i))
			max = Math.max(max, this.calculerNiveau(parent, parents, etat));

		this.niveau[i] = max + 1; // Place l'enfant un étage en dessous de son parent le plus bas
		etat[i]        = 2;       // Marque la classe comme terminée

		return this.niveau[i]; // Renvoie le niveau calculé
	}

	/**
	 * Effectue un parcours en largeur pour placer les classes non encore positionnées
	 * un étage en dessous de la classe à laquelle elles sont reliées.
	 *
	 * @param file  File d'attente contenant les indices des classes déjà placées à explorer.
	 * @param place Tableau de booléens indiquant si chaque classe possède déjà un étage.
	 */
	private void propagerParAssociations(List<Integer> file, boolean[] place)
	{
		int tete = 0; // Indice de lecture dans la file d'attente

		// Tant qu'il reste des classes à traiter dans la file
		while (tete < file.size())
		{
			int courant = file.get(tete++); // Récupère la classe suivante et avance la tête de lecture

			// Parcourt tous les voisins de la classe courante
			for (int voisin : this.voisins.get(courant))
			{
				// Si ce voisin n'a pas encore d'étage
				if (!place[voisin])
				{
					place[voisin]       = true;                    // Marque le voisin comme placé
					this.niveau[voisin] = this.niveau[courant] + 1; // Le place un étage en dessous
					file.add(voisin);                              // L'ajoute à la fin de la file pour propager ensuite
				}
			}
		}
	}


	/* ------------------------------------------------------------ */
	/*              ÉTAPE 2 : RÉDUCTION DES CROISEMENTS             */
	/* ------------------------------------------------------------ */

	/**
	 * Réduit les croisements de liens entre couches voisines en effectuant des balayages
	 * descendants et ascendants basés sur la méthode du barycentre.
	 */
	private void reduireCroisements()
	{
		List<List<Integer>> meilleur      = this.copier(this.couches); // Sauvegarde l'ordre initial comme meilleur ordre
		int                 meilleurScore = this.compterCroisements(); // Compte le nombre de croisements initial

		// Répète jusqu'à NB_BALAYAGES allers-retours tant qu'il reste au moins un croisement
		for (int essai = 0; essai < NB_BALAYAGES && meilleurScore > 0; essai++)
		{
			// Balayage vers le bas : chaque couche s'aligne sur la couche juste au-dessus
			for (int n = 1; n < this.couches.size(); n++)
				this.trierParBarycentre(n, n - 1);

			// Balayage vers le haut : chaque couche s'aligne sur la couche juste en dessous
			for (int n = this.couches.size() - 2; n >= 0; n--)
				this.trierParBarycentre(n, n + 1);

			int score = this.compterCroisements(); // Recalcule le nombre de croisements après l'aller-retour

			// Si cette disposition a moins de croisements, on la garde comme nouvelle référence
			if (score < meilleurScore)
			{
				meilleurScore = score;
				meilleur      = this.copier(this.couches);
			}
		}

		this.couches = meilleur; // Applique la meilleure disposition trouvée
		this.majRangs();         // Met à jour les rangs définitifs de chaque classe
	}

	/**
	 * Trie les classes d'une couche selon la position moyenne (barycentre) de leurs voisines
	 * situées dans une couche voisine de référence.
	 *
	 * @param numCouche    Indice de la couche à réordonner.
	 * @param numReference Indice de la couche voisine (du dessus ou du dessous) servant de repère.
	 */
	private void trierParBarycentre(int numCouche, int numReference)
	{
		final double[] barycentre = new double[this.nb]; // Stocke le barycentre calculé pour chaque classe

		// Calcule le barycentre de chaque classe présente dans numCouche
		for (int classe : this.couches.get(numCouche))
		{
			double somme     = 0; // Somme des rangs des voisines dans la couche de référence
			int    nbVoisins = 0; // Nombre de voisines trouvées dans la couche de référence

			// Parcourt tous les voisins de la classe
			for (int voisin : this.voisins.get(classe))
			{
				// Ne prend en compte que les voisins situés sur la couche de référence
				if (this.niveau[voisin] == numReference)
				{
					somme += this.rang[voisin]; // Ajoute la position horizontale (rang) du voisin
					nbVoisins++;                // Incrémente le compteur de voisins
				}
			}

			// Si la classe n'a aucun voisin sur la couche de référence, elle garde sa position actuelle
			barycentre[classe] = (nbVoisins == 0) ? this.rang[classe] : somme / nbVoisins;
		}

		// Trie la couche du plus petit barycentre au plus grand (tri stable : conserve l'ordre en cas d'égalité)
		Collections.sort(this.couches.get(numCouche), new Comparator<Integer>()
		{
			public int compare(Integer a, Integer b)
			{
				return Double.compare(barycentre[a], barycentre[b]);
			}
		});

		this.majRangs(); // Met à jour les rangs après le tri de la couche
	}

	/**
	 * Compte le nombre total de croisements de liens entre toutes les paires de couches adjacentes.
	 * Les liens qui sautent une ou plusieurs couches intermédiaires sont ignorés.
	 *
	 * @return Le nombre total d'intersections détectées.
	 */
	private int compterCroisements()
	{
		int total = 0; // Compteur global des croisements

		// Parcourt chaque paire de couches consécutives (n en haut, n + 1 en bas)
		for (int n = 0; n < this.couches.size() - 1; n++)
		{
			List<int[]> liens = new ArrayList<int[]>(); // Liste des liens {classeHaut, classeBas} entre ces 2 couches

			// Collecte tous les liens reliant la couche n à la couche n + 1
			for (int haut : this.couches.get(n))
				for (int bas : this.voisins.get(haut))
					if (this.niveau[bas] == n + 1)
						liens.add(new int[] {haut, bas});

			// Compare chaque paire de liens (i et j) pour savoir s'ils se croisent
			for (int i = 0; i < liens.size(); i++)
			{
				for (int j = i + 1; j < liens.size(); j++)
				{
					int ecartHaut = this.rang[liens.get(i)[0]] - this.rang[liens.get(j)[0]]; // Écart de rang en haut
					int ecartBas  = this.rang[liens.get(i)[1]] - this.rang[liens.get(j)[1]]; // Écart de rang en bas

					// Si les signes sont opposés (produit négatif), les deux segments se croisent
					if (ecartHaut * ecartBas < 0)
						total++;
				}
			}
		}

		return total; // Renvoie le nombre total de croisements
	}


	/* ------------------------------------------------------------ */
	/*                 ÉTAPE 3 : LES COORDONNÉES                    */
	/* ------------------------------------------------------------ */

	/**
	 * Calcule les coordonnées finales {@code (x, y)} en pixels de chaque classe à partir
	 * des couches et de l'ordre déterminés aux étapes précédentes.
	 *
	 * @param positions Tableau {@code double[nb][2]} à remplir avec les coordonnées {@code (x, y)} du coin haut-gauche.
	 */
	private void calculerCoordonnees(double[][] positions)
	{
		int nbCouches = this.couches.size(); // Nombre total d'étages

		// --- 1) Calcul des coordonnées verticales Y ---
		double[] yCouche = new double[nbCouches]; // Coordonnée Y de départ de chaque étage
		double   y       = MARGE;                 // Commence à la marge supérieure

		for (int n = 0; n < nbCouches; n++)
		{
			yCouche[n] = y; // Enregistre le Y de la couche n

			double hauteurMax = 0; // Cherche la hauteur de la boîte la plus haute de cette couche
			for (int classe : this.couches.get(n))
				hauteurMax = Math.max(hauteurMax, this.hauteurs[classe]);

			y += hauteurMax + ECART_Y; // Passe à l'étage suivant en ajoutant la hauteur max et l'écart vertical
		}

		// --- 2) Calcul initial des coordonnées horizontales X (couches centrées) ---
		double[] largeurCouche = new double[nbCouches]; // Largeur totale de chaque couche
		double   largeurMax    = 0;                     // Largeur de la couche la plus large

		for (int n = 0; n < nbCouches; n++)
		{
			largeurCouche[n] = this.largeurDeCouche(n);
			largeurMax       = Math.max(largeurMax, largeurCouche[n]);
		}

		double[] centreX = new double[this.nb]; // Position X du centre de chaque boîte

		for (int n = 0; n < nbCouches; n++)
		{
			// Calcule le décalage de départ pour centrer la couche n par rapport à la couche la plus large
			double x = (largeurMax - largeurCouche[n]) / 2.0;

			// Place les boîtes de la couche n côte à côte en mémorisant leur centre horizontal
			for (int classe : this.couches.get(n))
			{
				centreX[classe] = x + this.largeurs[classe] / 2.0; // Centre = bord gauche + demi-largeur
				x += this.largeurs[classe] + ECART_X;              // Avance au bord gauche de la boîte suivante
			}
		}

		// --- 3) Affinage horizontal pour aligner les classes liées ---
		for (int passe = 0; passe < NB_AFFINAGES; passe++)
		{
			// Passe descendante : rapproche chaque couche de ses voisines du dessus
			for (int n = 1; n < nbCouches; n++)
				this.rapprocherDesVoisines(n, n - 1, centreX);

			// Passe montante : rapproche chaque couche de ses voisines du dessous
			for (int n = nbCouches - 2; n >= 0; n--)
				this.rapprocherDesVoisines(n, n + 1, centreX);
		}

		// --- 4) Recalage global sur la marge gauche et écriture des coordonnées finales ---
		double xMin = Double.MAX_VALUE; // Cherche le bord gauche le plus à gauche de tout le diagramme

		for (int i = 0; i < this.nb; i++)
			xMin = Math.min(xMin, centreX[i] - this.largeurs[i] / 2.0);

		// Calcule le coin haut-gauche (x, y) final de chaque classe
		for (int i = 0; i < this.nb; i++)
		{
			positions[i][0] = centreX[i] - this.largeurs[i] / 2.0 - xMin + MARGE; // X décalé pour démarrer à MARGE
			positions[i][1] = yCouche[this.niveau[i]];                            // Y correspondant à son étage
		}
	}

	/**
	 * Déplace horizontalement les boîtes d'une couche pour les rapprocher du centre moyen
	 * de leurs voisines situées dans une couche de référence, tout en empêchant tout chevauchement.
	 *
	 * @param numCouche    Indice de la couche dont on ajuste les positions horizontales.
	 * @param numReference Indice de la couche voisine utilisée comme repère d'alignement.
	 * @param centreX      Tableau contenant le centre horizontal (X) actuel de chaque classe.
	 */
	private void rapprocherDesVoisines(int numCouche, int numReference, double[] centreX)
	{
		List<Integer> couche  = this.couches.get(numCouche); // Liste ordonnée des classes de la couche
		double[]      souhait = new double[couche.size()];    // Position X idéale souhaitée pour chaque boîte
		double[]      x       = new double[couche.size()];    // Position X ajustée sans chevauchement

		// 1) Calcule la position souhaitée = moyenne des centres X des voisines dans la couche de référence
		for (int i = 0; i < couche.size(); i++)
		{
			int    classe    = couche.get(i);
			double somme     = 0;
			int    nbVoisins = 0;

			for (int voisin : this.voisins.get(classe))
			{
				if (this.niveau[voisin] == numReference)
				{
					somme += centreX[voisin];
					nbVoisins++;
				}
			}

			// Sans voisin dans la couche de référence, la boîte souhaite rester à sa position actuelle
			souhait[i] = (nbVoisins == 0) ? centreX[classe] : somme / nbVoisins;
			x[i]       = souhait[i];
		}

		// 2) Balayage gauche -> droite : repousse vers la droite les boîtes trop proches ou superposées
		for (int i = 1; i < x.length; i++)
		{
			// Distance minimale entre deux centres = demi-largeur gauche + demi-largeur droite + écart minimal
			double ecartMin = (this.largeurs[couche.get(i - 1)] + this.largeurs[couche.get(i)]) / 2.0 + ECART_X;
			x[i] = Math.max(x[i], x[i - 1] + ecartMin); // Pousse la boîte i si elle empiète sur la boîte i - 1
		}

		// 3) Recentrage : compense la dérive vers la droite causée par les poussées précédentes
		double decalage = 0;
		for (int i = 0; i < x.length; i++)
			decalage += souhait[i] - x[i]; // Calcule l'écart moyen entre positions souhaitées et obtenues
		decalage /= x.length;

		// Applique les nouvelles positions centrées dans le tableau centreX
		for (int i = 0; i < x.length; i++)
			centreX[couche.get(i)] = x[i] + decalage;
	}


	/* ------------------------------------------------------------ */
	/*                       PETITS OUTILS                          */
	/* ------------------------------------------------------------ */

	/**
	 * Calcule la largeur totale occupée par une couche (somme des largeurs de ses boîtes
	 * plus les espaces horizontaux {@code ECART_X} entre elles).
	 *
	 * @param numCouche Indice de la couche concernée.
	 * @return La largeur totale de la couche en pixels.
	 */
	private double largeurDeCouche(int numCouche)
	{
		double        largeur = 0;
		List<Integer> couche  = this.couches.get(numCouche);

		// Additionne la largeur de chaque boîte de la couche
		for (int classe : couche)
			largeur += this.largeurs[classe];

		// Ajoute (nombre de boîtes - 1) intervalles ECART_X (0 si la couche est vide)
		return largeur + Math.max(0, couche.size() - 1) * ECART_X;
	}

	/**
	 * Met à jour le tableau {@code rang} pour que {@code rang[classe]} corresponde
	 * exactement à l'indice de position (de gauche à droite) de la classe dans sa couche.
	 */
	private void majRangs()
	{
		for (List<Integer> couche : this.couches)
			for (int i = 0; i < couche.size(); i++)
				this.rang[couche.get(i)] = i; // Enregistre la position i de la classe dans sa couche
	}

	/**
	 * Crée une copie indépendante (copie profonde des listes) de la structure des couches.
	 *
	 * @param source La liste de couches à dupliquer.
	 * @return Une nouvelle {@code List<List<Integer>>} contenant les mêmes éléments.
	 */
	private List<List<Integer>> copier(List<List<Integer>> source)
	{
		List<List<Integer>> copie = new ArrayList<List<Integer>>();

		// Copie chaque liste représentant une couche individuellement
		for (List<Integer> couche : source)
			copie.add(new ArrayList<Integer>(couche));

		return copie;
	}

	/**
	 * Vérifie qu'un indice de classe est valide (compris entre {@code 0} et {@code nb - 1}).
	 *
	 * @param i Indice de classe à vérifier.
	 * @return {@code true} si l'indice existe dans le diagramme, {@code false} sinon.
	 */
	private boolean indexValide(int i)
	{
		return i >= 0 && i < this.nb;
	}
}
