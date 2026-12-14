/* SAE 3.01 - Développement d'une application
* 
* Diagramme
*
* Date     : 07/12/2026
* @author  : BASSAM YOUSSIF Youssif , FOREST Kyle , NACEF Malek , RICHARD Jenny
*/
package code.metier;

import java.util.*;

public class Diagramme 
{
	/*----------------------------*/
	/*  Attributs de la classe    */
	/*----------------------------*/

	//Attributs de classe

	//Attributs d'instance
	private String         nom ;
	private List<Classe>   lstClasses;
	private List<Relation> lstRelations;


	/*----------------------------*/
	/*  Constructeur de la classe */
	/*----------------------------*/
	public Diagramme ( String nom )
	{
		this.nom          = nom ;
		this.lstClasses   = new ArrayList<Classe>();
		this.lstRelations = new ArrayList<Relation>();
	}


	/*----------------------------*/
	/*  Accesseur                 */
	/*----------------------------*/
	public String getNom    ()            { return this.nom        ;}
	
	public Classe getClasse ( String nom )
	{ 
		for ( Classe c : this.lstClasses )
			if ( c.getNom().equals(nom) ) { return c ; }

		return null ;
	}

	public List<Classe> getAllClasse(){return this.lstClasses       ;}
	public int getNbClasses         (){return this.lstClasses.size();}

	public List<Relation> getAllRelations(){return this.lstRelations;}



	/*----------------------------*/
	/*  Modificateur              */
	/*----------------------------*/

	public void setNom ( String nom )  { this.nom = nom ; }	
	/*----------------------------*/
	/*  Méthodes                  */
	/*----------------------------*/

	public boolean ajouterClasse ( Classe c )
	{
		if ( c != null && !this.lstClasses.contains(c) )
		{
			this.lstClasses.add(c);
			return true ;
		}
		
		return false ;
	}

	public boolean supprimerClasse ( Classe c )
	{
		if ( c != null && this.lstClasses.contains(c))
		{
			this.lstClasses.remove(c);
			return true ;
		}
		
		return false ;
	}

	public boolean ajouterRelation ( Relation r )
	{
		if ( r != null && !this.lstRelations.contains(r) )
		{
			this.lstRelations.add(r);
			return true ;
		}
		
		return false ;
	}

	public boolean retirerRelation ( Relation r )
	{
		if ( r != null && this.lstRelations.contains(r))
		{
			this.lstRelations.remove(r);
			return true ;
		}
		
		return false ;
	}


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
