# Prompt de publication

*À donner à Claude, ou à relire soi-même, pour publier une version
d'Unicorn-Radio. Repris de celui d'Unicorn-TV le 2026-10-25, avec ce qui
change pour une application : l'APK est la pièce jointe de la release, et la
clef de signature vit hors du dépôt. À compléter à la première publication.*

---

## Prompt

On publie une version. Tout ce qui suit, dans l'ordre, et rien ne part avant
que la note ait été montrée et acceptée.

### 0. La note : la montrer et attendre

- Un brouillon tiré des commits depuis la dernière étiquette
  (`git log vPRÉCÉDENTE..HEAD --format=%s`), proposé spontanément.
- Écrit pour **qui utilise l'application**. Forme du fichier
  `docs/notes-de-version/X.Y.Z.txt` :

  ```
  [FR] Titre en une ligne

  Une ligne par apport visible, courte
  …

  [EN] Title in one line

  One line per visible change, short
  …
  ```

- **Aucun nom du catalogue d'un fournisseur d'Unicorn-TV**, jamais ; le
  dépôt est public.
- **La montrer, puis attendre un accord sur ce texte.**

### 1. Les deux numéros de version

Dans `app/build.gradle.kts` : `versionName = "X.Y.Z"` et `versionCode`,
entier qui **monte de un à chaque APK**, essai ou release ; Android refuse
d'installer par-dessus un `versionCode` égal ou plus petit.

**La règle des numéros**, revue le 2026-12-11 : le numéro de la release
suit son contenu.

- Un correctif monte le troisième chiffre (1.13.1 → 1.13.2).
- Une fonction nouvelle ou un changement de l'expérience monte le second
  (1.13.2 → 1.14.0).
- En cas de doute, on en parle avant.

Les APK d'essai prennent le numéro de la version en production suivi d'un
quatrième chiffre (1.13.1.1, 1.13.1.2…) : toujours plus petits que la
release qui suivra, parce que la mise à jour de l'application compare les
`versionName`. Le téléphone qui a l'essai voit donc la release comme plus
récente, et la mise à jour lui est proposée.

Jusqu'à la 1.13.1, la règle du 2026-11-11 : essais en `.0` (1.2.0, 1.2.0.1…),
release en `.1`, la suivante au numéro mineur au-dessus, quel qu'en soit
le contenu.

### 2. Le commit de version

Un commit « Version X.Y.Z » qui porte la note et `app/build.gradle.kts`.
Rien d'autre dedans.

### 3. L'APK signé

La clef dans `%USERPROFILE%\.unicorn-radio\signature.jks`, décrite par
`%USERPROFILE%\.unicorn-radio\signature.properties` (`storeFile`,
`storePassword`, `keyAlias`, `keyPassword`), que `app/build.gradle.kts` lit
si le fichier existe. **Ni l'un ni l'autre dans le dépôt.** Perdre la clef,
c'est ne plus pouvoir mettre à jour par-dessus : la sauvegarder.

```
JAVA_HOME="C:\\Program Files\\Java\\jdk-17" ./gradlew assembleRelease
```

→ `app/build/outputs/apk/release/app-release.apk`, copié en
`pkg/unicorn-radio-X.Y.Z.apk`, et aussi en `pkg/unicorn-radio.apk`, le nom
fixe (voir l'étape 6).

### 4. L'étiquette annotée

```
git tag -a vX.Y.Z -F docs/notes-de-version/X.Y.Z.txt
```

### 5. Pousser, en deux commandes

```
git push origin main
git push origin vX.Y.Z
```

### 6. La release GitHub, **avec** l'APK

```
gh release create vX.Y.Z pkg/unicorn-radio-X.Y.Z.apk pkg/unicorn-radio.apk --title "Unicorn-Radio X.Y.Z" --notes-file docs/notes-de-version/X.Y.Z.txt --verify-tag
```

C'est par là que les gens l'installent : la pièce jointe est voulue ici, à
l'inverse d'Unicorn-TV.

**Deux pièces, le même APK.** La numérotée, pour savoir ce qu'on
installe ; `unicorn-radio.apk`, au nom fixe, pour une adresse qui mène
toujours à la dernière release, à taper dans Downloader sur une TV ou à
mettre dans un QR code :

`https://github.com/Lestat2Lioncourt/unicorn-radio/releases/latest/download/unicorn-radio.apk`

Depuis la 1.11.1. La mise à jour de l'application prend le premier `.apk`
de la release, et le compte des téléchargements les additionne : deux
pièces identiques ne changent ni l'un ni l'autre.

### 7. Éprouver

Installer l'APK de la release par-dessus la version précédente sur un
téléphone : la mise à jour doit passer sans désinstaller, favoris et
dossiers en place.

### Ce qui va avec

- `docs/CHANGELOG.md` et le `correctifs/` du chantier, à jour avant le
  commit de version.
- `Dernière publication` ci-dessous, mis à jour.

---

Dernière publication : 1.18.0, code 158, le 2026-12-30 (essais 1.17.0.1 à
1.17.0.6, codes 152 à 157). Avant elle, la 1.17.0, code 151, le 2026-12-29 (essais 1.16.0.1 à
1.16.0.5, codes 146 à 150). Avant elle, la 1.16.0, code 145, le 2026-12-27 (essais 1.15.2.1 à
1.15.2.6, codes 139 à 144). Avant elle, la 1.15.2, code 138, le 2026-12-25 (essais 1.15.1.1 à
1.15.1.3, codes 135 à 137). Avant elle, la 1.15.1, code 134, le 2026-12-24 (essais 1.15.0.1 à
1.15.0.9, codes 125 à 133). Avant elle, la 1.15.0, code 124, le 2026-12-23 (essais 1.14.0.1 à
1.14.0.3, codes 121 à 123). Avant elle, la 1.14.0, code 120, le 2026-12-16 (essais 1.13.2.1 et
1.13.2.2, codes 118 et 119). Avant elle, la 1.13.2, code 117, le 2026-12-11 (essais 1.13.9.1,
1.13.1.2 et 1.13.1.3, codes 114 à 116). Avant elle, la 1.13.1, code 113, le 2026-12-10 (essais 1.13.0 et
1.13.0.1, codes 111 et 112). Avant elle, la 1.12.1, code 110, le 2026-12-09 (essais 1.12.0 à
1.12.0.4, codes 105 à 109). Avant elle, la 1.11.1, code 104, le 2026-12-03 (essais 1.11.0 à
1.11.0.6, codes 97 à 103). Avant elle, la 1.10.1, code 96, le 2026-12-01 (essais 1.10.0 et
1.10.0.1, codes 94 et 95). Avant elle, la 1.9.1, code 93, le 2026-11-27 (essais 1.9.0 à
1.9.0.4, codes 88 à 92). Avant elle, la 1.8.1, code 87, le 2026-11-22 (essai 1.8.0,
code 86). Avant elle, la 1.7.1, code 85, le 2026-11-21 (essais 1.7.0 à
1.7.0.8, codes 76 à 84). Avant elle, la 1.6.1, code 75, le 2026-11-18 (essais 1.6.0 à
1.6.0.2, codes 72 à 74). Avant elle, la 1.5.1, code 71, le 2026-11-16
(essais 1.5.0 et 1.5.0.1, codes 69 et 70). Avant elle, la 1.4.1, code 68, le 2026-11-14
(essais 1.4.0 à 1.4.0.10, codes 57 à 67). Avant elle, la 1.3.1, code 56, le 2026-11-12
(essais 1.3.0 à 1.3.0.22, codes 33 à 55). Avant elle, la 1.2.1, code 32, le 2026-11-11,
la première sous la règle des numéros (essais 1.2.0 à 1.2.0.5, codes 26
à 31). Avant elle, la 1.1.5, code 25, le même jour, après la 1.1.4,
code 24. Avant elles, la 1.1.3,
code 23, le 2026-11-10, et la 1.1.2,
code 22, le 2026-11-09, après la 1.1.1, code 21, le même soir (la 1.0.1,
code 19, et la 1.1.0, code 20, n'ont été que des APK de débogage). Avant elles, la 1.0.0, code 18, le 2026-10-29,
et la première, 0.9.3, code 15, le même jour. La clef `unicorn-radio` créée ce jour-là, empreinte SHA-256
commençant par `E7:EE:76:0B`.
