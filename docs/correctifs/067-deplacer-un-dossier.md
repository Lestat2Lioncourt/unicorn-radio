# 067 — Déplacer un dossier dans un autre

Le 2026-12-09. « Sur l'appli TV, il y a une option bien pratique qui
permet de déplacer un dossier dans un autre dossier, on peut mettre ça en
place ? » Sur le bureau, le clic droit sur un dossier propose « Déplacer
dans ». L'application ne savait que créer, renommer, supprimer, monter et
descendre un dossier.

## Ce qui est décidé

Le bureau déplace un dossier par une commande réservée à sa page, qui
désigne les dossiers par leur numéro. Le téléphone parle au serveur par
gestes, qui désignent les dossiers par leur chemin, et le contrat n'a pas
de geste pour déplacer un dossier. Plutôt que d'en ajouter un côté serveur,
le téléphone refait le déplacement avec les gestes existants. Un geste
« déplacer un dossier » côté serveur reste possible plus tard.

## Ce qui change

- **« Déplacer vers… »** dans le menu d'un dossier, après « Renommer ».
  La liste : « Mes radios (tout en haut) », puis tous les dossiers par
  leur chemin. Grisés : le dossier lui-même, ses descendants, et celui où
  il est déjà.
- Le dossier part avec ses stations, dans leur ordre, et ses
  sous-dossiers ; il se place en dernier parmi ses nouveaux frères.
- Un dossier du même nom à l'arrivée : refusé, avec un message qui
  demande d'en renommer un d'abord. Deux frères n'ont jamais le même nom.
- **Apparié**, le journal porte au serveur, d'un bloc : la création du
  dossier à sa nouvelle place et de ses sous-dossiers, ses stations
  rangées dans leur ordre, l'ordre des sous-dossiers, puis la suppression
  de l'ancien. Le résultat est le même des deux côtés.

Version 1.12.0.4, code 109, en essai.

## Fichiers

`serveur/MesRadios.kt` (`deplacerDossier`), `MainActivity.kt`,
`res/values/strings.xml`, `res/values-fr/strings.xml`,
`app/build.gradle.kts`.

## Vérification

À relancer : installer `pkg/unicorn-radio-1.12.0.4-debug.apk`.

- Sans serveur : un dossier avec deux stations et un sous-dossier,
  « Déplacer vers… » un autre dossier. Il y est, en dernier, avec ses
  stations dans le même ordre et son sous-dossier ; il n'est plus à son
  ancienne place.
- « Déplacer vers… » : le dossier, ses sous-dossiers et son parent sont
  grisés.
- Le ramener « tout en haut » : il revient à la racine, en dernier.
- Un dossier « Rock » vers un dossier qui a déjà un « Rock » : message,
  rien ne bouge.
- Apparié : déplacer un dossier sur le téléphone, puis ouvrir le bureau.
  Le dossier y est à sa nouvelle place, avec ses stations et ses
  sous-dossiers dans l'ordre ; l'ancien n'existe plus.
