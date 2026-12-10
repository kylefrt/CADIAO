package code.vue;
import code.Controleur;


import java.util.ArrayList;
import java.util.List;

import javax.swing.*;


import java.awt.GridLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;


public class PanelEdition extends JPanel implements ActionListener
{
	private Controleur          ctrl;
	
	private JButton             btnAjouterAttribut   ;
	private JButton             btnAjouterMethodes   ;
	private JButton             btnAppliquer         ;
	private ArrayList<JButton>  lstBtnRetirerAttribut;
	private ArrayList<JButton>  lstBtnRetirerMethode ;
	private ArrayList<JLabel>   lstAttributs         ; 
	private ArrayList<JLabel>   lstMethodes          ;
	private String              nameClasse           ;


	public PanelEdition( Controleur ctrl)
	{
		this.setPreferredSize( new Dimension ( 350, 0));
		
		this.ctrl = ctrl;
		this.nameClasse = null;

		this.setLayout(new GridLayout(0, 1));

		this.lstBtnRetirerAttribut = new ArrayList<JButton>();
		this.lstBtnRetirerMethode = new ArrayList<JButton>();
		this.lstAttributs = new ArrayList<JLabel>();
		this.lstMethodes = new ArrayList<JLabel>();

		this.majIhm();
		
	}


	public void actionPerformed ( ActionEvent e )
	{
		if ( e.getSource() ==  this.btnAjouterAttribut  )
		{
			System.out.println("AJOUTER ATTRIBUT");
		}

		if ( e.getSource() ==  this.btnAjouterMethodes )
		{
			System.out.println("AJOUTER METHODES ");
		}

		if ( e.getSource() ==  this.btnAppliquer  )
		{
			System.out.println("APPLIQUER");
		}

		//Ont verifie le clic en parcourant le tableau 
		for (int cpt = 0; cpt < this.lstBtnRetirerAttribut.size(); cpt++)
		{
			if (e.getSource() == this.lstBtnRetirerAttribut.get(cpt) || e.getSource() == this.lstBtnRetirerMethode.get(cpt))
			{
				System.out.println("Bouton n°" + cpt + " cliqué");
			}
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

			this.add(new JLabel("Attributs :"));

			for (String attribut : attributs) 
			{
				JPanel ligne = new JPanel(new GridLayout(0, 2));

				JLabel lbl = new JLabel(attribut);
				JButton btn = new JButton("Retirer");

				this.lstAttributs.add(lbl);
				this.lstBtnRetirerAttribut.add(btn);

				btn.addActionListener(this);

				ligne.add(lbl);
				ligne.add(btn);

				this.add(ligne);
			}

			this.add(this.btnAjouterAttribut);

			this.add(new JLabel("Méthodes :"));

			for (String methode : methodes) 
			{
				JPanel ligne = new JPanel(new GridLayout(1, 2));

				JLabel lbl = new JLabel(methode);
				JButton btn = new JButton("Retirer");

				this.lstMethodes.add(lbl);
				this.lstBtnRetirerMethode.add(btn);

				btn.addActionListener(this);

				ligne.add(lbl);
				ligne.add(btn);

				this.add(ligne);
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
			
		}

		this.revalidate();
		this.repaint();
	}
}