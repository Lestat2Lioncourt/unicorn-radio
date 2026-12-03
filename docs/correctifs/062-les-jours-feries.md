# 062 — Les jours fériés, une case parmi les jours

Le 2026-12-02. Parmi des idées peu communes : « Pas de réveil les jours
fériés ». L'utilisateur la précise : « La case férié est comme une case
des jours de la semaine, on la coche ou pas, même comportement que
dimanche. »

## Ce qui manquait

Un réveil du lundi au vendredi sonnait le lundi de Pâques, le 1er mai, le
14 juillet : il fallait penser à « Ne pas sonner cette fois » la veille.

## Ce qui change

- **« Jours fériés »**, huitième case de la fenêtre des jours, après
  dimanche. Un jour férié suit cette case, et elle seule : cochée, le
  réveil sonne ; décochée, il ne sonne pas, même si le jour de la semaine
  est coché. Les autres jours suivent leur case, comme avant. Seule cochée,
  le réveil ne sonne que les jours fériés.
- Dans la liste et le réglage d'une alarme, « fériés » suit les jours :
  « lun. mar. mer. jeu. ven. fériés ».
- **Les jours fériés de France**, calculés sur le téléphone, sans
  connexion : 1er janvier, lundi de Pâques, 1er et 8 mai, Ascension, lundi
  de Pentecôte, 14 juillet, 15 août, 1er et 11 novembre, 25 décembre.
  Pâques par le calcul de Meeus, Jones et Butcher. Pas ceux de l'Alsace et
  de la Moselle, ni des outre-mer.
- **Les alarmes d'avant** : la case prend la valeur de dimanche, comme le
  dit la demande. Un réveil de semaine ne sonne plus les jours fériés ; un
  réveil de tous les jours, ou du week-end, continue. Une alarme d'une
  fois sonne à sa date, fériée ou non. Une nouvelle alarme part du lundi
  au vendredi, la case décochée.

Version 1.11.0.2, code 99, en essai.

## Français, dans le nom

Le même jour : « Ne serait-il pas important de rajouter à la case Jours
fériés « français », pour ne pas mettre d'ambiguïté si des étrangers
utilisent l'application ? » La case devient « Jours fériés français »
(« French public holidays ») ; la ligne des jours garde « fériés », court
(1.11.0.3, code 100).

## Fichiers

`lecture/Feries.kt` (nouveau), `lecture/Reveil.kt`, `MainActivity.kt`,
`res/values/strings.xml`, `res/values-fr/strings.xml`,
`app/build.gradle.kts`.

## Vérification

À relancer : installer `pkg/unicorn-radio-1.11.0.3-debug.apk`.

- Une alarme du lundi au vendredi, d'avant : « Les jours » montre huit
  cases, « Jours fériés français » décochée (en anglais « French public
  holidays ») ; la ligne des jours n'a pas « fériés ».
- Le jeudi 24 décembre 2026, un réveil du lundi au vendredi, « Jours
  fériés » décochée, mis en marche : la prochaine sonnerie annoncée est le
  lundi 28, pas le vendredi 25. La case cochée : le vendredi 25.
- Cocher « Jours fériés » seule : l'alarme annonce le 25 décembre
  (puis le 1er janvier).
