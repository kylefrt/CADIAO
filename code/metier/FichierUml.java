package code.metier;

import java.io.File;


/** SAE 3.01 - Développement d'une application
* 
* Fichier XML ouvert dans Cadiao : lecture, écriture, et suivi des modifications
*
* Date     : 16/12/2026
* @author  : BASSAM YOUSSIF Youssif , FOREST Kyle , NACEF Malek , RICHARD Jenny
* @version 1.0
*/

public class FichierUml
{
	/*----------------------------*/
	/*  Attributs de la classe    */
	/*----------------------------*/

	/** fichier XML ouvert */
	private File      file;

	/** cadiao.dtd trouvée à côté du fichier ouvert */
	private File      fichierDtd;

	/** diagramme lu dans le fichier */
	private Diagramme diagramme;

	/** XML au dernier chargement / enregistrement */
	private String    umlEnregistre;

	/*----------------------------*/
	/*        Constructeur        */
	/*----------------------------*/

	public FichierUml ()
	{
		this.file          = null;
		this.fichierDtd    = new File("documents/cadiao.dtd");
		this.diagramme     = null;
		this.umlEnregistre = null;
	}


	/*----------------------------*/
	/*         Accesseur          */
	/*----------------------------*/

	/** @return le fichier ouvert ou {@code null} si le fichier est introuvable*/
	public File      getFile      () { return this.file      ;}

	/** @return le diagramme ouvert ou {@code null} si le fichier est vide */
	public Diagramme getDiagramme () { return this.diagramme ;}


	/*----------------------------*/
	/*          Méthodes          */
	/*----------------------------*/

	/** 
	 * Charge le diagramme du fichier avec l'url mis en paramêtre
	 * 
	 * @param url l'url du fichier XML à charger
	 * 
	 * @return {@code null] si tout va bien sinon le message associé à l'erreur 
	 */
	public String ouvrir ( String url )
	{
		LectureXml lecture ;
		Diagramme  d       ;

		lecture = new LectureXml();
		d       = lecture.charger( new File(url) );

		if ( d == null )  
			return "Impossible de lire le fichier";

		this.file          = new File(url);
		this.fichierDtd    = new File( this.file.getAbsoluteFile().getParentFile() , "cadiao.dtd" );
		this.diagramme     = d;
		this.umlEnregistre = d.toUml();

		return null;
	}

	/** 
	 * Enregistre le diagramme dans le fichier avec l'url mis en paramêtre, 
	 * si l'url est null alors on enregistre dans le fichier actuel
	 * 
	 * @param url url du fichier ou on veut enregistrer l'xml du diagramme
	 * 
	 * @return {@code null] si tout va bien sinon le message associé à l'erreur
	 */
	public String enregistrer ( String url )
	{
		File   cible  ;
		String erreur ;

		if ( url == null ) 
			cible = this.file ;
		else 
			cible = new File(url);

		erreur = new EcritureXml().enregistrer( this.diagramme , cible , this.fichierDtd );

		if ( erreur == null )
		{
			this.file          = cible;
			this.umlEnregistre = this.diagramme.toUml();
		}

		return erreur;
	}

	/** 
	 * Relit le fichier courant, les modifications non enregistrées sont perdues
	 * 
	 * @return {@code null] si tout va bien ou s'il n'y a pas de fichier, sinon un message d'erreur 
	 */
	public String reinitialiser ()
	{
		if ( this.file == null ) 
			return null;

		return this.ouvrir( this.file.getAbsolutePath() );
	}

	/** @return true si le diagramme a changé depuis le dernier chargement */
	public boolean estModifie ()
	{
		if ( this.diagramme == null ) 
			return false;

		return !this.diagramme.toUml().equals(this.umlEnregistre);
	}
}