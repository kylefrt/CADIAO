package code.metier;

import java.util.*;

/** SAE 3.01 - Développement d'une application
* 
* <p>
* Méthode d'une classe faisant partie d'un diagramme
*
* Date     : 07/12/2026
* @author  : BASSAM YOUSSIF Youssif , FOREST Kyle , NACEF Malek , RICHARD Jenny
* @version 1.0
*/
public class Methode extends Membre
{
	/*- - - - - - - - - - - - - - */
	/*  Attributs de la classe    */
	/*- - - - - - - - - - - - - - */

	/** Type de retour de la méthode ( int, String, void, etc. ) */
    private String          retour;

	/** Indique si la méthode est abstraite ou non */
    private boolean         abstraite;

	/** Liste contenant tous les paramètres de la méthode */
    private List<Parametre> lstParametres;


	/*- - - - - - - - - - - - - - -*/
	/*  Constructeur de la classe  */
	/*- - - - - - - - - - - - - - -*/

    /**
     * Construit une méthode d'une classe.
     * Une méthode n'a aucun paramètre par défaut.
     * 
     * @param retour      Type de retour de la méthode ( int, String, void, etc. )
     * @param abstraite   Indique si la méthode est abstraite
     * @param nom         Nom que porte la méthode
     * @param visibilite  Visibilité associée à la méthode ( public, private, protected, package )
     * @param statique    Indique si la méthode est statique
     * @param masquer     Indique si la méthode est masquée ou non dans l'affichage
     */
    public Methode ( String retour , boolean abstraite, String nom , EVisibilite visibilite , boolean statique , boolean masquer )
    {
        super( nom, visibilite, statique, masquer );
        
        this.retour        = retour;
        this.abstraite     = abstraite;
        this.lstParametres = new ArrayList<Parametre>();
    }

	/*- - - - - - - - - - - - - - */
	/*         Accesseur          */
	/*- - - - - - - - - - - - - - */

    /** @return le type de retour de la méthode */
    public String  getRetour   ()  { return this.retour    ; }

    /** @return {@code true} si la méthode est abstraite */
    public boolean estAbstraite()  { return this.abstraite ; }

	/** 
	 * Retourne une copie de la liste des paramètres.
	 * Modifier la liste retournée ne modifie pas les paramètres de la méthode.
	 * 
	 * @return une copie de la liste de tous les paramètres de la méthode 
	 */
	public List<Parametre> getParametres ()
    {
        List<Parametre> lstTemp = new ArrayList<Parametre>();

        for ( Parametre p : this.lstParametres )
            lstTemp.add(p);

        return lstTemp;
    }


	/*- - - - - - - - - - - - - - */
	/*        Modificateur        */
	/*- - - - - - - - - - - - - - */

    /** défini le type de retour de la méthode avec celui mis en paramètre 
     * @param retour
    */
    public void setRetour    ( String retour     ) { this.retour    = retour    ; }

    /** défini si la méthode est abstraite 
     * @param abstraite
    */
    public void setAbstraite ( boolean abstraite ) { this.abstraite = abstraite ; }

    /** remplace la liste des paramètres de la méthode par celle mise en paramètre 
     * @param lstParam
    */
    public void setParam (List<Parametre> lstParam)
    {
        if ( lstParam != null )
            this.lstParametres = lstParam;
    }

	/*- - - - - - - - - - - - - - */
	/*          Méthodes          */
	/*- - - - - - - - - - - - - - */

    /**
     * Ajoute un paramètre à la fin de la liste des paramètres de la méthode.
     * 
     * @param p  paramètre à ajouter à la méthode
     */
    public void ajouterParametre ( Parametre p )
    {
        if(p != null)
            this.lstParametres.add(p);
    }


    /**
     * Permet de transformer la méthode en langage UML suivant la DTD de cadiao.
     * Les propriétés ayant leur valeur par défaut ne sont pas affichées
     * (retour "void", visibilité "public", méthode non abstraite, non statique, non masquée).
     * Si la méthode n'a pas de paramètre, la balise est auto-fermante,
     * sinon les paramètres sont écrits à l'intérieur de la balise.
     * 
     * @return la balise UML de la méthode en correspondance avec la DTD cadiao
     */
    public String toUml()
    {
        String sRet = "<methode " + String.format("%-30s", "nom=\""    + this.getNom   () + "\" ");

        if(this.getRetour() != null)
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
            sRet += ">";
            for ( Parametre p : this.getParametres() )
            {
                sRet += "\n\t<parametre " + String.format("%-23s", "type=\"" + p.getType() + "\" ") 
                                           + String.format("%-23s", "nom=\""  + p.getNom () + "\" ")
                                           + "/>\n\n"; 
            }

            sRet += "</methode>\n";
        }

        return sRet;
    }


    /**
     * Retourne la représentation textuelle de la méthode.
     * Le type de retour n'est affiché que s'il est différent de "void".
     * 
     * @return chaine de la forme [signe][nom]( [paramètres] ) : [retour]
     */
    public String toString()
    {
        String sRet = " " + this.getVisibilite().getSymbole() + " ";

        sRet += this.getNom() + " (";

        if ( this.getParametres().size() != 0 )
            sRet += " ";

        for ( int cpt = 0; cpt < this.getParametres().size(); cpt ++)
        {
            if ( cpt > 0 )
                sRet += ", ";

            sRet += this.getParametres().get(cpt).getNom () + " : " + this.getParametres().get(cpt).getType();
        }

        if(this.getRetour() == null)
            sRet += ")";
        else
            if ( ! this.retour.equals("void") )
                sRet += " ) : " +  this.retour;
            else
                sRet+= ")";

        if(this.abstraite)
            sRet += "{abstract}";
        
        return sRet;
    }
}