# 076 — Le Cast

Le 2026-12-26, en parlant des manques face aux grandes applications de
radio : on pouvait déjà envoyer le son sur une enceinte depuis la vignette
de la notification, mais en coupant le wifi du téléphone la musique
s'arrêtait. C'était le sélecteur de sortie d'Android : le téléphone restait
la source et retransmettait le son. Le cas qui compte : « si je suis chez
des amis et que je veux caster sur une enceinte connectée ».

## L'essai d'abord

Le doute : le Chromecast accepte-t-il le `http` en clair, la raison d'être
de l'application ? Essayé depuis le PC avec une bibliothèque Python, sans
toucher à l'application, vers une Mi Box (Chromecast intégré, même
récepteur que les enceintes) : FIP en MP3 puis en AAC, en `http`, ont joué
tous les deux. C'est la Mi Box qui va chercher le flux, avec le titre
envoyé à l'écran. Le Chromecast fait donc mieux que Chrome, qui refuse
l'AAC brut dans une page.

## Ce qui est fait

- **Le bouton Cast** dans la barre, à côté de la loupe. Il n'apparaît que
  si une enceinte ou une TV Cast est sur le réseau.
- **Le lecteur Cast de Media3** (`media3-cast`) enveloppe celui du téléphone
  et bascule tout seul vers l'appareil choisi. La notification, le widget
  et les boutons du casque suivent la session, donc commandent l'enceinte.
  On utilise le récepteur par défaut de Google : rien à héberger, pas de
  compte développeur Cast.
- **Ce qui part vers l'enceinte** (`Diffusion.kt`, `VersLeCast`) :
  - un type de contenu toujours donné, deviné d'après l'adresse quand la
    station n'en porte pas ;
  - le nom de la station pour titre ;
  - le logo s'il est en ligne (le récepteur ne lit pas une image du
    téléphone).

  Au retour, l'élément d'origine est rendu avec ses extras (pays,
  épisode), que le convertisseur de Media3 ne transporte pas.
- **Le passage d'un lecteur à l'autre** (`Passage`) :
  - une station part sur le direct, sans position ; un épisode garde la
    sienne ;
  - la file suit, sans les fichiers téléchargés, que l'enceinte ne voit
    pas ;
  - le retour sur le téléphone se fait en pause.
- **La ligne du lecteur** dit « Sur Boîtier TV Xiaomi · En direct ».
- **Le spectre et l'égaliseur**, sans effet puisque le son ne passe plus
  par le téléphone :
  - grisés dans le menu ;
  - le spectre est masqué dans la ligne du lecteur ;
  - l'appui long sur le logo du lecteur ne propose plus rien, sauf fermer
    un mode télé resté ouvert sur un second écran. Le mode télé est
    retiré aussi : son seul intérêt était le spectre.
- **Le bouton haut-parleur** passe par la sourdine de l'enceinte. Le volume
  voulu par le réveil ou la minuterie ne touche jamais au volume de
  l'enceinte : un fondu vers zéro, ou un retour au plein, sur l'enceinte du
  salon d'un ami, serait malvenu. La minuterie met donc l'enceinte en
  pause, sans fondu.
- **Le réveil sonne toujours sur le téléphone.** Si une enceinte est
  branchée à l'heure dite, la sonnerie du téléphone part, par-dessus, comme
  pendant une écoute.
- **Sans les services Google Play**, pas de bouton, et le lecteur du
  téléphone seul, comme avant.

## Deux défauts trouvés à l'essai

- **Le sablier.** La radio s'affichait sur la Mi Box, mais sans son ; une
  pause puis lecture depuis la télécommande la débloquait. Le passage de
  Media3 recopiait la position du téléphone : pour un direct, l'enceinte
  attendait une minute du flux qui n'existe pas. Corrigé par `Passage`, qui
  envoie une station sans position.
- **Le son en double.** Wifi du téléphone coupé, la Mi Box continuait
  (c'est voulu), mais le téléphone repartait aussi, sur les données
  mobiles. Perdant l'enceinte, Media3 croyait le cast fini et rendait la
  lecture au téléphone. L'application ne distingue pas un cast arrêté d'un
  wifi tombé. D'où le retour en pause, comme chez Spotify ou YouTube :
  rien ne part seul, un appui sur lecture relance. C'est un écart avec le
  plan, qui prévoyait un retour sans coupure.

## Un troisième défaut : les redirections

« Britpop » (laut.fm, MP3 128, adresse `http://laut.fm/britpop`) ne passait
pas sur la Mi Box : l'écran de cast s'ouvrait, rien ne venait. Un nouveau
clic relançait la dernière radio castée avec succès. Sa jumelle
« Britpop (Laut.FM) », `https://stream.laut.fm/britpop`, passait (essai du
2026-12-27).

L'adresse fait trois détours : `http` vers la page `https` du site, puis
retour au `http` du flux, puis le serveur du flux. Le téléphone les suit ;
le récepteur de Google, une page `https`, ne passe pas ce retour au `http`.
Et le lecteur Cast de Media3 ne signale aucune erreur (`getPlayerError`
rend toujours `null`) : après l'échec, il reprenait l'état de l'enceinte,
qui gardait la station d'avant.

- **`Adresses`** (`Diffusion.kt`) suit les redirections sur le téléphone et
  retient l'adresse finale dix minutes ; le convertisseur la donne à
  l'enceinte à la place de celle de la station. Elle est cherchée avant
  l'envoi, pour la station choisie et ses deux voisines.
- **L'échec s'écoute sur l'enceinte** (`onMediaError` et l'état « arrêté sur
  erreur » du client Cast). Une station partie avec son adresse d'origine
  (passage du téléphone vers l'enceinte, station plus loin dans la file)
  repart une fois avec l'adresse finale. Sinon, un message « L'enceinte n'a
  pas pu lire « … » », l'enceinte arrêtée et la file vidée : plus aucune
  autre station ne repart à sa place.

## Le prix

- **Le SDK Cast dépend des services Google Play**, une bibliothèque fermée
  de Google, dans une application GPL. C'est courant, mais ça ferme la
  porte de F-Droid tant qu'il n'y a pas de version sans Cast.
- **`media3-cast` amène Jetpack Compose** (son bouton existe en Compose).
  Compose exigeait un compileSdk 37 et un AGP 9.1 : il est écarté dans
  `app/build.gradle.kts`, le bouton classique (`MediaRouteActionProvider`)
  suffit.
- **L'APK grossit d'environ 2 Mo.**

## Les limites

- Les titres en cours (ICY) ne s'affichent pas pendant le cast : le
  Chromecast ne les transmet pas.
- Un épisode téléchargé ne part pas sur l'enceinte.
- Les vieux serveurs Shoutcast, qui répondent de façon non standard,
  pourraient refuser de jouer sur l'enceinte. Pas rencontré à l'essai.

## Vérifications

À relancer : installer l'APK d'essai ; la Mi Box (ou une enceinte Cast)
allumée sur le même wifi.

1. Le bouton Cast paraît dans la barre ; un appui propose la Mi Box.
2. Une radio qui joue, la Mi Box choisie : le son part seul sur la TV, la
   ligne du lecteur dit « Sur … ».
3. Wifi du téléphone coupé : la TV continue, le téléphone reste en pause.
4. Depuis la notification : pause, lecture, suivant commandent la TV.
5. Le bouton haut-parleur coupe et remet le son de la TV.
6. Égaliseur et spectre grisés dans le menu ; l'appui long sur le logo du
   lecteur ne fait rien.
7. Arrêter la diffusion : la radio revient sur le téléphone, en pause.
8. Une radio `http` sur un petit serveur (La radio de Noël, Icecast port
   8000) et une en HLS (Fréquence 3+ Ultra Tubes de Noël).
9. « Britpop » (laut.fm, l'adresse `http://laut.fm/britpop`) : le son part
   sur la TV. Au journal, « cast : http://laut.fm/britpop mène à … ».
10. La même, lancée sur le téléphone puis castée : le son part aussi, au
    besoin après un court essai manqué (« relancée à … » au journal).

Essayé par l'utilisateur le 2026-12-26 sur la 1.15.2.4 : tout passe. Les
points 9 et 10 le 2026-12-27 sur la 1.15.2.6 : ils passent (au journal,
« Britpop » partie avec l'adresse finale ; le chemin de la relance n'a pas
été vu au journal, le téléphone s'étant déconnecté).
Pas essayé : un téléphone sans services Google.
