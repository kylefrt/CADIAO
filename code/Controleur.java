package code;

import code.vue.FrameUML;
import code.metier.Diagramme;
import code.metier.EVisibilite;
import code.metier.Methode;
import code.metier.Attribut;
import code.metier.Classe;
import code.metier.LectureXml;
import code.metier.Parametre;
import code.metier.EStereotype;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import javax.swing.JOptionPane;


public class Controleur
{
	private FrameUML   ihm    ;
	private Diagramme  diag   ;
	private File       file   ;
	private List<Classe>    lstClasse ;


	public Controleur()
	{

		this.lstClasse = new ArrayList<Classe>(); 
		
		this.file      = null;
		this.diag      = null;
		
		this.ihm       = new FrameUML(this)   ;
	}

	public File getFile(){return this.file;}

	public int getNbClasses           () 
	{ 
		if ( this.diag == null )
			return 0;

		return this.diag.getNbClasses()    ;
	}


	public String getUml()
	{
		if ( this.diag != null )
			return this.diag.toUml();

		return null;
	}

	//Retourne la liste de tout les nom de classe
	public List<String> getNomClasse      () 
	{ 
		List<String> lstNom = new ArrayList<String>();

		for(Classe classe : this.lstClasse)
		{
			lstNom.add(classe.getNom());
		}
		
		return lstNom;
	}

	public String getTitreClasse      (String nomClasse) 
	{ 
		String titre = "";

		for(Classe classe : this.lstClasse)
		{
			if(classe.getNom().equals(nomClasse))
			{
				titre = classe.toString();
			}

		}
		
		return titre;
	}



	//Retourne le contenu du fichier xml ouvert
	public String getTexteXml()
	{
		if ( this.file == null || this.diag == null )
			return "Aucun fichier ouvert";

		try
		{
			return Files.readString(this.file.toPath());
		}
		catch ( IOException e )
		{
			return "Impossible de lire le fichier";
		}
	}

	//Retourne la liste de tout les attributs d'une classe
	public List<String> getNomAttribut    (String nomClasse) 
	{ 
		List<String> lstAttributs = new ArrayList<String>();

		for(Classe classe : this.lstClasse)
		{
			if(classe.getNom().equals(nomClasse))
			{
				for(Attribut attribut : classe.getAttributs())
					if (!attribut.estMasquer())
						lstAttributs.add(attribut.toString());
			}
				
		}
		
		return lstAttributs;
	}

	//Retourne la liste de toutes les méthodes d'une classe
	public List<String> getNomMethode    (String nomClasse) 
	{ 
		List<String> lstMethodes = new ArrayList<String>();

		for(Classe classe : lstClasse)
		{
			if(classe.getNom().equals(nomClasse))
			{
				for(Methode methode : classe.getMethodes())
					if (!methode.estMasquer())
						lstMethodes.add(methode.toString());
			}
				
		}
		
		return lstMethodes;
	}


	public String[] getInfosAttribut ( String nomClasse, int index)
	{
		for ( Classe classe : this.lstClasse )
		{
			if ( classe.getNom().equals(nomClasse))
			{
				Attribut attribut = classe.getAttributs().get(index);

				return new String[] {	attribut.getNom(),
										attribut.getType(),
										attribut.getMultAttribut(),
										attribut.getVisibilite().getNom(),
										String.valueOf(attribut.estConstante()),
										String.valueOf(attribut.estStatique())
									};
			}
		}

		return null;
	}


	public String[] getInfosMethodes ( String nomClasse, int index)
	{
		for ( Classe classe : this.lstClasse )
		{
			if ( classe.getNom().equals(nomClasse))
			{
				
				Methode methode = classe.getMethodes().get(index);

				return new String[] {	methode.getNom(),
										methode.getRetour(),
										methode.getVisibilite().getNom(),
										String.valueOf(methode.estAbstraite()),
										String.valueOf(methode.estStatique()),
									};
			}
		}

		return null;
	}

	public String[] getInfosClasse ( String nomClasse )
	{
		if ( this.diag == null || this.diag.getClasse(nomClasse) == null )
			return null;

		Classe classe = this.diag.getClasse(nomClasse);

		return new String[] {	classe.getNom(),
								classe.getVisibilite().getNom(),
								classe.getStereotype().getNom()
							};
	}

	//Modifie le nom, la visibilité et le stéréotype d'une classe
	//Retourne false si le nom est vide ou déjà pris par une autre classe
	public boolean modifierClasse ( String nomClasse, String nom, String visibilite, String stereotype )
	{
		Classe classe = this.diag.getClasse(nomClasse);
		Classe autre  = this.diag.getClasse(nom);

		if ( classe == null || nom.isEmpty() || ( autre != null && autre != classe ) )
			return false;

		classe.setNom(nom);
		classe.setVisibilite(this.convertirVisibilite(visibilite));
		classe.setStereotype(EStereotype.valueOf(stereotype));

		return true;
	}

	//Crée une nouvelle classe et l'ouvre dans le panel d'édition
	public void ajouterClasse()
	{
		if ( this.diag == null )
		{
			this.diag      = new Diagramme("Nouveau diagramme");
			this.lstClasse = this.diag.getAllClasse();
		}

		String nom = "NouvelleClasse";
		int    cpt = 2;

		while ( this.diag.getClasse(nom) != null )
		{
			nom = "NouvelleClasse" + cpt;
			cpt++;
		}

		// Décalée à chaque ajout pour ne pas empiler les classes au même endroit
		int pos = 20 + 30 * this.diag.getNbClasses();

		this.diag.ajouterClasse(new Classe(nom, pos, pos));

		this.ihm.setNomClasseSelected(nom);
		this.majIHM();
	}


	public void supprimerClasse( String name )
	{
		Classe classeASupprimer = null;
		
		for ( Classe c : this.diag.getAllClasse())
		{
			if ( c.getNom().equals( name ))
			{
				classeASupprimer = c;
				break;
			}
		}

		if ( classeASupprimer != null )
		{
			this.diag.supprimerClasse(classeASupprimer);
			this.majIHM();
		}
	}


	public String[][] getParametreMethode(String nomClasse, int indexMethode)
	{
		for (Classe classe : this.lstClasse)
		{
			if (classe.getNom().equals(nomClasse))
			{
				if (indexMethode < 0 || indexMethode >= classe.getMethodes().size())
					return null;

				Methode methode = classe.getMethodes().get(indexMethode);

				List<Parametre> lstParam = methode.getParametres();

				String[][] tabParam = new String[lstParam.size()][2];

				for (int i = 0; i < lstParam.size(); i++)
				{
					Parametre p = lstParam.get(i);

					tabParam[i][0] = p.getNom();
					tabParam[i][1] = p.getType();
				}

				return tabParam;
			}
		}

		return null;
	}




	public void changerAttribut ( String nomClasse, Integer index, String nom, String type, String multiplicite, String v, Boolean statique, Boolean constante )
	{
		List<Attribut> temp = new ArrayList<Attribut>();
			
		for ( Classe c : this.diag.getAllClasse() )
		{
			if ( c.getNom().equals(nomClasse))
			{
				List<Attribut> lstActuelle = this.diag.getClasse(nomClasse).getAttributs();	

				Attribut a = new Attribut( type, constante, nom, this.convertirVisibilite(v), statique, false );

				if ( multiplicite != null )
					a.setMultiplicite(multiplicite);

				if ( index != null )
				{
					for ( int cpt = 0; cpt < lstActuelle.size(); cpt ++)
					{
						if ( cpt == index )
							temp.add(a);
						else
							temp.add( lstActuelle.get(cpt));	
					}
				}
				else
				{
					for ( int cpt = 0; cpt < lstActuelle.size(); cpt ++)
							temp.add( lstActuelle.get(cpt));	

					temp.add(a);
				}
						

				this.diag.getClasse(nomClasse).setLstAttributs( temp );		
			}
		}

	}


	public void changerMethode ( String nomClasse, Integer index, String nom, String retour, String v, Boolean statique, Boolean abstraite, String[][] tabParam )
	{
		List<Methode> temp = new ArrayList<Methode>();
			
		for ( Classe c : this.diag.getAllClasse() )
		{
			if ( c.getNom().equals(nomClasse))
			{
				List<Methode> lstActuelle = this.diag.getClasse(nomClasse).getMethodes();	

				Methode m = new Methode( retour, abstraite, nom, this.convertirVisibilite(v), statique, false);
				List<Parametre> lstParam = new ArrayList<Parametre>();

				if ( tabParam != null )
				{
					for (int lig = 0; lig < tabParam.length; lig++)
						lstParam.add(new Parametre(tabParam[lig][0], tabParam[lig][1]));
				}
				
				
				if ( lstParam != null )
					m.setParam(lstParam);
					

				if ( index != null )
				{
					for ( int cpt = 0; cpt < lstActuelle.size(); cpt ++)
					{
						if ( cpt == index )
							temp.add(m);
						else
							temp.add( lstActuelle.get(cpt));	
					}
				}
				else
				{
					for ( int cpt = 0; cpt < lstActuelle.size(); cpt ++)
							temp.add( lstActuelle.get(cpt));	

					temp.add(m);
				}
						

				this.diag.getClasse(nomClasse).setMethodes(temp);
			}
		}

	}


	public double getPosX    (String nomClasse) 
	{ 
		double posX = 0;

		for(Classe classe : lstClasse)
		{
			if(classe.getNom().equals(nomClasse))
			{
				posX = classe.getX();
			}
				
		}	
		return posX;
	}

	public double getPosY    (String nomClasse) 
	{ 
		double posY = 0;

		for(Classe classe : lstClasse)
		{
			if(classe.getNom().equals(nomClasse))
			{
				posY = classe.getY();
			}
				
		}	
		return posY;
	}

	//Replace automatiquement toutes les classes pour limiter les croisements de liens
	public void organiserAutomatiquement()
	{
		if ( this.diag == null || this.lstClasse.isEmpty() )
			return;

		this.ihm.organiserAutomatiquement();
	}

	//Méthode pour deplacer les classe a la souris 
	public void deplacerClasse(String nom, double dx, double dy)
	{
		Classe c = this.diag.getClasse(nom);
		if (c != null)
			c.deplacer(Math.max(0, c.getX() + dx), Math.max(0, c.getY() + dy));
	}

	public int getNbRelations()
	{
		if ( this.diag == null ) return 0;
		return this.diag.getAllRelations().size();
	}

	public String getRelationDepart(int index)
	{
		if ( this.diag == null )
			return "";

		return this.diag.getAllRelations().get(index).getDepart().getNom();
	}

	public String getRelationArrivee(int index)
	{
		if ( this.diag == null )
			return "";

		return this.diag.getAllRelations().get(index).getArrive().getNom();
	}

	public String getRelationClassAssoc(int index)
	{
		if (this.diag.getAllRelations().get(index).getClassAssoc() == null)
			return null;

		if ( this.diag.getAllRelations().get(index).getClassAssoc() == null )
			return null;

		return this.diag.getAllRelations().get(index).getClassAssoc().getNom();
	}

	public String getRelationType(int index)
	{
		if ( this.diag == null )
			return null;
		
		return this.diag.getAllRelations().get(index).getType().name();
	}

	public String getRelationMultDepart(int index)
	{
		if ( this.diag == null )
			return "";
		
		return this.diag.getAllRelations().get(index).getMultDepart();
	}

	public String getRelationMultArrive(int index)
	{
		if ( this.diag == null )
			return "";
		
		return this.diag.getAllRelations().get(index).getMultArrive();
	}

	// Mémorise simplement le fichier
	public void definirFile(String url)
	{
		this.file = new File(url);
	}

	// Charge un diagramme depuis un fichier
	public void ouvrirFile(String url)
	{
		this.file = new File(url);

		try
		{
			Diagramme d = new LectureXml().charger(this.file);

			if (d == null)
			{
				JOptionPane.showMessageDialog(this.ihm,	"Le fichier doit être un .xml", "Erreur de chargement", JOptionPane.ERROR_MESSAGE);
				return;
			}

			this.diag = d;
			this.lstClasse = this.diag.getAllClasse();
			this.ihm.majIHM();
		}
		catch (Exception e)
		{
			JOptionPane.showMessageDialog( this.ihm, "Erreur lors du chargement du fichier", "Erreur", JOptionPane.ERROR_MESSAGE );
		}
	}

	public void setNomClasseSelected ( String name )
	{
		this.ihm.setNomClasseSelected( name );
	}


	//Actualisation de l'affichage
	public void majIHM()
	{
		this.ihm.majIHM();
	}

	//Retourne tous les attributs d'une classe (masqués compris)
	public List<String> getTousLesAttributs(String nomClasse)
	{
		List<String> lstAttributs = new ArrayList<String>();

		for (Classe classe : this.lstClasse)
			if (classe.getNom().equals(nomClasse))
				for (Attribut attribut : classe.getAttributs())
					lstAttributs.add(attribut.toString());

		return lstAttributs;
	}

	//Retourne toutes les méthodes d'une classe (masquées comprises)
	public List<String> getToutesLesMethodes(String nomClasse)
	{
		List<String> lstMethodes = new ArrayList<String>();

		for (Classe classe : this.lstClasse)
			if (classe.getNom().equals(nomClasse))
				for (Methode methode : classe.getMethodes())
					lstMethodes.add(methode.toString());

		return lstMethodes;
	}

	public String getNomDiagramme ()
	{
		if ( this.diag == null ) { return "" ;}

		return this.diag.getNom();
	}

	public boolean estAttributMasque(String nomClasse, int cpt)
	{
		return this.diag.getClasse(nomClasse).getAttributs().get(cpt).estMasquer();
	}

	public boolean estMethodeMasquee(String nomClasse, int cpt)
	{
		return this.diag.getClasse(nomClasse).getMethodes().get(cpt).estMasquer();
	}

	public void setAttributMasque(String nomClasse, int cpt, boolean masque)
	{
		this.diag.getClasse(nomClasse).getAttributs().get(cpt).setMasquer(masque);
	}

	public void setMethodeMasquee(String nomClasse, int cpt, boolean masque)
	{
		this.diag.getClasse(nomClasse).getMethodes().get(cpt).setMasquer(masque);
	}

	//Retire l'attribut n°cpt de la classe, puis met à jour l'affichage
	public void retirerAttribut(String nomClasse, int cpt)
	{
		this.diag.getClasse(nomClasse).retirerAttribut(cpt);
		this.majIHM();
	}

	//Retire la méthode n°cpt de la classe, puis met à jour l'affichage
	public void retirerMethode(String nomClasse, int cpt)
	{
		this.diag.getClasse(nomClasse).retirerMethode(cpt);
		this.majIHM();
	}
	private EVisibilite convertirVisibilite(String valeur)
	{
		switch (valeur.toLowerCase())
		{
			case "private":
				return EVisibilite.PRIVATE;
			case "protected":
				return EVisibilite.PROTECTED;
			case "package":
				return EVisibilite.PACKAGE;
			default:
				return EVisibilite.PUBLIC;
		}
	}

	//Methode quand ont appuie sur reinitialiser 
	//Recharge le fichier XML d'origine : annule toutes les modifications
	public void reinitialiser()
	{
		if ( this.file == null )
			return;   // aucun fichier ouvert

		this.ouvrirFile( this.file.getAbsolutePath());   // relit le fichier depuis le disque
		this.ihm.setNomClasseSelected( null );         // vide le panel d'édition

	}

	public void fermerPanelEdition ()
	{
		this.ihm.fermerPanelEdition();
	}

	public static void main(String[] arg)
	{
		new Controleur();
	}
}