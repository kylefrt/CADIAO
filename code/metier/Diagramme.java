package code.metier;

import java.util.*;

/** SAE 3.01 - Développement d'une application
* 
* <p>
* Diagramme UML contenant des classes et des relations entre ces classes
*
* Date     : 07/12/2026
* @author  : BASSAM YOUSSIF Youssif , FOREST Kyle , NACEF Malek , RICHARD Jenny
* @version 1.0
*/

public class Diagramme 
{
	/*- - - - - - - - - - - - - - */
	/*  Attributs de la classe    */
	/*- - - - - - - - - - - - - - */

	/** nom du diagramme */
	private String         nom ;

	/** Liste contenant toutes les classes du diagramme */
	private List<Classe>   lstClasses;

	/** Liste contenant toutes les relations entre les classes du diagramme */
	private List<Relation> lstRelations;


	/*- - - - - - - - - - - - - - -*/
	/*  Constructeur de la classe  */
	/*- - - - - - - - - - - - - - -*/

	/**
	 * Construit un diagramme UML vide.
	 * Un diagramme ne contient aucune classe et aucune relation par défaut.
	 * 
	 * @param nom  nom associé au diagramme
	 */
	public Diagramme ( String nom )
	{
		this.nom          = nom ;
		this.lstClasses   = new ArrayList<Classe>();
		this.lstRelations = new ArrayList<Relation>();
	}


	/*- - - - - - - - - - - - - - */
	/*         Accesseur          */
	/*- - - - - - - - - - - - - - */

	/** @return le nom du diagramme */
	public String getNom    ()            { return this.nom        ;}
	
	/**
	 * Recherche une classe du diagramme à partir de son nom.
	 * 
	 * @param nom  nom de la classe recherchée
	 * @return la classe portant ce nom, ou {@code null} si aucune classe ne correspond
	 */
	public Classe getClasse ( String nom )
	{ 
		for ( Classe c : this.lstClasses )
			if ( c.getNom().equals(nom) )
				return c ;

		return null ;
	}

	/** @return la liste de toutes les classes du diagramme */
	public List<Classe> getAllClasse()  { return this.lstClasses        ; }

	/** @return le nombre de classes présentes dans le diagramme */
	public int getNbClasses         ()  { return this.lstClasses.size() ; }

	/** @return la liste de toutes les relations du diagramme */
	public List<Relation> getAllRelations() {  return this.lstRelations ; }


	/*- - - - - - - - - - - - - - */
	/*        Modificateur        */
	/*- - - - - - - - - - - - - - */

	/** défini le nom du diagramme avec celui mis en paramètre 
	 * @param nom
	*/
	public void setNom ( String nom )  { this.nom = nom ; }	


	/*- - - - - - - - - - - - - - */
	/*          Méthodes          */
	/*- - - - - - - - - - - - - - */

	/**
	 * Ajoute une classe au diagramme.
	 * La classe n'est pas ajoutée si elle est {@code null} ou si elle est déjà présente.
	 * 
	 * @param c  classe à ajouter au diagramme
	 */
	public void ajouterClasse ( Classe c )
	{
		if ( c != null && !this.lstClasses.contains(c) )
			this.lstClasses.add(c);
	}

	/**
	 * Supprime une classe du diagramme.
	 * Rien n'est supprimé si la classe est {@code null} ou absente du diagramme.
	 * 
	 * @param c  classe à supprimer du diagramme
	 */
	public void supprimerClasse ( Classe c )
	{
		if ( c != null && this.lstClasses.contains(c))
		{
			Iterator<Relation> itRelation = this.lstRelations.iterator();
			while ( itRelation.hasNext() )
			{
				Relation r = itRelation.next();
				
				if ( r.getDepart() == c || r.getArrive() == c )
					itRelation.remove();
				else if ( r.getClassAssoc() == c )
					r.setClassAssoc(null);   // la relation reste, sans classe-association
			}

			this.lstClasses.remove(c);
		}
	}

	/**
	 * Ajoute une relation au diagramme.
	 * La relation n'est pas ajoutée si elle est {@code null} ou si elle est déjà présente.
	 * 
	 * @param r  relation à ajouter au diagramme
	 */
	public void ajouterRelation ( Relation r )
	{
		if ( r != null && !this.lstRelations.contains(r) )
			this.lstRelations.add(r);
	}

	/**
	 * Retire une relation du diagramme.
	 * Rien n'est retiré si la relation est {@code null} ou absente du diagramme.
	 * 
	 * @param r  relation à retirer du diagramme
	 */
	public void retirerRelation ( Relation r )
	{
		if ( r != null && this.lstRelations.contains(r))
			this.lstRelations.remove(r);
	}


	/**
	 * Permet de transformer le diagramme en langage UML suivant la DTD de cadiao.
	 * Le document généré contient l'en-tête XML, la déclaration de la DTD,
	 * puis toutes les classes suivies de toutes les relations.
	 * 
	 * @return le document UML complet du diagramme en correspondance avec la DTD cadiao
	 */
	public String toUml()
	{

		String sRet = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" + 
		              "<!DOCTYPE diagramme SYSTEM \"cadiao.dtd\">\n\n";
		
		sRet += "<diagramme " + String.format("%-20s", "nom=\"" + this.nom + "\">\n\n\n");

		for ( int cpt = 0; cpt < this.lstClasses.size(); cpt ++)
		{
			sRet += this.lstClasses.get(cpt).toUml();
		}

		sRet += "\n\n\n";


		for ( int cpt = 0; cpt < this.lstRelations.size(); cpt ++)
		{
			sRet += this.lstRelations.get(cpt).toUml();
		}

		return sRet + "\n\n\n </diagramme>";
	}

	
	/**
	 * Replace toutes les classes pour limiter les croisements de liens.
	 * 
	 * @param tailles [lig][0] = largeur, [lig][1] = hauteur de la n-ème classe de getAllClasse()
	 */
	public void organiser(double[][] tailles)
	{
		List<Classe> lstClasses = this.getAllClasse();
		int          nb         = lstClasses.size();

		if ( nb == 0 || tailles.length != nb )
			return;

		double[] largeurs = new double[nb];
		double[] hauteurs = new double[nb];

		for ( int lig = 0; lig < nb; lig++ )
		{
			largeurs[lig] = tailles[lig][0];
			hauteurs[lig] = tailles[lig][1];
		}

		DispositionAuto disposition = new DispositionAuto(largeurs, hauteurs);

		for ( Relation r : this.getAllRelations() )
		{
			int indexDepart  = this.indexDe(r.getDepart().getNom());
			int indexArrivee = this.indexDe(r.getArrive().getNom());

			if ( indexDepart == -1 || indexArrivee == -1 || indexDepart == indexArrivee )
				continue;

			// Le triangle est dessiné côté arrivée : l'arrivée est donc le parent
			if ( this.estHierarchie(r.getType().name()) )
				disposition.ajouterHeritage(indexDepart, indexArrivee);
			else
				disposition.ajouterAssociation(indexDepart, indexArrivee);

			// Une classe-association se place près des deux classes qu'elle relie
			if ( r.getClassAssoc() != null )
			{
				int indexAssoc = this.indexDe(r.getClassAssoc().getNom());

				if ( indexAssoc != -1 )
				{
					disposition.ajouterAssociation(indexAssoc, indexDepart );
					disposition.ajouterAssociation(indexAssoc, indexArrivee);
				}
			}
		}

		double[][] positions = disposition.calculer();

		for ( int cpt = 0; cpt < nb; cpt++ )
			lstClasses.get(cpt).deplacer(positions[cpt][0], positions[cpt][1]);
	}

	/**
	 * Renvoie l'index d'une classe dans getAllClasse(),
	 * @return {@code -1} si elle n'existe pas
	 * 
	 * @param nomClasse le nom de la classe dont on veut l'index 
	*/
	private int indexDe(String nomClasse)
	{
		List<Classe> lstClasses = this.getAllClasse();

		for ( int i = 0; i < lstClasses.size(); i++ )
			if ( lstClasses.get(i).getNom().equals(nomClasse) )
				return i;

		return -1;
	}

	/**
	 * @return {@code true} si la relation possède un parent au-dessus de l'enfant
	*/
	private boolean estHierarchie(String type)
	{
		String t = type.toUpperCase();

		return t.contains("HERITAGE") || t.contains("GENERALISATION") || t.contains("IMPLEMENTATION");
	}
}