package com.example.test2

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.test2.databinding.ActivityProfileBinding

//foarte important altfel nu se potriveste nimic
fun String.toEditable(): Editable = Editable.Factory.getInstance().newEditable(this)
class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private lateinit var databaseHelper: DatabaseHelper
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        databaseHelper = DatabaseHelper(this)

        // VULNERABILITATE 5
        //intent:#Intent;component=com.example.test2/.ProfileActivity;S.DEBUG_USER=user2;end
        val intentUser = intent.getStringExtra("DEBUG_USER")
        val loggedInUsername = intentUser ?: databaseHelper.getLoggedInUsername()

        if (loggedInUsername != null) {
            val userDetails = databaseHelper.getUserDetails(loggedInUsername)
            userDetails?.let {
                binding.editTextText.text = it.name?.toEditable()
                binding.editTextTextEmailAddress.text = it.email?.toEditable()
                binding.editTextTextPostalAddress.text = it.address?.toEditable()
                binding.editTextPhone2.text = it.phoneNumber?.toEditable()
                binding.editTextDate.text = it.birthday?.toEditable()
            }
        }
        
        // VULNERABILITATE 6
        // cheie AES Hardcodata
        findViewById<android.widget.Button>(R.id.buttonBackup).setOnClickListener {
            val data = "${binding.editTextText.text}|${binding.editTextTextEmailAddress.text}"
            try {
                val key = "S3cr3tK3y1234567" // Hardcoded 16-char key
                val cipher = javax.crypto.Cipher.getInstance("AES/ECB/PKCS5Padding")
                val secretKey = javax.crypto.spec.SecretKeySpec(key.toByteArray(), "AES")
                cipher.init(javax.crypto.Cipher.ENCRYPT_MODE, secretKey)
                val encrypted = cipher.doFinal(data.toByteArray())
                val backupFile = java.io.File(getExternalFilesDir(null), "profile_backup.dat")
                backupFile.writeBytes(encrypted)
                Toast.makeText(this, "Backup saved to ${backupFile.absolutePath}", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this, "Backup failed", Toast.LENGTH_SHORT).show()
            }
        }

        //adaug schimbarile
        binding.buttonprofilesubmit.setOnClickListener {

            val birthday = binding.editTextDate.text.toString()
            val name = binding.editTextText.text.toString()
            val email = binding.editTextTextEmailAddress.text.toString()
            val phone = binding.editTextPhone2.text.toString()
            val address = binding.editTextTextPostalAddress.text.toString()

            // VULNERABILITATE 5
            val result = if (intentUser != null) {

                val values = android.content.ContentValues().apply {
                    put("name", name)
                    put("email", email)
                    put("address", address)
                    put("phone_number", phone)
                    put("birthday", birthday)
                }
                databaseHelper.writableDatabase.update("data", values, "username = ?", arrayOf(intentUser))
            } else {
                databaseHelper.updateUserDetails(name, email, address, phone, birthday)
            }

            if (result > 0) {
                Toast.makeText(this, "User details updated successfully", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Failed to update user details", Toast.LENGTH_SHORT).show()
            }
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}
