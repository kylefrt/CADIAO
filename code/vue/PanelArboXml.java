package code.vue;

import code.Controleur;

import java.util.List;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.Font;
import java.awt.Dimension;

import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;


public class PanelArboXml extends JPanel implements ActionListener
{
	private Controleur ctrl ;
	private JTree      arbre;

	private JButton btnXML ;
	private JButton btnArbre;
	
	private JPanel  panelBtn   ;
	private JTextArea   txtXml    ;
	private JScrollPane scroll ;
	private JScrollPane scrollXml ;


	public PanelArboXml ( Controleur ctrl )
	{
		this.ctrl = ctrl;

		this.setLayout ( new BorderLayout());
		this.setPreferredSize( new Dimension( 280, 0 ));
		this.setBorder( BorderFactory.createTitledBorder("Afficher ( Arborescence / XML )"));

		/*------------------------------------- */
		/*      Création des composants         */
		/*------------------------------------- */
		this.arbre = new JTree();

		// apparence de l'arbres par default 
		DefaultTreeCellRenderer rendu = new DefaultTreeCellRenderer();
		rendu.setLeafIcon  (null);
		rendu.setOpenIcon  (null);
		rendu.setClosedIcon(null);
		
		this.arbre.setCellRenderer(rendu);
		this.arbre.putClientProperty("JTree.lineStyle", "None");
		

		
		this.btnArbre = new JButton("Arborescence") ; ; 
		this.btnXML   = new JButton("XML");
		this.panelBtn = new JPanel(new GridLayout(1,2 , 10 , 25  )) ;

		//texte
		this.txtXml = new JTextArea();
		this.txtXml.setEditable(false);
		this.txtXml.setTabSize(4);
		this.txtXml.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));

		this.scroll = new JScrollPane(this.arbre);
		this.scroll.setBorder(null);

		this.scrollXml = new JScrollPane(this.txtXml);
		this.scrollXml.setBorder(null);


		
		this.btnArbre.setEnabled(true);
		this.btnArbre.setEnabled(false);

		/*------------------------------------- */
		/*   Positionnement des composants      */
		/*------------------------------------- */
		this.panelBtn.add(this.btnXML) ; 
		this.panelBtn.add(this.btnArbre);
		this.add(scroll, BorderLayout.CENTER);
		this.add(this.panelBtn, BorderLayout.NORTH);
	 

		/*------------------------------------- */
		/*     Activation des composants        */
		/*------------------------------------- */

 		this.arbre.addMouseListener(new GererSouris());

		this.btnArbre.addActionListener(this) ; 
		this.btnXML.addActionListener(this) ; 
		this.majIhmArbo();
	}

	public void actionPerformed ( ActionEvent e )
	{
		if (e.getSource() == this.btnArbre)
		{
			this.btnXML  .setEnabled(true);
			this.btnArbre.setEnabled(false);
			
			this.remove(this.scrollXml);
			this.add   (this.scroll, BorderLayout.CENTER);

		}
		if (e.getSource() == this.btnXML)
		{
			this.btnXML  .setEnabled(false);
			this.btnArbre.setEnabled(true);

			this.remove(this.scroll); 
			this.add   (this.scrollXml, BorderLayout.CENTER);
			
		}

		this.revalidate();
		this.repaint();
 
	}

	public void majIhm()
	{
		this.majIhmArbo();
		this.majIhmXml();
	}

	//maj de arbre
	public void majIhmArbo()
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

		this.revalidate();   // recalcule la mise en page
		this.repaint();      // redessine le panel
	}

	public void majIhmXml()
	{
		this.txtXml.setText(this.ctrl.getTexteXml());
		this.txtXml.setCaretPosition(0); 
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
			TreePath chemin = PanelArboXml.this.arbre.getPathForLocation(e.getX(), e.getY());

			// si clic dans le vide / racine
			if ( chemin == null || chemin.getPathCount() < 2 ) { return ;}

			// La classe est toujours le 2e élément du chemin 
			String nomClasse = chemin.getPathComponent(1).toString();

			PanelArboXml.this.ctrl.setNomClasseSelected(nomClasse);
		}
	}
}