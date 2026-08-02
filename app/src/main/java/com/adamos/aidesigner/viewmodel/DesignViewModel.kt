package com.adamos.aidesigner.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.adamos.aidesigner.model.*
import com.adamos.aidesigner.model.BodyShape
import com.adamos.aidesigner.model.Gender
import com.adamos.aidesigner.model.ModelCriteria
import com.adamos.aidesigner.repository.DesignRepository
import com.adamos.aidesigner.util.Constants
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class DesignViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DesignRepository(application)

    // Fabric image URI
    private val _fabricImageUri = MutableLiveData<Uri?>()
    val fabricImageUri: LiveData<Uri?> = _fabricImageUri

    // Selected garment type
    private val _selectedGarmentType = MutableLiveData<GarmentType>()
    val selectedGarmentType: LiveData<GarmentType> = _selectedGarmentType

    // Generation status
    private val _generationStatus = MutableLiveData<GenerationStatus>()
    val generationStatus: LiveData<GenerationStatus> = _generationStatus

    // Generated designs
    private val _designResults = MutableLiveData<List<DesignResult>>()
    val designResults: LiveData<List<DesignResult>> = _designResults

    // Fabric description
    private val _fabricDescription = MutableLiveData("")
    val fabricDescription: LiveData<String> = _fabricDescription

    // Fabric color
    private val _fabricColor = MutableLiveData("")
    val fabricColor: LiveData<String> = _fabricColor

    // Model Criteria
    private val _modelCriteria = MutableLiveData(ModelCriteria())
    val modelCriteria: LiveData<ModelCriteria> = _modelCriteria

    // Number of designs
    private val _numDesigns = MutableLiveData(Constants.DEFAULT_NUM_DESIGNS)
    val numDesigns: LiveData<Int> = _numDesigns

    init {
        _selectedGarmentType.value = GarmentType.SHIRT
        _generationStatus.value = GenerationStatus()
    }

    fun setFabricImage(uri: Uri?) {
        _fabricImageUri.value = uri
    }

    fun selectGarmentType(type: GarmentType) {
        _selectedGarmentType.value = type
    }

    fun setFabricDescription(description: String) {
        _fabricDescription.value = description
    }

    fun setFabricColor(color: String) {
        _fabricColor.value = color
    }

    fun setGender(gender: Gender) {
        _modelCriteria.value = _modelCriteria.value?.copy(gender = gender)
    }

    fun setBodyShape(shape: BodyShape) {
        _modelCriteria.value = _modelCriteria.value?.copy(bodyShape = shape)
    }

    fun setWeightDescription(weight: String) {
        _modelCriteria.value = _modelCriteria.value?.copy(weightDescription = weight)
    }

    fun setNumDesigns(count: Int) {
        _numDesigns.value = count
    }

    /**
     * Generate designs using Pollinations AI (FREE)
     */
    fun generateDesigns() {
        val garmentType = _selectedGarmentType.value ?: return
        
        // Reset state
        _generationStatus.value = GenerationStatus(isGenerating = true, progress = 0, message = "Starting...")
        _designResults.value = emptyList()

        val description = if (_fabricDescription.value.isNullOrBlank()) "high-quality" else _fabricDescription.value!!
        val color = if (_fabricColor.value.isNullOrBlank()) "" else _fabricColor.value!!

        viewModelScope.launch {
            repository.generateWithPollinations(
                fabricImageUri = _fabricImageUri.value,
                garmentType = garmentType,
                fabricDescription = description,
                fabricColor = color,
                modelCriteria = _modelCriteria.value ?: ModelCriteria(),
                numDesigns = _numDesigns.value ?: 4
            ).collectLatest { status ->
                _generationStatus.value = status
                if (status.results.isNotEmpty()) {
                    // Create a new list instance to ensure DiffUtil triggers correctly
                    _designResults.value = status.results.toList()
                }
            }
        }
    }

    fun toggleFavorite(design: DesignResult) {
        val current = _designResults.value?.map {
            if (it.id == design.id) it.copy(isFavorite = !it.isFavorite) else it
        } ?: emptyList()
        _designResults.value = current
    }

    fun resetGeneration() {
        _generationStatus.value = GenerationStatus()
        _designResults.value = emptyList()
    }
}
