# Historique

Une entrée par chantier, la plus récente en tête. Le détail de chacun est
dans `correctifs/`.

## 2026-12-30 — 083 · Les autorisations

Une seule liste « Autorisations », ouverte après la première alarme
programmée depuis l'installation, puis par Configuration : notifications,
notification de l'alarme qui sonne, alarmes exactes, plein écran,
batterie, et sur Xiaomi le démarrage automatique et les autres
autorisations. Chaque ligne dit son état quand il se lit, un appui ouvre
le réglage, la liste revient au retour.

## 2026-12-30 — 082 · Le bracelet

Le réveil qui sonne, la fin d'un compte à rebours et la fin d'un
enregistrement arrivent sur un bracelet ou une montre : une notification
courte, non permanente, relancée toutes les trois secondes pendant dix
minutes au plus, en plus de celle de la sonnerie, qui ne change pas ; un
interrupteur « Bracelet » par réveil et compte à rebours ; la fin d'un
enregistrement sur un canal d'importance normale. Sans son ajouté sur le
téléphone.

## 2026-12-28 — 081 · La sonnerie, téléphone en main

Un réveil ou un compte à rebours qui sonne pendant qu'on tient le
téléphone : un appui sur le bandeau ouvre l'écran du réveil, avec +1 min
et +10 min, plutôt que l'application. La notification n'est plus rangée
avec les annonces, où ses boutons se cachaient.

## 2026-12-28 — 080 · L'enregistrement

Enregistrer une station tout de suite, depuis son menu, ou à l'heure dite
avec « Mes programmations » (jours, durée, chaque semaine). Le flux recopié
tel quel, sans perte, dans Musique/Unicorn-Radio ; quatre heures au plus ;
les coupures reprises seules et signalées. Indépendant de l'écoute et du
cast. Pas encore les flux HLS.

## 2026-12-28 — 079 · Identifier avec Shazam

Une station sans titre : la loupe à la place du cœur lance Shazam en
écoute. Dans le menu de la station depuis la ligne du lecteur, « Chercher
le titre… » et « Identifier avec Shazam ». Au casque, Shazam capte le son
du téléphone, Android le demande à chaque fois.

## 2026-12-28 — 078 · Le menu réorganisé

Le menu « … » tenait plus que l'écran. À la racine, ce qui sert tous les
jours (échanger avec un téléphone proche, réveil, compte à rebours, titres
aimés, invitation) ; le reste en trois sous-menus : Configuration du son,
Importer/Exporter, Configuration. « Exporter mes radios » devient
« Exporter une liste ».

## 2026-12-26 — 077 · Android Auto

Unicorn-Radio sur l'écran de la voiture : mes favoris, mes dossiers, mes
podcasts, la recherche au clavier ou à la voix ; une station joue avec sa
liste derrière elle. Android Auto cache les applications venues d'ailleurs
que le Play Store : `docs/android-auto.md` explique, une fois, comment
l'autoriser.

## 2026-12-26 — 076 · Le Cast

Un bouton Cast dans la barre : la radio part sur une enceinte ou une TV
Cast, qui va chercher le flux elle-même, `http` compris ; le téléphone
devient une télécommande, et on peut couper son wifi. Retour sur le
téléphone en pause ; égaliseur et spectre grisés pendant le cast ; le réveil
sonne toujours sur le téléphone. Une station dont l'adresse fait des
détours part avec l'adresse finale ; une station que l'enceinte ne peut
pas lire donne un message au lieu de relancer la précédente.

## 2026-12-24 — 075 · Le texte de chaque fête

Sous chaque logo ouvert en grand, un texte à lire en faisant défiler :
d'où vient la fête, ce qu'on y célèbre, comment on la fête. Vingt-six
textes, en français et en anglais, celui de tous les jours présentant
l'application. Deux logos de plus : l'Épiphanie, le 6 janvier, et la
journée internationale de la paix, le 21 septembre.

## 2026-12-23 — 074 · La page des logos

Un appui long sur le logo de la barre : tous les logos, chacun avec le nom
de sa fête ; un appui en ouvre un en grand. Une seule table des fêtes, les
fêtes chrétiennes d'abord quand deux tombent le même jour. Sept logos de
plus : la Chandeleur, la journée mondiale de la radio, la Saint-Valentin,
Mardi gras, la fête nationale des Philippines, l'anniversaire
d'Unicorn-Radio, Halloween. Puis quatorze : poisson d'avril, les quatre saisons,
fêtes des mères et des pères, fête de la musique, fêtes nationales de
France et des États-Unis, nouvel an chinois, Hanoukka, Aïd el-Fitr, et une
nouvelle Chandeleur.

## 2026-12-23 — 073 · Le logo des jours de fête

Le logo de l'application change pour Noël (du 20 au 25 décembre), le
nouvel an (31 décembre et 1er janvier) et Pâques (du lundi qui précède au
lundi de Pâques) : dans la barre de l'accueil, sur le lecteur d'une station
sans logo, dans les notifications. L'icône du téléphone ne change pas. Un
appui sur le logo de la barre l'ouvre en grand ; le mode télé et l'écran du
réveil le portent en bas à droite.

## 2026-12-23 — 072 · Couper le son

Un haut-parleur dans la barre de lecture et en mode télé : le son
d'Unicorn-Radio coupé, la lecture continue en silence. Il reste coupé
d'une station à l'autre ; un réveil qui sonne le remet toujours.

## 2026-12-15 — 071 · Les doublons de la recherche

Une ligne par station dans le résultat d'une recherche, plus une par fiche
de l'annuaire : groupées par adresse du flux puis par nom nettoyé dans le
même pays, comme sur le bureau, sans ses pastilles. De chaque groupe reste
la meilleure qualité, le plus fort débit.

## 2026-12-15 — 070 · Tout le résultat dans un dossier

« Ranger les 48 dans… » à côté du compte des résultats d'une recherche :
la liste des stations, toutes cochées, on décoche ce qu'on ne veut pas,
puis le dossier. Celles déjà là sont passées ; un seul enregistrement, et
le serveur apparié suit par le geste qu'il connaît.

## 2026-12-11 — 069 · Chaque mise à jour retire le plein écran

Sur HyperOS, chaque mise à jour de l'application retire l'autorisation
d'allumer l'écran au réveil. À chaque ouverture, tant qu'une alarme est en
marche et que l'autorisation manque, une fenêtre le dit et mène au réglage.
Les alarmes sont aussi redonnées à Android à chaque ouverture, et un
redémarrage du téléphone dont l'application n'a pas été prévenue
(démarrage automatique coupé) est signalé.

## 2026-12-10 — 068 · L'écran du réveil reste noir

Une mise à jour d'Android avait retiré en silence l'autorisation du plein
écran : le réveil sonnait, l'écran restait éteint. Tant qu'elle manque, une
ligne ⚠ en tête des listes d'alarmes le dit, et un appui ouvre le réglage,
même là où le téléphone l'a retiré de ses menus. « Arrêter » sur une
alarme arrête aussi le lecteur, qui ne reste plus en pause dans les
notifications.

## 2026-12-09 — 067 · Déplacer un dossier dans un autre

« Déplacer vers… » dans le menu d'un dossier : la racine ou un autre
dossier, avec ses stations et ses sous-dossiers, comme sur le bureau.
Apparié, le serveur reçoit le même résultat par les gestes qu'il connaît.

## 2026-12-09 — 066 · Les styles d'une station, le clavier de la recherche

« Styles déclarés… » dans le menu d'une station : les étiquettes qu'elle
s'est données dans l'annuaire, de quoi comprendre pourquoi elle sort d'un
style. La touche « Rechercher » du clavier lance la recherche et ferme le
clavier.

## 2026-12-09 — 065 · Les styles par ordre alphabétique

Dans la recherche, la liste des styles était dans l'ordre de leur
popularité, et s'arrêtait aux 80 premiers : ni « 50s » ni « 60s ». Elle
prend maintenant tous les styles d'au moins 50 stations, environ 550, de
A à Z comme les pays et les langues.

## 2026-12-04 — 064 · « Si jour férié », trois réponses au lieu d'une case

La case des fériés se lisait de deux façons : le joueur de foot du samedi
ne pouvait pas garder son samedi férié sans sonner tous les fériés. Une
ligne « Si jour férié » la remplace : comme d'habitude, ne pas sonner,
sonner aussi. Les alarmes d'avant gardent leur comportement.

## 2026-12-02 — 063 · Chercher un titre aimé dans une appli de musique

« Chercher dans… », sur un titre aimé : les applis de musique installées
(Amazon Music, Apple Music, Deezer, Qobuz, SoundCloud, Spotify, Tidal,
YouTube Music), la dernière en tête, ou le web. L'appli s'ouvre sur sa
recherche, sans couper la radio. « Toujours celle-ci » évite le choix. Le même menu
par un appui long dans « Précédemment » ; après, on revient à la liste.

## 2026-12-02 — 062 · Les jours fériés, une case parmi les jours

« Jours fériés français », huitième case des jours d'un réveil : cochée, il sonne
un jour férié, décochée, non, quel que soit le jour de la semaine. Les
fêtes françaises, calculées sur le téléphone. Les alarmes d'avant prennent
la valeur de dimanche.

## 2026-12-01 — 061 · L'égaliseur par station, et un gain

Un gain sur l'ensemble dans l'égaliseur, de −12 à +12 dB. « Pour cette
station seulement » garde l'égaliseur et le gain de la station qui joue :
ils reviennent dès qu'elle rejoue, le réglage général ailleurs. Ces
réglages voyagent dans le fichier d'export.

## 2026-11-30 — 060 · Le réveil après un podcast fini dans la nuit

Un podcast lu jusqu'au bout dans la nuit passait pour une écoute en cours :
l'alarme faisait partir la sonnerie du téléphone au plein, au lieu de sa
station en montée progressive. Seul ce qui joue vraiment compte désormais.

## 2026-11-27 — 059 · La minuterie d'extinction en fondu

La dernière minute de la minuterie, le son descend jusqu'au silence avant
la pause, puis revient à son niveau pour la prochaine écoute. Un geste
pendant la descente annule la minuterie.

## 2026-11-27 — 058 · La liste de lecture lisible, et le lecteur sur deux rangs

Un « + » au bout de chaque épisode, plein quand il est à la suite, comme
sur le bureau. Dans la liste de lecture, un épisode touché joue à sa
place, et la suite enchaîne ceux du dessous : de quoi rejouer ce qu'on a
manqué ; la liste suit l'épisode en cours. Le lecteur sur deux rangs, le cœur et la
minuterie sous les boutons de lecture, le nom sur deux lignes.

## 2026-11-27 — 057 · Le réveil ne se laisse plus couper par le casque

Un casque Bluetooth relié aussi à un ordinateur qui joue mettait le réveil
en pause, et on n'entendait rien. Pendant le réveil, les pauses d'Android
et des boutons du casque sont ignorées : il s'arrête par l'écran ou la
notification.

## 2026-11-22 — 056 · Les noms de stations en entier

Le nom d'une station passe sur deux lignes s'il le faut, au lieu d'être
coupé : dans la recherche, les favoris et les dossiers.

## 2026-11-21 — 055 · Aimer plusieurs titres de « Précédemment »

La fenêtre « Précédemment » reste ouverte quand on touche un titre : le
cœur apparaît ou disparaît sur la ligne, on en aime plusieurs à la suite.
Une ligne dit le geste.

## 2026-11-19 — 054 · L'écran du réveil, et la sonnerie par-dessus une écoute

À l'heure dite, l'écran s'allume sur le mode télé avec « Écouter »,
« Arrêter », « +1 min » et « +10 min ». « +1 min » coupe le son, la
station continue en muet, puis le son remonte. « Écouter » garde la
station en écoute ordinaire, au casque seul s'il y en a un. Une alarme
qui tombe pendant une écoute ne la remplace plus : à l'heure dite,
l'écoute se met en pause, la sonnerie du téléphone part ; « Arrêter »
rend l'écoute, un report sonne avec la station de l'alarme.

## 2026-11-18 — 053 · Chercher à la voix

Un micro à droite du champ de recherche des radios : on dit le nom, la
recherche part.

## 2026-11-18 — 052 · Le filtre par langue

La recherche dans l'annuaire filtre aussi par langue, à côté du pays et
du style : soixante-dix-huit langues, nommées dans celle du téléphone.

## 2026-11-18 — 051 · Les stations d'un dossier en boucle

« Suivante » sur la dernière station d'une liste revient à la première,
« précédente » sur la première va à la dernière. Pas pour les épisodes.

## 2026-11-17 — 050 · La radio de secours, et deux minutes d'avance

Une alarme sur une station peut avoir une radio de secours, lancée si le
flux ne joue pas ; la sonnerie vient ensuite. La station démarre deux
minutes avant l'heure, en muet, au lieu d'une.

## 2026-11-17 — 049 · La sonnerie aussi forte que la radio

Une sonnerie du téléphone, choisie ou de secours, est renforcée pendant
qu'elle sonne : la montée progressive finit au niveau d'une radio.

## 2026-11-16 — 048 · Les épisodes au fil du flux

Un podcast ouvert montre ses vingt épisodes les plus récents dès qu'ils
sont lus, puis se complète pendant que le flux arrive : on a la main tout
de suite. L'analyse du flux est aussi plus légère.

## 2026-11-14 — 047 · Le mode télé

Le spectre en grand devient un mode télé, fait pour être vu de loin :
logo, nom et titre en gros, l'heure, plein écran en paysage. Sur un
second écran branché, il s'y affiche et le téléphone reste libre.

## 2026-11-14 — 046 · L'égaliseur et le spectre

« Égaliseur… » : dix bandes, la courbe de réponse, les préréglages et les
siens sous un nom. Le spectre sous la ligne de lecture, en grand d'un
appui, ses formes et ses couleurs d'un appui long, comme sur le bureau.
Le son traité dans le lecteur, sans permission du micro.

## 2026-11-14 — 045 · « Vous êtes le n-ième utilisateur »

Pour le plaisir : au premier lancement, le total des téléchargements
GitHub devient son rang, dit une fois à l'accueil, gardé dans « À
propos », jamais changé par une mise à jour.

## 2026-11-14 — 044 · Échanger ses radios avec un téléphone proche

« Échanger avec un téléphone proche… » dans le menu de l'onglet Radio :
l'un choisit « Recevoir des radios », l'autre « Envoyer mes radios » et
touche son téléphone dans la liste. En Bluetooth, sans Internet ; le
receveur voit qui envoie et combien, et accepte ou refuse. L'appui long
sur un dossier l'envoie seul, avec ses sous-dossiers, ou l'exporte.

## 2026-11-14 — 043 · Ranger la radio en cours d'écoute

Un appui long sur la ligne de lecture d'une station ouvre son menu :
ranger dans un dossier, favoris, site, adresse du flux.

## 2026-11-13 — 042 · Sélectionner dans la liste de lecture

« Sélectionner » à l'appui long, puis cocher plusieurs épisodes : les
retirer d'un coup, tout sélectionner, ou vider la liste, depuis la barre.

## 2026-11-12 — 041 · Les titres aimés

Un cœur sur la ligne de lecture aime le titre que la station annonce ;
un appui dans « Précédemment » aime un titre passé. « Titres aimés… »
dans le menu : chercher, partager, copier, retirer.

## 2026-11-12 — 040 · L'OPML des podcasts

Dans l'onglet Podcasts, importer les abonnements d'une autre application
de podcasts (fichier OPML), leur image et leur auteur lus dans le flux ;
exporter les siens en OPML.

## 2026-11-12 — 039 · La licorne dans les notifications

Une licorne d'une couleur, dessinée pour la barre d'état, remplace
l'icône de lecture de Media3 dans toutes les notifications ; le logo en
couleurs en grande icône pour les alarmes et ce qui est programmé.

## 2026-11-12 — 038 · Ce qui est programmé, dans les notifications

Une notification discrète par compte à rebours lancé, le temps qui reste
défilant, « Annuler » ; une pour le prochain réveil, son jour et son
heure, « Ne pas sonner cette fois ». Un appui ouvre la liste.

## 2026-11-12 — 037 · Les réveils et les comptes à rebours

Autant de réveils et de comptes à rebours qu'on veut, deux entrées du
menu, chacun son nom, son interrupteur, ses réglages d'un appui. Le son :
une station ou une sonnerie du téléphone ; le volume progressif à
cocher. Sans nom, il sert une fois. Changer l'heure d'un réveil le remet
en marche.

## 2026-11-12 — 036 · La trace des plantages

Un plantage est écrit dans un fichier ; à l'ouverture suivante, sa trace
est montrée une fois, à copier ou envoyer.

## 2026-11-12 — 035 · Le réveil radio

« Réveil radio… » dans le menu : une heure, des jours, une station de mes
listes. Elle démarre une minute avant, en muet, le temps que la
publicité passe ; à l'heure, le son monte du silence au plein en une
minute, au volume du réveil ; la sonnerie du téléphone si elle ne joue
pas ; arrêt seul au bout d'une heure.

## 2026-11-12 — 034 · Le widget

Un widget pour l'écran d'accueil : ce qui joue ou la dernière écoute, le
titre en cours, précédent, lecture ou pause, suivant, arrêter. Application fermée,
« lecture » reprend la dernière écoute.

## 2026-11-12 — 033 · La dernière écoute

À l'ouverture, la dernière station ou le dernier épisode attend en pause
sur la ligne de lecture, un appui la relance. Un casque ou les commandes
d'Android la reprennent aussi, application fermée.

## 2026-11-12 — 032 · Le paysage

En paysage, à gauche les icônes, le titre en entier, les onglets et les panneaux de recherche,
à droite la liste sur toute la hauteur, en bas le lecteur sur toute la
largeur. Tourner le téléphone ne perd plus l'endroit où l'on est. Le
clavier ne couvre plus l'écran en paysage.

## 2026-11-12 — 031 · L'import et le serveur quittent la barre

L'icône « Importer une liste… » de la barre du haut est retirée :
l'entrée du menu « … » et le bouton de l'écran vide restent. L'icône du
serveur devient « Serveur… », en tête du menu « … ». La barre ne garde
que la loupe et les drapeaux, et le nom de l'application y tient.

## 2026-11-11 — 030 · Reprendre au retour du réseau

Une lecture tombée sur une coupure de réseau repart seule quand Android
voit le réseau revenu, à la même position pour un épisode, avec un
message ; pas après une pause ou un arrêt, ni au-delà de trente minutes.
Hors ligne, l'annuaire n'est plus consulté pour rien.

## 2026-11-11 — 029 · La vitesse des épisodes, reculer 15 s, avancer 30 s

Sur la ligne d'un épisode, « 1× » choisit la vitesse, de 0,75× à 2×, la
même pour tous les épisodes et gardée ; les stations restent à 1×.
Avancer saute désormais 30 secondes, reculer toujours 15 ; les deux
icônes portent leur nombre.

## 2026-11-11 — 028 · Le droit d'auteur

« © 2026 Lestat2Lioncourt » dans « À propos » et dans la section Licence
du README, comme la GPL le recommande.

## 2026-11-11 — 027 · À propos

« À propos », en bas du menu « … » : ce que fait l'application, sans
compte ni identifiant, aucune collecte, à qui elle parle, la licence, le
nombre de téléchargements ; « Code source » ouvre le dépôt.

## 2026-11-11 — 026 · Le nombre de téléchargements

Sous le QR code de l'invitation, « Déjà téléchargée N fois » : le total
des téléchargements des APK de toutes les releases, que GitHub compte.
Rien sans réseau. Le même total en badge dans le README.

## 2026-11-11 — 025 · Ouvrir dans les favoris, ranger en voyant où

Au lancement, l'écran s'ouvre dans « Mes favoris » ; la flèche remonte à
l'arborescence. « Ranger dans… » et « Déplacer vers… » montrent tous les
dossiers, ceux qui contiennent déjà la station en gris et sans effet.

## 2026-11-11 — 024 · La sauvegarde automatique

« Sauvegarde automatique… », dans le menu : un fichier créé une fois à
l'emplacement choisi, de préférence un espace en ligne, puis réécrit de
lui-même à chaque changement de la liste. Un rappel discret une seule
fois ; un emplacement perdu est dit une fois.

## 2026-11-11 — 023 · Invitation QRCode

Dans le menu « … », « Invitation QRCode » montre le QR code de la page de
la dernière version, pour donner l'application à quelqu'un qu'on croise ;
« Envoyer le lien » ouvre le partage d'Android.

## 2026-11-11 — 022 · Précédent et suivant

Pendant un épisode, le lecteur porte toute la liste de lecture :
précédent et suivant passent d'un épisode à l'autre, depuis l'écran, la
notification et le casque, et l'épisode atteint reprend à sa position. La
liste gardée suit l'ordre du lecteur. Deux boutons sur la ligne de
lecture, pour les stations aussi.

## 2026-11-11 — 021 · Retrouver une station

Une station qui ne démarre pas est redemandée à l'annuaire : une autre
adresse de flux fait repartir la lecture, un identifiant disparu est suivi
par le nom quand il est unique, favoris et dossiers suivent ; sinon le
pourquoi est dit. Appui long, « Retrouver dans l'annuaire… » pour choisir
soi-même parmi les homonymes. Le pendant du 232 du bureau, pour qui n'a
pas de serveur ; apparié, les gestes du contrat portent le remplacement.

## 2026-11-10 — 020 · Le serveur gardé en mémoire

L'adresse du serveur qui a répondu sert telle quelle, sans lui redemander
son identité avant chaque poussée de position ; la recherche ne reprend
qu'en cas d'échec, puis un second essai, ou quand Android signale un autre
réseau. Le PC ne voit plus une demande d'identité toutes les dix secondes.

## 2026-11-09 — 019 · La mise à jour vérifiée à chaque ouverture

Plus d'attente d'un jour : la dernière release est lue à chaque retour au
premier plan, et proposée si elle est plus récente. « Plus tard » écarte
cette version-là jusqu'au lendemain ; le menu propose toujours.

## 2026-11-09 — 018 · Une vignette par épisode

Chaque ligne d'épisode a sa vignette, l'image propre de l'épisode quand le
flux en donne une, sinon celle du podcast, les initiales si rien ne charge ;
l'épisode en cours montre la même. Comme sur le bureau le même jour.

## 2026-11-09 — 017 · La nuit appartient à la veille

Un épisode publié avant 1 h 30, heure locale, est rangé au jour d'avant :
l'intégrale d'une émission du soir, publiée après minuit, retrouve son
jour. La date gardée ne change pas. La même règle que le bureau.

## 2026-11-09 — 016 · Télécharger un épisode

Par appui long, « Télécharger » : Android télécharge, la ligne dit
« Téléchargé », et l'épisode joue sans réseau, à la main ou à la suite
dans la liste de lecture. « Supprimer le téléchargement » le reprend.

## 2026-11-09 — 015 · Exporter mes radios, importer une liste

« Exporter mes radios… » écrit le fichier d'échange, favoris, dossiers et
podcasts, là où l'on veut. « Importer une liste… » remplace « Ouvrir un
fichier… » : le fichier est versé dans ma liste, rien d'effacé, rien
doublé, et apparié, les ajouts partent au serveur comme autant de gestes.
Les fichiers ouverts par les versions d'avant sont versés une fois.

## 2026-11-09 — 014 · Précédemment

Un appui sur la ligne de lecture, pendant qu'une station joue : les titres
qu'elle a annoncés, avec leur heure, notés par le service au fil de
l'écoute ; apparié, ceux que le serveur de la maison a vus s'y ajoutent.

## 2026-11-09 — 013 · La minuterie d'extinction, le site, l'adresse du flux

Une icône dans la ligne de lecture : 15 à 90 minutes, puis la pause ; les
minutes qui restent dessous. Et dans le menu d'une station, « Ouvrir le
site de la station » et « Copier l'adresse du flux », comme sur le bureau.

## 2026-11-09 — 012 · La liste de lecture des podcasts

« Lire ensuite » par appui long sur un épisode ; la liste de lecture en
tête de mes podcasts, précédents, en cours, à suivre, gardée sur le
téléphone ; l'enchaînement tout seul à la fin de chaque épisode ; « Vider
la liste ». Le troisième palier des podcasts.

## 2026-10-29 — 011 · Le titre en cours, enfin affiché

Le titre que la station annonce dans son flux ne s'était jamais affiché :
le lecteur garde la fiche de la station par-dessus ce qui vient du flux, et
la fiche portait le nom en guise de titre. Le service pose maintenant le
titre du flux dans la fiche lui-même, sans couper le son ; barre,
notification et écran de verrouillage le montrent. Les titres longs
défilent.

## 2026-10-29 — 010 · Proposer la mise à jour

Après la première version publiée, la 0.9.3 : à l'ouverture, au plus une
fois par jour, l'application regarde la dernière release du dépôt GitHub
et, s'il y a plus récent, montre la note dans sa langue avec « Installer »
et « Plus tard ». Installer télécharge l'APK et ouvre l'installeur
d'Android, qui demande encore. « Mise à jour… » dans le menu vérifie tout
de suite.

## 2026-10-27 — 009 · Mes podcasts, et les épisodes par date

Le deuxième palier des podcasts : la liste suivie du serveur sous l'onglet
Podcasts, avec le dernier épisode de chacun ; l'étoile pour suivre ou ne
plus suivre, monter et descendre, chacun un geste du journal ; le collage
d'une adresse de flux. Et les épisodes présentés par date, chaque date
repliable, avec un bouton pour tout déplier ou tout replier et une
recherche dans les épisodes, comme sur le bureau le même jour.

## 2026-10-27 — 008 · Les podcasts : chercher et écouter

Deux onglets en tête, Radio et Podcasts, comme sur le bureau. L'onglet
Podcasts cherche dans l'annuaire d'Apple, ouvre un podcast en lisant son
flux RSS sur le téléphone, et joue ses épisodes avec barre d'avancement,
temps restant, quinze secondes en arrière et en avant, et la reprise où
l'on en était, gardée sur le téléphone et, apparié, partagée avec le PC.
Premier des quatre paliers ; « Mes podcasts », la file d'écoute et le
téléchargement suivent.

## 2026-10-27 — 007 · Ranger sur le téléphone

Les dossiers, pour les radios : par appui long, ranger une station dans un
dossier, l'en retirer, la déplacer, monter et descendre ; créer, renommer,
supprimer un dossier. Apparié, chaque action est un geste du journal ; sans
serveur, la liste locale gagne des dossiers, mêmes menus. Les fichiers
importés restent en lecture seule.

## 2026-10-27 — 006 · Renvoyer les favoris

Le journal des gestes : chaque étoile ou retrait, apparié, est appliqué
sur place, écrit sur le disque, et envoyé au serveur dès qu'il répond,
toujours avant de tirer sa copie, pour qu'un geste fait hors ligne ne soit
jamais écrasé. Les favoris locaux sont versés au serveur à l'appariement.
Les dossiers viennent ensuite.

## 2026-10-26 — 005 · Apparier et tirer

Le premier chantier de la synchronisation : l'écran Serveur apparie le
téléphone à son Unicorn-TV, par le QR code ou l'adresse et le code tapés,
et tire sa liste, qui prend la place des fichiers ; mise à jour à chaque
retour au premier plan, « Se détacher », et le retour aux fichiers quand
le serveur révoque. Les gestes du téléphone vers le serveur viennent
ensuite.

## 2026-10-26 — 004 · Les deux langues

Comme sur le bureau : deux drapeaux en haut à droite, français et anglais,
l'actif net et l'autre atténué ; appuyer change la langue de l'écran sans
couper le son, et le choix est gardé. Et le logo devant le nom, en haut à
gauche.

## 2026-10-26 — 003 · Chercher dans l'annuaire

Le palier 2 : la loupe cherche dans Radio Browser, par nom, pays et style,
directement depuis le téléphone, avec les mêmes identifiants que le fichier
d'échange ; l'étoile met une station dans « Mes favoris », un fichier à part
au format d'échange ; chaque écoute est comptée par l'annuaire.

## 2026-10-25 — 002 · Lire le fichier, jouer

Le palier 1 : l'application ouvre un fichier d'export, par « Ouvrir
avec » ou depuis les fichiers du téléphone, montre ses favoris et ses
dossiers, une ligne par station, et joue : Media3 en service d'arrière-plan,
avec notification, écran de verrouillage, boutons du casque, et le titre en
cours par les métadonnées ICY. Le `http` en clair joue, l'AAC brut et le HLS
aussi.

## 2026-10-25 — 001 · Le socle

Le dépôt, public sous GPL-3.0 comme Unicorn-TV, et une application vide qui
se construit et s'installe : la chaîne Gradle, Kotlin et le SDK Android en
ligne de commande, sans Android Studio. Le format d'échange avec Unicorn-TV
est décrit dans `format-d-echange.md`. Pourquoi ce projet existe : voir
`ROADMAP.md`.
