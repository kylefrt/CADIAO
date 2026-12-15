package code.vue;
import code.Controleur;
import javax.swing.*;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class PanelBoutons extends JPanel implements ActionListener
{
    private JButton       btnReinitialiser;
    private JButton       btnOrganiser;
    private JButton       btnAjouterClasse;
    private JButton       btnAjouterLien;
    private JButton       btnSupprimer;
    private String        nomClasseSelectionnee;
    private PanelEdition  panelEdition;
    private Controleur    ctrl         ; 
    
    public PanelBoutons(Controleur ctrl, PanelEdition edition)
    {
        this.setLayout(new BorderLayout());
        this.ctrl = ctrl ; 
        this.panelEdition = edition;
        /*------------------------------------- */
        /*      Création des composants         */
        /*------------------------------------- */
        

        this.nomClasseSelectionnee = null;
        
        this.btnReinitialiser = new JButton("Réinitialiser"       );
        this.btnOrganiser     = new JButton("Organiser les classes");
        this.btnAjouterClasse = new JButton("Ajouter une classe"  );
        this.btnAjouterLien   = new JButton("Ajouter un lien"     );
        this.btnSupprimer     = new JButton("Supprimer une classe");


        //Création de sous Panel
        JPanel panelAction = new JPanel(); //btn réinitialiser et organiser
        JPanel panelCreer  = new JPanel(); //btn ajouter classe, ajouter lien et supprimer classe
        JPanel panelMode   = new JPanel(); //btn lecture et modification

        panelAction.setLayout(new FlowLayout(FlowLayout.LEFT));
        panelCreer .setLayout(new FlowLayout());
        panelMode  .setLayout(new FlowLayout(FlowLayout.RIGHT));

        /*------------------------------------- */
        /*   Positionnement des composants      */
        /*------------------------------------- */

        
        panelAction.add(this.btnReinitialiser );
        panelAction.add(this.btnOrganiser     );
        panelCreer .add(this.btnAjouterClasse );
        panelCreer .add(this.btnAjouterLien   );
        panelCreer .add(this.btnSupprimer     );

        
        this.add(panelAction, BorderLayout.WEST);
        
        this.add(panelCreer );
        this.add(panelMode, BorderLayout.EAST  );

        /*------------------------------------- */
        /*     Activation des composants        */
        /*------------------------------------- */

        this.btnReinitialiser.addActionListener(this);
        this.btnOrganiser.    addActionListener(this);
        this.btnAjouterClasse.addActionListener(this);
        this.btnAjouterLien.  addActionListener(this);
        this.btnSupprimer.    addActionListener(this);
    }
    
    public void actionPerformed(ActionEvent e)
    {


		if(e.getSource() == this.btnAjouterClasse)
		{
			if ( !this.ctrl.estDiagrammeOuvert() )
			{
				JOptionPane.showMessageDialog( this, "Veuillez ouvrir un fichier avant d'ajouter une classe.", "Aucun diagramme ouvert", JOptionPane.WARNING_MESSAGE);
				return;
			}

			this.ctrl.ajouterClasse();
		}

		if(e.getSource() == this.btnAjouterLien)
		{
			if ( !this.ctrl.estDiagrammeOuvert() )
			{
				JOptionPane.showMessageDialog( this, "Veuillez ouvrir un fichier avant d'ajouter une classe.", "Aucun diagramme ouvert", JOptionPane.WARNING_MESSAGE);
				return;
			}
			
			this.ctrl.afficherEditionLiens();
		}



        if(e.getSource() == this.btnReinitialiser)
        {
            this.ctrl.reinitialiser() ; 
        }

		if(e.getSource() == btnOrganiser )
		{
			this.ctrl.organiserAutomatiquement();
		}



		if(e.getSource() == this.btnSupprimer)
		{
			if (e.getSource() == this.btnSupprimer)
			{
				if (this.nomClasseSelectionnee == null)
				{
					JOptionPane.showMessageDialog( this, "Veuillez sélectionner une classe à supprimer.", "Aucune classe sélectionnée", JOptionPane.WARNING_MESSAGE);
					return;
				}
 
				int choix = JOptionPane.showConfirmDialog( this, "Voulez-vous supprimer la classe " + this.nomClasseSelectionnee + " ?", "Confirmation", JOptionPane.YES_NO_OPTION);
 
				if (choix == JOptionPane.YES_OPTION)
				{
					this.ctrl.supprimerClasse(this.nomClasseSelectionnee);
					this.ctrl.fermerPanelEdition();
 
					this.nomClasseSelectionnee = null;
				}
 
				return;
			}
		}
	}




    public void setNomClasseSelected ( String name )
    {
        this.nomClasseSelectionnee = name;
    }
}