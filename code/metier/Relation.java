package code.metier;

/* SAE 3.01 - Développement d'une application
* 
* Relation
*
* Date     : 07/12/2026
* @author  : BASSAM YOUSSIF Youssif , FOREST Kyle , NACEF Malek , RICHARD Jenny
*/

public class Relation 
{
	/*----------------------------*/
	/*  Attributs de la classe    */
	/*----------------------------*/

	//Attributs de classe

	//Attributs d'instance
	private ETypeRelation type ;
	
	private Classe        depart ;
	private Classe        arrive ;
	private Classe        classAssoc;
	
	private String        multiDepart;
	private String        multiArrive;
	
	private String        roleDepart;
	private String        roleArrive;

	/*----------------------------*/
	/*  Constructeur de la classe */
	/*----------------------------*/
	public Relation ( ETypeRelation type, Classe classeDepart, Classe classeArrive, String multDepart, String multArrive )
	{
		this.type        = type;
		this.depart      = classeDepart;
		this.arrive      = classeArrive;
		this.multiDepart = multDepart;
		this.multiArrive = multArrive;
	}

	/*----------------------------*/
	/*  Accesseur                 */
	/*----------------------------*/
	public ETypeRelation getType      () { return this.type        ;}
	
	public Classe        getDepart    () { return depart           ;}
	public Classe        getArrive    () { return arrive           ;}
	public Classe        getClassAssoc() { return this.classAssoc  ;}
	
	public String        getMultDepart() { return this.multiDepart ;}
	public String        getMultArrive() { return this.multiArrive ;}
	
	public String        getRoleDepart() { return this.roleDepart  ;}
	public String        getRoleArrive() { return this.roleArrive  ;}
	

	/*----------------------------*/
	/*  Modificateur              */
	/*----------------------------*/
	public void setType        ( ETypeRelation type ) { this.type        = type        ;}

	public void setDepart      ( Classe depart      ) { this.depart      = depart      ;}
	public void setArrive      ( Classe arrive      ) { this.arrive      = arrive      ;}

	public void setMultiDepart ( String multiDepart ) { this.multiDepart = multiDepart ;}
	public void setMultiArrive ( String multiArrive ) { this.multiArrive = multiArrive ;}

	public void setRoleDepart  ( String roleDepart  ) { this.roleDepart  = roleDepart  ;}
	public void setRoleArrive  ( String roleArrive  ) { this.roleArrive  = roleArrive  ;}
	
	
	/*----------------------------*/
	/*  Méthodes                  */
	/*----------------------------*/
	public boolean ajouterClasseAssoc( Classe c )
	{
		if ( this.classAssoc == null )
		{
			this.classAssoc = c;
			return true ;
		}
		
		return false ;
	}


	public String toUml()
	{
		String sRet = "<relation ";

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
			sRet += String.format("%-28s", "classeAssoc=\"" + this.classAssoc + "\" ");

		sRet += "/>\n";

		return sRet;
	
	}
	

}
