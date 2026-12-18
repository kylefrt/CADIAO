package code;

import code.vue.FrameUML;

import code.metier.Diagramme;
import code.metier.Classe;
import code.metier.EVisibilite;
import code.metier.EStereotype;
import code.metier.ETypeRelation;
import code.metier.FichierUml;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.JComponent;

import java.io.File;

/** SAE 3.01 - Développement d'une application
* 
* Controleur, fichier permettant de faire la liaison entre la vue et le métier
* Quand on est en modèle MVC
* C'est grâce à ce fichier que l'application se lance
*
* Date     : 07/12/2026
* @author  : BASSAM YOUSSIF Youssif , FOREST Kyle , NACEF Malek , RICHARD Jenny
* @version 1.0
*/
public class Controleur
{
	/*----------------------------*/
	/*  Attributs de la classe    */
	/*----------------------------*/

	/** Frame qui permet d'accéder à la vue de l'application */
	private FrameUML   ihm    ;

	/** fichier XML ouvert */
	private FichierUml fichier;

	/** diagramme créer grâce au fichier XML */
	private Diagramme  diag   ;

	

	/*----------------------------*/
	/*        Constructeur        */
	/*----------------------------*/
	public Controleur()
	{
		this.fichier = new FichierUml();
		this.diag    = null;

		this.ihm     = new FrameUML(this);
	}

	/*-----------------------*/
	/*        Fichier        */
	/*-----------------------*/

	/** @return le fichier XML ouvert  */
	public File    getFile            () { return this.fichier.getFile(); }
	
	/** @return {@code true} si le diagramme est crée donc pas égal à null */
	public boolean estDiagrammeOuvert () { return this.diag != null; }

	/** @return la représentation textuelle du diagramme au format uml suivant la DTD de cadio */
	public String  getUml             ()
	{ 
		if ( this.diag == null )  return null;

		return this.diag.toUml();
	}


	public String  getTexteXml        ()
	{ 
		if ( this.diag == null )  return "Aucun fichier ouvert";
		
		return this.diag.toUml();
	}

	/** @return {@code true} si le fichier a été modifié depuis son ouverture */
	public boolean estModifie () { return this.fichier.estModifie(); }
	
	/** 
	 * Charge un diagramme retourne {@code null} si tout va bien
	 * @param url url du fichier xml a ouvrir
	 */
	public String ouvrirFile ( String url )
	{
		String erreur = this.fichier.ouvrir(url);

		if ( erreur == null ) 
			this.afficherDiagramme();

		return erreur;
	}

	/** 
	 * Enregistre dans le fichier url
	 * @param url url du fichier ou le xml va être enregistrer
	 */
	public String enregistrer ( String url ) 
	{ 
		return this.fichier.enregistrer(url); 
	}

	/**
	 * Reinitialise le diagramme comme si on venait de l'ouvrir
	 */
	public void reinitialiser ()
	{
		if ( this.fichier.reinitialiser() == null ) 
			this.afficherDiagramme();
	}

	/** Affiche le diagramme du fichier */
	private void afficherDiagramme ()
	{
		this.diag = this.fichier.getDiagramme();

		this.ihm.fermerPanelEdition();
		this.majIHM();
	}
	

	/*------------------------------------- */
	/*   Classes                            */
	/*------------------------------------- */

	/** @return le nombre de classe que possède le diagramme */
	public int getNbClasses    () 
	{
		if ( this.diag == null )  return 0 ;

		return this.diag.getNbClasses() ;
	}
	
	/** @return le nom du diagramme ouvert */
	public String getNomDiagramme () 
	{ 
		if ( this.diag == null )   return "";

		return this.diag.getNom();
	}

	/** @return le nom de toutes les classes du diagramme sous forme d'une liste */
	public List<String> getNomClasse ()
	{
		if ( this.diag == null )
			return new ArrayList<String>();

		return this.diag.getNomsClasses();
		
	}
	
	/** @return l'affichage du titre de la classe avec le nom mis en paramètre */
	public String getTitreClasse ( String nomClasse ) { return this.diag.getClasse(nomClasse).toString(); }
	
	/** @return la position horizontale du coin en haut à gauche du nom de la classe mis en paramètre */
	public double getPosX        ( String nomClasse ) { return this.diag.getClasse(nomClasse).getX();      }

	/** @return la position verticale du coin en haut à gauche du nom de la classe mis en paramètre */
	public double getPosY        ( String nomClasse ) { return this.diag.getClasse(nomClasse).getY();      }

	/** @return les infos de la classe avec le nom mis en paramètre sous forme d'un tableau de String */
	public String[] getInfosClasse ( String nomClasse )
	{
		if ( this.diag == null ) return null;

		return this.diag.getInfosClasse(nomClasse);
	}

	/** Ajoute une classe au diagramme */
	public void ajouterClasse ()
	{
		if ( this.diag == null ) return;

		this.ihm.setNomClasseSelected( this.diag.creerClasse() );
		this.majIHM();
	}

	/**
	 * supprime la classe qui porte le nom mis en parametre 
	 * @param nomClasse nom de la classe à supprimer
	 */
	public void supprimerClasse ( String nomClasse )
	{
		this.ihm.fermerPanelEdition();
		this.diag.supprimerClasse(nomClasse);
		this.majIHM();
	}
 
	/**
	 * modifie la classe qui le nom mis en parametre 
	 * 
	 * @param nomClasse nom de la classe à modifier
	 * @param nom nom à modifié sur la classe
	 * @param visibilite visibilité à modifié sur la classe
	 * @param stereotype stereotype à modifié sur la classe
	 * @param abstraite indique si la classe va être abstract
	 */
	public String modifierClasse ( String nomClasse , String nom , String visibilite , String stereotype , boolean abstraite )
	{
		return this.diag.modifierClasse( nomClasse , nom , EVisibilite.convertirVisibilite(visibilite) , EStereotype.valueOf(stereotype) , abstraite);
	}

	/**
	 * @param nomClasse nom de la classe qu'on veut vérifier
	 * @param stereotype stéreotype à verfier en fonction de la classe
	 * 
	 * @return {@code true} si le stereotype est incompatible avec la classe
	 */
	public boolean stereotypeIncompatible ( String nomClasse, String stereotype )
	{
		return this.diag.stereotypeIncompatible( nomClasse, EStereotype.valueOf(stereotype));
	}

	/**
	 * 
	 * Déplace la classe au coordonnée mis en paramètre
	 * @param nom nom de la classe a déplacer
	 * @param dx nouvelle position X de la classe
	 * @param dy nouvelle position Y de la classe
	 */
	public void deplacerClasse ( String nom, double dx, double dy )
	{
		Classe c = this.diag.getClasse(nom);
		
		if ( c != null ) 
			c.deplacer( c.getX() + dx , c.getY() + dy );
	}

	/** Réarange le diagramme automatiquement pour éviter le plus de croisement possible */
	public void organiserAutomatiquement ()
	{
		if ( this.diag == null ) return;

		this.diag.organiser(this.ihm.getTaillesClasses());
		this.majIHM();
	}

	/*------------------------------------- */
	/*   Attributs et méthodes              */
	/*------------------------------------- */

	/** @return la liste de tous les attributs de la classe qui porte le nom mis en paramètre */
	public List<String> getNomAttribut       ( String nomClasse ) { return this.diag.getClasse(nomClasse).getTextesAttributs() ;}
	
	/** @return la liste de toutes les methodes de la classe qui porte le nom mis en paramètre */
	public List<String> getNomMethode        ( String nomClasse ) { return this.diag.getClasse(nomClasse).getTextesMethodes () ;}

	/** 
	 * @return les infos d'un attribut précis de la classe avec le nom mis en paramètre 
	 * 
	 * @param nomClasse nom de la classe 
	 * @param index index de l'attribut qu'on cherche à avoir ses informations
	*/
	public String[]   getInfosAttribut    ( String nomClasse, int index ) { return this.diag.getClasse(nomClasse).getInfosAttribut    (index) ;}
	
	
	/** 
	 * @return les infos d'une méthode précise de la classe avec le nom mis en paramètre 
	 * 
	 * @param nomClasse nom de la classe 
	 * @param index index de la méthode qu'on cherche à avoir ses informations
	*/
	public String[]   getInfosMethodes    ( String nomClasse, int index ) { return this.diag.getClasse(nomClasse).getInfosMethode     (index) ;}
	
	
	/** 
	 * @return les paramètre d'une méthode précise de la classe avec le nom mis en paramètre 
	 * 
	 * @param nomClasse nom de la classe 
	 * @param index index de la méthode qu'on cherche à avoir ses paramètre
	*/
	public String[][] getParametreMethode ( String nomClasse, int index ) { return this.diag.getClasse(nomClasse).getParametresMethode(index) ;}

	
	/** 
	 * active ou desactive l'affichage d'un attribut
	 * @param nomClasse nom de la classe 
	 * @param cpt  index de l'attribut à masquer ou à afficher
	 * @param masque {@code true} si on masque l'attribut
	*/
	public void    setAttributMasque ( String nomClasse, int cpt, boolean masque ) { this.diag.getClasse(nomClasse).setAttributMasque(cpt, masque); }
	
	
	/** 
	 * active ou desactive l'affichage d'une méthode
	 * @param nomClasse nom de la classe 
	 * @param cpt  index de la méthode à masquer ou à afficher
	 * @param masque {@code true} si on masque la methode
	*/
	public void    setMethodeMasquee ( String nomClasse, int cpt, boolean masque ) { this.diag.getClasse(nomClasse).setMethodeMasquee(cpt, masque); }

	/** @return {@code true} si l'attribut est masqué */
	public boolean estAttributMasque ( String nomClasse, int cpt ) { return this.diag.getClasse(nomClasse).estAttributMasque(cpt); }
	
	/** @return {@code true} si la méthode est masqué */
	public boolean estMethodeMasquee ( String nomClasse, int cpt ) { return this.diag.getClasse(nomClasse).estMethodeMasquee(cpt); }
	
	/** appelle la méthode pour modifier ou ajouter un attribut au diagramme */
	public String changerAttribut ( String nomClasse, Integer index, String nom, String type, String mult, String v, boolean statique, boolean constante )
	{
		return this.diag.changerAttribut( nomClasse , index , nom , type , mult , v , statique , constante );
	}

	/** appelle la méthode pour modifier ou ajouter une méthode du diagramme */
	public String changerMethode ( String nomClasse, Integer index, String nom, String retour, String v, boolean statique, boolean abstraite, String[][] tabParam )
	{
		return this.diag.changerMethode( nomClasse , index , nom , retour , v , statique , abstraite , tabParam );
	}

	/**
	 * retire l'attribut de la classe mis en paramètre
	 * @param nomClasse nom de la classe
	 * @param cpt index de l'attribut à supprimer
	 */
	public void retirerAttribut ( String nomClasse, int cpt ) { this.diag.getClasse(nomClasse).retirerAttribut(cpt); this.majIHM(); }
	
	
	/**
	 * retire la méthode de la classe mis en paramètre
	 * @param nomClasse nom de la classe
	 * @param cpt index de la méthode à supprimer
	 */
	public void retirerMethode  ( String nomClasse, int cpt ) { this.diag.getClasse(nomClasse).retirerMethode (cpt); this.majIHM(); }

	/*------------------------------------- */
	/*   Liens                              */
	/*------------------------------------- */

	/** @return le nombre de relation que possède le diagramme */
	public int getNbRelations()
	{
		if ( this.diag == null )
			return 0;

		return this.diag.getAllRelations().size(); 
	}

	/** @return les informations de la relation à l'index mis en paramètre */
	public String[]      getInfosRelation  ( int index )        { return this.diag.getInfosRelation(index);      }
	
	/** @return une liste d'index de relation de la classe mis en paramètre */
	public List<Integer> getIndexRelations ( String nomClasse ) { return this.diag.getIndexRelations(nomClasse); }
	
	/** retire la relation à l'index mis en paramètre */
	public void          retirerRelation   ( int index )        { this.diag.retirerRelation(index);              }

	/** @return {@code true} si la une relation est une relation d'héritage ou d'implémentation */
	public boolean estRelationHierarchique ( int index )   { return this.diag.getAllRelations().get(index).getType().estHierarchique(); }
	
	/** @return {@code true} si la relation est une implémentation */
	public boolean estRelationPointillee   ( int index )   { return this.diag.getAllRelations().get(index).getType().estPointille   (); }
	
	/** @return {@code true} si la relation possède des multiplicités */
	public boolean aDesMultiplicites       ( String type ) { return ETypeRelation.valueOf(type).aDesMultiplicites(); }

	/** Vérifie si les liens sont autorisées ou non  */
	public String verifierLiens ( List<String[]> lstLiens , List<Integer> lstIndex , List<Integer> lstRetires )
	{
		return this.diag.verifierLiens(lstLiens , lstIndex , lstRetires);
	}

	/** ajoute ou modifie une relation à l'index mis en paramètre du diagramme */
	public boolean changerRelation ( Integer index, String type, String depart, String arrive, String multDepart, String multArrive, String roleDepart, String roleArrive, String classeAssoc )
	{
		return this.diag.changerRelation( index , type , depart , arrive , multDepart , multArrive , roleDepart , roleArrive , classeAssoc );
	}

	/*------------------------------------- */
	/*   Navigation IHM                     */
	/*------------------------------------- */

	/** Actualise la partie ihm */
	public void majIHM                  ()                   { this.ihm.majIHM()                           ;}
	
	/** Actualise l'arborescense du diagramme UML */
	public void majArboXml              ()                   { this.ihm.majArboXml()                       ;}
	
	/** Défini la classe actuellement selectionné sur la partie IHM */
	public void setNomClasseSelected    ( String name      ) { this.ihm.setNomClasseSelected(name)         ;}
	
	/** Affiche le panel pour modifier les liens dans la partie IHM */
	public void afficherEditionLiens    ()                   { this.ihm.afficherEditionLiens()             ;}
	
	/** Permet de savoir qu'elle classe est séléctionné pour ajoute un lien entre deux classes */
	public void selectionnerClasseLiens ( String nomClasse ) { this.ihm.selectionnerClasseLiens(nomClasse) ;}
	
	/** Ferme le panel édition pour afficher uniquement le diagramme UML */
	public void fermerPanelEdition      ()                   { this.ihm.fermerPanelEdition()               ;}


	/** Main permettant de lancer l'application */
	public static void main ( String[] arg )
	{
		/** Pour mettre JFileChooser et JOptionPanel en francais**/
		Locale.setDefault          (Locale.FRANCE);
		JComponent.setDefaultLocale(Locale.FRANCE);

		new Controleur();
	}
}