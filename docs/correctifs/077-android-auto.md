# 077 — Android Auto

Mis de côté le 2026-11-12 (voir la ROADMAP) : Android Auto cache les
applications qui ne viennent pas du Play Store. Repris le 2026-12-26 :
« on prépare quand même Android Auto, on précisera dans la publication que
la fonctionnalité est dégradée du fait de la restriction du Play Store ».
Elle n'est pas dégradée, en fait : une fois autorisée, elle marche
pleinement. Son accès demande une manipulation, une fois, sur le
téléphone, expliquée dans une page à part, `docs/android-auto.md`, en
français puis en anglais, vers laquelle la note de version pointera.

## Les contournements regardés

- **La case « Sources inconnues »** des paramètres pour les développeurs
  d'Android Auto : officielle, deux minutes, une fois. Retenue.
- **Installer en se faisant passer pour le Play Store**
  (`adb install -i com.android.vending`) : il faut un PC, et la première
  mise à jour faite depuis l'application défait le subterfuge.
- **Les outils de la communauté** (KingInstaller, AA AIO Tweaker…) : root
  ou Shizuku, fragiles, pas à conseiller.
- **Le Play Store lui-même** : la vraie solution durable, mais un chantier
  à part. Il faut un compte développeur (25 $), un test fermé de 12
  testeurs pendant 14 jours, et une version sans la mise à jour intégrée.

## Ce qui est fait

- **Le service de lecture devient une bibliothèque** (`MediaLibraryService`
  au lieu de `MediaSessionService`), déclarée à Android Auto
  (`automotive_app_desc.xml`, une application de musique). Rien ne change
  sur le téléphone ni pour le Cast.
- **Ce que la voiture parcourt** (`Voiture.kt`) :
  - Mes favoris, en grille de logos ;
  - Dossiers, avec leurs sous-dossiers ;
  - Mes podcasts et leurs trente derniers épisodes ; un épisode
    téléchargé joue depuis le téléphone.
- **La liste suit la station.** L'écran de la voiture ne connaît que des
  identifiants : chaque station y porte celui de sa liste. Choisie, elle
  joue avec sa liste derrière elle, et « suivant » au volant passe à la
  radio suivante du dossier. Dans le lecteur, elle reprend son identifiant
  ordinaire, l'uuid de l'annuaire, et le reste de l'application ne voit pas
  la différence.
- **La recherche**, au clavier ou à la voix : d'abord dans mes radios, puis
  dans l'annuaire, sans doublons. « Joue FIP sur Unicorn-Radio » lance la
  première station trouvée.
- Tout ce qui lit un fichier, un flux ou l'annuaire tourne sur un fil à
  part, hors du fil principal.

## Ce qui n'y est pas

- **Pas de rubrique « Récents »** : l'application ne garde que la dernière
  écoute, qu'Android Auto propose de lui-même de reprendre.
- **Pas de spectre** : Android Auto n'affiche pour les applications audio
  que ses propres écrans. L'égaliseur, lui, s'applique : c'est le téléphone
  qui lit le flux et envoie le son à la voiture.
- Les logos des stations sont des adresses en ligne ; Android Auto peut ne
  pas tous les montrer.

## L'essai, sans voiture

Le Desktop Head Unit de Google (DHU 2.0, Windows), téléchargé à la main
depuis le dépôt du SDK, somme de contrôle vérifiée, posé hors du SDK
(qui est en lecture seule) dans `%USERPROFILE%\android-outils`. Le
téléphone en débogage sans fil, Android Auto en mode développeur, son
« serveur de l'unité principale » démarré, puis
`adb forward tcp:5277 tcp:5277` et le DHU.

Ce qu'on a appris en route :
- **Le DHU doit garder une entrée ouverte.** Lancé sans console, il prend
  la fin d'entrée pour un « quit » et se ferme aussitôt connecté. Le
  serveur du téléphone reste alors bloqué sur cette connexion morte : il
  faut l'arrêter et le redémarrer.
- **En sans fil, l'image et le son prennent du retard.** Le son rejoué par
  le PC devient méconnaissable. Le vrai son reste celui du téléphone.
- **La saisie de la recherche se fait sur le téléphone** dans le DHU, qui
  n'a pas de clavier à lui.
- **L'application n'est pas sur le premier écran du lanceur** : il faut
  faire défiler, d'où l'étape 5 de la page d'explication.

## Vérifications

À relancer : installer l'APK d'essai ; « Sources inconnues » coché dans
Android Auto ; la connexion à la voiture, ou au DHU, refaite après.

1. Unicorn-Radio paraît dans le lanceur d'Android Auto, en faisant défiler.
2. En l'ouvrant : Mes favoris, Dossiers, Mes podcasts.
3. Une station des favoris joue ; « suivant » passe à la radio suivante de
   la liste.
4. Un dossier montre ses sous-dossiers et ses stations.
5. Un podcast montre ses épisodes ; un épisode joue.
6. La recherche « fip » : mes radios d'abord, puis l'annuaire.

Essayé par l'utilisateur le 2026-12-26 sur la 1.15.2.5, au DHU, en
débogage sans fil : tout passe. Pas essayé : une vraie voiture, la
recherche à la voix.

**À publier en bêta** (décision du 2026-12-27) : la validation définitive
attend un essai dans une vraie voiture. Les lenteurs de navigation vues au
DHU, en wifi, seraient rédhibitoires au volant.
