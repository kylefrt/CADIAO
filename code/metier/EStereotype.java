package code.metier;

/** SAE 3.01 - Développement d'une application
* 
* <p>
* Stéréotype d'une classe d'un diagramme ( class, interface, énumération )
*
* Date     : 07/12/2026
* @author  : BASSAM YOUSSIF Youssif , FOREST Kyle , NACEF Malek , RICHARD Jenny
* @version 1.0
*/

public enum EStereotype
{

	/** Stéréotype d'une classe classique */
	CLASS       ("CLASS"      ),

	/** Stéréotype d'une interface */
	INTERFACE   ("INTERFACE"  ),

	/** Stéréotype d'une énumération */
	ENUMERATION ("ENUMERATION");


	/*- - - - - - - - - - - - - - */
	/*  Attributs de la classe    */
	/*- - - - - - - - - - - - - - */

	/** nom du stéréotype */
	private String nom;

	/**
	 * Construit un stéréotype à partir de son nom.
	 * Le nom doit être "CLASS", "INTERFACE" ou "ENUMERATION".
	 * 
	 * @param nom  nom associé au stéréotype
	 * @throws IllegalArgumentException si le nom ne correspond à aucun stéréotype autorisé
	 */
	private EStereotype (String nom )
	{
		if ( !nom.equals("CLASS") && !nom.equals("INTERFACE") && !nom.equals("ENUMERATION"))
			throw new IllegalArgumentException();
		
		this.nom = nom;
	}


	/*- - - - - - - - - - - - - - */
	/*         Accesseur          */
	/*- - - - - - - - - - - - - - */

	/** @return le nom du stéréotype ( CLASS, INTERFACE, ENUMERATION ) */
	public String getNom    () { return this.nom     ; }
}