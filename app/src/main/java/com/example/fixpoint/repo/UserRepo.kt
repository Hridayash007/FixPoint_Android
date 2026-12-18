package com.example.fixpoint.repo

import com.example.fixpoint.model.UserModel

interface UserRepo  {

    fun login(
        email: String,
        password: String,
        callback: (Boolean, String?) -> Unit
    )

    fun register(
        fullName: String,
        email: String,
        password: String,
        confirmPassword: String,
        callback: (Boolean, String, String) -> Unit
    )

    fun addUserToDatabase(
        userId: String,
        model: UserModel,
        callback: (Boolean, String?) -> Unit
    )

    fun getAllUsers(
        callback: (Boolean, String?,List<UserModel>?) -> Unit
    )

    fun getUserById(
        userId: String,
        callback: (Boolean, String?, UserModel?) -> Unit
    )

    fun editProfile(
        userId: String,
        model: UserModel,
        callback: (Boolean, String?) -> Unit
    )

    fun deleteProfile(
        userId: String,
        callback: (Boolean, String) -> Unit
    )

    fun logout(
        callback: (Boolean, String) -> Unit
    )

    fun forgotPassword(
        email: String,
        callback: (Boolean, String) -> Unit)
}