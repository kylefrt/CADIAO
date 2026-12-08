package code.vue;

import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JToggleButton;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.Color;

public class PanelBoutons extends JPanel implements ActionListener
{
	private JButton       btnAnnuler;
	private JButton       btnReinitialiser;
	private JButton       btnAjouterClasse;
	private JButton       btnAjouterLien;
	private JButton       btnSupprimer;
	private JToggleButton btnLecture;
	private JToggleButton btnEdition;
	
	public PanelBoutons()
	{
		this.setLayout(new BorderLayout());

		/*------------------------------------- */
		/*      Création des composants         */
		/*------------------------------------- */

		this.btnAnnuler       = new JButton("Annuler"             );
		this.btnReinitialiser = new JButton("réinitialiser"       );
		this.btnAjouterClasse = new JButton("Ajouter une classe"  );
		this.btnAjouterLien   = new JButton("Ajouter un lien"     );
		this.btnSupprimer     = new JButton("Supprimer une classe");
		this.btnLecture       = new JToggleButton("Mode Lecture");
		this.btnEdition       = new JToggleButton("Mode Édition", true);

		this.btnEdition.setContentAreaFilled(false);
		this.btnLecture.setContentAreaFilled(false);
		this.btnEdition.setBackground(new Color(144, 238, 144));
		this.btnEdition.setOpaque(true);
		ButtonGroup groupe = new ButtonGroup();
		groupe.add(this.btnLecture);
		groupe.add(this.btnEdition);

		//Création de sous Panel
		JPanel panelAction = new JPanel(); //btn annuller et réinitialiser
		JPanel panelCreer  = new JPanel(); //btn ajouter classe, ajouter lien et supprimer classe
		JPanel panelMode   = new JPanel(); //btn lacture et modification

		panelAction.setLayout(new FlowLayout(FlowLayout.LEFT));
		panelCreer .setLayout(new FlowLayout());
		panelMode  .setLayout(new FlowLayout(FlowLayout.RIGHT));

		/*------------------------------------- */
		/*   Positionnement des composants      */
		/*------------------------------------- */

		panelAction.add(this.btnAnnuler       );
		panelAction.add(this.btnReinitialiser );
		panelCreer .add(this.btnAjouterClasse );
		panelCreer .add(this.btnAjouterLien   );
		panelCreer .add(this.btnSupprimer     );
		panelMode  .add(this.btnLecture       );
		panelMode  .add(this.btnEdition       );



		this.add(panelAction, BorderLayout.WEST);
		this.add(panelCreer );
		this.add(panelMode, BorderLayout.EAST  );

		/*------------------------------------- */
		/*     Activation des composants        */
		/*------------------------------------- */

		this.btnAnnuler.      addActionListener(this);
		this.btnReinitialiser.addActionListener(this);
		this.btnAjouterClasse.addActionListener(this);
		this.btnAjouterLien.  addActionListener(this);
		this.btnSupprimer.    addActionListener(this);
		this.btnLecture.      addActionListener(this);
		this.btnEdition.      addActionListener(this);
	}
	
	public void actionPerformed(ActionEvent e)
	{
		if(e.getSource() == this.btnEdition)
		{
			btnEdition.setBackground(new Color(144, 238, 144));
			btnEdition.setOpaque(true);
			this.btnLecture.setBackground(null);

			this.btnAjouterClasse.setEnabled(true);
			this.btnAjouterLien  .setEnabled(true);
			this.btnAnnuler      .setEnabled(true);
			this.btnReinitialiser.setEnabled(true);
			this.btnSupprimer    .setEnabled(true);
		}

		if(e.getSource() == this.btnLecture)
		{
			btnLecture.setBackground(new Color(144, 238, 144));
			btnLecture.setOpaque(true);
			this.btnEdition.setBackground(null);

			this.btnAjouterClasse.setEnabled(false);
			this.btnAjouterLien  .setEnabled(false);
			this.btnAnnuler      .setEnabled(false);
			this.btnReinitialiser.setEnabled(false);
			this.btnSupprimer    .setEnabled(false);
		}

		if(e.getSource() == this.btnAjouterClasse)
		{
			System.out.println("Ajouter Classe");
		}

		if(e.getSource() == this.btnAjouterLien)
		{
			System.out.println("Ajouter Lien");
		}

		if(e.getSource() == this.btnAnnuler)
		{
			System.out.println("Annuler");
		}

		if(e.getSource() == this.btnReinitialiser)
		{
			System.out.println("Réinitialiser");
		}

		if(e.getSource() == this.btnSupprimer)
		{
			System.out.println("Supprimer");
		}
	}
}
