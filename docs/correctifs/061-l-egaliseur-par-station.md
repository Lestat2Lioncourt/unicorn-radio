# 061 — L'égaliseur par station, et un gain

Le 2026-12-01. Parmi des idées peu communes, l'utilisateur retient « le
même volume pour toutes les stations », « et dans le lot on met la
mémorisation d'égaliseur possible par station. Sur le bureau, pour les
radios, j'ai un bouton gain. Il serait utile ? […] Est-ce que ces
paramètres de personnalisation feraient partie de l'export ? »

## Ce qui manquait

- L'égaliseur (046) n'avait qu'un réglage, le même pour toutes les
  stations, et pas de gain : une station enregistrée bas restait basse.
- Le fichier d'échange ne portait aucun réglage du son.

## Ce qui est décidé

- **Pas de volume réglé tout seul** : sur un direct, mesurer et corriger
  le niveau au fil de l'eau fait « pomper » le son si c'est mal dosé, et
  l'utilisateur n'a pas rencontré le problème. Un gain mémorisé par
  station fait le même travail, une fois pour toutes, à la main.
- **Comme sur le bureau** : un gain général dans l'égaliseur, et la
  mémoire par station de l'égaliseur et de son gain.

## Ce qui change

- **Le gain**, sous le préréglage : de −12 à +12 dB sur l'ensemble. Le
  bouger allume l'égaliseur, comme une bande. Poussé, les crêtes qui
  dépasseraient s'arrondissent en douceur près du plafond au lieu d'être
  écrêtées net.
- **« Pour « station » seulement »**, sous l'interrupteur, quand une
  station joue. Coché, le réglage qu'on entend devient celui de la
  station : bandes, préréglage, gain, et l'interrupteur lui-même. Ce qu'on
  règle ensuite va à elle. Il revient dès qu'elle rejoue ; les autres
  stations et les épisodes prennent le réglage général. Décoché, elle
  l'oublie et reprend le général.
- **L'export** porte les réglages des stations exportées (une clef
  `egaliseurs` de la section, avec les fréquences, les gains et le gain :
  voir `format-d-echange.md`). **L'import** les donne aux stations qui
  n'en ont pas encore ; celle qui a déjà le sien le garde, comme le reste
  de l'import, qui n'efface rien. Le message de l'import les compte.
- Apparié à un serveur, les réglages restent sur le téléphone : ils ne
  sont pas dans la copie du serveur et n'ont pas de geste.

Version 1.11.0, code 97, en essai.

## Le nom du serveur dans l'application

Le même jour : « Tu as laissé la référence dans À propos, dans
l'application ! » Le ménage de la description, du README et de la note de
la 0.9.3 n'avait pas touché aux textes de l'application. Quatre en
nommaient encore le serveur, en français et en anglais : « À propos »
(« à votre serveur si vous en appariez un »), l'explication de
l'appariement (« à votre serveur »), le QR code refusé (« pas un code
d'appariement ») et la raison d'un serveur refusé (« pas le bon type de
serveur ») (1.11.0.1, code 98).

## Fichiers

`lecture/Egaliseur.kt`, `lecture/ServiceLecture.kt`, `ReglagesSon.kt`,
`MainActivity.kt`, `fichier/Fichiers.kt`, `fichier/LectureFichier.kt`,
`res/values/strings.xml`, `res/values-fr/strings.xml` (aussi pour les
textes du serveur),
`docs/format-d-echange.md`, `docs/ROADMAP.md`, `app/build.gradle.kts`.

## Vérification

À relancer : installer `pkg/unicorn-radio-1.11.0.1-debug.apk`.

- Menu, « À propos » : la fin du deuxième paragraphe dit « à votre
  serveur si vous en appariez un », en français et en anglais.

- Une station qui joue, l'égaliseur : sous l'interrupteur, « Pour « nom »
  seulement », décoché ; sous le préréglage, le gain à 0 dB.
- Le gain à +6 : le son monte, l'égaliseur s'allume. À −6 : il baisse.
- Cocher « Pour cette station », préréglage Basses, gain +4. Passer sur
  une autre station : le réglage général revient (interrupteur décoché).
  Revenir : Basses et +4, sans rien toucher.
- Décocher sur la première : elle reprend le réglage général.
- Un épisode de podcast : pas d'interrupteur de station, le réglage
  général.
- Exporter, avec une station réglée : le fichier a une clef
  `egaliseurs`. Décocher le réglage de cette station, importer le
  fichier : le message dit « 1 réglages d'égaliseur », la station
  retrouve son réglage.
- Un réveil sur une station réglée : son réglage s'applique.
