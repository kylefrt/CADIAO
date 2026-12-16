package code.vue;

import code.Controleur;

import java.util.ArrayList;
import java.util.List;

import javax.swing.*;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;
import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;


public class PanelEdition extends JPanel implements ActionListener
{
	private static final String[] TAB_VISIBILITE = { "PUBLIC", "PRIVATE", "PROTECTED"};
	private static final String[] TAB_STEREOTYPE = { "CLASS", "INTERFACE", "ENUMERATION" };

	private Controleur            ctrl;
	
	private JButton               btnAjouterAttribut   ;
	private JButton               btnAjouterMethodes   ;
	private JButton               btnAppliquer         ;
	private ArrayList<JButton>    lstBtnRetirerAttribut;
	private ArrayList<JButton>    lstBtnRetirerMethode ;
	private ArrayList<JLabel>     lstAttributs         ; 
	private ArrayList<JLabel>     lstMethodes          ;
	private ArrayList<JCheckBox>  lstCheckBoxMethode  ;
	private ArrayList<JCheckBox>  lstCheckBoxAttribut ;
	private ArrayList<JButton>    lstBtnModifierAttributs ;
	private ArrayList<JButton>    lstBtnModifierMethodes  ;
	private JCheckBox             cbAttributAll;
	private JCheckBox             cbMethodeAll;
	private JCheckBox             cbAbstraite;

	private JTextField            txtNom;
	private JComboBox<String>     cbVisibilite;
	private JComboBox<String>     cbStereotype;

	private JFrame                frameSecondaire;
	
	private String                nameClasse           ;

	private PanelLiens            panelLiens;
	private boolean               modeLiens ;
	private boolean               estAbstraite;


	public PanelEdition( Controleur ctrl)
	{
		this.setPreferredSize( new Dimension ( 500, 0));
		
		this.ctrl = ctrl;
		this.nameClasse = null;

		this.setLayout(new BorderLayout(0, 10));
		this.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		
		/*------------------------------------- */
		/*      Création des composants         */
		/*------------------------------------- */

		this.lstBtnRetirerAttribut = new ArrayList<JButton>() ;
		this.lstBtnRetirerMethode  = new ArrayList<JButton>() ;

		this.lstAttributs = new ArrayList<JLabel>() ;
		this.lstMethodes  = new ArrayList<JLabel>() ;

		this.lstCheckBoxAttribut = new ArrayList<JCheckBox>() ;
		this.lstCheckBoxMethode  = new ArrayList<JCheckBox>() ; 

		this.lstBtnModifierAttributs = new ArrayList<JButton>() ;
		this.lstBtnModifierMethodes  = new ArrayList<JButton>() ;

		this.cbAttributAll = new JCheckBox( "Afficher tout", true ) ;
		this.cbMethodeAll  = new JCheckBox( "Afficher tout", true ) ;
		this.cbAbstraite   = new JCheckBox( "abstraite"    , false) ;


		this.txtNom       = new JTextField(20);
		this.cbVisibilite = new JComboBox<String>(TAB_VISIBILITE);
		this.cbStereotype = new JComboBox<String>(TAB_STEREOTYPE);

		this.frameSecondaire = null;

		this.panelLiens = new PanelLiens(this.ctrl);
		this.modeLiens  = false;
		/*------------------------------------- */
		/*     Activation des composants        */
		/*------------------------------------- */

		this.cbAttributAll.addActionListener(this) ; 
		this.cbMethodeAll .addActionListener(this) ;
		this.cbAbstraite  .addActionListener(this) ;

		this.majIhm(); 
		
	}


	public void actionPerformed ( ActionEvent e )
	{	
		if (e.getSource() == this.cbAttributAll)
		{
			setToutesCheckBox(this.lstCheckBoxAttribut, this.cbAttributAll.isSelected());
		}

		if (e.getSource() == this.cbMethodeAll)
		{
			setToutesCheckBox(this.lstCheckBoxMethode, this.cbMethodeAll.isSelected());
		}

		if(e.getSource() == this.cbAbstraite)
		{
			this.estAbstraite = this.cbAbstraite.isSelected();
		}

		if (this.lstCheckBoxAttribut.contains(e.getSource()))
		{
			mettreAJourCheckBoxGlobale(this.cbAttributAll, this.lstCheckBoxAttribut);
		}

		if (this.lstCheckBoxMethode.contains(e.getSource()))
		{
			mettreAJourCheckBoxGlobale(this.cbMethodeAll, this.lstCheckBoxMethode);
		}

		if ( e.getSource() ==  this.btnAjouterAttribut  )
		{
			PanelModification panelModification = new PanelModification(ctrl, null);

			panelModification.setNomClasse(this.nameClasse);

			this.ouvrirFenetre("Création d'attributs", panelModification);
		}

		if ( e.getSource() ==  this.btnAjouterMethodes )
		{

			PanelModifMethode panelModifMethode = new PanelModifMethode(ctrl, null, null);

			panelModifMethode.setNomClasse(this.nameClasse);

			this.ouvrirFenetre("Création de méthode", panelModifMethode);
			
		}


		int index = this.lstBtnModifierAttributs.indexOf( e.getSource());

		if( index != -1)
		{
			String[] infos = this.ctrl.getInfosAttribut( this.nameClasse, index );

			PanelModification panelModification = new PanelModification(this.ctrl, infos);

			panelModification.setIndex(index);
			panelModification.setNomClasse(this.nameClasse);
				
			this.ouvrirFenetre("Modifier attributs", panelModification);
		}


		int indexMethode = this.lstBtnModifierMethodes.indexOf( e.getSource());

		if( indexMethode != -1)
		{
			String[] infos = this.ctrl.getInfosMethodes( this.nameClasse, indexMethode );

			PanelModifMethode panelModifMethode = new PanelModifMethode(this.ctrl, infos, this.ctrl.getParametreMethode(this.nameClasse, indexMethode ));

			panelModifMethode.setIndex(indexMethode);
			panelModifMethode.setNomClasse(this.nameClasse);
				
			this.ouvrirFenetre("Modifier méthode", panelModifMethode);
		}

		if ( e.getSource() ==  this.btnAppliquer  )
		{
			String nom = this.txtNom.getText().trim();

			String stereotype = (String) this.cbStereotype.getSelectedItem();

			if ( this.ctrl.stereotypeIncompatible(this.nameClasse, stereotype) )
			{
				int choix = JOptionPane.showConfirmDialog(this, "Attention : des liens vers cette classe ne correspondent plus à " + stereotype + "\n( généralisation vers une interface, ou implémentation vers une classe ).\nAppliquer quand même ?", "Liens incohérents", JOptionPane.YES_NO_OPTION);

				if ( choix != JOptionPane.YES_OPTION )
					return;
			}

			if ( !this.ctrl.modifierClasse(this.nameClasse, nom, (String) this.cbVisibilite.getSelectedItem(), (String) this.cbStereotype.getSelectedItem(), this.estAbstraite))
			{
				JOptionPane.showMessageDialog(this, "Le nom de la classe est vide ou déjà utilisé", "Erreur", JOptionPane.ERROR_MESSAGE);
				return;
			}

			this.nameClasse = nom;

			for (int cpt = 0; cpt < this.lstCheckBoxAttribut.size(); cpt++)
				this.ctrl.setAttributMasque(this.nameClasse, cpt, !this.lstCheckBoxAttribut.get(cpt).isSelected());

			for (int cpt = 0; cpt < this.lstCheckBoxMethode.size(); cpt++)
				this.ctrl.setMethodeMasquee(this.nameClasse, cpt, !this.lstCheckBoxMethode.get(cpt).isSelected());

			this.ctrl.majIHM();
			this.ctrl.fermerPanelEdition();
		}


		for (int cpt = 0; cpt < this.lstBtnRetirerAttribut.size(); cpt++)
		{
			if (e.getSource() == this.lstBtnRetirerAttribut.get(cpt))
			{
				int choix = JOptionPane.showConfirmDialog(this,
									"Retirer l'attribut " + this.lstAttributs.get(cpt).getText() + " ?",
									"Confirmation", JOptionPane.YES_NO_OPTION);
								
				if (choix == JOptionPane.YES_OPTION)
					this.ctrl.retirerAttribut(this.nameClasse, cpt);
				return;

			}
		}

		for ( int cpt = 0; cpt < this.lstBtnRetirerMethode.size(); cpt++)
		{
			if (e.getSource() == this.lstBtnRetirerMethode.get(cpt))
			{
				int choix = JOptionPane.showConfirmDialog(this,
									"Retirer la methode " + this.lstMethodes.get(cpt).getText() + " ?",
									"Confirmation", JOptionPane.YES_NO_OPTION);

				if (choix == JOptionPane.YES_OPTION)
					this.ctrl.retirerMethode(this.nameClasse, cpt);
				return;
			}
			
		}

	}

	private void mettreAJourCheckBoxGlobale( JCheckBox cbAll , List<JCheckBox> checkBoxes) 
	{
		//Donnée
		boolean toutCoche ;

		//Instruction
		if ( checkBoxes.isEmpty() ){ return ;}

		toutCoche = true;
		for (JCheckBox cb : checkBoxes)
		{
			if (!cb.isSelected())
			{
				toutCoche = false;
				break;
			}
		}
		cbAll.setSelected(toutCoche);
	}

	private void setToutesCheckBox(List<JCheckBox> checkBoxes, boolean etat)
	{
		for (JCheckBox cb : checkBoxes)
		{
			cb.setSelected(etat);
		}
	}


	public void setNomClasseSelected ( String name )
	{
		this.nameClasse = name;
		this.modeLiens  = false;
		this.majIhm();
	}


	/* Vide le panel et affiche l'édition des liens ( sur la classe sélectionnée s'il y en a une ) */
	public void afficherLiens()
	{
		this.modeLiens = true;
		this.panelLiens.setNomClasse(this.nameClasse);
		this.majIhm();
	}

	public void majIhm() 
	{
		this.removeAll();


		this.lstBtnRetirerAttribut.clear();
		this.lstBtnRetirerMethode .clear();

		this.lstAttributs.clear();
		this.lstMethodes .clear();

		this.lstCheckBoxAttribut.clear();
		this.lstCheckBoxMethode .clear();

		this.lstBtnModifierAttributs.clear();
		this.lstBtnModifierMethodes .clear();


		if ( this.modeLiens )
		{
			this.panelLiens.majIhm();
			this.add(this.panelLiens, BorderLayout.CENTER);
 
			this.revalidate();
			this.repaint();
			return;
		}


		String[] infosClasse = null;

		if (this.nameClasse != null)
			infosClasse = this.ctrl.getInfosClasse(this.nameClasse);

		if ( infosClasse == null )
			this.nameClasse = null;

		
		// la fenêtre Ajouter / Modifier ne doit pas rester ouverte sur un état périmé
		if (this.frameSecondaire != null)
			this.frameSecondaire.dispose();
		// Aucune classe sélectionnée

		//if (infosClasse == null) 
		if (this.nameClasse == null) 
		{
			JLabel lblVide = new JLabel("Aucune classe sélectionnée", SwingConstants.CENTER);
			lblVide.setFont(lblVide.getFont().deriveFont(Font.ITALIC));
			this.add(lblVide, BorderLayout.CENTER);
		}
		else // Une classe est sélectionnée
		{

				
			/*------------------------------------- */
			/*      Création des composants         */
			/*------------------------------------- */
			List<String> attributs = this.ctrl.getTousLesAttributs (this.nameClasse);
			List<String> methodes  = this.ctrl.getToutesLesMethodes(this.nameClasse);

			this.btnAjouterAttribut = new JButton("+ Ajouter un attribut");
			this.btnAjouterMethodes = new JButton("+ Ajouter une méthode");
			this.btnAppliquer       = new JButton("Appliquer");

			// Haut : nom, visibilité et stéréotype de la classe
			this.txtNom      .setText(infosClasse[0]);
			this.cbVisibilite.setSelectedItem(infosClasse[1]);
			this.cbStereotype.setSelectedItem(infosClasse[2]);

			JPanel panelClasse = new JPanel(new GridLayout(4, 2, 5, 5));

			panelClasse.add(new JLabel("Nom :"       ));
			panelClasse.add(this.txtNom);
			panelClasse.add(new JLabel("Visibilité :"));
			panelClasse.add(this.cbVisibilite);
			panelClasse.add(new JLabel("Stéréotype :"));
			panelClasse.add(this.cbStereotype);
			panelClasse.add(new JLabel("Abstraite :"));
			panelClasse.add(this.cbAbstraite);

			// Bloc des attributs
			JPanel panelListeAttributs = new JPanel();
			panelListeAttributs.setLayout(new BoxLayout(panelListeAttributs, BoxLayout.Y_AXIS));

			for (int cpt = 0; cpt < attributs.size(); cpt++) 
			{
				JLabel    lbl                     = new JLabel(attributs.get(cpt));
				JButton   btnModificationAttribut = this.creerPetitBouton("Modifier");
				JButton   btnRetirer              = this.creerPetitBouton("Retirer");
				JCheckBox cbAttribut              = new JCheckBox("", !this.ctrl.estAttributMasque(this.nameClasse, cpt) );

				this.lstAttributs           .add(lbl);
				this.lstBtnRetirerAttribut  .add(btnRetirer);
				this.lstBtnModifierAttributs.add(btnModificationAttribut);
				this.lstCheckBoxAttribut    .add(cbAttribut);

				panelListeAttributs.add(this.creerLigne(cbAttribut, lbl, btnModificationAttribut, btnRetirer));

				btnRetirer             .addActionListener(this);
				btnModificationAttribut.addActionListener(this);
				cbAttribut             .addActionListener(this);
			}

			// Bloc des méthodes
			JPanel panelListeMethodes = new JPanel();
			panelListeMethodes.setLayout(new BoxLayout(panelListeMethodes, BoxLayout.Y_AXIS));

			for (int cpt = 0; cpt < methodes.size(); cpt++) 
			{
				JLabel    lbl                    = new JLabel(methodes.get(cpt));
				JButton   btn                    = this.creerPetitBouton("Retirer");
				JButton   btnModificationMethode = this.creerPetitBouton("Modifier"); 
				JCheckBox cbMethode              = new JCheckBox("", !this.ctrl.estMethodeMasquee(this.nameClasse, cpt));

				this.lstMethodes           .add(lbl);
				this.lstBtnRetirerMethode  .add(btn);
				this.lstBtnModifierMethodes.add(btnModificationMethode) ;
				this.lstCheckBoxMethode    .add(cbMethode) ; 

				panelListeMethodes.add(this.creerLigne(cbMethode, lbl, btnModificationMethode, btn));

				btn                   .addActionListener(this);
				btnModificationMethode.addActionListener(this);
				cbMethode             .addActionListener(this);
			}

			// Les cases "Afficher tout" reflètent l'état des cases de la classe
			this.cbAttributAll.setSelected(true);
			this.cbMethodeAll .setSelected(true);
			this.mettreAJourCheckBoxGlobale(this.cbAttributAll, this.lstCheckBoxAttribut);
			this.mettreAJourCheckBoxGlobale(this.cbMethodeAll , this.lstCheckBoxMethode );


			/*------------------------------------- */
			/*   Positionnement des composants      */
			/*------------------------------------- */

			// Centre : les deux sections l'une sous l'autre, avec défilement
			JPanel panelCentre = new JPanel();
			panelCentre.setLayout(new BoxLayout(panelCentre, BoxLayout.Y_AXIS));

			panelCentre.add(this.creerSection("Attributs", this.cbAttributAll, panelListeAttributs, this.btnAjouterAttribut));
			panelCentre.add(Box.createVerticalStrut(10));
			panelCentre.add(this.creerSection("Méthodes" , this.cbMethodeAll , panelListeMethodes , this.btnAjouterMethodes));
			panelCentre.add(Box.createVerticalGlue());

			JScrollPane scroll = new JScrollPane(panelCentre);
			scroll.setBorder(null);
			scroll.getVerticalScrollBar().setUnitIncrement(16);

			// Bas : bouton Appliquer
			JPanel panelBas = new JPanel(new FlowLayout(FlowLayout.CENTER));
			panelBas.add(this.btnAppliquer);

			this.add(panelClasse, BorderLayout.NORTH );
			this.add(scroll     , BorderLayout.CENTER);
			this.add(panelBas   , BorderLayout.SOUTH );

			/*------------------------------------- */
			/*     Activation des composants        */
			/*------------------------------------- */
			
			this.btnAjouterAttribut.addActionListener(this);
			this.btnAjouterMethodes.addActionListener(this);
			this.btnAppliquer.addActionListener(this);
		}

		this.revalidate();
		this.repaint();
	}


	private void ouvrirFenetre( String titre , JPanel contenu)
	{
		if (this.frameSecondaire == null)
		{
			this.frameSecondaire = new JFrame(titre);
			this.frameSecondaire.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		}

		this.frameSecondaire.setTitle(titre);
		this.frameSecondaire.setContentPane(contenu);
		this.frameSecondaire.pack();
		this.frameSecondaire.setVisible(true);
		this.frameSecondaire.toFront();// Remet la fenêtre au premier plan si elle était cachée
	} 

	/* Une ligne : [case] texte ............ [Modifier] [Retirer] */
	private JPanel creerLigne(JCheckBox cb, JLabel lbl, JButton btnModifier, JButton btnRetirer)
	{
		JPanel ligne = new JPanel(new BorderLayout(5, 0));

		cb .setToolTipText("Afficher dans le diagramme");
		lbl.setToolTipText(lbl.getText());   // texte complet au survol s'il est coupé

		JPanel panelBoutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
		panelBoutons.add(btnModifier);
		panelBoutons.add(btnRetirer);

		ligne.add(cb          , BorderLayout.WEST  );
		ligne.add(lbl         , BorderLayout.CENTER);
		ligne.add(panelBoutons, BorderLayout.EAST  );

		// la ligne garde sa hauteur naturelle (pas étirée)
		ligne.setMaximumSize(new Dimension(Integer.MAX_VALUE, ligne.getPreferredSize().height));
		ligne.setAlignmentX(Component.LEFT_ALIGNMENT);

		return ligne;
	}

	/* Une section encadrée : titre + "Afficher tout" en haut, liste, bouton "+ Ajouter" en bas */
	private JPanel creerSection(String titre, JCheckBox cbTout, JPanel panelListe, JButton btnAjouter)
	{
		JPanel section = new JPanel(new BorderLayout(0, 5));
		section.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createTitledBorder(titre),
			BorderFactory.createEmptyBorder(2, 5, 5, 5)));

		JPanel panelHaut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
		panelHaut.add(cbTout);

		JPanel panelAjout = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		panelAjout.add(btnAjouter);

		section.add(panelHaut , BorderLayout.NORTH );
		section.add(panelListe, BorderLayout.CENTER);
		section.add(panelAjout, BorderLayout.SOUTH );

		section.setMaximumSize(new Dimension(Integer.MAX_VALUE, section.getPreferredSize().height));
		section.setAlignmentX(Component.LEFT_ALIGNMENT);

		return section;
	}

	/* Petit bouton compact */
	private JButton creerPetitBouton(String texte)
	{
		JButton btn = new JButton(texte);
		btn.setMargin(new Insets(1, 4, 1, 4));
		btn.setFont(btn.getFont().deriveFont(11f));
		return btn;
	}
}