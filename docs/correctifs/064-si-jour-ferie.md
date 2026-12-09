# 064 — « Si jour férié », trois réponses au lieu d'une case

Le 2026-12-04. Après la 1.11.1, l'utilisateur demande ce que fait un réveil
du samedi, la case des fériés décochée, quand le samedi est férié : il ne
sonne pas. « Imagine quelqu'un qui se met une alarme le samedi parce qu'il
va à l'entraînement de foot. Il y a fort à parier que même si le samedi
est férié, l'entraînement ait lieu. » Puis : « Si on veut une alarme qui
sonne les dimanches et jours fériés… En fait, suivant le besoin, il y a un
risque lié à l'interprétation de la règle. »

## Ce qui n'allait pas

La case de 062 se lisait de deux façons opposées. Cochée, elle ajoutait
tous les jours fériés : le joueur de foot qui la cochait pour son samedi
était réveillé aussi le lundi de Pâques et le 14 juillet. Décochée, elle
enlevait les jours fériés, samedi et dimanche compris. Aucun réglage ne
donnait « mon samedi, férié ou non, et rien d'autre ».

## Ce qui est décidé

Trois besoins, trois réponses, sur une ligne à part. Le titre et les
mots sont ceux de l'utilisateur, sauf le premier, « Sonner quand même »,
trop proche de « Sonner aussi » et qu'on lirait « tous les fériés » :

| Besoin | Exemple | Réponse |
|---|---|---|
| Le férié ne change rien | le foot du samedi | Comme d'habitude |
| Pas de sonnerie un férié | le travail en semaine | Ne pas sonner |
| Le férié est un jour de repos | dimanche et fériés | Sonner aussi |

## Ce qui change

- Les jours redeviennent les sept jours de la semaine.
- Dans le réglage d'un réveil qui revient, sous « Jours », la ligne
  **« Si jour férié »** : « Comme d'habitude » (les jours cochés
  décident), « Ne pas sonner » (jamais un jour férié, même coché),
  « Sonner aussi » (tous les jours fériés, en plus des jours cochés).
  Dessous, en gris, que ce sont ceux de France et ce que fait chaque
  réponse. Une alarme d'une fois n'a pas la ligne : elle sonne à sa date.
- Sur la ligne de l'alarme : « lun. mar. mer. jeu. ven., sauf fériés »,
  « dim., et fériés » ; rien avec « Comme d'habitude ».
- **Les alarmes d'avant** gardent leur comportement exact : la case
  cochée devient « Sonner aussi », décochée « Ne pas sonner » ; celles
  d'avant la case, comme dimanche (062). Une nouvelle alarme part sur
  « Comme d'habitude », le choix qui ne surprend pas.
- Le stockage : `si_ferie` (`HABITUDE`, `PAS`, `AUSSI`) remplace
  `feries`, qui reste lu.

Version 1.12.0, code 105, en essai.

## Fichiers

`lecture/Reveil.kt`, `MainActivity.kt`, `res/values/strings.xml`,
`res/values-fr/strings.xml`, `app/build.gradle.kts`.

## Vérification

À relancer : installer `pkg/unicorn-radio-1.12.0-debug.apk`.

- Un réveil du lundi au vendredi de la 1.11.1, case décochée : « Jours »
  montre sept cases ; « Si jour férié : Ne pas sonner » ; la ligne de
  l'alarme finit par « , sauf fériés ».
- Une nouvelle alarme : « Si jour férié : Comme d'habitude », rien après
  les jours.
- Toucher « Si jour férié » : trois réponses, celle en place cochée, la
  note grise dessous ; « Annuler » revient au réglage.
- Le jeudi 24 décembre, un réveil du lundi au vendredi mis en marche :
  « Ne pas sonner », la prochaine sonnerie est le lundi 28 ; « Comme
  d'habitude », le vendredi 25.
- Un réveil du dimanche seul, « Sonner aussi », mis en marche le 24
  décembre : le vendredi 25 ; « Comme d'habitude » : le dimanche 27.
- Une alarme d'une fois : pas de ligne « Si jour férié ».
