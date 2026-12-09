package com.wacom.pdfsample.screens.viewmodel

import android.graphics.Bitmap
import android.util.Size
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class DocumentPageViewModel : ViewModel() {
    private val _pageSize = MutableLiveData<List<Size>>()
    val pageSize: LiveData<List<Size>> = _pageSize

    private val _pagesCount = MutableLiveData<Int>()
    val pagesCount: LiveData<Int> = _pagesCount

    private val _pageHash = MutableLiveData<String>()
    val pageHash: LiveData<String> = _pageHash

    private val _pageInfo = MutableLiveData<String>()
    val pageInfo: LiveData<String> = _pageInfo

    private val _renderingBitmap = MutableLiveData<Bitmap?>()
    val renderingBitmap: LiveData<Bitmap?> = _renderingBitmap

    fun setRenderingBitmap(bitmap: Bitmap?) {
        _renderingBitmap.value = bitmap
    }

    fun getRenderingBitmap(): Bitmap? {
        return _renderingBitmap.value
    }

    private val _filePermissons = MutableLiveData<String>()
    val filePermissions: LiveData<String> = _filePermissons

    fun setFilePermissions(permissions: String) {
        _filePermissons.value = permissions
    }

    fun getFilePermissions(): String? {
        return _filePermissons.value
    }

    fun setPageInfo(info: String) {
        _pageInfo.value = info
    }

    fun getPageInfo(): String? {
        return _pageInfo.value
    }

    fun setPageHash(hash: String) {
        _pageHash.value = hash
    }

    fun getPageHash(): String? {
        return _pageHash.value
    }

    fun setPagesCount(num: Int) {
        _pagesCount.value = num
    }

    fun getPagesCount(): Int? {
        return _pagesCount.value
    }

    fun setPageSize(sizes: List<Size>) {
        _pageSize.value = sizes
    }

    fun getPageSize(): List<Size>? {
        return _pageSize.value
    }
}