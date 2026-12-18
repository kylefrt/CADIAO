package code.metier;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;


/** SAE 3.01 - Développement d'une application
* 
* Écrit un diagramme dans un fichier XML conforme à cadiao.dtd,
* et place la DTD à côté du fichier pour qu'il puisse être relu.
*
* Date     : 07/12/2026
* @author  : BASSAM YOUSSIF Youssif , FOREST Kyle , NACEF Malek , RICHARD Jenny
* @version 1.0
*/

public class EcritureXml
{
	/** 
	 * 
	 * @param diagramme diagramme qui va etre écrit danns le fichier au format xml
	 * @param fichier fichier qui va comporter le diagramme au format xml
	 * @param dtd fichier cadiao.dtd à copier si le dossier de destination n'en a pas
	 * 
	 * @return null si tout va bien, sinon le message d'erreur à afficher 
	 */
	public String enregistrer ( Diagramme diagramme, File fichier, File dtd )
	{
		if ( diagramme == null || fichier == null )
			return "Aucun diagramme à enregistrer";

		if ( diagramme.getNbClasses() == 0 )
			return "Le diagramme doit contenir au moins une classe";

		try
		{
			Files.writeString( fichier.toPath() , diagramme.toUml() , StandardCharsets.UTF_8 );

			File dtdDestination = new File( fichier.getAbsoluteFile().getParentFile() , "cadiao.dtd");

			if ( !dtdDestination.exists() && dtd != null && dtd.exists() )
				Files.copy(dtd.toPath(), dtdDestination.toPath());


			return null;
		}
		catch ( IOException e )
		{ 
			return "Erreur lors de l'enregistrement : " + e.getMessage() ;
		}
	}
}