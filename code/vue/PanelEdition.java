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
	private ArrayList<JButton>    lstBtnModifierMethodes         ;
	private JCheckBox             cbAttributAll;
	private JCheckBox             cbMethodeAll;
	
	private String                nameClasse           ;

	private PanelModification     panelModif;


	public PanelEdition( Controleur ctrl)
	{
		this.setPreferredSize( new Dimension ( 350, 0));
		
		this.ctrl = ctrl;
		this.nameClasse = null;

		this.setLayout(new GridLayout(0, 1));
		
		/*------------------------------------- */
		/*      Création des composants         */
		/*------------------------------------- */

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

		/*------------------------------------- */
		/*     Activation des composants        */
		/*------------------------------------- */

		this.cbAttributAll.addActionListener(this) ; 
		this.cbMethodeAll .addActionListener(this);

		this.majIhm();
		System.out.println(lstBtnModifierAttributs.size());
		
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
			JFrame frameModif = new JFrame("Création d'attribut");

			frameModif.setContentPane(new PanelModification(null));


			frameModif.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    
			frameModif.pack();
			frameModif.setVisible(true);
		}

		if ( e.getSource() ==  this.btnAjouterMethodes )
		{
			JFrame frameModifMethode = new JFrame("Création d'une méthode");

			frameModifMethode.setContentPane(new PanelModifMethode(null));


			frameModifMethode.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    
			frameModifMethode.pack();
			frameModifMethode.setVisible(true);
		}

		for(JButton btn : this.lstBtnModifierAttributs)
		{
			if(e.getSource() == btn)
			{
				JFrame frameModif = new JFrame("Modification d'attribut");

				frameModif.setContentPane(new PanelModification(null));


				frameModif.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		
				frameModif.pack();
				frameModif.setVisible(true);
			}
		}

		for(JButton btnMethode : this.lstBtnModifierMethodes)
		{
			if(e.getSource() == btnMethode)
			{
				JFrame frameModifMethode = new JFrame("Modification de la méthode");

				frameModifMethode.setContentPane(new PanelModifMethode(null));


				frameModifMethode.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		
				frameModifMethode.pack();
				frameModifMethode.setVisible(true);
			}
		}

		if ( e.getSource() ==  this.btnAppliquer  )
		{
			for (int cpt = 0; cpt < this.lstCheckBoxAttribut.size(); cpt++)
				this.ctrl.setAttributMasque(this.nameClasse, cpt, !this.lstCheckBoxAttribut.get(cpt).isSelected());

			for (int cpt = 0; cpt < this.lstCheckBoxMethode.size(); cpt++)
				this.ctrl.setMethodeMasquee(this.nameClasse, cpt, !this.lstCheckBoxMethode.get(cpt).isSelected());

			this.ctrl.majIHM();
		}

		for (int cpt = 0; cpt < this.lstBtnRetirerAttribut.size(); cpt++)
		{
			if (e.getSource() == this.lstBtnRetirerAttribut.get(cpt))
			{
				System.out.println("Bouton retirer attribut n°" + cpt + " cliqué");
			}
		}

		for (int cpt = 0; cpt < this.lstBtnRetirerMethode.size(); cpt++)
		{
			if (e.getSource() == this.lstBtnRetirerMethode.get(cpt))
			{
				System.out.println("Bouton retirer méthode n°" + cpt + " cliqué");
			}
		}


		//majAttribut();
		//majMethode();		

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
			List<String> attributs = this.ctrl.getTousLesAttributs (this.nameClasse);
			List<String> methodes  = this.ctrl.getToutesLesMethodes(this.nameClasse);

			this.btnAjouterAttribut = new JButton("Ajouter un attribut");
			this.btnAjouterMethodes = new JButton("Ajouter une méthode");
			this.btnAppliquer       = new JButton("Appliquer");
			


			/*------------------------------------- */
			/*   Positionnement des composants      */
			/*------------------------------------- */

			this.add(new JLabel("Nom de la classe : " + this.nameClasse));

			JPanel panelAttribut = new JPanel( new BorderLayout());

			panelAttribut.add( new JLabel("Attributs :"), BorderLayout.CENTER );
			panelAttribut.add( this.cbAttributAll       , BorderLayout.EAST   );

			this.add(panelAttribut);

			for (int cpt = 0; cpt < attributs.size(); cpt++) 
			{
				JPanel ligne = new JPanel(new GridLayout(0, 4));

				JLabel    lbl = new JLabel(attributs.get(cpt));
				JButton   btnModificationAttribut = new JButton("Modifier"); 
				JButton   btnRetirer      = new JButton("Retirer");
				JCheckBox cbAttribut      = new JCheckBox("Afficher", !this.ctrl.estAttributMasque(this.nameClasse, cpt) );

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
			panelMethode.add( this.cbMethodeAll      , BorderLayout.EAST   );

			this.add(panelMethode);

			for (int cpt = 0; cpt < methodes.size(); cpt++) 
			{
				JPanel ligne = new JPanel(new GridLayout(0, 4));

				JLabel lbl = new JLabel(methodes.get(cpt));
				JButton btn = new JButton("Retirer");
				JButton   btnModificationMethode = new JButton("Modifier"); 
				JCheckBox cbMethode = new JCheckBox("Afficher", !this.ctrl.estMethodeMasquee(this.nameClasse, cpt));
				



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
}