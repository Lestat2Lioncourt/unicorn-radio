# 082 — Le bracelet

Un Xiaomi Smart Band 10 reprend les notifications du téléphone par Mi
Fitness (`com.xiaomi.wearable`). Trois événements d'Unicorn-Radio n'y
arrivaient pas : le réveil qui sonne, la fin d'un compte à rebours, la fin
d'un enregistrement.

## Le diagnostic

Fait par adb par l'utilisateur, sur un Xiaomi 15 Ultra (HyperOS 4,
Android 17) : le service de relais de Mi Fitness (`NotifySyncService`)
teste `isOngoing` sur chaque notification reçue et ne transmet pas celles
qui sont permanentes. Très probable, pas encore prouvé par la comparaison
avec une notification ordinaire : c'est l'essai de ce chantier.

Or la notification de la sonnerie (`ServiceLecture.montrerLEcran`), qui
sert au réveil comme au compte à rebours, est permanente ; et la fin d'un
enregistrement, la seule ordinaire, était sur le canal d'importance basse
de l'enregistrement en cours, traitée comme silencieuse.

## Ce qui est fait

- **La sonnerie** : en plus de la notification de la sonnerie, qui ne
  change pas (plein écran, Arrêter, +1 min, +10 min), une notification
  courte au début de la sonnerie, `prevenirLeBracelet` : le nom du réveil
  ou du compte à rebours, l'heure et ce qui sonne (« 07:00 · FIP »).
  - Non permanente, effaçable.
  - Un canal à elle, `alarme_bracelet` (« Alarme, pour le bracelet »),
    d'importance normale, sans son ni vibration : le son est celui du
    lecteur. Normale et non haute : en haute, son bandeau passerait
    par-dessus celui de la sonnerie et pourrait cacher ses boutons.
  - Un groupe à elle, pour qu'Android ne la range pas avec la sonnerie.
  - Émise seulement quand la sonnerie commence : `montrerLEcran` sert
    aussi à rafraîchir les boutons, sans la réémettre.
  - Retirée avec l'écran (`cacherLEcran`), à l'arrêt comme au report, et
    d'elle-même au bout de dix minutes (`setTimeoutAfter`). Un report qui
    sonne de nouveau la réémet.
- **La fin d'un enregistrement** (terminé, interrompu, échoué) : un canal
  à elle, `enregistrement_fin` (« Enregistrement terminé »), d'importance
  normale, sans son ni vibration, une programmation pouvant finir la nuit.
  L'importance d'un canal ne change plus après sa création, d'où un nouvel
  identifiant ; l'ancien canal reste celui de l'enregistrement en cours.
- Rien d'autre : ni les annonces discrètes de ce qui est programmé, ni la
  notification du lecteur, ni celle de l'enregistrement en cours.

## Une vibration courte, pas celle d'une alarme

Essai du 2026-12-30 sur 1.17.0.1 : la notification courte arrive au
bracelet, `isOngoing = false` dans le journal de Mi Fitness, l'hypothèse
est confirmée. Mais elle vibre comme une notification, brièvement, pas
comme un réveil.

Le journal de Mi Fitness, comparé aux autres alarmes du téléphone :

| Source | Chemin | Bracelet |
|---|---|---|
| Horloge Xiaomi (`com.android.deskclock`), alarme | service `AlarmConsoleService` de Mi Fitness | vibration d'alarme |
| Horloge Xiaomi, minuteur | notification permanente | rien |
| Horloge Google, Alarm Clock Xtreme | notification permanente | rien |
| Unicorn-Radio | notification courte | vibration de notification |

L'option de Mi Fitness « synchroniser avec les alarmes du téléphone » ne
lit pas les notifications : l'Horloge Xiaomi se relie, à la sonnerie, à
`AlarmConsoleService` (action `com.xiaomi.wearable.CONSOLE_ALARM_ALERT`),
qui demande `com.mi.fitness.permission.CONSOLE_ALARM_RECEIVE`, de niveau
`signature|privileged` : réservé aux applications signées par Xiaomi ou
installées dans le système. Aucune application tierce n'y a accès.

Écarté : créer en même temps une alarme silencieuse dans l'Horloge
(`AlarmClock.ACTION_SET_ALARM`). Son écran passerait par-dessus celui du
réveil, l'arrêt de l'une n'arrêterait pas l'autre, sa liste se remplirait,
et le compte à rebours n'en profiterait pas.

À la place, **la relance**, mise au point par essais :

- 1.17.0.2 : chaque seconde, sous deux identifiants tour à tour (l'une
  part, l'autre est retirée). Le bracelet vibre bien chaque seconde, et
  « Arrêter » sur le téléphone arrête tout ; mais rien n'arrête depuis le
  bracelet, qui ne montre que « Ignorer ».
- 1.17.0.3 : deux boutons sur la notification du bracelet, « Arrêter » et
  « +10 min ». Mi Fitness les relaie (`setUpActions`, puis
  `postNotifications`) ; le Band 10 ne les montre pas. Hypothèse : le
  retrait de l'autre notification chaque seconde effaçait celle qu'on
  ouvrait.
- 1.17.0.4 : la même notification mise à jour chaque seconde. Mi Fitness
  relaie chaque mise à jour, le bracelet vibre chaque seconde ; toujours
  pas de boutons. Le détail de la notification n'offre que « Ignorer », et
  le journal montre que ce geste ne revient pas au téléphone : il efface
  sur le bracelet seulement.
- 1.17.0.5 : un seul bouton, et une relance toutes les trois secondes.
  Toujours rien : le nombre de boutons n'y est pour rien.

Conclusion : avec Mi Fitness, le Band 10 ne montre pas les boutons d'une
application, et rien ne revient du bracelet ; on arrête sur le téléphone.
Ce qui est gardé :

- la notification mise à jour toutes les trois secondes, sous le même
  identifiant, l'heure affichée restant celle du début de la sonnerie ;
- les deux boutons, « Arrêter » et « +10 min », pour les bracelets et
  montres qui les montrent ;
- dix minutes de relance au plus : ensuite le bracelet se tait, le
  téléphone sonne encore jusqu'à son arrêt d'office ;
- un interrupteur « Bracelet » dans les réglages de chaque réveil et
  compte à rebours, à côté de « Volume progressif », allumé par défaut
  (champ `bracelet` de l'alarme, repris par un report). En réglage
  général, le canal « Alarme, pour le bracelet » se coupe dans Android.

Rien n'est propre au Mi Band : d'autres applications de bracelets et de
montres écartent elles aussi les notifications permanentes ou de faible
importance. Seul le Mi Band est essayé.

## Vérifications

Installer `pkg/unicorn-radio-1.17.0.6-debug.apk` par-dessus. Bracelet
relié, Unicorn-Radio autorisée dans Mi Fitness. Pour suivre ce que Mi
Fitness reçoit et décide :

```
adb logcat -v time | grep NotifySyncService
```

Une ligne « onNotificationPosted … PackageName:org.unicornradio.app » doit
paraître avec « isOngoing = false ».

1. Un compte à rebours d'une minute : à la fin, le bracelet reçoit « Réveil
   radio » (ou son nom) avec l'heure et ce qui sonne ; la notification de la
   sonnerie garde ses boutons ; « Arrêter » retire les deux.
2. Un réveil dans deux minutes : même chose à l'heure dite ; « +1 min » :
   la notification courte part, et revient quand il sonne de nouveau.
3. Un enregistrement court (« Enregistrer », puis « Arrêter ») : la fin
   arrive au bracelet, sans son sur le téléphone.
4. La relance : pendant la sonnerie, le bracelet vibre toutes les trois
   secondes ; le journal montre une ligne « onNotificationPosted Id:2002 »
   toutes les trois secondes. Arrêter sur le téléphone : tout cesse. Au
   bout de dix minutes sans réponse, le bracelet se tait.
5. L'interrupteur « Bracelet » éteint dans un compte à rebours : il sonne
   sur le téléphone, rien au bracelet.
6. Si une notification non permanente n'arrive toujours pas au bracelet,
   l'hypothèse sur `isOngoing` est fausse : le diagnostic est à reprendre
   côté Mi Fitness, sans contourner.
