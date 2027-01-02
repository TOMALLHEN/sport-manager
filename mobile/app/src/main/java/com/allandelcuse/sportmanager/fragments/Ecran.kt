package com.allandelcuse.sportmanager.fragments

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.allandelcuse.sportmanager.MainActivity
import com.allandelcuse.sportmanager.R
import com.allandelcuse.sportmanager.api.RetrofitClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException

// Les écrans partagent la barre de chargement, les erreurs et la navigation.
open class Ecran(layout: Int) : Fragment(layout) {
    protected val api = RetrofitClient.api
    protected val vuePrincipale
        get() = (requireActivity() as MainActivity).vueActivite

    protected val identifiantFiche
        get() = arguments?.getInt("id") ?: 0

    private var requeteEnCours = false
    private var navigationEnCours = false

    protected fun ouvrirEcran(page: Fragment, id: Int = 0, suivi: Boolean = false) {
        if (navigationEnCours || parentFragmentManager.isStateSaved) return
        navigationEnCours = true
        // Un identifiant suffit pour relire une fiche à jour au retour.
        val parametres = Bundle()
        parametres.putInt("id", id)
        parametres.putBoolean("suivi", suivi)
        page.arguments = parametres
        parentFragmentManager
            .beginTransaction()
            .replace(R.id.conteneur_ecran, page)
            .addToBackStack(null)
            .commit()
    }

    protected fun afficherMessage(texte: String) {
        Toast.makeText(requireContext(), texte, Toast.LENGTH_LONG).show()
    }

    protected fun revenirAvecMessage(texte: String) {
        afficherMessage(texte)
        parentFragmentManager.popBackStack()
    }

    protected fun confirmerSuppression(action: () -> Unit) {
        val dialogue =
            AlertDialog.Builder(requireContext())
                .setTitle(R.string.sm_confirmer)
                .setMessage(R.string.sm_irreversible)
                .setNegativeButton(R.string.sm_annuler, null)
                .setPositiveButton(R.string.supprimer) { _, _ -> action() }
                .show()
        dialogue
            .getButton(android.content.DialogInterface.BUTTON_POSITIVE)
            .setTextColor(requireContext().getColor(R.color.erreur))
    }

    protected fun remplirListe(liste: Spinner, noms: List<String>) {
        liste.adapter =
            ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, noms)
    }

    // La coroutine est annulée dès que la vue disparaît. On ne propose
    // de relancer que les lectures, jamais une écriture au résultat incertain.
    protected fun executerRequete(lecture: Boolean = true, action: suspend () -> Unit) {
        if (requeteEnCours) return
        requeteEnCours = true
        val barre = vuePrincipale
        barre.barreChargement.isVisible = true
        barre.texteErreur.isVisible = false
        barre.boutonReessayer.isVisible = false
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                action()
            } catch (annulation: CancellationException) {
                throw annulation
            } catch (erreur: Exception) {
                android.util.Log.e("SportManager", "Erreur API", erreur)
                if (view == null) return@launch
                barre.texteErreur.text = expliquerErreur(erreur, lecture)
                barre.texteErreur.isVisible = true
                barre.boutonReessayer.isVisible = lecture
                barre.boutonReessayer.setOnClickListener { executerRequete(true, action) }
            } finally {
                requeteEnCours = false
                if (view != null) barre.barreChargement.isVisible = false
            }
        }
    }

    private fun expliquerErreur(erreur: Exception, lecture: Boolean): String {

        if (erreur is HttpException) {
            val corps = erreur.response()?.errorBody()?.string().orEmpty()
            val json =
                try {
                    JSONObject(corps)
                } catch (_: Exception) {
                    JSONObject()
                }
            val detail = json.optString("detail").ifBlank { json.optString("message") }
            val metier =
                detail.startsWith("Impossible de jouer") ||
                        detail.startsWith("Le joueur") ||
                        detail.startsWith("Un des") ||
                        detail.startsWith("Les joueurs") ||
                        detail.endsWith("introuvable")
            if (
                (metier || erreur.code() in 400..499) &&
                detail.length in 1..220 &&
                !detail.contains("Exception") &&
                !detail.contains("SQL") &&
                !detail.contains("\\") &&
                !detail.contains("<")
            ) {
                return detail
            }
            if (erreur.code() in 400..499)
                return "Opération refusée. Vérifiez les informations saisies."
        }
        if (!lecture)
            return "Réponse incertaine. Vérifiez les données ou l’historique avant de recommencer."
        return "Données indisponibles. Vérifiez la connexion au serveur."
    }

    override fun onDestroyView() {
        navigationEnCours = false
        vuePrincipale.boutonReessayer.setOnClickListener(null)
        vuePrincipale.boutonReessayer.isVisible = false
        vuePrincipale.texteErreur.isVisible = false
        vuePrincipale.barreChargement.isVisible = false
        super.onDestroyView()
    }
}
