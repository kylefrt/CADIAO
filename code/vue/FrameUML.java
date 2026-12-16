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

/*Exporter en pdf grace a l'imprimante virtuelle du PC*/ 
import java.awt.print.PageFormat;
import java.awt.print.PrinterJob;
import javax.print.StreamPrintService;
import javax.print.StreamPrintServiceFactory;
import java.io.FileOutputStream;

public class FrameUML extends JFrame implements ActionListener
{
	private static final int TAILLE_JSLIT_BARRE = 6;

	private Controleur     ctrl;

	private PanelBoutons   panelBtn;
	private PanelZoom      panelZoom;
	private PanelEdition   panelEdition;
	private PanelAffichage panelAffichage;

	private boolean        estInverse;
	private PanelArboXml   panelArboXml;

	// menu Fichier
	private JMenuItem menuiFichierOuvrir;
	private JMenuItem menuiFichierQuitter;
	private JMenuItem menuiFichierEnregistrer;
	private JMenuItem menuiFichierEnregistrerSous;
	private JMenuItem menuiFichierExporterPdf;


	// menu Affichage
	private JMenuItem menuiAffichagePleinEcran;
	private JMenuItem menuiAffichageInverserCote;
	private JMenuItem menuiAffichageArboXml;
	// menu Aide
	private JMenuItem menuiAideAfficherDTD;
	private JMenuItem menuiAideAfficheRaccourcis;
	private JMenuItem menuiAideAfficherManuelUtilisateur;


	private JSplitPane splitArboXml;
	private JSplitPane splitEdition;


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
		this.panelEdition   = new PanelEdition  ( this.ctrl );
		this.panelBtn       = new PanelBoutons  ( this.ctrl );	
		this.panelAffichage = new PanelAffichage( this.ctrl );
		this.panelZoom      = new PanelZoom     ( this.panelAffichage );

		this.panelArboXml   = new PanelArboXml( this.ctrl );
		this.panelAffichage.setPanelZoom( this.panelZoom );

		//SlitPane
		this.splitEdition = new JSplitPane( JSplitPane.HORIZONTAL_SPLIT , this.panelEdition, this.panelAffichage);
		this.splitArboXml = new JSplitPane( JSplitPane.HORIZONTAL_SPLIT , this.panelArboXml, this.splitEdition);

		this.configurerSplit(this.splitEdition);
		this.configurerSplit(this.splitArboXml);
		this.afficherPanel(this.splitArboXml, this.panelArboXml, false);

		// le menu
		JMenuBar menuMaBarre   = new JMenuBar();
		JMenu    menuFichier   = new JMenu("Fichier");
		JMenu    menuAffichage = new JMenu("Affichage");
		JMenu    menuAide      = new JMenu("Aide");

		this.menuiFichierOuvrir      = new JMenuItem("Ouvrir");
    	this.menuiFichierEnregistrer     = new JMenuItem("Enregistrer");
		this.menuiFichierEnregistrerSous = new JMenuItem("Enregistrer Sous");
		this.menuiFichierExporterPdf = new JMenuItem("Exporter en PDF") ; 
		this.menuiFichierQuitter     = new JMenuItem("Quitter");
		this.menuiAffichagePleinEcran   = new JMenuItem("Plein écran");
		this.menuiAffichageInverserCote = new JMenuItem("Inverser côté");
		this.menuiAffichageArboXml      = new JMenuItem("Arbo / Xml");

		this.menuiAideAfficherDTD               = new JMenuItem("Afficher DTD");
		this.menuiAideAfficheRaccourcis         = new JMenuItem("Raccourcis clavier");
		this.menuiAideAfficherManuelUtilisateur = new JMenuItem("Manuel utilisateur");




		/*------------------------------------- */
		/*   Positionnement des composants      */
		/*------------------------------------- */

 

		this.add(this.panelBtn     , BorderLayout.NORTH );
		this.add(this.panelZoom    , BorderLayout.SOUTH );
		this.add(this.splitArboXml, BorderLayout.CENTER);
 
		// le menu
		menuFichier.add(this.menuiFichierOuvrir);
		menuFichier.addSeparator();
		menuFichier.add(this.menuiFichierEnregistrer);
		menuFichier.add(this.menuiFichierEnregistrerSous);
		menuFichier.addSeparator();
		menuFichier.add(this.menuiFichierExporterPdf); 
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
		this.menuiFichierExporterPdf	       .setAccelerator( KeyStroke.getKeyStroke(KeyEvent.VK_X, InputEvent.CTRL_DOWN_MASK 							));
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
		this.menuiFichierExporterPdf           .addActionListener(this); 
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
		this.panelArboXml.majIhm();

	}

	/* met le panel d'édition à gauche ou à droite */
	public void inverserCote()
	{
		int largeurEdition = this.panelEdition.getWidth();

		if ( largeurEdition == 0 ) { largeurEdition = this.panelEdition.getPreferredSize().width ;}

		this.splitEdition.setLeftComponent (null);
		this.splitEdition.setRightComponent(null);

		if (this.estInverse)
		{
			this.splitEdition.setLeftComponent (this.panelEdition);
			this.splitEdition.setRightComponent(this.panelAffichage);
			this.splitEdition.setResizeWeight  (0);
			this.splitEdition.setDividerLocation(largeurEdition);
		}
		else
		{
			this.splitEdition.setLeftComponent (this.panelAffichage);
			this.splitEdition.setRightComponent(this.panelEdition);
			this.splitEdition.setResizeWeight  (1);
			this.splitEdition.setDividerLocation(this.splitEdition.getWidth() - largeurEdition - TAILLE_JSLIT_BARRE);
		}

		this.estInverse = !this.estInverse;

		this.revalidate();
		this.repaint();
	}

	/* réglage commun des deux JSplitPane */
	private void configurerSplit(JSplitPane split)
	{
		split.setContinuousLayout(true);   // redimensionne en temps réel pendant le glisser
		split.setDividerSize(TAILLE_JSLIT_BARRE);
		split.setResizeWeight(0);          // si la fenêtre s'agrandit, c'est le diagramme qui grandit
		split.setBorder(null);
	}

	public double[][] getTaillesClasses()
	{
		return this.panelAffichage.getTaillesClasses();
	}

	/* affiche ou cache un panel d'un JSplitPane, la barre disparaît avec lui */
	private void afficherPanel(JSplitPane split, JComponent panel, boolean visible)
	{
		panel.setVisible(visible);

		if ( visible )
		{
			// taille de depart a la reouverture
			int largeur = panel.getPreferredSize().width;

			split.setDividerSize(TAILLE_JSLIT_BARRE);

			if ( split.getLeftComponent() == panel ) { split.setDividerLocation(largeur)                                         ;}
			else                                     { split.setDividerLocation(split.getWidth() - largeur - TAILLE_JSLIT_BARRE) ;}
		}
		else
		{
			split.setDividerSize(0);
		}

		this.revalidate();
		this.repaint();
	}

	public void fermerPanelEdition()
	{
		this.afficherPanel(this.splitEdition, this.panelEdition, false);
		this.panelBtn.setNomClasseSelected(null);      // plus de classe à supprimer
		this.panelAffichage.setNomSelection(null);     // plus de classe en bleu
	}

	/*------------------------------------- */
	/*     Gestion des clics        		*/
	/*------------------------------------- */
	public void actionPerformed(ActionEvent e)
	{

		/* ---------- MENU FICHIER ---------- */
		if (e.getSource() == this.menuiFichierOuvrir)
		{
			JFileChooser chooser = new JFileChooser( new File("../documents"));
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
			System.exit(0);

		/* ---------- MENU AFFICHAGE ---------- */

		if(e.getSource() == this.menuiAffichagePleinEcran)
		{
			boolean visible = !this.panelBtn.isVisible();   // inverse l'état actuel

			this.panelBtn .setVisible(visible);
			this.panelZoom.setVisible(visible);

			this.afficherPanel(this.splitEdition, this.panelEdition, visible);

			if ( !visible ) { this.afficherPanel(this.splitArboXml, this.panelArboXml, false) ;}
		}

		if (e.getSource() == this.menuiAffichageInverserCote) { this.inverserCote();}

		if (e.getSource() == this.menuiAffichageArboXml)
		{
			this.afficherPanel(this.splitArboXml, this.panelArboXml, !this.panelArboXml.isVisible());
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
				
				"Ctrl + O       : Ouvrir                           \n" +
				"Ctrl + S       : Enregistrer                      \n" +
				"Ctrl + Maj + S : Enregistrer sous                 \n" +
				"Ctrl + Q       : Quitter                          \n" +
				"Ctrl + P       : voir le diagramme en plein écran \n" +
				"Ctrl + T       : Afficher arborescence / XML      \n" +
				"Ctrl + I       : Inverser les cotés               \n" +
				"Ctrl + D       : Afficher la DTD                  \n" +
				"Ctrl + R       : Afficher les raccourcis          \n" +
				"Ctrl + M       : Afficher le manuel Utilisateur   \n",
				"Raccourcis clavier", JOptionPane.INFORMATION_MESSAGE);
		}
		if(e.getSource() == this.menuiFichierExporterPdf)
		{
			this.exporterPDF();
		}
	}

	


	public void setNomClasseSelected ( String name )
	{
		this.panelEdition.setNomClasseSelected(name);
		this.panelEdition.majIhm();
		this.panelAffichage.setNomSelection(name);

		this.panelBtn.setNomClasseSelected(name);

		//jplitbar
		if ( this.panelBtn.isVisible() && !this.panelEdition.isVisible() )
			this.afficherPanel(this.splitEdition, this.panelEdition, true);

	}

	/* sélectionne une classe depuis le mode « liens » sans quitter ce mode */
	public void selectionnerClasseLiens( String name )
	{
		this.panelAffichage.setNomSelection(name);
		this.panelBtn.setNomClasseSelected(name);
	}

	/* vide le panel d'édition et l'ouvre en mode « liens » */
	public void afficherEditionLiens()
	{
		this.panelEdition.afficherLiens();
 
		if ( this.panelBtn.isVisible() && !this.panelEdition.isVisible() )
			this.afficherPanel(this.splitEdition, this.panelEdition, true);
	}

	/* 1. Java "imprime" le diagramme dans un fichier PostScript (.ps)
	2. la commande Linux ps2pdf transforme ce .ps en .pdf          */
	private void exporterPDF()
	{
		// Choix du fichier PDF
		JFileChooser chooser = new JFileChooser(new File("documents/PDF"));
		chooser.setFileFilter(new FileNameExtensionFilter("Fichier PDF (*.pdf)", "pdf"));

		if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION)
			return;

		File fichierPdf = chooser.getSelectedFile();
		if (!fichierPdf.getName().toLowerCase().endsWith(".pdf"))
			fichierPdf = new File(fichierPdf.getAbsolutePath() + ".pdf");

		String chemin   = fichierPdf.getAbsolutePath();
		File fichierPs = new File(chemin.substring(0, chemin.length() - 4) + ".ps");

		try
		{
			// Impression dans le fichier .ps (imprimante virtuelle PostScript de Java)
			FileOutputStream sortie = new FileOutputStream(fichierPs);

			StreamPrintServiceFactory[] fabriques = PrinterJob.lookupStreamPrintServices("application/postscript");
			StreamPrintService          service   = fabriques[0].getPrintService(sortie);

			PrinterJob job = PrinterJob.getPrinterJob();
			job.setPrintService(service);

			PageFormat format = job.defaultPage();
			format.setOrientation(PageFormat.LANDSCAPE);

			job.setPrintable(this.panelAffichage, format);
			job.print();
			sortie.close();

			// Conversion avec la commande : ps2pdf fichier.ps fichier.pdf
			Process commande = new ProcessBuilder("ps2pdf", fichierPs.getAbsolutePath(),
															fichierPdf.getAbsolutePath()).start();

			if (commande.waitFor() != 0)
				throw new IOException("ps2pdf a échoué");

			fichierPs.delete();   // on supprime le .ps intermédiaire

			if (fabriques.length == 0)
    			throw new IOException("Aucune imprimante PostScript disponible");

			JOptionPane.showMessageDialog(this, "Diagramme exporté :\n" + fichierPdf.getName());
		}
		catch (Exception ex)
		{
			JOptionPane.showMessageDialog(this, "Erreur lors de l'export PDF :\n" + ex.getMessage(),
										"Erreur", JOptionPane.ERROR_MESSAGE);
		}
	}



		public void enregistrer()
		{
			if ( this.ctrl.getNbClasses() == 0 )
			{
				JOptionPane.showMessageDialog(this, "Le diagramme doit contenir au moins une classe");
				return;
			}

			if ( this.ctrl.getFile() == null )
			{
				if ( this.ctrl.getUml() != null)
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
				File dtd = new File(this.ctrl.getFile().getParentFile(), "cadiao.dtd");
				
				if ( !dtd.exists() )
					Files.copy(new File("documents/cadiao.dtd").toPath(), dtd.toPath());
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

		public void reinitialiser()
		{
			this.panelAffichage.setNomSelection(null);
			this.panelEdition.setNomClasseSelected(null);
			this.panelArboXml.majIhm();
		}
}