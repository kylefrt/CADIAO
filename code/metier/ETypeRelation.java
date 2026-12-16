package code.metier;

/** SAE 3.01 - Développement d'une application
* 
* <p>
* Type d'une relation entre deux classes d'un diagramme ( association, généralisation, implémentation )
*
* Date     : 07/12/2026
* @author  : BASSAM YOUSSIF Youssif , FOREST Kyle , NACEF Malek , RICHARD Jenny
* @version 1.0
*/

public enum ETypeRelation
{
	/** Relation d'association entre deux classes */
	ASSOCIATION   ("ASSOCIATION"   ),

	/** Relation de généralisation ( héritage ) entre deux classes */
	GENERALISATION("GENERALISATION"),

	/** Relation d'implémentation d'une interface par une classe */
	IMPLEMENTATION("IMPLEMENTATION");


	/** nom du type de relation */
	private String nom;

	/**
	 * Construit un type de relation à partir de son nom.
	 * Le nom doit être "ASSOCIATION", "GENERALISATION" ou "IMPLEMENTATION".
	 * 
	 * @param nom  nom associé au type de relation
	 */
	private ETypeRelation (String nom )
	{
		this.nom = nom;
	}


	/*- - - - - - - - - - - - - - */
	/*         Accesseur          */
	/*- - - - - - - - - - - - - - */

	/** @return le nom du type de relation ( ASSOCIATION, GENERALISATION, IMPLEMENTATION ) */
	public String getNom    () { return this.nom     ; }

	/** @return true si le lien place un parent au-dessus d'un enfant ( triangle ) */
	public boolean estHierarchique () { return this != ETypeRelation.ASSOCIATION ; }

	/** @return true si le lien se dessine en pointillés */
	public boolean estPointille () { return this == ETypeRelation.IMPLEMENTATION ; }
	
	/** @return true si le lien porte des multiplicités, des rôles et une classe d'association */
	public boolean aDesMultiplicites() { return this == ETypeRelation.ASSOCIATION ; }
}