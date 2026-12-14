/* SAE 3.01 - Développement d'une application
* 
* Attribut
*
* Date     : 07/12/2026
* @author  : BASSAM YOUSSIF Youssif , FOREST Kyle , NACEF Malek , RICHARD Jenny
*/

package code.metier;

public class Attribut extends Membre
{
	/*----------------------------*/
	/*  Attributs de la classe    */
	/*----------------------------*/

	//Attributs de classe

	//Attributs d'instance
    private String  type;
    private String  multAttribut;
    private boolean constante;


	/*----------------------------*/
	/*  Constructeur de la classe */
	/*----------------------------*/
    public Attribut ( String type , boolean constante, String nom , EVisibilite visibilite , boolean statique , boolean masquer)
    {
        super( nom, visibilite, statique, masquer );

        this.type         = type;
        this.multAttribut = null;
		this.constante    = constante;
    }


	/*----------------------------*/
	/*  Accesseur                 */
	/*----------------------------*/

    public String  getType        ()  { return this.type         ; }
    public String  getMultAttribut()  { return this.multAttribut ; }
    public boolean estConstante   ()  { return this.constante    ; }

	/*----------------------------*/
	/*  Modificateur              */
	/*----------------------------*/
    
    public void setMultiplicite ( String  multiplicite ) { this.multAttribut = multiplicite ; }
    public void setType         ( String  type         ) { this.type         = type         ; }
    public void setConstante    ( boolean constante    ) { this.constante    = constante    ; }

	/*----------------------------*/
	/*  Méthodes                  */
	/*----------------------------*/

    public String toUml()
    {
        String sRet = "<attribut ";

        if ( this.estConstante() )
            sRet += String.format("%-25s", "nom=\"" + this.getNom().toUpperCase() + "\" ");
        else
            sRet += String.format("%-25s", "nom=\"" + this.getNom() + "\" ");

        if ( !this.getType().equals("void"))
            sRet += String.format("%-23s", "type=\"" + this.getType() + "\" ");

        if ( this.getMultAttribut() != null )
            sRet += String.format("%-17s", "multiplicite=\"" + this.getMultAttribut() + "\" ");
        
        if ( this.getVisibilite() != EVisibilite.PRIVATE )
            sRet += String.format("%-22s", "visibilite=\"" + this.getVisibilite().getNom().toLowerCase() + "\" " );

        if ( this.estStatique() )
            sRet += String.format("%-15s", "static=\"" + this.estStatique() + "\" ");

        if ( this.estConstante() )
            sRet += String.format("%-18s", "constante=\"" + this.estConstante() + "\" " );

        if ( this.estMasquer() )
            sRet += String.format("%-18s", "masquer=\"" + this.estMasquer() + "\" " );

        return sRet += " />\n";
    }

    public String toString()
    {
        String sRet="";

        switch (this.getVisibilite()) 
        {
            case PRIVATE : sRet += " - "  ;
                break;
            case PROTECTED : sRet += " # ";
                break;
            case PUBLIC : sRet += " + "  ;
                break;
            default : sRet += " ~ ";
        }
        
        sRet += this.getNom () + " : " + this.getType() ;  

        if(this.estConstante()) 
            sRet += " {gelé} ";
        if(this.estStatique())
        {
            StringBuilder sb = new StringBuilder();
            for (char c : sRet.toCharArray())  
            {
                sb.append(c).append('\u0332'); //permet de souligner chaque caractère 
            }
            return sb.toString();
        }

        if(this.multAttribut != null)
            sRet += " [" + this.multAttribut + "] ";
        

        return sRet;
    }
}