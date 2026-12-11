package code.vue;

import code.Controleur;

import java.util.List;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;


public class PanelArbre extends JPanel
{
	private Controleur ctrl ;
	private JTree      arbre;


	public PanelArbre( Controleur ctrl )
	{
		this.ctrl = ctrl;

		this.setLayout ( new BorderLayout());
		this.setPreferredSize( new Dimension( 180, 0 ));
		this.setBorder( BorderFactory.createTitledBorder("Arborescence"));

		/*------------------------------------- */
		/*      Création des composants         */
		/*------------------------------------- */

		this.arbre = new JTree();

		JScrollPane scroll = new JScrollPane(this.arbre);
		scroll.setBorder(null);

		/*------------------------------------- */
		/*   Positionnement des composants      */
		/*------------------------------------- */

		this.add(scroll, BorderLayout.CENTER);

		/*------------------------------------- */
		/*     Activation des composants        */
		/*------------------------------------- */

		this.arbre.addMouseListener(new GererSouris());

		this.majIhm();
	}


	//maj de arbre
	public void majIhm()
	{
		DefaultMutableTreeNode racine;

		if ( this.ctrl.getNbClasses() == 0 )
		{
			racine = new DefaultMutableTreeNode("Aucun diagramme");
		}
		else
		{
			racine = new DefaultMutableTreeNode(this.ctrl.getNomDiagramme());

			for ( String nomClasse : this.ctrl.getNomClasse() )
			{
				DefaultMutableTreeNode noeudClasse = new DefaultMutableTreeNode(nomClasse);

				this.ajouterDossier(noeudClasse, "Attributs", this.ctrl.getTousLesAttributs (nomClasse));
				this.ajouterDossier(noeudClasse, "Méthodes" , this.ctrl.getToutesLesMethodes(nomClasse));

				racine.add(noeudClasse);
			}
		}

		this.arbre.setModel(new DefaultTreeModel(racine));
	}


	private void ajouterDossier( DefaultMutableTreeNode noeudClasse , String titre , List<String> lstMembres )
	{
		if ( lstMembres.isEmpty() ) return;

		DefaultMutableTreeNode dossier = new DefaultMutableTreeNode(titre);

		for (String membre : lstMembres)
			dossier.add(new DefaultMutableTreeNode(membre));

		noeudClasse.add(dossier);
	}


	private class GererSouris extends MouseAdapter
	{
		public void mousePressed(MouseEvent e)
		{
			TreePath chemin = PanelArbre.this.arbre.getPathForLocation(e.getX(), e.getY());

			// si clic dans le vide / racine
			if ( chemin == null || chemin.getPathCount() < 2 ) { return ;}

			// La classe est toujours le 2e élément du chemin 
			String nomClasse = chemin.getPathComponent(1).toString();

			PanelArbre.this.ctrl.setNomClasseSelected(nomClasse);
		}
	}
}