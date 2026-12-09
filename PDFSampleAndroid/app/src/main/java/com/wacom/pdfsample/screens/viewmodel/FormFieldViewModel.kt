package com.wacom.pdfsample.screens.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class FormFieldViewModel : ViewModel() {
    private val _formFields = MutableLiveData<String>()
    val formFields: LiveData<String> = _formFields

    private val _allSignatures = MutableLiveData<String>()
    val allSignatures: LiveData<String> = _allSignatures

    fun setAllSignatures(allSignatures: String) {
        _allSignatures.value = allSignatures
    }

    fun setFormField(formFields: String) {
        _formFields.value = formFields
    }

    fun getFormField(): LiveData<String> {
        return _formFields
    }
}