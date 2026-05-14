package com.example.gramawaste

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.gramawaste.databinding.ActivityHomeBinding
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class HomeActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var mMap: GoogleMap
    private var tractorMarker: Marker? = null
    private val database = FirebaseDatabase.getInstance().getReference("tractorLocation")
    
    private val handler = Handler(Looper.getMainLooper())
    private var simulatedLat = 12.9716
    private var simulatedLng = 77.5946

    private var alertDistance = 500f // Default 500 meters
    private val PREFS_NAME = "GramaPrefs"
    private val KEY_DISTANCE = "alertDistance"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        alertDistance = prefs.getFloat(KEY_DISTANCE, 500f)

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        setupNavigation()
        startTractorSimulation()
        
        binding.btnSettings.setOnClickListener {
            showSettingsDialog()
        }
        
        requestLocationPermissions()
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[android.Manifest.permission.ACCESS_FINE_LOCATION] == true) {
            enableMyLocation()
        }
    }

    private fun requestLocationPermissions() {
        requestPermissionLauncher.launch(
            arrayOf(
                android.Manifest.permission.ACCESS_FINE_LOCATION,
                android.Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    private fun enableMyLocation() {
        if (::mMap.isInitialized) {
            try {
                mMap.isMyLocationEnabled = true
            } catch (e: SecurityException) {
                e.printStackTrace()
            }
        }
    }

    private fun showSettingsDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_settings, null)
        val slider = dialogView.findViewById<com.google.android.material.slider.Slider>(R.id.distanceSlider)
        slider.value = alertDistance

        com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle("Alert Settings (ಎಚ್ಚರಿಕೆ ಸೆಟ್ಟಿಂಗ್‌ಗಳು)")
            .setView(dialogView)
            .setPositiveButton("Save (ಉಳಿಸಿ)") { _, _ ->
                alertDistance = slider.value
                getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit()
                    .putFloat(KEY_DISTANCE, alertDistance)
                    .apply()
                Toast.makeText(this, "Distance saved: ${alertDistance.toInt()}m", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun setupNavigation() {
        binding.btnReport.setOnClickListener {
            startActivity(Intent(this, ReportActivity::class.java))
        }
        binding.btnGuide.setOnClickListener {
            startActivity(Intent(this, WasteGuideActivity::class.java))
        }
        binding.btnAdmin.setOnClickListener {
            startActivity(Intent(this, AdminMapActivity::class.java))
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        mMap.uiSettings.isMapToolbarEnabled = false
        val initialLoc = LatLng(simulatedLat, simulatedLng)
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(initialLoc, 16f))
        
        listenToTractorLocation()
    }

    private fun listenToTractorLocation() {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val loc = snapshot.getValue(TractorLocation::class.java)
                if (loc != null) {
                    val newLatLng = LatLng(loc.latitude, loc.longitude)
                    animateMarker(newLatLng)
                }
            }
            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@HomeActivity, "Firebase Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun animateMarker(destination: LatLng) {
        if (tractorMarker == null) {
            tractorMarker = mMap.addMarker(
                MarkerOptions()
                    .position(destination)
                    .title("Kachara Gaadi")
                    .anchor(0.5f, 0.5f)
                    .icon(BitmapDescriptorFactory.fromResource(android.R.drawable.ic_menu_directions))
            )
        } else {
            // Simple animated transition
            val startPosition = tractorMarker?.position ?: destination
            val handler = Handler(Looper.getMainLooper())
            val start = System.currentTimeMillis()
            val duration = 1000L // 1 second animation

            val interpolator = android.view.animation.LinearInterpolator()

            handler.post(object : Runnable {
                override fun run() {
                    val elapsed = System.currentTimeMillis() - start
                    val t = interpolator.getInterpolation(elapsed.toFloat() / duration)
                    val lng = t * destination.longitude + (1 - t) * startPosition.longitude
                    val lat = t * destination.latitude + (1 - t) * startPosition.latitude
                    tractorMarker?.position = LatLng(lat, lng)

                    if (t < 1.0) {
                        handler.postDelayed(this, 16)
                    }
                }
            })
        }
        mMap.animateCamera(CameraUpdateFactory.newLatLng(destination))
        checkProximity(destination)
    }

    private fun checkProximity(latLng: LatLng) {
        // Simulated "Home" location for the user to trigger alerts
        val userLocation = LatLng(12.9730, 77.5960) 
        val results = FloatArray(1)
        android.location.Location.distanceBetween(
            latLng.latitude, latLng.longitude,
            userLocation.latitude, userLocation.longitude,
            results
        )
        
        val distance = results[0]
        if (distance < alertDistance) {
            binding.arrivalText.text = "Kachara Gaadi is NEARBY (${distance.toInt()}m away)!"
            binding.arrivalText.setTextColor(getColor(R.color.error))
            
            // Show Snackback for attention
            com.google.android.material.snackbar.Snackbar.make(
                binding.root, 
                "Kachara Gaadi is 2 streets away!", 
                com.google.android.material.snackbar.Snackbar.LENGTH_LONG
            ).show()
        } else {
            binding.arrivalText.text = "Kachara Gaadi arriving in approx 5 mins"
            binding.arrivalText.setTextColor(getColor(R.color.text_secondary))
        }
    }

    private fun startTractorSimulation() {
        handler.postDelayed(object : Runnable {
            override fun run() {
                simulatedLat += 0.0001
                simulatedLng += 0.0001
                database.setValue(TractorLocation(simulatedLat, simulatedLng))
                handler.postDelayed(this, 5000)
            }
        }, 5000)
    }
}
