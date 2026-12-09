# 065 — Les styles par ordre alphabétique

Le 2026-12-09. L'utilisateur demande le critère de tri des genres dans la
liste déroulante de la recherche, puis : « en ordre alphabétique ».

## Ce qui n'allait pas

La liste des styles venait de l'annuaire dans l'ordre de la popularité :
les 80 étiquettes portées par le plus de stations, de la plus répandue à
la moins répandue. Pour y trouver un nom, il fallait tout parcourir. Les
pays et les langues, eux, étaient déjà par ordre alphabétique.

## Ce qui change

Les mêmes 80 styles, les plus portés, rangés par ordre alphabétique après
« Tous les styles ». Les noms restent ceux de l'annuaire, en minuscules
et souvent en anglais.

Version 1.12.0.1, code 106, en essai.

## Plus de styles : au moins 50 stations

Le même jour : « Je ne vois pas les styles 50s ou 60s, à quoi est-ce dû ?
Pas assez de radios ? » Oui : relevé dans l'annuaire ce jour-là, le 80e
style, « religion », comptait 363 stations ; « 60s » était 138e (234
stations), « 50s » 412e (70), « 1950s » 457e (62). Une station choisit ses
étiquettes : un même style s'écrit parfois de deux façons.

La liste prend maintenant tous les styles portés par au moins 50 stations
en état de marche, environ 550, toujours de A à Z. À 100 stations, il y
en aurait eu environ 300, sans « 50s ».

Version 1.12.0.2, code 107, en essai.

## Fichiers

`annuaire/Annuaire.kt`, `MainActivity.kt`, `app/build.gradle.kts`.

## Vérification

À relancer : installer `pkg/unicorn-radio-1.12.0.2-debug.apk`.

- La liste des styles est longue (environ 550) : « 50s », « 1950s » et
  « 60s » y sont, à leur place alphabétique.

- Recherche, la liste des styles : « Tous les styles », puis de A à Z.
- Choisir un style, par exemple « jazz » : les stations trouvées sont
  bien de ce style, pas de celui qui était à sa place avant.
