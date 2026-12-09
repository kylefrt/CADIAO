package code.metier;

/* SAE 3.01 - Développement d'une application
* 
* Parametre
*
* Date     : 07/12/2026
* @author  : BASSAM YOUSSIF Youssif , FOREST Kyle , NACEF Malek , RICHARD Jenny
*/

public class Parametre
{
	/*----------------------------*/
	/*  Attributs de la classe    */
	/*----------------------------*/

	//Attributs d'instance
	private String nom;
	private String type;

	
	/*----------------------------*/
	/*  Constructeur de la classe */
	/*----------------------------*/
	public Parametre ( String type , String nom )
	{
		this.type = type; 
		this.nom  = nom ;
	}


	/*----------------------------*/
	/*  Accesseur                 */
	/*----------------------------*/

    public String getType()  { return this.type ; }
    public String getNom ()  { return this.nom  ; }

	/*----------------------------*/
	/*  Modificateur              */
	/*----------------------------*/

	/*----------------------------*/
	/*  Méthodes                  */
	/*----------------------------*/
}