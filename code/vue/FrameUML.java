package code.vue;

import code.Controleur;

import javax.swing.JFrame;
import java.awt.Dimension;
import java.awt.Toolkit;

import javax.swing.JMenuBar;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.filechooser.FileNameExtensionFilter;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.filechooser.FileNameExtensionFilter;

import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.Desktop;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class FrameUML extends JFrame implements ActionListener
{
	private Controleur     ctrl;

	private PanelBoutons   panelBtn;
	private PanelZoom      panelZoom;
	private PanelEdition   panelEdition;
	private PanelAffichage panelAffichage;
	private boolean        estInverse;
	private boolean        estPleinEcran;

	// menu Fichier
	private JMenuItem menuiFichierOuvrir;
	private JMenuItem menuiFichierQuitter;
	// menu Affichage
	private JMenuItem menuiAffichagePleinEcran;
	private JMenuItem menuiAffichageInverserCote;
	// menu Aide
	private JMenuItem menuiAideAfficherDTD;
	private JMenuItem menuiAideAfficheRaccourcis;
	private JMenuItem menuiAideAfficherManuelUtilisateur;
	// menu Fichier
	private JMenuItem menuiFichierOuvrir;
	private JMenuItem menuiFichierQuitter;
	// menu Affichage
	private JMenuItem menuiAffichagePleinEcran;
	private JMenuItem menuiAffichageInverserCote;
	// menu Aide
	private JMenuItem menuiAideAfficherDTD;
	private JMenuItem menuiAideAfficheRaccourcis;
	private JMenuItem menuiAideAfficherManuelUtilisateur;


	public FrameUML(Controleur ctrl)
	{
		//Données 
		Dimension tailleEcran;
		int       largeur = 1000;
		int       hauteur = 700;


		//Instruction
		this.ctrl       = ctrl;
		this.estInverse = false;


		tailleEcran = Toolkit.getDefaultToolkit().getScreenSize();
		largeur     = (int) tailleEcran.getWidth();
		hauteur     = (int) tailleEcran.getHeight();

		this.setTitle("Cadiao");
		this.setSize(largeur, hauteur);
		this.setLocation(20, 20);

		/*------------------------------------- */
		/*      Création des composants         */
		/*------------------------------------- */

		// les panels
		this.panelBtn       = new PanelBoutons();
		this.panelEdition   = new PanelEdition();
		this.panelZoom      = new PanelZoom();
		this.panelAffichage = new PanelAffichage(this.ctrl);

		// le menu
		JMenuBar menuMaBarre   = new JMenuBar();
		JMenu    menuFichier   = new JMenu("Fichier");
		JMenu    menuAffichage = new JMenu("Affichage");
		JMenu    menuAide      = new JMenu("Aide");

		this.menuiFichierOuvrir  = new JMenuItem("Ouvrir");
		this.menuiFichierQuitter = new JMenuItem("Quitter");

		this.menuiAffichagePleinEcran   = new JMenuItem("Plein écran");
		this.menuiAffichageInverserCote = new JMenuItem("Inverser côté");

		this.menuiAideAfficherDTD               = new JMenuItem("Afficher DTD");
		this.menuiAideAfficheRaccourcis         = new JMenuItem("Raccourcis clavier");
		this.menuiAideAfficherManuelUtilisateur = new JMenuItem("Manuel utilisateur");

		// les panels
		this.panelBtn       = new PanelBoutons();
		this.panelEdition   = new PanelEdition();
		this.panelZoom      = new PanelZoom();
		this.panelAffichage = new PanelAffichage(this.ctrl);

		// le menu
		JMenuBar menuMaBarre   = new JMenuBar();
		JMenu    menuFichier   = new JMenu("Fichier");
		JMenu    menuAffichage = new JMenu("Affichage");
		JMenu    menuAide      = new JMenu("Aide");

		this.menuiFichierOuvrir  = new JMenuItem("Ouvrir");
		this.menuiFichierQuitter = new JMenuItem("Quitter");

		this.menuiAffichagePleinEcran   = new JMenuItem("Plein écran");
		this.menuiAffichageInverserCote = new JMenuItem("Inverser côté");

		this.menuiAideAfficherDTD               = new JMenuItem("Afficher DTD");
		this.menuiAideAfficheRaccourcis         = new JMenuItem("Raccourcis clavier");
		this.menuiAideAfficherManuelUtilisateur = new JMenuItem("Manuel utilisateur");

		/*------------------------------------- */
		/*   Positionnement des composants      */
		/*------------------------------------- */

		// les panels (une JFrame est déjà en BorderLayout)
		this.add(this.panelBtn,       BorderLayout.NORTH);
		this.add(this.panelZoom,      BorderLayout.SOUTH);
		this.add(this.panelEdition,   BorderLayout.WEST);
		this.add(this.panelAffichage, BorderLayout.CENTER);

		// le menu
		menuFichier.add(this.menuiFichierOuvrir);
		menuFichier.addSeparator();
		menuFichier.add(this.menuiFichierQuitter);
		// les panels (une JFrame est déjà en BorderLayout)
		this.add(this.panelBtn,       BorderLayout.NORTH);
		this.add(this.panelZoom,      BorderLayout.SOUTH);
		this.add(this.panelEdition,   BorderLayout.WEST);
		this.add(this.panelAffichage, BorderLayout.CENTER);

		// le menu
		menuFichier.add(this.menuiFichierOuvrir);
		menuFichier.addSeparator();
		menuFichier.add(this.menuiFichierQuitter);

		menuAffichage.add(this.menuiAffichagePleinEcran);
		menuAffichage.add(this.menuiAffichageInverserCote);
		menuAffichage.add(this.menuiAffichagePleinEcran);
		menuAffichage.add(this.menuiAffichageInverserCote);

		menuAide.add(this.menuiAideAfficherDTD);
		menuAide.add(this.menuiAideAfficheRaccourcis);
		menuAide.add(this.menuiAideAfficherManuelUtilisateur);
		menuAide.add(this.menuiAideAfficherDTD);
		menuAide.add(this.menuiAideAfficheRaccourcis);
		menuAide.add(this.menuiAideAfficherManuelUtilisateur);

		menuMaBarre.add(menuFichier);
		menuMaBarre.add(menuAffichage);
		menuMaBarre.add(menuAide);
		this.setJMenuBar(menuMaBarre);
		this.setJMenuBar(menuMaBarre);

		/*------------------------------------- */
		/*     Activation des composants        */
		/*------------------------------------- */
		this.menuiFichierOuvrir                .addActionListener(this);
		this.menuiFichierQuitter               .addActionListener(this);
		this.menuiAffichagePleinEcran          .addActionListener(this);
		this.menuiAffichageInverserCote        .addActionListener(this);
		this.menuiAideAfficherDTD              .addActionListener(this);
		this.menuiAideAfficheRaccourcis        .addActionListener(this);
		this.menuiAideAfficherManuelUtilisateur.addActionListener(this);
		/*------------------------------------- */
		/*     Activation des composants        */
		/*------------------------------------- */
		this.menuiFichierOuvrir                .addActionListener(this);
		this.menuiFichierQuitter               .addActionListener(this);
		this.menuiAffichagePleinEcran          .addActionListener(this);
		this.menuiAffichageInverserCote        .addActionListener(this);
		this.menuiAideAfficherDTD              .addActionListener(this);
		this.menuiAideAfficheRaccourcis        .addActionListener(this);
		this.menuiAideAfficherManuelUtilisateur.addActionListener(this);

		this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		this.setVisible(true);
	}


	/*------------------------------------- */
	/*     Méthodes appelées par le ctrl    */
	/*------------------------------------- */

	/* redessine le diagramme (à appeler après chaque modification) */
	public void majIHM()
	{
		this.panelAffichage.repaint();
	}

	/* met le panel d'édition à gauche ou à droite */
	public void inverserCote()

	/*------------------------------------- */
	/*     Méthodes appelées par le ctrl    */
	/*------------------------------------- */

	/* redessine le diagramme (à appeler après chaque modification) */
	public void majIHM()
	{
		this.panelAffichage.repaint();
	}

	/* met le panel d'édition à gauche ou à droite */
	public void inverserCote()
	{
		this.remove(this.panelEdition);

		if (this.estInverse)
			this.add(this.panelEdition, BorderLayout.WEST);
		else
			this.add(this.panelEdition, BorderLayout.EAST);

		this.estInverse = !this.estInverse;

		this.revalidate();
		this.repaint();
	}


	/*------------------------------------- */
	/*     Gestion des clics        		*/
	/*------------------------------------- */
	public void actionPerformed(ActionEvent e)
	{

		/* ---------- MENU FICHIER ---------- */
		if (e.getSource() == this.menuiFichierOuvrir)
		this.remove(this.panelEdition);

		if (this.estInverse)
			this.add(this.panelEdition, BorderLayout.WEST);
		else
			this.add(this.panelEdition, BorderLayout.EAST);

		this.estInverse = !this.estInverse;

		this.revalidate();
		this.repaint();
	}


	/*------------------------------------- */
	/*     Gestion des clics        		*/
	/*------------------------------------- */
	public void actionPerformed(ActionEvent e)
	{

		/* ---------- MENU FICHIER ---------- */
		if (e.getSource() == this.menuiFichierOuvrir)
		{
			JFileChooser chooser;

			chooser = new JFileChooser();
			chooser = new JFileChooser();

			int retour = chooser.showOpenDialog(this);
			int retour = chooser.showOpenDialog(this);
		}

		if (e.getSource() == this.menuiFichierQuitter)
		if (e.getSource() == this.menuiFichierQuitter)
			this.dispose();

		/* ---------- MENU AFFICHAGE ---------- */

		if (e.getSource() == this.menuiAffichagePleinEcran)
		{
			if (this.estPleinEcran)
			{
				// on remet les panels
				this.add(this.panelBtn,  BorderLayout.NORTH);
				this.add(this.panelZoom, BorderLayout.SOUTH);

				if (this.estInverse)
					this.add(this.panelEdition, BorderLayout.EAST);
				else
					this.add(this.panelEdition, BorderLayout.WEST);

				this.setExtendedState(JFrame.NORMAL);
			}
			else
			{
				// on enlève tout sauf l'affichage
				this.remove(this.panelBtn);
				this.remove(this.panelZoom);
				this.remove(this.panelEdition);

				this.setExtendedState(JFrame.MAXIMIZED_BOTH);
			}

			this.estPleinEcran = !this.estPleinEcran;

			this.revalidate();
			this.repaint();
		}

		if (e.getSource() == this.menuiAffichageInverserCote)
			this.inverserCote();

		/* ---------- MENU AIDE ---------- */
		if (e.getSource() == this.menuiAideAfficherManuelUtilisateur)
		/* ---------- MENU AIDE ---------- */
		if (e.getSource() == this.menuiAideAfficherManuelUtilisateur)
		{
			try
			{
				Desktop.getDesktop().open(new File("documents/manuel_utilisateur.pdf"));
			}
			catch (IOException | IllegalArgumentException ex)
			{
				JOptionPane.showMessageDialog(this, "Manuel introuvable", "Erreur", JOptionPane.ERROR_MESSAGE);
			}
		}

		if (e.getSource() == this.menuiAideAfficherDTD)
		{
			try
			{
				String texte = Files.readString(new File("documents/cadiao.dtd").toPath());
				JTextArea zone = new JTextArea(texte, 25, 60);
				zone.setEditable(false);
				JOptionPane.showMessageDialog(this, new JScrollPane(zone), "DTD", JOptionPane.PLAIN_MESSAGE);
			}
			catch (IOException ex)
			{
				JOptionPane.showMessageDialog(this, "DTD introuvable", "Erreur", JOptionPane.ERROR_MESSAGE);
			}
		}

		if (e.getSource() == this.menuiAideAfficheRaccourcis)
		if (e.getSource() == this.menuiAideAfficheRaccourcis)
		{
			JOptionPane.showMessageDialog(this,
				"Ctrl + O : Ouvrir\n" +
				"Ctrl + Z : Annuler\n" +
				"Suppr    : Supprimer la sélection",
				"Raccourcis clavier", JOptionPane.INFORMATION_MESSAGE);
		}
			JOptionPane.showMessageDialog(this,
				"Ctrl + O : Ouvrir\n" +
				"Ctrl + Z : Annuler\n" +
				"Suppr    : Supprimer la sélection",
				"Raccourcis clavier", JOptionPane.INFORMATION_MESSAGE);
		}
	}
}