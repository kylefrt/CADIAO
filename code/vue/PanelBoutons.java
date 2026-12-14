package code.vue;
import code.Controleur;
import javax.swing.*;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.Color;

public class PanelBoutons extends JPanel implements ActionListener
{
	private JButton       btnReinitialiser;
	private JButton       btnAjouterClasse;
	private JButton       btnAjouterLien;
	private JButton       btnSupprimer;
	private Controleur ctrl         ; 
	
	public PanelBoutons(Controleur ctrl)
	{
		this.setLayout(new BorderLayout());
		this.ctrl = ctrl ; 
		/*------------------------------------- */
		/*      Création des composants         */
		/*------------------------------------- */

		
		this.btnReinitialiser = new JButton("Réinitialiser"       );
		this.btnAjouterClasse = new JButton("Ajouter une classe"  );
		this.btnAjouterLien   = new JButton("Ajouter un lien"     );
		this.btnSupprimer     = new JButton("Supprimer une classe");




		ButtonGroup groupe = new ButtonGroup();

		//Création de sous Panel
		JPanel panelAction = new JPanel(); //btn annulé et réinitialiser
		JPanel panelCreer  = new JPanel(); //btn ajouter classe, ajouter lien et supprimer classe
		JPanel panelMode   = new JPanel(); //btn lecture et modification

		panelAction.setLayout(new FlowLayout(FlowLayout.LEFT));
		panelCreer .setLayout(new FlowLayout());
		panelMode  .setLayout(new FlowLayout(FlowLayout.RIGHT));

		/*------------------------------------- */
		/*   Positionnement des composants      */
		/*------------------------------------- */

		
		panelAction.add(this.btnReinitialiser );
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
		this.btnAjouterClasse.addActionListener(this);
		this.btnAjouterLien.  addActionListener(this);
		this.btnSupprimer.    addActionListener(this);
	}
	
	public void actionPerformed(ActionEvent e)
	{

		if(e.getSource() == this.btnAjouterClasse)
		{
			System.out.println("Ajouter Classe");
		}

		if(e.getSource() == this.btnAjouterLien)
		{
			System.out.println("Ajouter Lien");
		}


		if(e.getSource() == this.btnReinitialiser)
		{
			this.ctrl.reinitialiser() ; 
		}

		if(e.getSource() == this.btnSupprimer)
		{
			System.out.println("Supprimer");
		}
	}
}
