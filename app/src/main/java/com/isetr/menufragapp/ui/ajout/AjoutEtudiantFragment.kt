package com.isetr.menufragapp.ui.ajout

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.isetr.menufragapp.data.Etudiant
import com.isetr.menufragapp.databinding.FragmentAjoutEtudiantBinding
import com.isetr.menufragapp.viewModel.EtudiantViewModel

class AjoutEtudiantFragment : Fragment() {

    private var _binding: FragmentAjoutEtudiantBinding? = null
    // 🎯 Important : utilise activityViewModels() pour partager l'instance avec les autres fragments
    private val etudiantViewModel: EtudiantViewModel by activityViewModels()
    // This property is only valid between onCreateView and onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAjoutEtudiantBinding.inflate(inflater, container, false)
        val root: View = binding.root
        return root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.boutonAjouter.setOnClickListener {
            ajouterEtudiant()
        }
        
        // Observer le résultat de l'ajout
        observeAddResult()
    }
    

    private fun observeAddResult() {
        etudiantViewModel.addResult.observe(viewLifecycleOwner) { etudiant ->
            if (etudiant != null) {
                Toast.makeText(
                    requireContext(),
                    "Étudiant ajouté avec succès : ${etudiant.nom} ${etudiant.prenom}",
                    Toast.LENGTH_SHORT
                ).show()
                clearForm()
            }
        }
        
        etudiantViewModel.errorMessage.observe(viewLifecycleOwner) { errorMsg ->
            if (errorMsg != null && etudiantViewModel.addResult.value == null) {
                Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun ajouterEtudiant() {
        val cinText = binding.editTextCin.text.toString()
        val nom = binding.editTextNom.text.toString()
        val prenom = binding.editTextPrenom.text.toString()
        val mail = binding.editTextMail.text.toString()
        val password = binding.editTextPassword.text.toString()
        val classe = binding.editTextClasse.text.toString()

        if (cinText.isBlank() || nom.isBlank() || prenom.isBlank() ||
            mail.isBlank() || password.isBlank() || classe.isBlank()) {
            Toast.makeText(
                requireContext(),
                "Veuillez remplir tous les champs",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        
        val cin = cinText.toIntOrNull()
        if (cin == null) {
            Toast.makeText(
                requireContext(),
                "Le CIN doit être un nombre valide",
                Toast.LENGTH_SHORT
            ).show()
            binding.inputLayoutCin.error = "Nombre invalide"
            return
        }
        
        val nouvelEtudiant = Etudiant(
            cin = cin,
            nom = nom,
            prenom = prenom,
            email = mail,
            password = password,
            classe = classe
        )

        etudiantViewModel.addNewEtudiant(nouvelEtudiant)
    }
    
    /**
     * Nettoie tous les champs du formulaire
     */
    private fun clearForm() {
        binding.editTextCin.text?.clear()
        binding.editTextNom.text?.clear()
        binding.editTextPrenom.text?.clear()
        binding.editTextMail.text?.clear()
        binding.editTextPassword.text?.clear()
        binding.editTextClasse.text?.clear()
        binding.inputLayoutCin.error = null
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}