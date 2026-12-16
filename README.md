# CADIAO

Application Java organisée en **MVC** : un `Controleur`, une partie `metier` (logique de l'application ) ainsi qu'une partie `vue` ( l'interface graphique).

CADIAO est une application permettant de visualiser un diagramme UML à partir d'un ficher XML respectant à la lettre notre `dtd` **Cadiao.dtd**.

## Arborescance du projet

```
CADIAO
│   .gitignore                           # Fichier pour ignorer les .class
│   compile.list                         # Liste des fichiers .java à compiler
│   README.md
│   
├───code
│   │   Controleur.java                  # Main pour lancer l'application
│   │   
│   ├───metier                           # Logique de l'application
│   │       Attribut.java
│   │       Classe.java
│   │       Diagramme.java
│   │       DispositionAuto.java
│   │       EcritureXml.java
│   │       EStereotype.java
│   │       ETypeRelation.java
│   │       EVisibilite.java
│   │       FichierUml.java
│   │       LectureXml.java
│   │       Membre.java
│   │       Methode.java
│   │       Parametre.java
│   │       Regles.java
│   │       Relation.java
│   │       
│   └───vue                             # Interface graphique
│           FrameUML.java
│           PanelAffichage.java
│           PanelArboXml.java
│           PanelBoutons.java
│           PanelEdition.java
│           PanelLiens.java
│           PanelModification.java
│           PanelModifMethode.java
│           PanelZoom.java
│           
└───documents
    │   Bibliotheque.xml
    │   cadiao.dtd
    │   ManuelUtilisateur.odt
    │   Test.xml
    │   TestBugs.xml
    │   test_parametre_null.xml
    │   
    └───PDF
        test.ps
        test2.pdf
```

## Récupérer le projet sur GitHub

```bash
# Cloner le dépôt ( branche main )
git clone https://github.com/kylefrt/CADIAO.git

# Se placer dans le projet
cd CADIAO
```

## Compiler et exécuter

Depuis le dossier `CADIAO` (celui qui contient `compile.list`) :

```bash
# 1. Compiler tous les fichiers listés dans compile.list vers le dossier class/
javac -d ./class @compile.list

# 2. Se placer dans le dossier des classes compilées
cd class

# 3. Lancer l'application
java code/Controleur
```

### Prérequis

- **JDK** (`javac` et `java` disponibles dans le PATH)
```bash
java -version
javac -version
```

- Il faut aussi que **JDom2** soit intallé et disponible dans le PATH


## Générer la Javadoc

Depuis le dossier `code` :

```bash
# Javadoc publique (méthodes et classes publiques uniquement)
javadoc -encoding UTF-8 -charset UTF-8 -d doc metier\*.java

# Javadoc complète (inclut les membres privés, protégés et par défaut)
javadoc -private -encoding UTF-8 -charset UTF-8 -d doc metier\*.java
```
