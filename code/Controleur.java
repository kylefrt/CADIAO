package code;

import code.vue.FrameUML;

import code.metier.Diagramme;
import code.metier.Classe;
import code.metier.EcritureXml;
import code.metier.EVisibilite;
import code.metier.EStereotype;
import code.metier.ETypeRelation;
import code.metier.FichierUml;

import java.util.ArrayList;
import java.util.List;
import java.io.File;

public class Controleur
{
	private FrameUML   ihm    ;
	private FichierUml fichier;   // fichier XML ouvert ( lecture, écriture, modifications )
	private Diagramme  diag   ;   // diagramme du fichier ouvert ( null si aucun )

	
	public Controleur()
	{
		this.fichier = new FichierUml();
		this.diag    = null;

		this.ihm     = new FrameUML(this);
	}

	/*------------------------------------- */
	/*   Fichier                            */
	/*------------------------------------- */

	public File    getFile            () { return this.fichier.getFile(); }
	public boolean estDiagrammeOuvert () { return this.diag != null; }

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


	public boolean estModifie () { return this.fichier.estModifie(); }
	
	/* Charge un diagramme : retourne null si tout va bien, sinon le message d'erreur */
	public String ouvrirFile ( String url )
	{
		String erreur ;


		erreur = this.fichier.ouvrir(url);

		if ( erreur == null ) this.afficherDiagramme();

		return erreur;
	}

	/* Enregistre dans le fichier url ( null : le fichier courant ) */
	public String enregistrer ( String url ) { return this.fichier.enregistrer(url); }

	public void reinitialiser ()
	{
		if ( this.fichier.reinitialiser() == null ) this.afficherDiagramme();
	}

	/* Le diagramme du fichier remplace celui affiché */
	private void afficherDiagramme ()
	{
		this.diag = this.fichier.getDiagramme();

		this.ihm.fermerPanelEdition();
		this.majIHM();
	}
	

	/*------------------------------------- */
	/*   Classes                            */
	/*------------------------------------- */

	public int getNbClasses    () 
	{
		if ( this.diag == null ) return 0 ;

		return this.diag.getNbClasses() ;
	}
	
	public String getNomDiagramme () 
	{ 
		if ( this.diag == null )   return "";

		return this.diag.getNom();
	}

	public List<String> getNomClasse ()
	{
		if ( this.diag == null )
			return new ArrayList<String>();

		return this.diag.getNomsClasses(false);
	}
	
	public List<String> getNomClasseVisibles ()
	{
		if ( this.diag == null )
			return new ArrayList<String>();

		return this.diag.getNomsClasses(true);
	}


	public String getTitreClasse ( String nomClasse ) { return this.diag.getClasse(nomClasse).toString(); }
	public double getPosX        ( String nomClasse ) { return this.diag.getClasse(nomClasse).getX();      }
	public double getPosY        ( String nomClasse ) { return this.diag.getClasse(nomClasse).getY();      }

	public String[] getInfosClasse ( String nomClasse )
	{
		if ( this.diag == null ) return null;

		return this.diag.getInfosClasse(nomClasse);
	}

	public void ajouterClasse ()
	{
		if ( this.diag == null ) return;

		this.ihm.setNomClasseSelected( this.diag.creerClasse() );
		this.majIHM();
	}

	public void supprimerClasse ( String nomClasse )
	{
		this.ihm.fermerPanelEdition();
		this.diag.supprimerClasse(nomClasse);
		this.majIHM();
	}
 
	public String modifierClasse ( String nomClasse , String nom , String visibilite , String stereotype , boolean abstraite )
	{
		return this.diag.modifierClasse( nomClasse , nom , EVisibilite.convertirVisibilite(visibilite) , EStereotype.valueOf(stereotype) , abstraite);
	}

	public boolean stereotypeIncompatible ( String nomClasse, String stereotype )
	{
		return this.diag.stereotypeIncompatible( nomClasse, EStereotype.valueOf(stereotype));
	}

	public void setClasseMasquee ( String nomClasse, boolean masque ) { this.diag.getClasse(nomClasse).setMasquer(masque); }

	public void deplacerClasse ( String nom, double dx, double dy )
	{
		Classe c = this.diag.getClasse(nom);
		if ( c != null ) c.deplacer( c.getX() + dx , c.getY() + dy );
	}

	public void organiserAutomatiquement ()
	{
		if ( this.diag == null ) return;

		this.diag.organiser(this.ihm.getTaillesClasses());
		this.majIHM();
	}

	/*------------------------------------- */
	/*   Attributs et méthodes              */
	/*------------------------------------- */

	public List<String> getNomAttribut       ( String nomClasse ) { return this.diag.getClasse(nomClasse).getTextesAttributs(true ) ;}
	public List<String> getTousLesAttributs  ( String nomClasse ) { return this.diag.getClasse(nomClasse).getTextesAttributs(false) ;}
	public List<String> getNomMethode        ( String nomClasse ) { return this.diag.getClasse(nomClasse).getTextesMethodes (true ) ;}
	public List<String> getToutesLesMethodes ( String nomClasse ) { return this.diag.getClasse(nomClasse).getTextesMethodes (false) ;}

	public String[]   getInfosAttribut    ( String nomClasse, int index ) { return this.diag.getClasse(nomClasse).getInfosAttribut    (index) ;}
	public String[]   getInfosMethodes    ( String nomClasse, int index ) { return this.diag.getClasse(nomClasse).getInfosMethode     (index) ;}
	public String[][] getParametreMethode ( String nomClasse, int index ) { return this.diag.getClasse(nomClasse).getParametresMethode(index) ;}

	public void    setAttributMasque ( String nomClasse, int cpt, boolean masque ) { this.diag.getClasse(nomClasse).setAttributMasque(cpt, masque); }
	public void    setMethodeMasquee ( String nomClasse, int cpt, boolean masque ) { this.diag.getClasse(nomClasse).setMethodeMasquee(cpt, masque); }

	public boolean estAttributMasque ( String nomClasse, int cpt ) { return this.diag.getClasse(nomClasse).estAttributMasque(cpt); }
	public boolean estMethodeMasquee ( String nomClasse, int cpt ) { return this.diag.getClasse(nomClasse).estMethodeMasquee(cpt); }
	
	public String changerAttribut ( String nomClasse, Integer index, String nom, String type, String mult, String v, boolean statique, boolean constante )
	{
		return this.diag.changerAttribut( nomClasse , index , nom , type , mult , v , statique , constante );
	}

	public String changerMethode ( String nomClasse, Integer index, String nom, String retour, String v, boolean statique, boolean abstraite, String[][] tabParam )
	{
		return this.diag.changerMethode( nomClasse , index , nom , retour , v , statique , abstraite , tabParam );
	}

	public void retirerAttribut ( String nomClasse, int cpt ) { this.diag.getClasse(nomClasse).retirerAttribut(cpt); this.majIHM(); }
	public void retirerMethode  ( String nomClasse, int cpt ) { this.diag.getClasse(nomClasse).retirerMethode (cpt); this.majIHM(); }

	/*------------------------------------- */
	/*   Liens                              */
	/*------------------------------------- */

	public int           getNbRelations    ()
	{
		if ( this.diag == null )
			return 0;

		return this.diag.getAllRelations().size(); 
	}

	public String[]      getInfosRelation  ( int index )        { return this.diag.getInfosRelation(index);      }
	public List<Integer> getIndexRelations ( String nomClasse ) { return this.diag.getIndexRelations(nomClasse); }
	
	public void          retirerRelation   ( int index )        { this.diag.retirerRelation(index);              }

	public boolean estRelationHierarchique ( int index )   { return this.diag.getAllRelations().get(index).getType().estHierarchique(); }
	public boolean estRelationPointillee   ( int index )   { return this.diag.getAllRelations().get(index).getType().estPointille   (); }
	public boolean aDesMultiplicites       ( String type ) { return ETypeRelation.valueOf(type).aDesMultiplicites(); }

	public String verifierLiens ( List<String[]> lstLiens , List<Integer> lstIndex , List<Integer> lstRetires )
	{
		return this.diag.verifierLiens(lstLiens , lstIndex , lstRetires);
	}

	public boolean changerRelation ( Integer index, String type, String depart, String arrive, String multDepart, String multArrive, String roleDepart, String roleArrive, String classeAssoc )
	{
		return this.diag.changerRelation( index , type , depart , arrive , multDepart , multArrive , roleDepart , roleArrive , classeAssoc );
	}

	/*------------------------------------- */
	/*   Navigation IHM                     */
	/*------------------------------------- */

	public void majIHM                  ()                   { this.ihm.majIHM()                           ;}
	public void majArboXml              ()                   { this.ihm.majArboXml()                       ;}
	public void setNomClasseSelected    ( String name      ) { this.ihm.setNomClasseSelected(name)         ;}
	public void afficherEditionLiens    ()                   { this.ihm.afficherEditionLiens()             ;}
	public void selectionnerClasseLiens ( String nomClasse ) { this.ihm.selectionnerClasseLiens(nomClasse) ;}
	public void fermerPanelEdition      ()                   { this.ihm.fermerPanelEdition()               ;}




	public static void main ( String[] arg )
	{
		new Controleur();
	}
}