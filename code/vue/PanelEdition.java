package code.vue;
import code.Controleur;


import java.util.ArrayList;
import java.util.List;

import javax.swing.*;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;


public class PanelEdition extends JPanel implements ActionListener
{
	private Controleur          ctrl;
	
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

	private JFrame                frameSecondaire;
	
	private String                nameClasse           ;

	private PanelModification     panelModif;


	public PanelEdition( Controleur ctrl)
	{
		this.setPreferredSize( new Dimension ( 350, 0));
		
		this.ctrl = ctrl;
		this.nameClasse = null;

		this.setLayout(new GridLayout(0, 1));

		this.lstBtnRetirerAttribut = new ArrayList<JButton>()  ;
		this.lstBtnRetirerMethode = new ArrayList<JButton>()   ;
		this.lstAttributs = new ArrayList<JLabel>()            ;
		this.lstMethodes = new ArrayList<JLabel>()             ;
		this.lstCheckBoxAttribut = new ArrayList<JCheckBox>() ;
		this.lstCheckBoxMethode = new ArrayList<JCheckBox>()   ; 
		this.lstBtnModifierAttributs = new ArrayList<JButton>();
		this.lstBtnModifierMethodes = new ArrayList<JButton>();

		this.cbAttributAll = new JCheckBox( "Afficher tout", true );
		this.cbMethodeAll  = new JCheckBox( "Afficher tout", true );

		this.frameSecondaire = null;

		this.majIhm();
		System.out.println(lstBtnModifierAttributs.size());
		
	}


	public void actionPerformed ( ActionEvent e )
	{
		if ( e.getSource() ==  this.btnAjouterAttribut  )
		{
			this.ouvrirFenetre("Création d'attributs", new PanelModification(ctrl, null));
		}

		if ( e.getSource() ==  this.btnAjouterMethodes )
		{

			this.ouvrirFenetre("Créer méthode", new PanelModifMethode(ctrl, null, null));
			
		}


		int index = this.lstBtnModifierAttributs.indexOf( e.getSource());

		if( index != -1)
		{
			String[] infos = this.ctrl.getInfosAttribut( this.nameClasse, index );
				
			this.ouvrirFenetre("Modifier attributs", new PanelModification(ctrl, infos));
		}


		int indexMethode = this.lstBtnModifierMethodes.indexOf( e.getSource());

		if( indexMethode != -1)
		{
			String[] infos = this.ctrl.getInfosMethodes( this.nameClasse, indexMethode );
				
			this.ouvrirFenetre("Modifier méthode", new PanelModifMethode(ctrl, infos, ctrl.getParametreMethode(this.nameClasse, indexMethode )));
		}

		if ( e.getSource() ==  this.btnAppliquer  )
		{
			System.out.println("APPLIQUER");
		}
	}


	public void setNomClasseSelected ( String name )
	{
		this.nameClasse = name;
		this.majIhm();
	}


	public void majIhm() 
	{
		this.removeAll();

		this.lstBtnRetirerAttribut.clear();
		this.lstBtnRetirerMethode.clear();
		this.lstAttributs.clear();
		this.lstMethodes.clear();
		this.lstCheckBoxAttribut.clear();
		this.lstCheckBoxMethode.clear();
		this.lstBtnModifierAttributs.clear();
		this.lstBtnModifierMethodes.clear();

		// Aucune classe sélectionnée

		if (this.nameClasse == null) 
		{
			this.add(new JLabel("Aucune classe sélectionnée"));
		}
		else // Une classe est sélectionnée
		{
				
			/*------------------------------------- */
			/*      Création des composants         */
			/*------------------------------------- */
			List<String> attributs = this.ctrl.getNomAttribut(this.nameClasse);
			List<String> methodes  = this.ctrl.getNomMethode (this.nameClasse);

			this.btnAjouterAttribut = new JButton("Ajouter un attribut");
			this.btnAjouterMethodes = new JButton("Ajouter une méthode");
			this.btnAppliquer       = new JButton("Appliquer");
			


			/*------------------------------------- */
			/*   Positionnement des composants      */
			/*------------------------------------- */

			this.add(new JLabel("Nom de la classe : " + this.nameClasse));

			JPanel panelAttribut = new JPanel( new BorderLayout());

			panelAttribut.add( new JLabel("Attributs :"), BorderLayout.CENTER );
			panelAttribut.add( this.cbMethodeAll        , BorderLayout.EAST   );

			this.add(panelAttribut);

			for (String attribut : attributs) 
			{
				JPanel ligne = new JPanel(new GridLayout(0, 4));

				JLabel    lbl = new JLabel(attribut);
				JButton   btnModificationAttribut = new JButton("Modifier"); 
				JButton   btnRetirer      = new JButton("Retirer");
				JCheckBox cbAttribut      = new JCheckBox("Afficher", true );

				this.lstAttributs           .add(lbl);
				this.lstBtnRetirerAttribut  .add(btnRetirer);
				this.lstBtnModifierAttributs.add(btnModificationAttribut);
				this.lstCheckBoxAttribut    .add(cbAttribut);

				
				ligne.add(lbl);
				ligne.add(btnRetirer);
				ligne.add(btnModificationAttribut);
				ligne.add(cbAttribut) ; 

				this.add(ligne);

				btnRetirer             .addActionListener(this);
				btnModificationAttribut.addActionListener(this);
				
				cbAttribut.addActionListener(this);

			}


			this.add(this.btnAjouterAttribut);

			JPanel panelMethode = new JPanel( new BorderLayout());

			panelMethode.add( new JLabel("Méthodes :"), BorderLayout.CENTER );
			panelMethode.add( this.cbAttributAll      , BorderLayout.EAST   );

			this.add(panelMethode);

			for (String methode : methodes) 
			{
				JPanel ligne = new JPanel(new GridLayout(0, 4));

				JLabel lbl = new JLabel(methode);
				JButton btn = new JButton("Retirer");
				JButton   btnModificationMethode = new JButton("Modifier"); 
				JCheckBox cbMethode = new JCheckBox("Afficher",true);
				



				this.lstMethodes.add(lbl);
				this.lstBtnRetirerMethode.add(btn);
				this.lstBtnModifierMethodes.add(btnModificationMethode) ;
				this.lstCheckBoxMethode.add(cbMethode) ; 
				

				btn.addActionListener(this);

				ligne.add(lbl);
				ligne.add(btn);
				ligne.add(btnModificationMethode) ; 
				ligne.add(cbMethode) ; 
			

				this.add(ligne);
				btnModificationMethode.addActionListener(this);
			}

			
			this.add(this.btnAjouterMethodes);
			this.add( new JLabel());
			this.add(this.btnAppliquer);

			/*------------------------------------- */
			/*     Activation des composants        */
			/*------------------------------------- */
			
			this.btnAjouterAttribut.addActionListener(this);
			this.btnAjouterMethodes.addActionListener(this);
			this.btnAppliquer.addActionListener(this);
			this.cbAttributAll.addActionListener(this);
			this.cbMethodeAll.addActionListener(this);
			
		}

		this.revalidate();
		this.repaint();
	}

	private void ouvrirFenetre(String titre, JPanel contenu)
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
		this.frameSecondaire.toFront(); // Remet la fenêtre au premier plan si elle était cachée
	}
}