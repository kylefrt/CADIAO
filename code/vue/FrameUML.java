package code.vue;

import code.Controleur;

import javax.swing.*;
import javax.swing.filechooser.*;

import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.Dimension;
import java.awt.Toolkit;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import java.nio.charset.StandardCharsets;

import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;


public class FrameUML extends JFrame implements ActionListener
{
	//private static final int TAILLE_JSLIT_BARRE = 6;

	private Controleur     ctrl;

	private PanelBoutons   panelBtn;
	private PanelZoom      panelZoom;
	private PanelEdition   panelEdition;
	private PanelAffichage panelAffichage;

	private boolean        estInverse;
	private PanelArboXml   panelArboXml;
	private JPanel         panelCentre;

	// menu Fichier
	private JMenuItem menuiFichierOuvrir;
	private JMenuItem menuiFichierQuitter;
	private JMenuItem menuiFichierEnregistrer;
	private JMenuItem menuiFichierEnregistrerSous;
	// menu Affichage
	private JMenuItem menuiAffichagePleinEcran;
	private JMenuItem menuiAffichageInverserCote;
	private JMenuItem menuiAffichageArboXml;
	// menu Aide
	private JMenuItem menuiAideAfficherDTD;
	private JMenuItem menuiAideAfficheRaccourcis;
	private JMenuItem menuiAideAfficherManuelUtilisateur;


	//private JSplitPane splitArboXml;
	//private JSplitPane splitEdition;


	public FrameUML( Controleur ctrl )
	{
		Dimension tailleEcran = Toolkit.getDefaultToolkit().getScreenSize();
		int       largeur = (int) tailleEcran.getWidth ();
		int       hauteur = (int) tailleEcran.getHeight();

		this.ctrl       = ctrl;
		this.estInverse = false;

		this.setTitle("Cadiao");
		this.setSize(largeur, hauteur);

		/*------------------------------------- */
		/*      Création des composants         */
		/*------------------------------------- */

		// les panels
		this.panelBtn       = new PanelBoutons  ( this.ctrl );
		this.panelEdition   = new PanelEdition  ( this.ctrl );
		this.panelAffichage = new PanelAffichage( this.ctrl );
		this.panelZoom      = new PanelZoom( this.panelAffichage );

		this.panelArboXml   = new PanelArboXml( this.ctrl );
		this.panelCentre    = new JPanel( new BorderLayout() );
		
		this.panelArboXml.setVisible(false);


		// le menu
		JMenuBar menuMaBarre   = new JMenuBar();
		JMenu    menuFichier   = new JMenu("Fichier");
		JMenu    menuAffichage = new JMenu("Affichage");
		JMenu    menuAide      = new JMenu("Aide");

		this.menuiFichierOuvrir          = new JMenuItem("Ouvrir");
		this.menuiFichierEnregistrer     = new JMenuItem("Enregistrer");
		this.menuiFichierEnregistrerSous = new JMenuItem("Enregistrer Sous");
		this.menuiFichierQuitter         = new JMenuItem("Quitter");

		this.menuiAffichagePleinEcran   = new JMenuItem("Plein écran");
		this.menuiAffichageInverserCote = new JMenuItem("Inverser côté");
		this.menuiAffichageArboXml      = new JMenuItem("Arbo / Xml");

		this.menuiAideAfficherDTD               = new JMenuItem("Afficher DTD");
		this.menuiAideAfficheRaccourcis         = new JMenuItem("Raccourcis clavier");
		this.menuiAideAfficherManuelUtilisateur = new JMenuItem("Manuel utilisateur");


		//jSlipBarre 
		//this.splitEdition = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, this.panelEdition, this.panelArboXml == null ? null : this.panelAffichage);
		//this.splitArboXml = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, this.panelArboXml, this.splitEdition);

		/* 
		this.configurerSplit(this.splitEdition);
		this.configurerSplit(this.splitArboXml);

		this.afficherPanel(this.splitArboXml, this.panelArboXml, false);
		*/

		/*------------------------------------- */
		/*   Positionnement des composants      */
		/*------------------------------------- */

		this.panelCentre.add(this.panelEdition,   BorderLayout.WEST);
		this.panelCentre.add(this.panelAffichage, BorderLayout.CENTER);
 

		this.add(this.panelBtn     , BorderLayout.NORTH );
		this.add(this.panelZoom    , BorderLayout.SOUTH );
		this.add(this.panelArboXml , BorderLayout.WEST  );
		this.add(this.panelCentre  , BorderLayout.CENTER);
 
		// le menu
		menuFichier.add(this.menuiFichierOuvrir);
		menuFichier.addSeparator();
		menuFichier.add(this.menuiFichierEnregistrer);
		menuFichier.add(this.menuiFichierEnregistrerSous);
		menuFichier.addSeparator();
		menuFichier.add(this.menuiFichierQuitter);
 
		menuAffichage.add(this.menuiAffichagePleinEcran);
		menuAffichage.add(this.menuiAffichageInverserCote);
		menuAffichage.add(this.menuiAffichageArboXml);
 
		menuAide.add(this.menuiAideAfficherDTD);
		menuAide.add(this.menuiAideAfficheRaccourcis);
		menuAide.add(this.menuiAideAfficherManuelUtilisateur);
 
		menuMaBarre.add(menuFichier);
		menuMaBarre.add(menuAffichage);
		menuMaBarre.add(menuAide);
 
 
		//Memonique 
		menuFichier  .setMnemonic('F');
		menuAffichage.setMnemonic('A');
		menuAide     .setMnemonic('H');
 
		//Raccourcis clavier accelere
		this.menuiFichierOuvrir                .setAccelerator( KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK                             ));
		this.menuiFichierEnregistrer           .setAccelerator( KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK                             ));
		this.menuiFichierEnregistrerSous       .setAccelerator( KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK));
		this.menuiFichierQuitter               .setAccelerator( KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK                             ));
		this.menuiAffichagePleinEcran          .setAccelerator( KeyStroke.getKeyStroke(KeyEvent.VK_P, InputEvent.CTRL_DOWN_MASK                             ));
		this.menuiAffichageInverserCote        .setAccelerator( KeyStroke.getKeyStroke(KeyEvent.VK_I, InputEvent.CTRL_DOWN_MASK                             ));
		this.menuiAffichageArboXml             .setAccelerator( KeyStroke.getKeyStroke(KeyEvent.VK_T, InputEvent.CTRL_DOWN_MASK                             ));
		this.menuiAideAfficherDTD              .setAccelerator( KeyStroke.getKeyStroke(KeyEvent.VK_D, InputEvent.CTRL_DOWN_MASK                             ));
		this.menuiAideAfficheRaccourcis		   .setAccelerator( KeyStroke.getKeyStroke(KeyEvent.VK_R, InputEvent.CTRL_DOWN_MASK                             ));
		this.menuiAideAfficherManuelUtilisateur.setAccelerator( KeyStroke.getKeyStroke(KeyEvent.VK_M, InputEvent.CTRL_DOWN_MASK                             ));
 
 
		this.setJMenuBar(menuMaBarre);

		/*------------------------------------- */
		/*     Activation des composants        */
		/*------------------------------------- */
		this.menuiFichierOuvrir                .addActionListener(this);
		this.menuiFichierEnregistrer           .addActionListener(this);
		this.menuiFichierEnregistrerSous       .addActionListener(this);
		this.menuiFichierQuitter               .addActionListener(this);
		this.menuiAffichagePleinEcran          .addActionListener(this);
		this.menuiAffichageInverserCote        .addActionListener(this);
		this.menuiAffichageArboXml             .addActionListener(this);
		this.menuiAideAfficherDTD              .addActionListener(this);
		this.menuiAideAfficheRaccourcis        .addActionListener(this);
		this.menuiAideAfficherManuelUtilisateur.addActionListener(this);

		this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		this.setVisible(true);
	}


	/*------------------------------------- */
	/*     Méthodes appelées par le ctrl    */
	/*------------------------------------- */

	/* redessine le diagramme */
	public void majIHM()
	{
		this.panelAffichage.repaint();
		this.panelEdition.majIhm();
	}

	/* met le panel d'édition à gauche ou à droite */
	public void inverserCote()
	{
		this.panelCentre.remove(this.panelEdition);
 
		if (this.estInverse)
			this.panelCentre.add(this.panelEdition, BorderLayout.WEST);
		else
			this.panelCentre.add(this.panelEdition, BorderLayout.EAST);
 
		this.estInverse = !this.estInverse;
 
		this.revalidate();
		this.repaint();
	}

	public void fermerPanelEdition()
	{
		this.panelEdition.setVisible(false);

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
			JFileChooser chooser = new JFileChooser( new File(".."));
			FileNameExtensionFilter filtre = new FileNameExtensionFilter("Fichier XML (*.xml)", "xml");

			chooser.setFileFilter(filtre);

			int retour = chooser.showOpenDialog(this);

			if ( retour == JFileChooser.APPROVE_OPTION )
			{
				File file = chooser.getSelectedFile();
				this.ctrl.ouvrirFile(file.getAbsolutePath() );

				this.panelEdition.setNomClasseSelected(null);
				this.panelArboXml.majIhm();
			}
		}

		if(e.getSource() == this.menuiFichierEnregistrer)
		{
			this.enregistrer();
		}

		if(e.getSource() == this.menuiFichierEnregistrerSous)
		{
			this.enregistrerSous();
		}

		if (e.getSource() == this.menuiFichierQuitter)
			this.dispose();

		/* ---------- MENU AFFICHAGE ---------- */

		if(e.getSource() == this.menuiAffichagePleinEcran)
		{
			boolean visible = !this.panelBtn.isVisible();   // inverse l'état actuel

			this.panelBtn    .setVisible(visible);
			this.panelEdition.setVisible(visible);
			this.panelZoom   .setVisible(visible);

			if ( !visible ) { this.panelArboXml.setVisible(false) ;}
 
			this.revalidate();
			this.repaint();
 
		}
 
		if (e.getSource() == this.menuiAffichageInverserCote) { this.inverserCote();}
 
		if (e.getSource() == this.menuiAffichageArboXml)
		{
			this.panelArboXml.setVisible( !this.panelArboXml.isVisible() );
 
			this.revalidate();
			this.repaint();
		}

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
		{
			JOptionPane.showMessageDialog(this,
				"Mnemonic ( ouvrir le menu )\n" +
				"Alt + F : Ouvrir le menu Fichier \n" +
				"Alt + A : Ouvrir le menu Afficher\n" +
				"Alt + H : Ouvrir le menu Aide    \n" +
				"                                 \n" +
				"Mnemonic ( sous-éléments )       \n" +
				
				"Ctrl + O : Ouvrir                           \n" +
				"Ctrl + Z : Annuler                          \n" +
				"Suppr    : Supprimer la sélection           \n" + 
				"Ctrl + P : voir le diagramme en plein écran \n" +
				"Ctrl + T : Afficher arborescence / XML      \n" + 
				"Ctrl + I : Inverser les cotés               \n" + 
				"Ctrl + D : Afficher la DTD                  \n" + 
				"Ctrl + R : Afficher les raccourcis          \n" +
				"Ctrl + M : Afficher le manuel Utilisateur   \n",
				"Raccourcis clavier", JOptionPane.INFORMATION_MESSAGE);
		}
	}

	


	public void setNomClasseSelected ( String name )
	{
		this.panelEdition.setNomClasseSelected(name);
		this.panelEdition.majIhm();

		// si on reclic sur une classe , on rouvre le panel edition (sauf en plein ecran )
		if ( this.panelBtn.isVisible() && !this.panelEdition.isVisible() )
		{
			this.panelEdition.setVisible(true);

			this.revalidate();
			this.repaint();
		}
	}



		public void enregistrer()
		{
			if ( this.ctrl.getFile() == null )
			{
				this.enregistrerSous();
				return;
			}

			try
			{
				String s = this.ctrl.getUml();

				if (s == null)
				{
					JOptionPane.showMessageDialog(this, "Aucun diagramme à enregistrer.");
					return;
				}

				Files.writeString(this.ctrl.getFile().toPath(), s, StandardCharsets.UTF_8);
			}
			catch ( IOException e )
			{
				JOptionPane.showMessageDialog(this, "Erreur lors de l'enregistrement : " + e.getMessage());
			}
		}


		public void enregistrerSous()
		{
			JFileChooser chooser = new JFileChooser();
			FileNameExtensionFilter filtre = new FileNameExtensionFilter("Fichier XML (*.xml)", "xml");

			chooser.setFileFilter(filtre);
			
			int resultat = chooser.showSaveDialog(this);

			if ( resultat == JFileChooser.APPROVE_OPTION )
			{
				File f = chooser.getSelectedFile();
				
				if ( !f.getName().toLowerCase().endsWith(".xml"))
					f = new File( f.getAbsolutePath() + ".xml");

				if (f.exists())
				{
					int choix = JOptionPane.showConfirmDialog( this, "Ce fichier existe déjà. Voulez-vous le remplacer ?", "Confirmation", JOptionPane.YES_NO_OPTION );

					if (choix != JOptionPane.YES_OPTION)
						return;
				}

				this.ctrl.definirFile(f.getAbsolutePath());

				this.enregistrer();
			}
		}
}