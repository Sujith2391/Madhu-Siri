package com.madhusiri.app.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import android.content.Context
import android.graphics.Color
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.Circle
import com.google.android.gms.maps.model.CircleOptions
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.Priority
import android.os.Looper
import com.google.android.material.snackbar.Snackbar
import com.madhusiri.app.R
import com.madhusiri.app.databinding.FragmentMapBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MapFragment : Fragment(), OnMapReadyCallback {

    private var _binding: FragmentMapBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var mMap: GoogleMap
    private var selectedMarker: Marker? = null
    private var selectedCircle: Circle? = null
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback
    private var userRole: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
        userRole = requireContext().getSharedPreferences("MadhuSiriPrefs", Context.MODE_PRIVATE).getString("USER_ROLE", "BEEKEEPER")
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap

        if (ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // Permission not granted, handle gracefully (e.g., show message, request permission again)
            return
        }
        mMap.isMyLocationEnabled = true
        
        if (userRole == "FARMER") {
            startLocationUpdatesForFarmer()
            binding.fabSaveLocation.visibility = View.GONE // Farmers don't save hive location
        } else { // Beekeeper
            val sharedPrefs = requireContext().getSharedPreferences("MadhuSiriPrefs", Context.MODE_PRIVATE)
            val savedLat = sharedPrefs.getFloat("HIVE_LAT", 0f)
            val savedLng = sharedPrefs.getFloat("HIVE_LNG", 0f)
            
            if (savedLat != 0f) {
                val savedLoc = LatLng(savedLat.toDouble(), savedLng.toDouble())
                updateMarkerAndCircle(savedLoc, getString(R.string.map_your_hive_location))
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(savedLoc, 13f))
            } else {
                // Default location if no hive saved
                val defaultLoc = LatLng(12.9716, 77.5946) // Bengaluru
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLoc, 10f))
            }
            
            mMap.setOnMapLongClickListener { latLng ->
                updateMarkerAndCircle(latLng, getString(R.string.map_new_hive_location))
                binding.fabSaveLocation.visibility = View.VISIBLE
            }

            binding.fabSaveLocation.setOnClickListener {
                selectedMarker?.let { marker ->
                    with(sharedPrefs.edit()) {
                        putFloat("HIVE_LAT", marker.position.latitude.toFloat())
                        putFloat("HIVE_LNG", marker.position.longitude.toFloat())
                        apply()
                    }
                    binding.fabSaveLocation.visibility = View.GONE
                    Snackbar.make(binding.root, getString(R.string.map_hive_location_saved), Snackbar.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun startLocationUpdatesForFarmer() {
        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY, 5000L // Update every 5 seconds
        )
        .setMinUpdateIntervalMillis(3000L) // Fastest update interval
        .build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                locationResult.lastLocation?.let { location ->
                    val currentLocation = LatLng(location.latitude, location.longitude)
                    updateMarkerAndCircle(currentLocation, "Your Current Location (Farmer)")
                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 13f))
                }
            }
        }

        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper())
        }
    }

    private fun updateMarkerAndCircle(latLng: LatLng, title: String) {
        selectedMarker?.remove()
        selectedCircle?.remove()

        selectedMarker = mMap.addMarker(
            MarkerOptions()
                .position(latLng)
                .title(title)
        )

        selectedCircle = mMap.addCircle(
            CircleOptions()
                .center(latLng)
                .radius(2000.0) // 2km radius
                .strokeWidth(4f) // Thicker stroke for visibility
                .strokeColor(Color.parseColor("#FFB300")) // Golden color
                .fillColor(Color.parseColor("#66FFB300")) // More opaque golden (approx 40%)
        )
    }

    override fun onPause() {
        super.onPause()
        if (userRole == "FARMER") {
            fusedLocationClient.removeLocationUpdates(locationCallback)
        }
    }

    override fun onResume() {
        super.onResume()
        if (userRole == "FARMER") {
            if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                startLocationUpdatesForFarmer()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
