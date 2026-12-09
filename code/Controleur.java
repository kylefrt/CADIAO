package code;

import code.vue.FrameUML;
import code.metier.Diagramme;
import code.metier.EVisibilite;
import code.metier.Methode;
import code.metier.Attribut;
import code.metier.Classe;
import code.metier.LectureXml;

import java.util.ArrayList;
import java.util.List;

import java.io.File;

public class Controleur
{
	private FrameUML   ihm    ;
	private Diagramme  diag   ;
	private LectureXml lXML   ;
	private List<Classe>    lstClasse ;

	public Controleur()
	{
		this.lstClasse = new ArrayList<Classe>(); 
		
		this.diag      = new LectureXml().charger( new File("documents/Bibliotheque.xml"))  ;
		
		if ( this.diag != null )
			this.lstClasse = this.diag.getAllClasse();
		
		this.ihm       = new FrameUML(this)   ;
	}

	//public int getNbAtrributs       () { return this.classe.getNbAtrributs();}
	//public int getNbMethodes        () { return this.classe.getNbMethodes() ;}
	public int getNbClasses           () { return this.diag.getNbClasses()    ;}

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

	//Retourne la liste de tout les attributs d'une classe
	public List<String> getNomAttribut    (String nomClasse) 
	{ 
		List<String> lstAttributs = new ArrayList<String>();

		for(Classe classe : lstClasse)
		{
			if(classe.getNom().equals(nomClasse))
			{
				for(Attribut attribut : classe.getAttributs())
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
					lstMethodes.add(methode.toString());
			}
				
		}
		
		return lstMethodes;
	}

	public int getPosX    (String nomClasse) 
	{ 
		Integer posX = null;

		for(Classe classe : lstClasse)
		{
			if(classe.getNom().equals(nomClasse))
			{
				posX = classe.getX();
			}
				
		}	
		return posX;
	}

	public int getPosY    (String nomClasse) 
	{ 
		Integer posY = null;

		for(Classe classe : lstClasse)
		{
			if(classe.getNom().equals(nomClasse))
			{
				posY = classe.getY();
			}
				
		}	
		return posY;
	}



	public static void main(String[] arg)
	{
		new Controleur();
	}
}