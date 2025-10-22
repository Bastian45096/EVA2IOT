package com.tuproyecto.iotapp

import android.content.Intent
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.tuproyecto.iotapp.databinding.ActivityMainBinding
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // --- NAVEGACIÓN ENTRE PANELES ---
        binding.btnToCrearCuenta.setOnClickListener { mostrarPanel(Panel.CREAR_CUENTA) }
        binding.btnToRecuperar.setOnClickListener { mostrarPanel(Panel.RECUPERAR) }
        binding.btnBackFromReg.setOnClickListener { mostrarPanel(Panel.LOGIN) }
        binding.btnBackFromRec.setOnClickListener { mostrarPanel(Panel.LOGIN) }

        // --- LOGIN ---
        binding.btnLogin.setOnClickListener { login() }

        // --- CREAR CUENTA ---
        binding.btnRegistro.setOnClickListener { crearCuenta() }

        // --- RECUPERAR ---
        binding.btnRecuperar.setOnClickListener { recuperar() }
    }

    private enum class Panel { LOGIN, CREAR_CUENTA, RECUPERAR }

    private fun mostrarPanel(p: Panel) {
        binding.panelLogin.visibility   = if (p == Panel.LOGIN) View.VISIBLE else View.GONE
        binding.panelCrearCuenta.visibility = if (p == Panel.CREAR_CUENTA) View.VISIBLE else View.GONE
        binding.panelRecuperar.visibility   = if (p == Panel.RECUPERAR) View.VISIBLE else View.GONE
    }

    /* =========================================================
       2.1.3.5 Seguridad ISO 27001 mínima
       ========================================================= */
    private val AES_KEY = "ISO27001DemoKey16".toByteArray() // TODO: usa Android Keystore

    private fun encrypt(plain: String): String {
        val cipher = Cipher.getInstance("AES")
        val keySpec = SecretKeySpec(AES_KEY, "AES")
        cipher.init(Cipher.ENCRYPT_MODE, keySpec)
        val enc = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(enc, Base64.NO_WRAP)
    }

    private fun login() {
        val user = binding.etUsuario.text.toString().trim()
        val pass = binding.etPassword.text.toString().trim()

        // Validación básica (OWASP MASVS)
        if (user.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Complete usuario y contraseña", Toast.LENGTH_SHORT).show()
            return
        }

        // Credenciales hardcodeadas solo para demo
        if (user == "admin" && pass == "1234") {
            // Guarda token simulado cifrado
            val prefs = getSharedPreferences("SECURE_PREF", MODE_PRIVATE)
            prefs.edit()
                .putString("TOKEN", encrypt("$user:$pass"))
                .putString("USER", user)
                .apply()

            // 2.1.1.1 Login OK -> pasa a Monitoreo/Activador
            startActivity(Intent(this, MonitorActivity::class.java))
            finish()
        } else {
            Toast.makeText(this, "Credenciales incorrectas", Toast.LENGTH_SHORT).show()
        }
    }

    private fun crearCuenta() {
        val nombre = binding.etNombreReg.text.toString().trim()
        val email  = binding.etEmailReg.text.toString().trim()
        val tel    = binding.etTelReg.text.toString().trim()
        val pass   = binding.etPassReg.text.toString().trim()

        if (nombre.isEmpty() || email.isEmpty() || tel.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show()
            return
        }
        // TODO: llamada REST HTTPS con cert-pinning
        Toast.makeText(this, "Cuenta creada (demo)", Toast.LENGTH_SHORT).show()
        mostrarPanel(Panel.LOGIN)
    }

    private fun recuperar() {
        val dato = binding.etRecuperar.text.toString().trim()
        if (dato.isEmpty()) {
            Toast.makeText(this, "Ingrese correo o teléfono", Toast.LENGTH_SHORT).show()
            return
        }
        // TODO: llamada REST HTTPS
        Toast.makeText(this, "Se ha enviado un enlace de recuperación", Toast.LENGTH_SHORT).show()
        mostrarPanel(Panel.LOGIN)
    }
}