# 075 — Le texte de chaque fête

Le 2026-12-24 : « pour chaque date remarquable, générer un texte explicatif
de ce qu'est cette fête, historique, célébration, qu'on pourrait lire en
scrollant en dessous du logo quand on l'affiche en pleine page. » Le logo
de tous les jours aussi : « exactement le même comportement ».

## Les textes

Un par logo, vingt-six : d'où vient la fête, ce qu'on y célèbre,
comment on la fête, un ou deux détails marquants. Ton informatif et
neutre ; pour les fêtes religieuses, « les chrétiens y célèbrent »,
« selon la tradition ». Celui de tous les jours présente l'application,
celui de l'anniversaire raconte ce qu'elle a appris depuis la 0.9.3.

Écrits de mémoire, sans source vérifiée en ligne, puis relus et retouchés
par l'utilisateur (les deux textes sur l'application surtout, l'heure de la
première publication, 22 h, gardée à sa demande). Les anecdotes moins sûres
sont dites comme telles : les origines du poisson d'avril, le fabricant de
briquets de la fête des pères, la date de Noël. Un clin d'œil ajouté à
Noël : Coca-Cola n'a pas habillé le Père Noël de rouge, mais ses publicités
de Haddon Sundblom, dès 1931, ont fixé son image.

Ils vivent dans `docs/fetes/textes-fr.md` et `textes-en.md`, une section par
logo, dans le même ordre ; `docs/fetes/vers-strings.py` les passe en
ressources `texte_…`, dans `values-fr` et `values`. Une retouche se fait dans
le Markdown, puis le script.

## L'Épiphanie

Un logo ajouté le 2026-12-25 : la licorne couronnée, une part de galette à
la main. Le 6 janvier, un seul jour, juste après le nouvel an dans la table,
qu'elle ne croise pas ; le dimanche entre le 2 et le 8 janvier, où l'Église
la fête en France, est dit dans son texte. Détouré comme les autres (le fond
noir retiré depuis les bords).

## La journée de la paix

Un logo ajouté le même jour, la licorne entre une colombe et des rameaux
d'olivier : la journée internationale de la paix de l'ONU, le 21 septembre,
la veille de l'automne. Pas la journée mondiale de la paix de l'Église
catholique, le 1er janvier, qui aurait croisé le nouvel an. Une première
version portait une banderole en français ; l'utilisateur l'a refaite sans
texte, pour qu'elle aille aussi en anglais.

## L'affichage

Le logo en grand devient une page qui défile : le logo, son nom, ses dates
en plus petit, puis le texte, en colonne de lecture (640 dp au plus), clair
sur le noir, interligne aéré. Le doigt servant à défiler, un appui sur le
texte ne ferme plus : un appui sur le logo, ou le retour, referme. Le même
chemin depuis la barre (appui court, le logo du jour) et depuis la liste
des logos.

## Vérifications

À relancer : installer l'APK d'essai.

1. Appui court sur le logo de la barre : Noël en grand, son nom, sa date,
   puis le texte ; il défile jusqu'au paragraphe sur Coca-Cola et au
   réveillon.
2. Appui sur le texte : rien ne se ferme ; appui sur le logo : fermé ;
   retour d'Android : fermé.
3. Depuis la liste des logos : chaque logo ouvert porte son texte, celui de
   tous les jours compris.
4. En paysage : le logo plus petit, le texte lisible en défilant.
5. En anglais : les textes anglais.
6. Le 6 janvier, ou depuis la liste des logos : l'Épiphanie, sa date et son
   texte, en français et en anglais.
7. Le 21 septembre, ou depuis la liste des logos : la journée de la paix,
   sa date et son texte, en français et en anglais.
