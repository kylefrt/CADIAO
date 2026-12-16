package code.metier;

import java.io.File;
import java.util.*;

import org.jdom2.*;
import org.jdom2.input.SAXBuilder;
import org.jdom2.input.sax.XMLReaders;


/** SAE 3.01 - Développement d'une application
* 
* <p>
* Lecture d'un fichier XML (suivant la DTD de cadiao) pour reconstruire un diagramme UML
*
* Date     : 07/12/2026
* @author  : BASSAM YOUSSIF Youssif , FOREST Kyle , NACEF Malek , RICHARD Jenny
* @version 1.0
*/

public class LectureXml
{
	/*- - - - - - - - - - - - - - */
	/*  Attributs de la classe    */
	/*- - - - - - - - - - - - - - */

	/** Diagramme qui va être construit à partir du fichier XML */
	private Diagramme diagramme;
	/** message de la dernière erreur de lecture ( null si la lecture a réussi ) */
	private String    erreur;


	/*- - - - - - - - - - - - - - */
	/*          Méthodes          */
	/*- - - - - - - - - - - - - - */

	/**
	 * Charge un diagramme à partir d'un fichier XML.
	 * Les classes sont lues en premier, puis les relations, car une relation
	 * fait référence à des classes déjà présentes dans le diagramme.
	 * 
	 * @param fichier  fichier XML à lire
	 * @return le diagramme construit, ou {@code null} si la lecture du fichier a échoué
	 */
	public Diagramme charger ( File fichier )
	{
	
		try
		{
			SAXBuilder builder = new SAXBuilder(XMLReaders.DTDVALIDATING); //permet de valider la dtd
			Document document = builder.build(fichier);

			if (document.getDocType() == null) //évite d'accepter les fichier sans déclaration de dtd avec doctype
				throw new JDOMException("Le fichier XML ne contient pas de déclaration DOCTYPE.");

			Element eltDiagramme = document.getRootElement();
			String nomDiagramme = eltDiagramme.getAttributeValue("nom");
			this.diagramme = new Diagramme(nomDiagramme);

			List<Element> lstClasses = eltDiagramme.getChildren("classe");
			for (Element elt : lstClasses)
			{
				Classe classe = lireClasse(elt);
				
				if (classe != null)
				{
					if ( this.diagramme.getClasse(classe.getNom()) != null )
						throw new JDOMException("Deux classes s'appellent " + classe.getNom());

					diagramme.ajouterClasse(classe);
				}
			}

			List<Element> lstRelations = eltDiagramme.getChildren("relation");
			for (Element elt : lstRelations)
			{
				Relation relation = lireRelation(elt);
				if (relation != null)
				{
					diagramme.ajouterRelation(relation);
				}
			}

			this.erreur = null;
				return diagramme;
			}
		catch (Exception e)
		{
			this.erreur = e.getMessage();
			return null;
		}
	}

	/**
	 * Lit une balise {@code <classe>} et construit la classe correspondante,
	 * avec ses attributs et ses méthodes.
	 * Par défaut, une classe est de stéréotype CLASS, publique, non abstraite,
	 * non masquée et positionnée en (0, 0).
	 * 
	 * @param elt  élément XML représentant la classe
	 * @return la classe construite
	 */
	private Classe lireClasse( Element elt ) throws JDOMException
	{
		String nom = elt.getAttributeValue("nom");
		EStereotype stereotype = EStereotype.CLASS;

		EVisibilite visibilite = EVisibilite.PUBLIC;

		boolean abstraite = false;
		int posX = 0;
		int posY = 0;

		boolean masquer = false;
		
		if ( elt.getAttribute("stereotype") != null )
			stereotype = this.convertirStereotype(elt.getAttributeValue("stereotype"));

		if ( elt.getAttribute("visibilite") != null )
			visibilite = this.convertirVisibilite(elt.getAttributeValue("visibilite"));

		if ( elt.getAttribute("abstract") != null )
			abstraite = Boolean.parseBoolean(elt.getAttributeValue("abstract"));

		if ( elt.getAttribute("positionX") != null )
			posX = this.convertirEntier(elt.getAttributeValue("positionX"), 0);

		if ( elt.getAttribute("positionY") != null )
			posY = this.convertirEntier(elt.getAttributeValue("positionY"), 0);

		if ( elt.getAttribute("masquer") != null )
			masquer = Boolean.parseBoolean(elt.getAttributeValue("masquer"));

	
		Classe classe = new Classe(nom , posX , posY );

		classe.setStereotype(stereotype);
		classe.setVisibilite(visibilite);
		classe.setAbstraite(abstraite);
		classe.setMasquer(masquer);

		List<Element> lstAttributs = elt.getChildren("attribut");
		for (Element eltAttribut : lstAttributs)
		{
			Attribut attribut = lireAttribut(eltAttribut);

			if (attribut != null)
			{
				classe.ajouterAttribut(attribut);
			}
		}

		List<Element> lstMethodes = elt.getChildren("methode");
		for (Element eltMethode : lstMethodes)
		{
			Methode methode = lireMethode(eltMethode);
			if (methode != null)
			{
				classe.ajouterMethode(methode);
			}
		}

		return classe;
	}
	

	/**
	 * Lit une balise {@code <attribut>} et construit l'attribut correspondant.
	 * Par défaut, un attribut est privé, non statique, non constant, non masqué et n'a pas de multiplicité.
	 * 
	 * @param elt  élément XML représentant l'attribut
	 * @return l'attribut construit
	 */
	private Attribut lireAttribut ( Element elt )
	{
		String nom = elt.getAttributeValue("nom");
		String type = elt.getAttributeValue("type");
		
		String multiplicite = "";
		EVisibilite visibilite = EVisibilite.PRIVATE;
		boolean estStatic = false;
		boolean estConstante = false;
		boolean estMasquer = false;
		
		if ( elt.getAttribute("multiplicite") != null )
			multiplicite = elt.getAttributeValue("multiplicite");
	
		if ( elt.getAttribute("visibilite") != null )
			visibilite = this.convertirVisibilite(elt.getAttributeValue("visibilite"));

		if ( elt.getAttribute("static") != null )
			estStatic = Boolean.parseBoolean(elt.getAttributeValue("static"));

		if ( elt.getAttribute("constante") != null )
			estConstante = Boolean.parseBoolean(elt.getAttributeValue("constante"));

		if ( elt.getAttribute("masquer") != null )
			estMasquer = Boolean.parseBoolean(elt.getAttributeValue("masquer"));

		Attribut a = new Attribut( type, estConstante, nom, visibilite, estStatic, estMasquer );
		
		if ( !multiplicite.isEmpty() )
			a.setMultiplicite(multiplicite);

		return a;
	}


	/**
	 * Lit une balise {@code <methode>} et construit la méthode correspondante, avec ses paramètres.
	 * Par défaut, une méthode retourne "void", est publique, non abstraite, non statique et non masquée.
	 * 
	 * @param elt  élément XML représentant la méthode
	 * @return la méthode construite
	 */
	private Methode lireMethode( Element elt ) throws JDOMException
	{
		String nom = elt.getAttributeValue("nom");
		String retour = "void"; 
		
		if ( elt.getAttribute("retour") != null )
			retour = elt.getAttributeValue("retour");

		EVisibilite visibilite = EVisibilite.PUBLIC; 
		if ( elt.getAttribute("visibilite") != null )
			visibilite = this.convertirVisibilite(elt.getAttributeValue("visibilite"));
		
		boolean estAbstraite = false;
		if ( elt.getAttribute("abstract") != null  )
			estAbstraite = Boolean.parseBoolean(elt.getAttributeValue("abstract"));
		
		boolean estStatic = false;
		if ( elt.getAttribute("static") != null )
			estStatic = Boolean.parseBoolean(elt.getAttributeValue("static"));

		boolean estMasquer = false;
		if ( elt.getAttribute("masquer") != null )
			estMasquer = Boolean.parseBoolean(elt.getAttributeValue("masquer"));

		Methode methode = new Methode( retour, estAbstraite, nom, visibilite, estStatic, estMasquer);
		
		for (Element eltParam : elt.getChildren("parametre"))
		{
			String typeParam = eltParam.getAttributeValue("type");
			String nomParam  = eltParam.getAttributeValue("nom");

			methode.ajouterParametre(new Parametre(typeParam, nomParam));
		}

		return methode;
	}

	/**
	 * Lit une balise {@code <relation>} et construit la relation correspondante.
	 * Les classes de départ, d'arrivée et d'association sont recherchées par leur nom
	 * dans le diagramme.
	 * Les rôles et la classe d'association sont facultatifs.
	 * 
	 * @param elt  élément XML représentant la relation
	 * @return la relation construite
	 */
	private Relation lireRelation( Element elt ) throws JDOMException
	{
		String roleDepart  = "";
		String roleArrive  = "";
		Classe clsAssoc = null;
		
		ETypeRelation type = this.convertirTypeRelation(elt.getAttributeValue("type")); 
		
		Classe depart = this.diagramme.getClasse(elt.getAttributeValue("depart"));
		Classe arrive = this.diagramme.getClasse(elt.getAttributeValue("arrive"));

		String multDepart = elt.getAttributeValue("multDepart");
		String multArrive = elt.getAttributeValue("multArrive");

		if ( elt.getAttribute("roleDepart") != null )
			roleDepart = elt.getAttributeValue("roleDepart");

		if ( elt.getAttribute("roleArrive") != null )
			roleArrive = elt.getAttributeValue("roleArrive");
		
		if ( elt.getAttribute("classeAssoc") != null )
			clsAssoc = this.diagramme.getClasse(elt.getAttributeValue("classeAssoc"));

		if ( depart == null || arrive == null )
			throw new JDOMException("Relation vers une classe inconnue : " + elt.getAttributeValue("depart") + " -> " + elt.getAttributeValue("arrive"));

		if ( elt.getAttribute("classeAssoc") != null && clsAssoc == null )
			throw new JDOMException("Classe d'association inconnue : " + elt.getAttributeValue("classeAssoc"));


		Relation relation = new Relation(type, depart, arrive, multDepart, multArrive);
		
		
		if ( !roleDepart.isEmpty() )
			relation.setRoleDepart(roleDepart);

		if ( !roleArrive.isEmpty() )
			relation.setRoleArrive(roleArrive);

		if ( clsAssoc != null )
			relation.ajouterClasseAssoc(clsAssoc);

		return relation;
	}

	/**
	 * Convertit un texte en stéréotype, sans tenir compte de la casse.
	 * 
	 * @param valeur valeur lu dans le fichier XML ( "interface", "enumeration", "class" )
	 * @return le stéréotype correspondant, ou {@code CLASS} si le texte n'est pas reconnu
	 */
	private EStereotype convertirStereotype(String valeur)
	{
		if (valeur == null)
    		return EStereotype.CLASS;
		
		switch (valeur.toLowerCase())
		{
			case "interface":
				return EStereotype.INTERFACE;
			case "enumeration":
				return EStereotype.ENUMERATION;
			case "class":
			default:
				return EStereotype.CLASS;
		}
	}

	/**
	 * Convertit un texte en visibilité, sans tenir compte de la casse.
	 * 
	 * @param valeur valeur lu dans le fichier XML ( "private", "protected", "package", "public" )
	 * @return la visibilité correspondante, ou {@code PUBLIC} si le texte n'est pas reconnu
	 */
	private EVisibilite convertirVisibilite(String valeur)
	{
		if (valeur == null)
    		return EVisibilite.PUBLIC;

		switch (valeur.toLowerCase())
		{
			case "private":
				return EVisibilite.PRIVATE;
			case "protected":
				return EVisibilite.PROTECTED;
			case "package":
				return EVisibilite.PACKAGE;
			default:
				return EVisibilite.PUBLIC;
		}
	}

	/**
	 * Convertit un texte en type de relation, sans tenir compte de la casse.
	 * 
	 * @param valeur valeur lu dans le fichier XML ( "association", "generalisation", "implementation" )
	 * @return le type de relation correspondant, ou {@code IMPLEMENTATION} si le texte n'est pas reconnu
	 */
	private ETypeRelation convertirTypeRelation(String valeur)
	{
		if (valeur == null)
			return ETypeRelation.IMPLEMENTATION;

		switch (valeur.toLowerCase())
		{
			case "association":
				return ETypeRelation.ASSOCIATION;
			case "generalisation":
				return ETypeRelation.GENERALISATION;
			default:
				return ETypeRelation.IMPLEMENTATION;
		}
	}

	/**
	 * Convertit une valeur en int si c'est possible
	 * 
	 * @param valeur valeur lu dans le fichier XML 
	 * @return la conversion du int en String si possible, sinon ca return {@code 0}
	 */
	private int convertirEntier(String valeur, int valeurDefaut)
	{
		if (valeur == null)
			return valeurDefaut;

		try
		{
			return Integer.parseInt(valeur);
		}
		catch (NumberFormatException e)
		{
			return valeurDefaut;
		}
	}

	/** @return le message de la dernière erreur de lecture, ou null */
	public String getErreur () { return this.erreur ;}
}