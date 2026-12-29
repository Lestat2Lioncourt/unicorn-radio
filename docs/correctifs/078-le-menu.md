# 078 — Le menu « … » réorganisé

Le 2026-12-28 : le menu « … » « commence à avoir beaucoup d'options et se
retrouve plus long que l'affichage de l'écran ». L'organisation est celle
de l'utilisateur : « J'ai pris le parti de mettre à la racine des options
que j'utilise au quotidien. »

## Ce qui est fait

`res/menu/principal.xml`, dans les trois points :

- **À la racine** : Échanger avec un téléphone proche (onglet Radio),
  Réveil radio, Compte à rebours, Titres aimés, Vider la liste (onglet
  Podcasts, liste de lecture ouverte), Invitation QRCode.
- **Configuration du son** : Égaliseur, Spectre.
- **Importer/Exporter** : Importer une liste ou Importer des podcasts,
  Exporter une liste ou Exporter mes podcasts (OPML), selon l'onglet.
- **Configuration** : Serveur, Sauvegarde automatique, Mise à jour.
- **À propos**.

« Exporter mes radios… » devient « Exporter une liste… » (« Export a
list… »).

Rien ne change dans les règles d'affichage : les lignes qui dépendent de
l'onglet, le mode sélection (Retirer, Tout sélectionner, Vider la liste),
l'égaliseur et le spectre grisés pendant un cast. Le code les trouve dans
les sous-menus comme avant (`findItem` cherche aussi dans les sous-menus).

Le sous-menu Enregistrements, sous Configuration du son, est venu avec
l'enregistrement (080).

## Vérifications

À relancer : installer l'APK d'essai.

1. Onglet Radio, les trois points : Échanger avec un téléphone proche,
   Réveil radio, Compte à rebours, Titres aimés, Invitation QRCode, puis
   Configuration du son, Importer/Exporter, Configuration, À propos.
2. Chaque ligne des sous-menus ouvre ce qu'elle ouvrait avant.
3. Importer/Exporter, onglet Radio : Importer une liste, Exporter une
   liste ; onglet Podcasts : Importer des podcasts (OPML), Exporter mes
   podcasts (OPML).
4. Onglet Podcasts : pas d'Échanger avec un téléphone proche ; la liste de
   lecture ouverte, Vider la liste à la racine.
5. Mode sélection de la liste de lecture : Retirer, Tout sélectionner,
   Vider la liste, et rien d'autre.
6. Pendant un cast : Égaliseur et Spectre grisés dans Configuration du son.
7. En anglais : Sound settings, Import/Export, Settings.
