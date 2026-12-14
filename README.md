# BibliOs

BibliOs simule une borne de prêt en libre-service. L’usager s’identifie, saisit le code RFID de chaque exemplaire et choisit s’il souhaite un reçu. L’application fonctionne hors ligne. JavaFX gère l’interface et SQLite conserve les prêts sur le poste.

![Deux exemplaires sélectionnés sur la borne BibliOs](docs/emprunt.png)

## Ouvrir le projet dans Eclipse

Le dépôt est un projet Eclipse complet. Il faut un [JDK 21](https://adoptium.net/temurin/releases/?version=21) et [Eclipse IDE for Java Developers](https://www.eclipse.org/downloads/packages/). L’archive contient les modules JavaFX et le pilote SQLite, sans Maven ni Gradle.

1. Choisir **File → Import → General → Existing Projects into Workspace** et sélectionner le dossier `biblioos`, qui contient `.project`.
2. Lancer l’application avec la configuration **BibliOs**. Les configurations du projet figurent en tête de la liste du bouton **Run** de la barre d’outils, et dans **Run → Run Configurations…**.
3. Lancer les tests avec la configuration **BibliOs - tests**.

Le dépôt vise les modules JavaFX de Linux. Sous Windows ou macOS, le premier lancement corrige `.classpath` et s’arrête avec un message dans la console. Sélectionner le projet, appuyer sur **F5**, puis relancer. La commande `java -jar BibliOs.jar --eclipse`, exécutée avant l’import, produit le même résultat.

Si Eclipse ne trouve aucun JDK 21, l’ajouter dans **Window → Preferences → Java → Installed JREs**. Un JDK plus récent convient aussi : le projet compile alors en Java 21, comme les scripts.

| Fichier | Rôle dans Eclipse |
|---|---|
| `.project` | Nom du projet et nature Java. |
| `.classpath` | Dossiers sources `src`, `resources` et `tests`, environnement JavaSE-21, pilote SQLite et modules JavaFX de la plateforme. Sortie dans `build/eclipse`. |
| `.settings/org.eclipse.jdt.core.prefs` | Conformité Java 21 avec l’option `--release`. Sans ce fichier, Eclipse suit la version du JDK installé. |
| `.settings/org.eclipse.core.resources.prefs` | Encodage UTF-8 des sources, quel que soit le système. |
| [eclipse/BibliOs.launch](eclipse/BibliOs.launch) | Lance `biblios.Main`. |
| [eclipse/BibliOs - tests.launch](eclipse/BibliOs%20-%20tests.launch) | Lance `TestBorne` avec `-ea`. Sans cette option, les assertions ne s’exécutent pas et `TestBorne` refuse de démarrer. |

Les deux configurations désactivent `-XstartOnFirstThread`, une option qu’Eclipse ajoute sous macOS et qui bloque JavaFX. Un lancement par **Run As → Java Application** fonctionne aussi, mais sous macOS il faut décocher cette option dans l’onglet **Arguments**.

Eclipse compile dans `build/eclipse`. Les scripts de compilation ci-dessous produisent le JAR de distribution.

## Lancement hors Eclipse

| Système | Architecture du JDK | Lancement depuis le dossier du projet |
|---|---|---|
| Windows | x64 | `Lancer.bat` |
| macOS sur Mac Intel | x64 | `sh Lancer.command` |
| macOS sur Mac Apple Silicon | ARM64 | `sh Lancer.command` |
| Linux avec GTK 3 | x64 | `sh Lancer.command` |

Le dossier `lib/` doit rester à côté de `BibliOs.jar`. Sur Fedora, la commande `sudo dnf install java-21-openjdk-devel gtk3` installe les prérequis. Après extraction de l’archive, les commandes suivantes fonctionnent depuis le dossier `biblioos` sur les trois systèmes.

```sh
java -version
java -jar BibliOs.jar
```

## Fonctionnement du prêt

Les deux comptes fictifs permettent de vérifier qu’un exemplaire prêté à un usager devient indisponible pour l’autre.

| Usager | Compte | NIP |
|---|---|---|
| Sara | `sara123` | `12345` |
| Oscar | `oscar456` | `54321` |

La carte de test renseigne le compte. Le NIP se saisit au clavier ou sur le pavé numérique. Une fois la session ouverte, la saisie d’un RFID à huit chiffres simule la lecture d’une puce. Le bouton **Lire la puce** du catalogue transmet le même code au contrôleur.

Le catalogue contient deux exemplaires de *La peste*. Leurs codes, `12345678` et `01234567`, désignent deux objets physiques distincts. Les deux peuvent figurer dans un même prêt. Une seconde lecture du même code laisse la sélection intacte. Le programme traite les RFID comme des chaînes de caractères pour conserver le zéro initial.

### Diagramme de séquence UML

```mermaid
sequenceDiagram
    participant V as Fenetre
    participant B as Borne
    participant C as Catalogue
    participant P as Pret
    participant D as SQLite
    V->>B: identifier(compte, nip)
    B->>D: identifier(compte, nip)
    D-->>B: Usager
    B->>P: Création du prêt
    loop Chaque puce présentée
        V->>B: saisirExemplaire(code)
        B->>C: chercher(code)
        C-->>B: Exemplaire
        B->>D: indisponibles()
        D-->>B: RFID déjà prêtés
        alt Exemplaire disponible
            B->>P: ajouter(exemplaire)
            P-->>B: Ajout ou refus du doublon
        else Exemplaire déjà prêté
            B-->>V: Motif du refus
        end
    end
    V->>B: finaliser()
    B->>D: enregistrer(pret, jour)
    alt Transaction validée
        D-->>B: Écriture confirmée
        B->>P: confirmer(jour)
        B-->>V: Prêt validé, échéances disponibles
    else Conflit sur un RFID
        D-->>B: Annulation de la transaction
        B-->>V: Sélection à vérifier
    end
```

La date affichée pendant la saisie est provisoire. **Finaliser l’emprunt** enregistre toutes les copies dans une seule transaction. Si une autre session a déjà emprunté l’une des puces dans la même base, SQLite annule l’ensemble des écritures du prêt en cours. L’échéance est fixée à 14 jours après la validation.

Avant validation, **Réinitialiser** abandonne la sélection. Après validation, la fermeture de la session conserve le prêt. L’usager peut imprimer le reçu, l’enregistrer au format texte ou terminer sans reçu.

[Diagramme de séquence système](docs/sequence.svg) · [Diagramme de classes](docs/classes.svg) · [Catalogue](docs/catalogue.png) · [Reçu](docs/recu.png)

## Responsabilités des classes

BibliOs suit le modèle MVC. La répartition des responsabilités reprend les principes GRASP du contrôleur, du créateur et de l’expert en information. Le contrat `Depot` limite le couplage entre les règles de prêt et SQLite.

| Classe | Responsabilité |
|---|---|
| [Main](src/biblios/Main.java) | Détermine l’architecture du JDK, choisit les modules JavaFX et lance l’application. Dans Eclipse, corrige `.classpath` si les modules JavaFX visent une autre plateforme. L’option `--eclipse` fait la même correction depuis le JAR. |
| [ApplicationBorne](src/biblios/ApplicationBorne.java) | Ouvre la base au démarrage, crée la bibliothèque, affiche la fenêtre et ferme la connexion à la sortie. |
| [Bibliotheque](src/biblios/metier/Bibliotheque.java) | Charge les exemplaires auprès du dépôt, construit le catalogue et le transmet à la borne. |
| [Borne](src/biblios/metier/Borne.java) | Contrôle la session. Elle identifie l’usager, vérifie la disponibilité des exemplaires et demande au dépôt d’enregistrer le prêt. |
| [Catalogue](src/biblios/metier/Catalogue.java) | Indexe les exemplaires par RFID. Il refuse les codes mal formés, inconnus ou en double au chargement. |
| [Livre](src/biblios/metier/Livre.java) | Regroupe le titre, l’auteur, l’édition, l’année de parution et le nombre de pages communs aux copies d’une édition. |
| [Exemplaire](src/biblios/metier/Exemplaire.java) | Associe une puce de huit chiffres à la notice d’un livre. |
| [Usager](src/biblios/metier/Usager.java) | Représente le titulaire du compte par son nom et son identifiant. Le NIP reste dans le dépôt. |
| [Pret](src/biblios/metier/Pret.java) | Conserve les exemplaires choisis, refuse les doublons, autorise les retraits avant validation et calcule l’échéance. |
| [Depot](src/biblios/metier/Depot.java) | Définit les opérations de chargement, d’identification, de consultation des disponibilités et d’enregistrement. |
| [SQLite](src/biblios/donnees/SQLite.java) | Crée les tables, importe le catalogue initial et exécute les requêtes et les transactions. |
| [Fenetre](src/biblios/vue/Fenetre.java) | Affiche les étapes de l’emprunt et leur progression, transmet les saisies à la borne et présente les erreurs sous le champ concerné. |
| [Materiel](src/biblios/vue/Materiel.java) | Dessine la borne, la carte, la tablette et l’icône de la fenêtre. Le voyant change quand la saisie RFID devient active, et le reçu sort de la fente à la validation. |
| [Clavier](src/biblios/vue/Clavier.java) | Dirige les touches du pavé numérique vers le champ actif, NIP ou RFID. |
| [CatalogueVue](src/biblios/vue/CatalogueVue.java) | Filtre les exemplaires par titre, auteur, code ou disponibilité, signale le statut par une pastille nommée et renvoie le RFID choisi à la fenêtre. |
| [Recu](src/biblios/vue/Recu.java) | Prépare le même récapitulatif pour l’affichage, l’impression et l’enregistrement en texte. |
| [Style](src/biblios/vue/Style.java) | Définit la typographie, les couleurs, les dimensions des commandes, le repère de focus au clavier et les mouvements. |
| [TestBorne](tests/TestBorne.java) | Vérifie les règles de prêt et la persistance dans une base temporaire indépendante des données du poste. |

## Interface

Chaque écran indique l’étape en cours par trois segments et un libellé. Sous chaque champ, une ligne d’aide cède la place au message d’erreur, précédé d’une pastille rouge. Le formulaire ne bouge donc pas quand une erreur apparaît. Les titres longs passent sur deux lignes dans la liste du prêt. Les dates ne sont jamais tronquées.

Les mouvements restent courts. Un bouton cède à l’appui en 100 ms et revient en 160 ms. Un nouvel écran apparaît en fondu de 150 ms, mais la lecture d’une puce ne recharge pas l’écran : seule la ligne ajoutée se pose dans la liste. Le reçu sort de la fente en 450 ms, une fois par prêt. L’option `-Dbiblios.mouvementReduit=true` conserve les fondus et retire les déplacements.

## Compilation et tests

| Environnement | Commande |
|---|---|
| PowerShell sous Windows | `.\build.bat` |
| Terminal sous macOS ou Linux | `sh build.sh test` |

Les deux commandes reconstruisent `BibliOs.jar` et lancent les tests avec les assertions Java activées. Un test simule deux sessions qui sélectionnent la même copie. Si la seconde valide avant la première, la première doit échouer sans bloquer les autres copies de sa sélection.

Les sources ont été compilées sous Linux avec les quatre jeux de modules. Sous Linux, Eclipse IDE 2026-12 (4.42) avec un JDK 25 importe le projet, le compile en Java 21 sans avertissement et exécute les deux configurations. Le même essai a vérifié la correction de `.classpath` à partir des modules Windows. Les essais natifs Windows et macOS, Eclipse avec un JDK 21 et l’impression sur papier restent à effectuer.

## Données locales

Au premier démarrage, SQLite importe [catalogue.tsv](resources/catalogue.tsv). Sur les onze exemplaires, *1984* et *Design Patterns* sont déjà prêtés à Oscar. Le prototype ne gère pas les retours physiques.

La base se trouve dans `~/.biblios/borne.db` sous Linux et macOS, ou dans `%USERPROFILE%\.biblios\borne.db` sous Windows. Une modification du fichier TSV ne change pas une base existante. Pour repartir du catalogue initial, fermer la borne, renommer la base, puis relancer l’application. Les comptes et NIP sont fictifs et stockés en clair.

## Dépendances incluses

- [OpenJFX 21.0.6](https://repo.maven.apache.org/maven2/org/openjfx/) fournit les modules base, graphics et controls. [Licence](lib/licences/OpenJFX.txt).
- [SQLite JDBC 3.49.1.0](https://repo.maven.apache.org/maven2/org/xerial/sqlite-jdbc/3.49.1.0/) fournit le pilote Xerial et les bibliothèques natives SQLite.
- [Atkinson Hyperlegible](https://github.com/google/fonts/tree/main/ofl/atkinsonhyperlegible) est la police de l’interface. [Licence](resources/fonts/OFL.txt).
