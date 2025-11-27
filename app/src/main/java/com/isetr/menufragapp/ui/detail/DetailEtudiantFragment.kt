package com.isetr.menufragapp.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.isetr.menufragapp.R
import com.isetr.menufragapp.data.Etudiant
import com.isetr.menufragapp.databinding.FragmentDetailEtudiantBinding
import com.isetr.menufragapp.viewModel.EtudiantViewModel

class DetailEtudiantFragment : Fragment() {

    private var _binding: FragmentDetailEtudiantBinding? = null
    private val binding get() = _binding!!
    private val etudiantViewModel: EtudiantViewModel by activityViewModels()
    private var currentEtudiant: Etudiant? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailEtudiantBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        observeSelectedStudent()
        setupButtons()
        observeUpdateResult()
        observeDeleteResult()
    }

    private fun observeSelectedStudent() {
        etudiantViewModel.etudiantSelectionne.observe(viewLifecycleOwner) { etudiant ->
            etudiant?.let {
                currentEtudiant = it
                populateFields(it)
            }
        }
    }

    private fun populateFields(etudiant: Etudiant) {
        binding.editTextCin.setText(etudiant.cin.toString())
        binding.editTextNom.setText(etudiant.nom)
        binding.editTextPrenom.setText(etudiant.prenom)
        binding.editTextMail.setText(etudiant.email)
        binding.editTextPassword.setText(etudiant.password)
        binding.editTextClasse.setText(etudiant.classe)
    }

    private fun setupButtons() {
        binding.boutonUpdate.setOnClickListener {
            updateEtudiant()
        }

        binding.boutonDelete.setOnClickListener {
            deleteEtudiant()
        }
    }

    private fun updateEtudiant() {
        val cin = currentEtudiant?.cin ?: return
        val nom = binding.editTextNom.text.toString()
        val prenom = binding.editTextPrenom.text.toString()
        val mail = binding.editTextMail.text.toString()
        val password = binding.editTextPassword.text.toString()
        val classe = binding.editTextClasse.text.toString()

        if (nom.isBlank() || prenom.isBlank() || mail.isBlank() || 
            password.isBlank() || classe.isBlank()) {
            Toast.makeText(
                requireContext(),
                "Veuillez remplir tous les champs",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val updatedEtudiant = Etudiant(
            cin = cin,
            nom = nom,
            prenom = prenom,
            email = mail,
            password = password,
            classe = classe
        )

        etudiantViewModel.updateEtudiant(updatedEtudiant)
    }

    private fun deleteEtudiant() {
        val cin = currentEtudiant?.cin ?: return

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Confirmation")
            .setMessage("Voulez-vous vraiment supprimer cet étudiant ?")
            .setPositiveButton("Oui") { _, _ ->
                etudiantViewModel.deleteEtudiant(cin)
            }
            .setNegativeButton("Non", null)
            .show()
    }

    private fun observeUpdateResult() {
        etudiantViewModel.updateResult.observe(viewLifecycleOwner) { etudiant ->
            if (etudiant != null) {
                Toast.makeText(
                    requireContext(),
                    "Étudiant mis à jour avec succès",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        etudiantViewModel.errorMessage.observe(viewLifecycleOwner) { errorMsg ->
            if (errorMsg != null && etudiantViewModel.updateResult.value == null) {
                Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun observeDeleteResult() {
        etudiantViewModel.deleteResult.observe(viewLifecycleOwner) { success ->
            if (success == true) {
                Toast.makeText(
                    requireContext(),
                    "Étudiant supprimé avec succès",
                    Toast.LENGTH_SHORT
                ).show()
                findNavController().popBackStack()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
