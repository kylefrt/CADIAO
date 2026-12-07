package code.vue;

import javax.swing.JButton;
import javax.swing.JPanel;

import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class PanelBoutons extends JPanel implements ActionListener
{
	private JButton btnAnnuler;
	private JButton btnReinitialiser;
	private JButton btnAjouterClasse;
	private JButton btnAjouterLien;
	private JButton btnSupprimer;
	private JButton btnLecture;
	private JButton btnModification;
	
	public PanelBoutons()
	{
		this.setLayout(new GridLayout(1,10));

		/*------------------------------------- */
		/*      Création des composants         */
		/*------------------------------------- */

		this.btnAnnuler       = new JButton("Annuler"             );
		this.btnReinitialiser = new JButton("réinitialiser"       );
		this.btnAjouterClasse = new JButton("Ajouter une classe"  );
		this.btnAjouterLien   = new JButton("Ajouter un lien"     );
		this.btnSupprimer     = new JButton("Supprimer une classe");
		this.btnLecture       = new JButton("Lecture"             );
		this.btnModification  = new JButton("Modification"        );

		/*------------------------------------- */
		/*   Positionnement des composants      */
		/*------------------------------------- */

		this.add(this.btnAnnuler      );
		this.add(this.btnReinitialiser);
		this.add(this.btnAjouterClasse);
		this.add(this.btnAjouterLien  );
		this.add(this.btnSupprimer    );
		this.add(this.btnLecture      );
		this.add(this.btnModification );

		/*------------------------------------- */
		/*     Activation des composants        */
		/*------------------------------------- */

		this.btnAnnuler.      addActionListener(this);
		this.btnReinitialiser.addActionListener(this);
		this.btnAjouterClasse.addActionListener(this);
		this.btnAjouterLien.  addActionListener(this);
		this.btnSupprimer.    addActionListener(this);
		this.btnLecture.      addActionListener(this);
		this.btnModification. addActionListener(this);
	}
	
	public void actionPerformed(ActionEvent e)
	{

	}
}
