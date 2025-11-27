package com.isetr.menufragapp.viewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isetr.menufragapp.data.Etudiant
import com.isetr.menufragapp.network.RetrofitInstance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class EtudiantViewModel : ViewModel() {
    private val _etudiants = MutableLiveData<MutableList<Etudiant>>()
    val etudiants: LiveData<MutableList<Etudiant>> = _etudiants

    val etudiantSelectionne = MutableLiveData<Etudiant?>()
    
    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage
    
    private val _addResult = MutableLiveData<Etudiant?>()
    val addResult: LiveData<Etudiant?> = _addResult
    
    private val _updateResult = MutableLiveData<Etudiant?>()
    val updateResult: LiveData<Etudiant?> = _updateResult
    
    private val _deleteResult = MutableLiveData<Boolean?>()
    val deleteResult: LiveData<Boolean?> = _deleteResult

    init {
        getAllEtudiants()
    }
    
    private fun getAllEtudiants() {
        _errorMessage.postValue(null)
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitInstance.api.getEtudiants()
                val errorMsg = "Erreur de serveur: ${response.code()}"
                if (response.isSuccessful && response.body() != null) {
                    val etudiantsList = response.body()!!
                    if (etudiantsList.isNotEmpty()) {
                        Log.d("API_CALL", "liste étudiant trouvée.")
                        _etudiants.postValue(etudiantsList.toMutableList())
                        _errorMessage.postValue(null)
                    } else {
                        Log.d("API_CALL", "Aucun étudiant trouvé.")
                        _etudiants.postValue(mutableListOf())
                        _errorMessage.postValue("Aucun étudiant trouvé.")
                    }
                } else {
                    _errorMessage.postValue(errorMsg)
                    _etudiants.postValue(mutableListOf())
                    Log.e("API_CALL", errorMsg)
                }
            } catch (e: Exception) {
                val errorMsg = "Erreur de connexion. Vérifiez l'URL de l'API."
                _errorMessage.postValue(errorMsg)
                _etudiants.postValue(mutableListOf())
                Log.e("API_CALL", "Erreur réseau/parsing: ${e.message}", e)
            }
        }
    }
    
    fun addNewEtudiant(newEtudiant: Etudiant) {
        _errorMessage.postValue(null)
        _addResult.postValue(null)
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitInstance.api.addEtudiant(newEtudiant)
                if (response.isSuccessful && response.body() != null) {
                    val createdEtudiant = response.body()
                    _addResult.postValue(createdEtudiant)
                    getAllEtudiants()
                } else {
                    val errorMsg = "Erreur lors de l'ajout (Code: ${response.code()})."
                    _errorMessage.postValue(errorMsg)
                    _addResult.postValue(null)
                    Log.e("API_CALL", errorMsg)
                }
            } catch (e: Exception) {
                val errorMsg = "Erreur réseau lors de l'ajout."
                _errorMessage.postValue(errorMsg)
                _addResult.postValue(null)
                Log.e("API_CALL", "Erreur réseau/parsing (POST): ${e.message}", e)
            }
        }
    }

    fun selectionnerEtudiant(etudiant: Etudiant) {
        etudiantSelectionne.value = etudiant
    }
    
    fun updateEtudiant(etudiant: Etudiant) {
        _errorMessage.postValue(null)
        _updateResult.postValue(null)
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitInstance.api.updateEtudiant(etudiant)
                if (response.isSuccessful && response.body() != null) {
                    val updatedEtudiant = response.body()
                    _updateResult.postValue(updatedEtudiant)
                    getAllEtudiants()
                } else {
                    val errorMsg = "Erreur lors de la mise à jour (Code: ${response.code()})."
                    _errorMessage.postValue(errorMsg)
                    _updateResult.postValue(null)
                    Log.e("API_CALL", errorMsg)
                }
            } catch (e: Exception) {
                val errorMsg = "Erreur réseau lors de la mise à jour."
                _errorMessage.postValue(errorMsg)
                _updateResult.postValue(null)
                Log.e("API_CALL", "Erreur réseau/parsing (PUT): ${e.message}", e)
            }
        }
    }
    
    fun deleteEtudiant(cin: Int) {
        _errorMessage.postValue(null)
        _deleteResult.postValue(null)
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitInstance.api.deleteEtudiant(cin)
                if (response.isSuccessful) {
                    _deleteResult.postValue(true)
                    getAllEtudiants()
                } else {
                    val errorMsg = "Erreur lors de la suppression (Code: ${response.code()})."
                    _errorMessage.postValue(errorMsg)
                    _deleteResult.postValue(false)
                    Log.e("API_CALL", errorMsg)
                }
            } catch (e: Exception) {
                val errorMsg = "Erreur réseau lors de la suppression."
                _errorMessage.postValue(errorMsg)
                _deleteResult.postValue(false)
                Log.e("API_CALL", "Erreur réseau/parsing (DELETE): ${e.message}", e)
            }
        }
    }
}