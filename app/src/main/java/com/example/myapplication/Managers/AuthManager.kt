package com.example.myapplication.Managers

import android.content.Context
import android.content.SharedPreferences
import com.example.myapplication.DataBase.DatabaseHelper
import com.example.myapplication.Models.User
class AuthManager(private val context: Context) {
    private val sharedPref: SharedPreferences =
        context.getSharedPreferences("run_tracker_prefs", Context.MODE_PRIVATE)

    private val dbHelper = DatabaseHelper(context)

    fun register(name: String, email: String, password: String): Boolean {
        return try {
            // Verificar se email já existe
            if (dbHelper.checkEmailExists(email)) {
                return false
            }

            // Adicionar usuário
            val userId = dbHelper.addUser(name, email, password)
            if (userId != -1L) {
                // Salvar sessão
                sharedPref.edit().apply {
                    putInt("user_id", userId.toInt())
                    putString("user_name", name)
                    putString("user_email", email)
                    apply()
                }
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    fun login(email: String, password: String): Boolean {
        return try {
            val user = dbHelper.getUser(email, password)
            if (user != null) {
                // Salvar sessão
                sharedPref.edit().apply {
                    putInt("user_id", user.id)
                    putString("user_name", user.name)
                    putString("user_email", user.email)
                    apply()
                }
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    fun logout() {
        sharedPref.edit().clear().apply()
    }

    fun isLoggedIn(): Boolean {
        return sharedPref.getInt("user_id", -1) != -1
    }

    fun getCurrentUser(): User? {
        val userId = sharedPref.getInt("user_id", -1)
        return if (userId != -1) {
            dbHelper.getUserById(userId)
        } else {
            null
        }
    }

    fun getCurrentUserId(): Int {
        return sharedPref.getInt("user_id", -1)
    }

    fun getUserName(): String {
        return sharedPref.getString("user_name", "") ?: ""
    }

    fun getUserEmail(): String {
        return sharedPref.getString("user_email", "") ?: ""
    }
}