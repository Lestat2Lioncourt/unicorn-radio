# 080 — L'enregistrement

Le 2026-12-28, en comparant aux autres applications : l'enregistrement,
le point fort d'Audials, manquait. Retenu avec l'utilisateur : tout de
suite depuis le menu d'une station, et programmé « sur le principe d'un
magnétoscope ».

## Ce qui est fait

- **`enregistrement/ServiceEnregistrement.kt`** : un service au premier
  plan (`dataSync`) ouvre sa propre connexion au flux et en recopie les
  octets tels quels (MP3, AAC, Ogg), sans réencodage. Indépendant de la
  lecture : on écoute une autre station, on caste, pendant qu'une station
  s'enregistre ; plusieurs à la fois, une seule par station. Les
  redirections suivies comme pour le Cast (`Adresses`), sans titres ICY
  mêlés au son.
- **La coupure** : reprise seule dans le même fichier, un essai toutes les
  cinq secondes ; coupures et secondes manquantes comptées. Trois minutes
  sans retour : arrêt, ce qui est enregistré est gardé, « Interrompu à … ».
- **Quatre heures au plus** par enregistrement.
- **Le HLS** est refusé d'emblée (pas proposé dans les programmations) ;
  une liste (M3U, PLS) ou une page à la place du son aussi.
- **Les fichiers** dans `Musique/Unicorn-Radio`, par le MediaStore,
  « Station AAAA-MM-JJ HH-MM.mp3 », cachés aux autres applications tant
  qu'ils s'écrivent. D'où Android 10 au moins : avant, une permission de
  stockage de plus ; un message le dit.
- **`enregistrement/Enregistrements.kt`** : les programmations et les
  fiches. Une programmation : station, heure, jours (aucun : la prochaine
  fois que l'heure revient), durée, « Chaque semaine » ; donnée à Android
  en alarme exacte (`setExactAndAllowWhileIdle`), pas en réveil, pour ne
  pas allumer l'icône du réveil. Reprogrammées au démarrage du téléphone
  (par le récepteur du réveil) et à l'ouverture de l'application.
- **Le menu de la station** (appui long, sur la ligne du lecteur ou dans
  une liste) : « Enregistrer », ou « Arrêter l'enregistrement ».
- **La ligne du lecteur** : un point rouge devant le nom de la station qui
  s'enregistre.
- **Les notifications** : en cours, la station, depuis quand, jusqu'à
  quand, « Arrêter » ; à la fin, terminé (sa durée, ou ses coupures), ou
  pourquoi rien n'a pu être enregistré.
- **Le menu « … »** : Enregistrements, sous Configuration du son, avec
  « Mes enregistrements… » (le plus récent en tête : date, durée, taille,
  avertissement de coupure ; un appui : écouter, arrêter, supprimer avec
  son fichier) et « Mes programmations… » (la liste, chacune son
  interrupteur, « ＋ Nouvelle programmation… »).
- **Écouter dans l'application** (essai du 2026-12-28 : « Écouter »
  ouvrait le lecteur du téléphone, sans résultat au casque) : le lecteur de
  l'application, avec la barre pour avancer et reculer, la notification,
  le casque ; le titre, la station et la date. Le flux recopié n'a ni
  en-tête ni index : le lecteur se déplace au débit constant
  (`setConstantBitrateSeekingEnabled`), sans effet sur les directs. Ni
  station ni épisode : pas de titres passés, pas de dernière écoute, la
  loupe de Shazam pour identifier un morceau. Pas sur une enceinte Cast,
  qui ne peut pas aller chercher un fichier du téléphone : un message.
- **Revenir au direct** (« comment en sortir pour revenir au direct ? ») :
  pendant un enregistrement, précédent et suivant disparaissent, seuls à
  ne servir à rien ; un stop à leur place joue la station en direct. Sa
  fiche est gardée avec l'enregistrement ; pour les premiers essais, faits
  avant, la station de mes listes.

Plus tard : le HLS, le découpage par titres.

## Vérifications

À relancer : installer l'APK d'essai.

1. Appui long sur la ligne du lecteur, « Enregistrer » : le point rouge
   devant le nom, la notification « Enregistrement en cours ».
2. « Arrêter » dans la notification : la notification de fin, la ligne
   dans « Mes enregistrements », le fichier dans Musique/Unicorn-Radio.
3. « Écouter » : l'enregistrement joue dans l'application, la barre
   d'avancement permet d'avancer et de reculer ; ni précédent ni suivant,
   un stop qui joue la station en direct.
4. Pendant un enregistrement, écouter une autre station : les deux
   continuent.
5. Wifi coupé une minute pendant l'enregistrement : au retour, « ⚠ 1
   coupure, environ … manquantes » dans la liste et la notification de fin.
6. « Mes programmations », une nouvelle dans deux minutes, cinq minutes de
   durée, téléphone en veille : l'enregistrement part seul, s'arrête seul.
7. Une station HLS : « Les flux HLS ne s'enregistrent pas encore. »
8. « Supprimer » : la ligne et le fichier disparaissent.
