package com.example.core.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import com.example.domain.model.CitySearchResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.TimeZone

class DeviceLocationHelper(
    private val context: Context,
) {
    @SuppressLint("MissingPermission")
    suspend fun getLastKnownCity(): Result<CitySearchResult> = withContext(Dispatchers.IO) {
        runCatching {
            val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val providers = listOf(
                LocationManager.GPS_PROVIDER,
                LocationManager.NETWORK_PROVIDER,
                LocationManager.PASSIVE_PROVIDER,
            )
            var best: Location? = null
            for (provider in providers) {
                val candidate = runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
                if (candidate != null && (best == null || candidate.time > best.time)) {
                    best = candidate
                }
            }
            val location = best ?: error(
                "No recent device location found. Try searching for your city instead."
            )
            val cityName = reverseGeocodeCity(location.latitude, location.longitude)
                ?: String.format(Locale.US, "%.2f, %.2f", location.latitude, location.longitude)
            CitySearchResult(
                city = cityName,
                region = "",
                country = "",
                latitude = location.latitude,
                longitude = location.longitude,
                timezone = TimeZone.getDefault().id,
            )
        }
    }

    @Suppress("DEPRECATION")
    private fun reverseGeocodeCity(lat: Double, lon: Double): String? = runCatching {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(context, Locale.getDefault())
        val matches = geocoder.getFromLocation(lat, lon, 1)
        val first = matches?.firstOrNull() ?: return null
        first.locality ?: first.subAdminArea ?: first.adminArea ?: first.countryName
    }.getOrNull()
}
