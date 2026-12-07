package code.vue;

import javax.swing.JFrame;
import java.io.File;
import java.util.ResourceBundle.Control;

import javax.swing.JButton;
import javax.swing.JPanel;

import code.Controleur;

import javax.swing.JFileChooser;
import javax.swing.JMenuBar;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class FrameUML extends JFrame implements ActionListener
{
	private PanelPrincipal panelPrinc;
	private Controleur ctrl;

	//dans fichier 
	private JMenuItem     menuiFichierOuvrir;
	private JMenuItem     menuiFichierQuitter;
    //dans affcihage 
    private JMenuItem     menuiAffichagePleinEcran ; 
    private JMenuItem     menuiAffichageInverserCote ; 
    //dans aide 
    private JMenuItem     menuiAideAfficherDTD ;
    private JMenuItem     menuiAideAfficheRaccourcis ; 
    private JMenuItem     menuiAideAfficherManuelUtilisateur ;


	public FrameUML(Controleur ctrl)
	{
		this.ctrl = ctrl;
		this.setTitle("Fenetre");
		this.setSize(500,500);
		this.setLocation(20,200);

		/*------------------------------------- */
		/*      Création des composants         */
		/*------------------------------------- */
		this.panelPrinc= new PanelPrincipal();
		// l'ensemble du menu
		JMenuBar menuMaBarre = new JMenuBar();

		// un element de la barre de menu
		JMenu menuFichier   = new JMenu("Fichier");
        JMenu menuAffichage = new JMenu("Affichage") ; 
        JMenu menuAide      = new JMenu("Aide") ; 

        // les items du menu fichier
		this.menuiFichierOuvrir  = new JMenuItem ("Ouvrir" );
		this.menuiFichierQuitter = new JMenuItem ("Quitter");
        // les items du menu Affichage 
        this.menuiAffichagePleinEcran = new JMenuItem("Plein écran");
        this.menuiAffichageInverserCote = new JMenuItem("Inverser Coté");
       
        //les items du menu Aide 
        this.menuiAideAfficherDTD = new JMenuItem("Afficher DTD ");
        this.menuiAideAfficheRaccourcis = new JMenuItem("Raccourcis Clavier ") ;
        this.menuiAideAfficherManuelUtilisateur = new JMenuItem("Manuel Utilisateur");

		/*------------------------------------- */
		/*   Positionnement des composants      */
		/*------------------------------------- */

		this.add(this.panelPrinc);

		// ajouts des items au menu correspondant fichier
        menuFichier.add(this.menuiFichierOuvrir) ; 
        menuFichier.add(this.menuiFichierQuitter) ;

        menuAffichage.add(this.menuiAffichagePleinEcran) ; 
        menuAffichage.add(this.menuiAffichageInverserCote) ;

        menuAide.add(this.menuiAideAfficherDTD) ;
        menuAide.add(this.menuiAideAfficheRaccourcis) ;
        menuAide.add(this.menuiAideAfficherManuelUtilisateur) ;

		menuMaBarre.add(menuFichier);
		menuMaBarre.add(menuAffichage);
		menuMaBarre.add(menuAide);
        this.setJMenuBar(menuMaBarre);


		/*-------------------------------*/
		/* Activation des composants     */
		/*-------------------------------*/
		this.menuiFichierOuvrir .addActionListener ( this );
		this.menuiFichierQuitter.addActionListener ( this );

        this.menuiAffichageInverserCote.addActionListener(this) ;
        this.menuiAffichagePleinEcran.addActionListener(this) ;

        this.menuiAideAfficherDTD.addActionListener(this);
        this.menuiAideAfficheRaccourcis.addActionListener(this);
        this.menuiAideAfficherManuelUtilisateur.addActionListener(this); 


		this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		this.setVisible(true);
	}

    public void actionPerformed ( ActionEvent e )
	{
		// Création et ouverture d'un JFileChooser pour affecter
		if ( e.getSource() ==  this.menuiFichierOuvrir   )
		{
			JFileChooser chooser;

        	chooser = new JFileChooser();

       		int retour = chooser.showOpenDialog(this);
		}

		// Fermeture de l'application
		if ( e.getSource() == this.menuiFichierQuitter)
		{
			this.dispose();
		}

		if ( e.getSource() == this.menuiAffichagePleinEcran)
		{
			if (this.getExtendedState() == JFrame.MAXIMIZED_BOTH)
				this.setExtendedState(JFrame.NORMAL);           // revient à la taille normale
			else
			this.setExtendedState(JFrame.MAXIMIZED_BOTH);   // agrandit en plein écran

		}
		if ( e.getSource() == this.menuiAffichageInverserCote)
		{
			this.panelPrinc.inverserCote() ; 
		}


		
	}
}
