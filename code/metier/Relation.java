package code.metier;

/** SAE 3.01 - Développement d'une application
* 
* <p>
* Relation entre deux classes d'un diagramme ( association, généralisation, implémentation )
*
* Date     : 07/12/2026
* @author  : BASSAM YOUSSIF Youssif , FOREST Kyle , NACEF Malek , RICHARD Jenny
* @version 1.0
*/

public class Relation 
{
	/*- - - - - - - - - - - - - - */
	/*  Attributs de la classe    */
	/*- - - - - - - - - - - - - - */

	/** Type de la relation ( association, généralisation, implémentation ) */
	private ETypeRelation type ;
	
	/** Classe de départ de la relation */
	private Classe        depart ;

	/** Classe d'arrivée de la relation */
	private Classe        arrive ;

	/** Classe d'association liée à la relation ( facultative ) */
	private Classe        classAssoc;
	
	/** Multiplicité du côté de la classe de départ */
	private String        multiDepart;

	/** Multiplicité du côté de la classe d'arrivée */
	private String        multiArrive;
	
	/** Rôle de la classe de départ dans la relation ( facultatif ) */
	private String        roleDepart;

	/** Rôle de la classe d'arrivée dans la relation ( facultatif ) */
	private String        roleArrive;

	/*- - - - - - - - - - - - - - -*/
	/*  Constructeur de la classe  */
	/*- - - - - - - - - - - - - - -*/

	/**
	 * Construit une relation entre deux classes d'un diagramme.
	 * Une relation n'a ni rôle ni classe d'association par défaut.
	 * 
	 * @param type          Type de la relation ( association, généralisation, implémentation )
	 * @param classeDepart  Classe de départ de la relation
	 * @param classeArrive  Classe d'arrivée de la relation
	 * @param multDepart    Multiplicité du côté de la classe de départ
	 * @param multArrive    Multiplicité du côté de la classe d'arrivée
	 */
	
	public Relation ( ETypeRelation type, Classe classeDepart, Classe classeArrive, String multDepart, String multArrive )
	{
		this.type        = type;
		this.depart      = classeDepart;
		this.arrive      = classeArrive;
		this.multiDepart = multDepart;
		this.multiArrive = multArrive;
	}

	/*- - - - - - - - - - - - - - */
	/*         Accesseur          */
	/*- - - - - - - - - - - - - - */

	/** @return le type de la relation */
	public ETypeRelation getType      () { return this.type        ;}
	
	/** @return la classe de départ de la relation */
	public Classe        getDepart    () { return depart           ;}

	/** @return la classe d'arrivée de la relation */
	public Classe        getArrive    () { return arrive           ;}

	/** @return la classe d'association de la relation, ou {@code null} s'il n'y en a pas */
	public Classe        getClassAssoc() { return this.classAssoc  ;}
	
	/** @return la multiplicité du côté de la classe de départ */
	public String        getMultDepart() { return this.multiDepart ;}

	/** @return la multiplicité du côté de la classe d'arrivée */
	public String        getMultArrive() { return this.multiArrive ;}
	
	/** @return le rôle de la classe de départ, ou {@code null} s'il n'y en a pas */
	public String        getRoleDepart() { return this.roleDepart  ;}

	/** @return le rôle de la classe d'arrivée, ou {@code null} s'il n'y en a pas */
	public String        getRoleArrive() { return this.roleArrive  ;}
	

	/*- - - - - - - - - - - - - - */
	/*        Modificateur        */
	/*- - - - - - - - - - - - - - */

	/** défini le type de la relation avec celui mis en paramètre 
	 * @param type
	*/
	public void setType   ( ETypeRelation type ) { if ( type   != null ) this.type   = type   ;}

	/** défini la classe de départ de la relation avec celle mise en paramètre 
	 * @param depart
	*/
	public void setDepart ( Classe depart      ) { if ( depart != null ) this.depart = depart ;}

	/** défini la classe d'arrivée de la relation avec celle mise en paramètre 
	 * @param arrive
	*/
	public void setArrive ( Classe arrive      ) { if ( arrive != null ) this.arrive = arrive ;}

	/** défini la multiplicité du côté de la classe de départ avec celle mise en paramètre 
	 * @param multiDepart
	*/
	public void setMultiDepart ( String multiDepart ) { this.multiDepart = multiDepart ;}

	/** défini la multiplicité du côté de la classe d'arrivée avec celle mise en paramètre 
	 * @param multiArrive
	*/
	public void setMultiArrive ( String multiArrive ) { this.multiArrive = multiArrive ;}

	/** défini le rôle de la classe de départ avec celui mis en paramètre 
	 * @param roleDepart
	*/
	public void setRoleDepart  ( String roleDepart  ) { this.roleDepart  = roleDepart  ;}

	/** défini le rôle de la classe d'arrivée avec celui mis en paramètre 
	 * @param roleArrive
	*/
	public void setRoleArrive  ( String roleArrive  ) { this.roleArrive  = roleArrive  ;}
 

	
	/** défini la classe d'association ( null pour la retirer )
	 * @param c
	*/
	public void setClassAssoc  ( Classe c ) { this.classAssoc = c ;}
		
	/*- - - - - - - - - - - - - - */
	/*          Méthodes          */
	/*- - - - - - - - - - - - - - */

	/**
	 * Ajoute une classe d'association à la relation.
	 * La classe n'est ajoutée que si la relation n'en possède pas déjà une.
	 * 
	 * @param c  classe d'association à ajouter à la relation
	 */
	public void ajouterClasseAssoc( Classe c )
	{
		if ( this.classAssoc == null ) 
			this.classAssoc = c ;
	}


	/** @return { type, départ, arrivée, multDépart, multArrivée, rôleDépart, rôleArrivée, classeAssoc } ( null si absent ) */
	public String[] getInfos ()
	{
		String nomClasseAssoc = null ;

		if ( this.classAssoc != null ){ nomClasseAssoc = this.classAssoc.getNom() ;}
		
		return new String[] {   this.type.name(), 
				                this.depart.getNom(),
								this.arrive.getNom(),
								this.multiDepart, 
								this.multiArrive,
								this.roleDepart, 
								this.roleArrive,
								nomClasseAssoc   
							};
	}

	/** Deux liens sont identiques s'ils ont le même type et les mêmes extrémités ( dans les deux sens pour une association ) */
	public static boolean estMemeLien ( String type1, String depart1, String arrive1, String type2, String depart2, String arrive2 )
	{
		if ( !type1.equals( type2)                              ) return false;
		if ( depart1.equals(depart2) && arrive1.equals(arrive2) ) return true;
		
		return type1.equals(ETypeRelation.ASSOCIATION.name()) && depart1.equals(arrive2) && arrive1.equals(depart2);
	}


	/**
	 * Permet de transformer la relation en langage UML suivant la DTD de cadiao.
	 * Le type, les classes de départ et d'arrivée ainsi que les multiplicités sont toujours affichés.
	 * Les rôles et la classe d'association ne sont affichés que s'ils existent.
	 * 
	 * @return la balise UML de la relation en correspondance avec la DTD cadiao
	 */
	public String toUml()
	{
		String sRet;

		
		if ( this.type == null || this.depart == null || this.arrive == null ) return "";
		
		sRet = "<relation ";
 
		sRet += String.format("%-23s", "type=\"" + this.type.getNom().toLowerCase() + "\" ");
		sRet += String.format("%-20s", "depart=\"" + this.depart.getNom() + "\" ");
		sRet += String.format("%-20s", "arrive=\"" + this.arrive.getNom() + "\" ");
		sRet += String.format("%-20s", "multDepart=\"" + this.multiDepart + "\" ");
		sRet += String.format("%-20s", "multArrive=\"" + this.multiArrive + "\" ");

		if ( this.roleDepart != null )
			sRet += String.format("%-28s", "roleDepart=\"" + this.roleDepart + "\" ");
 
		if ( this.roleArrive != null )
			sRet += String.format("%-28s", "roleArrive=\"" + this.roleArrive + "\" ");
 
		if ( this.classAssoc != null )
			sRet += String.format("%-28s", "classeAssoc=\"" + this.classAssoc.getNom() + "\" ");

		sRet += "/>\n";
 
		return sRet;
	}
}