package code.vue;

import java.util.ArrayList;

import javax.swing.JPanel;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.Label;

import javax.swing.JButton;
import javax.swing.JLabel;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class PanelEdition extends JPanel implements ActionListener
{
	private JButton             btnAjouterAttribut   ;
	private JButton             btnAjouterMethodes   ;
	private ArrayList<JButton>  lstBtnRetirerAttribut;
	private ArrayList<JButton>  lstBtnRetirerMethode ;
	private JButton             btnAppliquer         ;
	private boolean             estSelectionne       ; 


	public PanelEdition()
	{
		this.setLayout(new GridLayout(14,1));
		
		/*------------------------------------- */
		/*      Création des composants         */
		/*------------------------------------- */
		//Création des boutons
		this.btnAjouterAttribut = new JButton("Ajouter un attribut");
		this.btnAjouterMethodes = new JButton("Ajouter une méthode");
		this.btnAppliquer       = new JButton("Appliquer");

		this.lstBtnRetirerAttribut = new ArrayList<JButton>();
		this.lstBtnRetirerMethode  = new ArrayList<JButton>();

		//Panel
		JPanel panelAttribut = new JPanel();
		panelAttribut.setLayout(new GridLayout(1,2));

		//A modifier 
		panelAttribut.add(new JLabel("-numéro : int"));
		panelAttribut.add(new JButton("Retirer"));

		JPanel panelMethode = new JPanel();
		panelMethode.setLayout(new GridLayout(1,2));

		//A modifier 
		panelMethode.add(new JLabel("+commander : Article"));
		panelMethode.add(new JButton("Retirer"));

		/*------------------------------------- */
		/*   Positionnement des composants      */
		/*------------------------------------- */

		
		this.add(new Label("nom de la classe : ")); //il faudra récuperer le nom de la classe
		this.add(new Label("Atributs : "));
		this.add(new Label());
		this.add(panelAttribut);
		this.add(new Label());
		this.add(this.btnAjouterAttribut);

		this.add(new Label("Méthodes : "));
		this.add(new Label());
		this.add(panelMethode);	
		this.add(new Label());
		this.add(this.btnAjouterMethodes);
		this.add(new Label());
		this.add(new Label());

		this.add(this.btnAppliquer);

		/*------------------------------------- */
		/*     Activation des composants        */
		/*------------------------------------- */

		this.btnAjouterAttribut.addActionListener(this) ; 
		this.btnAjouterMethodes.addActionListener(this) ;
		this.btnAppliquer.      addActionListener(this) ; 

		for(int cpt = 0 ; cpt < this.lstBtnRetirerAttribut.size() ; cpt ++ )
		{
			this.lstBtnRetirerAttribut.get(cpt).addActionListener(this); 
			this.lstBtnRetirerMethode.get(cpt).addActionListener(this) ; 
		}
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

		///Ont verifie le clic en parcourant le tableau 
		for (int cpt = 0; cpt < this.lstBtnRetirerAttribut.size(); cpt++)
		{
			if (e.getSource() == this.lstBtnRetirerAttribut.get(cpt) || e.getSource() == this.lstBtnRetirerMethode.get(cpt))
			{
				System.out.println("Bouton n°" + cpt + " cliqué");
			}
		}
	}
}
