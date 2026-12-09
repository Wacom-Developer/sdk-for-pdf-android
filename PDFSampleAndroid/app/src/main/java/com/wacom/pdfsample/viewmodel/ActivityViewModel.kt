package com.wacom.pdfsample.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.wacom.pdfsample.BuildConfig

class ActivityViewModel : ViewModel() {

    private val _selectedPdfURI = MutableLiveData<String?>()
    val selectedPdfURI: LiveData<String?> = _selectedPdfURI

    private val _selectedPdfName = MutableLiveData<String?>()
    val selectedPdfName: LiveData<String?> = _selectedPdfName

    private val _pdfPassword = MutableLiveData<String?>()
    val pdfPassword: LiveData<String?> = _pdfPassword

    private val _showPassword = MutableLiveData<Boolean?>()
    val showPassword: LiveData<Boolean?> = _showPassword

    private val _license = MutableLiveData(BuildConfig.LICENSE_KEY)
    val license: LiveData<String?> = _license

    fun setLicense(licenseKey: String) {
        _license.value = licenseKey
    }

    fun getLicense(): String? {
        return _license.value
    }

    fun setPdfUri(uri: String, name: String) {
        _selectedPdfURI.value = uri
        _selectedPdfName.value = name
    }

    fun clearPdfUri() {
        _selectedPdfURI.value = null
    }

    fun setPdfPass(pass: String) {
        _pdfPassword.value = pass
    }

    fun clearPdfPass() {
        _pdfPassword.value = null
    }

    fun setShowPassword(show: Boolean) {
        _showPassword.value = show
    }

    fun clearShowPassword() {
        _showPassword.value = null
    }
}