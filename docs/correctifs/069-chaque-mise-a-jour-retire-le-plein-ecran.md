# 069 — Chaque mise à jour retire le plein écran

Le 2026-12-11. « Mon réveil de ce matin n'a pas réveillé l'écran. » La
veille au soir, la 1.13.1 avait été installée par-dessus l'essai, depuis le
bouton de mise à jour de l'application.

## Ce qui se passait

Lu sur le téléphone (Xiaomi 15 Ultra, HyperOS, Android 17), par adb :

- 07:26, avant une installation d'essai : `USE_FULL_SCREEN_INTENT` accordé ;
- 07:34:57, l'essai installé par l'installeur d'Android : refusé.

**Chaque mise à jour faite par l'installeur retire l'autorisation du plein
écran.** Une réinstallation par adb, elle, la garde. Le premier écran noir
(068), attribué alors à la mise à jour d'Android, venait sans doute déjà de
l'installation de la 1.12.1 la veille.

La ligne ⚠ de 068 ne se voit qu'en ouvrant la liste des réveils. Une
notification juste après la mise à jour (`MY_PACKAGE_REPLACED`) a été
essayée : HyperOS a refusé de démarrer l'application pour la recevoir,
« process is not permitted to auto start ». Le démarrage automatique de
Xiaomi était coupé ; une fois rétabli, une mise à jour ne l'a pas touché.
Une application ne peut pas lire ce réglage-là, il n'a pas d'interface
publique.

## Ce qui change

- **À chaque ouverture de l'application**, si une alarme est en marche et
  que l'autorisation manque : une fenêtre « ⚠ L'écran ne s'allumera pas au
  réveil », qui dit qu'une mise à jour de l'application ou d'Android peut la
  retirer, avec « Autoriser… » (le réglage, comme la ligne ⚠) et « Pas
  maintenant ». Pas au retour du réglage ; de nouveau à l'ouverture
  suivante, tant que l'autorisation manque.
- Après une mise à jour, on rouvre presque toujours l'application : c'est
  là que l'avertissement est vu, le soir même et pas au réveil.
- Le README cite le démarrage automatique de Xiaomi.

## Le démarrage automatique

Le même blocage vaut pour le signal « téléphone démarré ». Android efface
les alarmes à chaque redémarrage ; l'application les reprogramme à ce
signal. Démarrage automatique coupé, rien ne les reprogramme : la liste
affiche « en marche », Android n'a plus rien, aucun réveil ne sonne, sans
avertissement.

- **À chaque ouverture, les alarmes sont redonnées à Android**
  (`Reveil.toutReprogrammer`). Une alarme déjà connue est remplacée par
  elle-même. Sauf celles dont le départ est passé ou imminent : la station
  qui démarre deux minutes avant, en muet, partirait une seconde fois.
- **Le signal manqué se voit** : l'application note l'heure du démarrage
  du téléphone quand elle en reçoit le signal. À l'ouverture, si le
  téléphone a démarré depuis sans qu'elle l'ait reçu, qu'une alarme est en
  marche, qu'elle n'a pas été installée ou mise à jour depuis, et que le
  démarrage date de plus de cinq minutes : une fenêtre « ⚠ Le téléphone a
  redémarré sans prévenir l'application », qui dit que les réveils viennent
  d'être reprogrammés et propose d'autoriser le démarrage automatique
  (« Autoriser… » ouvre la page de Xiaomi, à défaut celle de
  l'application). Une fois par démarrage. Avant la fenêtre du plein écran,
  qui attend l'ouverture suivante.

## Vérifications

À relancer : installer l'APK par l'installeur du téléphone (pas par adb).

1. Une alarme en marche, l'APK installé : l'autorisation est partie ; à
   l'ouverture, la fenêtre ⚠.
2. « Autoriser… », activer l'interrupteur, revenir : pas de fenêtre.
   Fermer, rouvrir l'application : pas de fenêtre.
3. « Pas maintenant » : la fenêtre revient à l'ouverture suivante.
4. Aucune alarme en marche : pas de fenêtre, même sans l'autorisation.
5. Démarrage automatique coupé, une alarme en marche : redémarrer le
   téléphone, attendre cinq minutes, ouvrir l'application : la fenêtre
   « Le téléphone a redémarré… » ; l'alarme est de nouveau connue d'Android
   (`adb shell dumpsys alarm`). « Autoriser… » ouvre le démarrage
   automatique. Rouvrir l'application : plus de fenêtre.
6. Démarrage automatique autorisé : redémarrer, attendre, ouvrir : pas de
   fenêtre.
7. Ouvrir l'application pendant les deux minutes où une station de réveil
   démarre en muet : elle ne part pas une seconde fois.

## Constaté sur le téléphone

Le 2026-12-11, avec l'essai 1.13.1.3 :

- Démarrage automatique coupé, redémarrage sans ouvrir l'application :
  HyperOS la lance pourtant pour le signal « téléphone démarré », batterie
  « sans restriction » comme batterie restreinte. Les réveils survivent ;
  la fenêtre du redémarrage, à raison, ne vient pas. Le signal de la mise à
  jour, lui, avait été bloqué le matin même. La fenêtre reste un filet pour
  des téléphones plus stricts.
- Elle a donc été vérifiée en simulant le cas : la note du dernier
  démarrage reçu effacée par adb, l'application ouverte plus de cinq
  minutes après le redémarrage. La fenêtre vient, « Autoriser… » ouvre la
  page de Xiaomi, l'alarme est reprogrammée, la fenêtre ne revient pas.
- Ouverture pendant les deux minutes en muet : un seul départ.
- Une autre radio lancée avant le départ du réveil : elle n'est pas
  coupée, la sonnerie du téléphone part par-dessus à l'heure dite, une
  seule fois. C'est le comportement prévu.
