# 083 — Les autorisations

Après une installation, l'application demandait les notifications au
lancement, vérifiait les alarmes exactes et le plein écran, chacun par sa
fenêtre, et ne parlait du démarrage automatique qu'après un redémarrage
manqué (`avertirDuDemarrage`). Le reste n'était vérifié nulle part.

## Ce qui est fait

Une seule liste, « Autorisations », dans `MainActivity.montrerLesAutorisations` :

- ouverte d'elle-même après la première alarme programmée depuis
  l'installation (réveil ou compte à rebours, préférence
  `autorisations_proposees`, que les mises à jour gardent) ;
- puis par Configuration › Autorisations… ;
- une ligne par autorisation, son état quand Android le laisse lire
  (✓ accordée, ⚠ manquante), « à vérifier » sinon ; un appui ouvre le bon
  réglage, et la liste revient au retour, ses états relus.

| Ligne | État | Réglage ouvert |
|---|---|---|
| Notifications | lu | les notifications de l'application |
| Notification de l'alarme qui sonne | lu (canal `sonnerie` pas coupé) | le réglage du canal |
| Alarmes à l'heure exacte | lu, Android 12 et après | le réglage des alarmes exactes |
| Plein écran au réveil | lu, Android 14 et après | le réglage du plein écran |
| Batterie sans restriction (conseillé) | lu | la page de l'application |
| Démarrage automatique | Xiaomi seulement, à vérifier | la page Xiaomi du démarrage automatique |
| Pop-up en arrière-plan, écran de verrouillage | Xiaomi seulement, à vérifier | les autres autorisations Xiaomi |

La fenêtre du plein écran qui s'ouvrait seule à la première liste des
alarmes (`demanderLePleinEcran`) est retirée : la liste la remplace. Les
avertissements restent : le plein écran manquant à chaque ouverture, le
redémarrage manqué, la ligne ⚠ en tête des listes d'alarmes. La demande
des notifications au lancement aussi.

## Vérifications

Installer `pkg/unicorn-radio-1.17.0.1-debug.apk`. Pour revoir l'ouverture
d'elle-même, effacer les données de l'application ou la réinstaller après
désinstallation.

1. Configuration › Autorisations… : la liste, une ligne par autorisation,
   les deux lignes Xiaomi sur un Xiaomi.
2. Couper les notifications de l'application dans Android, revenir : la
   ligne passe à ⚠ ; un appui ouvre le réglage, le retour rouvre la liste.
3. Chaque ligne ouvre le bon réglage, et la liste revient.
4. Après une installation neuve : programmer un premier réveil, la liste
   s'ouvre ; « Fermer » ramène à la liste des réveils. Le second réveil ne
   la rouvre pas.
5. En anglais, les textes en anglais.
