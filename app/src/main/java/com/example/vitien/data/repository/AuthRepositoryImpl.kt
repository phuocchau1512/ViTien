package com.example.vitien.data.repository

import com.example.vitien.domain.model.RegisterRequest
import com.example.vitien.domain.serviceInterface.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.firestore.FirebaseFirestore


class AuthRepositoryImpl : AuthRepository {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    override fun loginUser(email: String, password: String, callback: (Result<Unit>) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    callback(Result.success(Unit))
                } else {
                    val exception = task.exception
                    val errorMessage = when ((exception as? FirebaseAuthException)?.errorCode) {
                        "ERROR_INVALID_EMAIL" -> "Email không hợp lệ"
                        "ERROR_USER_NOT_FOUND" -> "Tài khoản không tồn tại"
                        "ERROR_WRONG_PASSWORD" -> "Sai mật khẩu"
                        "ERROR_USER_DISABLED" -> "Tài khoản đã bị vô hiệu hóa"
                        else -> exception?.localizedMessage ?: "Đăng nhập thất bại"
                    }
                    callback(Result.failure(Exception(errorMessage)))
                }
            }
    }


    override fun registerUser(request: RegisterRequest, callback: (Result<Unit>) -> Unit) {
        auth.createUserWithEmailAndPassword(request.email, request.password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    val uid = user?.uid ?: return@addOnCompleteListener

                    // 🔥 Ghi dữ liệu vào Firestore
                    val userData = hashMapOf(
                        "uid" to uid,
                        "username" to request.username,
                        "email" to request.email
                    )

                    firestore.collection("users").document(uid)
                        .set(userData)
                        .addOnSuccessListener {
                            callback(Result.success(Unit))
                        }
                        .addOnFailureListener { e ->
                            callback(Result.failure(e))
                        }
                } else {
                    callback(Result.failure(task.exception ?: Exception("Register failed")))
                }
            }
    }

    override fun logout() {
        auth.signOut()
    }

    override fun isUserLoggedIn() = auth.currentUser != null
}
