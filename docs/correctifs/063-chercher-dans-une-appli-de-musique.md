# 063 — Chercher un titre aimé dans une appli de musique

Le 2026-12-02. Parmi des idées peu communes : « Ouvrir un titre aimé dans
une appli de musique ». L'utilisateur demande : « On définit une app de
musique et la recherche part là-dessus, ou on a un menu déroulant avec le
site à lancer pour chaque recherche ? » Les deux : demander par défaut,
une appli pour toujours si on le veut. Sans favori dans la liste : « j'en
ai testé plusieurs ».

## Ce qui manquait

Un titre aimé se cherchait sur le web, ou se partageait : pour l'écouter
en entier, il fallait le retaper dans son appli de musique.

## Ce qui change

- Dans « Titres aimés… », un appui sur un titre : **« Chercher dans… »**
  remplace « Chercher sur le web ». Il ouvre la liste des applis de
  musique installées, la dernière utilisée en tête, puis « Sur le web ».
- Les applis connues, par ordre alphabétique : Amazon Music, Apple Music,
  Deezer, Qobuz, SoundCloud, Spotify, Tidal, YouTube Music. Celles qui ne
  sont pas installées ne sont pas montrées.
- L'appli s'ouvre sur son écran de recherche, « artiste titre » déjà tapé
  (sans le tiret qui les sépare), sans lancer la lecture : la radio
  continue.
- **« Toujours celle-ci »**, sous la liste : cochée, l'appli touchée
  devient celle du premier choix ; le menu du titre dit alors « Chercher
  dans Spotify », et « Chercher dans une autre appli… » rouvre la liste.
  Décochée, l'application demande à chaque fois.
- Une appli qui ne comprend pas son lien : la recherche s'ouvre dans le
  navigateur, sur le site du service.

Les liens de Spotify (`spotify:search:`) et de Deezer (`deezer://…/search/`)
sont connus ; les autres sont les adresses de recherche de leur site, que
l'appli ouvre si elle les déclare. À essayer une par une : une appli dont
le lien ne marche pas sort de la liste.

Version 1.11.0.4, code 101, en essai.

## Depuis « Précédemment » aussi

Le même jour : « On pourrait aussi lancer la recherche à partir de la
liste des précédents titres, par appui long, le simple clic positionnant
déjà un j'aime », puis « ouvrir le même menu », et « dans les 2 cas on
revient sur la liste après ».

- Un appui long sur un titre de « Précédemment » ouvre le menu d'un titre
  aimé : chercher, partager, copier, sans « Retirer ». L'appui court aime
  toujours. L'indice de la liste le dit.
- Après chaque geste, chercher, partager, copier, retirer ou annuler, on
  revient à la liste d'où l'on vient : « Titres aimés » se rouvre (avant,
  on retombait sur l'écoute), « Précédemment » est restée ouverte.

Version 1.11.0.5, code 102, en essai.

## « Précédemment » ouverte plusieurs fois

Le même jour : « La fenêtre avec les titres précédemment lus met un peu
de temps à s'ouvrir, et si on clique plusieurs fois dessus la fenêtre
s'ouvre plusieurs fois en superposé. » L'attente : apparié, l'application
demande au serveur les titres qu'il a vus, jusqu'à trois secondes, avant
d'ouvrir. Rien n'empêchait un second appui pendant ce temps, et chacun
ouvrait sa fenêtre.

Les appuis sur la ligne de lecture ne font plus rien tant que
« Précédemment » s'ouvre ou est ouverte. L'attente du serveur reste
(1.11.0.6, code 103).

## Fichiers

`lecture/Musique.kt` (nouveau), `MainActivity.kt`, `AndroidManifest.xml`
(les paquets des applis, pour savoir lesquelles sont installées),
`res/values/strings.xml`, `res/values-fr/strings.xml`,
`app/build.gradle.kts`.

## Vérification

À relancer : installer `pkg/unicorn-radio-1.11.0.6-debug.apk`.

- Apparié, une station qui joue : toucher trois fois de suite la ligne de
  lecture. Une seule fenêtre « Précédemment » ; fermée, un appui la
  rouvre.

- « Précédemment », appui long sur un titre : le même menu, sans
  « Retirer » ; après une recherche ou « Annuler », la liste est là.
- « Titres aimés », chercher puis revenir de l'appli de musique : la liste
  des titres aimés, pas l'écoute.

- « Titres aimés… », un titre : « Chercher dans… », puis Partager, Copier,
  Retirer.
- « Chercher dans… » : seulement les applis installées, puis « Sur le
  web », « Toujours celle-ci » décochée.
- Pour chaque appli installée : elle s'ouvre sur sa recherche, le titre
  tapé, et la radio continue. Noter celles qui ouvrent le navigateur ou
  leur accueil au lieu de la recherche.
- Une deuxième recherche : l'appli de la première est en tête.
- « Toujours celle-ci » cochée, une appli : le menu du titre dit
  « Chercher dans <appli> » et y va directement. « Chercher dans une
  autre appli… », décocher, une appli : le menu redit « Chercher dans… ».
