package org.unicornradio.app

import android.Manifest
import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.util.TypedValue
import android.view.ViewGroup
import android.widget.LinearLayout
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.AdapterView
import android.widget.Button
import android.widget.ArrayAdapter
import android.text.InputType
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.TooltipCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.os.LocaleListCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.color.MaterialColors
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.unicornradio.app.annuaire.Annuaire
import org.unicornradio.app.annuaire.Doublons
import org.unicornradio.app.annuaire.Retrouver
import org.unicornradio.app.fichier.EcritureFichier
import org.unicornradio.app.fichier.Fichiers
import org.unicornradio.app.fichier.LectureFichier
import org.unicornradio.app.lecture.Extinction
import org.unicornradio.app.lecture.Precedents
import org.unicornradio.app.lecture.Musique
import org.unicornradio.app.lecture.TitresAimes
import org.unicornradio.app.lecture.ServiceLecture
import org.unicornradio.app.lecture.versElement
import org.unicornradio.app.miseajour.Installation
import org.unicornradio.app.miseajour.MiseAJour
import org.unicornradio.app.modele.Noeud
import org.unicornradio.app.modele.Station
import org.unicornradio.app.podcasts.AnnuairePodcasts
import org.unicornradio.app.podcasts.Ecoute
import org.unicornradio.app.podcasts.Ecoutes
import org.unicornradio.app.podcasts.Episode
import org.unicornradio.app.podcasts.FileDEcoute
import org.unicornradio.app.podcasts.Flux
import org.unicornradio.app.podcasts.Podcast
import org.unicornradio.app.podcasts.Telechargements
import org.unicornradio.app.podcasts.episode
import org.unicornradio.app.podcasts.estUnEpisode
import org.unicornradio.app.podcasts.formaterDuree
import org.unicornradio.app.podcasts.versElement
import org.unicornradio.app.serveur.ClientServeur
import org.unicornradio.app.serveur.Journal
import org.unicornradio.app.serveur.MesRadios
import org.unicornradio.app.serveur.Reseau
import org.unicornradio.app.serveur.Serveur
import org.unicornradio.app.serveur.Synchro
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * L'écran unique : la liste du noeud courant (favoris, dossiers, stations)
 * sous une barre qui dit où l'on est, ou, par la loupe, la recherche dans
 * l'annuaire à la place de la liste ; et en bas la ligne de lecture, qui
 * reste dans les deux cas. Le lecteur lui-même est dans `ServiceLecture` ;
 * ici, un `MediaController` lui parle.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var fichiers: Fichiers
    private lateinit var serveur: Serveur
    /** La copie du serveur, et la liste locale de qui n'a pas de serveur. */
    private lateinit var mesRadios: MesRadios
    private lateinit var locale: MesRadios
    private lateinit var journal: Journal
    private lateinit var synchro: Synchro

    /** La liste qu'on modifie : la copie du serveur, apparié, sinon la liste locale. */
    private val maListe: MesRadios
        get() = if (serveur.apparie) mesRadios else locale
    private lateinit var barre: MaterialToolbar
    private lateinit var liste: RecyclerView
    private lateinit var vide: View
    private lateinit var videTexte: TextView
    private lateinit var videBouton: View
    private lateinit var lecture: View
    private lateinit var lectureLogo: ImageView
    private lateinit var lectureInitiales: TextView
    private lateinit var lectureNom: TextView
    private lateinit var lectureEtat: TextView
    private lateinit var lectureBouton: ImageButton
    private lateinit var lecturePrecedent: ImageButton
    private lateinit var lectureSuivant: ImageButton
    private lateinit var lectureDirect: ImageButton
    private lateinit var lectureMinuterie: View
    private lateinit var lectureAime: ImageButton
    private lateinit var lectureSon: ImageButton
    private lateinit var lectureMinuterieIcone: ImageView
    private lateinit var lectureMinuterieEtat: TextView
    private lateinit var recherche: View
    private lateinit var rechercheNom: EditText
    private lateinit var recherchePays: Spinner
    private lateinit var rechercheStyle: Spinner
    private lateinit var rechercheLangue: Spinner
    private lateinit var rechercheMicro: ImageButton
    private lateinit var rechercheEtat: TextView
    private lateinit var rechercheRanger: Button
    private lateinit var onglets: MaterialButtonToggleGroup
    private lateinit var podcastsPanneau: View
    private lateinit var podcastsNom: EditText
    private lateinit var podcastsEtat: TextView
    private lateinit var lectureAvancement: View
    private lateinit var lectureSpectre: VueSpectre
    private lateinit var lectureBarre: SeekBar
    private lateinit var lectureReste: TextView
    private lateinit var lectureVitesse: TextView
    private lateinit var ecoutes: Ecoutes
    private lateinit var fileDEcoute: FileDEcoute
    private lateinit var telechargements: Telechargements
    private lateinit var adaptateur: ListeAdaptateur

    /** Le chemin parcouru, la racine en premier. Vide tant que la liste est vide. */
    private val pile = ArrayDeque<Noeud>()

    // La recherche : son mode, ses listes, ses résultats, et une génération pour ignorer une réponse dépassée.
    private var modeRecherche = false
    private var pays: List<Annuaire.Pays>? = null
    private var etiquettes: List<Annuaire.Etiquette>? = null
    private var langues: List<Annuaire.Langue> = emptyList()
    private var filtresPrets = false
    private var resultats: List<Station> = emptyList()
    private var generation = 0
    private val minuterie = Handler(Looper.getMainLooper())
    private val lancer = Runnable { chercher() }

    // L'onglet Podcasts : la recherche dans l'annuaire, le podcast ouvert et ses épisodes, où l'on en est de chacun, la liste de lecture.
    private enum class Onglet { RADIO, PODCASTS }
    private var onglet = Onglet.RADIO
    private var podcastsResultats: List<Podcast> = emptyList()
    private var podcastOuvert: Podcast? = null
    private var episodes: List<Episode> = emptyList()
    private var ecoutesDuPodcast: Map<String, Ecoute> = emptyMap()
    private var generationPodcasts = 0
    /** Chaque ouverture d'un podcast a son numéro ; et tant que le flux arrive, `episodesEnCours`. */
    private var generationEpisodes = 0
    private var episodesEnCours = false
    private val lancerPodcasts = Runnable { chercherDesPodcasts() }
    private var barreTenue = false
    /** La liste de lecture ouverte, sous l'onglet Podcasts, à la place de mes podcasts. */
    private var fileOuverte = false
    /** La liste de lecture en mode sélection : les clefs des épisodes cochés ; `null` hors de ce mode. */
    private var selection: MutableSet<String>? = null
    /** Les clefs des épisodes à suivre et l'état des téléchargements, relus avant chaque affichage, pour les lignes. */
    private var aSuivreClefs: Set<String> = emptySet()
    private var sortsDeTelechargement: Map<String, Telechargements.Sort> = emptyMap()
    /**
     * Les plis des jours du podcast ouvert, rien n'est gardé d'un podcast à
     * l'autre. Hors recherche : tout replié à l'ouverture, « tout déplier »
     * retient le choix le temps du podcast, et `exceptions` liste les jours
     * pliés ou dépliés à la main contre ce choix. Pendant une recherche, les
     * jours trouvés sont dépliés, et `plisDeRecherche` ceux repliés là, le
     * temps de la recherche seulement.
     */
    private var toutDeplie = false

    /** Au lancement, l'écran s'ouvre dans « Mes favoris » quand il existe ; une fois, au premier chargement. */
    private var ouvrirLesFavoris = false
    private val exceptions = HashSet<String>()
    private val plisDeRecherche = HashSet<String>()
    private var enRecherche = false
    private lateinit var episodesPanneau: View
    private lateinit var episodesDeplier: ImageButton
    private lateinit var episodesFiltre: EditText
    private lateinit var episodesEtat: TextView
    /** Pour « Mes podcasts » : le dernier épisode par flux, `null` quand le flux ne répond pas ; lu en arrière-plan. */
    private val derniersEpisodes = HashMap<String, String?>()
    private val derniersEnCours = HashSet<String>()
    private val avancement = object : Runnable {
        override fun run() {
            rafraichirAvancement()
            minuterie.postDelayed(this, 1_000)
        }
    }
    /** Les minutes qui restent à la minuterie d'extinction, relues toutes les trente secondes tant qu'elle court. */
    private val ticMinuterie = object : Runnable {
        override fun run() {
            rafraichirLaMinuterie()
            if (Extinction.active) minuterie.postDelayed(this, 30_000)
        }
    }

    // La mise à jour proposée : une vérification à la fois, le téléchargement s'il est lancé.
    private val miseAJour by lazy { MiseAJour(this) }
    private var installation: Installation? = null
    private var verificationEnCours = false
    private var propositionOuverte = false

    // Le serveur apparié : un tirage à la fois, et la barre dit s'il ne répond pas, après deux tirages manqués de suite.
    private var tirageEnCours = false
    private var tirageARefaire = false
    private var tiragesManques = 0
    private val serveurInjoignable: Boolean
        get() = tiragesManques >= 2

    private var controleurFutur: ListenableFuture<MediaController>? = null
    private var controleur: MediaController? = null
    private var recepteurTelechargements: BroadcastReceiver? = null

    private val retour = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() {
            when {
                modeRecherche -> quitterLaRecherche()
                selection != null -> { selection = null; afficher() }
                onglet == Onglet.PODCASTS && podcastOuvert != null -> fermerLePodcast()
                onglet == Onglet.PODCASTS && fileOuverte -> fermerLaFile()
                onglet == Onglet.PODCASTS -> onglets.check(R.id.ongletRadio)
                else -> { pile.removeLast(); afficher() }
            }
        }
    }

    /** Ce que la reconnaissance vocale d'Android a compris : le premier choix devient le nom cherché. */
    private val direLeNom = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        val dit = r.data?.getStringArrayListExtra(android.speech.RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.trim()
        if (r.resultCode != RESULT_OK || dit.isNullOrEmpty()) return@registerForActivityResult
        rechercheNom.setText(dit)
        rechercheNom.setSelection(dit.length)
        programmerLaRecherche(0)
    }

    private val choisirUnFichier = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) importer(uri)
    }

    private val creerLExport = registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) ecrireLExport(uri)
    }
    private val creerLOpml = registerForActivityResult(ActivityResultContracts.CreateDocument("text/x-opml")) { uri ->
        if (uri != null) ecrireLOpml(uri)
    }
    private val sauvegarde by lazy { org.unicornradio.app.fichier.Sauvegarde(this) }
    private val creerLaSauvegarde = registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            sauvegarde.regler(uri)
            sauvegarder(aLaMain = true)
        }
    }

    private val demanderNotification = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    /** Échanger ses radios avec un téléphone proche, en Bluetooth : reçues et acceptées, elles sont versées comme un import. */
    private val proximite = org.unicornradio.app.proximite.Proximite(this, section = { sectionDe(it) }) { racine ->
        lifecycleScope.launch {
            val (stations, _) = withContext(Dispatchers.IO) { maListe.verser(racine, journal.takeIf { serveur.apparie }) }
            Toast.makeText(this@MainActivity, resources.getQuantityString(R.plurals.proche_ajoutees, stations, stations), Toast.LENGTH_LONG).show()
            if (modeRecherche) quitterLaRecherche(sansAfficher = true)
            charger()
            if (serveur.apparie) tirer()
        }
    }

    /** Au retour de l'écran Serveur, quoi qu'il s'y soit passé : relire, et `onStart` tire. */
    private val ouvrirServeur = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        tiragesManques = 0
        pile.clear()
        charger()
    }

    private val surLecteur = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            rafraichirLecture()
            // Un épisode qui démarre : la liste de lecture a bougé, et son compte en tête de mes podcasts.
            if (events.contains(Player.EVENT_MEDIA_ITEM_TRANSITION) && onglet == Onglet.PODCASTS && podcastOuvert == null && !modeRecherche) afficher()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ouvrirLesFavoris = savedInstanceState == null
        setContentView(R.layout.activity_main)
        // Les dates des logos de fête, calculées une fois, en arrière-plan : la page des logos s'ouvrira sans attendre.
        lifecycleScope.launch(Dispatchers.Default) { org.unicornradio.app.lecture.Fetes.preparer() }
        window.decorView.post { montrerLePlantage(); ouvrirLesAlarmes(intent) }
        fichiers = Fichiers(this)
        serveur = Serveur(this)
        mesRadios = MesRadios(this, MesRadios.COPIE)
        locale = MesRadios(this, MesRadios.LOCALE)
        journal = Journal(this)
        synchro = Synchro(serveur, mesRadios, journal)
        Reseau.surveiller(this)

        barre = findViewById(R.id.barre)
        liste = findViewById(R.id.liste)
        vide = findViewById(R.id.vide)
        videTexte = findViewById(R.id.videTexte)
        videBouton = findViewById(R.id.videBouton)
        lecture = findViewById(R.id.lecture)
        lectureLogo = findViewById(R.id.lectureLogo)
        lectureInitiales = findViewById(R.id.lectureInitiales)
        lectureNom = findViewById(R.id.lectureNom)
        lectureEtat = findViewById(R.id.lectureEtat)
        // Le défilement d'un titre trop long ne part que sur une vue « sélectionnée ».
        lectureEtat.isSelected = true
        lectureBouton = findViewById(R.id.lectureBouton)
        lecturePrecedent = findViewById(R.id.lecturePrecedent)
        lectureSuivant = findViewById(R.id.lectureSuivant)
        lectureDirect = findViewById(R.id.lectureDirect)
        lectureMinuterie = findViewById(R.id.lectureMinuterie)
        lectureAime = findViewById(R.id.lectureAime)
        lectureAime.setOnClickListener { aimerLeTitreEnCours() }
        lectureSon = findViewById(R.id.lectureSon)
        lectureSon.setOnClickListener { basculerLeSon() }
        TooltipCompat.setTooltipText(lectureSon, getString(R.string.couper_le_son))
        lectureMinuterieIcone = findViewById(R.id.lectureMinuterieIcone)
        lectureMinuterieEtat = findViewById(R.id.lectureMinuterieEtat)
        recherche = findViewById(R.id.recherche)
        rechercheNom = findViewById(R.id.rechercheNom)
        recherchePays = findViewById(R.id.recherchePays)
        rechercheStyle = findViewById(R.id.rechercheStyle)
        rechercheLangue = findViewById(R.id.rechercheLangue)
        rechercheMicro = findViewById(R.id.rechercheMicro)
        rechercheEtat = findViewById(R.id.rechercheEtat)
        rechercheRanger = findViewById(R.id.rechercheRanger)
        rechercheRanger.setOnClickListener { cocherLeResultat() }
        onglets = findViewById(R.id.onglets)
        podcastsPanneau = findViewById(R.id.podcasts)
        podcastsNom = findViewById(R.id.podcastsNom)
        podcastsEtat = findViewById(R.id.podcastsEtat)
        episodesPanneau = findViewById(R.id.episodesPanneau)
        episodesDeplier = findViewById(R.id.episodesDeplier)
        episodesFiltre = findViewById(R.id.episodesFiltre)
        episodesEtat = findViewById(R.id.episodesEtat)
        lectureAvancement = findViewById(R.id.lectureAvancement)
        org.unicornradio.app.lecture.Egaliseur.charger(this)
        org.unicornradio.app.lecture.Spectre.charger(this)
        lectureSpectre = findViewById(R.id.lectureSpectre)
        lectureSpectre.setOnClickListener { ouvrirLeSpectreEnGrand() }
        lectureSpectre.setOnLongClickListener { ReglagesSon.spectre(this) { rafraichirLecture() }; true }
        // Un appui long sur le logo ou l'image de ce qui joue : montrer ou masquer le spectre, ses réglages, l'égaliseur.
        lectureLogo.setOnLongClickListener { menuDuLogo(); true }
        lectureInitiales.setOnLongClickListener { menuDuLogo(); true }
        lectureBarre = findViewById(R.id.lectureBarre)
        lectureReste = findViewById(R.id.lectureReste)
        disposer(resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE)
        ecoutes = Ecoutes(this)
        fileDEcoute = FileDEcoute(this)
        telechargements = Telechargements(this)

        adaptateur = ListeAdaptateur(
            surDossier = { pile.addLast(it); afficher() },
            surDossierLong = { menuDossier(it) },
            surStation = { jouer(it) },
            surStationLong = { menuStation(it) },
            estFavorite = { maListe.estFavorite(it.uuid) },
            surEtoile = { etoiler(it) },
            surPodcast = { ouvrirLePodcast(it) },
            surPodcastLong = { menuPodcast(it) },
            estSuivi = { maListe.estSuivi(it.flux) },
            surEtoilePodcast = { suivre(it) },
            surListe = { ouvrirLaFile() },
            surDate = { basculerLaDate(it) },
            // En mode sélection, un appui, court ou long, coche ou décoche. Dans la liste de lecture,
            // l'épisode joue à sa place, et la lecture continue avec ceux qui sont sous lui.
            surEpisode = {
                when {
                    selection != null -> basculerLaSelection(it)
                    fileOuverte && podcastOuvert == null -> lireLaListeDepuis(it)
                    else -> jouerLEpisode(it)
                }
            },
            surEpisodeLong = { if (selection != null) { basculerLaSelection(it); true } else menuEpisode(it) },
            estALaSuite = { it.clef in aSuivreClefs },
            surSuite = { if (it.clef in aSuivreClefs) retirerDeLaListe(it) else lireEnsuite(it) },
            etiquettes = { e ->
                listOfNotNull(
                    when (sortsDeTelechargement[e.clef]) {
                        Telechargements.Sort.FINI -> getString(R.string.telecharge)
                        Telechargements.Sort.EN_COURS -> getString(R.string.telechargement_en_cours)
                        else -> null
                    },
                )
            },
        )
        liste.layoutManager = LinearLayoutManager(this)
        liste.adapter = adaptateur

        barre.inflateMenu(R.menu.principal)
        // Le bouton Cast, branché sur les enceintes et TV Cast du réseau ; sans services Google Play, il reste caché.
        try {
            androidx.media3.cast.MediaRouteButtonFactory.setUpMediaRouteButton(this, barre.menu, R.id.diffuser)
        } catch (e: Throwable) {
            barre.menu.findItem(R.id.diffuser)?.isVisible = false
        }
        // Les trois points du menu, de la même teinte que les autres icônes de la barre.
        barre.overflowIcon?.setTint(getColor(R.color.icone_barre))
        barre.setOnMenuItemClickListener {
            when (it.itemId) {
                // Côté podcasts, un fichier OPML : son type varie d'une application à l'autre, tous les fichiers sont proposés.
                R.id.importerMenu -> {
                    choisirUnFichier.launch(
                        if (onglet == Onglet.PODCASTS) arrayOf("*/*")
                        else arrayOf("application/json", "application/octet-stream", "text/plain"),
                    )
                    true
                }
                R.id.exporter -> { exporter(); true }
                R.id.exporterOpml -> { exporterOpml(); true }
                R.id.echangerProche -> { proximite.proposer(); true }
                R.id.chercher -> { entrerDansLaRecherche(); true }
                R.id.serveur -> { ouvrirServeur.launch(Intent(this, ServeurActivity::class.java)); true }
                R.id.viderLaListe -> { proposerDeViderLaListe(); true }
                R.id.retirerSelection -> { retirerLaSelection(); true }
                R.id.toutSelectionner -> { toutSelectionner(); true }
                R.id.sauvegarde -> { montrerLaSauvegarde(); true }
                R.id.autorisations -> { montrerLesAutorisations(); true }
                R.id.invitation -> { montrerLInvitation(); true }
                R.id.miseAJour -> { verifierLaMiseAJour(aLaMain = true); true }
                R.id.aPropos -> { montrerLAPropos(); true }
                R.id.titresAimes -> { montrerLesTitresAimes(); true }
                R.id.egaliseur -> { ReglagesSon.egaliseur(this); true }
                R.id.spectre -> { ReglagesSon.spectre(this) { rafraichirLecture() }; true }
                R.id.reveil -> { montrerLesAlarmes(org.unicornradio.app.lecture.Reveil.Genre.REVEIL); true }
                R.id.compte -> { montrerLesAlarmes(org.unicornradio.app.lecture.Reveil.Genre.COMPTE); true }
                R.id.mesEnregistrements -> { montrerLesEnregistrements(); true }
                R.id.mesProgrammations -> { montrerLesProgrammations(); true }
                else -> false
            }
        }
        barre.setNavigationOnClickListener { retour.handleOnBackPressed() }
        poserLesDrapeaux()
        videBouton.setOnClickListener { choisirUnFichier.launch(arrayOf("application/json", "application/octet-stream", "text/plain")) }
        findViewById<View>(R.id.videChercher).setOnClickListener { entrerDansLaRecherche() }
        findViewById<View>(R.id.videServeur).setOnClickListener { ouvrirServeur.launch(Intent(this, ServeurActivity::class.java)) }
        lectureBouton.setOnClickListener { basculerLecture() }
        // L'élément d'avant ou d'après dans la file du lecteur : la liste de lecture pour un épisode, la liste d'où l'on vient pour une station.
        lectureDirect.setOnClickListener { revenirAuDirect() }
        lecturePrecedent.setOnClickListener { controleur?.let { c -> if (c.hasPreviousMediaItem()) { c.seekToPreviousMediaItem(); c.play() } } }
        lectureSuivant.setOnClickListener { controleur?.let { c -> if (c.hasNextMediaItem()) { c.seekToNextMediaItem(); c.play() } } }
        lectureMinuterie.setOnClickListener { choisirLaMinuterie() }
        TooltipCompat.setTooltipText(lectureMinuterie, getString(R.string.minuterie))
        findViewById<View>(R.id.lectureTextes).setOnClickListener { surLaLigneDeLecture() }
        findViewById<View>(R.id.lectureTextes).setOnLongClickListener { surLaLigneDeLectureLong() }
        onBackPressedDispatcher.addCallback(this, retour)

        rechercheNom.doAfterTextChanged { programmerLaRecherche() }
        // La touche « Rechercher » du clavier : chercher tout de suite, et fermer le clavier pour voir la liste.
        rechercheNom.setOnEditorActionListener { _, action, _ ->
            if (action != android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH) return@setOnEditorActionListener false
            (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
                .hideSoftInputFromWindow(rechercheNom.windowToken, 0)
            rechercheNom.clearFocus()
            programmerLaRecherche(0)
            true
        }
        rechercheMicro.setOnClickListener { ecouterLeNom() }
        TooltipCompat.setTooltipText(rechercheMicro, rechercheMicro.contentDescription)
        val surFiltre = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (filtresPrets) programmerLaRecherche(0)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        recherchePays.onItemSelectedListener = surFiltre
        rechercheStyle.onItemSelectedListener = surFiltre
        rechercheLangue.onItemSelectedListener = surFiltre

        onglets.addOnButtonCheckedListener { _, id, coche ->
            if (coche) choisirLOnglet(if (id == R.id.ongletPodcasts) Onglet.PODCASTS else Onglet.RADIO)
        }
        podcastsNom.doAfterTextChanged { programmerLaRecherchePodcasts() }
        findViewById<View>(R.id.podcastsColler).setOnClickListener { collerUneAdresse() }
        episodesFiltre.doAfterTextChanged {
            plisDeRecherche.clear()
            if (podcastOuvert != null) montrerLesEpisodes()
        }
        episodesDeplier.setOnClickListener { basculerTousLesJours() }
        findViewById<View>(R.id.lectureReculer).setOnClickListener { sauter(-15_000) }
        findViewById<View>(R.id.lectureAvancer).setOnClickListener { sauter(30_000) }
        lectureVitesse = findViewById(R.id.lectureVitesse)
        lectureVitesse.setOnClickListener { choisirLaVitesse() }
        lectureBarre.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(barre: SeekBar, progression: Int, parUtilisateur: Boolean) {
                if (parUtilisateur) lectureReste.text = "-" + formaterDuree((barre.max - progression).toLong())
            }
            override fun onStartTrackingTouch(barre: SeekBar) { barreTenue = true }
            override fun onStopTrackingTouch(barre: SeekBar) {
                barreTenue = false
                controleur?.seekTo(barre.progress * 1_000L)
            }
        })

        // Android dit quand un téléchargement finit : s'il est à nous, les lignes se relisent.
        recepteurTelechargements = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, i: Intent?) {
                val id = i?.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L) ?: return
                if (id < 0) return
                lifecycleScope.launch {
                    val notre = withContext(Dispatchers.IO) { telechargements.terminer(id) }
                    if (notre && onglet == Onglet.PODCASTS && !modeRecherche) afficher()
                }
            }
        }.also { ContextCompat.registerReceiver(this, it, IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE), ContextCompat.RECEIVER_EXPORTED) }

        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            demanderNotification.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        charger()
        traiter(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        traiter(intent)
        ouvrirLesAlarmes(intent)
    }

    /** « Ouvrir avec » : l'intention porte le fichier, à verser dans ma liste. */
    private fun traiter(intent: Intent?) {
        if (intent?.action == Intent.ACTION_VIEW) {
            val uri = intent.data ?: return
            intent.data = null
            importer(uri)
        }
    }

    override fun onStart() {
        super.onStart()
        // Android a pu perdre les alarmes (un redémarrage dont l'application n'a pas été prévenue) : on les redonne.
        reveil.toutReprogrammer(this)
        org.unicornradio.app.enregistrement.Enregistrements.toutProgrammer(this)
        // Un enregistrement qui commence ou finit : le point rouge de la ligne du lecteur suit.
        org.unicornradio.app.enregistrement.ServiceEnregistrement.surChangement = { rafraichirLecture() }
        if (autorisationsAuRetour) {
            // De retour d'un réglage ouvert depuis « Autorisations » : la liste revient, ses états relus.
            autorisationsAuRetour = false
            retourDuReglage = false
            montrerLesAutorisations(fermerLesAutorisations)
        } else if (!avertirDuDemarrage()) {
            avertirDuPleinEcran()
        }
        rafraichirLeSon()
        val jeton = SessionToken(this, ComponentName(this, ServiceLecture::class.java))
        controleurFutur = MediaController.Builder(this, jeton).buildAsync().also { futur ->
            futur.addListener({
                controleur = try { futur.get() } catch (e: Exception) {
                    Log.w(Fichiers.JOURNAL, "pas de contrôleur : ${e.message}")
                    null
                }
                controleur?.addListener(surLecteur)
                rafraichirLecture()
                remettreLaDerniereEcoute()
            }, MoreExecutors.directExecutor())
        }
        // Les téléchargements finis pendant qu'on n'était pas là.
        lifecycleScope.launch {
            withContext(Dispatchers.IO) { telechargements.rafraichir() }
            if (onglet == Onglet.PODCASTS && !modeRecherche) afficher()
        }
        // Le service a remplacé une fiche que l'annuaire avait refaite : les listes se relisent, et le serveur l'apprend.
        Retrouver.surRemplacement = {
            charger()
            if (serveur.apparie) tirer()
        }
        tirer()
        verifierLaMiseAJour(aLaMain = false)
        noterLeRang()
    }

    /**
     * Au premier lancement, ou au premier où GitHub répond : le total des
     * téléchargements devient « mon » rang, gardé pour toujours, et une
     * fenêtre d'accueil le dit, une seule fois.
     */
    private fun noterLeRang() {
        if (org.unicornradio.app.miseajour.Rang.lu(this) != null) return
        lifecycleScope.launch {
            val total = withContext(Dispatchers.IO) {
                try { miseAJour.telechargements() } catch (e: Exception) { null }
            } ?: return@launch
            if (!org.unicornradio.app.miseajour.Rang.noter(this@MainActivity, total)) return@launch
            MaterialAlertDialogBuilder(this@MainActivity)
                .setTitle(R.string.rang_bienvenue)
                .setMessage(phraseDuRang(total))
                .setPositiveButton(R.string.rang_merci, null)
                .show()
        }
    }

    /** Version d'essai : un autre rang, tapé à la main, gardé comme le premier. */
    private fun changerLeRang(ligne: TextView) {
        val champ = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(org.unicornradio.app.miseajour.Rang.lu(this@MainActivity)?.toString() ?: "")
            setSelection(text.length)
        }
        val marge = (20 * resources.displayMetrics.density).toInt()
        val cadre = FrameLayout(this).apply { setPadding(marge, 0, marge, 0); addView(champ) }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.rang_changer)
            .setView(cadre)
            .setNegativeButton(R.string.annuler, null)
            .setPositiveButton(R.string.valider) { _, _ ->
                val rang = champ.text.toString().toIntOrNull() ?: return@setPositiveButton
                if (rang <= 0) return@setPositiveButton
                org.unicornradio.app.miseajour.Rang.changer(this, rang)
                ligne.text = phraseDuRang(rang)
            }
            .show()
        champ.requestFocus()
    }

    private fun phraseDuRang(rang: Int): String =
        getString(R.string.rang_phrase, org.unicornradio.app.miseajour.Rang.ordinal(this, rang))

    override fun onDestroy() {
        ModeTele.fermerLeSecondEcran()
        installation?.fermer()
        installation = null
        recepteurTelechargements?.let { unregisterReceiver(it) }
        recepteurTelechargements = null
        Reseau.laisser()
        super.onDestroy()
    }

    override fun onStop() {
        org.unicornradio.app.enregistrement.ServiceEnregistrement.surChangement = null
        // Ce qui ne repasse pas par le rechargement de la liste, un podcast suivi par exemple, est sauvegardé en partant.
        sauvegarder(aLaMain = false)
        Retrouver.surRemplacement = null
        minuterie.removeCallbacks(avancement)
        minuterie.removeCallbacks(ticMinuterie)
        controleur?.removeListener(surLecteur)
        controleurFutur?.let { MediaController.releaseFuture(it) }
        controleur = null
        controleurFutur = null
        super.onStop()
    }

    // ---- La langue ----

    /**
     * Les deux drapeaux de la barre, comme sur le bureau : celui de la langue
     * active est net, l'autre atténué, appuyer choisit. Le choix passe par
     * AppCompat, qui le garde et relance l'écran ; le son, dans le service,
     * continue. Sans choix, la langue du téléphone, et l'anglais sinon.
     */
    private fun poserLesDrapeaux() {
        val drapeaux = barre.menu.findItem(R.id.langues).actionView ?: return
        val fr = drapeaux.findViewById<View>(R.id.drapeauFr)
        val en = drapeaux.findViewById<View>(R.id.drapeauEn)
        val active = resources.configuration.locales[0].language
        fr.alpha = if (active == "fr") 1f else 0.4f
        en.alpha = if (active == "fr") 0.4f else 1f
        fr.setOnClickListener { choisirLaLangue("fr") }
        en.setOnClickListener { choisirLaLangue("en") }
    }

    private fun choisirLaLangue(langue: String) {
        if (resources.configuration.locales[0].language == langue) return
        if (modeRecherche) quitterLaRecherche(sansAfficher = true)
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(langue))
    }

    // ---- Le serveur ----

    /**
     * Apparié, se remettre d'accord avec le serveur : le journal des gestes
     * envoyé, puis la copie tirée. À chaque retour au premier plan, donc
     * aussi au retour de l'écran Serveur, et après chaque geste. Un tirage
     * demandé pendant un autre est refait à la fin. Injoignable, la copie
     * reste et la barre le dit ; révoqué, on repasse en mode local et on
     * le dit.
     */
    private fun tirer() {
        if (!serveur.apparie) return
        if (tirageEnCours) { tirageARefaire = true; return }
        tirageEnCours = true
        lifecycleScope.launch {
            try {
                val resultat = withContext(Dispatchers.IO) { synchro.executer() }
                tiragesManques = 0
                if (resultat.refuses.isNotEmpty()) {
                    val n = resultat.refuses.size
                    Toast.makeText(this@MainActivity, resources.getQuantityString(R.plurals.gestes_refuses, n, n), Toast.LENGTH_LONG).show()
                }
                charger()
            } catch (e: ClientServeur.Revoque) {
                val nom = serveur.nom
                withContext(Dispatchers.IO) { serveur.oublier(); mesRadios.effacer(); journal.effacer() }
                tiragesManques = 0
                MaterialAlertDialogBuilder(this@MainActivity)
                    .setMessage(getString(R.string.revoque, nom))
                    .setPositiveButton(android.R.string.ok, null)
                    .show()
                pile.clear()
                charger()
            } catch (e: Exception) {
                Log.w(Fichiers.JOURNAL, "serveur : tirage : ${e.message}")
                tiragesManques++
                if (!modeRecherche) afficher()
            } finally {
                tirageEnCours = false
                if (tirageARefaire) { tirageARefaire = false; tirer() }
            }
        }
    }

    // ---- Ma liste, et les fichiers ----

    /**
     * Relit ma liste, la copie du serveur ou la liste locale : « Mes
     * favoris » en tête, puis les dossiers, sous le nom de l'application. Le
     * chemin où l'on était est retrouvé par ses titres. Les fichiers que les
     * versions d'avant gardaient à côté sont d'abord versés dans la liste,
     * une fois.
     */
    private fun charger() {
        val chemin = pile.map { it.titre }
        lifecycleScope.launch {
            val verses = withContext(Dispatchers.IO) { verserLesAnciensFichiers() }
            if (verses > 0) Toast.makeText(this@MainActivity, getString(R.string.fichiers_verses, verses), Toast.LENGTH_LONG).show()
            val racines = withContext(Dispatchers.IO) {
                val mienne = maListe.charger()
                val liste = ArrayList<Noeud>()
                if (mienne != null) {
                    // Apparié, les favoris sont là même vides ; en local, seulement s'il y en a.
                    if (serveur.apparie || mienne.stations.isNotEmpty()) {
                        liste += Noeud(getString(R.string.mes_favoris), emptyList(), mienne.stations, mesFavoris = true, mien = true)
                    }
                    liste += mienne.sousDossiers.map { it.aMoi() }
                }
                liste
            }
            pile.clear()
            if (racines.isNotEmpty()) {
                pile.addLast(Noeud(getString(R.string.app_name), racines, emptyList()))
                for (titre in chemin.drop(1)) {
                    val suivant = pile.last().sousDossiers.firstOrNull { it.titre == titre } ?: break
                    pile.addLast(suivant)
                }
                if (ouvrirLesFavoris && pile.size == 1) racines.firstOrNull { it.mesFavoris }?.let { pile.addLast(it) }
            }
            ouvrirLesFavoris = false
            if (!modeRecherche) afficher()
            if (verses > 0 && serveur.apparie) tirer()
            sauvegarder(aLaMain = false)
        }
    }

    // ---- La sauvegarde automatique ----

    /**
     * Ma liste écrite à l'emplacement choisi, si elle a changé ; à chaque
     * rechargement de la liste, donc après chaque geste, import ou
     * synchronisation, et en quittant l'écran. Sans emplacement et sans
     * serveur, un rappel discret, une seule fois, dès que la liste existe.
     */
    private fun sauvegarder(aLaMain: Boolean) {
        lifecycleScope.launch {
            if (!sauvegarde.reglee) {
                if (!serveur.apparie && withContext(Dispatchers.IO) { maListe.charger()?.let { it.nombreDeStations > 0 || it.podcasts.isNotEmpty() } == true } &&
                    sauvegarde.rappelAFaire()
                ) Toast.makeText(this@MainActivity, R.string.sauvegarde_rappel, Toast.LENGTH_LONG).show()
                return@launch
            }
            when (withContext(Dispatchers.IO) { sauvegarde.ecrire(maListe.section(), force = aLaMain) }) {
                org.unicornradio.app.fichier.Sauvegarde.Issue.ECRITE ->
                    if (aLaMain) Toast.makeText(this@MainActivity, getString(R.string.sauvegarde_faite, sauvegarde.nom), Toast.LENGTH_LONG).show()
                org.unicornradio.app.fichier.Sauvegarde.Issue.EN_PANNE ->
                    Toast.makeText(this@MainActivity, getString(R.string.sauvegarde_en_panne, sauvegarde.nom), Toast.LENGTH_LONG).show()
                else -> {}
            }
        }
    }

    /** « Sauvegarde automatique… » : choisir l'emplacement, ou voir où et quand, sauvegarder, changer, arrêter. */
    private fun montrerLaSauvegarde() {
        val boite = MaterialAlertDialogBuilder(this).setTitle(R.string.sauvegarde_automatique)
        if (!sauvegarde.reglee) {
            boite.setMessage(R.string.sauvegarde_explication)
                .setNegativeButton(R.string.invitation_fermer, null)
                .setPositiveButton(R.string.sauvegarde_choisir) { _, _ -> creerLaSauvegarde.launch("unicorn-radio-sauvegarde.json") }
                .show()
            return
        }
        val quand = if (sauvegarde.le > 0) java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.MEDIUM, java.text.DateFormat.SHORT).format(Date(sauvegarde.le))
        else getString(R.string.sauvegarde_jamais)
        val texte = getString(R.string.sauvegarde_etat, sauvegarde.nom, quand) +
            if (sauvegarde.enPanne) "\n\n" + getString(R.string.sauvegarde_a_regler) else ""
        boite.setMessage(texte)
            .setPositiveButton(R.string.sauvegarde_maintenant) { _, _ -> sauvegarder(aLaMain = true) }
            .setNegativeButton(R.string.sauvegarde_changer) { _, _ -> creerLaSauvegarde.launch("unicorn-radio-sauvegarde.json") }
            .setNeutralButton(R.string.sauvegarde_arreter) { _, _ ->
                sauvegarde.arreter()
                Toast.makeText(this, R.string.sauvegarde_arretee, Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    /** Les fichiers gardés par les versions d'avant la 1.1.0 : versés dans ma liste comme autant de gestes, puis oubliés. Rend les stations ajoutées. */
    private fun verserLesAnciensFichiers(): Int {
        val anciens = fichiers.anciens()
        if (anciens.isEmpty()) return 0
        var total = 0
        for (racine in anciens) {
            val (stations, _) = maListe.verser(racine, journal.takeIf { serveur.apparie })
            total += stations
            racine.fichier?.let { fichiers.oublier(it) }
        }
        Log.i(Fichiers.JOURNAL, "${anciens.size} anciens fichiers versés dans ma liste : $total stations ajoutées")
        return total
    }

    /**
     * Importer une liste : un fichier d'export, le mien ou celui de
     * quelqu'un, versé dans ma liste comme autant de gestes, rien d'effacé,
     * rien doublé. Apparié, les gestes partent au serveur dans la foulée.
     */
    private fun importer(uri: Uri) {
        lifecycleScope.launch {
            try {
                var reglages = 0
                val (stations, podcasts) = withContext(Dispatchers.IO) {
                    var texte: String? = null
                    val lue = fichiers.lire(uri) { texte = it }
                    // Les réglages d'égaliseur par station : gardés sur le téléphone seul, hors du serveur.
                    reglages = texte?.let { org.unicornradio.app.lecture.Egaliseur.importer(this@MainActivity, LectureFichier.egaliseurs(it)) } ?: 0
                    // Les podcasts nouveaux sans image, ceux d'un fichier OPML : leur flux est lu pour l'image et l'auteur.
                    val aCompleter = lue.podcasts.filter { it.image == null && !maListe.estSuivi(it.flux) }
                    val racine = if (aCompleter.isEmpty()) lue else {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(this@MainActivity, getString(R.string.lecture_des_flux, aCompleter.size), Toast.LENGTH_SHORT).show()
                        }
                        val completes = org.unicornradio.app.podcasts.Opml.completer(aCompleter).associateBy { it.flux }
                        Noeud(
                            titre = lue.titre, sousDossiers = lue.sousDossiers, stations = lue.stations, fichier = lue.fichier,
                            podcasts = lue.podcasts.map { completes[it.flux] ?: it },
                        )
                    }
                    maListe.verser(racine, journal.takeIf { serveur.apparie })
                }
                val message = getString(R.string.liste_importee, stations, podcasts) +
                    (if (reglages > 0) getString(R.string.eq_importes, reglages) else "")
                Toast.makeText(this@MainActivity, message, Toast.LENGTH_LONG).show()
                if (modeRecherche) quitterLaRecherche(sansAfficher = true)
                charger()
                if (serveur.apparie) tirer()
            } catch (e: Exception) {
                Log.w(Fichiers.JOURNAL, "import refusé : ${e.message}")
                val raison = if (e is LectureFichier.FichierIllisible) e.message else e.javaClass.simpleName
                Toast.makeText(this@MainActivity, getString(R.string.fichier_illisible, raison), Toast.LENGTH_LONG).show()
            }
        }
    }

    /**
     * La section du fichier d'échange : toute ma liste (`null`), ou un
     * dossier avec ses sous-dossiers, chacun sous son chemin complet, sans
     * favoris ni podcasts. Hors du fil principal.
     */
    private fun sectionDe(chemin: List<String>?): JSONObject? {
        val s = maListe.section() ?: return null
        if (chemin == null) return s
        val tous = s.optJSONArray("dossiers") ?: JSONArray()
        val gardes = JSONArray()
        for (i in 0 until tous.length()) {
            val d = tous.optJSONObject(i) ?: continue
            val c = d.optJSONArray("chemin") ?: continue
            val sien = (0 until c.length()).map { c.optString(it) }
            if (sien.size >= chemin.size && sien.subList(0, chemin.size) == chemin) gardes.put(d)
        }
        return s.put("favoris", JSONArray()).put("dossiers", gardes).put("podcasts", JSONArray())
    }

    /** Les stations d'une section, favoris et dossiers. */
    private fun uuidsDe(section: JSONObject): Set<String> {
        val uuids = HashSet<String>()
        fun lire(tableau: JSONArray?) {
            for (i in 0 until (tableau?.length() ?: 0)) tableau?.optJSONObject(i)?.optString("station_uuid")?.ifBlank { null }?.let(uuids::add)
        }
        lire(section.optJSONArray("favoris"))
        val dossiers = section.optJSONArray("dossiers")
        for (i in 0 until (dossiers?.length() ?: 0)) lire(dossiers?.optJSONObject(i)?.optJSONArray("stations"))
        return uuids
    }

    /** Le dossier à exporter, le temps que l'utilisateur choisisse où ; `null` pour toute ma liste. */
    private var cheminAExporter: List<String>? = null

    /**
     * Exporter mes radios : le fichier d'échange, favoris, dossiers et
     * podcasts, là où l'on veut, nommé comme sur le bureau. Depuis l'appui
     * long sur un dossier, ce dossier seul, avec ses sous-dossiers.
     */
    private fun exporter(dossier: Noeud? = null) {
        val racine = dossier ?: maListe.charger()
        if (racine == null || (racine.nombreDeStations == 0 && racine.podcasts.isEmpty())) {
            Toast.makeText(this, R.string.rien_a_exporter, Toast.LENGTH_SHORT).show()
            return
        }
        cheminAExporter = dossier?.chemin
        val jour = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Date())
        val nom = dossier?.titre?.replace(Regex("[\\\\/:*?\"<>|]"), "_")?.let { "-$it" } ?: ""
        creerLExport.launch("unicorn-radios$nom-$jour.json")
    }

    private fun ecrireLExport(uri: Uri) {
        val chemin = cheminAExporter
        lifecycleScope.launch {
            try {
                val n = withContext(Dispatchers.IO) {
                    val section = sectionDe(chemin) ?: throw IOException("rien à exporter")
                    // Les réglages d'égaliseur des stations exportées, celles qui en ont un.
                    val reglages = org.unicornradio.app.lecture.Egaliseur.pourLExport(this@MainActivity, uuidsDe(section))
                    if (reglages.length() > 0) section.put("egaliseurs", reglages)
                    val texte = EcritureFichier.enveloppe(section)
                    contentResolver.openOutputStream(uri, "wt")?.use { it.write(texte.toByteArray(Charsets.UTF_8)) }
                        ?: throw IOException("impossible d'écrire")
                    LectureFichier.lire(section.toString(), "").nombreDeStations
                }
                Toast.makeText(this@MainActivity, getString(R.string.fichier_exporte, n), Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Log.w(Fichiers.JOURNAL, "export : ${e.message}")
                Toast.makeText(this@MainActivity, getString(R.string.export_echoue, e.message), Toast.LENGTH_LONG).show()
            }
        }
    }

    /** Exporter mes podcasts en OPML, pour une autre application de podcasts. */
    private fun exporterOpml() {
        if (maListe.charger()?.podcasts.isNullOrEmpty()) {
            Toast.makeText(this, R.string.rien_a_exporter, Toast.LENGTH_SHORT).show()
            return
        }
        val jour = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Date())
        creerLOpml.launch("unicorn-podcasts-$jour.opml")
    }

    private fun ecrireLOpml(uri: Uri) {
        lifecycleScope.launch {
            try {
                val n = withContext(Dispatchers.IO) {
                    val podcasts = maListe.charger()?.podcasts ?: emptyList()
                    val texte = org.unicornradio.app.podcasts.Opml.ecrire(podcasts, getString(R.string.app_name))
                    contentResolver.openOutputStream(uri, "wt")?.use { it.write(texte.toByteArray(Charsets.UTF_8)) }
                        ?: throw IOException("impossible d'écrire")
                    podcasts.size
                }
                Toast.makeText(this@MainActivity, getString(R.string.opml_exporte, n), Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Log.w(Fichiers.JOURNAL, "export OPML : ${e.message}")
                Toast.makeText(this@MainActivity, getString(R.string.export_echoue, e.message), Toast.LENGTH_LONG).show()
            }
        }
    }

    /** L'appui long sur un de mes dossiers : son menu. */
    private fun menuDossier(noeud: Noeud): Boolean {
        val chemin = noeud.chemin
        if (!noeud.mien || chemin == null) return false
        val actions = mutableListOf<Pair<String, () -> Unit>>(
            getString(R.string.nouveau_sous_dossier) to {
                demanderUnNom(R.string.nouveau_sous_dossier) { nom ->
                    agir(surJournal = { it.dossierCreer(chemin + nom) }) { it.creerDossier(chemin + nom) }
                }
            },
            getString(R.string.renommer) to {
                demanderUnNom(R.string.renommer, noeud.titre) { nom ->
                    if (nom != noeud.titre) agir(surJournal = { it.dossierRenommer(chemin, nom) }) { it.renommerDossier(chemin, nom) }
                }
            },
            getString(R.string.deplacer_vers) to { deplacerLeDossier(chemin) },
            getString(R.string.supprimer) to {
                MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.supprimer_dossier_titre)
                    .setMessage(getString(R.string.supprimer_dossier_texte, noeud.titre))
                    .setNegativeButton(R.string.annuler, null)
                    .setPositiveButton(R.string.supprimer) { _, _ ->
                        agir(surJournal = { it.dossierSupprimer(chemin) }) { it.supprimerDossier(chemin) }
                    }
                    .show()
            },
        )
        // Monter et descendre parmi ses frères : un geste « dossiers.ordonner » avec tous les noms dans le nouvel ordre.
        val freres = pile.lastOrNull()?.sousDossiers?.filter { it.mien && it.chemin != null } ?: emptyList()
        val i = freres.indexOfFirst { it.chemin == chemin }
        val parent = chemin.dropLast(1)
        fun ordonner(vers: Int) {
            val noms = freres.map { it.titre }.toMutableList()
            noms.add(vers, noms.removeAt(i))
            agir(surJournal = { it.dossiersOrdonner(parent, noms) }) { it.ordonnerDossiers(parent, noms) }
        }
        if (i > 0) actions += getString(R.string.monter) to { ordonner(i - 1) }
        if (i in 0 until freres.size - 1) actions += getString(R.string.descendre) to { ordonner(i + 1) }
        // Ce dossier seul, avec ses sous-dossiers : à un téléphone proche, ou dans un fichier.
        actions += getString(R.string.proche_envoyer_dossier) to {
            if (noeud.nombreDeStations == 0) Toast.makeText(this, R.string.rien_a_exporter, Toast.LENGTH_SHORT).show()
            else proximite.envoyer(chemin)
        }
        actions += getString(R.string.exporter_ce_dossier) to { exporter(noeud) }
        MaterialAlertDialogBuilder(this)
            .setTitle(noeud.titre)
            .setItems(actions.map { it.first }.toTypedArray()) { _, i -> actions[i].second() }
            .show()
        return true
    }

    // ---- La mise à jour proposée ----

    /**
     * La dernière release du dépôt GitHub, comparée à la version installée.
     * D'elle-même à chaque retour au premier plan, sans un mot si rien n'est
     * plus récent, si GitHub ne répond pas, ou si cette version a été écartée
     * par « Plus tard » il y a moins d'un jour ; à la main depuis le menu,
     * avec la réponse dans tous les cas. Une seule boîte à la fois.
     */
    private fun verifierLaMiseAJour(aLaMain: Boolean) {
        if (verificationEnCours || propositionOuverte) return
        verificationEnCours = true
        lifecycleScope.launch {
            try {
                val derniere = withContext(Dispatchers.IO) { miseAJour.derniere() }
                if (derniere != null && MiseAJour.plusRecente(derniere.numero, BuildConfig.VERSION_NAME)) {
                    if (aLaMain || !miseAJour.estEcartee(derniere.numero)) proposerLaVersion(derniere)
                } else if (aLaMain) {
                    Toast.makeText(this@MainActivity, getString(R.string.a_jour, BuildConfig.VERSION_NAME), Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.w(Fichiers.JOURNAL, "mise à jour : ${e.message}")
                if (aLaMain) Toast.makeText(this@MainActivity, getString(R.string.github_injoignable, e.message), Toast.LENGTH_LONG).show()
            } finally {
                verificationEnCours = false
            }
        }
    }

    /** La note dans la langue de l'application, et deux boutons : installer, ou plus tard, c'est-à-dire demain pour cette version. */
    private fun proposerLaVersion(version: MiseAJour.Version) {
        val langue = resources.configuration.locales[0].language
        propositionOuverte = true
        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.version_disponible, version.numero))
            .setMessage(MiseAJour.noteDans(version.note, langue))
            .setNegativeButton(R.string.plus_tard) { _, _ -> miseAJour.ecarter(version.numero) }
            .setPositiveButton(R.string.installer) { _, _ -> installerLaVersion(version) }
            .setOnDismissListener { propositionOuverte = false }
            .show()
    }

    /** L'APK joint à la release, téléchargé par Android, puis son installeur ; sans APK joint, ou s'il échoue, la page de la version. */
    private fun installerLaVersion(version: MiseAJour.Version) {
        if (version.apk == null) {
            ouvrirLaPage(version.page)
            return
        }
        val i = installation ?: Installation(this) { raison ->
            MaterialAlertDialogBuilder(this)
                .setMessage(getString(R.string.telechargement_echoue, raison))
                .setNegativeButton(R.string.annuler, null)
                .setPositiveButton(R.string.ouvrir_la_page) { _, _ -> ouvrirLaPage(version.page) }
                .show()
        }.also { installation = it }
        try {
            i.lancer(version)
            Toast.makeText(this, getString(R.string.telechargement_lance, version.numero), Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Log.w(Fichiers.JOURNAL, "mise à jour : téléchargement impossible : ${e.message}")
            ouvrirLaPage(version.page)
        }
    }

    private fun ouvrirLaPage(page: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(page)))
        } catch (e: Exception) {
            Toast.makeText(this, page, Toast.LENGTH_LONG).show()
        }
    }

    // ---- Portrait et paysage ----

    /**
     * L'activité n'est pas recréée quand le téléphone tourne (`configChanges`
     * du manifeste) : rien ne se perd, ni l'onglet, ni le dossier ouvert, ni
     * la recherche, et les mêmes vues sont rangées autrement.
     */
    override fun onConfigurationChanged(nouvelle: Configuration) {
        super.onConfigurationChanged(nouvelle)
        disposer(nouvelle.orientation == Configuration.ORIENTATION_LANDSCAPE)
    }

    /** Les vues déplacées, dans l'ordre du portrait, et leur place telle que le layout la donne. */
    private val placesDuPortrait = LinkedHashMap<View, ViewGroup.LayoutParams>()
    private var paysage: Boolean? = null
    /** En paysage, le lecteur et sa ligne d'avancement, en bas sur toute la largeur. */
    private var pied: View? = null
    private var surveilleLeClavier = false

    /**
     * En paysage, le clavier ouvert ne laisse qu'une bande en haut de l'écran :
     * le lecteur du bas et le titre de la colonne s'effacent le temps de la
     * saisie, pour que le champ reste visible ; ils reviennent à la fermeture.
     */
    private fun suivreLeClavier(racine: View) {
        if (paysage != true) return
        val clavier = ViewCompat.getRootWindowInsets(racine)?.isVisible(WindowInsetsCompat.Type.ime()) == true
        val visibilite = if (clavier) View.GONE else View.VISIBLE
        pied?.let { if (it.visibility != visibilite) it.visibility = visibilite }
        if (enTete.visibility != visibilite) enTete.visibility = visibilite
    }

    /** Le titre et le sous-titre de l'écran : dans la barre en portrait, sous la barre en paysage. */
    private var titreCourant: CharSequence? = null
    private var sousTitreCourant: CharSequence? = null

    /** En paysage, sous la barre et ses icônes : le titre en entier, sur plusieurs lignes au besoin, et le sous-titre. */
    private val enTete by lazy {
        val dp = resources.displayMetrics.density
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding((16 * dp).toInt(), 0, (16 * dp).toInt(), (8 * dp).toInt())
            addView(TextView(this@MainActivity).apply {
                id = R.id.enTeteTitre
                setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_TitleLarge)
                maxLines = 3
                ellipsize = android.text.TextUtils.TruncateAt.END
            })
            addView(TextView(this@MainActivity).apply {
                id = R.id.enTeteSousTitre
                setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_LabelMedium)
                val couleur = TypedValue()
                theme.resolveAttribute(com.google.android.material.R.attr.colorOnSurfaceVariant, couleur, true)
                setTextColor(couleur.data)
            })
        }
    }

    private fun titrer(titre: CharSequence?, sousTitre: CharSequence?) {
        titreCourant = titre
        sousTitreCourant = sousTitre
        appliquerLeTitre()
    }

    private fun appliquerLeTitre() {
        if (paysage == true) {
            barre.title = null
            barre.subtitle = null
            enTete.findViewById<TextView>(R.id.enTeteTitre).text = titreCourant
            enTete.findViewById<TextView>(R.id.enTeteSousTitre).apply {
                text = sousTitreCourant
                visibility = if (sousTitreCourant.isNullOrEmpty()) View.GONE else View.VISIBLE
            }
        } else {
            barre.title = titreCourant
            barre.subtitle = sousTitreCourant
        }
    }

    /**
     * Portrait : tout l'un sous l'autre, comme le layout. Paysage : en haut,
     * à gauche une colonne avec la barre, les onglets et les panneaux de
     * recherche, à droite la liste sur toute la hauteur ; en bas, le lecteur
     * et la ligne d'avancement sur toute la largeur, pour que le titre en
     * cours se lise.
     *
     * Chaque fois, tout est détaché puis rattaché : les conteneurs du
     * paysage sont refaits à neuf, aucune vue n'y reste accrochée d'une
     * rotation à l'autre.
     */
    private fun disposer(enPaysage: Boolean) {
        if (paysage == enPaysage) return
        val racine = findViewById<LinearLayout>(R.id.racine)
        val listeCadre = findViewById<View>(R.id.listeCadre)
        if (placesDuPortrait.isEmpty()) {
            for (v in listOf(barre, onglets, podcastsPanneau, episodesPanneau, recherche, listeCadre, lecture, lectureAvancement, lectureSpectre)) {
                placesDuPortrait[v] = v.layoutParams
            }
        }
        for (v in placesDuPortrait.keys) (v.parent as? ViewGroup)?.removeView(v)
        racine.removeAllViews()
        if (enPaysage) {
            fun enLigne(hauteur: Int = ViewGroup.LayoutParams.WRAP_CONTENT) = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, hauteur)
            val colonne = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                addView(barre, enLigne(placesDuPortrait.getValue(barre).height))
                (enTete.parent as? ViewGroup)?.removeView(enTete)
                addView(enTete, enLigne())
                addView(onglets, LinearLayout.LayoutParams(placesDuPortrait.getValue(onglets) as LinearLayout.LayoutParams))
                for (v in listOf(podcastsPanneau, episodesPanneau, recherche)) addView(v, enLigne())
            }
            val corps = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                addView(colonne, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 2f))
                addView(listeCadre, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 3f))
            }
            racine.addView(corps, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
            // Le lecteur et l'avancement, ensemble : cachés tant que le clavier est ouvert, pour laisser voir la saisie.
            pied = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                addView(lecture, enLigne())
                addView(lectureAvancement, enLigne())
                addView(lectureSpectre, enLigne(placesDuPortrait.getValue(lectureSpectre).height))
            }
            racine.addView(pied, enLigne())
            if (!surveilleLeClavier) {
                surveilleLeClavier = true
                racine.viewTreeObserver.addOnGlobalLayoutListener { suivreLeClavier(racine) }
            }
        } else {
            for ((v, place) in placesDuPortrait) racine.addView(v, place)
        }
        paysage = enPaysage
        appliquerLeTitre()
    }

    // ---- La liste ----

    /** Le sous-titre de la racine : le serveur apparié, s'il ne répond pas, et la version. */
    private fun sousTitreDeLaRacine(): String = listOfNotNull(
        serveur.nom.takeIf { serveur.apparie && it.isNotEmpty() },
        getString(R.string.injoignable_court).takeIf { serveur.apparie && serveurInjoignable },
        BuildConfig.VERSION_NAME,
    ).joinToString(" · ")

    private fun afficher() {
        val apparie = serveur.apparie
        // La loupe, l'import et l'export sont de l'onglet Radio ; vider la liste, de la liste de lecture ouverte.
        // Côté podcasts, importer et exporter parlent OPML, la langue des autres applications de podcasts.
        barre.menu.findItem(R.id.importerMenu).setTitle(if (onglet == Onglet.PODCASTS) R.string.importer_des_podcasts else R.string.importer_une_liste)
        barre.menu.findItem(R.id.exporter).isVisible = onglet == Onglet.RADIO
        barre.menu.findItem(R.id.exporterOpml).isVisible = onglet == Onglet.PODCASTS
        barre.menu.findItem(R.id.echangerProche).isVisible = onglet == Onglet.RADIO
        barre.menu.findItem(R.id.chercher).isVisible = onglet == Onglet.RADIO
        barre.menu.findItem(R.id.viderLaListe).isVisible = !modeRecherche && onglet == Onglet.PODCASTS && podcastOuvert == null && fileOuverte
        // Le mode sélection de la liste de lecture : la barre n'a plus que Retirer, Tout sélectionner, Vider la liste.
        val enSelection = selection != null && !modeRecherche && onglet == Onglet.PODCASTS && podcastOuvert == null && fileOuverte
        if (!enSelection) selection = null
        adaptateur.selection = selection?.toSet()
        val propresALaSelection = setOf(R.id.retirerSelection, R.id.toutSelectionner, R.id.viderLaListe)
        val reglesAuDessus = setOf(R.id.exporter, R.id.exporterOpml, R.id.echangerProche, R.id.chercher, R.id.viderLaListe)
        for (i in 0 until barre.menu.size()) {
            val item = barre.menu.getItem(i)
            when {
                enSelection -> item.isVisible = item.itemId in propresALaSelection
                item.itemId == R.id.retirerSelection || item.itemId == R.id.toutSelectionner -> item.isVisible = false
                item.itemId !in reglesAuDessus -> item.isVisible = true
            }
        }
        if (modeRecherche) {
            retour.isEnabled = true
            barre.navigationIcon = getDrawable(R.drawable.ic_retour)
            barre.logo = null
            titrer(getString(R.string.annuaire), null)
            onglets.visibility = View.GONE
            podcastsPanneau.visibility = View.GONE
            episodesPanneau.visibility = View.GONE
            recherche.visibility = View.VISIBLE
            vide.visibility = View.GONE
            liste.visibility = View.VISIBLE
            adaptateur.montrer(Noeud(getString(R.string.annuaire), emptyList(), resultats), etoiles = true)
            return
        }
        recherche.visibility = View.GONE
        if (onglet == Onglet.PODCASTS) {
            afficherLesPodcasts()
            return
        }
        podcastsPanneau.visibility = View.GONE
        episodesPanneau.visibility = View.GONE
        val noeud = pile.lastOrNull()
        val racine = pile.size <= 1
        retour.isEnabled = !racine
        onglets.visibility = if (racine) View.VISIBLE else View.GONE
        barre.navigationIcon = if (racine) null else getDrawable(R.drawable.ic_retour)
        // À la racine, le logo devant le nom ; dans un dossier, la flèche retour prend sa place.
        barre.logo = if (racine) getDrawable(org.unicornradio.app.lecture.Fetes.logo()) else null
        brancherLeLogo()
        titrer(noeud?.titre ?: getString(R.string.app_name), if (racine) sousTitreDeLaRacine() else null)
        if (noeud == null) {
            videTexte.text = if (apparie) getString(R.string.copie_absente, serveur.nom) else getString(R.string.aucun_fichier)
            videBouton.visibility = if (apparie) View.GONE else View.VISIBLE
            vide.visibility = View.VISIBLE
            liste.visibility = View.GONE
        } else {
            vide.visibility = View.GONE
            liste.visibility = View.VISIBLE
            adaptateur.montrer(noeud)
            liste.scrollToPosition(0)
        }
    }

    // ---- La recherche dans l'annuaire ----

    private fun entrerDansLaRecherche() {
        if (modeRecherche) return
        modeRecherche = true
        afficher()
        if (pays == null) chargerLesFiltres() else rechercheEtat.text = etatDeDepart()
        rechercheNom.requestFocus()
        (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
            .showSoftInput(rechercheNom, InputMethodManager.SHOW_IMPLICIT)
    }

    private fun quitterLaRecherche(sansAfficher: Boolean = false) {
        minuterie.removeCallbacks(lancer)
        generation++
        modeRecherche = false
        (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
            .hideSoftInputFromWindow(rechercheNom.windowToken, 0)
        if (!sansAfficher) afficher()
    }

    /** Les pays et les styles, une fois par vie de l'écran ; le pays du téléphone choisi d'avance. */
    private fun chargerLesFiltres() {
        rechercheEtat.text = getString(R.string.recherche_en_cours)
        lifecycleScope.launch {
            try {
                val (p, e) = withContext(Dispatchers.IO) {
                    // Les styles : ceux d'au moins 50 stations, rangés par ordre alphabétique, comme les pays.
                    Annuaire.pays().sortedBy { it.nom.lowercase(Locale.getDefault()) } to
                        Annuaire.etiquettes().sortedBy { it.nom.lowercase(Locale.getDefault()) }
                }
                // Les langues en plus : sans elles, la recherche marche quand même, la liste reste à « Toutes les langues ».
                val l = withContext(Dispatchers.IO) {
                    try {
                        Annuaire.langues()
                    } catch (ex: Exception) {
                        Log.w(Fichiers.JOURNAL, "annuaire : langues : ${ex.message}")
                        emptyList()
                    }
                }
                pays = p
                etiquettes = e
                langues = l
                rechercheLangue.adapter = ArrayAdapter(
                    this@MainActivity, android.R.layout.simple_spinner_item,
                    listOf(getString(R.string.toutes_les_langues)) + l.map { it.affiche },
                ).apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
                recherchePays.adapter = ArrayAdapter(
                    this@MainActivity, android.R.layout.simple_spinner_item,
                    listOf(getString(R.string.tous_les_pays)) + p.map { it.nom },
                ).apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
                rechercheStyle.adapter = ArrayAdapter(
                    this@MainActivity, android.R.layout.simple_spinner_item,
                    listOf(getString(R.string.tous_les_styles)) + e.map { it.nom },
                ).apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
                val ici = Locale.getDefault().country.uppercase()
                val position = p.indexOfFirst { it.code == ici }
                if (position >= 0) recherchePays.setSelection(position + 1, false)
                rechercheEtat.text = etatDeDepart()
                // Les choix faits avant que les listes arrivent comptent à partir d'ici.
                recherchePays.post { filtresPrets = true; programmerLaRecherche(0) }
            } catch (e: Exception) {
                Log.w(Fichiers.JOURNAL, "annuaire : filtres : ${e.message}")
                rechercheEtat.text = getString(R.string.annuaire_injoignable, e.message)
            }
        }
    }

    private fun etatDeDepart() = getString(R.string.recherche_tapez)

    /**
     * Le micro : la fenêtre de reconnaissance vocale d'Android, dans la
     * langue du téléphone. Elle écoute elle-même : l'application ne demande
     * pas le micro. Sans reconnaissance sur le téléphone, un message.
     */
    private fun ecouterLeNom() {
        val intention = Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL, android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(android.speech.RecognizerIntent.EXTRA_PROMPT, getString(R.string.dire_le_nom))
            .putExtra(android.speech.RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        try {
            direLeNom.launch(intention)
        } catch (e: Exception) {
            Log.w(Fichiers.JOURNAL, "recherche : pas de reconnaissance vocale : ${e.message}")
            Toast.makeText(this, R.string.pas_de_reconnaissance_vocale, Toast.LENGTH_LONG).show()
        }
    }

    private fun paysChoisi(): String? = pays?.getOrNull(recherchePays.selectedItemPosition - 1)?.code

    private fun styleChoisi(): String? = etiquettes?.getOrNull(rechercheStyle.selectedItemPosition - 1)?.nom

    private fun langueChoisie(): String? = langues.getOrNull(rechercheLangue.selectedItemPosition - 1)?.nom

    /** Taper relance au bout de trois cents millisecondes ; un filtre, tout de suite. */
    private fun programmerLaRecherche(delai: Long = 300) {
        if (!modeRecherche) return
        minuterie.removeCallbacks(lancer)
        minuterie.postDelayed(lancer, delai)
    }

    private fun chercher() {
        if (!modeRecherche) return
        val nom = rechercheNom.text.toString().trim()
        val codePays = paysChoisi()
        val style = styleChoisi()
        val langue = langueChoisie()
        val g = ++generation
        if (nom.length < 2 && codePays == null && style == null && langue == null) {
            resultats = emptyList()
            rechercheEtat.text = etatDeDepart()
            montrerLeRangement()
            afficher()
            return
        }
        rechercheEtat.text = getString(R.string.recherche_en_cours)
        lifecycleScope.launch {
            try {
                val trouvees = withContext(Dispatchers.IO) { Doublons.reduire(Annuaire.chercher(nom, codePays, style, langue = langue)) }
                if (g != generation || !modeRecherche) return@launch
                resultats = trouvees
                rechercheEtat.text = if (trouvees.isEmpty()) getString(R.string.recherche_rien)
                else getString(R.string.recherche_nombre, trouvees.size)
                montrerLeRangement()
                afficher()
                liste.scrollToPosition(0)
            } catch (e: Exception) {
                if (g != generation || !modeRecherche) return@launch
                Log.w(Fichiers.JOURNAL, "annuaire : recherche : ${e.message}")
                rechercheEtat.text = getString(R.string.annuaire_injoignable, e.message)
            }
        }
    }

    /** « Ranger les 48 dans… » sous la recherche, tant qu'elle a des résultats. */
    private fun montrerLeRangement() {
        val n = resultats.size
        rechercheRanger.visibility = if (n > 0) View.VISIBLE else View.GONE
        if (n > 0) rechercheRanger.text = resources.getQuantityString(R.plurals.ranger_le_resultat, n, n)
    }

    /**
     * Tout le résultat de la recherche, coché : on décoche ce qu'on ne veut
     * pas, puis « Ranger dans… » mène aux dossiers. Le titre suit le compte.
     */
    private fun cocherLeResultat() {
        val stations = resultats.toList()
        if (stations.isEmpty()) return
        val coches = BooleanArray(stations.size) { true }
        val noms = stations.map { s -> listOfNotNull(s.nom, s.pays?.takeIf { it.isNotBlank() }).joinToString("  ·  ") }.toTypedArray()
        fun titre() = resources.getQuantityString(R.plurals.n_radios_cochees, coches.count { it }, coches.count { it })
        lateinit var fenetre: androidx.appcompat.app.AlertDialog
        fenetre = MaterialAlertDialogBuilder(this)
            .setTitle(titre())
            .setMultiChoiceItems(noms, coches) { _, i, coche ->
                coches[i] = coche
                fenetre.setTitle(titre())
                fenetre.getButton(android.content.DialogInterface.BUTTON_POSITIVE)?.isEnabled = coches.any { it }
            }
            .setPositiveButton(R.string.ranger_dans) { _, _ ->
                rangerPlusieurs(stations.filterIndexed { i, _ -> coches[i] })
            }
            .setNegativeButton(R.string.annuler, null)
            .show()
    }

    /**
     * Les stations choisies dans un dossier : la même liste que pour une
     * seule, grisé le dossier qui les a déjà toutes. Celles déjà là sont
     * passées ; un seul enregistrement, une seule relecture. Apparié, le
     * serveur reçoit le geste qu'il connaît, une station après l'autre.
     */
    private fun rangerPlusieurs(stations: List<Station>) {
        if (stations.isEmpty()) return
        val dossiers = (maListe.charger()?.tousLesDossiers() ?: emptyList()).filter { it.chemin != null }
        val dejaToutes = dossiers.map { d -> stations.all { s -> d.stations.any { it.uuid == s.uuid } } }
        val noms = dossiers.map { it.chemin!!.joinToString(" / ") } + getString(R.string.nouveau_dossier)
        val liste = object : ArrayAdapter<String>(this, android.R.layout.select_dialog_item, noms) {
            override fun areAllItemsEnabled() = false
            override fun isEnabled(position: Int) = !(dejaToutes.getOrNull(position) ?: false)
            override fun getView(position: Int, convertView: View?, parent: android.view.ViewGroup): View =
                super.getView(position, convertView, parent).apply { alpha = if (isEnabled(position)) 1f else 0.38f }
        }
        val ranger = { chemin: List<String> ->
            val dedans = dossiers.firstOrNull { it.chemin == chemin }?.stations?.map { it.uuid }?.toSet() ?: emptySet()
            val nouvelles = stations.filter { it.uuid !in dedans }.distinctBy { it.uuid }
            agir(
                message = resources.getQuantityString(R.plurals.radios_rangees, nouvelles.size, nouvelles.size, chemin.last()),
                surJournal = { j -> nouvelles.forEach { j.dossierAjouter(chemin, it) } },
            ) { it.ajouterAuDossier(chemin, nouvelles) }
        }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.ranger_dans)
            .setAdapter(liste) { _, i ->
                if (i < dossiers.size) ranger(dossiers[i].chemin!!)
                else demanderUnNom(R.string.nouveau_dossier) { nom -> ranger(listOf(nom)) }
            }
            .setNegativeButton(R.string.annuler, null)
            .show()
    }

    // ---- Les gestes sur ma liste ----

    /**
     * Un geste : appliqué à ma liste sur place, noté au journal si on est
     * apparié, l'écran relu, et le serveur prévenu dans la foulée s'il répond.
     */
    private fun agir(message: String? = null, apres: (() -> Unit)? = null, surJournal: (Journal) -> Unit, surListe: (MesRadios) -> Unit) {
        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                surListe(maListe)
                if (serveur.apparie) surJournal(journal)
            }
            if (message != null) Toast.makeText(this@MainActivity, message, Toast.LENGTH_SHORT).show()
            apres?.invoke()
            charger()
            if (serveur.apparie) tirer()
        }
    }

    /** Le noeud où l'on est, s'il est à moi : « Mes favoris » ou un de mes dossiers. */
    private val noeudAMoi: Noeud?
        get() = if (modeRecherche) null else pile.lastOrNull()?.takeIf { it.mien }

    /** L'étoile : la station entre dans « Mes favoris » ou en sort ; la racine suit. */
    private fun etoiler(station: Station) {
        val etait = maListe.estFavorite(station.uuid)
        agir(
            message = getString(if (etait) R.string.favori_retire else R.string.favori_ajoute, station.nom),
            apres = { adaptateur.rafraichir(station) },
            surJournal = { if (etait) it.favoriRetirer(station.uuid) else it.favoriAjouter(station) },
        ) { if (etait) it.retirerFavori(station.uuid) else it.ajouterFavori(station) }
    }

    /**
     * L'appui long sur une station : les favoris, le rangement, dans ma liste
     * le retrait et l'ordre, le site et l'adresse du flux. Depuis la ligne
     * de lecture, le dossier affiché n'a rien à voir : ni déplacer, ni
     * retirer, ni l'ordre.
     */
    private fun menuStation(station: Station, depuisLaLecture: Boolean = false): Boolean {
        val ici = if (depuisLaLecture) null else noeudAMoi
        val dossier = ici?.chemin
        val favorite = maListe.estFavorite(station.uuid)
        val actions = ArrayList<Pair<String, () -> Unit>>()
        // Depuis la ligne du lecteur : le morceau qui joue en tête, le chercher s'il est annoncé, l'identifier avec Shazam (079).
        if (depuisLaLecture) {
            val c = controleur
            val titre = c?.mediaMetadata?.title?.toString()?.takeIf { it.isNotBlank() && it != station.nom && c.currentMediaItem?.mediaId == station.uuid }
            if (titre != null) actions += getString(R.string.chercher_le_titre) to { menuDuTitre(titre, retirer = null, ensuite = {}) }
            if (org.unicornradio.app.lecture.Shazam.installe(this)) {
                actions += getString(R.string.identifier_shazam) to { org.unicornradio.app.lecture.Shazam.identifier(this) }
            }
        }
        // L'enregistrement de la station, tout de suite (correctif 080) ; ou son arrêt.
        if (org.unicornradio.app.enregistrement.ServiceEnregistrement.enregistre(station.uuid)) {
            actions += getString(R.string.arreter_l_enregistrement) to {
                org.unicornradio.app.enregistrement.ServiceEnregistrement.arreter(this, station.uuid)
            }
        } else {
            actions += getString(R.string.enregistrer) to { enregistrerMaintenant(station) }
        }
        actions += getString(if (favorite) R.string.retirer_des_favoris else R.string.ajouter_aux_favoris) to { etoiler(station) }
        actions += getString(R.string.ranger_dans) to {
            choisirUnDossier(R.string.ranger_dans, station) { chemin ->
                agir(
                    message = getString(R.string.rangee_dans, chemin.last(), station.nom),
                    surJournal = { it.dossierAjouter(chemin, station) },
                ) { it.ajouterAuDossier(chemin, station) }
            }
        }
        if (dossier != null) {
            actions += getString(R.string.deplacer_vers) to {
                choisirUnDossier(R.string.deplacer_vers, station) { vers ->
                    agir(
                        message = getString(R.string.rangee_dans, vers.last(), station.nom),
                        surJournal = { it.dossierDeplacer(dossier, station.uuid, vers) },
                    ) { it.deplacer(dossier, station.uuid, vers) }
                }
            }
            actions += getString(R.string.retirer_du_dossier) to {
                agir(surJournal = { it.dossierRetirer(dossier, station.uuid) }) { it.retirerDuDossier(dossier, station.uuid) }
            }
        }
        if (ici != null && (ici.mesFavoris || dossier != null)) {
            val i = ici.stations.indexOfFirst { it.uuid == station.uuid }
            if (i > 0) actions += getString(R.string.monter) to { decaler(ici, i, i - 1) }
            if (i in 0 until ici.stations.size - 1) actions += getString(R.string.descendre) to { decaler(ici, i, i + 1) }
        }
        // Le site de la station, et l'adresse de son flux pour l'écouter ailleurs ou la donner, comme sur le bureau.
        station.page?.takeIf { it.isNotBlank() }?.let { page -> actions += getString(R.string.ouvrir_le_site) to { ouvrirLaPage(page) } }
        actions += getString(R.string.copier_l_adresse) to { copier(station.url) }
        // Les styles que la station s'est donnés dans l'annuaire : de quoi comprendre pourquoi elle sort d'une recherche.
        val styles = station.etiquettes?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() }?.distinct().orEmpty()
        if (styles.isNotEmpty()) actions += getString(R.string.styles_declares) to {
            MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.styles_de, station.nom))
                .setMessage(styles.joinToString("\n"))
                .setPositiveButton(android.R.string.ok, null)
                .show()
        }
        // Une station de mes listes que l'annuaire a refaite : la retrouver par son nom et choisir laquelle c'est.
        if (ici != null && (ici.mesFavoris || dossier != null)) actions += getString(R.string.retrouver_dans_l_annuaire) to { retrouver(station) }
        MaterialAlertDialogBuilder(this)
            .setTitle(station.nom)
            .setItems(actions.map { it.first }.toTypedArray()) { _, i -> actions[i].second() }
            .show()
        return true
    }

    /**
     * Les stations de l'annuaire qui portent ce nom, l'exact d'abord, chacune
     * avec son pays, son codec et son débit pour les distinguer ; celle qu'on
     * choisit remplace la fiche partout, favoris et dossiers.
     */
    private fun retrouver(station: Station) {
        lifecycleScope.launch {
            val candidates = try {
                withContext(Dispatchers.IO) { Retrouver.candidates(station.nom) }
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, getString(R.string.annuaire_injoignable, e.message), Toast.LENGTH_LONG).show()
                return@launch
            }
            if (candidates.isEmpty()) {
                Toast.makeText(this@MainActivity, getString(R.string.retrouver_rien, station.nom), Toast.LENGTH_LONG).show()
                return@launch
            }
            val lignes = candidates.map { c ->
                val details = listOfNotNull(c.pays ?: c.paysCode, c.codec?.let { k -> c.debit?.let { "$k $it kb/s" } ?: k })
                (if (c.uuid == station.uuid) "✓ " else "") + c.nom + if (details.isEmpty()) "" else "\n" + details.joinToString(" · ")
            }
            MaterialAlertDialogBuilder(this@MainActivity)
                .setTitle(getString(R.string.retrouver_titre, station.nom))
                .setItems(lignes.toTypedArray()) { _, i -> remplacer(station, candidates[i]) }
                .setNegativeButton(android.R.string.cancel, null)
                .show()
        }
    }

    /** La nouvelle fiche à la place de l'ancienne partout ; si c'est la station en cours, la lecture repart avec elle. */
    private fun remplacer(ancienne: Station, nouvelle: Station) {
        lifecycleScope.launch {
            withContext(Dispatchers.IO) { Retrouver.appliquer(this@MainActivity, ancienne.uuid, nouvelle) }
            Toast.makeText(this@MainActivity, getString(R.string.station_remplacee, ancienne.nom, nouvelle.nom), Toast.LENGTH_LONG).show()
            val c = controleur ?: return@launch
            val i = (0 until c.mediaItemCount).firstOrNull { c.getMediaItemAt(it).mediaId == ancienne.uuid } ?: return@launch
            c.replaceMediaItem(i, nouvelle.versElement())
            if (i == c.currentMediaItemIndex) {
                c.prepare()
                c.play()
            }
        }
    }

    /**
     * « Invitation QRCode » : l'adresse de la dernière version, en QR code à
     * faire scanner par quelqu'un qu'on croise, sur fond blanc pour se lire
     * en thème sombre aussi ; « Envoyer le lien » pour qui n'est pas en face.
     */
    private fun montrerLInvitation() {
        val adresse = "https://github.com/Lestat2Lioncourt/unicorn-radio/releases/latest"
        val cote = (resources.displayMetrics.density * 260).toInt()
        val code = try {
            com.journeyapps.barcodescanner.BarcodeEncoder().encodeBitmap(adresse, com.google.zxing.BarcodeFormat.QR_CODE, cote, cote)
        } catch (e: Exception) {
            Log.w(Fichiers.JOURNAL, "invitation : QR code impossible : ${e.message}")
            null
        }
        val marge = (resources.displayMetrics.density * 16).toInt()
        val image = ImageView(this).apply {
            setImageBitmap(code)
            setPadding(marge, marge, marge, 0)
            adjustViewBounds = true
        }
        val cadre = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            addView(image)
            addView(ligneDesTelechargements())
        }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.invitation_qrcode)
            .setMessage(getString(R.string.invitation_texte, adresse))
            .setView(cadre)
            .setNegativeButton(R.string.invitation_fermer, null)
            .setPositiveButton(R.string.envoyer_le_lien) { _, _ ->
                val envoi = Intent(Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, getString(R.string.invitation_message, adresse))
                startActivity(Intent.createChooser(envoi, getString(R.string.envoyer_le_lien)))
            }
            .show()
    }

    /**
     * « Déjà téléchargée N fois » : une ligne cachée, montrée quand GitHub a
     * donné le total ; sans réseau, elle reste cachée. Pour l'invitation et « À propos ».
     */
    private fun ligneDesTelechargements(): TextView {
        val marge = (resources.displayMetrics.density * 16).toInt()
        val compte = TextView(this).apply {
            gravity = android.view.Gravity.CENTER
            setPadding(marge, marge / 2, marge, 0)
            visibility = View.GONE
        }
        lifecycleScope.launch {
            val total = withContext(Dispatchers.IO) {
                try { org.unicornradio.app.miseajour.MiseAJour(this@MainActivity).telechargements() } catch (e: Exception) { null }
            }
            if (total != null && total > 0) {
                compte.text = resources.getQuantityString(R.plurals.invitation_telechargements, total, total)
                compte.visibility = View.VISIBLE
            }
        }
        return compte
    }

    // ---- Un plantage ----

    /** Le plantage de la fois d'avant, s'il y en a eu un : montré une fois, à copier ou envoyer. */
    private fun montrerLePlantage() {
        val trace = Plantages.prendre(this) ?: return
        val marge = (resources.displayMetrics.density * 20).toInt()
        val texte = TextView(this).apply {
            text = trace
            textSize = 11f
            typeface = android.graphics.Typeface.MONOSPACE
            setTextIsSelectable(true)
            setPadding(marge, marge / 2, marge, 0)
        }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.plantage_titre)
            .setMessage(R.string.plantage_explication)
            .setView(android.widget.ScrollView(this).apply { addView(texte) })
            .setNegativeButton(R.string.invitation_fermer, null)
            .setNeutralButton(R.string.plantage_copier) { _, _ -> copier(trace) }
            .setPositiveButton(R.string.plantage_envoyer) { _, _ ->
                val envoi = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, trace)
                startActivity(Intent.createChooser(envoi, getString(R.string.plantage_envoyer)))
            }
            .show()
    }

    // ---- Les réveils et les comptes à rebours ----

    private val reveil = org.unicornradio.app.lecture.Reveil

    /** La sonnerie choisie dans le sélecteur d'Android, rendue à qui l'attend. */
    private var apresLaSonnerie: ((org.unicornradio.app.lecture.Reveil.Son) -> Unit)? = null
    private val choisirUneSonnerie = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { resultat ->
        val suite = apresLaSonnerie
        apresLaSonnerie = null
        @Suppress("DEPRECATION")
        val uri = resultat.data?.getParcelableExtra<Uri>(android.media.RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
        if (resultat.resultCode != RESULT_OK || uri == null || suite == null) return@registerForActivityResult
        val titre = try { android.media.RingtoneManager.getRingtone(this, uri)?.getTitle(this) } catch (e: Exception) { null }
            ?: getString(R.string.sonnerie)
        suite(org.unicornradio.app.lecture.Reveil.Son.Sonnerie(uri.toString(), titre))
    }

    /**
     * Une ligne de liste : un titre (en italique pour un sans-nom), un
     * détail, un interrupteur ou non. Un appui sur le texte ferme la liste
     * et fait `surAppui` ; l'interrupteur fait `surBascule` et la liste se
     * relit, sans se fermer.
     */
    private class Ligne(
        val titre: String,
        val detail: String? = null,
        val italique: Boolean = false,
        val coche: Boolean? = null,
        val surAppui: (() -> Unit)? = null,
        val surBascule: ((Boolean) -> Unit)? = null,
    )

    /**
     * Une fenêtre de lignes (`ligne_alarme`), relues après chaque bascule,
     * et chaque seconde si `chaqueSeconde` (le temps qui reste d'un compte à
     * rebours). `lignes` rend `null` quand il n'y a plus rien à montrer : la
     * fenêtre se ferme.
     */
    private fun fenetreDeLignes(titre: String, chaqueSeconde: Boolean, fermer: () -> Unit, lignes: () -> List<Ligne>?) {
        var dialogue: androidx.appcompat.app.AlertDialog? = null
        val adaptateurDesLignes = object : android.widget.BaseAdapter() {
            var contenu = lignes() ?: emptyList()
            fun relire() {
                val l = lignes()
                if (l == null) { dialogue?.dismiss(); return }
                contenu = l
                notifyDataSetChanged()
            }
            override fun getCount() = contenu.size
            override fun getItem(i: Int) = contenu[i]
            override fun getItemId(i: Int) = i.toLong()
            override fun getView(i: Int, ancienne: View?, parent: ViewGroup): View {
                val v = ancienne ?: layoutInflater.inflate(R.layout.ligne_alarme, parent, false)
                val l = contenu[i]
                v.findViewById<TextView>(R.id.alarmeNom).apply {
                    text = l.titre
                    setTypeface(null, if (l.italique) android.graphics.Typeface.ITALIC else android.graphics.Typeface.NORMAL)
                }
                v.findViewById<TextView>(R.id.alarmeDetail).apply {
                    text = l.detail
                    visibility = if (l.detail.isNullOrEmpty()) View.GONE else View.VISIBLE
                }
                val interrupteur = v.findViewById<com.google.android.material.materialswitch.MaterialSwitch>(R.id.alarmeInterrupteur)
                interrupteur.setOnCheckedChangeListener(null)
                interrupteur.visibility = if (l.coche == null) View.GONE else View.VISIBLE
                interrupteur.isChecked = l.coche == true
                interrupteur.setOnCheckedChangeListener { _, oui -> l.surBascule?.invoke(oui); relire() }
                val textes = v.findViewById<View>(R.id.alarmeTextes)
                if (l.surAppui != null) {
                    textes.isClickable = true
                    textes.setOnClickListener { dialogue?.dismiss(); l.surAppui.invoke() }
                } else if (l.coche != null) {
                    // Sans réglage à ouvrir, un appui sur le texte bascule l'interrupteur.
                    textes.setOnClickListener { interrupteur.toggle() }
                } else {
                    textes.setOnClickListener(null)
                    textes.isClickable = false
                }
                return v
            }
        }
        val tic = object : Runnable {
            override fun run() {
                adaptateurDesLignes.relire()
                minuterie.postDelayed(this, 1_000)
            }
        }
        dialogue = MaterialAlertDialogBuilder(this)
            .setTitle(titre)
            .setAdapter(adaptateurDesLignes, null)
            .setNegativeButton(R.string.invitation_fermer) { _, _ -> fermer() }
            .setOnDismissListener { minuterie.removeCallbacks(tic) }
            .show()
        if (chaqueSeconde) minuterie.postDelayed(tic, 1_000)
    }

    /**
     * « Réveil radio… » ou « Compte à rebours… » : la liste, chacun son nom
     * et son détail (un appui : ses réglages) et son interrupteur (en
     * marche ou arrêté, lancé ou annulé) ; « ＋ Nouveau… » en dernier. Pour
     * les comptes à rebours, le temps qui reste, chaque seconde.
     */
    private fun montrerLesAlarmes(genre: org.unicornradio.app.lecture.Reveil.Genre) {
        if (!reveil.peutProgrammer(this)) {
            demanderLaPermissionDuReveil()
            return
        }
        val compte = genre == org.unicornradio.app.lecture.Reveil.Genre.COMPTE
        fenetreDeLignes(getString(if (compte) R.string.comptes_titre else R.string.reveils_titre), chaqueSeconde = compte, fermer = {}) {
            // Une mise à jour d'Android peut retirer l'autorisation en silence : on le dit, tant qu'elle manque.
            val avertissement = if (pleinEcranRefuse()) {
                listOf(Ligne(getString(R.string.plein_ecran_retire), getString(R.string.plein_ecran_retire_detail), surAppui = { ouvrirLeReglageDuPleinEcran() }))
            } else {
                emptyList()
            }
            avertissement + reveil.alarmes(this, genre).map { a ->
                Ligne(
                    titre = a.nom ?: getString(R.string.sans_nom),
                    detail = detailDe(a),
                    italique = a.nom == null,
                    coche = a.actif,
                    surAppui = { reglerLAlarme(a.id) },
                    surBascule = { oui ->
                        val quand = reveil.basculer(this, a.id, oui)
                        if (oui) direLaProgrammation(a, quand)
                    },
                )
            } + Ligne(getString(if (compte) R.string.compte_nouveau else R.string.reveil_nouveau), surAppui = { nouvelleAlarme(genre) })
        }
    }

    /** « 07:00 · lun. – ven. · FIP », « 20 min · FIP · fin à 14:32 · reste 12:34 ». */
    private fun detailDe(a: org.unicornradio.app.lecture.Reveil.Alarme): String {
        val morceaux = ArrayList<String>()
        if (a.genre == org.unicornradio.app.lecture.Reveil.Genre.COMPTE) {
            morceaux += reveil.dureeTexte(a.minutes)
            morceaux += reveil.sonTexte(a.son)
            if (a.actif && a.fin > System.currentTimeMillis()) {
                morceaux += getString(R.string.compte_detail_fin, heureDe(a.fin))
                morceaux += getString(R.string.compte_detail_reste, resteTexte(a.fin - System.currentTimeMillis()))
            }
        } else {
            morceaux += reveil.heureTexte(a.heure, a.minute)
            morceaux += reveil.joursTexte(this, a.jours, getString(R.string.reveil_une_fois), a.siFerie)
            morceaux += reveil.sonTexte(a.son)
        }
        return morceaux.joinToString(" · ")
    }

    /** « 12:34 », « 1:02:03 ». */
    private fun resteTexte(ms: Long): String {
        val s = (ms / 1000).coerceAtLeast(0)
        return if (s >= 3600) String.format(java.util.Locale.ROOT, "%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60)
        else String.format(java.util.Locale.ROOT, "%d:%02d", s / 60, s % 60)
    }

    private fun demanderLaPermissionDuReveil() {
        Toast.makeText(this, R.string.reveil_permission, Toast.LENGTH_LONG).show()
        try {
            startActivity(Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:$packageName")))
        } catch (e: Exception) {
            Log.w(Fichiers.JOURNAL, "réveil : réglage d'Android introuvable : ${e.message}")
        }
    }

    // ---- Les autorisations du réveil, du compte à rebours et des notifications (083) ----

    /** Vrai le temps d'un réglage ouvert depuis « Autorisations » : au retour, la liste revient. */
    private var autorisationsAuRetour = false

    /** Ce que fait « Fermer » de la liste des autorisations : rien, ou revenir aux alarmes après la première. */
    private var fermerLesAutorisations: () -> Unit = {}

    /**
     * Une ligne par autorisation dont le réveil, le compte à rebours et les
     * notifications ont besoin, avec son état quand Android le laisse lire,
     * « à vérifier » sinon ; un appui ouvre le bon réglage, et la liste
     * revient au retour, relue. Ouverte d'elle-même après la première alarme
     * programmée depuis l'installation, puis par Configuration ›
     * Autorisations. Remplace la fenêtre du plein écran qui s'ouvrait seule.
     */
    private fun montrerLesAutorisations(fermer: () -> Unit = {}) {
        fermerLesAutorisations = fermer
        fun ouvrir(reglage: () -> Unit): () -> Unit = {
            autorisationsAuRetour = true
            retourDuReglage = true
            reglage()
        }
        fun etat(ok: Boolean?) = getString(
            when (ok) {
                true -> R.string.autorisation_ok
                false -> R.string.autorisation_manque
                null -> R.string.autorisation_a_verifier
            },
        )
        fenetreDeLignes(getString(R.string.autorisations_titre), chaqueSeconde = false, fermer = { fermerLesAutorisations() }) {
            val lignes = ArrayList<Ligne>()
            lignes += Ligne(getString(R.string.autorisations_intro))
            val notifications = androidx.core.app.NotificationManagerCompat.from(this).areNotificationsEnabled()
            lignes += Ligne(getString(R.string.autorisation_notifications), etat(notifications), surAppui = ouvrir { ouvrirLesNotifications(null) })
            val canal = getSystemService(android.app.NotificationManager::class.java)
                ?.getNotificationChannel(org.unicornradio.app.lecture.CANAL_SONNERIE)
            // Pas encore créé (il l'est à la première sonnerie) : il le sera ouvert.
            val canalOuvert = canal == null || canal.importance != android.app.NotificationManager.IMPORTANCE_NONE
            lignes += Ligne(
                getString(R.string.autorisation_canal_sonnerie), etat(notifications && canalOuvert),
                surAppui = ouvrir { ouvrirLesNotifications(canal?.id) },
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                lignes += Ligne(
                    getString(R.string.autorisation_alarmes_exactes), etat(reveil.peutProgrammer(this)),
                    surAppui = ouvrir { ouvrirLeReglage(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM) },
                )
            }
            if (Build.VERSION.SDK_INT >= 34) {
                lignes += Ligne(getString(R.string.autorisation_plein_ecran), etat(!pleinEcranRefuse()), surAppui = ouvrir { ouvrirLeReglageDuPleinEcran() })
            }
            val batterie = getSystemService(android.os.PowerManager::class.java)?.isIgnoringBatteryOptimizations(packageName)
            lignes += Ligne(
                getString(R.string.autorisation_batterie), etat(batterie),
                surAppui = ouvrir { ouvrirLeReglage(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS) },
            )
            if (Build.MANUFACTURER.equals("Xiaomi", ignoreCase = true)) {
                lignes += Ligne(getString(R.string.autorisation_demarrage), etat(null), surAppui = ouvrir { ouvrirLeDemarrageAutomatique() })
                lignes += Ligne(getString(R.string.autorisation_xiaomi), getString(R.string.autorisation_xiaomi_detail), surAppui = ouvrir { ouvrirLesAutorisationsXiaomi() })
            }
            lignes
        }
    }

    /** Les notifications de l'application, ou celles d'un de ses canaux. */
    private fun ouvrirLesNotifications(canal: String?) {
        val intention = if (canal != null) {
            Intent(android.provider.Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
                .putExtra(android.provider.Settings.EXTRA_CHANNEL_ID, canal)
        } else {
            Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        }.putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, packageName)
        try {
            startActivity(intention)
        } catch (e: Exception) {
            Log.w(Fichiers.JOURNAL, "autorisations : réglage des notifications introuvable : ${e.message}")
            ouvrirLeReglage(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        }
    }

    /** Un réglage d'Android pour l'application, ou à défaut sa page dans les paramètres. */
    private fun ouvrirLeReglage(action: String) {
        try {
            startActivity(Intent(action, Uri.parse("package:$packageName")))
        } catch (e: Exception) {
            Log.w(Fichiers.JOURNAL, "autorisations : réglage $action introuvable : ${e.message}")
            try {
                startActivity(Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
            } catch (e2: Exception) {
                Log.w(Fichiers.JOURNAL, "autorisations : page de l'application introuvable : ${e2.message}")
            }
        }
    }

    /** Les autres autorisations de Xiaomi (fenêtres en arrière-plan, écran de verrouillage), ou la page de l'application. */
    private fun ouvrirLesAutorisationsXiaomi() {
        val xiaomi = Intent("miui.intent.action.APP_PERM_EDITOR")
            .setClassName("com.miui.securitycenter", "com.miui.permcenter.permissions.PermissionsEditorActivity")
            .putExtra("extra_pkgname", packageName)
        try {
            startActivity(xiaomi)
        } catch (e: Exception) {
            Log.w(Fichiers.JOURNAL, "autorisations : page Xiaomi introuvable : ${e.message}")
            ouvrirLeReglage(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        }
    }

    /** Android 14 et après : l'écran ne s'allumera pas à l'heure du réveil. */
    private fun pleinEcranRefuse(): Boolean = org.unicornradio.app.lecture.Annonces.pleinEcranRefuse(this)

    /**
     * Le téléphone a redémarré sans prévenir l'application : ses réveils ne
     * sonnaient plus jusqu'à cette ouverture (ils viennent d'être
     * reprogrammés). On le dit, une fois par démarrage, avec le chemin du
     * démarrage automatique de Xiaomi, ou à défaut la page de l'application.
     */
    private fun avertirDuDemarrage(): Boolean {
        if (!reveil.demarrageManque(this)) return false
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.redemarrage_titre)
            .setMessage(R.string.redemarrage_message)
            .setPositiveButton(R.string.redemarrage_autoriser) { _, _ -> ouvrirLeDemarrageAutomatique() }
            .setNegativeButton(R.string.pas_maintenant, null)
            .show()
        return true
    }

    private fun ouvrirLeDemarrageAutomatique() {
        retourDuReglage = true
        val xiaomi = Intent().setComponent(ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity"))
        try {
            startActivity(xiaomi)
        } catch (e: Exception) {
            Log.w(Fichiers.JOURNAL, "réveil : page du démarrage automatique introuvable : ${e.message}")
            try {
                startActivity(Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
            } catch (e2: Exception) {
                Log.w(Fichiers.JOURNAL, "réveil : page de l'application introuvable : ${e2.message}")
            }
        }
    }

    private var avertissementDuPleinEcran: androidx.appcompat.app.AlertDialog? = null
    private var retourDuReglage = false

    /**
     * À chaque ouverture : une alarme en marche et l'autorisation du plein
     * écran partie, on le dit, jusqu'à ce qu'elle revienne. Une mise à jour
     * de l'application l'enlève sur certains téléphones (HyperOS), et
     * HyperOS empêche aussi l'application de démarrer pour le dire juste
     * après (068). Pas au retour du réglage : on vient d'y aller.
     */
    private fun avertirDuPleinEcran() {
        if (retourDuReglage) { retourDuReglage = false; return }
        if (avertissementDuPleinEcran?.isShowing == true) return
        if (!pleinEcranRefuse()) return
        if (reveil.alarmes(this).none { it.actif }) return
        avertissementDuPleinEcran = MaterialAlertDialogBuilder(this)
            .setTitle(R.string.plein_ecran_retire)
            .setMessage(R.string.plein_ecran_ouverture)
            .setPositiveButton(R.string.plein_ecran_autoriser) { _, _ -> ouvrirLeReglageDuPleinEcran() }
            .setNegativeButton(R.string.pas_maintenant, null)
            .show()
    }

    /**
     * Le réglage du plein écran de l'application. Certains téléphones
     * (HyperOS) l'ont retiré de leurs menus mais l'ouvrent encore ainsi ;
     * à défaut, la page de l'application dans les paramètres.
     */
    private fun ouvrirLeReglageDuPleinEcran() {
        retourDuReglage = true
        try {
            startActivity(Intent(android.provider.Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, Uri.parse("package:$packageName")))
        } catch (e: Exception) {
            Log.w(Fichiers.JOURNAL, "réveil : réglage du plein écran introuvable : ${e.message}")
            try {
                startActivity(Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
            } catch (e2: Exception) {
                Log.w(Fichiers.JOURNAL, "réveil : page de l'application introuvable : ${e2.message}")
            }
        }
    }

    /** Une notification d'alarme programmée touchée : la liste qui va avec, une fois. */
    private fun ouvrirLesAlarmes(intention: Intent?) {
        val genre = intention?.getStringExtra(org.unicornradio.app.lecture.Annonces.OUVRIR) ?: return
        intention.removeExtra(org.unicornradio.app.lecture.Annonces.OUVRIR)
        montrerLesAlarmes(
            if (genre == org.unicornradio.app.lecture.Reveil.Genre.COMPTE.name) org.unicornradio.app.lecture.Reveil.Genre.COMPTE
            else org.unicornradio.app.lecture.Reveil.Genre.REVEIL,
        )
    }

    /** « 14:32 », au format du téléphone. */
    private fun heureDe(quand: Long): String = android.text.format.DateFormat.getTimeFormat(this).format(java.util.Date(quand))

    /** Ce qui est programmé, dit en un message. */
    private fun direLaProgrammation(a: org.unicornradio.app.lecture.Reveil.Alarme, quand: Long?) {
        val texte = when {
            quand == null -> getString(R.string.reveil_permission)
            a.genre == org.unicornradio.app.lecture.Reveil.Genre.COMPTE ->
                getString(R.string.compte_lance, a.nom ?: getString(R.string.compte_a_rebours), heureDe(quand))
            else -> getString(
                R.string.reveil_programme,
                android.text.format.DateUtils.formatDateTime(
                    this, quand,
                    android.text.format.DateUtils.FORMAT_SHOW_WEEKDAY or android.text.format.DateUtils.FORMAT_SHOW_DATE or android.text.format.DateUtils.FORMAT_SHOW_TIME,
                ),
            )
        }
        Toast.makeText(this, texte, Toast.LENGTH_LONG).show()
    }

    // ---- Une alarme : la créer, la régler ----

    /**
     * Une nouvelle alarme : le nom (vide, elle sert une fois), puis l'heure
     * et, nommée, les jours, ou la durée ; puis le son. Enregistrée en
     * marche, ou lancée.
     */
    private fun nouvelleAlarme(genre: org.unicornradio.app.lecture.Reveil.Genre) {
        val compte = genre == org.unicornradio.app.lecture.Reveil.Genre.COMPTE
        demanderLeNom(null) { nom ->
            val base = org.unicornradio.app.lecture.Reveil.Alarme(
                id = 0, genre = genre, nom = nom,
                jours = if (nom == null) emptySet() else reveil.JOURS.take(5).toSet(),
                son = reveil.dernierSon(this) ?: sonParDefaut(),
                secours = reveil.dernierSecours(this),
            )
            val finir = { a: org.unicornradio.app.lecture.Reveil.Alarme ->
                choisirLeSon(a.son) { son ->
                    val pret = a.copy(id = reveil.nouvelId(this), son = son, actif = false)
                    reveil.garder(this, pret)
                    direLaProgrammation(pret, reveil.basculer(this, pret.id, true))
                    // La première alarme depuis l'installation : tout ce dont elle a besoin, en une liste.
                    val p = getSharedPreferences("reveil", MODE_PRIVATE)
                    if (!p.getBoolean("autorisations_proposees", false)) {
                        p.edit().putBoolean("autorisations_proposees", true).apply()
                        montrerLesAutorisations { montrerLesAlarmes(genre) }
                    } else {
                        montrerLesAlarmes(genre)
                    }
                }
            }
            if (compte) {
                choisirLaDuree(base.minutes) { minutes -> finir(base.copy(minutes = minutes)) }
            } else {
                choisirLHeure(base.heure, base.minute) { h, m ->
                    val avecLHeure = base.copy(heure = h, minute = m)
                    if (nom == null) finir(avecLHeure) else choisirLesJours(avecLHeure.jours) { jours -> finir(avecLHeure.copy(jours = jours)) }
                }
            }
        }
    }

    /** La sonnerie du réveil d'Android, quand rien d'autre n'a encore été choisi. */
    private fun sonParDefaut(): org.unicornradio.app.lecture.Reveil.Son {
        toutesMesStations().firstOrNull()?.let { return org.unicornradio.app.lecture.Reveil.Son.DeStation(it) }
        val uri = android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_ALARM)
        return org.unicornradio.app.lecture.Reveil.Son.Sonnerie(uri.toString(), getString(R.string.sonnerie))
    }

    /**
     * Les réglages d'une alarme : en marche (lancé, avec le temps qui reste)
     * et le volume progressif par un interrupteur ; le nom, l'heure ou la
     * durée, les jours, le son d'un appui, la fenêtre revenant à jour ;
     * « Fermer », la liste des alarmes.
     */
    private fun reglerLAlarme(id: Int) {
        val premiere = reveil.alarme(this, id) ?: return
        val compte = premiere.genre == org.unicornradio.app.lecture.Reveil.Genre.COMPTE
        val modifier = { nouvelle: org.unicornradio.app.lecture.Reveil.Alarme ->
            val quand = reveil.garder(this, nouvelle)
            if (nouvelle.actif) direLaProgrammation(nouvelle, quand)
            reglerLAlarme(id)
        }
        fenetreDeLignes(premiere.nom ?: getString(R.string.sans_nom), chaqueSeconde = compte, fermer = { montrerLesAlarmes(premiere.genre) }) {
            val a = reveil.alarme(this, id) ?: return@fenetreDeLignes null
            val lignes = ArrayList<Ligne>()
            lignes += Ligne(
                titre = getString(if (compte) R.string.ligne_lance else R.string.ligne_en_marche),
                detail = if (compte && a.actif && a.fin > System.currentTimeMillis()) {
                    getString(R.string.compte_detail_fin, heureDe(a.fin)) + " · " + getString(R.string.compte_detail_reste, resteTexte(a.fin - System.currentTimeMillis()))
                } else null,
                coche = a.actif,
                surBascule = { oui ->
                    val quand = reveil.basculer(this, id, oui)
                    if (oui) direLaProgrammation(a, quand)
                },
            )
            lignes += Ligne(getString(R.string.ligne_nom), a.nom ?: getString(R.string.sans_nom), surAppui = {
                demanderLeNom(a.nom, annuler = { reglerLAlarme(id) }) { nom -> modifier(a.copy(nom = nom)) }
            })
            if (compte) {
                lignes += Ligne(getString(R.string.ligne_duree), reveil.dureeTexte(a.minutes), surAppui = {
                    // Une durée changée relance le compte s'il tournait : sa fin suit.
                    choisirLaDuree(a.minutes, annuler = { reglerLAlarme(id) }) { minutes ->
                        modifier(a.copy(minutes = minutes, fin = if (a.actif) System.currentTimeMillis() + minutes * 60_000L else 0L))
                    }
                })
            } else {
                lignes += Ligne(getString(R.string.ligne_heure), reveil.heureTexte(a.heure, a.minute), surAppui = {
                    choisirLHeure(a.heure, a.minute, annuler = { reglerLAlarme(id) }) { h, m -> modifier(a.copy(heure = h, minute = m, actif = true, saute = 0L)) }
                })
                if (a.nom != null) {
                    lignes += Ligne(getString(R.string.ligne_jours), reveil.joursTexte(this, a.jours, getString(R.string.reveil_une_fois)), surAppui = {
                        choisirLesJours(a.jours, annuler = { reglerLAlarme(id) }) { jours -> modifier(a.copy(jours = jours, saute = 0L)) }
                    })
                    // Une alarme d'une fois sonne à sa date : la question ne se pose qu'avec des jours.
                    if (a.jours.isNotEmpty()) {
                        lignes += Ligne(getString(R.string.ligne_si_ferie), reveil.siFerieTexte(this, a.siFerie), surAppui = {
                            choisirSiFerie(a.siFerie, annuler = { reglerLAlarme(id) }) { s -> modifier(a.copy(siFerie = s, saute = 0L)) }
                        })
                    }
                }
            }
            lignes += Ligne(getString(R.string.ligne_son), reveil.sonTexte(a.son), surAppui = {
                choisirLeSon(a.son, annuler = { reglerLAlarme(id) }) { son -> modifier(a.copy(son = son)) }
            })
            // La radio de secours n'a de sens qu'avec une station : une sonnerie ne tombe pas.
            if (a.son is org.unicornradio.app.lecture.Reveil.Son.DeStation) {
                lignes += Ligne(getString(R.string.ligne_secours), a.secours?.nom ?: getString(R.string.secours_aucune), surAppui = {
                    choisirLeSecours(a.secours, annuler = { reglerLAlarme(id) }) { station -> modifier(a.copy(secours = station)) }
                })
            }
            lignes += Ligne(
                titre = getString(R.string.ligne_progressif),
                detail = getString(if (a.progressif) R.string.ligne_progressif_oui else R.string.ligne_progressif_non),
                coche = a.progressif,
                surBascule = { oui -> reveil.alarme(this, id)?.let { reveil.garder(this, it.copy(progressif = oui)) } },
            )
            lignes += Ligne(
                titre = getString(R.string.ligne_bracelet),
                detail = getString(if (a.bracelet) R.string.ligne_bracelet_oui else R.string.ligne_bracelet_non),
                coche = a.bracelet,
                surBascule = { oui -> reveil.alarme(this, id)?.let { reveil.garder(this, it.copy(bracelet = oui)) } },
            )
            lignes += Ligne(getString(R.string.alarme_supprimer), surAppui = {
                reveil.supprimer(this, id)
                montrerLesAlarmes(a.genre)
            })
            lignes
        }
    }

    /** « Mémoriser sous ce nom » : vide, l'alarme sert une fois et n'est pas gardée. */
    private fun demanderLeNom(avant: String?, annuler: () -> Unit = {}, suite: (String?) -> Unit) {
        val dp = resources.displayMetrics.density
        val champ = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            hint = getString(R.string.nom_facultatif)
            imeOptions = android.view.inputmethod.EditorInfo.IME_FLAG_NO_EXTRACT_UI
            setText(avant ?: "")
            setSelection(text.length)
        }
        val cadre = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding((24 * dp).toInt(), (8 * dp).toInt(), (24 * dp).toInt(), 0)
            addView(TextView(this@MainActivity).apply { setText(R.string.memoriser_sous_ce_nom) })
            addView(champ)
        }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.alarme_nom)
            .setView(cadre)
            .setNegativeButton(R.string.annuler) { _, _ -> annuler() }
            .setPositiveButton(R.string.suivant) { _, _ -> suite(champ.text.toString().trim().ifEmpty { null }) }
            .show()
        champ.requestFocus()
    }

    /** Des roues, heures et minutes (matin, après-midi en 12 h) ; un appui sur un nombre le fait taper au clavier. */
    private fun choisirLHeure(heure: Int, minute: Int, annuler: () -> Unit = {}, suite: (Int, Int) -> Unit) {
        val vue = layoutInflater.inflate(R.layout.heure_du_reveil, null)
        val roues = vue.findViewById<android.widget.TimePicker>(R.id.heureDuReveil).apply {
            setIs24HourView(android.text.format.DateFormat.is24HourFormat(this@MainActivity))
            this.hour = heure
            this.minute = minute
        }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.reveil_heure)
            .setView(vue)
            .setNegativeButton(R.string.annuler) { _, _ -> annuler() }
            .setPositiveButton(R.string.valider) { _, _ ->
                // Un nombre tapé au clavier n'est pris qu'en quittant son champ : le retirer d'abord.
                roues.clearFocus()
                suite(roues.hour, roues.minute)
            }
            .show()
    }

    /** La durée, sur deux roues, heures et minutes. */
    private fun choisirLaDuree(minutesAvant: Int, annuler: () -> Unit = {}, suite: (Int) -> Unit) {
        val dp = resources.displayMetrics.density
        val heures = android.widget.NumberPicker(this).apply {
            minValue = 0; maxValue = 23; value = minutesAvant / 60
            setFormatter { "$it h" }
        }
        val minutes = android.widget.NumberPicker(this).apply {
            minValue = 0; maxValue = 59; value = minutesAvant % 60
            setFormatter { String.format(java.util.Locale.ROOT, "%02d min", it) }
        }
        val roues = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER
            setPadding(0, (8 * dp).toInt(), 0, 0)
            addView(heures)
            addView(minutes, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginStart = (24 * dp).toInt() })
        }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.compte_duree)
            .setView(roues)
            .setNegativeButton(R.string.annuler) { _, _ -> annuler() }
            .setPositiveButton(R.string.valider) { _, _ ->
                heures.clearFocus(); minutes.clearFocus()
                val total = heures.value * 60 + minutes.value
                if (total > 0) suite(total) else annuler()
            }
            .show()
    }

    /** Les jours ; aucun, une seule fois. */
    private fun choisirLesJours(avant: Set<Int>, annuler: () -> Unit = {}, suite: (Set<Int>) -> Unit) {
        val jours = reveil.JOURS
        val noms = java.text.DateFormatSymbols.getInstance(resources.configuration.locales[0]).weekdays
        val coches = jours.map { it in avant }.toBooleanArray()
        val libelles = jours.map { noms[it].replaceFirstChar { c -> c.titlecase() } }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.reveil_jours)
            .setMultiChoiceItems(libelles.toTypedArray(), coches) { _, i, oui -> coches[i] = oui }
            .setNegativeButton(R.string.annuler) { _, _ -> annuler() }
            .setPositiveButton(R.string.valider) { _, _ -> suite(jours.filterIndexed { i, _ -> coches[i] }.toSet()) }
            .show()
    }

    /** « Si jour férié » : comme d'habitude, ne pas sonner, sonner aussi ; dessous, en gris, que ce sont ceux de France. */
    private fun choisirSiFerie(avant: org.unicornradio.app.lecture.Reveil.SiFerie, annuler: () -> Unit = {},
                               suite: (org.unicornradio.app.lecture.Reveil.SiFerie) -> Unit) {
        val choix = org.unicornradio.app.lecture.Reveil.SiFerie.entries
        var choisi = choix.indexOf(avant)
        val note = TextView(this).apply {
            setText(R.string.si_ferie_note)
            setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodySmall)
            val couleur = TypedValue()
            theme.resolveAttribute(com.google.android.material.R.attr.colorOnSurfaceVariant, couleur, true)
            setTextColor(couleur.data)
            val marge = (24 * resources.displayMetrics.density).toInt()
            setPadding(marge, marge / 3, marge, 0)
        }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.ligne_si_ferie)
            .setSingleChoiceItems(choix.map { reveil.siFerieTexte(this, it) }.toTypedArray(), choisi) { _, i -> choisi = i }
            .setView(note)
            .setNegativeButton(R.string.annuler) { _, _ -> annuler() }
            .setPositiveButton(R.string.valider) { _, _ -> suite(choix[choisi]) }
            .setOnCancelListener { annuler() }
            .show()
    }

    /**
     * La radio de secours : « Aucune » en tête, la sonnerie du téléphone
     * prenant alors le relais, puis mes stations ; celle d'avant cochée. Le
     * choix est retenu pour la prochaine alarme, comme le son.
     */
    private fun choisirLeSecours(avant: Station?, annuler: () -> Unit = {}, suite: (Station?) -> Unit) {
        val stations = toutesMesStations()
        val noms = listOf(getString(R.string.secours_aucune)) + stations.map { it.nom }
        var choisi = if (avant == null) 0 else stations.indexOfFirst { it.uuid == avant.uuid }.let { if (it < 0) -1 else it + 1 }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.secours_titre)
            .setSingleChoiceItems(noms.toTypedArray(), choisi) { _, i -> choisi = i }
            .setNegativeButton(R.string.annuler) { _, _ -> annuler() }
            .setPositiveButton(R.string.valider) { _, _ ->
                if (choisi < 0) { annuler(); return@setPositiveButton }
                val station = if (choisi == 0) null else stations[choisi - 1]
                reveil.noterLeSecours(this, station)
                suite(station)
            }
            .show()
    }

    /**
     * Le son : « Sonnerie du téléphone… » (le sélecteur d'Android) en
     * tête, puis mes stations. Un appui coche, « OK » prend ; celui d'avant est coché.
     */
    private fun choisirLeSon(avant: org.unicornradio.app.lecture.Reveil.Son, annuler: () -> Unit = {}, suite: (org.unicornradio.app.lecture.Reveil.Son) -> Unit) {
        val stations = toutesMesStations()
        val sonnerieAvant = avant as? org.unicornradio.app.lecture.Reveil.Son.Sonnerie
        // La sonnerie du téléphone en tête, pour qu'on la voie ; les stations ensuite.
        val noms = listOf(sonnerieAvant?.let { getString(R.string.sonnerie_choisie, it.titre) } ?: getString(R.string.sonnerie_du_telephone)) + stations.map { it.nom }
        var choisi = when (avant) {
            is org.unicornradio.app.lecture.Reveil.Son.DeStation -> stations.indexOfFirst { it.uuid == avant.station.uuid }.let { if (it < 0) -1 else it + 1 }
            is org.unicornradio.app.lecture.Reveil.Son.Sonnerie -> 0
        }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.son_titre)
            .setSingleChoiceItems(noms.toTypedArray(), choisi) { _, i -> choisi = i }
            .setNegativeButton(R.string.annuler) { _, _ -> annuler() }
            .setPositiveButton(R.string.valider) { _, _ ->
                when {
                    choisi in 1..stations.size -> {
                        val son = org.unicornradio.app.lecture.Reveil.Son.DeStation(stations[choisi - 1])
                        reveil.noterLeSon(this, son)
                        suite(son)
                    }
                    choisi == 0 -> {
                        apresLaSonnerie = { son -> reveil.noterLeSon(this, son); suite(son) }
                        val intention = Intent(android.media.RingtoneManager.ACTION_RINGTONE_PICKER)
                            .putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_TYPE, android.media.RingtoneManager.TYPE_ALARM)
                            .putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                            .putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                            .putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, sonnerieAvant?.let { Uri.parse(it.uri) })
                        try {
                            choisirUneSonnerie.launch(intention)
                        } catch (e: Exception) {
                            apresLaSonnerie = null
                            Log.w(Fichiers.JOURNAL, "alarme : pas de sélecteur de sonneries : ${e.message}")
                        }
                    }
                    else -> annuler()
                }
            }
            .show()
    }

    // ---- Les enregistrements (correctif 080) ----

    private val enreg = org.unicornradio.app.enregistrement.Enregistrements

    /** « Enregistrer » : la station, tout de suite, quatre heures au plus ; « Arrêter » dans la notification. */
    private fun enregistrerMaintenant(station: Station) {
        if (!enreg.possible) {
            Toast.makeText(this, R.string.enregistrement_android10, Toast.LENGTH_LONG).show()
            return
        }
        org.unicornradio.app.enregistrement.ServiceEnregistrement.demarrer(this, station, enreg.DUREE_MAX_MIN)
        Toast.makeText(this, getString(R.string.enregistrement_commence, station.nom), Toast.LENGTH_LONG).show()
    }

    /**
     * « Mes enregistrements » : le plus récent en tête, sa date, sa durée, sa
     * taille, et les coupures s'il y en a eu ; relu chaque seconde, pour ceux
     * en cours. Un appui : écouter, arrêter, supprimer.
     */
    private fun montrerLesEnregistrements() {
        if (!enreg.possible) {
            Toast.makeText(this, R.string.enregistrement_android10, Toast.LENGTH_LONG).show()
            return
        }
        val quand = java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.MEDIUM, java.text.DateFormat.SHORT)
        fenetreDeLignes(getString(R.string.enregistrements_menu), chaqueSeconde = true, fermer = {}) {
            val fiches = enreg.fiches(this)
            if (fiches.isEmpty()) return@fenetreDeLignes listOf(Ligne(getString(R.string.enregistrement_aucun), getString(R.string.enregistrement_aucun_detail), italique = true))
            fiches.map { f ->
                val morceaux = ArrayList<String>()
                morceaux += quand.format(java.util.Date(f.debut))
                if (f.erreur != null || (f.octets == 0L && !f.enCours)) {
                    morceaux += org.unicornradio.app.enregistrement.texteDeLErreur(this, f.erreur)
                } else {
                    morceaux += org.unicornradio.app.enregistrement.dureeTexte(f.fin - f.debut)
                    morceaux += android.text.format.Formatter.formatShortFileSize(this, f.octets)
                    if (f.enCours) morceaux += getString(R.string.enregistrement_en_cours_court)
                }
                val alerte = org.unicornradio.app.enregistrement.avertissement(this, f)
                Ligne(
                    titre = f.station,
                    detail = morceaux.joinToString(" · ") + (alerte?.let { "\n$it" } ?: ""),
                    surAppui = { menuDeLEnregistrement(f) },
                )
            } + Ligne(getString(R.string.enregistrement_dossier), italique = true)
        }
    }

    private fun menuDeLEnregistrement(f: org.unicornradio.app.enregistrement.Enregistrements.Fiche) {
        val actions = ArrayList<Pair<String, () -> Unit>>()
        if (f.uri != null && f.octets > 0) actions += getString(R.string.enregistrement_ecouter) to { ecouterLEnregistrement(f) }
        if (f.enCours) {
            actions += getString(R.string.arreter_l_enregistrement) to {
                org.unicornradio.app.enregistrement.ServiceEnregistrement.arreter(this, f.uuid)
                montrerLesEnregistrements()
            }
        } else {
            actions += getString(R.string.supprimer) to {
                MaterialAlertDialogBuilder(this)
                    .setTitle(f.station)
                    .setMessage(R.string.enregistrement_supprimer_question)
                    .setNegativeButton(R.string.annuler) { _, _ -> montrerLesEnregistrements() }
                    .setPositiveButton(R.string.supprimer) { _, _ -> enreg.supprimerFiche(this, f); montrerLesEnregistrements() }
                    .show()
            }
        }
        MaterialAlertDialogBuilder(this)
            .setTitle(f.station)
            .setItems(actions.map { it.first }.toTypedArray()) { _, i -> actions[i].second() }
            .setNegativeButton(R.string.annuler) { _, _ -> montrerLesEnregistrements() }
            .show()
    }

    /**
     * Dans le lecteur de l'application, avec la barre pour avancer ou
     * reculer, la notification, le casque. Pas sur une enceinte Cast : le
     * fichier est sur le téléphone, l'enceinte ne peut pas aller le chercher.
     */
    private fun ecouterLEnregistrement(f: org.unicornradio.app.enregistrement.Enregistrements.Fiche) {
        if (f.uri == null) return
        val c = controleur
        if (c == null) {
            Toast.makeText(this, R.string.lecteur_pas_pret, Toast.LENGTH_SHORT).show()
            return
        }
        if (ServiceLecture.surUneEnceinte) {
            Toast.makeText(this, R.string.enregistrement_pas_sur_l_enceinte, Toast.LENGTH_LONG).show()
            return
        }
        val date = java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.MEDIUM, java.text.DateFormat.SHORT).format(java.util.Date(f.debut))
        c.setMediaItem(enreg.versElement(f, date))
        c.prepare()
        c.play()
    }

    /** « 21:00 · lun. jeu. · 1 h · chaque semaine ». */
    private fun detailDeLaProgrammation(p: org.unicornradio.app.enregistrement.Enregistrements.Programmation): String {
        val morceaux = ArrayList<String>()
        morceaux += reveil.heureTexte(p.heure, p.minute)
        morceaux += reveil.joursTexte(this, p.jours, getString(R.string.programmation_prochain_jour))
        morceaux += reveil.dureeTexte(p.minutes)
        if (p.chaqueSemaine && p.jours.isNotEmpty()) morceaux += getString(R.string.programmation_chaque_semaine).lowercase()
        return morceaux.joinToString(" · ")
    }

    /** « Mes programmations » : chacune sa station, son détail et son interrupteur ; « ＋ Nouvelle programmation… » en dernier. */
    private fun montrerLesProgrammations() {
        if (!enreg.possible) {
            Toast.makeText(this, R.string.enregistrement_android10, Toast.LENGTH_LONG).show()
            return
        }
        if (!reveil.peutProgrammer(this)) {
            demanderLaPermissionDuReveil()
            return
        }
        fenetreDeLignes(getString(R.string.programmations_titre), chaqueSeconde = false, fermer = {}) {
            enreg.programmations(this).map { p ->
                Ligne(
                    titre = p.station.nom,
                    detail = detailDeLaProgrammation(p),
                    coche = p.actif,
                    surAppui = { reglerLaProgrammation(p.id) },
                    surBascule = { oui ->
                        val quand = enreg.garder(this, p.copy(actif = oui))
                        if (oui) direLaProgrammationDEnregistrement(quand)
                    },
                )
            } + Ligne(getString(R.string.programmation_nouvelle), surAppui = { nouvelleProgrammation() })
        }
    }

    private fun direLaProgrammationDEnregistrement(quand: Long?) {
        val texte = if (quand == null) getString(R.string.reveil_permission) else getString(
            R.string.programmation_le,
            android.text.format.DateUtils.formatDateTime(
                this, quand,
                android.text.format.DateUtils.FORMAT_SHOW_WEEKDAY or android.text.format.DateUtils.FORMAT_SHOW_DATE or android.text.format.DateUtils.FORMAT_SHOW_TIME,
            ),
        )
        Toast.makeText(this, texte, Toast.LENGTH_LONG).show()
    }

    /** La station, l'heure, les jours, la durée, à la suite ; puis en marche. */
    private fun nouvelleProgrammation() {
        choisirLaStationAEnregistrer(null, annuler = { montrerLesProgrammations() }) { station ->
            choisirLHeure(21, 0, annuler = { montrerLesProgrammations() }) { h, m ->
                choisirLesJours(emptySet(), annuler = { montrerLesProgrammations() }) { jours ->
                    choisirLaDureeDEnregistrement(60, annuler = { montrerLesProgrammations() }) { minutes ->
                        val p = org.unicornradio.app.enregistrement.Enregistrements.Programmation(
                            id = enreg.nouvelId(this), station = station, heure = h, minute = m, jours = jours, minutes = minutes,
                        )
                        direLaProgrammationDEnregistrement(enreg.garder(this, p))
                        montrerLesProgrammations()
                    }
                }
            }
        }
    }

    /** Les réglages d'une programmation, sur le modèle de ceux d'un réveil. */
    private fun reglerLaProgrammation(id: Int) {
        val premiere = enreg.programmation(this, id) ?: return
        val modifier = { p: org.unicornradio.app.enregistrement.Enregistrements.Programmation ->
            val quand = enreg.garder(this, p)
            if (p.actif) direLaProgrammationDEnregistrement(quand)
            reglerLaProgrammation(id)
        }
        fenetreDeLignes(premiere.station.nom, chaqueSeconde = false, fermer = { montrerLesProgrammations() }) {
            val p = enreg.programmation(this, id) ?: return@fenetreDeLignes null
            val lignes = ArrayList<Ligne>()
            lignes += Ligne(getString(R.string.ligne_en_marche), coche = p.actif, surBascule = { oui ->
                val quand = enreg.garder(this, p.copy(actif = oui))
                if (oui) direLaProgrammationDEnregistrement(quand)
            })
            lignes += Ligne(getString(R.string.programmation_station), p.station.nom, surAppui = {
                choisirLaStationAEnregistrer(p.station, annuler = { reglerLaProgrammation(id) }) { s -> modifier(p.copy(station = s)) }
            })
            lignes += Ligne(getString(R.string.ligne_heure), reveil.heureTexte(p.heure, p.minute), surAppui = {
                choisirLHeure(p.heure, p.minute, annuler = { reglerLaProgrammation(id) }) { h, m -> modifier(p.copy(heure = h, minute = m, actif = true)) }
            })
            lignes += Ligne(getString(R.string.ligne_jours), reveil.joursTexte(this, p.jours, getString(R.string.programmation_prochain_jour)), surAppui = {
                choisirLesJours(p.jours, annuler = { reglerLaProgrammation(id) }) { jours -> modifier(p.copy(jours = jours)) }
            })
            // Chaque semaine n'a de sens qu'avec des jours choisis.
            if (p.jours.isNotEmpty()) {
                lignes += Ligne(
                    titre = getString(R.string.programmation_chaque_semaine),
                    detail = getString(if (p.chaqueSemaine) R.string.programmation_chaque_semaine_oui else R.string.programmation_chaque_semaine_non),
                    coche = p.chaqueSemaine,
                    surBascule = { oui -> enreg.programmation(this, id)?.let { enreg.garder(this, it.copy(chaqueSemaine = oui)) } },
                )
            }
            lignes += Ligne(getString(R.string.ligne_duree), reveil.dureeTexte(p.minutes), surAppui = {
                choisirLaDureeDEnregistrement(p.minutes, annuler = { reglerLaProgrammation(id) }) { minutes -> modifier(p.copy(minutes = minutes)) }
            })
            lignes += Ligne(getString(R.string.supprimer), surAppui = {
                enreg.supprimer(this, id)
                montrerLesProgrammations()
            })
            lignes
        }
    }

    /** Mes stations, celle d'avant cochée ; les flux HLS ne s'enregistrent pas encore, ils ne sont pas proposés. */
    private fun choisirLaStationAEnregistrer(avant: Station?, annuler: () -> Unit, suite: (Station) -> Unit) {
        val stations = toutesMesStations().filter { !it.hls }
        if (stations.isEmpty()) {
            Toast.makeText(this, R.string.programmation_aucune_station, Toast.LENGTH_LONG).show()
            annuler()
            return
        }
        var choisi = avant?.let { a -> stations.indexOfFirst { it.uuid == a.uuid } } ?: -1
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.programmation_station_titre)
            .setSingleChoiceItems(stations.map { it.nom }.toTypedArray(), choisi) { _, i -> choisi = i }
            .setNegativeButton(R.string.annuler) { _, _ -> annuler() }
            .setPositiveButton(R.string.valider) { _, _ -> if (choisi >= 0) suite(stations[choisi]) else annuler() }
            .setOnCancelListener { annuler() }
            .show()
    }

    /** La durée, sur les roues du compte à rebours, ramenée à quatre heures au plus. */
    private fun choisirLaDureeDEnregistrement(avant: Int, annuler: () -> Unit, suite: (Int) -> Unit) {
        choisirLaDuree(avant, annuler = annuler) { minutes -> suite(minutes.coerceAtMost(enreg.DUREE_MAX_MIN)) }
    }

    /**
     * Le stop d'un enregistrement : sa station en direct, seule dans le
     * lecteur. Sa fiche est gardée avec l'enregistrement ; pour un
     * enregistrement plus ancien qu'elle, la station de mes listes.
     */
    private fun revenirAuDirect() {
        val c = controleur ?: return
        val id = c.currentMediaItem?.mediaId?.removePrefix(enreg.PREFIXE)?.toLongOrNull() ?: return
        val f = enreg.fiches(this).firstOrNull { it.id == id }
        val station = f?.laStation ?: f?.let { fiche -> toutesMesStations().firstOrNull { it.uuid == fiche.uuid } }
        if (station == null) {
            Toast.makeText(this, R.string.revenir_au_direct_impossible, Toast.LENGTH_LONG).show()
            return
        }
        c.setMediaItem(station.versElement())
        c.prepare()
        c.play()
    }

    /** Mes stations, favoris puis dossiers, chacune une fois. */
    private fun toutesMesStations(): List<Station> {
        val racine = maListe.charger() ?: return emptyList()
        return (racine.stations + racine.tousLesDossiers().flatMap { it.stations }).distinctBy { it.uuid }
    }

    /** « À propos » : ce que fait l'application, sans compte, sans collecte, à qui elle parle, la licence, le compteur. */
    private fun montrerLAPropos() {
        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.app_name) + " " + BuildConfig.VERSION_NAME)
            .setMessage(R.string.a_propos_texte)
            .setView(LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                // Le rang gardé au premier lancement, au-dessus du total d'aujourd'hui.
                org.unicornradio.app.miseajour.Rang.lu(this@MainActivity)?.let { rang ->
                    val marge = (resources.displayMetrics.density * 16).toInt()
                    addView(TextView(this@MainActivity).apply {
                        gravity = android.view.Gravity.CENTER
                        setPadding(marge, marge / 2, marge, 0)
                        text = phraseDuRang(rang)
                        // Dans une version d'essai seulement, celles que l'auteur installe : changer son rang d'un appui long.
                        if (BuildConfig.DEBUG) setOnLongClickListener { changerLeRang(this); true }
                    })
                }
                addView(ligneDesTelechargements())
            })
            .setNegativeButton(R.string.invitation_fermer, null)
            .setPositiveButton(R.string.code_source) { _, _ ->
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Lestat2Lioncourt/unicorn-radio")))
                } catch (e: Exception) {
                    Log.w(Fichiers.JOURNAL, "à propos : pas de navigateur : ${e.message}")
                }
            }
            .show()
    }

    /** Dans le presse-papiers ; depuis Android 13, le système le dit lui-même. */
    private fun copier(texte: String) {
        getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("Unicorn-Radio", texte))
        if (Build.VERSION.SDK_INT < 33) Toast.makeText(this, R.string.adresse_copiee, Toast.LENGTH_SHORT).show()
    }

    /** La station à la place `de` passe à la place `vers` : un geste « ordonner » sur toute la liste. */
    private fun decaler(noeud: Noeud, de: Int, vers: Int) {
        val uuids = noeud.stations.map { it.uuid }.toMutableList()
        uuids.add(vers, uuids.removeAt(de))
        val chemin = noeud.chemin
        if (chemin == null) {
            agir(surJournal = { it.favorisOrdonner(uuids) }) { it.ordonnerFavoris(uuids) }
        } else {
            agir(surJournal = { it.dossierOrdonner(chemin, uuids) }) { it.ordonnerDossier(chemin, uuids) }
        }
    }

    /**
     * Mes dossiers par leur chemin, « Musique / Jazz », et « Nouveau
     * dossier… » en bas, créé dans le dossier où l'on est, sinon à la racine.
     */
    /**
     * Tous mes dossiers, pour ranger ou déplacer une station : ceux qui la
     * contiennent déjà, celui où l'on est compris, en gris et sans effet.
     */
    private fun choisirUnDossier(titre: Int, station: Station, action: (List<String>) -> Unit) {
        val dossiers = (maListe.charger()?.tousLesDossiers() ?: emptyList()).filter { it.chemin != null }
        val dejaLa = dossiers.map { d -> d.stations.any { it.uuid == station.uuid } }
        val noms = dossiers.map { it.chemin!!.joinToString(" / ") } + getString(R.string.nouveau_dossier)
        val liste = object : ArrayAdapter<String>(this, android.R.layout.select_dialog_item, noms) {
            override fun areAllItemsEnabled() = false
            override fun isEnabled(position: Int) = !(dejaLa.getOrNull(position) ?: false)
            override fun getView(position: Int, convertView: View?, parent: android.view.ViewGroup): View =
                super.getView(position, convertView, parent).apply { alpha = if (isEnabled(position)) 1f else 0.38f }
        }
        MaterialAlertDialogBuilder(this)
            .setTitle(titre)
            .setAdapter(liste) { _, i ->
                if (i < dossiers.size) action(dossiers[i].chemin!!)
                else demanderUnNom(R.string.nouveau_dossier) { nom -> action((noeudAMoi?.chemin ?: emptyList()) + nom) }
            }
            .setNegativeButton(R.string.annuler, null)
            .show()
    }

    /**
     * « Déplacer vers… » sur un dossier : la racine ou un autre dossier ; grisés,
     * lui-même, ses descendants et celui où il est déjà. Un frère du même nom à
     * l'arrivée : refusé, renommer d'abord. Le contenu suit, stations et
     * sous-dossiers.
     */
    private fun deplacerLeDossier(chemin: List<String>) {
        val racine = maListe.charger() ?: return
        val dossiers = racine.tousLesDossiers().filter { it.chemin != null }
        val source = dossiers.firstOrNull { it.chemin == chemin } ?: return
        val cibles: List<List<String>> = listOf(emptyList<String>()) + dossiers.map { it.chemin!! }
        val racineNom = getString(R.string.racine_mes_radios)
        val noms = listOf(racineNom) + dossiers.map { it.chemin!!.joinToString(" / ") }
        val parent = chemin.dropLast(1)
        val interdit = cibles.map { c -> c == parent || (c.size >= chemin.size && c.subList(0, chemin.size) == chemin) }
        val liste = object : ArrayAdapter<String>(this, android.R.layout.select_dialog_item, noms) {
            override fun areAllItemsEnabled() = false
            override fun isEnabled(position: Int) = !interdit[position]
            override fun getView(position: Int, convertView: View?, parent: android.view.ViewGroup): View =
                super.getView(position, convertView, parent).apply { alpha = if (isEnabled(position)) 1f else 0.38f }
        }
        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.deplacer_le_dossier, source.titre))
            .setAdapter(liste) { _, i ->
                val vers = cibles[i]
                val nomVers = if (vers.isEmpty()) racineNom else vers.last()
                val freres = if (vers.isEmpty()) racine.sousDossiers else dossiers.first { it.chemin == vers }.sousDossiers
                if (freres.any { it.titre == source.titre }) {
                    Toast.makeText(this, getString(R.string.dossier_meme_nom, nomVers, source.titre), Toast.LENGTH_LONG).show()
                    return@setAdapter
                }
                agir(
                    message = getString(R.string.dossier_deplace, nomVers, source.titre),
                    surJournal = { j -> rejouerLeDeplacement(j, source, vers) },
                ) { it.deplacerDossier(chemin, vers) }
            }
            .setNegativeButton(R.string.annuler, null)
            .show()
    }

    /**
     * Le serveur n'a pas de geste pour déplacer un dossier : le même résultat
     * avec ceux qu'il connaît. Le dossier recréé à sa nouvelle place avec ses
     * sous-dossiers, ses stations rangées dans leur ordre, l'ordre des
     * sous-dossiers redit, puis l'ancien supprimé.
     */
    private fun rejouerLeDeplacement(j: Journal, source: Noeud, vers: List<String>) {
        fun recopier(n: Noeud, ou: List<String>) {
            j.dossierCreer(ou)
            n.stations.forEach { j.dossierAjouter(ou, it) }
            n.sousDossiers.forEach { recopier(it, ou + it.titre) }
            if (n.sousDossiers.size > 1) j.dossiersOrdonner(ou, n.sousDossiers.map { it.titre })
        }
        recopier(source, vers + source.titre)
        j.dossierSupprimer(source.chemin!!)
    }

    /** Un nom de dossier, dans une boîte : vide ou avec une barre oblique, rien ne se passe. */
    private fun demanderUnNom(titre: Int, initial: String = "", action: (String) -> Unit) {
        val champ = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            hint = getString(R.string.nom_du_dossier)
            setText(initial)
            setSelection(text.length)
        }
        val marge = (20 * resources.displayMetrics.density).toInt()
        val cadre = FrameLayout(this).apply { setPadding(marge, 0, marge, 0); addView(champ) }
        MaterialAlertDialogBuilder(this)
            .setTitle(titre)
            .setView(cadre)
            .setNegativeButton(R.string.annuler, null)
            .setPositiveButton(R.string.valider) { _, _ ->
                val nom = champ.text.toString().trim()
                if (nom.isNotEmpty() && !nom.contains('/')) action(nom)
            }
            .show()
        champ.requestFocus()
    }

    // ---- Les podcasts ----

    private fun choisirLOnglet(choix: Onglet) {
        if (onglet == choix) return
        if (modeRecherche) quitterLaRecherche(sansAfficher = true)
        onglet = choix
        afficher()
    }

    /** L'onglet Podcasts : la recherche et ses résultats, le podcast ouvert et ses épisodes, ou la liste de lecture. */
    private fun afficherLesPodcasts() {
        val p = podcastOuvert
        val file = p == null && fileOuverte
        val accueil = p == null && !file
        retour.isEnabled = true
        barre.navigationIcon = if (accueil) null else getDrawable(R.drawable.ic_retour)
        barre.logo = if (accueil) getDrawable(org.unicornradio.app.lecture.Fetes.logo()) else null
        brancherLeLogo()
        titrer(
            when {
                p != null -> p.nom
                file && selection != null -> resources.getQuantityString(R.plurals.n_selectionnes, selection!!.size, selection!!.size)
                file -> getString(R.string.liste_de_lecture)
                else -> getString(R.string.app_name)
            },
            when {
                p != null -> if (episodes.isEmpty()) getString(R.string.flux_en_cours) else p.auteur
                file -> null
                else -> sousTitreDeLaRacine()
            },
        )
        onglets.visibility = if (accueil) View.VISIBLE else View.GONE
        podcastsPanneau.visibility = if (accueil) View.VISIBLE else View.GONE
        episodesPanneau.visibility = if (p == null) View.GONE else View.VISIBLE
        vide.visibility = View.GONE
        liste.visibility = View.VISIBLE
        when {
            p != null -> montrerLesEpisodes()
            file -> montrerLaFile()
            podcastsNom.text.isNullOrBlank() -> {
                // Le champ vide : la liste de lecture en tête, puis mes podcasts, dans l'ordre du serveur, avec leur dernier épisode quand il est lu.
                val miens = maListe.charger()?.podcasts ?: emptyList()
                podcastsEtat.text = if (miens.isEmpty()) getString(R.string.aucun_podcast_suivi) else getString(R.string.mes_podcasts)
                adaptateur.montrerPodcasts(miens, derniersEpisodes, liste = fileDEcoute.nombre)
                lireLesDerniersEpisodes(miens)
            }
            else -> adaptateur.montrerPodcasts(podcastsResultats)
        }
    }

    /** Le dernier épisode de chacun de mes podcasts, flux par flux, en arrière-plan, une fois par vie de l'écran. */
    private fun lireLesDerniersEpisodes(miens: List<Podcast>) {
        for (p in miens) {
            if (derniersEpisodes.containsKey(p.flux) || !derniersEnCours.add(p.flux)) continue
            lifecycleScope.launch {
                val titre: String? = try {
                    withContext(Dispatchers.IO) { Flux.lire(p.flux, p).episodes.firstOrNull()?.titre ?: "" }
                } catch (e: Exception) {
                    Log.w(Fichiers.JOURNAL, "podcasts : dernier épisode de ${p.flux} : ${e.message}")
                    null
                }
                derniersEpisodes[p.flux] = titre?.takeIf { it.isNotEmpty() } ?: titre
                derniersEnCours.remove(p.flux)
                if (onglet == Onglet.PODCASTS && podcastOuvert == null && !fileOuverte && podcastsNom.text.isNullOrBlank()) adaptateur.rafraichir(p)
            }
        }
    }

    private fun programmerLaRecherchePodcasts() {
        if (onglet != Onglet.PODCASTS) return
        minuterie.removeCallbacks(lancerPodcasts)
        minuterie.postDelayed(lancerPodcasts, 400)
    }

    private fun chercherDesPodcasts() {
        if (onglet != Onglet.PODCASTS) return
        val texte = podcastsNom.text.toString().trim()
        val g = ++generationPodcasts
        if (texte.length < 2) {
            podcastsResultats = emptyList()
            if (podcastOuvert == null) afficher()
            if (texte.isNotEmpty()) podcastsEtat.text = getString(R.string.podcasts_tapez)
            return
        }
        podcastsEtat.text = getString(R.string.recherche_en_cours)
        lifecycleScope.launch {
            try {
                val trouves = withContext(Dispatchers.IO) { AnnuairePodcasts.chercher(texte) }
                if (g != generationPodcasts || onglet != Onglet.PODCASTS) return@launch
                podcastsResultats = trouves
                podcastsEtat.text = if (trouves.isEmpty()) getString(R.string.podcasts_rien)
                else resources.getQuantityString(R.plurals.podcasts_nombre, trouves.size, trouves.size)
                if (podcastOuvert == null) { afficher(); liste.scrollToPosition(0) }
            } catch (e: Exception) {
                if (g != generationPodcasts || onglet != Onglet.PODCASTS) return@launch
                Log.w(Fichiers.JOURNAL, "podcasts : recherche : ${e.message}")
                podcastsEtat.text = getString(R.string.podcasts_injoignable, e.message)
            }
        }
    }

    /** Le flux lu sur le téléphone, et, apparié, les positions d'écoute mises d'accord avec le serveur. */
    private fun ouvrirLePodcast(podcast: Podcast, proposerDeSuivre: Boolean = false) {
        (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).hideSoftInputFromWindow(podcastsNom.windowToken, 0)
        podcastOuvert = podcast
        episodes = emptyList()
        ecoutesDuPodcast = emptyMap()
        toutDeplie = false
        exceptions.clear()
        plisDeRecherche.clear()
        episodesFiltre.setText("")
        val g = ++generationEpisodes
        episodesEnCours = true
        afficher()
        // Encore ce podcast-là, ouvert par ce geste-là : un podcast fermé ou rouvert entre-temps ignore l'ancienne lecture.
        fun actuel() = g == generationEpisodes && podcastOuvert?.flux == podcast.flux
        var fini = false
        var montre = false
        fun montrer(lu: Flux.Lu) {
            podcastOuvert = lu.podcast
            episodes = lu.episodes
            episodesEnCours = !lu.complet
            if (lu.complet || (onglet == Onglet.PODCASTS && !modeRecherche)) {
                afficher()
                // En haut une fois, au premier paquet ; les suivants s'ajoutent sans faire bouger la liste.
                if (!montre) liste.scrollToPosition(0)
                montre = true
            }
        }
        lifecycleScope.launch {
            try {
                // Où l'on en est de chaque épisode, gardé sur le téléphone : de quoi marquer les lignes dès le premier paquet.
                ecoutesDuPodcast = withContext(Dispatchers.IO) { ecoutes.pour(podcast.flux) }
                val lu = withContext(Dispatchers.IO) {
                    Flux.lire(podcast.flux, podcast) { partiel -> runOnUiThread { if (!fini && actuel()) montrer(partiel) } }
                }
                if (!actuel()) return@launch
                fini = true
                montrer(lu)
                if (lu.sansSon) Toast.makeText(this@MainActivity, R.string.flux_sans_son, Toast.LENGTH_LONG).show()
                else if (lu.episodes.isEmpty()) Toast.makeText(this@MainActivity, R.string.aucun_episode, Toast.LENGTH_SHORT).show()
                // Le texte de recherche de chaque épisode, préparé en arrière-plan : la première lettre tapée ne fige pas l'écran.
                launch(Dispatchers.IO) { lu.episodes.forEach { it.texteDeRecherche } }
                // Apparié, les positions mises d'accord avec le serveur, après l'affichage : les marques suivent.
                launch {
                    val accord = withContext(Dispatchers.IO) {
                        try {
                            ecoutes.synchroniser(podcast.flux, serveur)
                            ecoutes.pour(podcast.flux)
                        } catch (e: Exception) {
                            Log.w(Fichiers.JOURNAL, "écoutes : pas mises d'accord avec le serveur : ${e.message}")
                            null
                        }
                    }
                    if (accord != null && actuel() && accord != ecoutesDuPodcast) {
                        ecoutesDuPodcast = accord
                        if (onglet == Onglet.PODCASTS && !modeRecherche) montrerLesEpisodes()
                    }
                }
                // Un flux collé à la main, qui a du son et qu'on ne suit pas encore : proposer de le suivre.
                if (proposerDeSuivre && !lu.sansSon && !maListe.estSuivi(lu.podcast.flux)) {
                    MaterialAlertDialogBuilder(this@MainActivity)
                        .setTitle(R.string.suivre_ce_podcast)
                        .setMessage(lu.podcast.nom)
                        .setNegativeButton(R.string.pas_maintenant, null)
                        .setPositiveButton(R.string.suivre) { _, _ -> suivre(lu.podcast) }
                        .show()
                }
            } catch (e: Exception) {
                if (!actuel()) return@launch
                fini = true
                Log.w(Fichiers.JOURNAL, "podcasts : flux ${podcast.flux} : ${e.message}")
                Toast.makeText(this@MainActivity, getString(R.string.flux_injoignable, e.message), Toast.LENGTH_LONG).show()
                // Des épisodes déjà montrés restent ; sinon, le podcast se referme comme avant.
                if (montre) { episodesEnCours = false; afficher() } else fermerLePodcast()
            }
        }
    }

    /** L'étoile d'un podcast : suivi ou plus suivi, un geste comme les favoris. */
    private fun suivre(podcast: Podcast) {
        val etait = maListe.estSuivi(podcast.flux)
        agir(
            message = getString(if (etait) R.string.podcast_retire else R.string.podcast_suivi, podcast.nom),
            apres = { adaptateur.rafraichir(podcast) },
            surJournal = { if (etait) it.podcastRetirer(podcast.flux) else it.podcastAjouter(podcast) },
        ) { if (etait) it.retirerPodcast(podcast.flux) else it.ajouterPodcast(podcast) }
    }

    /** L'appui long sur un podcast : suivre ou non, et dans mes podcasts, monter et descendre. */
    private fun menuPodcast(podcast: Podcast): Boolean {
        val suivi = maListe.estSuivi(podcast.flux)
        val actions = ArrayList<Pair<String, () -> Unit>>()
        actions += getString(if (suivi) R.string.ne_plus_suivre else R.string.suivre) to { suivre(podcast) }
        val miens = maListe.charger()?.podcasts ?: emptyList()
        val i = miens.indexOfFirst { it.flux == podcast.flux }
        if (podcastsNom.text.isNullOrBlank() && i >= 0) {
            fun ordonner(vers: Int) {
                val fluxs = miens.map { it.flux }.toMutableList()
                fluxs.add(vers, fluxs.removeAt(i))
                agir(surJournal = { it.podcastsOrdonner(fluxs) }) { it.ordonnerPodcasts(fluxs) }
            }
            if (i > 0) actions += getString(R.string.monter) to { ordonner(i - 1) }
            if (i < miens.size - 1) actions += getString(R.string.descendre) to { ordonner(i + 1) }
        }
        MaterialAlertDialogBuilder(this)
            .setTitle(podcast.nom)
            .setItems(actions.map { it.first }.toTypedArray()) { _, k -> actions[k].second() }
            .show()
        return true
    }

    /**
     * Les épisodes du podcast ouvert, filtrés par le champ de recherche sur
     * le titre et le résumé, sans égard aux accents ni aux majuscules ; les
     * jours sans épisode retenu disparaissent. Tout replié par défaut, tout
     * déplié pendant une recherche. Puis le bouton « tout déplier » se relit :
     * il dit ce que le prochain appui fera, déplier tant qu'un jour est
     * replié, replier quand tout est ouvert ; sans jour, il est éteint.
     */
    private fun montrerLesEpisodes() {
        val filtre = Episode.normaliser(episodesFiltre.text.toString().trim())
        enRecherche = filtre.isNotEmpty()
        val retenus = if (enRecherche) episodes.filter { filtre in it.texteDeRecherche } else episodes
        relireLesMarques()
        adaptateur.montrerEpisodes(retenus, ecoutesDuPodcast) { clef ->
            if (enRecherche) clef !in plisDeRecherche else toutDeplie != (clef in exceptions)
        }
        // Pendant que le flux arrive, la ligne le dit ; ensuite, elle ne parle que d'une recherche sans résultat.
        val enCours = episodesEnCours && episodes.isNotEmpty()
        episodesEtat.visibility = if (enCours || (retenus.isEmpty() && episodes.isNotEmpty())) View.VISIBLE else View.GONE
        episodesEtat.text = if (enCours) resources.getQuantityString(R.plurals.episodes_la_suite, episodes.size, episodes.size)
        else getString(R.string.aucun_episode)
        val desJours = adaptateur.jours.isNotEmpty()
        val replier = desJours && adaptateur.joursReplies == 0
        episodesDeplier.isEnabled = desJours
        episodesDeplier.alpha = if (desJours) 1f else 0.38f
        episodesDeplier.setImageResource(if (replier) R.drawable.ic_replier else R.drawable.ic_deplier)
        episodesDeplier.contentDescription = getString(if (replier) R.string.tout_replier else R.string.tout_deplier)
        TooltipCompat.setTooltipText(episodesDeplier, episodesDeplier.contentDescription)
    }

    /** Ce que les lignes d'épisodes disent en plus : à la suite, téléchargé. */
    private fun relireLesMarques() {
        aSuivreClefs = fileDEcoute.clefsASuivre()
        sortsDeTelechargement = telechargements.tous()
    }

    /** Un appui sur l'en-tête d'un jour le déplie ou le replie, contre le choix courant. */
    private fun basculerLaDate(clef: String) {
        val plis = if (enRecherche) plisDeRecherche else exceptions
        if (!plis.remove(clef)) plis += clef
        montrerLesEpisodes()
    }

    /** Le bouton à gauche du champ : s'il reste un jour replié, tout se déplie ; sinon tout se replie. */
    private fun basculerTousLesJours() {
        val deplier = adaptateur.joursReplies > 0
        if (enRecherche) {
            plisDeRecherche.clear()
            if (!deplier) plisDeRecherche += adaptateur.jours
        } else {
            toutDeplie = deplier
            exceptions.clear()
        }
        montrerLesEpisodes()
    }

    /** L'adresse d'un flux absent de l'annuaire, collée à la main : ouvert tel quel, et proposé à suivre. */
    private fun collerUneAdresse() {
        val champ = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
            hint = "https://…/rss"
        }
        val marge = (20 * resources.displayMetrics.density).toInt()
        val cadre = FrameLayout(this).apply { setPadding(marge, 0, marge, 0); addView(champ) }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.adresse_du_flux)
            .setView(cadre)
            .setNegativeButton(R.string.annuler, null)
            .setPositiveButton(R.string.valider) { _, _ ->
                var adresse = champ.text.toString().trim()
                if (adresse.isEmpty()) return@setPositiveButton
                if (!adresse.contains("://")) adresse = "https://$adresse"
                ouvrirLePodcast(Podcast(adresse, adresse, null, null, null), proposerDeSuivre = true)
            }
            .show()
        champ.requestFocus()
    }

    private fun fermerLePodcast() {
        podcastOuvert = null
        generationEpisodes++
        episodesEnCours = false
        episodes = emptyList()
        ecoutesDuPodcast = emptyMap()
        episodesFiltre.setText("")
        (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).hideSoftInputFromWindow(episodesFiltre.windowToken, 0)
        afficher()
    }

    // ---- La liste de lecture ----

    /** La liste de lecture, depuis mes podcasts ou depuis la ligne de lecture, d'où qu'on vienne. */
    private fun ouvrirLaFile() {
        if (modeRecherche) quitterLaRecherche(sansAfficher = true)
        if (podcastOuvert != null) {
            podcastOuvert = null
            episodes = emptyList()
            ecoutesDuPodcast = emptyMap()
            episodesFiltre.setText("")
        }
        fileOuverte = true
        enCoursSuivi = null
        if (onglet != Onglet.PODCASTS) {
            onglet = Onglet.PODCASTS
            onglets.check(R.id.ongletPodcasts)
        }
        afficher()
    }

    private fun fermerLaFile() {
        fileOuverte = false
        afficher()
    }

    /** Les passés, atténués, l'épisode en cours, ceux à suivre ; où l'on en est de chacun, flux par flux. */
    private fun montrerLaFile() {
        val enCours = controleur?.currentMediaItem?.takeIf { it.estUnEpisode }?.episode
        // L'épisode en cours n'est qu'en cours : juste après un changement, le lecteur l'a déjà pris,
        // mais la liste gardée ne l'a pas encore sorti d'« à suivre » (le service l'écrit à la transition).
        val passes = fileDEcoute.passes().filter { it.clef != enCours?.clef }
        val suite = fileDEcoute.aSuivre().filter { it.clef != enCours?.clef }
        relireLesMarques()
        val cache = HashMap<String, Map<String, Ecoute>>()
        adaptateur.montrerLaFile(
            passes, enCours, suite,
            ecoute = { e -> cache.getOrPut(e.flux) { ecoutes.pour(e.flux) }[e.guid] },
            titres = Triple(getString(R.string.precedents), getString(R.string.en_cours), getString(R.string.a_suivre)),
            vide = getString(R.string.liste_vide),
        )
        // L'épisode en cours reste à l'écran : à l'ouverture de la liste, et chaque fois qu'il change.
        val clef = enCours?.clef
        if (clef != enCoursSuivi) {
            val ouverture = enCoursSuivi == null
            enCoursSuivi = clef
            if (clef != null) liste.post { garderEnVue(adaptateur.positionDeLEpisode(clef), ouverture) }
        }
    }

    /** L'épisode en cours que la liste de lecture a déjà amené à l'écran ; `null` à l'ouverture de la liste. */
    private var enCoursSuivi: String? = null

    /**
     * Une ligne hors de l'écran y vient, au plus près : en haut si elle est
     * au-dessus, en bas si elle est au-dessous ; déjà visible, rien ne bouge.
     * À l'ouverture d'un coup, ensuite en douceur.
     */
    private fun garderEnVue(position: Int, dUnCoup: Boolean) {
        if (position < 0 || !fileOuverte) return
        val lm = liste.layoutManager as? LinearLayoutManager ?: return
        val premiere = lm.findFirstCompletelyVisibleItemPosition()
        val derniere = lm.findLastCompletelyVisibleItemPosition()
        if (premiere != RecyclerView.NO_POSITION && position in premiere..derniere) return
        if (dUnCoup || premiere == RecyclerView.NO_POSITION) lm.scrollToPosition(position) else liste.smoothScrollToPosition(position)
    }

    /** « Vider la liste » : tout, l'épisode en cours compris, arrêté d'abord, comme sur le bureau. */
    private fun proposerDeViderLaListe() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.vider_la_liste)
            .setMessage(R.string.vider_la_liste_texte)
            .setNegativeButton(R.string.annuler, null)
            .setPositiveButton(R.string.vider_la_liste) { _, _ ->
                controleur?.let { c -> if (c.currentMediaItem?.estUnEpisode == true) { c.stop(); c.clearMediaItems() } }
                fileDEcoute.vider()
                selection = null
                afficher()
            }
            .show()
    }

    // ---- Le mode sélection de la liste de lecture ----

    /** Tous les épisodes de la liste de lecture : passés, en cours, à suivre. */
    private fun episodesDeLaFile(): List<Episode> {
        val enCours = controleur?.currentMediaItem?.takeIf { it.estUnEpisode }?.episode
        return (fileDEcoute.passes() + listOfNotNull(enCours) + fileDEcoute.aSuivre()).distinctBy { it.clef }
    }

    private fun basculerLaSelection(episode: Episode) {
        val s = selection ?: return
        if (!s.add(episode.clef)) s.remove(episode.clef)
        afficher()
    }

    private fun toutSelectionner() {
        val s = selection ?: return
        s.addAll(episodesDeLaFile().map { it.clef })
        afficher()
    }

    /** Les épisodes cochés quittent la liste ; si l'un d'eux joue, la lecture s'arrête. Le mode sélection se ferme. */
    private fun retirerLaSelection() {
        val s = selection ?: return
        val choisis = episodesDeLaFile().filter { it.clef in s }
        for (e in choisis) retirerDeLaListe(e, sansAfficher = true)
        selection = null
        if (choisis.isNotEmpty()) {
            Toast.makeText(this, resources.getQuantityString(R.plurals.n_retires, choisis.size, choisis.size), Toast.LENGTH_SHORT).show()
        }
        afficher()
    }

    /** L'appui long sur un épisode : lire, à la suite ou retiré, téléchargé ou son téléchargement supprimé. */
    private fun menuEpisode(episode: Episode): Boolean {
        val actions = ArrayList<Pair<String, () -> Unit>>()
        actions += getString(R.string.lire) to { if (fileOuverte && podcastOuvert == null) lireLaListeDepuis(episode) else jouerLEpisode(episode) }
        when {
            fileOuverte && podcastOuvert == null -> {
                actions += getString(R.string.retirer_de_la_liste) to { retirerDeLaListe(episode) }
                actions += getString(R.string.selectionner) to { selection = mutableSetOf(episode.clef); afficher() }
            }
            episode.clef in aSuivreClefs -> actions += getString(R.string.retirer_de_la_file) to { retirerDeLaListe(episode) }
            else -> actions += getString(R.string.lire_ensuite) to { lireEnsuite(episode) }
        }
        when (sortsDeTelechargement[episode.clef]) {
            Telechargements.Sort.FINI, Telechargements.Sort.EN_COURS ->
                actions += getString(R.string.supprimer_le_telechargement) to { supprimerLeTelechargement(episode) }
            else -> actions += getString(R.string.telecharger) to { telecharger(episode) }
        }
        MaterialAlertDialogBuilder(this)
            .setTitle(episode.titre)
            .setItems(actions.map { it.first }.toTypedArray()) { _, i -> actions[i].second() }
            .show()
        return true
    }

    /** À la suite de ce qui joue : dans la liste gardée, et dans la file du lecteur si un épisode joue déjà. */
    private fun lireEnsuite(episode: Episode) {
        if (fileDEcoute.ajouter(episode)) {
            controleur?.let { c -> if (c.currentMediaItem?.estUnEpisode == true) c.addMediaItem(elementDe(episode)) }
            Toast.makeText(this, getString(R.string.mis_a_la_suite, episode.titre), Toast.LENGTH_SHORT).show()
        }
        afficher()
    }

    /** Retiré de la liste gardée et de la file du lecteur ; l'épisode en cours, arrêté. */
    private fun retirerDeLaListe(episode: Episode, sansAfficher: Boolean = false) {
        fileDEcoute.retirer(episode.clef)
        controleur?.let { c ->
            val i = (0 until c.mediaItemCount).firstOrNull { c.getMediaItemAt(it).mediaId == episode.mediaId }
            if (i != null) {
                if (i == c.currentMediaItemIndex) { c.stop(); c.clearMediaItems() } else c.removeMediaItem(i)
            }
        }
        if (!sansAfficher) afficher()
    }

    private fun telecharger(episode: Episode) {
        try {
            telechargements.lancer(episode)
            Toast.makeText(this, getString(R.string.telechargement_episode, episode.titre), Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Log.w(Fichiers.JOURNAL, "téléchargement impossible : ${e.message}")
            Toast.makeText(this, getString(R.string.telechargement_impossible, e.message), Toast.LENGTH_LONG).show()
        }
        afficher()
    }

    private fun supprimerLeTelechargement(episode: Episode) {
        telechargements.supprimer(episode)
        Toast.makeText(this, getString(R.string.telechargement_supprime, episode.titre), Toast.LENGTH_SHORT).show()
        afficher()
    }

    /** L'élément du lecteur pour un épisode : le fichier téléchargé s'il est là, l'adresse en ligne sinon. */
    private fun elementDe(episode: Episode) =
        episode.versElement(telechargements.fichierDe(episode)?.let { Uri.fromFile(it).toString() } ?: episode.url)

    /**
     * Un épisode dans le lecteur, repris où l'on en était s'il n'est pas
     * terminé ; toute la liste autour de lui, les passés devant pour que
     * « précédent » y revienne, ceux à suivre derrière.
     */
    private fun jouerLEpisode(episode: Episode) {
        val passes = fileDEcoute.passes().filter { it.clef != episode.clef }
        val suite = fileDEcoute.aSuivre().filter { it.clef != episode.clef }
        jouerDansLaFile(passes, episode, suite)
    }

    /**
     * Un appui dans la liste de lecture : cet
     * épisode, puis tous ceux qui sont sous lui, dans l'ordre de la liste,
     * les passés d'après lui compris (ce qu'on a manqué en s'endormant) ;
     * ceux du dessus restent les précédents.
     */
    private fun lireLaListeDepuis(episode: Episode) {
        val ordre = episodesDeLaFile()
        val i = ordre.indexOfFirst { it.clef == episode.clef }
        if (i < 0) return jouerLEpisode(episode)
        jouerDansLaFile(ordre.subList(0, i), episode, ordre.subList(i + 1, ordre.size))
    }

    /** L'épisode dans le lecteur, `avant` devant lui, `apres` derrière ; repris où l'on en était s'il n'est pas terminé. */
    private fun jouerDansLaFile(avant: List<Episode>, episode: Episode, apres: List<Episode>) {
        val c = controleur
        if (c == null) {
            Toast.makeText(this, R.string.lecteur_pas_pret, Toast.LENGTH_SHORT).show()
            return
        }
        val ecoute = ecoutesDuPodcast[episode.guid] ?: ecoutes.pour(episode.flux)[episode.guid]
        val reprise = ecoute?.takeIf { !it.termine && it.position > 0 }?.position ?: 0L
        c.setMediaItems((avant + episode + apres).map { elementDe(it) }, avant.size, reprise * 1_000)
        c.prepare()
        c.play()
    }

    private fun sauter(ms: Long) {
        val c = controleur ?: return
        val duree = c.duration.takeIf { it != C.TIME_UNSET } ?: Long.MAX_VALUE
        c.seekTo((c.currentPosition + ms).coerceIn(0, duree))
    }

    /** La vitesse des épisodes : le choix, gardé, appliqué tout de suite à l'épisode en cours. */
    private fun choisirLaVitesse() {
        val choix = org.unicornradio.app.lecture.Vitesse.CHOIX
        val actuelle = org.unicornradio.app.lecture.Vitesse.lue(this)
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.vitesse_de_lecture)
            .setSingleChoiceItems(choix.map { org.unicornradio.app.lecture.Vitesse.texte(this, it) }.toTypedArray(), choix.indexOf(actuelle)) { dialogue, i ->
                org.unicornradio.app.lecture.Vitesse.garder(this, choix[i])
                controleur?.let { c -> if (c.currentMediaItem?.estUnEpisode == true) c.setPlaybackSpeed(choix[i]) }
                lectureVitesse.text = org.unicornradio.app.lecture.Vitesse.texte(this, choix[i])
                dialogue.dismiss()
            }
            .setNegativeButton(R.string.annuler, null)
            .show()
    }

    /** La barre et le temps restant de l'épisode en cours, sauf pendant que le doigt tient la barre. */
    private fun rafraichirAvancement() {
        val c = controleur ?: return
        val courant = c.currentMediaItem ?: return
        if (!courant.estUnEpisode && !courant.mediaId.startsWith(org.unicornradio.app.enregistrement.Enregistrements.PREFIXE)) return
        val duree = c.duration.takeIf { it != C.TIME_UNSET && it > 0 } ?: 0L
        val position = c.currentPosition.coerceAtLeast(0)
        if (barreTenue) return
        lectureBarre.max = (duree / 1_000).toInt().coerceAtLeast(1)
        lectureBarre.progress = (position / 1_000).toInt()
        lectureBarre.isEnabled = duree > 0
        lectureReste.text = if (duree > 0) "-" + formaterDuree((duree - position) / 1_000) else formaterDuree(position / 1_000)
    }

    // ---- La lecture ----

    /** La liste où l'on a appuyé devient la file du lecteur : « suivant » y passe à la station d'après. */
    private fun jouer(station: Station) {
        val c = controleur
        if (c == null) {
            Toast.makeText(this, R.string.lecteur_pas_pret, Toast.LENGTH_SHORT).show()
            return
        }
        val stations = adaptateur.stations
        val index = stations.indexOfFirst { it === station }.coerceAtLeast(0)
        c.setMediaItems(stations.map { it.versElement() }, index, C.TIME_UNSET)
        c.prepare()
        c.play()
    }

    /**
     * À l'ouverture, un lecteur vide reçoit la dernière écoute, en pause :
     * la ligne de lecture la montre, un appui sur lecture la relance.
     */
    private fun remettreLaDerniereEcoute() {
        val c = controleur ?: return
        if (c.mediaItemCount > 0) return
        lifecycleScope.launch {
            val a = withContext(Dispatchers.IO) { org.unicornradio.app.lecture.DerniereEcoute.aJouer(this@MainActivity) } ?: return@launch
            val lecteur = controleur ?: return@launch
            if (lecteur.mediaItemCount > 0) return@launch
            lecteur.setMediaItems(a.elements, a.index, a.positionMs)
            rafraichirLecture()
        }
    }

    private fun basculerLecture() {
        val c = controleur ?: return
        when {
            c.playerError != null -> { c.prepare(); c.play() }
            c.playWhenReady -> c.pause()
            else -> { if (c.playbackState == Player.STATE_IDLE) c.prepare(); c.play() }
        }
    }

    /**
     * Le menu de l'appui long sur le logo de ce qui joue : le spectre montré ou masqué, ses réglages, l'égaliseur,
     * le mode télé. Sur une enceinte Cast, le son ne passe plus par le téléphone : rien de tout ça n'a de sens,
     * sauf fermer un mode télé resté ouvert sur un second écran ; sans lui, l'appui long ne fait rien.
     */
    private fun menuDuLogo() {
        val spectre = org.unicornradio.app.lecture.Spectre
        val surEnceinte = controleur?.deviceInfo?.playbackType == androidx.media3.common.DeviceInfo.PLAYBACK_TYPE_REMOTE
        if (surEnceinte) {
            if (ModeTele.surUnSecondEcran) {
                MaterialAlertDialogBuilder(this)
                    .setItems(arrayOf(getString(R.string.tele_fermer))) { _, _ -> ModeTele.fermerLeSecondEcran() }
                    .show()
            }
            return
        }
        val actions = listOf<Pair<String, () -> Unit>>(
            getString(if (spectre.visible) R.string.spectre_masquer else R.string.spectre_afficher) to {
                spectre.montrer(this, !spectre.visible)
                rafraichirLecture()
            },
            getString(R.string.spectre_reglages) to { ReglagesSon.spectre(this) { rafraichirLecture() } },
            getString(R.string.eq_menu) to { ReglagesSon.egaliseur(this) },
            // Ouvert sur un second écran, le mode télé se ferme d'ici : le téléphone, lui, est resté libre.
            if (ModeTele.surUnSecondEcran) getString(R.string.tele_fermer) to { ModeTele.fermerLeSecondEcran() }
            else getString(R.string.tele_menu) to { ouvrirLeSpectreEnGrand() },
        )
        MaterialAlertDialogBuilder(this)
            .setItems(actions.map { it.first }.toTypedArray()) { _, i -> actions[i].second() }
            .show()
    }

    /** Le logo de la barre, celui du jour : un appui l'ouvre en grand. La barre ne le rend pas cliquable d'elle-même. */
    private fun brancherLeLogo() {
        val d = barre.logo ?: return
        for (i in 0 until barre.childCount) {
            val v = barre.getChildAt(i)
            if (v is ImageView && v.drawable === d) {
                v.setOnClickListener { montrerLeLogoEnGrand() }
                v.setOnLongClickListener { montrerLesLogos(); true }
                v.contentDescription = getString(R.string.app_name)
                return
            }
        }
    }

    /**
     * Les jours de la prochaine fois qu'une fête tombe, celle en cours
     * comprise : « 13 février 2027 », « 20 – 25 déc. 2026 ». Rien pour le
     * logo de tous les jours.
     */
    private fun datesDe(f: org.unicornradio.app.lecture.Fetes.Fete): String? {
        val (debut, fin) = org.unicornradio.app.lecture.Fetes.prochaine(f) ?: return null
        return android.text.format.DateUtils.formatDateRange(
            this, debut.timeInMillis, fin.timeInMillis,
            android.text.format.DateUtils.FORMAT_SHOW_DATE or android.text.format.DateUtils.FORMAT_SHOW_YEAR,
        )
    }

    /**
     * Le logo en grand, celui du jour par défaut, sur fond noir : son nom
     * dessous, ses dates en plus petit, puis son texte, qu'on lit en faisant
     * défiler. Le doigt sert à défiler : un appui sur le logo, ou le retour,
     * referme.
     */
    private fun montrerLeLogoEnGrand(f: org.unicornradio.app.lecture.Fetes.Fete = org.unicornradio.app.lecture.Fetes.duJour()) {
        fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
        val fenetre = android.app.Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        val m = resources.displayMetrics
        // Le logo laisse paraître le nom et le début du texte, en paysage aussi.
        val cote = minOf(m.widthPixels * 0.8f, m.heightPixels * 0.55f).toInt()
        val colonne = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = android.view.Gravity.CENTER_HORIZONTAL
            setPadding(0, dp(32), 0, dp(48))
        }
        colonne.addView(ImageView(this).apply {
            setImageResource(f.grand)
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = getString(f.nom)
            setOnClickListener { fenetre.dismiss() }
        }, LinearLayout.LayoutParams(cote, cote))
        colonne.addView(TextView(this).apply {
            text = getString(f.nom)
            setTextColor(android.graphics.Color.WHITE)
            textSize = 24f
            gravity = android.view.Gravity.CENTER
            setPadding(dp(16), dp(20), dp(16), 0)
        })
        datesDe(f)?.let { d ->
            colonne.addView(TextView(this).apply {
                text = d
                setTextColor(android.graphics.Color.argb(190, 255, 255, 255))
                textSize = 16f
                gravity = android.view.Gravity.CENTER
                setPadding(dp(16), dp(4), dp(16), 0)
            })
        }
        // Le texte : une colonne de lecture, pas plus large qu'un livre, même sur une tablette.
        colonne.addView(TextView(this).apply {
            text = getString(f.texte)
            setTextColor(android.graphics.Color.argb(225, 255, 255, 255))
            textSize = 17f
            setLineSpacing(0f, 1.3f)
            setPadding(dp(24), dp(28), dp(24), 0)
        }, LinearLayout.LayoutParams(minOf(m.widthPixels, dp(640)), ViewGroup.LayoutParams.WRAP_CONTENT))
        val defilement = android.widget.ScrollView(this).apply {
            setBackgroundColor(android.graphics.Color.BLACK)
            isFillViewport = true
            addView(android.widget.FrameLayout(this@MainActivity).apply {
                addView(colonne, android.widget.FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, android.view.Gravity.CENTER_HORIZONTAL))
            })
        }
        fenetre.setContentView(defilement)
        fenetre.show()
    }

    /**
     * Un appui long sur le logo de la barre : tous les logos, chacun avec le
     * nom de sa fête, celui de tous les jours d'abord ; un appui en ouvre un
     * en grand.
     */
    private fun montrerLesLogos() {
        fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
        val liste = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(8), dp(16), dp(8))
        }
        for (f in org.unicornradio.app.lecture.Fetes.tous()) {
            val ligne = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
                setPadding(dp(8), dp(8), dp(8), dp(8))
                isClickable = true
                isFocusable = true
                val fond = android.util.TypedValue()
                context.theme.resolveAttribute(android.R.attr.selectableItemBackground, fond, true)
                setBackgroundResource(fond.resourceId)
                setOnClickListener { montrerLeLogoEnGrand(f) }
            }
            ligne.addView(ImageView(this).apply {
                // Chargée hors du fil de l'écran, réduite à la taille de la vignette.
                load(f.grand)
                scaleType = ImageView.ScaleType.FIT_CENTER
                contentDescription = getString(f.nom)
            }, LinearLayout.LayoutParams(dp(88), dp(88)))
            // Le nom, et dessous en plus petit les jours de la prochaine fois.
            val textes = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(20), 0, 0, 0)
            }
            textes.addView(TextView(this).apply {
                text = getString(f.nom)
                setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_TitleMedium)
            })
            datesDe(f)?.let { d ->
                textes.addView(TextView(this).apply {
                    text = d
                    setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodyMedium)
                    setTextColor(com.google.android.material.color.MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurfaceVariant))
                })
            }
            ligne.addView(textes, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            liste.addView(ligne)
        }
        MaterialAlertDialogBuilder(this)
            .setView(android.widget.ScrollView(this).apply { addView(liste) })
            .setPositiveButton(R.string.valider, null)
            .show()
    }

    /** Le bouton haut-parleur : le son d'Unicorn-Radio coupé ou remis, la lecture continue. */
    private fun basculerLeSon() {
        ServiceLecture.enCours?.couperLeSon(!ServiceLecture.sonCoupe)
        rafraichirLeSon()
    }

    /** Barré quand le son est coupé ; relu avec la ligne de lecture et au retour, un réveil le remet de lui-même. */
    private fun rafraichirLeSon() {
        val coupe = ServiceLecture.sonCoupe
        lectureSon.setImageResource(if (coupe) R.drawable.ic_son_coupe else R.drawable.ic_son)
        lectureSon.contentDescription = getString(if (coupe) R.string.remettre_le_son else R.string.couper_le_son)
    }

    /** Le mode télé : la station ou l'épisode, le titre en cours et le logo, relus chaque seconde. */
    private fun ouvrirLeSpectreEnGrand() {
        ModeTele.ouvrir(this) {
            val c = controleur
            val element = c?.currentMediaItem
            if (c == null || element == null) ModeTele.Affiche("", null, null)
            else {
                val fiche = element.mediaMetadata
                val nom = (fiche.station ?: fiche.title ?: "").toString()
                val titre = if (element.estUnEpisode) fiche.artist?.toString()
                else c.mediaMetadata.title?.toString()?.takeIf { it.isNotBlank() && it != nom }
                ModeTele.Affiche(nom, titre, fiche.artworkUri?.takeIf { !org.unicornradio.app.lecture.estLeLogoParDefaut(it) })
            }
        }
    }

    /**
     * Un appui long sur la ligne de lecture d'une station : le menu de la
     * station, comme dans la liste, pour la ranger sans aller la chercher.
     * La fiche vient de ma liste, sinon de la recherche, sinon de ce que le
     * lecteur jouait.
     */
    private fun surLaLigneDeLectureLong(): Boolean {
        val element = controleur?.currentMediaItem ?: return false
        if (element.estUnEpisode) return false
        val uuid = element.mediaId
        lifecycleScope.launch {
            val station = withContext(Dispatchers.IO) {
                val racine = maListe.charger()
                (racine?.let { r -> r.stations + r.tousLesDossiers().flatMap { it.stations } })?.firstOrNull { it.uuid == uuid }
                    ?: resultats.firstOrNull { it.uuid == uuid }
                    ?: org.unicornradio.app.lecture.DerniereEcoute.station(this@MainActivity)?.takeIf { it.uuid == uuid }
            } ?: return@launch
            menuStation(station, depuisLaLecture = true)
        }
        return true
    }

    /** Un appui sur les textes de la ligne de lecture : les titres passés d'une station, la liste de lecture pour un épisode. */
    private fun surLaLigneDeLecture() {
        val c = controleur ?: return
        val element = c.currentMediaItem ?: return
        if (element.estUnEpisode) {
            ouvrirLaFile()
            return
        }
        // Un enregistrement : ni titres passés ni station à montrer.
        if (element.mediaId.startsWith(org.unicornradio.app.enregistrement.Enregistrements.PREFIXE)) return
        val nom = element.mediaMetadata.station?.toString() ?: return
        val enCours = c.mediaMetadata.title?.toString()?.takeIf { it.isNotBlank() && it != nom }
        montrerLesPrecedents(element.mediaId, nom, enCours)
    }

    /**
     * « Précédemment » : les titres que la station a annoncés pendant qu'on
     * l'écoutait, notés par le service, et, apparié, ceux que le serveur de
     * la maison a vus s'il écoute la même station, sans attendre plus de
     * trois secondes. Le titre en cours n'y est pas, il est déjà sous le nom.
     */
    private fun montrerLesPrecedents(uuid: String, nom: String, enCours: String?) {
        // Un seul « Précédemment » : les appuis pendant l'attente du serveur, ou fenêtre ouverte, ne font rien.
        if (precedentsOuverts) return
        precedentsOuverts = true
        lifecycleScope.launch {
          try {
            val tous = withContext(Dispatchers.IO) {
                val locaux = Precedents.pour(this@MainActivity, uuid)
                val adresse = serveur.adresseActive
                val jeton = serveur.jeton
                val duServeur = if (serveur.apparie && adresse != null && jeton != null) {
                    try {
                        ClientServeur.titres(adresse, jeton, uuid)
                    } catch (e: Exception) {
                        Log.i(Fichiers.JOURNAL, "précédents : rien du serveur : ${e.message}")
                        emptyList()
                    }
                } else emptyList()
                Precedents.reunir(locaux, duServeur).filter { it.titre != enCours }
            }
            // Un cœur devant les titres aimés ; un appui aime ou n'aime plus, la fenêtre reste : on en aime plusieurs à la suite.
            val heure = SimpleDateFormat("HH:mm", Locale.getDefault())
            fun ligne(p: Precedents.Titre): String {
                val coeur = if (TitresAimes.estAime(this@MainActivity, p.titre, uuid)) "♥ " else ""
                return "${heure.format(Date(p.le))}   $coeur${p.titre}"
            }
            val boite = MaterialAlertDialogBuilder(this@MainActivity).setTitle(getString(R.string.precedemment, nom))
            if (tous.isEmpty()) {
                boite.setMessage(R.string.precedemment_rien)
            } else {
                val lignes = tous.map(::ligne).toMutableList()
                val adaptateur = android.widget.ArrayAdapter(this@MainActivity, android.R.layout.simple_list_item_1, lignes)
                val liste = android.widget.ListView(this@MainActivity).apply {
                    adapter = adaptateur
                    setOnItemClickListener { _, _, i, _ ->
                        aimer(tous[i].titre, nom, uuid)
                        lignes[i] = ligne(tous[i])
                        adaptateur.notifyDataSetChanged()
                    }
                    // Le menu du titre, comme pour un titre aimé ; la liste reste ouverte derrière.
                    setOnItemLongClickListener { _, _, i, _ ->
                        menuDuTitre(tous[i].titre, retirer = null, ensuite = {})
                        true
                    }
                }
                boite.setMessage(R.string.precedemment_indice).setView(liste)
            }
            boite.setPositiveButton(android.R.string.ok, null)
                .setOnDismissListener { precedentsOuverts = false }
                .show()
          } catch (e: Throwable) {
            precedentsOuverts = false
            throw e
          }
        }
    }

    /** Vrai de l'appui sur la ligne de lecture à la fermeture de « Précédemment ». */
    private var precedentsOuverts = false

    // ---- Les titres aimés ----

    /** Le cœur de la ligne de lecture : le titre que la station annonce, aimé ou plus. Sans titre, la loupe : Shazam. */
    private fun aimerLeTitreEnCours() {
        val c = controleur ?: return
        val element = c.currentMediaItem ?: return
        if (element.estUnEpisode) return
        // Sans station (un enregistrement) ou sans titre : la loupe, Shazam.
        val nom = element.mediaMetadata.station?.toString()
        val titre = nom?.let { n -> c.mediaMetadata.title?.toString()?.takeIf { it.isNotBlank() && it != n } }
        if (nom == null || titre == null) {
            org.unicornradio.app.lecture.Shazam.identifier(this)
            return
        }
        aimer(titre, nom, element.mediaId)
        rafraichirLecture()
    }

    private fun aimer(titre: String, station: String, uuid: String) {
        val aime = TitresAimes.basculer(this, titre, station, uuid)
        Toast.makeText(this, getString(if (aime) R.string.titre_aime else R.string.titre_plus_aime, titre), Toast.LENGTH_SHORT).show()
    }

    /** « Titres aimés… » : le plus récent en tête, la station et le jour dessous ; un appui, ce qu'on peut en faire. */
    private fun montrerLesTitresAimes() {
        if (TitresAimes.tous(this).isEmpty()) {
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.titres_aimes)
                .setMessage(R.string.titres_aimes_rien)
                .setPositiveButton(android.R.string.ok, null)
                .show()
            return
        }
        val quand = java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.MEDIUM, java.text.DateFormat.SHORT)
        fenetreDeLignes(getString(R.string.titres_aimes), chaqueSeconde = false, fermer = {}) {
            TitresAimes.tous(this).map { t ->
                Ligne(
                    titre = t.titre,
                    detail = "${t.station} · ${quand.format(Date(t.le))}",
                    surAppui = { menuDuTitre(t.titre, retirer = { TitresAimes.retirer(this, t) }, ensuite = ::montrerLesTitresAimes) },
                )
            }
        }
    }

    /**
     * Le menu d'un titre, aimé ou passé : le chercher dans une appli de musique, le partager, le
     * copier, et, aimé, le retirer. Après chaque geste, `ensuite` : la liste d'où l'on vient.
     */
    private fun menuDuTitre(titre: String, retirer: (() -> Unit)?, ensuite: () -> Unit) {
        // L'appli de musique choisie pour toujours : un appui y cherche ; « dans une autre » rouvre le choix.
        val fixee = Musique.fixee(this)
        val actions = mutableListOf<Pair<String, () -> Unit>>()
        if (fixee == null) {
            actions += getString(R.string.chercher_dans) to { choisirLaMusique(titre, ensuite) }
        } else {
            val service = Musique.parId(fixee)
            val nom = service?.nom
            actions += (if (nom == null) getString(R.string.chercher_sur_le_web) else getString(R.string.chercher_dans_x, nom)) to
                { Musique.chercher(this, service, titre); ensuite() }
            actions += getString(R.string.chercher_ailleurs) to { choisirLaMusique(titre, ensuite) }
        }
        actions += getString(R.string.partager) to {
            startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, titre), null))
            ensuite()
        }
        actions += getString(R.string.copier_le_titre) to {
            getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText(titre, titre))
            Toast.makeText(this, R.string.titre_copie, Toast.LENGTH_SHORT).show()
            ensuite()
        }
        if (retirer != null) actions += getString(R.string.retirer) to { retirer(); ensuite() }
        MaterialAlertDialogBuilder(this)
            .setTitle(titre)
            .setItems(actions.map { it.first }.toTypedArray()) { _, i -> actions[i].second() }
            .setNegativeButton(R.string.annuler) { _, _ -> ensuite() }
            .setOnCancelListener { ensuite() }
            .show()
    }

    /**
     * « Chercher dans… » : les applis de musique installées, la dernière en tête, « Sur le web » en
     * dernier. « Toujours celle-ci » cochée, l'appli touchée devient celle du premier choix ;
     * décochée, l'appli demande à chaque fois. Puis `ensuite`, la liste d'où l'on vient.
     */
    private fun choisirLaMusique(titre: String, ensuite: () -> Unit) {
        val services = Musique.proposees(this)
        val noms = services.map { it?.nom ?: getString(R.string.sur_le_web) }.toTypedArray()
        val toujours = com.google.android.material.checkbox.MaterialCheckBox(this).apply {
            setText(R.string.toujours_celle_ci)
            isChecked = Musique.fixee(this@MainActivity) != null
        }
        val cadre = android.widget.FrameLayout(this).apply {
            val marge = (20 * resources.displayMetrics.density).toInt()
            setPadding(marge, 0, marge, 0)
            addView(toujours)
        }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.chercher_dans)
            .setItems(noms) { _, i ->
                val s = services[i]
                Musique.fixer(this, if (toujours.isChecked) (s?.id ?: Musique.WEB) else null)
                Musique.chercher(this, s, titre)
                ensuite()
            }
            .setView(cadre)
            .setNegativeButton(R.string.annuler) { _, _ -> ensuite() }
            .setOnCancelListener { ensuite() }
            .show()
    }

    /** La minuterie d'extinction : un menu de durées, et « Annuler » quand elle court. */
    private fun choisirLaMinuterie() {
        val durees = listOf(15, 30, 45, 60, 90)
        val noms = durees.map { getString(R.string.minuterie_minutes, it) }.toMutableList()
        if (Extinction.active) noms += getString(R.string.minuterie_annuler)
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.minuterie)
            .setItems(noms.toTypedArray()) { _, i ->
                if (i < durees.size) {
                    Extinction.programmer(durees[i])
                    Toast.makeText(this, getString(R.string.minuterie_arret_dans, durees[i]), Toast.LENGTH_SHORT).show()
                } else {
                    Extinction.annuler()
                }
                rafraichirLaMinuterie()
            }
            .setNegativeButton(R.string.annuler, null)
            .show()
    }

    /** L'icône de la minuterie, colorée quand elle court, et les minutes qui restent dessous. */
    private fun rafraichirLaMinuterie() {
        val restantes = Extinction.minutesRestantes
        lectureMinuterieEtat.visibility = if (restantes != null) View.VISIBLE else View.GONE
        lectureMinuterieEtat.text = restantes?.let { getString(R.string.minuterie_court, it) } ?: ""
        val couleur = MaterialColors.getColor(
            lectureMinuterieIcone,
            if (restantes != null) androidx.appcompat.R.attr.colorPrimary else com.google.android.material.R.attr.colorOnSurfaceVariant,
        )
        lectureMinuterieIcone.imageTintList = ColorStateList.valueOf(couleur)
        minuterie.removeCallbacks(ticMinuterie)
        if (restantes != null) minuterie.postDelayed(ticMinuterie, 30_000)
    }

    /** Le nom de l'enceinte ou de la TV Cast qui joue, tel qu'elle le donne. */
    private fun nomDeLEnceinte(): String = try {
        @Suppress("DEPRECATION")
        com.google.android.gms.cast.framework.CastContext.getSharedInstance()?.sessionManager?.currentCastSession?.castDevice?.friendlyName
    } catch (e: Throwable) {
        null
    } ?: getString(R.string.une_enceinte)

    private fun rafraichirLecture() {
        val c = controleur
        val element = c?.currentMediaItem
        if (c == null || element == null) {
            lecture.visibility = View.GONE
            lectureSpectre.visibility = View.GONE
            adaptateur.enCours = null
            return
        }
        lecture.visibility = View.VISIBLE
        // Sur une enceinte Cast, le son ne passe plus par le téléphone : ni spectre, ni égaliseur.
        val surEnceinte = c.deviceInfo.playbackType == androidx.media3.common.DeviceInfo.PLAYBACK_TYPE_REMOTE
        lectureSpectre.visibility = if (org.unicornradio.app.lecture.Spectre.visible && !surEnceinte) View.VISIBLE else View.GONE
        barre.menu.findItem(R.id.egaliseur)?.isEnabled = !surEnceinte
        barre.menu.findItem(R.id.spectre)?.isEnabled = !surEnceinte
        val fiche = element.mediaMetadata
        val episode = element.estUnEpisode
        val nom = (fiche.station ?: fiche.title ?: "").toString()
        // Un point rouge devant le nom tant que la station s'enregistre (correctif 080).
        lectureNom.text = if (!episode && org.unicornradio.app.enregistrement.ServiceEnregistrement.enregistre(element.mediaId)) {
            android.text.SpannableString("● $nom").apply {
                setSpan(android.text.style.ForegroundColorSpan(0xFFD32F2F.toInt()), 0, 1, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        } else nom
        // Le titre du flux : ce que le lecteur combine, quand il diffère du nom de la station. Pour un épisode, le podcast.
        val titre = if (episode) fiche.artist?.toString() else c.mediaMetadata.title?.toString()?.takeIf { it.isNotBlank() && it != nom }
        val erreur = c.playerError
        lectureEtat.text = when {
            erreur != null -> getString(R.string.injoignable, erreur.errorCodeName.removePrefix("ERROR_CODE_"))
            c.playbackState == Player.STATE_BUFFERING -> getString(R.string.connexion)
            c.isPlaying -> titre ?: getString(R.string.en_direct)
            c.playbackState == Player.STATE_READY -> if (episode) titre ?: getString(R.string.en_pause) else getString(R.string.en_pause)
            c.playbackState == Player.STATE_ENDED -> titre ?: ""
            else -> ""
        }.let { etat -> if (surEnceinte) getString(R.string.sur_l_enceinte, nomDeLEnceinte(), etat).trimEnd(' ', '·') else etat }
        // Pour un épisode, la barre d'avancement, rafraîchie chaque seconde tant que l'écran est là.
        // Un enregistrement aussi (correctif 080) : un fichier où l'on avance et recule.
        val unFichier = episode || element.mediaId.startsWith(org.unicornradio.app.enregistrement.Enregistrements.PREFIXE)
        lectureAvancement.visibility = if (unFichier) View.VISIBLE else View.GONE
        minuterie.removeCallbacks(avancement)
        if (unFichier) { rafraichirAvancement(); minuterie.postDelayed(avancement, 1_000) }
        if (episode) lectureVitesse.text = org.unicornradio.app.lecture.Vitesse.texte(this, org.unicornradio.app.lecture.Vitesse.lue(this))
        // Le cœur, pour une station qui annonce un titre : plein s'il est déjà aimé. Sans titre, pendant
        // l'écoute, la loupe de Shazam à sa place, s'il est installé (correctif 079).
        if (!episode && titre != null) {
            lectureAime.visibility = View.VISIBLE
            val aime = TitresAimes.estAime(this, titre, element.mediaId)
            lectureAime.setImageResource(if (aime) R.drawable.ic_coeur else R.drawable.ic_coeur_vide)
            lectureAime.contentDescription = getString(R.string.aimer_ce_titre)
        } else if (!episode && c.isPlaying && org.unicornradio.app.lecture.Shazam.installe(this)) {
            lectureAime.visibility = View.VISIBLE
            lectureAime.setImageResource(R.drawable.ic_identifier)
            lectureAime.contentDescription = getString(R.string.identifier_shazam)
        } else {
            lectureAime.visibility = View.GONE
        }
        rafraichirLeSon()
        val enLecture = c.playWhenReady && erreur == null
        lectureBouton.setImageResource(if (enLecture) R.drawable.ic_pause else R.drawable.ic_lecture)
        lectureBouton.contentDescription = getString(if (enLecture) R.string.pause else R.string.lire)
        // Un enregistrement : seul dans le lecteur, ni précédent ni suivant ; le stop pour revenir au direct.
        val unEnregistrement = element.mediaId.startsWith(org.unicornradio.app.enregistrement.Enregistrements.PREFIXE)
        lecturePrecedent.visibility = if (unEnregistrement) View.GONE else View.VISIBLE
        lectureSuivant.visibility = if (unEnregistrement) View.GONE else View.VISIBLE
        lectureDirect.visibility = if (unEnregistrement) View.VISIBLE else View.GONE
        // Grisés quand il n'y a rien derrière ou devant.
        lecturePrecedent.isEnabled = c.hasPreviousMediaItem()
        lecturePrecedent.alpha = if (lecturePrecedent.isEnabled) 1f else 0.3f
        lectureSuivant.isEnabled = c.hasNextMediaItem()
        lectureSuivant.alpha = if (lectureSuivant.isEnabled) 1f else 0.3f
        rafraichirLaMinuterie()

        lectureInitiales.text = nom.split(Regex("\\s+")).filter { it.isNotEmpty() }
            .take(2).joinToString("") { it.first().uppercaseChar().toString() }
        lectureInitiales.visibility = View.VISIBLE
        // Le logo par défaut est pour le lecteur d'Android ; ici, sans logo, les initiales.
        val logo = fiche.artworkUri?.takeIf { !org.unicornradio.app.lecture.estLeLogoParDefaut(it) }
        if (logo != null) {
            lectureLogo.load(logo) { listener(onSuccess = { _, _ -> lectureInitiales.visibility = View.GONE }) }
        } else {
            lectureLogo.setImageDrawable(null)
        }
        adaptateur.enCours = element.mediaId
    }
}
