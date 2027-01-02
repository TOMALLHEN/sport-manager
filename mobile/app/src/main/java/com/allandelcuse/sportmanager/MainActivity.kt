package com.allandelcuse.sportmanager

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isInvisible
import androidx.core.view.isVisible
import androidx.fragment.app.FragmentManager
import com.allandelcuse.sportmanager.databinding.ActivityMainBinding
import com.allandelcuse.sportmanager.fragments.AccueilFragment
import com.allandelcuse.sportmanager.fragments.EquipesFragment
import com.allandelcuse.sportmanager.fragments.JoueursFragment
import com.allandelcuse.sportmanager.fragments.MatchsFragment

class MainActivity : AppCompatActivity() {
    lateinit var vueActivite: ActivityMainBinding

    // Attendre la réponse avant la première requête vers le serveur local.
    private val demanderReseau =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            if (supportFragmentManager.findFragmentById(R.id.conteneur_ecran) == null) {
                changerOnglet(R.id.accueil)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        vueActivite = ActivityMainBinding.inflate(layoutInflater)
        setContentView(vueActivite.root)
        ViewCompat.setOnApplyWindowInsetsListener(vueActivite.root) { vue, marges ->
            val zones =
                WindowInsetsCompat.Type.systemBars() or
                    WindowInsetsCompat.Type.ime() or
                    WindowInsetsCompat.Type.displayCutout()
            val espace = marges.getInsets(zones)
            vue.setPadding(espace.left, espace.top, espace.right, espace.bottom)
            WindowInsetsCompat.CONSUMED
        }
        vueActivite.boutonRetour.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        supportFragmentManager.addOnBackStackChangedListener { actualiserRetour() }
        actualiserRetour()
        vueActivite.barreNavigation.setOnItemSelectedListener { item ->
            afficherTrait(item.itemId)
            changerOnglet(item.itemId)
            true
        }
        // Android restaure déjà le fragment affiché après une rotation.

        if (savedInstanceState == null) {
            if (
                Build.VERSION.SDK_INT >= 37 &&
                    checkSelfPermission(Manifest.permission.ACCESS_LOCAL_NETWORK) !=
                        PackageManager.PERMISSION_GRANTED
            ) {
                demanderReseau.launch(Manifest.permission.ACCESS_LOCAL_NETWORK)
            } else {
                changerOnglet(R.id.accueil)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        afficherTrait(vueActivite.barreNavigation.selectedItemId)
    }

    private fun afficherTrait(id: Int) {
        vueActivite.traitAccueil.isInvisible = id != R.id.accueil
        vueActivite.traitEquipes.isInvisible = id != R.id.equipes
        vueActivite.traitJoueurs.isInvisible = id != R.id.joueurs
        vueActivite.traitMatchs.isInvisible = id != R.id.matchs
    }

    private fun actualiserRetour() {
        vueActivite.boutonRetour.isVisible = supportFragmentManager.backStackEntryCount > 0
    }

    private fun changerOnglet(id: Int) {
        val page =
            when (id) {
                R.id.equipes -> EquipesFragment()
                R.id.joueurs -> JoueursFragment()
                R.id.matchs -> MatchsFragment()
                else -> AccueilFragment()
            }
        // Chaque onglet repart de sa liste. Les fiches seules alimentent la pile Retour.
        supportFragmentManager.popBackStackImmediate(
            null as String?,
            FragmentManager.POP_BACK_STACK_INCLUSIVE,
        )
        supportFragmentManager.beginTransaction().replace(R.id.conteneur_ecran, page).commit()
    }
}
