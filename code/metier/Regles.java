package code.metier;

/** SAE 3.01 - Développement d'une application
* 
* Diagramme UML contenant des classes et des relations entre ces classes
*
* Date     : 07/12/2026
* @author  : BASSAM YOUSSIF Youssif , FOREST Kyle , NACEF Malek , RICHARD Jenny
* @version 1.0
*/
public final class Regles
{
	private Regles() {}

	/** @return true si le texte est un valide ( lettre, '_', chiffres ) */
	public static boolean estIdentifiant ( String texte )
	{
		if ( texte == null || texte.isEmpty() || !Character.isJavaIdentifierStart(texte.charAt(0)) )
			return false;

		for ( int cpt = 1; cpt < texte.length(); cpt++ )
			if ( !Character.isJavaIdentifierPart(texte.charAt(cpt)) )
				return false;
		
		return true;
	}
    
	/** @return {@code true} si la multiplicité est valide*/
	public static boolean estMultipliciteValide ( String mult )
	{
		int    pos;
		String min;
		String max;

		if ( mult == null ) 
			 return false;

		if ( mult.equals("*") )  
			return true;
		
		pos = mult.indexOf("..");

		if ( pos == -1 ) 
			return Regles.estEntier(mult) && Integer.parseInt(mult) > 0;
		
		min = mult.substring(0, pos );
		max = mult.substring(pos + 2);

		if ( !Regles.estEntier(min) ) 
			return false;
		
		if ( max.equals("*") ) 
			return true;

		if ( !Regles.estEntier(max) ) 
			return false;

		return Integer.parseInt(max) > 0 && Integer.parseInt(min) <= Integer.parseInt(max);
	}

	/** @return {@code true} si le texte n'a que des chiffres */
	private static boolean estEntier ( String texte )
	{
        if ( texte.isEmpty() || texte.length() > 9 ) 
			 return false;
        
        for ( int cpt = 0; cpt < texte.length(); cpt++ )
		{
			if ( texte.charAt(cpt) < '0' || texte.charAt(cpt) >'9' ) return false;
		}
       
        return true;
	}
}