# Le fichier d'échange avec Unicorn-TV

Ce document fait foi pour les deux projets. Unicorn-TV l'écrit par son menu
« Emporter sur une autre machine » et le relit par « Rapporter » ;
Unicorn-Radio le lit par « Importer une liste… » et l'écrit par « Exporter
mes radios… » depuis le 2026-11-09 (015). Établi le 2026-10-25 depuis
l'export d'Unicorn-TV tel qu'il est, chantier 218 là-bas.

## L'enveloppe : le fichier de configuration d'Unicorn-TV

Ce qu'une personne a sous la main, c'est le fichier que produit
Réglages → « Emporter sur une autre machine » d'Unicorn-TV, nommé
`unicorn-config-AAAA-MM-JJ.json`. La radio y est **une section parmi
d'autres** :

```json
{
  "application": "unicorn-tv",
  "version": 2,
  "exportedAt": "2026-10-25T18:00:00.000Z",
  "local": { … },
  "server": { … },
  "bibliotheque": { … },
  "radio": { … la section décrite ci-dessous … }
}
```

Unicorn-Radio **ne lit que `radio`** et ignore tout le reste : `local` et
`server` portent les réglages et les clefs de l'installation, qui ne
regardent pas le téléphone, et `bibliotheque` les chaînes de télévision.
Depuis le même soir, Unicorn-TV sait aussi produire le fichier **réduit à
la radio**, `unicorn-radios-AAAA-MM-JJ.json` : la même enveloppe,
`application`, `version`, `exportedAt`, et la seule clef `radio`. C'est
celui qu'on donne au téléphone ou à quelqu'un : « Radios seulement » dans
ses réglages, ou « Emporter mes radios… » au clic droit dans le vide de
l'arbre de sa page radio. Unicorn-Radio lit les deux de la même façon, et
accepte encore un objet qui a `favoris` et `dossiers` à sa racine.

Quand Unicorn-Radio écrit, il écrit l'enveloppe réduite, avec
`"application": "unicorn-radio"`, `"version": 2` et `"exportedAt"`.
L'import d'Unicorn-TV accepte ce nom d'application et ne lit que `radio`.

## La section `radio`

```json
{
  "format": 1,
  "favoris": [ { …fiche, "ordre": 0 }, … ],
  "dossiers": [
    {
      "chemin": ["Musique", "Jazz"],
      "ordre": 0,
      "stations": [ { …fiche, "ordre": 0 }, … ]
    },
    …
  ],
  "podcasts": [ { "flux": "https://…/rss", "nom": "…", "auteur": "…", "image": "https://…", "ordre": 0 }, … ],
  "egaliseurs": [ { "station_uuid": "…", "frequences": [31, 62, …], "gains": [3, 2, …], "gain": 4 }, … ]
}
```

- `format` : le numéro de ce format, écrit par Unicorn-TV depuis le
  2026-10-25 au soir. **Absent dans les fichiers écrits avant : absent
  vaut 1.** Un lecteur refuse un numéro qu'il ne connaît pas, en le disant.
- `favoris` : les stations favorites, dans l'ordre.
- `dossiers` : un par dossier, **son chemin complet** du premier niveau à
  lui-même, tableau de noms. Un dossier vide a `stations: []`. L'ordre des
  dossiers frères est `ordre` ; les parents n'ont pas à précéder leurs
  enfants dans le tableau, le lecteur les trie du chemin le plus court au
  plus long.
- `podcasts` : les abonnements aux podcasts, un par ligne avec l'adresse du
  flux RSS, le nom, l'auteur, l'image et l'ordre. Unicorn-Radio le lit
  depuis le 009 et l'écrit depuis le 015.

- `egaliseurs` : **facultatif**, ajouté le 2026-12-01 sans changer
  `format` ; un lecteur qui ne le connaît pas l'ignore. Le réglage
  d'égaliseur propre à une station, un par station qui en a un :
  `station_uuid` ; `frequences`, les fréquences centrales des bandes en Hz,
  dans l'ordre ; `gains`, autant de nombres, en dB ; `gain`, le gain sur
  l'ensemble, en dB, de −12 à +12. Les fréquences vont avec les gains
  parce que tous n'ont pas les mêmes bandes : celui qui lit replace les
  gains sur les siennes, en ligne droite entre deux bandes voisines sur
  l'échelle logarithmique des fréquences, la valeur du bord au-delà, puis
  borne à ce qu'il sait faire. Unicorn-Radio écrit ses dix bandes, de 31 Hz
  à 16 kHz, de −12 à +12 dB, en entiers ; il lit aussi des décimaux et
  arrondit. N'y figurent que les stations exportées.

Une station peut figurer dans plusieurs dossiers, et dans les favoris en
plus : c'est le même `station_uuid` à chaque fois.

## La fiche d'une station

Les champs de `FICHE` dans `server/services/mesRadios.js` d'Unicorn-TV,
tous présents, à `null` quand inconnus :

| Champ | Type | Sens |
|---|---|---|
| `station_uuid` | chaîne | l'identifiant Radio Browser, **la clef** |
| `pays_code` | chaîne | deux lettres, `??` quand inconnu |
| `pays` | chaîne | le nom du pays |
| `nom` | chaîne | le nom de la station |
| `url` | chaîne | l'adresse du flux, souvent en `http` |
| `page` | chaîne | le site de la station |
| `logo` | chaîne | l'adresse de son logo |
| `etiquettes` | chaîne | les styles, séparés par des virgules |
| `langue` | chaîne | la langue |
| `codec` | chaîne | `MP3`, `AAC`, `AAC+`, … tel que l'annuaire le dit |
| `debit` | entier | en kbit/s |
| `votes` | entier | les votes dans l'annuaire |
| `hls` | 0 ou 1 | le flux est une liste HLS |

Et à côté de la fiche, `ordre`, entier, la place dans la liste.

## Ce qu'un import fait

Du côté d'Unicorn-TV, **rien n'est effacé** : une station inconnue est
ajoutée à sa copie de l'annuaire depuis sa fiche, un dossier absent est
créé, une station absente d'un dossier y est ajoutée à la suite, dans
l'ordre du fichier. Rejouer le même fichier ne fait rien de plus. Une ligne
sans `station_uuid`, ou sans `url` quand la station est inconnue, est
passée. Un réglage d'`egaliseurs` va à une station qui n'en a pas ; celle
qui a déjà le sien le garde. Unicorn-Radio fait de même, et, apparié, chaque ajout devient un
geste du journal (`favori.ajouter`, `dossier.creer`, `dossier.ajouter`,
`podcast.ajouter`) envoyé au serveur. Depuis le 2026-11-09, Unicorn-TV
écrit aussi une clef `origine` dans l'en-tête de ses sauvegardes
automatiques ; Unicorn-Radio l'ignore.

## Exemple

Noms et adresses inventés. La section seule ; dans le fichier de
configuration, le même objet est sous la clef `radio`.

```json
{
  "format": 1,
  "favoris": [
    {
      "station_uuid": "0f1e2d3c-0000-4000-8000-000000000001",
      "pays_code": "FR", "pays": "France",
      "nom": "Radio Exemple", "url": "http://exemple.invalid/flux.mp3",
      "page": "https://exemple.invalid/", "logo": null,
      "etiquettes": "jazz, soul", "langue": "french",
      "codec": "MP3", "debit": 128, "votes": 12, "hls": 0,
      "ordre": 0
    }
  ],
  "dossiers": [
    { "chemin": ["Musique"], "ordre": 0, "stations": [] },
    {
      "chemin": ["Musique", "Jazz"], "ordre": 0,
      "stations": [
        {
          "station_uuid": "0f1e2d3c-0000-4000-8000-000000000001",
          "pays_code": "FR", "pays": "France",
          "nom": "Radio Exemple", "url": "http://exemple.invalid/flux.mp3",
          "page": "https://exemple.invalid/", "logo": null,
          "etiquettes": "jazz, soul", "langue": "french",
          "codec": "MP3", "debit": 128, "votes": 12, "hls": 0,
          "ordre": 0
        }
      ]
    }
  ],
  "podcasts": []
}
```

## La synchronisation avec un serveur

Décidé le 2026-10-26. Le fichier reste le moyen d'échange pour qui n'a pas
de serveur, ou pour donner une liste à quelqu'un. Pour la personne qui a
son Unicorn-TV, l'application peut s'**apparier** à lui : le serveur est
alors **le seul maître** de la liste de cet utilisateur, favoris, dossiers
et podcasts ; l'application en garde une copie, la modifie hors ligne en
notant ses **gestes**, et se remet d'accord avec le serveur dès qu'elle le
voit. Aucun fichier hébergé ailleurs, aucun compte tiers.

Chaque personne a son serveur, et deux serveurs peuvent cohabiter sur le
même wifi : l'application ne cherche donc jamais « le » serveur du réseau,
elle est appariée à un serveur précis, reconnu par son identité.

### L'identité du serveur

`GET /api/radio/serveur`, sans authentification, répond :

```json
{
  "application": "unicorn-tv",
  "serveur": "6c1f…",
  "nom": "Salon",
  "format": 1
}
```

- `serveur` : un identifiant créé à l'installation, stable, jamais
  réutilisé. C'est lui que l'application compare, pas l'adresse.
- `nom` : le nom que l'installation se donne, pour l'affichage.
- `format` : le format de section que ce serveur parle.

### L'appariement

Dans Unicorn-TV, le clic droit dans le vide de l'arbre de la page radio,
entrée « Apparier un téléphone… », montre un **QR code d'appariement** et,
à côté, ce qu'il porte en clair pour une saisie à la main. L'appariement
est par utilisateur, pas par dossier, d'où sa place. Le QR code contient
ce JSON :

```json
{
  "application": "unicorn-tv",
  "appariement": 1,
  "serveur": "6c1f…",
  "nom": "Salon",
  "adresses": ["http://192.168.1.20:3000", "http://10.5.0.2:3000"],
  "code": "7KD4PM"
}
```

- `adresses` : toutes les adresses locales du serveur, câble et wifi, comme
  la page téléphone les liste déjà. L'application essaie dans l'ordre et
  garde la première qui répond à `GET /api/radio/serveur` avec le bon
  `serveur`.
- `code` : un code d'appariement court, six caractères pris dans
  `ABCDEFGHJKMNPQRSTUVWXYZ23456789`, sans 0, O, 1, I ni L qui se
  confondent, valable dix minutes, à usage unique. C'est lui qu'on tape si
  la caméra manque, avec l'une des adresses ; le serveur l'accepte en
  minuscules, avec des espaces ou des tirets.

L'application échange ensuite le code contre un jeton :

```
POST /api/radio/appariement
{ "code": "7KD4PM", "appareil": { "id": "a3b2…", "nom": "Téléphone de Lou" } }
```

Réponse :

```json
{ "jeton": "…", "serveur": "6c1f…", "nom": "Salon", "utilisateur": "lou" }
```

- `appareil.id` : un identifiant que l'application crée une fois pour
  toutes et garde ; `appareil.nom`, ce qu'elle affiche. Le même `id`
  réapparié reçoit un jeton neuf, et l'ancien ne vaut plus.
- `jeton` : secret, long, propre à ce couple appareil–utilisateur. Le
  serveur ne le garde que haché, et le montre une seule fois. Il n'expire
  pas ; il se révoque.

Un code inconnu ou périmé répond `404`. Dix codes faux depuis une même
adresse : `429` pendant dix minutes.

L'application retient `serveur`, `adresses`, `jeton`, `utilisateur`.
Toutes les routes qui suivent portent `Authorization: Bearer <jeton>` ; le
jeton n'ouvre que les routes `/api/radio/*`. Une réponse `401` veut dire
que le jeton est inconnu ou révoqué : l'application repasse en mode
fichiers et le dit.

`DELETE /api/radio/appariement`, avec le jeton, le révoque depuis le
téléphone. Dans Unicorn-TV, les réglages listent les appareils appariés,
par nom et date, avec un bouton pour révoquer.

**Au moment de l'appariement**, l'application verse sa liste « Mes
favoris » locale au serveur, comme autant de gestes `favori.ajouter`, puis
tire la copie du serveur, qui remplace les fichiers importés. Tant qu'elle
n'est pas appariée, elle reste en mode fichiers, avec ses favoris locaux.

### Tirer : la copie du serveur

`GET /api/radio/export`, avec le jeton, rend **la section seule** telle
que décrite plus haut, `format` à 1. C'est la même route que le fichier
« Radios seulement », qui accepte désormais le jeton en plus de la session
du navigateur.

L'application remplace sa copie par ce qu'elle reçoit. Elle tire au
démarrage, après chaque rejeu de gestes, et quand on lui demande.

### Renvoyer : le journal des gestes

Tout ce que l'utilisateur fait sur le téléphone est un **geste**, écrit sur
le disque à l'instant même, dans l'ordre. En ligne, le journal part tout
de suite ; hors ligne, il attend. Jamais l'application ne renvoie sa liste
entière : elle écraserait ce que la télé a fait entre-temps.

```
POST /api/radio/gestes
{
  "appareil": "a3b2…",
  "gestes": [
    { "id": "f0a1…", "quand": "2026-10-26T09:12:03.120Z", "type": "favori.ajouter", "station": { …fiche… } },
    { "id": "f0a2…", "quand": "2026-10-26T09:12:40.004Z", "type": "dossier.ajouter", "chemin": ["Musique", "Jazz"], "station": { …fiche… } },
    { "id": "f0a3…", "quand": "2026-10-26T09:13:01.900Z", "type": "dossier.retirer", "chemin": ["Musique"], "station_uuid": "0f1e…0001" }
  ]
}
```

Chaque geste porte :

- `id` : un identifiant unique, créé par l'application. Le serveur garde
  ceux qu'il a vus, par appareil : **un geste déjà vu est accepté et
  ignoré**. Rejouer deux fois le même journal après une coupure ne change
  rien.
- `quand` : l'horodatage du geste, ISO 8601 en UTC. Le serveur l'enregistre
  avec le geste ; il n'en fait pas d'autre usage aujourd'hui.
- `type`, et les champs du type :

| Type | Champs | Effet |
|---|---|---|
| `favori.ajouter` | `station` (fiche) | ajoute à la fin des favoris ; déjà là, rien |
| `favori.retirer` | `station_uuid` | retire des favoris ; absent, rien |
| `favoris.ordonner` | `station_uuids` | met dans cet ordre celles qui y sont ; les autres suivent |
| `dossier.creer` | `chemin` | crée le dossier et ses parents manquants ; existe, rien |
| `dossier.renommer` | `chemin`, `nom` | renomme le dernier élément du chemin ; absent, refusé |
| `dossier.supprimer` | `chemin` | supprime le dossier et ce qu'il contient ; absent, rien |
| `dossier.ajouter` | `chemin`, `station` (fiche) | ajoute à la fin du dossier, créé au besoin ; déjà là, rien |
| `dossier.retirer` | `chemin`, `station_uuid` | retire du dossier ; absent, rien |
| `dossier.deplacer` | `chemin`, `station_uuid`, `vers` (chemin) | retire d'un dossier, ajoute à la fin de l'autre |
| `dossier.ordonner` | `chemin`, `station_uuids` | comme `favoris.ordonner`, dans ce dossier |
| `dossiers.ordonner` | `chemin` (du parent ; vide ou absent, la racine), `noms` (les noms des dossiers, dans l'ordre) | met dans cet ordre les dossiers qui sont là sous ce parent ; les autres suivent dans leur ordre d'avant ; parent inconnu, refusé |
| `podcast.ajouter` | `podcast` (`flux`, `nom`, `auteur`, `image`) | ajoute à la fin des podcasts ; déjà là, rien, sa place est gardée |
| `podcast.retirer` | `flux` | retire ; absent, rien |
| `podcasts.ordonner` | `flux` (liste d'adresses) | met dans cet ordre ceux qui y sont ; les autres suivent |

Une `station` est une fiche complète, comme dans le fichier : le serveur
l'ajoute à sa copie de l'annuaire s'il ne la connaît pas. Un geste refusé
l'est seul, les autres passent. Au plus 2000 gestes par appel. Le champ
`appareil` du corps n'est pas lu, c'est le jeton qui dit qui parle ;
l'application l'écrit quand même.

`dossiers.ordonner`, ajouté le 2026-10-27, est le seul geste sur les
dossiers frères ; à la racine, `"chemin": []`. Exemple :

```json
{ "id": "…", "quand": "…", "type": "dossiers.ordonner", "chemin": ["Musique"], "noms": ["Jazz", "Rock"] }
```

Les podcasts suivis entrent dans la synchronisation depuis le 2026-10-27 :
une liste plate, sans dossiers, l'adresse du flux pour clef, les mêmes
champs que la section `podcasts` du fichier. Exemple :

```json
{ "id": "…", "quand": "…", "type": "podcast.ajouter",
  "podcast": { "flux": "https://…/rss", "nom": "…", "auteur": "…", "image": "https://…" } }
```

Les raisons de refus, telles que le serveur les écrit : « identifiant
absent » (un geste sans `id`, chaîne non vide), « type inconnu »,
« dossier inconnu », « chemin vide », « nom vide », « liste absente »,
« station sans identifiant », « station inconnue », « station sans
identifiant ou sans adresse », « podcast sans adresse » (pas de `flux`, ou
une adresse qui n'est pas en http ou https).

Réponse :

```json
{ "acceptes": 2, "deja_vus": 1, "refuses": [ { "id": "f0a2…", "raison": "dossier inconnu" } ] }
```

Après la réponse, l'application efface du journal les gestes acceptés,
déjà vus ou refusés, puis tire la copie du serveur.

**Les conflits.** Le serveur applique les gestes dans l'ordre où ils
arrivent, sans les replacer dans sa propre histoire : un journal rejoué
après coup s'applique **par-dessus** ce que la télé a fait entre-temps.
Deux gestes sur des éléments différents ne se gênent pas ; sur le même
élément, le dernier appliqué gagne, donc celui du téléphone. C'est le prix
d'une règle simple, et le cadre convenu, une seule personne qui modifie,
le rend rare.

**Le rejeu.** À l'ouverture de l'application d'abord, dès qu'un serveur
répond avec la bonne identité : c'est la garantie. Une tâche de fond, qui
rejouerait au retour du réseau même application fermée, est un confort à
décider plus tard.

### Ce que ça demande à Unicorn-TV

L'identité du serveur et son nom, la route `GET /api/radio/serveur`, le
QR code d'appariement et le code court, les routes d'appariement et de
révocation, le jeton accepté par `GET /api/radio/export`, la route
`POST /api/radio/gestes` avec la mémoire des gestes vus, et la liste des
appareils dans les réglages. Construit là-bas le 2026-10-26, chantier 222.

## Côté Unicorn-TV

`"format": 1` est écrit dans la section depuis le 2026-10-25 au soir
(`server/routes/radio.js`, route `GET /api/radio/export`), et le fichier
réduit « Radios seulement » existe depuis le 2026-10-26 (221 là-bas). Le
côté serveur de la synchronisation est construit le même jour (222
là-bas) ; l'identité est dans `data/serveur.json`, créée au premier
démarrage. Les gestes des podcasts sont construits là-bas le 2026-10-27.
Côté Unicorn-Radio, l'appariement et le tirage sont le chantier 005, les
gestes des favoris le 006 ; les dossiers et les podcasts suivent.

`egaliseurs` est écrit et lu par Unicorn-Radio depuis le 2026-12-01
(061). Un lecteur qui ne le connaît pas l'ignore. Il n'a pas de geste ni
de place dans la copie du serveur : apparié, le téléphone garde ses
réglages pour lui.
