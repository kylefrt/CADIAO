package code.metier;

/** SAE 3.01 - Développement d'une application
* 
* <p>
* Type d'une relation entre deux classes d'un diagramme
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

	/** Relation d'implémentation d'une interface avec une classe */
	IMPLEMENTATION("IMPLEMENTATION");


	/*----------------------------*/
	/*        Constructeur        */
	/*----------------------------*/

	/** nom du type de relation */
	private String nom;

	/**
	 * Construit un type de relation à partir de son nom
	 * 
	 * @param nom  nom associé au type de relation
	 */
	private ETypeRelation (String nom )
	{
		this.nom = nom;
	}


	/*----------------------------*/
	/*         Accesseur          */
	/*----------------------------*/

	/** @return le nom du type de relation ( ASSOCIATION, GENERALISATION, IMPLEMENTATION ) */
	public String getNom    () { return this.nom     ; }

	/** @return {@code true} si le lien est un héritage ou une implémentation */
	public boolean estHierarchique () { return this != ETypeRelation.ASSOCIATION ; }

	/** @return {@code true} si le lien est une implementation */
	public boolean estPointille () { return this == ETypeRelation.IMPLEMENTATION ; }
	
	/** @return {@code true} si le lien possède des multiplicités */
	public boolean aDesMultiplicites() { return this == ETypeRelation.ASSOCIATION ; }
}