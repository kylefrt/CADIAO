package code.metier;

/** SAE 3.01 - Développement d'une application
* 
* <p>
* Paramètre d'une méthode d'une classe
*
* Date     : 07/12/2026
* @author  : BASSAM YOUSSIF Youssif , FOREST Kyle , NACEF Malek , RICHARD Jenny
* @version 1.0
*/

public class Parametre
{
	/*- - - - - - - - - - - - - - */
	/*  Attributs de la classe    */
	/*- - - - - - - - - - - - - - */

	/** nom du paramètre */
	private String nom;

	/** Type du paramètre ( int, String, etc. ) */
	private String type;

	
	/*- - - - - - - - - - - - - - -*/
	/*  Constructeur de la classe  */
	/*- - - - - - - - - - - - - - -*/

	/**
	 * Construit le paramètre d'une méthode.
	 * 
	 * @param type  Type associé au paramètre ( int, String, etc. )
	 * @param nom   Nom que porte le paramètre
	 */
	public Parametre ( String type , String nom )
	{
		this.type = type; 
		this.nom  = nom ;
	}


	/*- - - - - - - - - - - - - - */
	/*         Accesseur          */
	/*- - - - - - - - - - - - - - */

    /** @return le type du paramètre */
    public String getType()  { return this.type ; }

    /** @return le nom du paramètre */
    public String getNom ()  { return this.nom  ; }
}