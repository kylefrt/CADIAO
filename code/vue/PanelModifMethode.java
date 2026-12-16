package code.vue;

import code.Controleur;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

import javax.swing.event.DocumentListener;
import javax.swing.event.DocumentEvent;

import javax.swing.*;
import javax.swing.table.*;



public class PanelModifMethode extends JPanel implements ActionListener, DocumentListener
{
	private Controleur   ctrl;
    
    private JTextField   txtNom;
    private JTextField   txtTypedeRetour;
    private JRadioButton rbPublic;
    private JRadioButton rbPrivate;
    private JRadioButton rbProtected;
    private JCheckBox    cbStatic;
    private JCheckBox    cbAbstract;

	private String       clsSelectionnee;
	private Integer      index;
    
    private JButton      btnAnnuler;
    private JButton      btnConfirmer;
	private JButton      btnEffacerTout;

	private JTable            tableParametres;
	private DefaultTableModel modeleParametre;
	private JTextField        txtCellule;
	private JButton           btnAjouterParam;
	private JButton           btnSupprimerParam;

    public PanelModifMethode ( Controleur ctrl, String[] s, String[][] tabParam)
	{
        this.setLayout(new BorderLayout(15,20));
        //this.setSize( new Dimension( 700, 700));
        
		/*------------------------------------- */
		/*      Création des composants         */
		/*------------------------------------- */
		this.ctrl            = ctrl;
		this.clsSelectionnee = null;
		this.index           = null;

		this.txtNom          = new JTextField(30);
		this.txtTypedeRetour = new JTextField(30);

		this.rbPrivate       = new JRadioButton("private");
		this.rbProtected     = new JRadioButton("protected");
		this.rbPublic        = new JRadioButton("public");

		ButtonGroup btg = new ButtonGroup();
		btg.add(this.rbPrivate);
		btg.add(this.rbPublic);
		btg.add(this.rbProtected);

		this.rbPublic.setSelected(true);

        JPanel panelBtn      = new JPanel();
        JPanel panelRadioB   = new JPanel(new GridLayout(1,4));
        JPanel panelCheckBox = new JPanel();
		JPanel panelParam    = new JPanel( new BorderLayout(10,10));
		JPanel panelBtnParam = new JPanel();

		panelParam.setBorder( BorderFactory.createTitledBorder("Paramètres"));
        

		this.cbAbstract      = new JCheckBox("abstract");
		this.cbStatic        = new JCheckBox("static");

		this.btnAnnuler      = new JButton("Annuler");
		this.btnEffacerTout  = new JButton("Effacer tout");
		this.btnConfirmer    = new JButton("Confirmer");
		this.btnConfirmer.setEnabled(false);
		

		String[] colonnes = { "nom du paramètre", "Type du paramètre"};

		this.modeleParametre = new DefaultTableModel(colonnes, 0);
		this.tableParametres = new JTable( this.modeleParametre);
		this.tableParametres.getTableHeader().setReorderingAllowed(false); //Ne pas pouvoir deplacer methodes
		this.txtCellule = new JTextField();
		this.tableParametres.setDefaultEditor(Object.class, new DefaultCellEditor(this.txtCellule));

		this.btnAjouterParam   = new JButton("Ajouter");
		this.btnSupprimerParam = new JButton("Supprimer");

		JScrollPane scrollPane = new JScrollPane(this.tableParametres);
		panelParam.add(scrollPane, BorderLayout.CENTER);

		panelBtnParam.add(this.btnSupprimerParam);
		panelBtnParam.add(this.btnAjouterParam  );
	

        /*-------------------------------------*/
		/*   Positionnement des composants     */
		/*-------------------------------------*/
		panelParam.add(panelBtnParam, BorderLayout.SOUTH);

		panelRadioB.add(new JLabel("Visibilité :"));
		panelRadioB.add(this.rbPublic);
		panelRadioB.add(this.rbPrivate);
		panelRadioB.add(this.rbProtected);
		

		// Partie gauche : les champs
		JPanel panelLabel = new JPanel(new GridLayout(3, 1));
		JPanel panelSaisie = new JPanel(new GridLayout(3, 1, 0, 15));

		panelLabel.add(new JLabel("Nom :"));
		panelSaisie.add(this.txtNom);

		panelLabel.add(new JLabel("Type de retour :"));
		panelSaisie.add(this.txtTypedeRetour);



		// Partie supérieure
		JPanel panelHaut = new JPanel(new BorderLayout(20, 10));
		JPanel panelCentre = new JPanel( new BorderLayout(20, 20));

		panelHaut.add(panelRadioB, BorderLayout.NORTH);
		panelHaut.add(panelLabel, BorderLayout.WEST);
		panelHaut.add(panelSaisie, BorderLayout.CENTER);

		panelCentre.add(panelHaut, BorderLayout.NORTH);
		panelCentre.add(panelParam, BorderLayout.CENTER);

		// Partie inférieure : cases à cocher
		panelCheckBox.add(this.cbStatic);
		panelCheckBox.add(this.cbAbstract);


		// Boutons
		panelBtn.add(this.btnAnnuler);
		panelBtn.add(this.btnEffacerTout);
		panelBtn.add(this.btnConfirmer);
		


		// Partie centrale
		JPanel panelBas = new JPanel(new GridLayout(2, 1));

		panelBas.add(panelCheckBox);
		panelBas.add(panelBtn);


		// Assemblage final

		this.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

		this.add(panelCentre, BorderLayout.CENTER);
		this.add(panelBas, BorderLayout.SOUTH);
     

		/*------------------------------------- */
		/*     Activation des composants        */
		/*------------------------------------- */

		this.btnAnnuler  .addActionListener(this);
		this.btnConfirmer.addActionListener(this);
		this.btnEffacerTout.addActionListener(this);
		this.btnSupprimerParam.addActionListener(this);
		this.btnAjouterParam.addActionListener(this);

		this.txtNom         .getDocument().addDocumentListener(this);
		this.txtTypedeRetour.getDocument().addDocumentListener(this);
		this.txtCellule.getDocument().addDocumentListener(this);   // vérifie à chaque touche

		if ( s != null )
		{
			this.txtNom         .setText( s[0]);
			this.txtTypedeRetour.setText( s[1]);

			this.rbPrivate  .setSelected(s[2].equals("PRIVATE"  ));
			this.rbPublic   .setSelected(s[2].equals("PUBLIC"   ));
			this.rbProtected.setSelected(s[2].equals("PROTECTED"));
			
			this.cbAbstract.setSelected(Boolean.parseBoolean(s[3]));
			this.cbStatic  .setSelected(Boolean.parseBoolean(s[4]));
		}

        if (tabParam != null)
		{
			for (int i = 0; i < tabParam.length; i++)
			{
				this.modeleParametre.addRow(new Object[]
				{
					tabParam[i][0],
					tabParam[i][1]
				});
			}
		}

		this.verifierChamp();
		this.setVisible(true);

		this.modeleParametre.addTableModelListener(e -> this.verifierChamp());
	}

	public void actionPerformed ( ActionEvent e )
	{

		if ( e.getSource() == this.btnEffacerTout )
		{
			this.rbPublic.setSelected(true);

			this.txtNom         .setText("");
			this.txtTypedeRetour.setText("");

			this.cbStatic.setSelected   (false);
			this.cbAbstract.setSelected(false);
			// Supprime toutes les lignes du tableau des paramètres
			while (this.modeleParametre.getRowCount() > 0)
    			this.modeleParametre.removeRow(0);
		}
		
		if ( e.getSource() == this.btnAnnuler )
		{
			Window fenetre = SwingUtilities.getWindowAncestor(this);
			fenetre.dispose();
		}

		if( e.getSource() == this.btnConfirmer )
		{
			String     nom          = this.txtNom.getText().trim();
			String     retour       = "void";
			
			if (!this.txtTypedeRetour.getText().trim().isEmpty())
				retour = this.txtTypedeRetour.getText().trim();

			String     v            = "private";
			Boolean    estStatique  = this.cbStatic.isSelected();
			Boolean    estAbstract  = this.cbAbstract.isSelected();

			if ( this.rbPublic.isSelected())
				v = this.rbPublic.getText();
			
			if ( this.rbProtected.isSelected())
				v = this.rbProtected.getText();

			if (this.tableParametres.isEditing())
			{
				this.tableParametres.getCellEditor().stopCellEditing();
			}

			int nbLignes = this.tableParametres.getRowCount();
			String[][] tab          = new String[nbLignes][2];

			for ( int lig = 0; lig < nbLignes; lig++ )
				for ( int col = 0; col < 2; col ++ )
					tab[lig][col] = (this.tableParametres.getValueAt(lig, col).toString()).trim();

			if ( !this.ctrl.estIdentifiant(nom) )
			{
				JOptionPane.showMessageDialog(this, "Nom de méthode invalide.", "Erreur", JOptionPane.ERROR_MESSAGE);
				return;
			}

			for ( int lig = 0; lig < nbLignes; lig++ )
			{
				if ( !this.ctrl.estIdentifiant(tab[lig][0].trim()) )
				{
					JOptionPane.showMessageDialog(this, "Nom de paramètre invalide : " + tab[lig][0], "Erreur", JOptionPane.ERROR_MESSAGE);
					return;
				}
			}
			if ( estAbstract && estStatique )
			{
				JOptionPane.showMessageDialog(this, "Une méthode ne peut pas être abstract et static à la fois.", "Erreur", JOptionPane.ERROR_MESSAGE);
				return;
			}


			if ( estAbstract && v.equals("private") )
			{
				JOptionPane.showMessageDialog(this, "Une méthode abstract ne peut pas être private.", "Erreur", JOptionPane.ERROR_MESSAGE);
				return;
			}

			if ( estAbstract && this.clsSelectionnee != null && !this.ctrl.peutAvoirMethodeAbstraite(this.clsSelectionnee) )
			{
				JOptionPane.showMessageDialog(this, "Une méthode abstract n'est possible que dans une classe abstract ou une interface.", "Erreur", JOptionPane.ERROR_MESSAGE);
				return;
			}

			if ( this.clsSelectionnee != null && !this.ctrl.changerMethode(this.clsSelectionnee, this.index, nom, retour, v, estStatique, estAbstract, tab) )
			{
				JOptionPane.showMessageDialog(this, "Refusé : une méthode " + nom + " avec les mêmes types de paramètres existe déjà,\nou deux paramètres ont le même nom");
				return;
			}

			this.ctrl.majIHM();

			JFrame f = (JFrame) SwingUtilities.getWindowAncestor(this);
			f.dispose();
		}

		if ( e.getSource() == this.btnSupprimerParam )
		{
			int ligne = this.tableParametres.getSelectedRow();

			if ( ligne != -1 )
				this.modeleParametre.removeRow(ligne);
			else
				JOptionPane.showMessageDialog(this, "Aucun paramètre n'a été sélectionée");
		}

		if ( e.getSource() == this.btnAjouterParam )
		{
			this.modeleParametre.addRow( new Object[]{"", "" });
		}
	}

	public void setIndex(int index)
	{
		this.index = index;
	}

	public void setNomClasse(String nom )
	{
		this.clsSelectionnee = nom;
	}

	public void insertUpdate( DocumentEvent e )
	{
		this.verifierChamp();
	}

	public void removeUpdate( DocumentEvent e )
	{
		this.verifierChamp();
	}

	public void changedUpdate( DocumentEvent e )
	{
		this.verifierChamp();
	}

	public void verifierChamp()
	{
		boolean valide = !this.txtNom.getText().trim().isEmpty();

		// Vérification de toutes les cellules du tableau
		for (int lig = 0; lig < this.tableParametres.getRowCount(); lig++)
		{
			for (int col = 0; col < this.tableParametres.getColumnCount(); col++)
			{
				String valeur = this.tableParametres.getValueAt(lig, col).toString();
				if (lig == this.tableParametres.getEditingRow() && col == this.tableParametres.getEditingColumn())
    				valeur = this.txtCellule.getText();   // cellule en cours de saisie
				
				if (valeur.toString().trim().isEmpty())
					valide = false;
			}
		}

		this.btnConfirmer.setEnabled(valide);
	}
	
}