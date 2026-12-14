package code.metier;

import java.util.*;

/* SAE 3.01 - Développement d'une application
* 
* Methode
*
* Date     : 07/12/2026
* @author  : BASSAM YOUSSIF Youssif , FOREST Kyle , NACEF Malek , RICHARD Jenny
*/
public class Methode extends Membre
{
	/*----------------------------*/
	/*  Attributs de la classe    */
	/*----------------------------*/

	//Attributs de classe

	//Attributs d'instance
    private String          retour;
    private boolean         abstraite;

    private List<Parametre> lstParametres;


	/*----------------------------*/
	/*  Constructeur de la classe */
	/*----------------------------*/
    public Methode ( String retour , boolean abstraite, String nom , EVisibilite visibilite , boolean statique , boolean masquer )
    {
        super( nom, visibilite, statique, masquer );
        
        this.retour        = retour;
        this.abstraite     = abstraite;
        this.lstParametres = new ArrayList<Parametre>();
    }

	/*----------------------------*/
	/*  Accesseur                 */
	/*----------------------------*/

    public String  getRetour   ()  { return this.retour    ; }
    public boolean estAbstraite()  { return this.abstraite ; }

	public List<Parametre> getParametres ()
    {
        List<Parametre> lstTemp = new ArrayList<Parametre>();

        for ( Parametre p : this.lstParametres )
            lstTemp.add(p);

        return lstTemp;
    }


	/*----------------------------*/
	/*  Modificateur              */
	/*----------------------------*/

    public void setRetour    ( String retour     ) { this.retour    = retour    ; }
    public void setAbstraite ( boolean abstraite ) { this.abstraite = abstraite ; }

    public void setParam (List<Parametre> lstParam){this.lstParametres = lstParam;}

	/*----------------------------*/
	/*  Méthodes                  */
	/*----------------------------*/
    public void ajouterParametre ( Parametre p )
    {
        this.lstParametres.add(p);
    }


    public String toUml()
    {
        String sRet = "<methode " + String.format("%-30s", "nom=\""    + this.getNom   () + "\" ");

        if ( !this.getRetour().equals("void"))
            sRet += String.format("%-23s", "retour=\"" + this.getRetour() + "\" " );

        if ( this.getVisibilite() != EVisibilite.PUBLIC )
            sRet += String.format("%-21s", "visibilite=\"" + this.getVisibilite().getNom().toLowerCase() + "\" ");

        if ( this.abstraite )
            sRet += String.format("%-14s", "abstract=\"" + this.estAbstraite() + "\" ");
        
        if ( this.estStatique() )
            sRet += String.format("%-13s", "static=\"" + this.estStatique() + "\" ");

        if ( this.estMasquer() )
            sRet += String.format("%-13s", "masquer=\"" + this.estMasquer() +"\" ");

        if ( this.getParametres().isEmpty() ) 
        {
            sRet += " />\n";
        }
        else
        {
            for ( Parametre p : this.getParametres() )
            {
                sRet += ">\n\t<parametre " + String.format("%-23s", "type=\"" + p.getType() + "\" ") 
                                           + String.format("%-23s", "nom=\""  + p.getNom () + "\" ")
                                           + "/>\n\n"; 
            }

            sRet += "</methode>\n";
        }

        return sRet;
    }


    public String toString()
    {
        String sRet = "" ;

        switch (this.getVisibilite()) 
        {
            case PRIVATE   : sRet += " - "  ;
                break;
            case PUBLIC    : sRet += " + "  ;
                break;
            default        : sRet += " # "  ;
                break;
        }

        sRet += this.getNom() + " (";

        if ( this.getParametres().size() != 0 )
            sRet += " ";


        for ( int cpt = 0; cpt < this.getParametres().size(); cpt ++)
        {
            if ( cpt > 0 )
                sRet += ", ";

            sRet += this.getParametres().get(cpt).getNom () + " : " + this.getParametres().get(cpt).getType();
        }

        if ( ! this.retour.equals("void") )
            sRet += " ) : " +  this.retour;
        else
            sRet+= ")";
        
        return sRet;
    }
}