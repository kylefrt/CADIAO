package code.metier;

/** SAE 3.01 - Développement d'une application
* 
* Membre d'une classe
* Regroupe les points communs entre un attribut et une méthode
*
* Date     : 07/12/2026
* @author  : BASSAM YOUSSIF Youssif , FOREST Kyle , NACEF Malek , RICHARD Jenny
* @version 1.0
*/

abstract class Membre
{
	/*----------------------------*/
	/*  Attributs de la classe    */
	/*----------------------------*/

	/** nom du membre */
    private String      nom;

	/** visibilité du membre ( public, private, protected, package ) */
    private EVisibilite visibilite;

	/** Indique si le membre est statique ou non */
    private boolean     statique;

	/** Indique si le membre est visible ou non dans l'affichage */
    private boolean     masquer;


	/*----------------------------*/
	/*        Constructeur        */
    /*----------------------------*/

    /**
     * Construit la partie commune des attributs et des méthodes
     * 
     * @param nom         Nom que porte la méthode ou l'attribut
     * @param visibilite  Visibilité associée à la méthode ou à l'attribut ( public, private, protected, package )
     * @param statique    Indique si la méthode ou à l'attribut est statique
     * @param masquer     Indique si à la méthode ou à l'attribut est visible ou non dans l'affichage
     */
    public Membre ( String nom , EVisibilite visibilite , boolean statique , boolean masquer )
    {
        this.nom        = nom;
        this.visibilite = visibilite;
        this.statique   = statique;
        this.masquer    = masquer;
    }

	/*----------------------------*/
	/*         Accesseur          */
	/*----------------------------*/

    /** @return le nom de la méthode ou de l'attribut */
    public String      getNom       ()  { return this.nom        ;}

    /** @return la visibilité de la méthode ou de l'attribut ( PUBLIC, PRIVATE, PACKAGE, PROTECTED ) */
    public EVisibilite getVisibilite()  { return this.visibilite ;}
	
    /** @return {@code true} si la méthode ou l'attribut est statique */
    public boolean     estStatique  ()  { return this.statique   ;}

    /** @return {@code true} si la méthode ou l'attribut est masqué dans l'affichage */
    public boolean     estMasquer   ()  { return this.masquer    ;}

	/*----------------------------*/
	/*        Modificateur        */
	/*----------------------------*/

    /** défini le nom de la méthode ou de l'attribut avec celui mis en paramètre 
     * @param nom
    */
    public void setNom       ( String      nom        )  { this.nom        = nom        ;}

    /** défini la visibilité de la méthode ou de l'attribut avec celle mise en paramètre 
     * @param visibilite
    */
    public void setVisibilite( EVisibilite visibilite )  { this.visibilite = visibilite ;}

    /** défini si la méthode ou l'attribut est statique 
     * @param statique
    */
    public void setStatique  ( boolean     statique   )  { this.statique   = statique   ;}

    /** défini si la méthode ou l'attribut est masqué dans l'affichage 
     * @param masquer
    */
    public void setMasquer   ( boolean     masquer    )  { this.masquer    = masquer    ;}

	/*----------------------------*/
	/*          Méthodes          */
	/*----------------------------*/

    /**
     * Méthode abstract permettant de transformer la méthode ou l'attribut en langage UML suivant la DTD de cadiao
     * Cette méthode est implémentée par les classes filles attribut et méthode
     * 
     * @return la balise UML du membre en correspondance avec la DTD cadiao
     */
    public abstract String toUml();
}