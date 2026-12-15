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
import code.metier.ETypeRelation;
import code.metier.Relation;

import java.util.ArrayList;
import java.util.List;
import java.io.File;

import javax.swing.JOptionPane;


public class Controleur
{
	private FrameUML   ihm    ;
	private Diagramme  diag   ;
	private File       file   ;

	public Controleur()
	{ 
		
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

		if ( this.diag == null ) { return lstNom ;}

		for( Classe classe : this.diag.getAllClasse() )
		{
			lstNom.add(classe.getNom());
		}
		
		return lstNom;
	}

	public String getTitreClasse      (String nomClasse) 
	{ 
		String titre = "";

		for(Classe classe : this.diag.getAllClasse())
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

		return this.getUml();
	}

	//Retourne la liste de tout les attributs d'une classe
	public List<String> getNomAttribut    (String nomClasse) 
	{ 
		List<String> lstAttributs = new ArrayList<String>();

		for(Classe classe : this.diag.getAllClasse())
		{
			if(classe.getNom().equals(nomClasse))
			{
				for(Attribut attribut : classe.getAttributs())
					if ( !attribut.estMasquer() ) { lstAttributs.add(attribut.toString()) ;}
			}
				
		}
		
		return lstAttributs;
	}

	//Retourne la liste de toutes les méthodes d'une classe
	public List<String> getNomMethode    (String nomClasse) 
	{ 
		List<String> lstMethodes = new ArrayList<String>();

		for( Classe classe : this.diag.getAllClasse() )
		{
			if( classe.getNom().equals(nomClasse) )
			{
				for( Methode methode : classe.getMethodes() )
					if (!methode.estMasquer()) { lstMethodes.add(methode.toString()) ;}
			}
				
		}
		
		return lstMethodes;
	}


	public String[] getInfosAttribut ( String nomClasse, int index)
	{
		for ( Classe classe : this.diag.getAllClasse() )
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
		for ( Classe classe : this.diag.getAllClasse() )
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

		if ( classe == null || !this.estIdentifiant(nom) || ( autre != null && autre != classe ) ) { return false ;}

		classe.setNom(nom);
		classe.setVisibilite(this.convertirVisibilite(visibilite));
		classe.setStereotype(EStereotype.valueOf(stereotype));

		return true;
	}

	//Crée une nouvelle classe et l'ouvre dans le panel d'édition
	public void ajouterClasse()
	{
		if ( this.diag == null ) { return;} 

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

	public void organiserAutomatiquement()
	{
		if ( this.diag == null )
			return;

		this.diag.organiser(this.ihm.getTaillesClasses());
		this.majIHM();
	}

	public String[][] getParametreMethode(String nomClasse, int indexMethode)
	{
		for (Classe classe : this.diag.getAllClasse())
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




	public boolean changerAttribut ( String nomClasse, Integer index, String nom, String type, String multiplicite, String v, Boolean statique, Boolean constante )
	{
		// Refuse si un autre attribut de la classe porte déjà ce nom
		List<Attribut> lstAttributs = this.diag.getClasse(nomClasse).getAttributs();
		for ( int cpt = 0; cpt < lstAttributs.size(); cpt++ )
			if ( (index == null || cpt != index) && lstAttributs.get(cpt).getNom().equals(nom) )
				return false;
		List<Attribut> temp = new ArrayList<Attribut>();
			
		for ( Classe c : this.diag.getAllClasse() )
		{
			if ( c.getNom().equals(nomClasse))
			{
				List<Attribut> lstActuelle = this.diag.getClasse(nomClasse).getAttributs();	

				Attribut a = new Attribut( type, constante, nom, this.convertirVisibilite(v), statique, false );

				if ( multiplicite != null )
					a.setMultiplicite(multiplicite);

				if ( index != null ) { a.setMasquer(lstActuelle.get(index).estMasquer()); }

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
		return true;

	}


	public boolean changerMethode ( String nomClasse, Integer index, String nom, String retour, String v, Boolean statique, Boolean abstraite, String[][] tabParam )
	{
		if ( tabParam == null ) { tabParam = new String[0][2]; }

		// Refuse deux paramètres du même nom
		for ( int i = 0; i < tabParam.length; i++ )
			for ( int j = i + 1; j < tabParam.length; j++ )
				if ( tabParam[i][0].equals(tabParam[j][0]) )
					return false;

		// Refuse si une autre méthode a la même signature ( même nom + mêmes types de paramètres )
		List<Methode> lstMethodes = this.diag.getClasse(nomClasse).getMethodes();
		for ( int cpt = 0; cpt < lstMethodes.size(); cpt++ )
		{
			List<Parametre> lstParamAutre = lstMethodes.get(cpt).getParametres();

			if ( (index == null || cpt != index) && lstMethodes.get(cpt).getNom().equals(nom) && lstParamAutre.size() == tabParam.length )
			{
				boolean memesTypes = true;
				for ( int p = 0; p < tabParam.length; p++ )
					if ( !lstParamAutre.get(p).getType().equals(tabParam[p][1]) )
						memesTypes = false;

				if ( memesTypes )
					return false;
			}
		}
		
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
						lstParam.add(new Parametre(tabParam[lig][1], tabParam[lig][0]));   // Parametre(type, nom)
				}
				
				
				if ( lstParam != null ) { m.setParam(lstParam);}
				
				if ( index != null ) { m.setMasquer(lstActuelle.get(index).estMasquer()); }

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
		
		return true;

	}


	public double getPosX    (String nomClasse) 
	{ 
		double posX = 0;

		for(Classe classe : this.diag.getAllClasse())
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

		for(Classe classe : this.diag.getAllClasse())
		{
			if(classe.getNom().equals(nomClasse))
			{
				posY = classe.getY();
			}
				
		}	
		return posY;
	}

	//Méthode pour deplacer les classe a la souris 
	public void deplacerClasse(String nom, double dx, double dy)
	{
		Classe c = this.diag.getClasse(nom);

		if (c != null) { c.deplacer(Math.max(0, c.getX() + dx), Math.max(0, c.getY() + dy));}
	}

	public int getNbRelations()
	{
		if ( this.diag == null ) { return 0 ;}

		return this.diag.getAllRelations().size();
	}

	public String getRelationDepart(int index)
	{
		if ( this.diag == null ) { return "";}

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

	/*------------------------------------- */
	/*        Édition des liens             */
	/*------------------------------------- */
 
	//Retourne les index ( dans le diagramme ) des relations où la classe est au départ ou à l'arrivée
	public List<Integer> getIndexRelations ( String nomClasse )
	{
		List<Integer> lstIndex = new ArrayList<Integer>();
 
		if ( this.diag == null )
			return lstIndex;
 
		List<Relation> lstRelations = this.diag.getAllRelations();
 
		for ( int cpt = 0; cpt < lstRelations.size(); cpt++ )
		{
			Relation r = lstRelations.get(cpt);
 
			if ( r.getDepart().getNom().equals(nomClasse) || r.getArrive().getNom().equals(nomClasse) )
				lstIndex.add(cpt);
		}
 
		return lstIndex;
	}
 
	//Retourne { type, départ, arrivée, multDépart, multArrivée, rôleDépart, rôleArrivée, classeAssoc }
	//Les rôles et la classe d'association valent null s'ils n'existent pas
	public String[] getInfosRelation ( int index )
	{
		if ( this.diag == null || index < 0 || index >= this.diag.getAllRelations().size() )
			return null;
 
		Relation r = this.diag.getAllRelations().get(index);
 
		return new String[] {	r.getType().name(),
								r.getDepart().getNom(),
								r.getArrive().getNom(),
								r.getMultDepart(),
								r.getMultArrive(),
								r.getRoleDepart(),
								r.getRoleArrive(),
								r.getClassAssoc() == null ? null : r.getClassAssoc().getNom()
							};
	}
 
	//Crée une relation ( index == null ) ou modifie la relation n°index
	//Retourne false si les classes n'existent pas ou si les multiplicités sont vides
	public boolean changerRelation ( Integer index, String type, String depart, String arrive, String multDepart, String multArrive,
	                                 String roleDepart, String roleArrive, String classeAssoc )
	{
		if ( this.diag == null )
			return false;
 
		Classe        clsDepart = this.diag.getClasse(depart);
		Classe        clsArrive = this.diag.getClasse(arrive);
		Classe        clsAssoc  = null;
		ETypeRelation typeRel   = ETypeRelation.valueOf(type);
 
		if ( clsDepart == null || clsArrive == null )
			return false;
 
		// Seule une association a des multiplicités, des rôles et une classe d'association
		if ( typeRel != ETypeRelation.ASSOCIATION )
		{
			multDepart  = "1";
			multArrive  = "1";
			roleDepart  = null;
			roleArrive  = null;
			classeAssoc = null;
		}
 
		if ( multDepart == null || multDepart.isEmpty() || multArrive == null || multArrive.isEmpty() )
			return false;
 
		if ( classeAssoc != null )
		{
			clsAssoc = this.diag.getClasse(classeAssoc);
 
			if ( clsAssoc == null || clsAssoc == clsDepart || clsAssoc == clsArrive )
				return false;
		}
 
		Relation r;
 
		if ( index == null )
		{
			r = new Relation(typeRel, clsDepart, clsArrive, multDepart, multArrive);
			this.diag.ajouterRelation(r);
		}
		else
		{
			r = this.diag.getAllRelations().get(index);
			r.setType       (typeRel   );
			r.setDepart     (clsDepart );
			r.setArrive     (clsArrive );
			r.setMultiDepart(multDepart);
			r.setMultiArrive(multArrive);
		}
 
		r.setRoleDepart(roleDepart);
		r.setRoleArrive(roleArrive);
		r.setClassAssoc(clsAssoc  );
 
		return true;
	}
 
	public boolean estMemeLien ( String type1, String depart1, String arrive1, String type2, String depart2, String arrive2 )
	{
		if ( !type1.equals(type2) )
			return false;

		if ( depart1.equals(depart2) && arrive1.equals(arrive2) )
			return true;

		return type1.equals("ASSOCIATION") && depart1.equals(arrive2) && arrive1.equals(depart2);
	}

	public boolean existeRelation ( String type, String depart, String arrive, List<Integer> lstIgnores )
	{
		if ( this.diag == null )
			return false;

		List<Relation> lstRelations = this.diag.getAllRelations();

		for ( int cpt = 0; cpt < lstRelations.size(); cpt++ )
		{
			if ( lstIgnores.contains(cpt) )
				continue;

			Relation r = lstRelations.get(cpt);

			if ( this.estMemeLien(type, depart, arrive, r.getType().name(), r.getDepart().getNom(), r.getArrive().getNom()) )
				return true;
		}

		return false;
	}


	//Retire la relation n°index du diagramme
	public void retirerRelation ( int index )
	{
		if ( this.diag == null || index < 0 || index >= this.diag.getAllRelations().size() )
			return;
 
		this.diag.retirerRelation(this.diag.getAllRelations().get(index));
	}
 
	//Ouvre le panel d'édition en mode « liens »
	public void afficherEditionLiens ()
	{
		this.ihm.afficherEditionLiens();
	}

	//Sélectionne une classe dans le diagramme sans quitter le mode « liens »
	public void selectionnerClasseLiens ( String nomClasse )
	{
		this.ihm.selectionnerClasseLiens(nomClasse);
	}

	public boolean estDiagrammeOuvert() { return this.diag != null; }


	// Mémorise simplement le fichier
	public void definirFile(String url)
	{
		this.file = new File(url);
	}

	// Charge un diagramme depuis un fichier
	// Charge un diagramme depuis un fichier
	public void ouvrirFile(String url)
	{
		try
		{
			Diagramme d = new LectureXml().charger(new File(url));

			if (d == null)
			{
				JOptionPane.showMessageDialog(this.ihm, "Impossible de lire le fichier :\nXML mal écrit ou cadiao.dtd absente du dossier", "Erreur de chargement", JOptionPane.ERROR_MESSAGE);
				return;
			}

			this.file      = new File(url);   // seulement si le chargement a marché
			this.diag      = d;
			this.ihm.majIHM();
		}
		catch (Exception e)
		{
			JOptionPane.showMessageDialog(this.ihm, "Erreur lors du chargement du fichier", "Erreur", JOptionPane.ERROR_MESSAGE);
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

		for (Classe classe : this.diag.getAllClasse())
			if (classe.getNom().equals(nomClasse))
				for (Attribut attribut : classe.getAttributs())
					lstAttributs.add(attribut.toString());

		return lstAttributs;
	}

	//Retourne toutes les méthodes d'une classe (masquées comprises)
	public List<String> getToutesLesMethodes(String nomClasse)
	{
		List<String> lstMethodes = new ArrayList<String>();

		for (Classe classe : this.diag.getAllClasse())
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

	//true si le texte est un identifiant Java ( lettre ou _ puis lettres, chiffres, _ )
	public boolean estIdentifiant ( String texte )
	{
		if ( texte == null || texte.isEmpty() || !Character.isJavaIdentifierStart(texte.charAt(0)) )
			return false;

		for ( int cpt = 1; cpt < texte.length(); cpt++ )
			if ( !Character.isJavaIdentifierPart(texte.charAt(cpt)) )
				return false;

		return true;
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
		this.ihm.reinitialiser();         // vide le panel d'édition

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