package code.vue;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JMenuBar;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class PanelBarre extends JPanel 
{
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


	
	public PanelBarre()
	{

		this.setLayout(new BorderLayout());
		/*------------------------------------- */
		/*      Création des composants         */
		/*------------------------------------- */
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

        /* //////////////////////////////////////////   */ 


		// ajouts des items au menu correspondant fichier
        menuFichier.add(this.menuiFichierOuvrir) ; 
        menuFichier.add(this.menuiFichierQuitter) ;

        menuAffichage.add(this.menuiAffichagePleinEcran) ; 
        menuAffichage.add(this.menuiAffichageInverserCote) ;

        menuAide.add(this.menuiAideAfficherDTD) ;
        menuAide.add(this.menuiAideAfficheRaccourcis) ;
        menuAide.add(this.menuiAideAfficherManuelUtilisateur) ;



		/*------------------------------------- */
		/*   Positionnement des composants      */
		/*------------------------------------- */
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

		this.setVisible( true );
		

	}

    public void actionPerformed ( ActionEvent e )
	{
		if ( e.getSource() == this.menuiFichierOuvrir )
		{
			System.out.println ( "Ouvrir" );
		}

		if ( e.getSource() == this.menuiFichierQuitter )
		{
			System.out.println ( "Quitter" );
		}
	}

}
