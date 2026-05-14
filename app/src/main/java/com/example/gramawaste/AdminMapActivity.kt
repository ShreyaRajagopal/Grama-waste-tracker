package com.example.gramawaste

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.gramawaste.databinding.ActivityAdminMapBinding
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class AdminMapActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityAdminMapBinding
    private lateinit var mMap: GoogleMap
    private val database = FirebaseDatabase.getInstance().getReference("blackspots")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminMapBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.adminMap) as SupportMapFragment
        mapFragment.getMapAsync(this)

        binding.fabBack.setOnClickListener { finish() }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        mMap.uiSettings.isZoomControlsEnabled = true

        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(12.9716, 77.5946), 12f))
        
        loadBlackspots()
    }

    private fun loadBlackspots() {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                mMap.clear()
                for (postSnapshot in snapshot.children) {
                    val spot = postSnapshot.getValue(Blackspot::class.java)
                    if (spot != null) {
                        val pos = LatLng(spot.latitude, spot.longitude)
                        mMap.addMarker(
                            MarkerOptions()
                                .position(pos)
                                .title(spot.locationName)
                                .snippet("Reported: ${spot.timestamp}")
                                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED))
                        )
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@AdminMapActivity, "Failed to load data", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
