package code.metier;

import java.io.File;
import org.w3c.dom.Element;

/* SAE 3.01 - Développement d'une application
* 
* EcritureXml
*
* Date     : 07/12/2026
* @author  : BASSAM YOUSSIF Youssif , FOREST Kyle , NACEF Malek , RICHARD Jenny
*/

public class EcritureXml
{
	
	public Diagramme charger ( File fichier )
	{
		Diagramme diagramme;
		diagramme = new Diagramme("");

		//Ecriture du diagramme

		return diagramme;
	
	}

	/*----------------------------*/
	/*  Méthodes                  */
	/*----------------------------*/
	private boolean ecritureClasse( Element elt )
	{
		return true ;
	}

	private boolean ecritureRelation ( Element elt )
	{
		return true ;
	}
}