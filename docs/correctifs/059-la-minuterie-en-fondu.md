# 059 — La minuterie d'extinction en fondu

Le 2026-11-27. « Sur le sleep timer, on a le volume qui baisse
progressivement sur la dernière minute ? »

## Le défaut

Lu dans `Extinction.kt` : non. À l'échéance, la pause tombait d'un coup,
au plein du son : de quoi réveiller celui qui s'endormait.

## Ce qui change

- La dernière minute, le son descend jusqu'au silence, une fois par
  seconde, au carré pour l'oreille ; puis la pause.
- Juste après la pause, le volume revient à son niveau : la prochaine
  écoute ne démarre pas en sourdine.
- Pendant la descente, un geste (pause, relance, une autre station ou un
  autre épisode choisi) annule la minuterie et rend le son : on est
  réveillé. Reprogrammer ou annuler la minuterie le rend aussi. L'épisode
  suivant d'une liste, qui vient de lui-même, n'annule rien.
- Pas de fondu pendant un réveil, qui règle lui-même son volume ; son
  arrêt d'office au bout d'une heure reste une pause franche.

Version 1.10.0, code 94, en essai.

## Fichiers

`lecture/Extinction.kt`, `lecture/ServiceLecture.kt`,
`app/build.gradle.kts`.

## Vérification

À relancer : installer `pkg/unicorn-radio-1.10.0-debug.apk`.

- Une radio, minuterie de 5 min : à 4 min, le son commence à baisser ; à
  5 min, silence puis pause. Relancer : le son au niveau normal.
- Même chose, relancer ou changer de station pendant la descente : le son
  revient d'un coup, la minuterie n'est plus affichée.
- Même chose, reprogrammer 15 min pendant la descente : le son revient,
  la minuterie affiche 15.
