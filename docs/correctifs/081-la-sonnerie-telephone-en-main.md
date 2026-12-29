# 081 — La sonnerie, téléphone en main

Le 2026-12-28 à 18:15 : un mémo de tous les soirs a sonné pendant une
écoute, dans la rue. La sonnerie du téléphone est bien partie, mais « dans
un simple bandeau de notification, impossible de cliquer sur +10 mn ».

## Ce que dit le journal du téléphone

- 18:15:00 : la notification de la sonnerie part, avec ses trois boutons
  (Arrêter, +1 min, +10 min) ; l'autorisation du plein écran est accordée.
- Le téléphone était déverrouillé, en main : Android n'ouvre pas l'écran
  plein, il montre la notification en bandeau. HyperOS l'a replié, sans
  ses boutons, cinq secondes.
- Android l'avait rangée dans un même groupe que l'annonce « réveil
  programmé » (`notification_autogrouped`) : dans le volet, ses boutons se
  cachaient derrière le groupe.
- 18:15:06 : un appui sur le bandeau ouvre l'application, qui n'a pas de
  bouton de report.

Le compte à rebours passe par la même sonnerie et la même notification :
même défaut.

## Ce qui est fait

`ServiceLecture.montrerLEcran` :

- un appui sur la notification ouvre l'écran du réveil (`EcranReveil`),
  ses boutons Arrêter, +1 min, +10 min, au lieu de l'application ; il se
  referme seul quand la sonnerie s'arrête ;
- la notification a son groupe à elle : Android ne la range plus avec les
  annonces.

## Vérifications

À relancer : installer l'APK d'essai.

1. Une écoute en cours, téléphone en main, un réveil ou un compte à rebours
   qui sonne : un appui sur le bandeau ouvre l'écran du réveil ; +10 min
   reporte.
2. Le volet des notifications : la sonnerie à part, ses trois boutons
   visibles en la dépliant.
3. Téléphone verrouillé : l'écran du réveil s'ouvre seul, comme avant.
