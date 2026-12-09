# 066 — Les styles d'une station, le clavier de la recherche

Le 2026-12-09. Le style « 00s » ramène Power POP (Turquie) et KISS FM
100.6 (Grèce), « des radios qui ne devraient pas correspondre ». Relevé
dans l'annuaire : la recherche par style est exacte, et ces stations
portent bien l'étiquette « 00s », avec 70s, 80s et 90s. Les étiquettes
sont celles que chaque station se donne ; l'utilisateur laisse la
recherche comme elle est, et demande deux choses :

- « Dans le menu appui long sur la station, on pourrait avoir une option
  pour afficher la liste des styles déclarés par la radio ? »
- « Si je recherche par nom, je tape du texte, puis le bouton recherche,
  mais le clavier de saisie reste ouvert et je dois le fermer
  manuellement pour voir la liste en plein écran. »

## Ce qui change

- **« Styles déclarés… »** dans le menu d'une station, après « Copier
  l'adresse » : une fenêtre avec ses étiquettes, une par ligne. L'entrée
  n'est là que si la station en a (une station ajoutée à la main n'en a
  pas). Les étiquettes sont gardées avec la station, favoris compris.
- **La touche « Rechercher » du clavier**, qui ne faisait rien (la
  recherche part déjà pendant la frappe) : elle ferme le clavier et lance
  la recherche tout de suite, sans attendre la pause de frappe.

Version 1.12.0.3, code 108, en essai.

## Fichiers

`MainActivity.kt`, `res/values/strings.xml`, `res/values-fr/strings.xml`,
`app/build.gradle.kts`.

## Vérification

À relancer : installer `pkg/unicorn-radio-1.12.0.3-debug.apk`.

- Recherche, style « 00s », appui long sur Power POP : « Styles
  déclarés… » montre 00s, 70s, 80s, 90s, pop, rock.
- Une station ajoutée à la main : pas d'entrée « Styles déclarés… ».
- Recherche par nom, taper un nom, la touche « Rechercher » du clavier :
  le clavier se ferme, la liste est en plein écran.
