# 070 — Tout le résultat dans un dossier

Le 2026-12-15 : « quand je fais une recherche, je voudrais la même fonction
que sur le bureau, qui permet de rattacher tout le résultat de la recherche
à un dossier. » Puis : la liste présélectionnée doit permettre de décocher
une radio avant de ranger.

## Ce qu'il y avait

Une station se rangeait par appui long → « Ranger dans… » → le dossier,
une à la fois. Une recherche sur une marque rend des dizaines de lignes.

## Ce qui est fait

- **« Ranger les 48 dans… »** à droite du compte des résultats, sous les
  filtres de la recherche, tant qu'elle a des résultats.
- Il ouvre **la liste des stations du résultat, toutes cochées**, le nom et
  le pays sur chaque ligne. On décoche ce qu'on ne veut pas ; le titre suit
  le compte, « 45 radios cochées ». « Ranger dans… » s'éteint quand rien
  n'est coché.
- **« Ranger dans… »** ouvre la liste des dossiers, celle du rangement
  d'une station, et « Nouveau dossier… » (à la racine : la recherche n'est
  dans aucun dossier). Un dossier qui a déjà toutes les cochées est grisé.
- **Les cochées entrent dans l'ordre du résultat** ; celles déjà là sont
  passées. Un seul enregistrement (`MesRadios.ajouterAuDossier` sur une
  liste), une seule relecture, et « 12 radios rangées dans Rock ».
- **Apparié**, le serveur reçoit le geste qu'il connaît, `dossier.ajouter`,
  une station après l'autre : rien à changer de son côté.

Le bureau a aussi des cases sur chaque ligne du résultat et le Maj+clic ;
ici la sélection se fait dans la fenêtre, plus simple au doigt.

## Vérifications

À relancer : installer l'APK d'essai.

1. Une recherche avec des résultats : le bouton « Ranger les N dans… »
   paraît à droite du compte ; une recherche vide ou sans résultat : pas de
   bouton.
2. Le bouton : toutes les stations cochées, le titre « N radios
   cochées ». Décocher : le compte baisse ; tout décocher : « Ranger
   dans… » éteint.
3. « Ranger dans… » → un dossier : le message dit le nombre rangé ; le
   dossier a les cochées, dans l'ordre, sans les décochées.
4. Recommencer vers le même dossier sans rien décocher : il est grisé.
   Après avoir décoché une station déjà rangée, le dossier n'est plus grisé
   si une autre manque ; seules les absentes entrent.
5. « Nouveau dossier… » : le dossier est créé à la racine avec les cochées.
6. Apparié au bureau : le dossier y reçoit les mêmes stations.
