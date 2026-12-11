/* SAE 3.01 - Développement d'une application
* 
* Visibilite
*
* Date     : 07/12/2026
* @author  : BASSAM YOUSSIF Youssif , FOREST Kyle , NACEF Malek , RICHARD Jenny
*/
package code.metier;

public enum EVisibilite
{
	PUBLIC    ('+', "PUBLIC"),
	PRIVATE   ('-', "PRIVATE"),
	PACKAGE   ('~', "PACKAGE"),
	PROTECTED ('#', "PROTECTED");
	
	private char   symbole;
	private String nom;

	private EVisibilite ( char symbole, String nom )
	{
		if ( symbole != '+' && symbole != '-' && symbole != '#' && symbole != '~')
			throw new IllegalArgumentException();

		this.symbole = symbole;
		

		if ( !nom.equals("PUBLIC") && !nom.equals("PRIVATE") && !nom.equals("PROTECTED") && !nom.equals("PACKAGE"))
			throw new IllegalArgumentException();
		
		this.nom = nom;
	}

	public char   getSymbole() { return this.symbole ; }
	public String getNom    () { return this.nom     ; }
}