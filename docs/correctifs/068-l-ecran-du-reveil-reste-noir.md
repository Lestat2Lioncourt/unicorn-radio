# 068 — L'écran du réveil reste noir

Le 2026-12-10. « J'ai eu 2 fois des radio réveil et compte à rebours qui
n'ont pas allumé l'écran... on avait bien la musique, mais sur un écran
noir. » Sur un Xiaomi 15 Ultra, HyperOS 4.0.8.0, passé à Android 17 la
veille.

## Ce qui se passait

Lu sur le téléphone, par adb :

```
USE_FULL_SCREEN_INTENT: deny
```

La mise à jour d'Android avait retiré à l'application l'autorisation
d'afficher une notification en plein écran. Sans elle, l'alarme sonne,
mais Android la réduit à une notification : l'écran reste éteint. Le
dernier usage autorisé datait de la veille, avant la mise à jour.

Deux choses rendaient la panne muette :

- l'application ne posait la question qu'une fois dans sa vie, au premier
  passage par la liste des alarmes, et ne disait plus rien ensuite ;
- HyperOS ne montre plus ce réglage dans ses menus. La page existe
  toujours : elle s'ouvre quand une application la demande.

Les réglages propres à Xiaomi (économiseur de batterie, écran de
verrouillage, fenêtres en arrière-plan, démarrage automatique) n'y étaient
pour rien ; la page du plein écran rappelle cependant qu'elle ne sert que
si « ouvrir de nouvelles fenêtres en arrière-plan » est accordé.

## Ce qui change

- En tête des listes « Réveil radio » et « Compte à rebours », tant que
  l'autorisation manque (Android 14 et après) : **« ⚠ L'écran ne
  s'allumera pas au réveil »**, avec « Android a retiré l'autorisation.
  Toucher pour la redonner. » La ligne disparaît dès que l'autorisation
  revient.
- Un appui ouvre directement la page « Notifications plein écran » de
  l'application ; si le téléphone ne la connaît pas, la page de
  l'application dans les paramètres.
- La fenêtre d'explication du premier passage ne change pas ; son bouton
  « Autoriser… » prend le même chemin.
- Le README dit quoi faire quand le réveil sonne sur un écran noir.
- **« Arrêter » arrête tout.** Il mettait le lecteur en pause : la pastille
  du lecteur restait, et l'île d'HyperOS n'offre que Lecture et Pause, pas
  de quoi fermer ; il fallait passer par la liste des notifications.
  Maintenant le lecteur s'arrête et disparaît des notifications. « Écouter »
  garde la radio, en écoute ordinaire, comme avant.

## Vérifications

À relancer : installer l'APK.

1. Autorisation retirée (par adb : `appops set org.unicornradio.app
   USE_FULL_SCREEN_INTENT deny`) : la ligne ⚠ est en tête des deux listes.
2. Un appui : la page « Notifications plein écran » d'Unicorn-Radio
   s'ouvre ; activer l'interrupteur, revenir, rouvrir la liste : la ligne
   a disparu.
3. Un compte à rebours de deux minutes, téléphone verrouillé, écran
   éteint : l'écran s'allume sur l'écran du réveil.
4. « Arrêter » sur l'écran du réveil : le son s'arrête, la pastille du
   lecteur et l'île disparaissent. Pareil depuis la notification.
5. « Écouter » : la radio continue ; Pause puis Lecture dans l'application
   la relancent.
6. Après « Arrêter », ouvrir l'application et lancer une station : elle
   joue.
