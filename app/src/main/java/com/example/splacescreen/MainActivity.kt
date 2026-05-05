package com.example.splacescreen

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.splacescreen.databinding.ActivityMainBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import androidx.appcompat.widget.SearchView
import retrofit2.converter.gson.GsonConverterFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.widget.EditText
import android.view.Gravity
import android.view.View
import android.graphics.Color

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val TAG = "WeatherApp" // Log tag

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        Log.d(TAG, "onCreate: App started") // Log

        fetchWeatherData("boisar") // default city
        searchCity()
        binding.searchView.setOnClickListener {
            binding.searchView.isIconified = false // Search bar expand
            binding.searchView.requestFocus() // Cursor and keyboard
        }

        val searchEditText = binding.searchView.findViewById<EditText>(androidx.appcompat.R.id.search_src_text)
        searchEditText.hint = "Search City Name "
        searchEditText.setHintTextColor(Color.GRAY)
        searchEditText.textAlignment = View.TEXT_ALIGNMENT_TEXT_START
        searchEditText.gravity = Gravity.CENTER_VERTICAL
    }

    private fun searchCity() {
        val searchView = binding.searchView
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                if (query != null) {
                    Log.d(TAG, "searchCity: Query submitted -> $query")
                    fetchWeatherData(query)
                }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                return true
            }
        })
    }

    private fun fetchWeatherData(cityName: String) {
        Log.d(TAG, "fetchWeatherData: Fetching weather for $cityName")
        val retrofit = Retrofit.Builder()
            .addConverterFactory(GsonConverterFactory.create())
            .baseUrl("https://api.openweathermap.org/data/2.5/")
            .build()
            .create(ApiInterface::class.java)

        val response = retrofit.getWeatherData(cityName, "db54067524dedddac91474ec6f3e51b0", "metric")
        response.enqueue(object : Callback<weatherApp> {
            override fun onResponse(call: Call<weatherApp>, response: Response<weatherApp>) {
                Log.d(TAG, "onResponse: Response received")
                val responseBody = response.body()
                if (response.isSuccessful && responseBody != null) {
                    Log.d(TAG, "onResponse: Success - $responseBody")

                    val temperature = responseBody.main.temp.toString()
                    val humidity = responseBody.main.humidity
                    val windSpeed = responseBody.wind.speed
                    val sunRise = responseBody.sys.sunrise.toLong()
                    val sunSet = responseBody.sys.sunset.toLong()
                    val sealevel = responseBody.main.pressure
                    val condition = responseBody.weather.firstOrNull()?.main ?: "unknown"
                    val maxTemp = responseBody.main.temp_max
                    val minTemp = responseBody.main.temp_min
                    val cityNameFromApi = responseBody.name
                    val countryCode = responseBody.sys.country

                    binding.humidity.text = "$temperature °C"
                    binding.sunny.text = condition
                    binding.maxid.text = "Max_temp:$maxTemp °C"
                    binding.minid.text = "Min_temp:$minTemp °C"
                    binding.humidity2.text = "$humidity %"
                    binding.windSpeed2.text = "$windSpeed m/s"
                    binding.sunRise.text = time(sunRise)
                    binding.sunSet.text = time(sunSet)
                    binding.sealevel.text = "$sealevel hpa"
                    binding.cityName.text = "$cityNameFromApi, $countryCode"
                    binding.days.text = dayName(System.currentTimeMillis())
                    binding.datewthemanths.text = date()
                    binding.condition2.text = condition

                    changeImagesAccordingToWeatherCondition(condition)
                } else {
                    Log.e(TAG, "onResponse: Response not successful or empty")
                }
            }

            override fun onFailure(call: Call<weatherApp>, t: Throwable) {
                Log.e(TAG, "onFailure: API call failed", t)
            }
        })
    }

    private fun changeImagesAccordingToWeatherCondition(conditions: String) {
        Log.d(TAG, "changeImagesAccordingToWeatherCondition: Condition -> $conditions")


        when (conditions) {
            "Sunny", "Clear","Clouds" -> {
                binding.imageView.setBackgroundResource(R.drawable.sunn)
                binding.lottieAnimationView.setAnimation(R.raw.clear_day)
            }
            "Rain", "Drizzle", "Showers" -> {
                binding.imageView.setBackgroundResource(R.drawable.raining)
                binding.lottieAnimationView.setAnimation(R.raw.weather_cloud)
            }
            "Snow", "Heavy Snow", "Blizzard" -> {
                binding.imageView.setBackgroundResource(R.drawable.light_snow)
                binding.lottieAnimationView.setAnimation(R.raw.light_rainy)
            }
            else -> {
                binding.imageView.setBackgroundResource(R.drawable.img_1)
                binding.lottieAnimationView.setAnimation(R.raw.clear_day)
            }
        }

        binding.lottieAnimationView.playAnimation()
    }

    private fun date(): String {
        val sdf = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
        return sdf.format(Date(System.currentTimeMillis()))
    }

    private fun time(timestamp: Long): String {
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        return sdf.format(Date(timestamp * 1000))
    }

    private fun dayName(timestamp: Long): String {
        val sdf = SimpleDateFormat("EEEE", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}
