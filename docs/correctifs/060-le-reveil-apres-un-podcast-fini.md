# 060 — Le réveil après un podcast fini dans la nuit

Le 2026-11-30. « J'ai une alarme programmée à 7 h sur une radio avec
volume progressif. Mais ce matin elle a sonné plein volume sur le son
d'alarme du téléphone. » La veille, l'utilisateur s'était endormi sur un
podcast, lu jusqu'au bout.

## Le défaut

Lu dans `ServiceLecture.sonner` : une alarme qui trouve une écoute en
cours n'y touche pas, puis, à l'heure dite, la met en pause et fait partir
la sonnerie du téléphone d'un coup, au plein (054). Une écoute en cours,
c'était un lecteur chargé, sans pause demandée, pas à l'arrêt. Un podcast
ou une liste allé jusqu'au bout laisse le lecteur ainsi : arrivé à la fin,
sans pause. Un flux resté à charger toute la nuit aussi. L'alarme les
prenait pour une écoute : sonnerie au plein, ni la station ni la montée.

La minuterie d'extinction, elle, met le lecteur en pause : après elle, le
réveil sonnait bien.

## Ce qui change

N'est une écoute en cours que ce qui joue vraiment du son. Un épisode
fini, un flux bloqué sans son, sont comme rien : la station de l'alarme
part, avec sa montée progressive.

Version 1.10.0.1, code 95, en essai.

## Fichiers

`lecture/ServiceLecture.kt`, `app/build.gradle.kts`.

## Vérification

À relancer : installer `pkg/unicorn-radio-1.10.0.1-debug.apk`.

- Une alarme sur une station, progressive, dans trois minutes. Lancer un
  épisode, l'avancer à sa dernière minute, le laisser finir (dernier de
  la liste). À l'heure dite : la station, le son qui monte.
- Même alarme, une radio qui joue : à l'heure dite, la radio en pause et
  la sonnerie du téléphone par-dessus, comme avant.
