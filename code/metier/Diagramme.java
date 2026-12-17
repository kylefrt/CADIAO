package code.metier;

import java.util.*;

/** SAE 3.01 - Développement d'une application
* 
* Diagramme UML contenant des classes et des relations entre ces classes
*
* Date     : 07/12/2026
* @author  : BASSAM YOUSSIF Youssif , FOREST Kyle , NACEF Malek , RICHARD Jenny
* @version 1.0
*/

public class Diagramme 
{
	/*----------------------------*/
	/*  Attributs de la classe    */
	/*----------------------------*/

	/** nom du diagramme */
	private String         nom ;

	/** Liste contenant toutes les classes du diagramme */
	private List<Classe>   lstClasses;

	/** Liste contenant toutes les relations entre les classes du diagramme */
	private List<Relation> lstRelations;


	/*-----------------------------*/
	/*  Constructeur de la classe  */
	/*-----------------------------*/

	/**
	 * Construit un diagramme UML vide
	 * Un diagramme ne contient aucune classe et aucune relation par défaut
	 * 
	 * @param nom  nom associé au diagramme
	 */
	public Diagramme ( String nom )
	{
		this.nom          = nom                       ;
		this.lstClasses   = new ArrayList<Classe>()   ;
		this.lstRelations = new ArrayList<Relation>() ;
	}



	/*----------------------------*/
	/*         Accesseur          */
	/*----------------------------*/

	/** @return le nom du diagramme */
	public String         getNom         ()  { return this.nom               ; }

	/** @return la liste de toutes les classes du diagramme */
	public List<Classe>   getAllClasse   ()  { return this.lstClasses        ; }

	/** @return le nombre de classes présentes dans le diagramme */
	public int            getNbClasses   ()  { return this.lstClasses.size() ; }

	/** @return la liste de toutes les relations du diagramme */
	public List<Relation> getAllRelations() {  return this.lstRelations      ; }

	/**
	 * Recherche une classe du diagramme à partir de son nom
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

	/** @return les infos de la classe sous formes d'un tableau de String,
	 * ou {@code null} si elle n'existe pas
	 */
	public String[] getInfosClasse ( String nomClasse )
	{
		Classe c ;

		c = this.getClasse(nomClasse);

		if ( c == null ) return null;

		return c.getInfos();
	}

	/** 
	 * @return Une liste de toutes les nom de classes
	*/
	public List<String> getNomsClasses ()
	{
		List<String> lst = new ArrayList<String>();
		
		for ( Classe c : this.lstClasses )
				lst.add(c.getNom());
		
		return lst;
	}

	/**
	 * @param nomClasse le nom de la classe d'ou on veut obtenir l'index
	 * @return l'index de la relation en fonction de son nom
	 */
	public List<Integer> getIndexRelations ( String nomClasse )
	{
		List<Integer> lstIndex      = new ArrayList<Integer>();
		List<Relation> lstRelations = this.getAllRelations  ();
 
		for ( int cpt = 0; cpt < lstRelations.size(); cpt++ )
		{
			Relation r = lstRelations.get(cpt);
 
			if (     r.getDepart().getNom().equals(nomClasse) || r.getArrive().getNom().equals(nomClasse) || 
			       ( r.getClassAssoc() != null && r.getClassAssoc().getNom().equals(nomClasse) ) )
				lstIndex.add(cpt);
		}
 
		return lstIndex;
	}

	/**
	 * @param index l'index de la relation associée à l'information recherchée
	 * @return les informations de la relation en fonction de son index sous forme d'un tableau de String[]
	 */
	public String[] getInfosRelation ( int index )
	{
		if ( index < 0 || index >= this.lstRelations.size() ) return null;
		
		return this.lstRelations.get(index).getInfos();
	}


	/*----------------------------*/
	/*        Modificateur        */
	/*----------------------------*/

	/**
	 * défini le nom du diagramme avec celui mis en paramètre
	 * @param nom
	*/
	public void setNom ( String nom )  { this.nom = nom ; }	



	/*----------------------------*/
	/*          Méthodes          */
	/*----------------------------*/

	/**
	 * Ajoute une classe au diagramme.
	 * La classe n'est pas ajoutée si elle est {@code null} ou si elle est déjà présente
	 * 
	 * @param c  classe à ajouter au diagramme
	 */
	public void ajouterClasse ( Classe c )
	{
		if ( c != null && !this.lstClasses.contains(c) )
			this.lstClasses.add(c);
	}

	/**
	 * Supprime une classe du diagramme
	 * Rien n'est supprimé si la classe est {@code null} ou absente du diagramme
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
	 * Supprime la classe nommée nomClasse
	 *  Rien si elle n'existe pas
	 */
	public void supprimerClasse ( String nomClasse )
	{
		this.supprimerClasse( this.getClasse(nomClasse) );
	}

	/**
	 *  Crée ou modifie un attribut de la classe nomClasse
	 *  @return null si tout va bien, sinon le message qui correspond à l'erreur
	 */
	public String changerAttribut ( String nomClasse, Integer index, String nom, String type, String mult, String visibilite, boolean statique, boolean constante )
	{
		Classe c ;

		c = this.getClasse(nomClasse);

		if ( c == null ) return "Classe introuvable";

		return c.changerAttribut( index , nom , type , mult , EVisibilite.convertirVisibilite(visibilite) , statique , constante );
	}

	/**
	 *  Crée ou modifie une méthode de la classe nomClasse
	 *  @return null si tout va bien, sinon le message qui correspond à l'erreur
	 */
	public String changerMethode ( String nomClasse, Integer index, String nom, String retour, String visibilite, boolean statique, boolean abstraite, String[][] tabParam )
	{
		Classe c ;

		c = this.getClasse(nomClasse);

		if ( c == null ) return "Classe introuvable";

		return c.changerMethode( index , nom , retour , EVisibilite.convertirVisibilite(visibilite) , statique , abstraite , tabParam );
	}

	/**
	 * Ajoute une relation au diagramme
	 * La relation n'est pas ajoutée si elle est {@code null} ou si elle est déjà présente
	 * 
	 * @param r  relation à ajouter au diagramme
	 */
	public void ajouterRelation ( Relation r )
	{
		if ( r != null && !this.lstRelations.contains(r) )
			this.lstRelations.add(r);
	}

	/**
	 * Retire une relation du diagramme
	 * Rien n'est retiré si la relation est {@code null} ou absente du diagramme
	 * 
	 * @param r  relation à retirer du diagramme
	 */
	public void retirerRelation ( Relation r )
	{
		if ( r != null && this.lstRelations.contains(r))
			this.lstRelations.remove(r);
	}


	/** 
	 * Crée une nouvelle classe nommée NouvelleClasse
	 * la position du coin en haut a gauche est décalée éviter que les classes s'empilent
	 *
	 * @return le nom de la classe créée
	 */
	public String creerClasse ()
	{
		String nom = "NouvelleClasse";
		int cpt = 2;
		
		while ( this.getClasse(nom) != null )
			nom = "NouvelleClasse" + cpt++;
			
			int pos = 20 + 30 * this.lstClasses.size();
			
			this.ajouterClasse(new Classe(nom, pos, pos));
			
			return nom;
	}

	/** 
	 * @return null si tout va bien, sinon le message qui correspond à l'erreur
	 */
	public String modifierClasse ( String ancienNom, String nom, EVisibilite visibilite, EStereotype stereotype, boolean abstraite )
	{
		Classe classe = this.getClasse(ancienNom);
		Classe autre  = this.getClasse(nom);
		boolean resteAbstraite ;

		if ( classe == null ) return "Classe introuvable";
	
		if ( !Regles.estIdentifiant(nom) ) return "Nom de classe invalide";

		if ( autre != null && autre != classe ) return "Une classe s'appelle déjà " + nom;

		if ( visibilite == EVisibilite.PACKAGE ) return "Une classe ne peut pas être package";

		if ( stereotype != EStereotype.CLASS ) abstraite = false;

		resteAbstraite = abstraite || stereotype == EStereotype.INTERFACE;

		if ( !resteAbstraite && classe.aMethodeAbstraite() )
			return "La classe a des méthodes abstract : cochez \"abstraite\" ou retirez abstract de ces méthodes";

		classe.setNom       (nom       );
		classe.setVisibilite(visibilite);
		classe.setStereotype(stereotype);
		classe.setAbstraite (abstraite );
		
		return null;
	}


	/**
	 * @return {@code true} si le nouveau stéréotype casse un lien qui arrive sur la classe 
	 */
	public boolean stereotypeIncompatible ( String nomClasse, EStereotype stereotype )
	{
		for ( Relation r : this.lstRelations )
		{
			if ( !r.getArrive().getNom().equals(nomClasse) )
				continue;

			if ( r.getType() == ETypeRelation.GENERALISATION && stereotype == EStereotype.INTERFACE ) return true;
		
			if ( r.getType() == ETypeRelation.IMPLEMENTATION && stereotype != EStereotype.INTERFACE ) return true;
		}
		
		return false;
	}



	/**
	 * Replace toutes les classes pour limiter les croisements de liens
	 * 
	 * @param tailles tableau de double conportant la taille de chaque classe,
	 * [lig][0] = largeur de la classe, [lig][1] = hauteur de la classe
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

			// Le triangle est dessiné côté arrivée, l'arrivée est donc le parent
			if ( r.getType().estHierarchique() )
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
	 *  @param type type de la relation
	 *  @param depart classe depart de la relation
	 *  @param arrive classe arrive de la relation
	 *  @param lstIgnores liste des index des relations que nous voulons ignorés
	 *
	 * @return {@code true} si un lien identique existe
	 */
	public boolean existeRelation ( String type , String depart , String arrive , List<Integer> lstIgnores )
	{
		for ( int cpt = 0; cpt < this.lstRelations.size(); cpt++ )
		{
			if ( lstIgnores.contains(cpt) ) continue;
			
			Relation r = this.lstRelations.get(cpt);
			if ( Relation.estMemeLien(type , depart , arrive , r.getType().name() , r.getDepart().getNom() , r.getArrive().getNom()) )
			{ 
				return true;
			}
		}	 
		return false;
	}


	/**
	 * Retire la relation n°index, rien si l'index est faux
	 * 
	 * @param index indice de la relation qu'on veut retirer 
	*/
	public void retirerRelation ( int index )
	{
		if ( index >= 0 && index < this.lstRelations.size() )
		{
			this.lstRelations.remove(index);
		}
	}


	/**
	 *  @param index  index de la relation à modifier, {@code null} si la rzlation n'existe pas
	 *  @param type type de la relation
	 *  @param depart classe depart de la relation
	 *  @param arrive classe arrive de la relation
	 *  @param multDepart la multiplicité de départ de la relation 
	 *  @param multArrive la multiplicité de arrive de la relation 
	 *  @param roleDepart le role de depart de la relation
	 *  @param roleArrive le role de arrivé de la relation
	 *  @param classeAssoc la classe d'association ou {@code null} si il y en a pas
	 *
	 * @return {@code true} si le lien a été changé ou ajouté
	 */
	public boolean changerRelation ( Integer index, String type, String depart, String arrive, String multDepart, String multArrive, String roleDepart, String roleArrive, String classeAssoc )
	{
		Classe        clsDepart = this.getClasse(depart);
		Classe        clsArrive = this.getClasse(arrive);
		Classe        clsAssoc  = null;
		ETypeRelation typeRel   = ETypeRelation.valueOf(type);
 
		if ( clsDepart == null || clsArrive == null )
			return false;
 
		// Seule une association a des multiplicités, des rôles et une classe d'association
		if ( !typeRel.aDesMultiplicites())
		{
			multDepart  = "1";
			multArrive  = "1";
			roleDepart  = null;
			roleArrive  = null;
			classeAssoc = null;
		}
 
		if ( multDepart == null || multDepart.isEmpty() || multArrive == null || multArrive.isEmpty() )
			return false;
 
		if ( classeAssoc != null )
		{
			clsAssoc = this.getClasse(classeAssoc);
 
			if ( clsAssoc == null || clsAssoc == clsDepart || clsAssoc == clsArrive )
				return false;
		}
 
		Relation r;
 
		if ( index == null )
		{
			r = new Relation(typeRel, clsDepart, clsArrive, multDepart, multArrive);
			this.ajouterRelation(r);
		}
		else
		{
			r = this.getAllRelations().get(index);
			r.setType       (typeRel   );
			r.setDepart     (clsDepart );
			r.setArrive     (clsArrive );
			r.setMultiDepart(multDepart);
			r.setMultiArrive(multArrive);
		}
 
		r.setRoleDepart(roleDepart);
		r.setRoleArrive(roleArrive);
		r.setClassAssoc(clsAssoc  );
 
		return true;
	}


	/**
	 * Renvoie l'index d'une classe dans getAllClasse(),
	 * 
	 * @param nomClasse le nom de la classe 
	 * 
	 * @return {@code -1} si elle n'existe pas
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
	 *  @param enfant classe qui hérite de parent
	 *  @param parent classe parent de enfant
	 *  @param lstIgnores liste d'index des classes à ignorées
	 * 
	 * @return {@code true} si la classe enfant hérite déjà de la classe parent
	 */
	private boolean herite ( Classe enfant, Classe parent, List<Integer> lstIgnores )
	{
		for ( int cpt = 0; cpt < this.lstRelations.size(); cpt++ )
		{
			Relation r = this.lstRelations.get(cpt);

			if ( lstIgnores.contains(cpt) || r.getType() != ETypeRelation.GENERALISATION || r.getDepart() != enfant )
				continue;

			if ( r.getArrive() == parent || this.herite(r.getArrive(), parent, lstIgnores) )
				return true;
		}

		return false;
	}

	/**
	 *  @param enfant la classe qu'on veut analysé
	 *  @param lstIgnores liste d'index des classes à ignorées
	 * 
	 * @return {@code true} si la classe hérite déjà d'une classe 
	 */
	private boolean aDejaUnParent ( Classe enfant, List<Integer> lstIgnores )
	{
		for ( int cpt = 0; cpt < this.lstRelations.size(); cpt++ )
		{
			Relation r = this.lstRelations.get(cpt);

			if ( !lstIgnores.contains(cpt) && r.getType() == ETypeRelation.GENERALISATION && r.getDepart() == enfant )
				return true;
		}

		return false;
	}

	/** 
	 *  Vérifie un lien avant de l'ajouter ou de le modifier
	 * 
	 *  @param type type de la relation
	 *  @param depart classe depart de la relation
	 *  @param arrive classe arrive de la relation
	 *  @param multDepart la multiplicité de départ de la relation 
	 *  @param multArrive la multiplicité de arrive de la relation 
	 *  @param roleDepart le role de depart de la relation
	 *  @param roleArrive le role de arrivé de la relation
	 *  @param classeAssoc la classe d'association ou {@code null} si il y en a pas
	 *  @param lstIgnores index des relations à ne pas compter
	 * 
	 *  @return {@code null} si le lien est correct, sinon renvoie le message associé à l'erreur
	 */
	public String verifierRelation ( String type, String depart, String arrive, String multDepart, String multArrive, String roleDepart, String roleArrive, String classeAssoc, List<Integer> lstIgnores )
	{
		Classe clsDepart = this.getClasse(depart);
		Classe clsArrive = this.getClasse(arrive);

		if ( clsDepart == null || clsArrive == null )
			return "Choisissez une classe de départ et une classe d'arrivée";

		if ( this.existeRelation(type, depart, arrive, lstIgnores) )
			return "Ce lien existe déjà dans le diagramme";

		ETypeRelation typeRel = ETypeRelation.valueOf(type);
		EStereotype   stDep   = clsDepart.getStereotype();
		EStereotype   stArr   = clsArrive.getStereotype();

		if ( typeRel == ETypeRelation.GENERALISATION )
		{
			if ( clsDepart == clsArrive )
				return "Une classe ne peut pas hériter d'elle-même";

			if ( stDep == EStereotype.ENUMERATION || stArr == EStereotype.ENUMERATION )
				return "Une énumération ne peut ni hériter ni être héritée";

			if ( stDep != stArr )
				return "Une généralisation relie deux classes ou deux interfaces";

			if ( stDep == EStereotype.CLASS && this.aDejaUnParent(clsDepart, lstIgnores) )
				return depart + " hérite déjà d'une classe";

			return null;
		}

		if ( typeRel == ETypeRelation.IMPLEMENTATION )
		{
			if ( stArr != EStereotype.INTERFACE )
				return "La classe d'arrivée d'une implémentation doit être une interface";

			if ( stDep == EStereotype.INTERFACE )
				return "Une interface n'implémente rien";

			return null;
		}

		// Association
		if ( !Regles.estMultipliciteValide(multDepart) || !Regles.estMultipliciteValide(multArrive) )
			return "Multiplicité invalide";

		if ( ( roleDepart != null && !Regles.estIdentifiant(roleDepart) ) || ( roleArrive != null && !Regles.estIdentifiant(roleArrive) ) )
			return "Le rôle est invalide, seulemnt les lettres, les chiffres et aucun espace est autorisé";

		if ( classeAssoc != null && ( classeAssoc.equals(depart) || classeAssoc.equals(arrive) || this.getClasse(classeAssoc) == null ) )
			return "La classe d'association doit exister et être différente des deux classes reliées";

		return null;
	}

	/**
	 *  Vérifie tous les liens avant de les appliquer.
	 *  @return {@code null} null si tout est correct
	 */
	public String verifierLiens ( List<String[]> lstLiens, List<Integer> lstIndex, List<Integer> lstRetires )
	{
		// Les liens affichés remplacent ceux du diagramme : on ignore leurs anciennes versions
		List<Integer> lstIgnores = new ArrayList<Integer>(lstRetires);

		for ( Integer index : lstIndex )
			if ( index != null ) lstIgnores.add(index);

		for ( int cpt = 0; cpt < lstLiens.size(); cpt++ )
		{
			String[] l = lstLiens.get(cpt);

			for ( int autre = 0; autre < cpt; autre++ )
			{
				String[] o = lstLiens.get(autre);

				if ( Relation.estMemeLien(l[0], l[1], l[2], o[0], o[1], o[2]) )
					return "Lien " + (cpt + 1) + " en double avec le lien " + (autre + 1);

				if (    l[0].equals("GENERALISATION") && o[0].equals("GENERALISATION") && l[1].equals(o[1])
				     && this.getClasse(l[1]) != null && this.getClasse(l[1]).getStereotype() == EStereotype.CLASS )
					return "Lien " + (cpt + 1) + " : " + l[1] + " hérite déjà d'une classe";
			}

			String erreur = this.verifierRelation(l[0], l[1], l[2], l[3], l[4], l[5], l[6], l[7], lstIgnores);

			if ( erreur != null )
				return "Lien " + (cpt + 1) + " : " + erreur;
		}

		return null;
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

}