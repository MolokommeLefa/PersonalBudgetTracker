package com.budgettracker.ui.login

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.budgettracker.databinding.ActivityLoginBinding
import com.budgettracker.ui.main.MainActivity
import com.budgettracker.util.SessionManager
import com.budgettracker.viewmodel.BudgetViewModel

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val vm: BudgetViewModel by viewModels()
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        session = SessionManager(this)

        // Auto-login if session exists
        if (session.isLoggedIn()) {
            goToMain(); return
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        vm.authResult.observe(this) { (success, error) ->
            if (success) {
                val user = vm.loggedUser.value
                if (user != null) session.save(user.id, user.username)
                goToMain()
            } else {
                Toast.makeText(this, error ?: "Error", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnLogin.setOnClickListener {
            val u = binding.etUsername.text.toString().trim()
            val p = binding.etPassword.text.toString().trim()
            if (validate(u, p)) vm.login(u, p)
        }

        binding.btnRegister.setOnClickListener {
            val u = binding.etUsername.text.toString().trim()
            val p = binding.etPassword.text.toString().trim()
            if (validate(u, p)) vm.register(u, p)
        }
    }

    private fun validate(u: String, p: String): Boolean {
        if (u.isEmpty() || p.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    private fun goToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
