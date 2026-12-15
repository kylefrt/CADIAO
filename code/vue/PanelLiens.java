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


/* Contenu du PanelEdition en mode « liens » :
   choix d'une classe, puis une carte modifiable par lien de cette classe */
public class PanelLiens extends JPanel implements ActionListener
{
	private static final String[] TAB_TYPE        = { "ASSOCIATION", "GENERALISATION", "IMPLEMENTATION" };
	private static final String   AUCUNE          = "(aucune)";

	private Controleur                    ctrl;

	private JComboBox<String>             cbClasse;
	private JPanel                        panelListe;
	private JButton                       btnAjouterLien;
	private JButton                       btnAnnuler;
	private JButton                       btnAppliquer;

	private String                        nomClasse;

	// Une case par carte affichée ( listes parallèles, comme dans PanelEdition )
	private ArrayList<Integer>            lstIndex        ;   // index de la relation dans le diagramme, null si nouveau lien
	private ArrayList<JPanel>             lstCartes       ;
	private ArrayList<JComboBox<String>>  lstCbDepart     ;
	private ArrayList<JComboBox<String>>  lstCbType       ;
	private ArrayList<JComboBox<String>>  lstCbArrive     ;
	private ArrayList<JComboBox<String>>  lstCbAssoc      ;
	private ArrayList<JTextField>         lstTxtMultDepart;
	private ArrayList<JTextField>         lstTxtMultArrive;
	private ArrayList<JTextField>         lstTxtRoleDepart;
	private ArrayList<JTextField>         lstTxtRoleArrive;
	private ArrayList<JButton>            lstBtnRetirer   ;

	// Relations existantes retirées, supprimées seulement au clic sur Appliquer
	private ArrayList<Integer>            lstIndexARetirer;


	public PanelLiens( Controleur ctrl )
	{
		this.ctrl      = ctrl;
		this.nomClasse = null;

		this.setLayout(new BorderLayout(0, 10));

		/*------------------------------------- */
		/*      Création des composants         */
		/*------------------------------------- */

		this.lstIndex         = new ArrayList<Integer>();
		this.lstCartes        = new ArrayList<JPanel>();
		this.lstCbDepart      = new ArrayList<JComboBox<String>>();
		this.lstCbType        = new ArrayList<JComboBox<String>>();
		this.lstCbArrive      = new ArrayList<JComboBox<String>>();
		this.lstCbAssoc       = new ArrayList<JComboBox<String>>();
		this.lstTxtMultDepart = new ArrayList<JTextField>();
		this.lstTxtMultArrive = new ArrayList<JTextField>();
		this.lstTxtRoleDepart = new ArrayList<JTextField>();
		this.lstTxtRoleArrive = new ArrayList<JTextField>();
		this.lstBtnRetirer    = new ArrayList<JButton>();
		this.lstIndexARetirer = new ArrayList<Integer>();

		this.cbClasse       = new JComboBox<String>();
		this.btnAjouterLien = new JButton("+ Ajouter un lien");
		this.btnAnnuler     = new JButton("Annuler");
		this.btnAppliquer   = new JButton("Appliquer");

		this.panelListe = new JPanel();
		this.panelListe.setLayout(new BoxLayout(this.panelListe, BoxLayout.Y_AXIS));

		/*------------------------------------- */
		/*     Activation des composants        */
		/*------------------------------------- */

		this.cbClasse      .addActionListener(this);
		this.btnAjouterLien.addActionListener(this);
		this.btnAnnuler    .addActionListener(this);
		this.btnAppliquer  .addActionListener(this);
	}


	public void actionPerformed ( ActionEvent e )
	{
		if ( e.getSource() == this.cbClasse )
		{
			this.nomClasse = (String) this.cbClasse.getSelectedItem();
			this.majIhm();
			return;
		}

		if ( e.getSource() == this.btnAjouterLien )
		{
			this.ajouterCarte(null, null);
			this.placerCartes();

			// on montre la nouvelle carte
			JPanel carte = this.lstCartes.get(this.lstCartes.size() - 1);
			SwingUtilities.invokeLater(() -> carte.scrollRectToVisible(carte.getBounds(null)));
			return;
		}

		if ( e.getSource() == this.btnAnnuler )
		{
			this.majIhm();   // recharge les liens depuis le diagramme
			return;
		}

		if ( e.getSource() == this.btnAppliquer )
		{
			this.appliquer();
			return;
		}

		int indexType = this.lstCbType.indexOf(e.getSource());

		if ( indexType != -1 )
		{
			this.activerChamps(indexType);
			return;
		}

		int indexRetirer = this.lstBtnRetirer.indexOf(e.getSource());

		if ( indexRetirer != -1 )
		{
			int choix = JOptionPane.showConfirmDialog(this,
								"Retirer le lien " + this.getTexteLien(indexRetirer) + " ?",
								"Confirmation", JOptionPane.YES_NO_OPTION);

			if ( choix == JOptionPane.YES_OPTION )
				this.retirerCarte(indexRetirer);
		}
	}


	/* Classe affichée à l'ouverture du mode « liens » ( null : la première du diagramme ) */
	public void setNomClasse ( String nom )
	{
		this.nomClasse = nom;
	}


	/* Reconstruit tout le panel à partir du diagramme */
	public void majIhm()
	{
		this.removeAll();
		this.viderCartes();

		List<String> lstNomClasses = this.ctrl.getNomClasse();

		// Aucune classe : rien à relier
		if ( lstNomClasses.isEmpty() )
		{
			JLabel lblVide = new JLabel("Aucune classe dans le diagramme", SwingConstants.CENTER);
			lblVide.setFont(lblVide.getFont().deriveFont(Font.ITALIC));
			this.add(lblVide, BorderLayout.CENTER);

			this.revalidate();
			this.repaint();
			return;
		}

		if ( this.nomClasse == null || !lstNomClasses.contains(this.nomClasse) )
			this.nomClasse = lstNomClasses.get(0);

		this.ctrl.selectionnerClasseLiens(this.nomClasse);



		// Remplissage de la liste des classes sans déclencher actionPerformed
		this.cbClasse.removeActionListener(this);
		this.cbClasse.removeAllItems();

		for ( String nom : lstNomClasses )
			this.cbClasse.addItem(nom);

		this.cbClasse.setSelectedItem(this.nomClasse);
		this.cbClasse.addActionListener(this);

		// Une carte par lien de la classe
		for ( Integer index : this.ctrl.getIndexRelations(this.nomClasse) )
			this.ajouterCarte(index, this.ctrl.getInfosRelation(index));

		/*------------------------------------- */
		/*   Positionnement des composants      */
		/*------------------------------------- */

		// Haut : choix de la classe
		JPanel panelClasse = new JPanel(new GridLayout(1, 2, 5, 5));
		panelClasse.add(new JLabel("Liens de la classe :"));
		panelClasse.add(this.cbClasse);

		// Centre : les cartes puis le bouton d'ajout, avec défilement
		JPanel panelAjout = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		panelAjout.add(this.btnAjouterLien);
		panelAjout.setAlignmentX(Component.LEFT_ALIGNMENT);
		panelAjout.setMaximumSize(new Dimension(Integer.MAX_VALUE, panelAjout.getPreferredSize().height));

		this.panelListe.setAlignmentX(Component.LEFT_ALIGNMENT);

		JPanel panelCentre = new JPanel();
		panelCentre.setLayout(new BoxLayout(panelCentre, BoxLayout.Y_AXIS));

		panelCentre.add(this.panelListe);
		panelCentre.add(Box.createVerticalStrut(5));
		panelCentre.add(panelAjout);
		panelCentre.add(Box.createVerticalGlue());

		JScrollPane scroll = new JScrollPane(panelCentre);
		scroll.setBorder(null);
		scroll.getVerticalScrollBar().setUnitIncrement(16);

		// Bas : Annuler / Appliquer
		JPanel panelBas = new JPanel(new FlowLayout(FlowLayout.CENTER));
		panelBas.add(this.btnAnnuler);
		panelBas.add(this.btnAppliquer);

		this.add(panelClasse, BorderLayout.NORTH );
		this.add(scroll     , BorderLayout.CENTER);
		this.add(panelBas   , BorderLayout.SOUTH );

		this.placerCartes();
	}


	/*------------------------------------- */
	/*        Gestion des cartes            */
	/*------------------------------------- */

	/* Ajoute une carte : infos == null pour un nouveau lien partant de la classe choisie */
	private void ajouterCarte ( Integer index, String[] infos )
	{
		List<String> lstNomClasses = this.ctrl.getNomClasse();

		JComboBox<String> cbDepart = new JComboBox<String>(lstNomClasses.toArray(new String[0]));
		JComboBox<String> cbArrive = new JComboBox<String>(lstNomClasses.toArray(new String[0]));
		JComboBox<String> cbType   = new JComboBox<String>(TAB_TYPE);
		JComboBox<String> cbAssoc  = new JComboBox<String>();

		JTextField txtMultDepart = new JTextField(5);
		JTextField txtMultArrive = new JTextField(5);
		JTextField txtRoleDepart = new JTextField(5);
		JTextField txtRoleArrive = new JTextField(5);

		JButton btnRetirer = this.creerPetitBouton("Retirer");

		cbAssoc.addItem(AUCUNE);
		for ( String nom : lstNomClasses )
			cbAssoc.addItem(nom);

		if ( infos != null )   // lien existant
		{
			cbType  .setSelectedItem(infos[0]);
			cbDepart.setSelectedItem(infos[1]);
			cbArrive.setSelectedItem(infos[2]);

			txtMultDepart.setText(infos[3]);
			txtMultArrive.setText(infos[4]);

			if ( infos[5] != null ) txtRoleDepart.setText(infos[5]);
			if ( infos[6] != null ) txtRoleArrive.setText(infos[6]);
			if ( infos[7] != null ) cbAssoc.setSelectedItem(infos[7]);
		}
		else                   // nouveau lien : la classe choisie vers une autre classe
		{
			cbType  .setSelectedItem("ASSOCIATION");
			cbDepart.setSelectedItem(this.nomClasse);

			for ( String nom : lstNomClasses )
			{
				if ( !nom.equals(this.nomClasse) )
				{
					cbArrive.setSelectedItem(nom);
					break;
				}
			}

			txtMultDepart.setText("1");
			txtMultArrive.setText("1");
		}

		// Grille : côté départ | milieu | côté arrivée
		JPanel panelGrille = new JPanel(new GridLayout(4, 3, 5, 3));

		panelGrille.add(this.creerLabelCentre("Départ" ));
		panelGrille.add(this.creerLabelCentre("Type"   ));
		panelGrille.add(this.creerLabelCentre("Arrivée"));

		panelGrille.add(cbDepart);
		panelGrille.add(cbType  );
		panelGrille.add(cbArrive);

		panelGrille.add(txtMultDepart);
		panelGrille.add(this.creerLabelCentre("Multiplicité"));
		panelGrille.add(txtMultArrive);

		panelGrille.add(txtRoleDepart);
		panelGrille.add(this.creerLabelCentre("Rôle"));
		panelGrille.add(txtRoleArrive);

		// Bas de la carte : classe d'association ............ [Retirer]
		JPanel panelAssoc = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
		panelAssoc.add(new JLabel("Classe d'association :"));
		panelAssoc.add(cbAssoc);

		JPanel panelBoutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
		panelBoutons.add(btnRetirer);

		JPanel panelBasCarte = new JPanel(new BorderLayout(5, 0));
		panelBasCarte.add(panelAssoc  , BorderLayout.CENTER);
		panelBasCarte.add(panelBoutons, BorderLayout.EAST  );

		JPanel carte = new JPanel(new BorderLayout(0, 5));
		carte.add(panelGrille  , BorderLayout.CENTER);
		carte.add(panelBasCarte, BorderLayout.SOUTH );

		carte.setAlignmentX(Component.LEFT_ALIGNMENT);

		this.lstIndex        .add(index);
		this.lstCartes       .add(carte);
		this.lstCbDepart     .add(cbDepart);
		this.lstCbType       .add(cbType);
		this.lstCbArrive     .add(cbArrive);
		this.lstCbAssoc      .add(cbAssoc);
		this.lstTxtMultDepart.add(txtMultDepart);
		this.lstTxtMultArrive.add(txtMultArrive);
		this.lstTxtRoleDepart.add(txtRoleDepart);
		this.lstTxtRoleArrive.add(txtRoleArrive);
		this.lstBtnRetirer   .add(btnRetirer);

		this.activerChamps(this.lstCartes.size() - 1);

		cbType    .addActionListener(this);
		btnRetirer.addActionListener(this);
	}

	/* Enlève la carte n°cpt ( la relation existante ne sera retirée qu'à l'application ) */
	private void retirerCarte ( int cpt )
	{
		if ( this.lstIndex.get(cpt) != null )
			this.lstIndexARetirer.add(this.lstIndex.get(cpt));

		this.lstIndex        .remove(cpt);
		this.lstCartes       .remove(cpt);
		this.lstCbDepart     .remove(cpt);
		this.lstCbType       .remove(cpt);
		this.lstCbArrive     .remove(cpt);
		this.lstCbAssoc      .remove(cpt);
		this.lstTxtMultDepart.remove(cpt);
		this.lstTxtMultArrive.remove(cpt);
		this.lstTxtRoleDepart.remove(cpt);
		this.lstTxtRoleArrive.remove(cpt);
		this.lstBtnRetirer   .remove(cpt);

		this.placerCartes();
	}

	private void viderCartes()
	{
		this.lstIndex        .clear();
		this.lstCartes       .clear();
		this.lstCbDepart     .clear();
		this.lstCbType       .clear();
		this.lstCbArrive     .clear();
		this.lstCbAssoc      .clear();
		this.lstTxtMultDepart.clear();
		this.lstTxtMultArrive.clear();
		this.lstTxtRoleDepart.clear();
		this.lstTxtRoleArrive.clear();
		this.lstBtnRetirer   .clear();
		this.lstIndexARetirer.clear();
	}

	/* Remet les cartes dans la liste et renumérote leurs titres */
	private void placerCartes()
	{
		this.panelListe.removeAll();

		if ( this.lstCartes.isEmpty() )
		{
			JLabel lblVide = new JLabel("Aucun lien pour cette classe");
			lblVide.setFont(lblVide.getFont().deriveFont(Font.ITALIC));
			lblVide.setAlignmentX(Component.LEFT_ALIGNMENT);
			this.panelListe.add(lblVide);
		}

		for ( int cpt = 0; cpt < this.lstCartes.size(); cpt++ )
		{
			JPanel carte = this.lstCartes.get(cpt);
			String titre = this.lstIndex.get(cpt) == null ? "Nouveau lien" : "Lien " + (cpt + 1);

			carte.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createTitledBorder(titre),
				BorderFactory.createEmptyBorder(2, 5, 5, 5)));

			// la carte garde sa hauteur naturelle (pas étirée)
			carte.setMaximumSize(new Dimension(Integer.MAX_VALUE, carte.getPreferredSize().height));

			if ( cpt > 0 )
				this.panelListe.add(Box.createVerticalStrut(10));

			this.panelListe.add(carte);
		}

		this.revalidate();
		this.repaint();
	}

	/* Multiplicités, rôles et classe d'association n'ont de sens que pour une association */
	private void activerChamps ( int cpt )
	{
		boolean estAssociation = "ASSOCIATION".equals(this.lstCbType.get(cpt).getSelectedItem());

		this.lstTxtMultDepart.get(cpt).setEnabled(estAssociation);
		this.lstTxtMultArrive.get(cpt).setEnabled(estAssociation);
		this.lstTxtRoleDepart.get(cpt).setEnabled(estAssociation);
		this.lstTxtRoleArrive.get(cpt).setEnabled(estAssociation);
		this.lstCbAssoc      .get(cpt).setEnabled(estAssociation);
	}


	/*------------------------------------- */
	/*        Application des changements   */
	/*------------------------------------- */

	private void appliquer()
	{
		// 1. Vérification de toutes les cartes avant de toucher au diagramme
		for ( int cpt = 0; cpt < this.lstCartes.size(); cpt++ )
		{
			String erreur = this.verifierCarte(cpt);

			if ( erreur != null )
			{
				JOptionPane.showMessageDialog(this, this.getTexteLien(cpt) + " :\n" + erreur, "Erreur", JOptionPane.ERROR_MESSAGE);
				return;
			}
		}

		// 2. Modification des liens existants ( les index ne bougent pas encore )
		for ( int cpt = 0; cpt < this.lstCartes.size(); cpt++ )
			if ( this.lstIndex.get(cpt) != null )
				this.envoyerCarte(cpt, this.lstIndex.get(cpt));

		// 3. Suppression, du plus grand index au plus petit pour ne pas décaler les suivants
		this.lstIndexARetirer.sort(null);

		for ( int cpt = this.lstIndexARetirer.size() - 1; cpt >= 0; cpt-- )
			this.ctrl.retirerRelation(this.lstIndexARetirer.get(cpt));

		// 4. Création des nouveaux liens ( ajoutés en fin de liste )
		for ( int cpt = 0; cpt < this.lstCartes.size(); cpt++ )
			if ( this.lstIndex.get(cpt) == null )
				this.envoyerCarte(cpt, null);

		this.ctrl.majIHM();   // redessine le diagramme et recharge ce panel
	}

	/* Envoie la carte n°cpt au contrôleur ( index null : création ) */
	private void envoyerCarte ( int cpt, Integer index )
	{
		String assoc = (String) this.lstCbAssoc.get(cpt).getSelectedItem();

		this.ctrl.changerRelation( index,
		                           (String) this.lstCbType  .get(cpt).getSelectedItem(),
		                           (String) this.lstCbDepart.get(cpt).getSelectedItem(),
		                           (String) this.lstCbArrive.get(cpt).getSelectedItem(),
		                           this.lstTxtMultDepart.get(cpt).getText().trim(),
		                           this.lstTxtMultArrive.get(cpt).getText().trim(),
		                           this.texteOuNull(this.lstTxtRoleDepart.get(cpt)),
		                           this.texteOuNull(this.lstTxtRoleArrive.get(cpt)),
		                           AUCUNE.equals(assoc) ? null : assoc );
	}

	/* Retourne le message d'erreur de la carte n°cpt, ou null si elle est correcte */
	private String verifierCarte ( int cpt )
	{
		String type   = (String) this.lstCbType  .get(cpt).getSelectedItem();
		String depart = (String) this.lstCbDepart.get(cpt).getSelectedItem();
		String arrive = (String) this.lstCbArrive.get(cpt).getSelectedItem();
		String assoc  = (String) this.lstCbAssoc .get(cpt).getSelectedItem();

		if ( depart == null || arrive == null )
			return "Choisissez une classe de départ et une classe d'arrivée.";

		// Doublon avec une autre carte du panel
		for ( int autre = 0; autre < cpt; autre++ )
		{
			if ( this.ctrl.estMemeLien(type, depart, arrive,
			                           (String) this.lstCbType  .get(autre).getSelectedItem(),
			                           (String) this.lstCbDepart.get(autre).getSelectedItem(),
			                           (String) this.lstCbArrive.get(autre).getSelectedItem()) )
				return "Ce lien est en double avec le lien " + (autre + 1) + ".";
		}

		// Doublon avec un lien du diagramme qui n'est pas affiché ici
		// ( on ignore les liens des cartes, déjà comparés, et ceux qui vont être retirés )
		List<Integer> lstIgnores = new ArrayList<Integer>(this.lstIndexARetirer);
		
		for ( Integer index : this.lstIndex )
			if ( index != null )
				lstIgnores.add(index);

		if ( this.ctrl.existeRelation(type, depart, arrive, lstIgnores) )
			return "Ce lien existe déjà dans le diagramme.";

		if ( !type.equals("ASSOCIATION") )
		{
			if ( depart.equals(arrive) )
				return "Une classe ne peut pas hériter d'elle-même ni s'implémenter.";

			if ( type.equals("IMPLEMENTATION") && !"INTERFACE".equals(this.ctrl.getInfosClasse(arrive)[2]) )
				return "La classe d'arrivée d'une implémentation doit être une interface.";

			return null;
		}

		String multDepart = this.lstTxtMultDepart.get(cpt).getText().trim();
		String multArrive = this.lstTxtMultArrive.get(cpt).getText().trim();

		if ( !this.estMultipliciteValide(multDepart) || !this.estMultipliciteValide(multArrive) )
			return "Multiplicité invalide ( exemples : 1, *, 0..1, 1..* ).";

		String roleDepart = this.lstTxtRoleDepart.get(cpt).getText().trim();
		String roleArrive = this.lstTxtRoleArrive.get(cpt).getText().trim();

		if ( ( !roleDepart.isEmpty() && !this.ctrl.estIdentifiant(roleDepart) ) ||
		     ( !roleArrive.isEmpty() && !this.ctrl.estIdentifiant(roleArrive) ) )
			return "Rôle invalide : lettres, chiffres et _ seulement, sans espace.";

		if ( !AUCUNE.equals(assoc) && ( assoc.equals(depart) || assoc.equals(arrive) ) )
			return "La classe d'association doit être différente des deux classes reliées.";

		return null;
	}


	/*------------------------------------- */
	/*        Petites méthodes utiles       */
	/*------------------------------------- */

		/* Multiplicité valide : *, n ( n > 0 ), n..m ( n <= m, m > 0 ) ou n..* */
	private boolean estMultipliciteValide ( String mult )
	{
		if ( mult.equals("*") )
			return true;

		int pos = mult.indexOf("..");

		// Une seule valeur : 1, 5, ...
		if ( pos == -1 )
			return this.estEntier(mult) && Integer.parseInt(mult) > 0;

		String min = mult.substring(0, pos);
		String max = mult.substring(pos + 2);

		if ( !this.estEntier(min) )
			return false;

		if ( max.equals("*") )
			return true;

		if ( !this.estEntier(max) )
			return false;

		return Integer.parseInt(max) > 0 && Integer.parseInt(min) <= Integer.parseInt(max);
	}

	/* true si le texte n'a que des chiffres de 0 à 9 ( 9 au plus, pour tenir dans un int ) */
	private boolean estEntier ( String texte )
	{
		if ( texte.isEmpty() || texte.length() > 9 )
			return false;

		for ( int cpt = 0; cpt < texte.length(); cpt++ )
			if ( texte.charAt(cpt) < '0' || texte.charAt(cpt) > '9' )
				return false;

		return true;
	}

	/* Texte court d'une carte, ex : Livre -> Document */
	private String getTexteLien ( int cpt )
	{
		return this.lstCbDepart.get(cpt).getSelectedItem() + " -> " + this.lstCbArrive.get(cpt).getSelectedItem();
	}

	private String texteOuNull ( JTextField txt )
	{
		String texte = txt.getText().trim();
		return texte.isEmpty() ? null : texte;
	}

	private JLabel creerLabelCentre ( String texte )
	{
		JLabel lbl = new JLabel(texte, SwingConstants.CENTER);
		lbl.setFont(lbl.getFont().deriveFont(11f));
		return lbl;
	}

	/* Petit bouton compact ( même rendu que dans PanelEdition ) */
	private JButton creerPetitBouton ( String texte )
	{
		JButton btn = new JButton(texte);
		btn.setMargin(new Insets(1, 4, 1, 4));
		btn.setFont(btn.getFont().deriveFont(11f));
		return btn;
	}
}
