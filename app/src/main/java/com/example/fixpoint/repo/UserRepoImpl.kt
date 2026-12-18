package com.example.fixpoint.repo

import com.example.fixpoint.model.UserModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlin.collections.toMap

class UserRepoImpl : UserRepo {

    val auth = FirebaseAuth.getInstance()

    val database = FirebaseDatabase.getInstance()

    val ref: DatabaseReference = database.getReference("users")

    override fun login(
        email: String,
        password: String,
        callback: (Boolean, String?) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    callback(true, "Login Successful")
                } else {
                    callback(false, "${it.exception}: Login Failed")
                }
            }
    }

    override fun register(
        fullName: String,
        email: String,
        password: String,
        confirmPassword: String,
        callback: (Boolean, String, String) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    callback(
                        true,
                        "Registered successfully",
                        "${auth.currentUser?.uid}"
                    )
                } else {
                    callback(
                        false,
                        "${it.exception}",
                        ""
                    )
                }
            }
    }

    override fun addUserToDatabase(
        userId: String,
        model: UserModel,
        callback: (Boolean, String?) -> Unit
    ) {
        ref.child(userId).setValue(model)
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    callback(true, "User Added Successfully")
                } else {
                    callback(false, "${it.exception}: User Not Added")
                }
            }
    }

    override fun getAllUsers(callback: (Boolean, String?, List<UserModel>?) -> Unit) {
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    var _allUsers = mutableListOf<UserModel>()

                    for(data in snapshot.children) {
                        val user = data.getValue(UserModel::class.java)
                        if (user != null) {
                            _allUsers.add(user)
                        }
                    }
                    callback(true, "fetched",_allUsers)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, null)
            }
        })
    }

    override fun getUserById(
        userId: String,
        callback: (Boolean, String?, UserModel?) -> Unit
    ) {
        ref.child(userId).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if(snapshot.exists()) {
                    val user = snapshot.getValue(UserModel::class.java)

                    if (user != null) {
                        callback(true, "User Found", user)
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {

                callback(false, error.message, null)
            }
        })
    }

    override fun editProfile(
        userId: String,
        model: UserModel,
        callback: (Boolean, String?) -> Unit
    ) {
        ref.child(userId).updateChildren(model.toMap())
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    callback(true, "User Edited Successfully")
                } else {
                    callback(false, "${it.exception}")
                }
            }
    }

    override fun deleteProfile(
        userId: String,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(userId).removeValue()
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    callback(true, "User Deleted Successfully")
                } else {
                    callback(false, "${it.exception}")
                }
            }
    }

    override fun logout(callback: (Boolean, String) -> Unit) {
        try {
            auth.signOut()
            callback(true, "logout successful")
        } catch (e: Exception) {
            callback(false, "${e.message}")
        }
    }

    override fun forgotPassword(
        email: String,
        callback: (Boolean, String) -> Unit
    ) {
        auth.sendPasswordResetEmail(email)
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    callback(true, "Reset link sent to $email")
                } else {
                    callback(false, "${it.exception}")
                }
            }
    }
}

