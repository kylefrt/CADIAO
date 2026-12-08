package code.metier;

import java.io.File;
import org.w3c.dom.Element;

/* SAE 3.01 - Développement d'une application
* 
* LectureXml
*
* Date     : 07/12/2026
* @author  : BASSAM YOUSSIF Youssif , FOREST Kyle , NACEF Malek , RICHARD Jenny
*/

public class LectureXml
{
	
	public Diagramme charger ( File fichier )
	{
		Diagramme diagramme;
		diagramme = new Diagramme("");

		//lecture du diagramme

		return diagramme;
	}

	/*----------------------------*/
	/*  Méthodes                  */
	/*----------------------------*/
	private Classe lireClasse( Element elt )
	{
		return null ;
	}

	private Relation lireRelation ( Element elt )
	{
		return null ;
	}
}
