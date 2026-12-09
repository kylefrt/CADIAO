/* SAE 3.01 - Développement d'une application
* 
* Membre
*
* Date     : 07/12/2026
* @author  : BASSAM YOUSSIF Youssif , FOREST Kyle , NACEF Malek , RICHARD Jenny
*/
package code.metier;

abstract class Membre
{
	/*----------------------------*/
	/*  Attributs de la classe    */
	/*----------------------------*/

	//Attributs de classe

	//Attributs d'instance
    private String      nom;
    private EVisibilite visibilite;
    private boolean     statique;
    private boolean     masquer;


	/*----------------------------*/
	/*  Constructeur de la classe */
	/*----------------------------*/
    public Membre ( String nom , EVisibilite visibilite , boolean statique , boolean masquer )
    {
        this.nom        = nom;
        this.visibilite = visibilite;
        this.statique   = statique;
        this.masquer    = masquer;
    }

	/*----------------------------*/
	/*  Accesseur                 */
	/*----------------------------*/
    public String      getNom       ()  { return this.nom        ;}
    public EVisibilite getVisibilite()  { return this.visibilite ;}
	
    public boolean     estStatique  ()  { return this.statique   ;}
    public boolean     estMasquer   ()  { return this.masquer    ;}

	/*----------------------------*/
	/*  Modificateur              */
	/*----------------------------*/
    public void setNom       ( String      nom        )  { this.nom        = nom        ;}
    public void setVisibilite( EVisibilite visibilite )  { this.visibilite = visibilite ;}
    public void setStatique  ( boolean     statique   )  { this.statique   = statique   ;}
    public void setMasquer   ( boolean     masquer    )  { this.masquer    = masquer    ;}

	/*----------------------------*/
	/*  Méthodes                  */
	/*----------------------------*/
    public abstract String toUml();
} 