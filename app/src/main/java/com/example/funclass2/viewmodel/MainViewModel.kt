package com.example.funclass2.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.funclass2.data.local.PreferencesManager

data class MainUiState(
    val isLoggedIn: Boolean = false,
    val realName: String = "",
    val userId: Int = 0,
    val userRole: String = "",
    val isTeacher: Boolean = false
)

class MainViewModel(prefs: PreferencesManager) : ViewModel() {

    private val _uiState = MutableLiveData<MainUiState>()
    val uiState: LiveData<MainUiState> = _uiState

    init {
        refreshState(prefs)
    }

    fun refreshState(prefs: PreferencesManager) {
        val isLoggedIn = prefs.isLoggedIn
        val userRole = prefs.userRole
        _uiState.value = MainUiState(
            isLoggedIn = isLoggedIn,
            realName = prefs.realName,
            userId = prefs.userId,
            userRole = userRole,
            isTeacher = userRole == "2"
        )
    }
}
