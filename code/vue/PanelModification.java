package code.vue;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

import javax.swing.event.DocumentListener;
import javax.swing.event.DocumentEvent;

import javax.swing.*;

import code.Controleur;



public class PanelModification extends JPanel implements ActionListener, DocumentListener
{
	private Controleur   ctrl;
    
    private JTextField   txtNom;
    private JTextField   txtType;
    private JTextField   txtMultAttribut;
    private JRadioButton rbPublic;
    private JRadioButton rbPrivate;
    private JRadioButton rbProtected;
	private JRadioButton rbPackage;
    private JCheckBox    cbStatic;
    private JCheckBox    cbConstante;
    
    private JButton      btnAnnuler;
    private JButton      btnConfirmer;
	private JButton      btnEffacerTout;

	private Integer      indexBtn;
	private String       clsSelectionnee;


    public PanelModification ( Controleur ctrl, String[] s)
	{
        this.setLayout(new BorderLayout());
        this.setSize( new Dimension( 700, 700));
        this.setLocation( 300, 300 );
        
		/*------------------------------------- */
		/*      Création des composants         */
		/*------------------------------------- */
		
		this.indexBtn = null;
		this.ctrl = ctrl;

		this.txtMultAttribut = new JTextField(30);
		this.txtNom          = new JTextField(30);
		this.txtType         = new JTextField(30);

		this.rbPrivate       = new JRadioButton("private");
		this.rbProtected     = new JRadioButton("protected");
		this.rbPublic        = new JRadioButton("public");
		this.rbPackage       = new JRadioButton("Package");

		ButtonGroup btg = new ButtonGroup();
		btg.add(this.rbPrivate);
		btg.add(this.rbPublic);
		btg.add(this.rbProtected);
		btg.add(this.rbPackage);

		this.rbPrivate.setSelected(true);
		
        JPanel panelBtn  = new JPanel();
        JPanel panelRadioB = new JPanel(new FlowLayout());
        JPanel panelCheckBox = new JPanel();
        

		this.cbConstante     = new JCheckBox("constante");
		this.cbStatic        = new JCheckBox("static");

		this.btnAnnuler      = new JButton("Annuler");
		this.btnEffacerTout  = new JButton("Effacer tout");
		this.btnConfirmer    = new JButton("Confirmer");
		this.btnConfirmer.setEnabled(false);
		
		if ( s != null )
		{
			this.txtNom.setText(s[0]);
			this.txtType.setText(s[1]);

			if(s[2] != null)
				this.txtMultAttribut.setText(s[2]);

			this.rbPublic.setSelected(s[3].equals("PUBLIC"));
			this.rbPrivate.setSelected(s[3].equals("PRIVATE"));
			this.rbProtected.setSelected(s[3].equals("PROTECTED"));
			this.rbPackage.setSelected(s[3].equals("PACKAGE"));

			this.cbStatic.setSelected(Boolean.parseBoolean(s[5]));
			this.cbConstante.setSelected(Boolean.parseBoolean(s[4]));

			this.verifierChamp();
		}

        /*-------------------------------------*/
		/*   Positionnement des composants    */
		/*-------------------------------------*/
		panelRadioB = new JPanel(new GridLayout(1,2));

		panelRadioB.add(new JLabel("Visibilité :"));
		panelRadioB.add(this.rbPrivate);
		panelRadioB.add(this.rbProtected);
		panelRadioB.add(this.rbPublic);
		panelRadioB.add(this.rbPackage);


		// Partie gauche : les champs
		JPanel panelLabel = new JPanel(new GridLayout(3, 1));
		JPanel panelSaisie = new JPanel(new GridLayout(3, 1, 0, 15));

		panelLabel.add(new JLabel("Nom :"));
		panelSaisie.add(this.txtNom);

		panelLabel.add(new JLabel("Type :"));
		panelSaisie.add(this.txtType);

		panelLabel.add(new JLabel("Multiplicité :"));
		panelSaisie.add(this.txtMultAttribut);


		// Partie supérieure
		JPanel panelHaut = new JPanel(new BorderLayout(20, 10));

		panelHaut.add(panelRadioB, BorderLayout.NORTH);
		panelHaut.add(panelLabel, BorderLayout.WEST);
		panelHaut.add(panelSaisie, BorderLayout.CENTER);


		// Partie inférieure : cases à cocher
		 panelCheckBox = new JPanel(new FlowLayout());

		panelCheckBox.add(this.cbStatic);
		panelCheckBox.add(this.cbConstante);


		// Boutons
		 panelBtn = new JPanel(new FlowLayout());

		panelBtn.add(this.btnAnnuler);
		panelBtn.add(this.btnEffacerTout);
		panelBtn.add(this.btnConfirmer);
		


		// Partie centrale
		JPanel panelBas = new JPanel(new GridLayout(2, 1));

		panelBas.add(panelCheckBox);
		panelBas.add(panelBtn);


		// Assemblage final
		this.setLayout(new BorderLayout(15, 20));

		this.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

		this.add(panelHaut, BorderLayout.CENTER);
		this.add(panelBas, BorderLayout.SOUTH);
     

		/*------------------------------------- */
		/*     Activation des composants        */
		/*------------------------------------- */

		this.btnAnnuler  .addActionListener(this);
		this.btnConfirmer.addActionListener(this);
		this.btnEffacerTout.addActionListener(this);

		this.txtNom .getDocument().addDocumentListener(this);
		this.txtType.getDocument().addDocumentListener(this);


        this.setVisible(true);
	}

	public void actionPerformed ( ActionEvent e )
	{

		if ( e.getSource() == this.btnEffacerTout )
		{
			this.rbPrivate.setSelected(true);

			this.txtNom         .setText("");
			this.txtType        .setText("");
			this.txtMultAttribut.setText("");

			this.cbStatic.setSelected   (false);
			this.cbConstante.setSelected(false);
		}
		
		if ( e.getSource() == this.btnAnnuler )
		{
			Window fenetre = SwingUtilities.getWindowAncestor(this);
			fenetre.dispose();
		}

		if( e.getSource() == this.btnConfirmer )
		{
			if ( this.cbConstante.isSelected())
				this.txtNom.setText( this.txtNom.getText().toUpperCase());

			String nom = this.txtNom.getText().trim();
			String type = this.txtType.getText().trim();
			String v = "private";
			String m = null;

			if ( !this.ctrl.estIdentifiant(nom) )
			{
				JOptionPane.showMessageDialog(this, "Nom d'attribut invalide : lettres, chiffres et _ seulement, sans espace.", "Erreur", JOptionPane.ERROR_MESSAGE);
				return;
			}

			if ( this.rbPublic.isSelected())
				v = this.rbPublic.getText();
			
			if ( this.rbProtected.isSelected())
				v = this.rbProtected.getText();
			
			if ( this.rbPackage.isSelected())
				v = this.rbPackage.getText();
			
			Boolean estStatic = this.cbStatic   .isSelected();
			Boolean estConst  = this.cbConstante.isSelected();

			if ( !this.txtMultAttribut.getText().trim().isEmpty() )
				m = this.txtMultAttribut.getText().trim();


			if ( m != null && !this.estMultValide(m) )
			{
				JOptionPane.showMessageDialog(this, "Multiplicité invalide.\nExemples : 1, *, 0..1, 1..*");
				return;
			}

			if ( this.clsSelectionnee != null && !this.ctrl.changerAttribut( this.clsSelectionnee, this.indexBtn, nom, type, m, v, estStatic, estConst ) )
			{
				JOptionPane.showMessageDialog(this, "Un attribut nommé " + nom + " existe déjà dans cette classe");
				return;
			}
		
			this.ctrl.majIHM();

			JFrame f = (JFrame) SwingUtilities.getWindowAncestor(this);
			f.dispose();
		}
	}

	public void setIndex(int index)
	{
		this.indexBtn = index;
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
		boolean b = !this.txtNom.getText().trim().isEmpty() && !this.txtType.getText().trim().isEmpty();
		this.btnConfirmer.setEnabled( b );
	}

	// Vrai si le texte n'est fait que de chiffres ( et n'est pas vide )
	private boolean estNombre ( String s )
	{
		if ( s.isEmpty() ) return false;

		for ( int i = 0; i < s.length(); i++ )
			if ( !Character.isDigit(s.charAt(i)) ) return false;

		return true;
	}

	// Multiplicité valide : 1   *   0..1   1..*
	private boolean estMultValide ( String m )
	{
		if ( m.equals("*") ) return true;

		int pos = m.indexOf("..");

		if ( pos == -1 ) return this.estNombre(m);          // juste un nombre

		String debut = m.substring(0, pos);                 // avant les ..
		String fin   = m.substring(pos + 2);                // après les ..

		return this.estNombre(debut) && ( fin.equals("*") || this.estNombre(fin) );
	}


}