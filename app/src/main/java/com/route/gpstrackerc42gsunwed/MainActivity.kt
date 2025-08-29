package com.route.gpstrackerc42gsunwed

import android.Manifest
import android.annotation.SuppressLint
import android.app.ComponentCaller
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.os.Looper
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions

class MainActivity : AppCompatActivity(), OnMapReadyCallback {
    val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { result ->
        Log.e("TAG", "onActivityResult: Permission Granted => $result")
        if (result) {
            //access the information you need
            //  1- Downgrade to the library
            //  2- Upgrade Target SDK 36
            getLocation()
        } else {
            Toast.makeText(
                this@MainActivity, getString(R.string.location_permission_denied),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private var marker: Marker? = null
    private var googleMap: GoogleMap? = null
    private lateinit var fusedLocationProviderClient: FusedLocationProviderClient
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        requestPermission()
    }

    val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            if (result.lastLocation != null)
                showMarkerOnMap(result.lastLocation!!)
        }
    }

    fun showMarkerOnMap(location: Location) {
        val currentLatLng = LatLng(location.latitude, location.longitude)
        if (googleMap != null) {
            if (marker == null) {
                val markerOptions = MarkerOptions()

                markerOptions.position(currentLatLng)
                markerOptions.title(getString(R.string.your_current_location))
                marker = googleMap?.addMarker(markerOptions)
            } else {
                marker?.position = currentLatLng
            }
            googleMap?.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 20F))
        }
    }

    @SuppressLint("MissingPermission")
    fun getLocation() {
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this)
        val priority = Priority.PRIORITY_HIGH_ACCURACY
        fusedLocationProviderClient.getCurrentLocation(priority, null)
            .addOnSuccessListener {
                Log.e(
                    "TAG",
                    "getLocation: Latitude = > ${it.latitude} , Longitude = > ${it.longitude}",
                )
            }.addOnFailureListener {
                Log.e("TAG", "getLocation: ${it.message}")
            }
        val locationRequest =
            LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 10_000).build()
        fusedLocationProviderClient.requestLocationUpdates(
            locationRequest,
            locationCallback,
            Looper.getMainLooper()
        )
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    fun requestPermission() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED -> {
                // Access the location
                getLocation()
            }

            shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION) -> showLocationRationaleDialog()


            else -> permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    fun showLocationRationaleDialog() {
        AlertDialog.Builder(this)
            .setMessage(getString(R.string.gps_tracker_needs_the_location_permission_to_find_nearest_drivers))
            .setCancelable(false)
            .setPositiveButton(
                getString(R.string.i_understand)
            ) { dialog, _ ->
                dialog.dismiss()
                permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }.setNegativeButton(getString(R.string.no)) { dialog, _ ->
                dialog.dismiss()
            }.show()

    }

    override fun onMapReady(googleMap: GoogleMap) {
        this.googleMap = googleMap
    }
}