# 079 — Identifier un morceau avec Shazam

Le 2026-12-28, en comparant aux autres applications : identifier le
morceau qui joue, surtout sur les stations qui n'annoncent pas de titre.
L'idée de l'utilisateur : enregistrer une vingtaine de secondes et les
confier à une application installée, « voire la lancer directement ».

## L'essai d'abord

- Aucune application d'identification (Shazam, SoundHound, Google)
  n'accepte un fichier venu d'une autre : elles écoutent elles-mêmes. Une
  identification dans l'application (ShazamKit d'Apple) demanderait un
  compte développeur payant, une clef secrète hors d'un dépôt public, et
  enverrait l'empreinte du son chez Apple : écarté.
- Shazam 17.3.0 déclare `com.shazam.android.intent.actions.START_TAGGING`,
  ouverte aux autres applications (`cmd package query-activities`).
  Déclenchée depuis le PC, l'écoute démarre seule.
- Au casque : Shazam n'entend rien au micro, propose de capter le son du
  téléphone ; Android demande l'autorisation, puis l'application à capter ;
  Unicorn-Radio choisie, le morceau est reconnu, la réponse arrive en
  notification. Android redemande à chaque fois.

## Ce qui est fait

- `lecture/Shazam.kt` : `installe`, `identifier` (`START_TAGGING`, ou
  Shazam ouvert simplement si l'action est un jour refusée).
- Le manifeste déclare Shazam dans `<queries>`, le paquet et l'action :
  sans cela, Android 11 et plus le cachent à l'application.
- Ligne du lecteur : une station sans titre, en lecture, Shazam installé,
  la loupe (`ic_identifier`, une note et une loupe) à la place du cœur ; un
  appui lance Shazam.
- Menu de la station depuis la ligne du lecteur (appui long) : en tête,
  « Chercher le titre… » quand un titre est annoncé (le menu du titre,
  celui de « Précédemment » et des titres aimés), puis « Identifier avec
  Shazam » si installé : un recours quand la station annonce le nom de
  l'émission plutôt que le morceau.

Rien n'est envoyé par l'application : c'est Shazam qui écoute.

À voir à l'usage : une station qui efface son titre entre deux morceaux
ferait passer le cœur à la loupe quelques secondes ; un délai serait
alors ajouté.

## Vérifications

À relancer : installer l'APK d'essai.

1. Une station sans titre, en lecture : la loupe à la place du cœur ; un
   appui lance l'écoute de Shazam.
2. Une station avec titre : le cœur, comme avant.
3. Appui long sur la ligne du lecteur : « Chercher le titre… » (avec un
   titre), « Identifier avec Shazam », puis le menu habituel de la station.
4. Au casque : Shazam demande la capture, Unicorn-Radio choisie, le
   morceau reconnu.
5. Sans Shazam installé : pas de loupe, pas de ligne Shazam.
