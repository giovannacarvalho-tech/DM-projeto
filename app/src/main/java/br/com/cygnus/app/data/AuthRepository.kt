package br.com.cygnus.app.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.userProfileChangeRequest
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class AuthRepository {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    val currentUser: FirebaseUser?
        get() = auth.currentUser

    val isLoggedIn: Boolean
        get() = auth.currentUser != null

    suspend fun register(
        name: String,
        email: String,
        password: String
    ): Result<FirebaseUser> {
        return suspendCoroutine { continuation ->

            auth.createUserWithEmailAndPassword(email.trim(), password)
                .addOnCompleteListener { task ->

                    if (task.isSuccessful) {
                        val user = task.result?.user

                        if (user != null) {
                            val profileUpdates = userProfileChangeRequest {
                                displayName = name.trim()
                            }

                            user.updateProfile(profileUpdates)
                                .addOnCompleteListener { profileTask ->
                                    if (profileTask.isSuccessful) {
                                        continuation.resume(Result.success(user))
                                    } else {
                                        continuation.resume(
                                            Result.failure(
                                                profileTask.exception
                                                    ?: Exception("Conta criada, mas não foi possível salvar o nome.")
                                            )
                                        )
                                    }
                                }
                        } else {
                            continuation.resume(
                                Result.failure(
                                    Exception("Não foi possível obter os dados do usuário.")
                                )
                            )
                        }
                    } else {
                        continuation.resume(
                            Result.failure(
                                task.exception ?: Exception("Erro ao realizar cadastro.")
                            )
                        )
                    }
                }
        }
    }

    suspend fun login(
        email: String,
        password: String
    ): Result<FirebaseUser> {
        return suspendCoroutine { continuation ->

            auth.signInWithEmailAndPassword(email.trim(), password)
                .addOnCompleteListener { task ->

                    if (task.isSuccessful) {
                        val user = task.result?.user

                        if (user != null) {
                            continuation.resume(Result.success(user))
                        } else {
                            continuation.resume(
                                Result.failure(
                                    Exception("Não foi possível obter os dados do usuário.")
                                )
                            )
                        }
                    } else {
                        continuation.resume(
                            Result.failure(
                                task.exception ?: Exception("Erro ao realizar login.")
                            )
                        )
                    }
                }
        }
    }

    fun logout() {
        auth.signOut()
    }
}
