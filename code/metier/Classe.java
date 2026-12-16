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
	private String nom;

	/** position horizontale du coin en haut à gauche de la classe sur l'affichage du diagramme */
	private double x;

	/** position verticale du coin en haut à gauche de la classe sur l'affichage du diagramme */
	private double y;

	/** stéréotype de la classe ( Interface, énumération, Class) */
	private EStereotype stereotype;

	/** visibilité de la classe ( public, private, protected ) */
	private EVisibilite visibilite;

	/** Indique si la classe est abstraite ou non */
	private boolean abstraite;

	/** Indique si la classe est masquer ou non sur l'affiche du diagramme UML */
	private boolean masquer;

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
		this.x          = x   ;
		this.y          = y   ;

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
	public List<Attribut> getAttributs() 
	{
		List<Attribut> lstTemp = new ArrayList<Attribut>();

		for ( Attribut a : this.lstAttribut )
			lstTemp.add(a);

		return lstTemp;
	}

	/** @return la liste de toutes les méthodes de la classe */
	public List<Methode>  getMethodes()  
	{ 
		List<Methode> lstTemp = new ArrayList<Methode>();

		for ( Methode m : this.lstMethode )
			lstTemp.add(m);

		return lstTemp;
	}

	/** @return { nom, visibilité, stéréotype, abstraite, masquer } sous forme d'un tableau de String */
	public String[] getInfos ()
	{
		return new String[] {	this.nom                      , 
								this.visibilite.getNom()      , 
								this.stereotype.getNom()      , 
								String.valueOf(this.abstraite),
								String.valueOf(this.masquer)    
							};
	}

	
	/** 
	 * @param visiblesSeulement true pour ignorer les attributs masqués
	 * @return la liste des attributs non masqués sur le diagramme sous forme de String
	 */
	public List<String> getTextesAttributs ( boolean visiblesSeulement )
	{
		List<String> lst = new ArrayList<String>();

		for ( Attribut a : this.lstAttribut )
			if ( !visiblesSeulement || !a.estMasquer() )
				lst.add(a.toString());

		return lst;
	}

	/** 
	 * @param visiblesSeulement true pour ignorer les attributs masqués
	 * @return la liste des méthodes non masqués sur le diagramme sous forme de String
	 */
	public List<String> getTextesMethodes ( boolean visiblesSeulement )
	{
		List<String> lst = new ArrayList<String>();

		for ( Methode m : this.lstMethode )
			if ( !visiblesSeulement || !m.estMasquer() )
				lst.add(m.toString());

		return lst;
	}


	/**
	 * @param indice de l'attribut donnant ses informations
	 * @return { nom, type, multiplicité, visibilité, constante, statique } sous la forme d'un tableau de String 
	 * ou null si l'indice est faux 
	 */
	public String[] getInfosAttribut ( int indice )
	{
		if ( indice < 0 || indice >= this.lstAttribut.size() ) return null;
		
		Attribut a = this.lstAttribut.get(indice);
		
		return new String[] {   a.getNom ()                     , 
			                    a.getType()                     ,
								a.getMultAttribut()             , 
								a.getVisibilite().getNom()      ,
								String.valueOf(a.estConstante()),
								String.valueOf(a.estStatique()) 	
							};
	}

	/**
	 * @param indice de la methode donnant ses informations
	 * @return { nom, type de retour, visibilité, abstraite, statique } sous la forme d'un tableau de String 
	 * ou null si l'indice est faux 
	 */
	public String[] getInfosMethode ( int indice )
	{
		if ( indice < 0 || indice >= this.lstMethode.size() ) return null;
	
		Methode m = this.lstMethode.get(indice);
		
		return new String[] {    m.getNom()                      , 
			                     m.getRetour()                   ,
								 m.getVisibilite().getNom()      ,
								 String.valueOf(m.estAbstraite()),
								 String.valueOf(m.estStatique()) 
							};
	}


	/**
	 * @param indice de la methode donnant sa liste de parametres 
	 * @return un tableau de String[nom][type] des paramètres de la methode, ou null si l'indice est faux 
	 */
	public String[][] getParametresMethode ( int indice )
	{
		String[][] tab ;

		if ( indice < 0 || indice >= this.lstMethode.size() ) return null;
		
		List<Parametre> lstParam = this.lstMethode.get(indice).getParametres();
		
		tab = new String[lstParam.size()][2];
		
		for ( int lig = 0; lig < lstParam.size(); lig++ )
		{
			tab[lig][0] = lstParam.get(lig).getNom ();
			tab[lig][1] = lstParam.get(lig).getType();
		}

		return tab;
	}

	/** @return {@code true} si la classe est abstract */
	public boolean estAbstraite()        { return this.abstraite   ; }

	/** @return {@code true} si la classe est masqué dns l'affichage du diagramme UML */
	public boolean estMasquer()          { return this.masquer     ; }

	/** @return {@code true} si l'attribut à l'indice mis en parametre est masqué */	
	public boolean estAttributMasque ( int indice ) { return this.lstAttribut.get(indice).estMasquer() ;}

	/** @return {@code true} si la methode à l'indice mis en parametre est masquée */
	public boolean estMethodeMasquee ( int indice ) { return this.lstMethode .get(indice).estMasquer() ;}
	

	/*- - - - - - - - - - - - - - */
	/*        Modificateur        */
	/*- - - - - - - - - - - - - - */

	/** défini le nom de la classe avec celui mis en paramètre 
	 * @param nom
	*/
	public void setNom ( String  nom ) { this.nom = nom ; }

	/** défini la position horizontale de la classe avec celle mise en paramètre 
	 * @param x
	*/
	public void setX   ( double  x   ) { this.x   = x   ; }

	/** défini la position verticale de la classe avec celle mise en paramètre 
	 * @param y
	*/
	public void setY   ( double  y   ) { this.y   = y   ; }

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

	/** Masque ou non l'attribut à l'indice mis en parametre 
	 * @param indice de l'attribut
	 * @param masqur {@code true} si l'attribut doit être masquée
	*/
	public void setAttributMasque ( int indice , boolean masque ) { this.lstAttribut.get(indice).setMasquer(masque) ;}

	
	/** Masque ou non la methode à l'indice mis en parametre 
	 * @param indice de la methode
	 * @param masqur {@code true} si la methode doit être masquée
	*/
	public void setMethodeMasquee ( int indice , boolean masque ) { this.lstMethode .get(indice).setMasquer(masque) ;}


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
		this.x = Math.max(0, x);
		this.y = Math.max(0, y);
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


	/** @return true si la classe peut avoir une méthode abstract donc si la classe est abstract ou est une interface */
	public boolean peutAvoirMethodeAbstraite ()
	{
		return this.abstraite || this.stereotype == EStereotype.INTERFACE;
	}

	/** @return true si au moins une méthode de la classe est abstract */
	public boolean aMethodeAbstraite ()
	{
		for ( Methode m : this.lstMethode )
			if ( m.estAbstraite() ) 
				return true;

		return false;
	}


	/** 
	 * Crée ou remplace l'attribut à l'indice mis en parametre.
	 * 
	 * @param indice  indice de l'attribut à changer dans la liste d'attribut de la classe
	 * @param nom  nom du nouveau attribut
	 * @param type type de l'attribut
	 * @param mult muliplicité de l'attribut {@code null} si il en a pas
	 * @param visibilite visibilite de l'attribut
	 * @param statique {@code true} si l'attribut doit etre statique
	 * @param constante {@code true} si l'attribut doit etre une constante
	 *
	 * @return null si tout va bien, sinon le message d'erreur à afficher 
	 */
	public String changerAttribut ( Integer     indice ,     String nom      , String type, String mult, EVisibilite visibilite , boolean statique , boolean constante )
	{
		if ( constante && nom != null ) nom = nom.toUpperCase();

		if ( !Regles.estIdentifiant(nom) ) 
			return "Le nom de l'attribut ne doit contenir que des chiffres, des lettres ou '_'. Il ne doit pas contenir d'espace";
		
		if ( type == null || type.trim().isEmpty() )
			return "Le type est obligatoire";
		
		if ( mult != null && !Regles.estMultipliciteValide(mult) )
			return "Multiplicité invalide ( exemples : 1, *, 0..1, 1..*, 2..10 )";
		
		for ( int cpt = 0; cpt < this.lstAttribut.size(); cpt++ )
			if ( ( indice == null || cpt != indice ) && this.lstAttribut.get(cpt).getNom().equals(nom) )
				return "Un attribut nommé " + nom + " existe déjà dans cette classe";
				
		Attribut a = new Attribut( type , constante , nom , visibilite , statique, false);
		a.setMultiplicite(mult);
		
		if ( indice == null )
		{ 
			this.lstAttribut.add(a) ;
		}
		else
		{
			a.setMasquer(this.lstAttribut.get(indice).estMasquer());
			this.lstAttribut.set(indice, a);
		}
		
		return null;
	}

	
	/** 
	 * Crée ou remplace la methode à l'indice mis en parametre.
	 * 
	 * @param indice  indice de la methode à changer dans la liste de methode de la classe
	 * @param nom  nom de la nouvelle methode
	 * @param retour type de retour de la méthode
	 * @param visibilite visibilite de la methode
	 * @param statique {@code true} si la methode doit etre statique
	 * @param abstraite {@code true} si la methode doit etre abstraite
	 * @param tabParam tableau de String [nom du parametre][type du parametre]
	 *
	 * @return null si tout va bien, sinon le message d'erreur à afficher 
	 */
	public String changerMethode ( Integer indice , String nom , String retour , EVisibilite visibilite , boolean statique , boolean abstraite, String[][] tabParam )
	{ 
		if ( tabParam == null ) tabParam = new String[0][2];
		
		if ( !Regles.estIdentifiant(nom) )
			return "Nom de méthode invalide";
	
		for ( int lig = 0; lig < tabParam.length; lig++ )
		{
			if ( !Regles.estIdentifiant(tabParam[lig][0]) )
				return "Nom de paramètre invalide : " + tabParam[lig][0];
	
			if ( tabParam[lig][1] == null || tabParam[lig][1].trim().isEmpty() )
				return "Le paramètre " + tabParam[lig][0] + " n'a pas de type";
			
			for ( int autre = lig + 1; autre < tabParam.length; autre++ )
				if ( tabParam[lig][0].equals(tabParam[autre][0]) )
					return "Deux paramètres s'appellent " + tabParam[lig][0];
		}

		if ( abstraite && statique )
			return "Une méthode ne peut pas être abstract et static à la fois";
	
		if ( abstraite && visibilite == EVisibilite.PRIVATE )
			return "Une méthode abstract ne peut pas être private";
	
		if ( abstraite && !this.peutAvoirMethodeAbstraite() )
			return "Une méthode abstract n'est possible que dans une classe abstract ou une interface";
	
	
		List<Parametre> lstParam = new ArrayList<Parametre>();
		
		for ( int lig = 0; lig < tabParam.length; lig++ )
			lstParam.add(new Parametre(tabParam[lig][1].trim(), tabParam[lig][0]));

		for ( int cpt = 0; cpt < this.lstMethode.size(); cpt++ )
			if ( ( indice == null || cpt != indice ) && this.lstMethode.get(cpt).aMemeSignature(nom, lstParam) )
				return "Une méthode " + nom + " avec les mêmes types de paramètres existe déjà";
	
		Methode m = new Methode(retour, abstraite, nom, visibilite, statique, false);
		m.setParam(lstParam);
		
		if ( indice == null )
		{
			this.lstMethode.add(m);
		}
		else
		{
			m.setMasquer(this.lstMethode.get(indice).estMasquer());
			this.lstMethode.set(indice, m);
		}
		
		return null;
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
			sRet += String.format("%-17s", "abstract=\""   + this.estAbstraite()      + "\" ");
		
		if ( this.getX() != 0)
			sRet += String.format("%-16s", "positionX=\""  + (int) Math.round(this.x) + "\" ");
		
		if ( this.getY() != 0)
			sRet += String.format("%-16s", "positionY=\""  + (int) Math.round(this.y) + "\" ");
		
		if ( this.estMasquer())
			sRet += String.format("%-16s", "masquer=\""    + this.estMasquer()        + "\" ");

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

		if( this.abstraite )
			sRet += " {abstract}";

		return sRet;
	}
}