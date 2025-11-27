package com.isetr.menufragapp.ui.liste

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.isetr.menufragapp.R
import com.isetr.menufragapp.data.Etudiant
import com.isetr.menufragapp.databinding.FragmentListeEtudiantsBinding
import com.isetr.menufragapp.viewModel.EtudiantViewModel
import kotlin.getValue

class ListeEtudiantsFragment : Fragment() {
    private var _binding: FragmentListeEtudiantsBinding? = null
    private val binding get() = _binding!!
    private lateinit var etudiantAdapter: EtudiantAdapter
    private val etudiantViewModel: EtudiantViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentListeEtudiantsBinding.inflate(inflater, container, false)
        val root: View = binding.root

        return root
    }



    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        fillRecyclerView()
        observeLiveData()
    }
    

    private fun observeLiveData() {
        // Observation des données (RecyclerView)
        etudiantViewModel.etudiants.observe(viewLifecycleOwner) { etudiants ->
            etudiantAdapter.updateList(etudiants)
            // Si on a des données, on affiche la liste et on masque le texte d'erreur
            if (etudiants.isNotEmpty()) {
                binding.recyclerViewEtudiants.visibility = View.VISIBLE
                binding.textError.visibility = View.GONE
            } else if (etudiantViewModel.errorMessage.value == null) {
                // Si la liste est vide, afficher le message "Aucun étudiant trouvé"
                binding.textError.text = "Aucun étudiant trouvé."
                binding.textError.visibility = View.VISIBLE
                binding.recyclerViewEtudiants.visibility = View.GONE
            }
        }
        // Observation des messages d'erreur
        etudiantViewModel.errorMessage.observe(viewLifecycleOwner) { errorMsg ->
            if (errorMsg != null) {
                binding.textError.text = errorMsg
                binding.textError.visibility = View.VISIBLE
                binding.recyclerViewEtudiants.visibility = View.GONE
            } else { // Masquer le texte d'erreur si l'erreur a été effacée
                binding.textError.visibility = View.GONE
            }
        }
    }
    
    private fun fillRecyclerView() {
      
        val recyclerView: RecyclerView = binding.recyclerViewEtudiants
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.setHasFixedSize(true)
        etudiantAdapter = EtudiantAdapter(etudiants = mutableListOf(),
            onItemClicked = { etudiant ->
                Toast.makeText(requireContext(),
                    "Étudiant sélectionné ${etudiant.email}",
                    Toast.LENGTH_SHORT).show()
                // Mettre à jour le LiveData dans le ViewModel
                etudiantViewModel.selectionnerEtudiant(etudiant)
                
                // Navigation dynamique pour éviter les erreurs de compilation R.id
                try {
                    val navController = findNavController()
                    // Essaie de trouver l'ID par son nom
                    val resId = resources.getIdentifier("nav_detail_etudiant", "id", requireContext().packageName)
                    if (resId != 0) {
                        navController.navigate(resId)
                    } else {
                        // Fallback si l'ID n'est pas trouvé (ne devrait pas arriver si le XML est correct)
                        Toast.makeText(requireContext(), "Erreur de navigation: ID non trouvé", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Erreur de navigation: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }

        )
        recyclerView.adapter = etudiantAdapter
    }
}

