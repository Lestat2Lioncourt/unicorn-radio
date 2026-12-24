# 074 — La page des logos

Le 2026-12-23 : « on pourrait, suite à un appui long sur le logo, avoir une
page avec la liste de tous les logos en place avec leur sous-titre ? » Puis :
« simplement le logo et sa légende, ceux qui connaissent feront le lien ».

## Ce qui est fait

- **Un appui long sur le logo de la barre** ouvre « Les logos » : une ligne
  par logo, l'image et le nom de la fête. Celui de tous les jours d'abord,
  sous le nom de l'application, puis les fêtes dans l'ordre de l'année.
  Pas de dates : celles qui bougent auraient fait des légendes trop longues.
- **Un appui sur une ligne** ouvre ce logo en grand, comme l'appui court sur
  la barre le fait pour celui du jour.
- **Une seule table**, `Fetes.FETES` : chaque fête y porte son nom, ses
  deux images, sa ressource, son rang dans l'année et les jours où elle
  tombe. Le logo du jour et la page la lisent tous deux ; une fête ajoutée
  y paraît d'elle-même.
- **Les fêtes chrétiennes d'abord** dans la table, décidé le même jour :
  quand deux fêtes tombent le même jour (l'hiver le 22 décembre et Noël,
  Hanoukka, l'Aïd qui avance de onze jours par an), la première l'emporte.
  « L'application célèbre tout, mais garde une identité. »

## Trois logos de plus

Le même jour, posés dans `debug/logos/` : la journée mondiale de la radio
(13 février), la Saint-Valentin (14 février), la fête nationale des
Philippines (12 juin), chacune le jour même en attendant les durées. Le
nouvel an y a été remplacé par la version retouchée.

Les Philippines et la radio venaient en JPEG sur fond noir, sans
transparence. Détourées : le noir relié au bord de l'image (aucune
composante au-dessus de 40) devient transparent, puis dans une bande de
trois pixels autour, la couleur est divisée par sa luminosité et l'opacité
multipliée par elle, pour fondre le bord sans halo. Le noir enfermé dans le
dessin (la télé, les gants) n'est pas relié au bord : il reste.

## Quatre de plus, et une lueur à sauver

Puis Mardi gras (47 jours avant Pâques), la Chandeleur (2 février, date
nouvelle), l'anniversaire d'Unicorn-Radio (29 octobre) et Halloween
(31 octobre), en JPEG sur fond noir eux aussi.

Le détourage seul laissait une tache sombre autour des lueurs posées sur le
noir, la flamme d'une bougie, la crêpe qui saute : plus claires que le seuil
du fond, elles n'étaient pas reliées à lui. Une étape de plus : depuis le
fond, les pixels sombres et chauds (plus rouges que bleus, aucune
composante au-dessus de 140) qui le touchent deviennent de la lumière sur
transparence, par la même division. Les objets sombres froids ou neutres
qui touchent le fond, un gant, la poêle, le chapeau de sorcière, restent
opaques.

**Mardi gras croise la radio et la Saint-Valentin** certaines années (le
13 février 2029, le 14 février 2040) : rangé plus haut dans la table, avec
les fêtes chrétiennes, il l'emporte. La Chandeleur aussi est placée avant
les fêtes civiles.

## Le nom et les dates, l'ordre qui vient

Demandé ensuite : le logo en grand porte son nom dessous, et en plus petit
les jours de la prochaine fois qu'il paraît ; la liste aussi, sous le nom.
Les dates seules, sans la règle : « 9 févr. 2027 », « 20 – 25 déc. 2026 ».
`Fetes.prochaine` essaie les jours un à un avec la règle même de la fête,
celle en cours comprise : la date dite ne peut pas s'écarter de celle où le
logo paraît. La liste suit l'ordre de ces dates, celle en cours d'abord,
le logo de tous les jours en tête ; le titre « Les logos » est parti,
inutile.

## Toutes les dates envisagées

Le 2026-12-24, quatorze images de plus, « toutes les images envisagées » :
poisson d'avril, printemps, fête des mères, fête des pères, fête de la
musique, été, fête nationale des États-Unis, fête nationale, automne,
hiver, nouvel an chinois, Hanoukka, Aïd el-Fitr, et une nouvelle Chandeleur
« avec de vraies crêpes » qui remplace la première. Chacune le jour même en
attendant les durées, sauf Hanoukka, huit jours.

- **Les calendriers d'Android** (`android.icu`) donnent les fêtes qui
  bougent : le nouvel an chinois (1er jour du 1er mois), Hanoukka (25
  kislev, huit jours), l'Aïd el-Fitr (1er chawwal, tables Umm al-Qura ; un
  jour d'écart possible avec l'observation de la lune). La fête des mères :
  le dernier dimanche de mai, le premier de juin si c'est la Pentecôte ; la
  fête des pères, le troisième dimanche de juin.
- **Les dates dites suivent le logo montré**, priorité comprise :
  `Fetes.prochaines` passe une fois sur l'année et note, pour chaque fête,
  la première suite de jours où son logo paraît vraiment. Hanoukka 2027
  (25 décembre – 1er janvier) se montre du 26 au 30, entre Noël et le nouvel
  an ; le printemps 2027 tombe dans la semaine de Pâques et se montre en
  2028. Une fête cachée toute l'année n'a pas de date et va en fin de
  liste. L'hiver, prévu le 22 décembre, l'était par Noël : il passe au 21,
  et Noël au 22 – 25 décembre, décidé le 2026-12-24.
- Le détourage des lueurs a éclairci à tort le disque de trois images aux
  tons chauds et sombres (Aïd, automne, nouvel an chinois) : elles sont
  détourées sans cette étape.

## La vraie date, pas la plage d'affichage

« Noël est le 25 décembre mais on l'affiche du 22 au 25. Dans la liste des
logos, il faut mettre la vraie date : la date réelle est instructive, pas
la plage d'affichage. » Chaque fête porte maintenant ses vrais jours à côté
de ceux où le logo paraît, quand ils diffèrent : Noël le 25, Pâques le
dimanche, le nouvel an le 1er janvier, le nouvel an chinois son premier
jour ; Hanoukka garde ses huit jours, qui sont la fête. La liste et le logo
en grand disent ces vrais jours, et la liste suit leur ordre. Pendant que
le logo paraît, c'est la date de cette fois-ci, même passée : le lundi de
Pâques, Pâques dit encore le dimanche. La vraie date est dite même les
années où une fête prioritaire cache le logo (le printemps 2027, dans la
semaine de Pâques). Ce qui supersède le paragraphe précédent sur les dates
qui « suivent le logo montré ».

**Le nouvel an chinois** paraît de la veille au troisième jour (le
réveillon et les jours les plus fêtés ; la fête dure quinze jours) et cède
à Mardi gras, à la Chandeleur et à la Saint-Valentin, décidé le
2026-12-24 ; rangé après elles, il cède aussi à la journée de la radio.

## Sans attendre

« Je constate une latence entre l'appui long et l'affichage de la liste. »
Deux causes : les dates de toutes les fêtes, quatre cents jours essayés
chacune, recalculées pour chaque ligne, le calendrier chinois d'Android,
astronomique et lent, appelé à chaque jour essayé ; et les vingt-quatre
images de 720 pixels décodées d'un coup pour des vignettes. Maintenant :

- les prochaines dates sont calculées **une fois, à l'ouverture de
  l'application**, en arrière-plan (`Fetes.preparer`), gardées avec le jour
  du calcul, et recalculées si le jour a changé ;
- le nouvel an chinois, Hanoukka et l'Aïd sont cherchés **une fois par
  année grégorienne** et retenus : le choix du logo du jour, refait chaque
  seconde en mode télé, ne repasse plus par les calendriers d'Android ;
- les vignettes sont chargées par Coil, hors du fil de l'écran, réduites à
  leur taille.

## Vérifications

À relancer : installer l'APK d'essai.

1. Appui long sur le logo de la barre (vérifié le 23 décembre 2026, avant
   les quatorze de plus) : onze lignes,
   sans titre, Unicorn-Radio, puis Noël (20 – 25 déc. 2026), Nouvel an
   (31 déc. 2026 – 1er janv. 2027), Chandeleur, Mardi gras (9 févr.),
   Journée mondiale de la radio, Saint-Valentin, Pâques (22 – 29 mars),
   Philippines, Anniversaire, Halloween ; chacune avec son image et ses
   dates en plus petit, aucune avec un halo noir.
2. Appui sur une ligne : ce logo en grand, son nom dessous, ses dates en
   plus petit ; un appui le referme, la liste est toujours là ; OK la ferme.
3. Appui court sur le logo de la barre : toujours le logo du jour en grand.
4. En anglais : Easter, Christmas, New Year, et les dates à l'anglaise.
