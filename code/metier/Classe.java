package code.metier;

import java.util.ArrayList;
import java.util.List;


/* SAE 3.01 - Développement d'une application
* 
* Classe
*
* Date     : 07/12/2026
* @author  : BASSAM YOUSSIF Youssif , FOREST Kyle , NACEF Malek , RICHARD Jenny
*/

public class Classe 
{
	/*----------------------------*/
	/*  Attributs de la classe    */
	/*----------------------------*/

	//Attributs de classe

	//Attributs d'instance
	private String       nom;
    private double         x;
    private double         y;

	private EStereotype   stereotype;
    private EVisibilite   visibilite;

    private boolean      abstraite;
    private boolean      masquer;

    private List<Membre>   lstMembres;
	private List<Attribut> lstAttribut;
	private List<Methode>  lstMethode;


	/*----------------------------*/
	/*  Constructeur de la classe */
	/*----------------------------*/
	public Classe ( String nom , double x , double y )
    {
        this.nom        = nom ;
		this.x          = x ;
        this.y          = y ;

        this.stereotype = EStereotype.CLASS  ;
        this.visibilite = EVisibilite.PUBLIC ;

        this.abstraite  = false ;
        this.masquer    = false ;

        this.lstMembres  = new ArrayList<>() ;
		this.lstAttribut = new ArrayList<>() ; 
		this.lstMethode  = new ArrayList<>() ; 
    }

	/*----------------------------*/
	/*  Accesseur                 */
	/*----------------------------*/
	public String       getNom()         { return this.nom        ;}
	public double       getX()           { return this.x          ;}
	public double       getY()           { return this.y          ;}
	public EStereotype  getStereotype()  { return this.stereotype ;}
	public EVisibilite  getVisibilite()  { return this.visibilite ;}
	public List<Membre> getMembres()     { return this.lstMembres ;}

	public List<Attribut> getAttributs() { return this.lstAttribut ;}
	public List<Methode>  getMethodes()  { return this.lstMethode  ;}

	public int    getNbAtrributs() { return this.lstAttribut.size() ;}                         
	public int    getNbMethodes ()  { return this.lstMethode.size()  ;}


	public boolean estAbstraite()        { return this.abstraite ;}
	public boolean estMasquer()          { return this.masquer   ;}
	public boolean estVueIncomplete()    { return true           ;}

	/*----------------------------*/
	/*  Modificateur              */
	/*----------------------------*/
	public void setNom        ( String     nom         ) { this.nom        = nom        ;}
	public void setX          ( int        x           ) { this.x          = x          ;}
	public void setY          ( int        y           ) { this.y          = y          ;}
	public void setStereotype ( EStereotype stereotype ) { this.stereotype = stereotype ;}
	public void setVisibilite ( EVisibilite visibilite ) { this.visibilite = visibilite ;}
	public void setAbstraite  ( boolean    abstraite   ) { this.abstraite  = abstraite  ;}
	public void setMasquer    ( boolean    masquer     ) { this.masquer    = masquer    ;}
	public void setMethodes   (List<Methode> lstMethodes){ this.lstMethode = lstMethodes;} 
	public void setLstAttributs ( List<Attribut> lst )   { this.lstAttribut = lst;	     }
	
	

	/*----------------------------*/
	/*  Méthodes                  */
	/*----------------------------*/

	public void deplacer ( double x , double y )
    {
        this.x = x;
        this.y = y;
    }

	public void ajouterMembre ( Membre membre )
    {
        if ( membre != null ){ this.lstMembres.add ( membre ) ;}
    }
	
	public void ajouterAttribut ( Attribut attribut )
    {
        if ( attribut != null ){ this.lstAttribut.add ( attribut ) ;}
    }
	
	public void ajouterMethode ( Methode methode )
    {
        if ( methode != null )
			this.lstMethode.add ( methode );
    }
	public void retirerAttribut ( int indice )
	{
		if ( indice >= 0 && indice < this.lstAttribut.size() )
			this.lstAttribut.remove ( indice );
	}

	public void retirerMethode ( int indice )
	{
		if ( indice >= 0 && indice < this.lstMethode.size() )
			this.lstMethode.remove ( indice );
	}


	public String toUml()
	{
		String sRet = "<classe ";

		sRet += String.format("%-30s", "nom=\"" + this.nom + "\" ");

		if ( !this.stereotype.getNom().toLowerCase().equals("class"))
			sRet += String.format("%-25s", "stereotype=\"" + this.stereotype.getNom().toLowerCase() + "\" ");
		
		if ( !this.visibilite.getNom().toLowerCase().equals("public"))
			sRet += String.format("%-23s", "visibilite=\"" + this.visibilite.getNom().toLowerCase() + "\" ");
		
		if ( this.estAbstraite())
			sRet += String.format("%-17s", "abstract=\""   + this.estAbstraite() + "\" ");
		
		if ( this.getX() != 0)
			sRet += String.format("%-16s", "positionX=\""  + (int) Math.round(this.x) + "\" ");
		
		if ( this.getY() != 0)
			sRet += String.format("%-16s", "positionY=\""  + (int) Math.round(this.y) + "\" ");
		
		if ( this.estMasquer())
			sRet += String.format("%-16s", "masquer=\""    + this.estMasquer() + "\" ");

		sRet += ">\n\n";

		for ( int cpt = 0; cpt < this.lstAttribut.size(); cpt ++)
			sRet += this.lstAttribut.get(cpt).toUml();

		sRet += "\n";

		for ( int cpt = 0; cpt < this.lstMethode.size(); cpt ++)
			sRet += this.lstMethode.get(cpt).toUml();

		sRet += "\n</classe>\n\n\n\n";

		return sRet;
	}

	public String toString()
	{

		String sRet = this.nom;

		switch (this.getStereotype())
		{
			case INTERFACE   : sRet += "\n<<Interface>>"  ; break;
			case ENUMERATION : sRet += "\n<<Enumération>>"; break;
			default :                                     break;
		}

		return sRet;
	}

}
