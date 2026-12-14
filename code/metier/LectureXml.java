package code.metier;

import java.io.File;
import java.util.*;

import org.jdom2.*;
import org.jdom2.input.SAXBuilder;

/* SAE 3.01 - Développement d'une application
* 
* LectureXml
*
* Date     : 07/12/2026
* @author  : BASSAM YOUSSIF Youssif , FOREST Kyle , NACEF Malek , RICHARD Jenny
*/



public class LectureXml
{
	private Diagramme diagramme;

	public Diagramme charger ( File fichier )
	{
	
		try
		{
			SAXBuilder builder = new SAXBuilder();
			Document document = builder.build(fichier);

			Element eltDiagramme = document.getRootElement();
			String nomDiagramme = eltDiagramme.getAttributeValue("nom");
			this.diagramme = new Diagramme(nomDiagramme);

			List<Element> lstClasses = eltDiagramme.getChildren("classe");
			for (Element elt : lstClasses)
			{
				Classe classe = lireClasse(elt);
				if (classe != null)
				{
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

			return diagramme;
		}
		catch (Exception e)
		{
			return null;
		}
	}

	/*----------------------------*/
	/*  Méthodes                  */
	/*----------------------------*/
	private Classe lireClasse( Element elt )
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
			posX = Integer.parseInt(elt.getAttributeValue("positionX"));

		if ( elt.getAttribute("positionY") != null )
			posY = Integer.parseInt(elt.getAttributeValue("positionY"));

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

		// À adapter selon votre classe Attribut
		Attribut a = new Attribut( type, estConstante, nom, visibilite, estStatic, estMasquer );
		
		if ( !multiplicite.isEmpty() )
			a.setMultiplicite(multiplicite);

		return a;
	}


	private Methode lireMethode( Element elt)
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

		// À adapter selon votre classe Methode
		Methode methode = new Methode( retour, estAbstraite, nom, visibilite, estStatic, estMasquer);
		
		for (Element eltParam : elt.getChildren("parametre"))
		{
			String typeParam = eltParam.getAttributeValue("type");
			String nomParam  = eltParam.getAttributeValue("nom");
			
			methode.ajouterParametre(new Parametre(typeParam, nomParam));
		}

		return methode;
	}

	private Relation lireRelation( Element elt )
	{
		String roleDepart  = "";
		String roleArrive  = "";
		String classeAssoc = "";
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

		Relation relation = new Relation(type, depart, arrive, multDepart, multArrive);
		
		
		if ( !roleDepart.isEmpty() )
			relation.setRoleDepart(roleDepart);

		if ( !roleArrive.isEmpty() )
			relation.setRoleArrive(roleArrive);

		if ( clsAssoc != null )
			relation.ajouterClasseAssoc(clsAssoc);

		return relation;
	}

	private EStereotype convertirStereotype(String valeur)
	{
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

	private EVisibilite convertirVisibilite(String valeur)
	{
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

	private ETypeRelation convertirTypeRelation(String valeur)
	{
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
}