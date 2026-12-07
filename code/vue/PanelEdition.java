package code.vue;

import java.util.ArrayList;

import javax.swing.JPanel;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.Label;

import javax.swing.JButton;
import javax.swing.JLabel;

public class PanelEdition extends JPanel
{
	private JButton             btnAjouterAttribut;
	private JButton             btnAjouterMethodes;
	private ArrayList<JButton>  tabBtnRetirerAttribut;
	private ArrayList<JButton>  tabBtnRetirerMethode;
	private JButton             btnAppliquer;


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

		this.tabBtnRetirerAttribut = new ArrayList<JButton>();
		this.tabBtnRetirerMethode  = new ArrayList<JButton>();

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
	}
}
