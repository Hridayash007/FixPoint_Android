package com.example.fixpoint.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.fixpoint.model.UserModel
import com.example.fixpoint.repo.UserRepo
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

class UserViewModel (val userRepo: UserRepo) : ViewModel() {

    private val _loading = MutableLiveData<Boolean>()
    val loading: MutableLiveData<Boolean> get() = _loading

    private val _users = MutableLiveData<UserModel?>()
    val users: MutableLiveData<UserModel?> get() = _users

    private val _allUsers = MutableLiveData<List<UserModel>?>()
    val allUsers: MutableLiveData<List<UserModel>?> get() = _allUsers

    fun login(
        email: String,
        password: String,
        callback: (Boolean, String?) -> Unit
    ) {
        _loading.postValue(true)
        try {
            userRepo.login(email, password) { success, msg ->
                callback(success, msg)
            }
        } finally {
            _loading.postValue(false)
        }
    }

    fun register(
        fullName: String,
        email: String,
        password: String,
        confirmPassword: String,
        callback: (Boolean, String, String) -> Unit
    ) {
        _loading.postValue(true)
        try {
            userRepo.register(fullName, email, password, confirmPassword) { success, msg, userID ->
                callback(success, msg, userID)
            }
        } finally {
            _loading.postValue(false)
        }
    }

    fun addUserToDatabase(
        userId: String,
        model: UserModel,
        callback: (Boolean, String?) -> Unit
    ) {
        _loading.postValue(true)
        try {
            userRepo.addUserToDatabase(userId, model) { success, msg ->
                callback(success, msg)
            }
        } finally {
            _loading.postValue(false)
        }
    }

    fun getAllUsers(callback: (Boolean, String?, List<UserModel>?) -> Unit) {
        _loading.postValue(true)
        try {
            userRepo.getAllUsers { success, msg, user ->
                _allUsers.postValue(user)
            }
        } finally {
            _loading.postValue(false)
        }
    }

    fun getUserById(
        userId: String,
        callback: (Boolean, String?, UserModel?) -> Unit
    ) {
        _loading.postValue(true)
        try {
            userRepo.getUserById(userId) { success, msg, user ->

                _users.postValue(user)

            }
        } finally {
            _loading.postValue(false)
        }
    }

    fun editProfile(
        userId: String,
        model: UserModel,
        callback: (Boolean, String?) -> Unit
    ) {
        _loading.postValue(true)
        try {
            userRepo.editProfile(userId, model) { success, msg ->
                callback(success, msg)
            }
        } finally {
            _loading.postValue(false)
        }
    }

    fun deleteProfile(
        userId: String,
        callback: (Boolean, String) -> Unit
    ) {
        _loading.postValue(true)
        try {
            userRepo.deleteProfile(userId) { success, msg ->
                callback(success, msg)
            }
        } finally {
            _loading.postValue(false)
        }
    }

    fun logout(callback: (Boolean, String) -> Unit) {

    }

    fun forgotPassword(
        email: String,
        callback: (Boolean, String) -> Unit
    ) {

    }
}