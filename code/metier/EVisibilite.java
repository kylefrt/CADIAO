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
	PUBLIC    ('+'),
	PRIVATE   ('-'),
	PACKAGE   ('~'),
	PROTECTED ('#');
	

	private char symbole;

	private EVisibilite ( char symbole )
	{
		if ( symbole != '+' && symbole != '-' && symbole != '#' && symbole != '~')
			throw new IllegalArgumentException();

		this.symbole = symbole;
	}

	public char getSymbole() { return this.symbole ; }
}