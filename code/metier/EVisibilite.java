package code.metier;

/** SAE 3.01 - Développement d'une application
* 
* <p>
* Visibilité d'une classe ou d'un membre d'une classe ( public, private, package, protected )
*
* Date     : 07/12/2026
* @author  : BASSAM YOUSSIF Youssif , FOREST Kyle , NACEF Malek , RICHARD Jenny
* @version 1.0
*/

public enum EVisibilite
{
	/** Visibilité publique, représentée par le symbole '+' */
	PUBLIC    ('+', "PUBLIC"),

	/** Visibilité privée, représentée par le symbole '-' */
	PRIVATE   ('-', "PRIVATE"),

	/** Visibilité de paquetage, représentée par le symbole '~' */
	PACKAGE   ('~', "PACKAGE"),

	/** Visibilité protégée, représentée par le symbole '#' */
	PROTECTED ('#', "PROTECTED");
	


	/** symbole UML associé à la visibilité ( +, -, ~, # ) */
	private char   symbole;

	/** nom de la visibilité */
	private String nom;

	/**
	 * Construit une visibilité à partir de son symbole et de son nom
	 * 
	 * @param symbole  symbole UML associé à la visibilité
	 * @param nom      nom associé à la visibilité
	 */
	private EVisibilite ( char symbole, String nom )
	{
		this.symbole = symbole;		
		this.nom     = nom    ;
	}


	/*----------------------------*/
	/*         Accesseur          */
	/*----------------------------*/

	/** @return le symbole UML de la visibilité ( +, -, ~, # ) */
	public char   getSymbole() { return this.symbole ; }

	/** @return le nom de la visibilité ( PUBLIC, PRIVATE, PACKAGE, PROTECTED ) */
	public String getNom    () { return this.nom     ; }

	/**
     * Convertie la valeur en paramêtre en un type EVisibilite
	 * 
	 * @param valeur nom du string à convertir
	 * @return un type EVisilitipe en fonction du String mis en paramêtre
	 */
	public static EVisibilite convertirVisibilite(String valeur)
	{
		if ( valeur == null ) return EVisibilite.PUBLIC;
		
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
}