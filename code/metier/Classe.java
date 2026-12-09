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
    private int          x;
    private int          y;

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
	public Classe ( String nom , int x , int y )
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
	public int          getX()           { return this.x          ;}
	public int          getY()           { return this.y          ;}
	public EStereotype  getStereotype()  { return this.stereotype ;}
	public EVisibilite  getVisibilite()  { return this.visibilite ;}
	public List<Membre> getMembres()     { return this.lstMembres ;}

	public List<Attribut> getAttributs() { return this.lstAttribut ;}
	public List<Methode>  getMethodes()  { return this.lstMethode  ;}

	public int    getNbAtrributs() { return this.lstAttribut.size() ;}                         
	public int    getNbMethodes ()  { return this.lstMethode.size()  ;}


	public boolean estAbstraite()        { return this.abstraite ;}
	public boolean estMasquer()          { return this.masquer   ;}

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
	
	

	/*----------------------------*/
	/*  Méthodes                  */
	/*----------------------------*/
	

	public boolean estVueIncomplete()
    {
        return true ;
    }

	public void deplacer ( int x , int y )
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
        if ( methode != null ){ this.lstMethode.add ( methode ) ;}
    }


	public int getAncreX ( int largeur )
	{
		return this.x + ( largeur / 2 );
	}

	public int getAncreY ( int hauteur )
	{
		return this.y + ( hauteur / 2 );
	}
}
