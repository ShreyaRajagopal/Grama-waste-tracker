package com.example.gramawaste

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.gramawaste.databinding.ActivityReportBinding
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FirebaseStorage
import java.util.UUID

class ReportActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReportBinding
    private var imageUri: Uri? = null
    private val database = FirebaseDatabase.getInstance().getReference("blackspots")
    private val storage = FirebaseStorage.getInstance().getReference("blackspot_images")

    private val pickImage = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            imageUri = result.data?.data
            binding.imgPreview.setImageURI(imageUri)
        }
    }

    private val requestPermissions = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
        if (results.all { it.value }) {
            openImagePicker()
        } else {
            Toast.makeText(this, "Permissions required to upload photo", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.imageCard.setOnClickListener {
            checkPermissionsAndPick()
        }

        binding.btnSubmit.setOnClickListener {
            uploadReport()
        }
    }

    private fun checkPermissionsAndPick() {
        val permissions = mutableListOf(android.Manifest.permission.CAMERA)
        if (android.os.Build.VERSION.SDK_INT <= android.os.Build.VERSION_CODES.TIRAMISU) {
            permissions.add(android.Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        
        requestPermissions.launch(permissions.toTypedArray())
    }

    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        pickImage.launch(intent)
    }

    private fun uploadReport() {
        val location = binding.etLocation.text.toString()
        if (imageUri == null || location.isEmpty()) {
            Toast.makeText(this, "Please fill all details", Toast.LENGTH_SHORT).show()
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        binding.btnSubmit.isEnabled = false

        val fileName = UUID.randomUUID().toString()
        val fileRef = storage.child("$fileName.jpg")

        fileRef.putFile(imageUri!!)
            .addOnSuccessListener {
                fileRef.downloadUrl.addOnSuccessListener { uri ->
                    saveToDatabase(uri.toString(), location)
                }
            }
            .addOnFailureListener {
                binding.progressBar.visibility = View.GONE
                binding.btnSubmit.isEnabled = true
                Toast.makeText(this, "Upload failed: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun saveToDatabase(imageUrl: String, locationName: String) {
        val id = database.push().key ?: ""
        // Simulated coordinates for MVP
        val blackspot = Blackspot(id, imageUrl, 12.9716, 77.5946, locationName)

        database.child(id).setValue(blackspot)
            .addOnCompleteListener {
                binding.progressBar.visibility = View.GONE
                if (it.isSuccessful) {
                    Toast.makeText(this, getString(R.string.success_report), Toast.LENGTH_LONG).show()
                    finish()
                } else {
                    binding.btnSubmit.isEnabled = true
                    Toast.makeText(this, "Database error", Toast.LENGTH_SHORT).show()
                }
            }
    }
}
