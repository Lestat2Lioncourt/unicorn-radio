# 073 — Le logo des jours de fête

Le 2026-12-23 : « pourrait-on envisager que pour des dates particulières le
logo change ? Un peu comme fait Google sur sa page. » Trois logos fournis :
Noël, Pâques, le nouvel an.

## Les dates

- **Noël** : du 20 au 25 décembre inclus ; du 22 au 25 depuis le
  2026-12-24, l'hiver prenant le 21 (voir 074).
- **Le nouvel an** : le 31 décembre et le 1er janvier.
- **Pâques** : du lundi qui précède au lundi de Pâques inclus, Pâques
  calculé (`Feries.paques`) : en 2027, du 22 au 29 mars ; en 2028, du 10
  au 17 avril.

## Ce qui change

`lecture/Fetes.kt` dit le logo du jour. Il remplace `logo` partout où le
logo paraissait :

- la barre de l'accueil, sur les deux onglets ;
- l'image d'une station sans logo, ou d'un épisode sans vignette, sur le
  lecteur d'Android (notification, écran verrouillé) : `LOGO_PAR_DEFAUT`
  est relu à chaque fois ; `estLeLogoParDefaut` reconnaît toutes ses
  variantes, pour qu'une image posée la veille d'une fête ne passe pas pour
  le logo d'une station ;
- la grande icône des notifications de réveil et d'avertissement.

**L'icône de l'application ne change pas** : Android la recharge mal,
raccourcis et widget pouvaient disparaître.

Demandé ensuite le même jour :

- **Un appui sur le logo de la barre l'ouvre en grand**, sur fond noir, à
  80 % du petit côté de l'écran ; un appui n'importe où le referme. La
  barre ne rend pas son logo cliquable : `brancherLeLogo` retrouve sa vue
  parmi les enfants de la barre, à chaque fois que le logo est posé.
- **En mode télé et sur l'écran du réveil**, le logo du jour en bas à
  droite, à 96 dp, un peu plus petit que celui de la station (120 dp) ;
  relu chaque seconde avec le reste, il change à minuit. Sur un second
  écran aussi.
- Pour qu'il reste net en grand, chaque logo existe aussi à 720 pixels, en
  WebP (`drawable-nodpi/logo_…_grand.webp`, 60 à 150 Ko) : en PNG, les
  quatre pesaient 2,3 Mo.

## Les images

Réduites aux tailles de `logo.png`, de 36 à 144 pixels, dans
`drawable-mdpi` à `drawable-xxxhdpi`. Les originaux, 1254 pixels, restent
dans `debug/`, jamais commité. Celle du nouvel an avait un halo noir entre
les rayons des feux d'artifice, hors du disque : le noir y est devenu
transparence (couleur divisée par sa luminosité, l'opacité multipliée par
elle), dans deux cadres autour des feux et hors du disque seulement, pour ne
pas toucher au chapeau noir.

Une fête de plus : son image aux mêmes tailles, et une ligne dans
`Fetes.logo()`.

## Vérifications

À relancer : installer l'APK d'essai.

1. Aujourd'hui, 23 décembre : le logo de Noël dans la barre de l'accueil,
   onglets Radio et Podcasts.
2. Une station sans logo : le logo de Noël sur le lecteur, dans la
   notification et sur l'écran verrouillé ; en mode télé, les initiales
   (le logo par défaut n'est pas celui de la station).
3. Le 26 décembre : le logo de tous les jours, à l'ouverture suivante de
   l'application. Le 31 : celui du nouvel an.
4. Un appui sur le logo de la barre : il s'ouvre en grand, net ; un appui
   le referme. Ailleurs dans la barre, rien ne change (retour, menu).
5. Mode télé et écran du réveil : le logo du jour en bas à droite ; un nom
   de station long est coupé avant lui.
