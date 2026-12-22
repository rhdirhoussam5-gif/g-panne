# Guide d'utilisation : Gestion des pannes

## Installation

1. Dans SSMS, exécuter `sql/gestion_pannes.sql`. Attention : le script supprime et recrée les tables.
2. Copier `src/main/resources/db.properties.example` en `db.properties` et mettre le mot de passe du login `gpanne_user`.
3. Dans IntelliJ, lancer la classe `Launcher`.

## Se connecter

Entrer l'email et le mot de passe, puis cliquer sur « Se connecter ». Le menu à gauche montre seulement les écrans du rôle.

| Rôle | Email | Mot de passe |
|---|---|---|
| Administrateur | admin@gpanne.local | admin123 |
| Technicien | tech@gpanne.local | tech123 |
| Employé | employe@gpanne.local | employe123 |

![Connexion](captures/1-connexion.png)

## Employé

**Déclarer une panne** : choisir l'équipement et la priorité, écrire la description, puis cliquer sur « Déclarer ». La date est remplie automatiquement.

![Déclarer une panne](captures/2-declarer.png)

**Mes déclarations** : voir le statut de ses pannes et le technicien en charge.

![Mes déclarations](captures/3-mes-declarations.png)

## Technicien

**Pannes à traiter** : choisir une panne déclarée et cliquer sur « Prendre ». Elle passe EN_COURS. Quand la réparation est finie, la choisir dans « Mes pannes en cours » et cliquer sur « Résoudre ».

![Pannes à traiter](captures/4-a-traiter.png)

## Administrateur

**Tableau de bord** : nombre de pannes par statut (visible aussi par le technicien).

![Tableau de bord](captures/5-tableau-de-bord.png)

**Équipements** : remplir le formulaire et cliquer sur « Ajouter », ou choisir une ligne pour la modifier ou la supprimer. L'historique des pannes de l'équipement choisi s'affiche en bas. Un équipement qui a des pannes ne peut pas être supprimé : cocher « Hors service ».

![Équipements](captures/6-equipements.png)

**Toutes les pannes** : rechercher (puis Entrée), filtrer par statut ou priorité, modifier ou annuler une panne. Une panne résolue ou annulée n'est plus modifiable. « Exporter en CSV » enregistre les pannes affichées.

![Toutes les pannes](captures/7-toutes-les-pannes.png)

**Utilisateurs** : créer, modifier ou supprimer les comptes. Pour garder l'ancien mot de passe, laisser le champ vide.

![Utilisateurs](captures/8-utilisateurs.png)

## État des équipements (automatique)

| Action | État de l'équipement |
|---|---|
| Panne déclarée | EN_PANNE |
| Panne prise par un technicien | EN_REPARATION |
| Panne résolue ou annulée | EN_SERVICE (s'il n'a pas d'autre panne ouverte) |
