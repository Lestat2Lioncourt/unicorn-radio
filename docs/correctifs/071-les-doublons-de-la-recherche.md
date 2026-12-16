# 071 — Les doublons de la recherche

Le 2026-12-15 : « l'app TV est capable de dédoublonner les radios en
résultat de recherche. » Retenu : le dédoublonnage simple, sans les
pastilles de qualité du bureau, « mais on conserve en priorité la
meilleure qualité ».

## Ce qu'il y avait

Une ligne par fiche de l'annuaire. Une même station y a souvent plusieurs
fiches, une par format ou par débit (`…/fip-hifi.aac`, `…/fip-midfi.mp3`),
et le résultat les montrait toutes.

## Ce qui est fait

`annuaire/Doublons.kt`, appliqué au résultat de la recherche et là
seulement, avant le compte, l'affichage et « Ranger les N dans… ». La
règle du bureau :

1. **Par souche d'adresse** : l'hôte et le chemin, sans l'extension, sans
   `-hifi`, `_low`, `-128k` en fin de chemin.
2. **Puis par nom nettoyé** : sans « (AAC 128k) », « HD », « - MP3 128 »,
   sans accents ni ponctuation, comparé sur la fiche la plus votée de
   chaque groupe seulement. Ajouté ici : **le même pays**, pour ne pas
   réunir deux stations homonymes de pays différents.
3. **Une ligne par groupe, la meilleure qualité** : le plus fort débit,
   puis les votes. Un débit inconnu passe après les autres. Sans logo, elle
   prend celui d'une autre fiche du groupe.

Les groupes gardent le rang de leur fiche la plus votée : « les plus
votées d'abord » reste vrai.

## Vérifications

À relancer : installer l'APK d'essai.

1. Chercher une station connue pour ses déclinaisons (FIP, une station de
   la BBC) : une seule ligne par station, et celle de plus fort débit.
2. Le compte des résultats et « Ranger les N dans… » comptent les lignes
   montrées.
3. Deux stations différentes au nom proche restent deux lignes.
4. Favoris et dossiers : inchangés, rien n'y est dédoublonné.
