# 072 — Couper le son

Le 2026-12-23 : « serait-il possible de rajouter un bouton mute qui
apparaîtrait sur la page principale et aussi sur la page du mode télé ? »

## Ce qui est fait

- **Ce que coupe le bouton** : le son d'Unicorn-Radio seulement. La
  lecture continue en silence, les autres applications gardent le leur ; un
  second appui rend le son, sans rien relancer.
- **Page principale** : un haut-parleur dans la barre de lecture, entre le
  cœur et la minuterie, barré quand le son est coupé.
- **Mode télé** : le même, en haut à gauche, l'heure étant à droite.
  - Sur un second écran, qu'on ne touche pas, seule l'icône barrée paraît,
    quand le son est coupé ; on le remet depuis le téléphone.
  - Rien sur l'écran du réveil, qui reprend la même vue.
- **Le son reste coupé** d'une station à l'autre, jusqu'au prochain appui.
  **Un réveil qui sonne le remet toujours** : un son coupé la veille ne
  doit pas empêcher de se réveiller.
- **Pas de bouton dans la notification** ni dans la pastille d'Android :
  le système n'en prévoit pas pour le son.

## Comment

Le volume du joueur était posé à plusieurs endroits : la montée du réveil,
le fondu de la minuterie, la sourdine d'avant l'heure dite, la fin d'un
réveil. Tous passent maintenant par `ServiceLecture.poserLeVolume`, qui
garde le volume voulu et donne 0 au joueur tant que le son est coupé ;
`couperLeSon` rend le volume voulu. Rien de ces mécanismes ne change, la
coupure s'y ajoute par-dessus. L'état vit dans le service : s'il est
recréé, le son revient.

## Vérifications

À relancer : installer l'APK d'essai.

1. Une station qui joue : le haut-parleur coupe le son, l'icône se barre,
   la station continue (le titre avance) ; un second appui rend le son.
2. Son coupé, changer de station : toujours coupé.
3. Mode télé sur le téléphone : le bouton en haut à gauche fait la même
   chose ; l'icône suit celle de la page principale, dans les deux sens.
   Un appui ailleurs ferme toujours le mode télé.
4. Son coupé, un compte à rebours de deux minutes : à l'heure dite, le
   réveil s'entend ; en revenant dans l'application, l'icône n'est plus
   barrée.
5. Son coupé pendant la dernière minute de la minuterie d'extinction : la
   lecture s'arrête comme prévu ; remis, le son revient au bon niveau.
