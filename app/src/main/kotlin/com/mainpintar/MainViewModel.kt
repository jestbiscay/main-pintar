package com.mainpintar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor() : ViewModel() {

    private val _isSignedIn = MutableStateFlow(false)
    val isSignedIn = _isSignedIn.asStateFlow()

    private val _isParent = MutableStateFlow(false)
    val isParent = _isParent.asStateFlow()

    private val _currentChildId = MutableStateFlow<String?>(null)
    val currentChildId = _currentChildId.asStateFlow()

    fun onSignIn(role: UserRole) {
        _isSignedIn.value = true
        _isParent.value = role == UserRole.PARENT
    }

    fun signOut() {
        _isSignedIn.value = false
        _isParent.value = false
        _currentChildId.value = null
    }

    fun setCurrentChild(childId: String) {
        _currentChildId.value = childId
    }
}

enum class UserRole {
    PARENT, CHILD
}

