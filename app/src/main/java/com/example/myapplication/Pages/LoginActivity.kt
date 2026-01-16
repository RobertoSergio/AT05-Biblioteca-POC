package com.example.myapplication.Pages

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputLayout
import com.example.myapplication.Managers.AuthManager

class LoginActivity : AppCompatActivity() {

    private lateinit var layoutName: TextInputLayout
    private lateinit var layoutEmail: TextInputLayout
    private lateinit var layoutPassword: TextInputLayout
    private lateinit var layoutConfirmPassword: TextInputLayout
    private lateinit var editName: EditText
    private lateinit var editEmail: EditText
    private lateinit var editPassword: EditText
    private lateinit var editConfirmPassword: EditText
    private lateinit var btnAction: MaterialButton
    private lateinit var btnToggleMode: TextView

    private lateinit var authManager: AuthManager
    private var isLoginMode = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layoutId = resources.getIdentifier("activity_login", "layout", packageName)
        setContentView(layoutId)

        authManager = AuthManager(this)

        if (authManager.isLoggedIn()) {
            navigateToMain()
            return
        }

        initViews()
        setupListeners()
        updateUIForMode()
    }

    private fun initViews() {
        layoutName = findViewById(resources.getIdentifier("layoutName", "id", packageName))
        layoutEmail = findViewById(resources.getIdentifier("layoutEmail", "id", packageName))
        layoutPassword = findViewById(resources.getIdentifier("layoutPassword", "id", packageName))
        layoutConfirmPassword = findViewById(resources.getIdentifier("layoutConfirmPassword", "id", packageName))
        editName = findViewById(resources.getIdentifier("editName", "id", packageName))
        editEmail = findViewById(resources.getIdentifier("editEmail", "id", packageName))
        editPassword = findViewById(resources.getIdentifier("editPassword", "id", packageName))
        editConfirmPassword = findViewById(resources.getIdentifier("editConfirmPassword", "id", packageName))
        btnAction = findViewById(resources.getIdentifier("btnAction", "id", packageName))
        btnToggleMode = findViewById(resources.getIdentifier("btnToggleMode", "id", packageName))
    }

    private fun setupListeners() {
        btnToggleMode.setOnClickListener {
            isLoginMode = !isLoginMode
            updateUIForMode()
            clearErrors()
        }

        btnAction.setOnClickListener {
            if (isLoginMode) {
                performLogin()
            } else {
                performRegister()
            }
        }
    }

    private fun updateUIForMode() {
        if (isLoginMode) {
            btnAction.text = "ENTRAR"
            btnToggleMode.text = "Não tem conta? Cadastre-se"
            layoutName.visibility = android.view.View.GONE
            layoutConfirmPassword.visibility = android.view.View.GONE
        } else {
            btnAction.text = "CADASTRAR"
            btnToggleMode.text = "Já tem conta? Entrar"
            layoutName.visibility = android.view.View.VISIBLE
            layoutConfirmPassword.visibility = android.view.View.VISIBLE
        }
    }

    private fun performLogin() {
        val email = editEmail.text.toString().trim()
        val password = editPassword.text.toString().trim()

        if (validateLogin(email, password)) {
            if (authManager.login(email, password)) {
                Toast.makeText(this, "Login realizado com sucesso!", Toast.LENGTH_SHORT).show()
                navigateToMain()
            } else {
                layoutEmail.error = "Credenciais inválidas"
                layoutPassword.error = "Credenciais inválidas"
            }
        }
    }

    private fun performRegister() {
        val name = editName.text.toString().trim()
        val email = editEmail.text.toString().trim()
        val password = editPassword.text.toString().trim()
        val confirmPassword = editConfirmPassword.text.toString().trim()

        if (validateRegister(name, email, password, confirmPassword)) {
            if (authManager.register(name, email, password)) {
                Toast.makeText(this, "Cadastro realizado com sucesso!", Toast.LENGTH_SHORT).show()
                navigateToMain()
            } else {
                layoutEmail.error = "E-mail já cadastrado"
            }
        }
    }

    private fun validateLogin(email: String, password: String): Boolean {
        var isValid = true
        clearErrors()

        if (email.isEmpty()) {
            layoutEmail.error = "Campo obrigatório"
            isValid = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            layoutEmail.error = "E-mail inválido"
            isValid = false
        }

        if (password.isEmpty()) {
            layoutPassword.error = "Campo obrigatório"
            isValid = false
        } else if (password.length < 6) {
            layoutPassword.error = "Senha deve ter no mínimo 6 caracteres"
            isValid = false
        }

        return isValid
    }

    private fun validateRegister(name: String, email: String, password: String, confirmPassword: String): Boolean {
        var isValid = true
        clearErrors()

        if (name.isEmpty()) {
            layoutName.error = "Campo obrigatório"
            isValid = false
        }

        if (email.isEmpty()) {
            layoutEmail.error = "Campo obrigatório"
            isValid = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            layoutEmail.error = "E-mail inválido"
            isValid = false
        }

        if (password.isEmpty()) {
            layoutPassword.error = "Campo obrigatório"
            isValid = false
        } else if (password.length < 6) {
            layoutPassword.error = "Senha deve ter no mínimo 6 caracteres"
            isValid = false
        }

        if (confirmPassword.isEmpty()) {
            layoutConfirmPassword.error = "Campo obrigatório"
            isValid = false
        } else if (password != confirmPassword) {
            layoutConfirmPassword.error = "Senhas não coincidem"
            isValid = false
        }

        return isValid
    }

    private fun clearErrors() {
        layoutName.error = null
        layoutEmail.error = null
        layoutPassword.error = null
        layoutConfirmPassword.error = null
    }

    private fun navigateToMain() {
        try {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        } catch (e: Exception) {
            Toast.makeText(this, "Erro ao navegar para tela principal", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }
}