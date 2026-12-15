package code.metier;

/** SAE 3.01 - Développement d'une application
* 
* <p>
* Attribut de classe
*
* Date     : 07/12/2026
* @author  : BASSAM YOUSSIF Youssif , FOREST Kyle , NACEF Malek , RICHARD Jenny
* @version 1.0
*/

public class Attribut extends Membre
{
	/*- - - - - - - - - - - - - - */
	/*  Attributs de la classe    */
	/*- - - - - - - - - - - - - - */

    /** Type d'un attribut ( int, String, etc.) */
    private String  type;

    /** Multiplicité d'un attribut qui n'est pas obligatoire ( par exemple pour la taille d'un tableau ) */
    private String  multAttribut;

    /** Indique si un attribut est une constante ou non */
    private boolean constante;


	/*- - - - - - - - - - - - - - -*/
	/*  Constructeur de la classe  */
	/*- - - - - - - - - - - - - - -*/

    /**
     * Construit un attribut d'une classe.
     * Un attribut n'a pas de multiplicité par défaut.
     * 
     * @param type        Type associé à l'attribut ( int, String, etc. )
     * @param constante   Indique si l'attribut est constante
     * @param nom         Nom que porte l'attribut
     * @param visibilite  Visibilité associé à un attribut ( public, private, protected, package )
     * @param statique    Indique si l'attribut est statique
     * @param masquer     Indique si l'attribut est masqué ou non dans l'affichage
     */
    public Attribut ( String type , boolean constante, String nom , EVisibilite visibilite , boolean statique , boolean masquer)
    {
        super( nom, visibilite, statique, masquer );

        this.type         = type;
        this.multAttribut = null;
		this.constante    = constante;
    }


	/*- - - - - - - - - - - - - - */
	/*         Accesseur          */
	/*- - - - - - - - - - - - - - */

    /** @return le type de l'attribut */
    public String  getType        ()  { return this.type         ; }
    
    /** @return la multiplicité de l'attribut */
    public String  getMultAttribut()  { return this.multAttribut ; }
    
    /** @return {@code true} si l'attribut est une constante */
    public boolean estConstante   ()  { return this.constante    ; }

	/*- - - - - - - - - - - - - - */
	/*        Modificateur        */
	/*- - - - - - - - - - - - - - */
    
    /** défini la multiplicité de l'attribut avec celle mise en paramètre 
     * @param multiplicite
    */
    public void setMultiplicite ( String  multiplicite ) { this.multAttribut = multiplicite ; }
    
    /** défini le type de l'attribut avec celui mis en paramètre 
     * @param type
    */
    public void setType         ( String  type         ) { this.type         = type         ; }

    /** défini si l'attribut est une constante
     * @param constante 
    */
    public void setConstante    ( boolean constante    ) { this.constante    = constante    ; }

	/*- - - - - - - - - - - - - - */
	/*          Méthodes          */
	/*- - - - - - - - - - - - - - */

    /**
     * Permet de transformer l'attribut en langage UML suivant la DTD de cadiao
     * Cette méthode n'afficge pas si le type d eretour est "void"
     * De plus si l'attribut est une constante, le nom devient en majuscule
     * 
     * @return la balise UML de l'attribut en correspondance avec la DTD cadiao
     */
    public String toUml()
    {
        String sRet = "<attribut ";

        if ( this.estConstante() )
            sRet += String.format("%-25s", "nom=\"" + this.getNom().toUpperCase() + "\" ");
        else
            sRet += String.format("%-25s", "nom=\"" + this.getNom() + "\" ");

        if(this.getType() != null)
            if ( !this.getType().equals("void"))
                sRet += String.format("%-23s", "type=\"" + this.getType() + "\" ");

        if ( this.getMultAttribut() != null && !this.getMultAttribut().trim().equals(""))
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


    /**
     * Retourne la représentation textuelle de l'attribut
     * Si l'attribut est statique, ca le souligne
     * 
     * @return chaine de la forme [signe][nom][type][multiplicite]
     */
    public String toString()
    {
        String sRet= "" + this.getVisibilite().getSymbole();

        sRet += this.getNom () + " : " + this.getType() ;  

        if(this.estConstante()) 
            sRet += " {gelé} ";

        if(this.multAttribut != null && !this.multAttribut.trim().equals(""))
            sRet += " [" + this.multAttribut + "] ";

        if(this.estStatique())
        {
            StringBuilder sb = new StringBuilder();
            for (char c : sRet.toCharArray())  
            {
                sb.append(c).append('\u0332'); //permet de souligner chaque caractère 
            }
            return sb.toString();
        }
        

        return sRet;
    }
}