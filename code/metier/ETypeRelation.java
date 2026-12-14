/* SAE 3.01 - Développement d'une application
* 
* TypeRelation
*
* Date     : 07/12/2026
* @author  : BASSAM YOUSSIF Youssif , FOREST Kyle , NACEF Malek , RICHARD Jenny
*/
package code.metier;

public enum ETypeRelation
{
	ASSOCIATION   ("ASSOCIATION"   ),
	GENERALISATION("GENERALISATION"),
	IMPLEMENTATION("IMPLEMENTATION");

	private String nom;

	private ETypeRelation (String nom )
	{
		if ( !nom.equals("ASSOCIATION") && !nom.equals("GENERALISATION") && !nom.equals("IMPLEMENTATION"))
			throw new IllegalArgumentException();
		
		this.nom = nom;
	}
	public String getNom    () { return this.nom     ; }
}