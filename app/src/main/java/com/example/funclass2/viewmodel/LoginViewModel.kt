package com.example.funclass2.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.funclass2.data.local.PreferencesManager
import com.example.funclass2.data.repository.UserRepository
import kotlinx.coroutines.launch


/*
* LoginViewModel.kt
*
* 职责说明：
* 1. 处理用户登录与注册业务逻辑
* 2. 统一管理LoginUiState
* 3. 控制页面跳转（返回上一级跳转、跳转到注册页）
*
* */


data class LoginUiState(
    val isLoading: Boolean = false,
    val isLoginSuccess: Boolean = false,
    val isRegisterSuccess: Boolean = false,
    val errorMessage: String? = null,
    val isLoggedIn: Boolean = false
)


/*
* 登录页面ViewModel
* 职责：
* 1. 处理用户登录/注册业务逻辑
* 2. 控制页面跳转（返回上一级跳转、跳转到注册页）
* 3. 调用userRepository完成数据请求
* 4. 维护LoginUiState的状态更新
* */
class LoginViewModel(prefs: PreferencesManager) : ViewModel() {

    private val userRepository = UserRepository(prefs)

    private val _uiState = MutableLiveData(LoginUiState())
    val uiState: LiveData<LoginUiState> = _uiState

    private val _navigateBack = MutableLiveData(false)
    val navigateBack: LiveData<Boolean> = _navigateBack

    private val _switchToRegister = MutableLiveData(false)
    val switchToRegister: LiveData<Boolean> = _switchToRegister

//  初始化uiState
    init {
        _uiState.value = _uiState.value?.copy(isLoggedIn = prefs.isLoggedIn)
    }

    /*
    * 执行登录操作
    *
    * Ui变化流程：
    * 1. 立即进入 loading 状态
    * 2. 登陆成功：
    *   - isLoadingSuccess = true
    *   - 关闭loading
    *   - 跳转到上一级页面
    * 3. 登录失败：
    *   - 关闭 loading
    *   - 显示errorMessage
    * @param username 用户名
    * @param password 密码
    *
    * */
    fun login(username: String, password: String) {
        if (username.isEmpty() || password.isEmpty()) {
            _uiState.value = _uiState.value?.copy(errorMessage = "用户名或密码不能为空")
            return
        }

        _uiState.value = _uiState.value?.copy(isLoading = true, errorMessage = null)

        viewModelScope.launch {
            val result = userRepository.login(username, password)
            result.fold(
//              成功时跳转回首页
                onSuccess = {
                    _uiState.value = _uiState.value?.copy(
                        isLoading = false,
                        isLoginSuccess = true,
                        errorMessage = null
                    )
                    _navigateBack.value = true
                },
//              登录失败报错
                onFailure = {
                    _uiState.value = _uiState.value?.copy(
                        isLoading = false,
                        errorMessage = "登录失败: ${it.message}"
                    )
                }
            )
        }
    }

    /*
    * 执行注册操作
    * 1. 立即进入 loading 状态
    * 2. 注册成功：
    *   - isRegisterSuccess = true
    * 3. 注册失败：
    *   - 关闭 loading 状态
    *   - 显示 errorMessage
    *
    * @param username 用户名
    * @param realName 姓名
    * @param phone 电话号
    * @param userRole 用户承担的职责
    * */
    fun register(username: String, password: String, realName: String, phone: String, userRole: String) {
        _uiState.value = _uiState.value?.copy(isLoading = true, errorMessage = null)

        viewModelScope.launch {
            val result = userRepository.register(username, password, realName, phone, userRole)
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value?.copy(
                        isLoading = false,
                        isRegisterSuccess = true
                    )
                },
                onFailure = {
                    _uiState.value = _uiState.value?.copy(
                        isLoading = false,
                        errorMessage = "注册失败: ${it.message}"
                    )
                }
            )
        }
    }
//  跳转至注册页
    fun switchPage() {
        _switchToRegister.value = true
    }

//  重置导航事件
    fun onNavigated() {
        _navigateBack.value = false
        _switchToRegister.value = false
    }

//  清除errorMessage
    fun clearError() {
        _uiState.value = _uiState.value?.copy(errorMessage = null)
    }

//  退出登录
    fun logout() {
        userRepository.logout()
        _uiState.value = LoginUiState()
    }
}
