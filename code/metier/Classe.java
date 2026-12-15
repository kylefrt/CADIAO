package code.metier;

import java.util.ArrayList;
import java.util.List;


/** SAE 3.01 - Développement d'une application
* 
*<p>
* Une classe faisant partie d'un diagramme
*
* Date     : 07/12/2026
* @author  : BASSAM YOUSSIF Youssif , FOREST Kyle , NACEF Malek , RICHARD Jenny
* @version 1.0
*/

public class Classe 
{
	/*- - - - - - - - - - - - - - */
	/*  Attributs de la classe    */
	/*- - - - - - - - - - - - - - */

	/** nom de la classe */
	private String       nom;

	/** position horizontale du coin en haut à gauche de la classe sur l'affichage du diagramme */
    private double         x;

	/** position verticale du coin en haut à gauche de la classe sur l'affichage du diagramme */
    private double         y;

	/** stéréotype de la classe ( Interface, énumération, Class) */
	private EStereotype   stereotype;

	/** visibilité de la classe ( public, private, protected ) */
    private EVisibilite   visibilite;

	/** Indique si la classe est abstraite ou non */
    private boolean      abstraite;

	/** Indique si la classe est masquer ou non sur l'affiche du diagramme UML */
    private boolean      masquer;

    /** Liste contenant tous les attributs de la classe */
	private List<Attribut> lstAttribut;

	/** Liste contenant toutes les methodes de la classe */
	private List<Methode>  lstMethode;


	/*- - - - - - - - - - - - - - -*/
	/*  Constructeur de la classe  */
	/*- - - - - - - - - - - - - - -*/

	/**
     * Construit une classe qui appartient à un diagramme.
     * Une classe est par défaut public, non abstraite, et affiché sur l'affichage diagramme .
     * 
     * @param nom       nom associé à la classe
     * @param x         Indique la position horizontale du coin en haut à gauche de la classe sur l'affichage du diagramme UML
     * @param y         Indique la position verticale du coin en haut à gauche de la classe sur l'affichage du diagramme UML
     */
	public Classe ( String nom , double x , double y )
    {
        this.nom        = nom ;
		this.x          = x ;
        this.y          = y ;

        this.stereotype = EStereotype.CLASS  ;
        this.visibilite = EVisibilite.PUBLIC ;

        this.abstraite  = false ;
        this.masquer    = false ;

		this.lstAttribut = new ArrayList<>() ; 
		this.lstMethode  = new ArrayList<>() ; 
    }

	/*- - - - - - - - - - - - - - */
	/*         Accesseur          */
	/*- - - - - - - - - - - - - - */

	/** @return le nom de la classe */
	public String       getNom()         { return this.nom         ; }

	/** @return la position horizontale du coin en haut à gauche de la classe sur l'affichage du diagramme UML */
	public double       getX()           { return this.x           ; }

	/** @return la position verticale du coin en haut à gauche de la classe sur l'affichage du diagramme UML */
	public double       getY()           { return this.y           ; }

	/** @return le stéréotype de la classe ( INTERFACE, CLASS, ENUMERATION ) */
	public EStereotype  getStereotype()  { return this.stereotype  ; }

	/** @return la visibilité de la classe ( PUBLIC, PRIVATE, PROTECTED) */
	public EVisibilite  getVisibilite()  { return this.visibilite  ; }

	/** @return la liste de tous les attributs de la classe */
	public List<Attribut> getAttributs() { return this.lstAttribut ; }

	/** @return la liste de toutes les méthodes de la classe */
	public List<Methode>  getMethodes()  { return this.lstMethode  ; }

	/** @return {@code true} si la classe est abstract */
	public boolean estAbstraite()        { return this.abstraite   ; }
	
	/** @return {@code true} si la classe est masqué dns l'affichage du diagramme UML */
	public boolean estMasquer()          { return this.masquer     ; }

	/** @return {@code true} si la classe est en vue incomplète (retourne toujours {@code true} pour le moment) */
	//public boolean estVueIncomplete()    { return true             ; }


	/*- - - - - - - - - - - - - - */
	/*        Modificateur        */
	/*- - - - - - - - - - - - - - */

	/** défini le nom de la classe avec celui mis en paramètre 
     * @param nom
    */
	public void setNom        ( String     nom         ) { this.nom        = nom        ;}

	/** défini la position horizontale de la classe avec celle mise en paramètre 
     * @param x
    */
	public void setX          ( int        x           ) { this.x          = x          ;}

	/** défini la position verticale de la classe avec celle mise en paramètre 
     * @param y
    */
	public void setY          ( int        y           ) { this.y          = y          ;}

	/** défini le stéréotype de la classe avec celui mis en paramètre 
     * @param stereotype
    */
	public void setStereotype ( EStereotype stereotype ) { this.stereotype = stereotype ;}

	/** défini la visibilité de la classe avec celle mise en paramètre 
     * @param visibilite
    */
	public void setVisibilite ( EVisibilite visibilite ) { this.visibilite = visibilite ;}

	/** défini si la classe est abstraite 
     * @param abstraite
    */
	public void setAbstraite  ( boolean    abstraite   ) { this.abstraite  = abstraite  ;}

	/** défini si la classe est masquée dans l'affichage du diagramme UML 
     * @param masquer
    */
	public void setMasquer    ( boolean    masquer     ) { this.masquer    = masquer    ;}

	/** remplace la liste des méthodes de la classe par celle mise en paramètre 
     * @param lstMethodes
    */
	public void setMethodes   (List<Methode> lstMethodes){ this.lstMethode = lstMethodes;} 

	/** remplace la liste des attributs de la classe par celle mise en paramètre 
     * @param lst
    */
	public void setLstAttributs ( List<Attribut> lst )   { this.lstAttribut = lst;	     }
	
	
	/*- - - - - - - - - - - - - - */
	/*          Méthodes          */
	/*- - - - - - - - - - - - - - */

	/**
	 * Déplace la classe à une nouvelle position sur l'affichage du diagramme UML.
	 * 
	 * @param x  nouvelle position horizontale du coin en haut à gauche de la classe
	 * @param y  nouvelle position verticale du coin en haut à gauche de la classe
	 */
	public void deplacer ( double x , double y )
    {
        this.x = x;
        this.y = y;
    }
	
	/**
	 * Ajoute un attribut à la classe.
	 * Si l'attribut est {@code null}, il n'est pas ajouté.
	 * 
	 * @param attribut  attribut à ajouter à la classe
	 */
	public void ajouterAttribut ( Attribut attribut )
    {
        if ( attribut != null )
			this.lstAttribut.add ( attribut ) ;
    }
	
	/**
	 * Ajoute une méthode à la classe.
	 * Si la méthode est {@code null}, elle n'est pas ajoutée.
	 * 
	 * @param methode  méthode à ajouter à la classe
	 */
	public void ajouterMethode ( Methode methode )
    {
        if ( methode != null )
			this.lstMethode.add ( methode );
    }
	
	/**
	 * Retire un attribut de la classe à partir de son indice.
	 * Si l'indice n'est pas valide, rien n'est retiré.
	 * 
	 * @param indice  indice de l'attribut à retirer dans la liste des attributs
	 */
	public void retirerAttribut ( int indice )
	{
		if ( indice >= 0 && indice < this.lstAttribut.size() )
			this.lstAttribut.remove ( indice );
	}

	/**
	 * Retire une méthode de la classe à partir de son indice.
	 * Si l'indice n'est pas valide, rien n'est retiré.
	 * 
	 * @param indice  indice de la méthode à retirer dans la liste des méthodes
	 */
	public void retirerMethode ( int indice )
	{
		if ( indice >= 0 && indice < this.lstMethode.size() )
			this.lstMethode.remove ( indice );
	}


	/**
     * Permet de transformer la classe en langage UML suivant la DTD de cadiao.
     * Les propriétés ayant leur valeur par défaut ne sont pas affichées
     * (stéréotype "class", visibilité "public", classe non abstraite, non masquée, position à 0).
     * Les attributs sont écrits en premier, suivis des méthodes.
     * 
     * @return la balise UML de la classe, avec ses attributs et ses méthodes, en correspondance avec la DTD cadiao
     */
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

	/**
     * Retourne la représentation textuelle de la classe.
     * Si la classe est une interface ou une énumération, le stéréotype
     * est ajouté sur une seconde ligne.
     * 
     * @return chaine de la forme [nom] <<stéréotype>>
     */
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