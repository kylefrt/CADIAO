/* SAE 3.01 - Développement d'une application
* 
* Stereotype
*
* Date     : 07/12/2026
* @author  : BASSAM YOUSSIF Youssif , FOREST Kyle , NACEF Malek , RICHARD Jenny
*/
package code.metier;

public enum EStereotype
{
	CLASS       ("CLASS"      ),
	INTERFACE   ("INTERFACE"  ),
	ENUMERATION ("ENUMERATION");

	private String nom;

	private EStereotype (String nom )
	{
		if ( !nom.equals("CLASS") && !nom.equals("INTERFACE") && !nom.equals("ENUMERATION"))
			throw new IllegalArgumentException();
		
		this.nom = nom;
	}
	public String getNom    () { return this.nom     ; }
}