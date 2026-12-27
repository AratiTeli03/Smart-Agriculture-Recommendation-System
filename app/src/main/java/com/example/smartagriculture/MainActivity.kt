package com.example.smartagriculture

import android.os.Bundle
import java.net.URLEncoder
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import android.Manifest
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import android.content.Context


val Green = Color(0xFF2E7D32)
val LightGreen = Color(0xFFF1F8E9)
val DarkGreen = Color(0xFF1B5E20)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AgricultureApp()
        }
    }
}

@Composable
fun AgricultureApp() {
    var showForm by remember { mutableStateOf(false) }
    var showWeather by remember { mutableStateOf(false) }

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = LightGreen
        ) {
            if (showWeather) {
                WeatherScreen(onBack = { showWeather = false })
            } else if (showForm) {
                CropInputScreen(onBack = { showForm = false })
            } else {
                HomeScreen(
                    onStart = { showForm = true },
                    onWeather = { showWeather = true }
                )
            }
        }
    }
}

@Composable
fun HomeScreen(
    onStart: () -> Unit,
    onWeather: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🌱", fontSize = 85.sp)

        Text(
            "Smart Agriculture",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = Green
        )

        Text(
            "Intelligent Crop Recommendation",
            fontSize = 16.sp,
            color = Color.DarkGray
        )

        Spacer(modifier = Modifier.height(30.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(25.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Welcome Farmer! 👨‍🌾",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(15.dp))

                Text(
                    "Get the best crop recommendation based on your soil and weather conditions.",
                    fontSize = 16.sp
                )

                Spacer(modifier = Modifier.height(25.dp))

                Button(
                    onClick = onStart,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Green
                    )
                ) {
                    Text("🌾 Get Crop Recommendation")
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onWeather,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1565C0)
                    )
                ) {
                    Text("🌦️ Weather Information")
                }
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        Text(
            "Smart Farming • Better Future",
            color = Color(0xFF388E3C),
            fontSize = 14.sp
        )
    }
}
@Composable
fun WeatherScreen(onBack: () -> Unit) {

    var city by remember { mutableStateOf("") }
    var weatherData by remember {
        mutableStateOf<JSONObject?>(null)
    }

    var errorMessage by remember {
        mutableStateOf("")
    }

    var isLoading by remember {
        mutableStateOf(false)
    }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val locationPermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val granted =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                        permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (granted) {
                val locationManager =
                    context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

                try {
                    val provider = LocationManager.GPS_PROVIDER

                    locationManager.getCurrentLocation(
                        provider,
                        null,
                        context.mainExecutor
                    ) { location ->

                        if (location != null) {
                            scope.launch {
                                isLoading = true
                                errorMessage = ""

                                try {
                                    weatherData = withContext(Dispatchers.IO) {
                                        getWeatherByCoordinates(
                                            location.latitude,
                                            location.longitude
                                        )
                                    }
                                } catch (e: Exception) {
                                    errorMessage = "Unable to get weather."
                                } finally {
                                    isLoading = false
                                }
                            }
                        } else {
                            errorMessage = "Location not found. Please try again."
                        }
                    }
                } catch (e: Exception) {
                    errorMessage = "Unable to access location."
                }
            } else {
                errorMessage = "Please allow location permission."
            }
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF1F8E9))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "🌦️ Weather Information",
            fontSize = 24.sp,
            color = Color(0xFF1B5E20)
        )

        Spacer(modifier = Modifier.height(25.dp))

        OutlinedTextField(
            value = city,
            onValueChange = { city = it },
            label = { Text("Enter City / Village Name") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(15.dp))

        Button(
            onClick = {
                if (city.isNotBlank()) {
                    scope.launch {
                        isLoading = true
                        errorMessage = ""
                        weatherData = null

                        try {
                            weatherData = withContext(Dispatchers.IO) {
                                getWeatherByCity(city)
                            }
                        } catch (e: Exception) {
                            errorMessage = "City not found. Try again!"
                        }

                        isLoading = false
                    }
                } else {
                    errorMessage = "Please enter city name"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("🔍 Search Weather")
        }


        Spacer(modifier = Modifier.height(15.dp))

        Button(
            onClick = {
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1565C0)
            )
        ) {
            Text("📍 Use Current Location")
        }
        if (isLoading) {
            CircularProgressIndicator()
            Text("Loading Weather...")
        }

        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = Color.Red
            )
        }

        weatherData?.let { data ->

            val current = data.optJSONObject("current")
            val daily = data.optJSONObject("daily")

            Spacer(modifier = Modifier.height(15.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        "🌤️ Current Weather",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreen
                    )

                    Text("🌡️ Temperature: ${
                        current?.optDouble("temperature_2m", 0.0)
                    } °C")

                    Text("💧 Humidity: ${
                        current?.optInt("relative_humidity_2m", 0)
                    } %")

                    Text("🌧️ Rainfall: ${
                        current?.optDouble("precipitation", 0.0)
                    } mm")

                    Text("💨 Wind Speed: ${
                        current?.optDouble("wind_speed_10m", 0.0)
                    } km/h")

                    Spacer(modifier = Modifier.height(15.dp))

                    Text(
                        "📅 7 Days Forecast",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )

                    val dates = daily?.optJSONArray("time")
                    val maxTemps = daily?.optJSONArray("temperature_2m_max")
                    val minTemps = daily?.optJSONArray("temperature_2m_min")

                    if (dates != null) {
                        for (i in 0 until dates.length()) {
                            Text(
                                "${dates.optString(i)} : " +
                                        "${maxTemps?.optDouble(i)}°C / " +
                                        "${minTemps?.optDouble(i)}°C"
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        Button(onClick = onBack) {
            Text("⬅ Back")
        }
    }
}

@Composable
fun FeatureCard(
    emoji: String,
    title: String,
    description: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(emoji, fontSize = 35.sp)

            Spacer(modifier = Modifier.width(15.dp))

            Column {
                Text(
                    title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = DarkGreen
                )

                Text(
                    description,
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )
            }
        }
    }
}
@Composable
fun CropInputScreen(onBack: () -> Unit) {

    val fields = listOf(
        "Nitrogen (N)", "Phosphorus (P)", "Potassium (K)",
        "Temperature (°C)", "Humidity (%)", "Soil pH",
        "Rainfall (mm)"
    )

    val values = remember {
        mutableStateListOf("", "", "", "", "", "", "")
    }

    var result by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var predictedCrop by remember { mutableStateOf("") }
    var showCropInfo by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    if (showCropInfo) {
        CropInformationScreen(
            crop = predictedCrop,
            onBack = { showCropInfo = false }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        Text(
            "🌱 Crop Recommendation",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreen
        )

        Text("Enter soil and weather values")

        Spacer(modifier = Modifier.height(16.dp))

        fields.forEachIndexed { index, field ->

            OutlinedTextField(
                value = values[index],
                onValueChange = { values[index] = it },
                label = { Text(field) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(10.dp))
        }

        Button(
            onClick = {

                if (values.any { it.isBlank() }) {
                    result = "Please fill all fields."
                } else {

                    val numbers = values.mapNotNull {
                        it.toDoubleOrNull()
                    }

                    if (numbers.size != 7) {
                        result = "Enter valid numeric values."
                    } else {

                        loading = true
                        result = ""

                        scope.launch {
                            try {

                                val crop = withContext(Dispatchers.IO) {

                                    val json = JSONObject().apply {
                                        put("N", numbers[0])
                                        put("P", numbers[1])
                                        put("K", numbers[2])
                                        put("temperature", numbers[3])
                                        put("humidity", numbers[4])
                                        put("ph", numbers[5])
                                        put("rainfall", numbers[6])
                                    }

                                    val connection =
                                        URL("http://127.0.0.1:5000/api/predict")
                                            .openConnection() as HttpURLConnection

                                    connection.requestMethod = "POST"
                                    connection.connectTimeout = 15000
                                    connection.readTimeout = 15000
                                    connection.doOutput = true

                                    connection.setRequestProperty(
                                        "Content-Type",
                                        "application/json"
                                    )

                                    connection.outputStream.use {
                                        it.write(json.toString().toByteArray())
                                    }

                                    val code = connection.responseCode

                                    val response = if (code in 200..299) {
                                        connection.inputStream
                                            .bufferedReader().use { it.readText() }
                                    } else {
                                        connection.errorStream
                                            ?.bufferedReader()
                                            ?.use { it.readText() }
                                            ?: "Server error"
                                    }

                                    connection.disconnect()

                                    val responseJson = JSONObject(response)

                                    if (!responseJson.has("recommended_crop")) {
                                        throw Exception(
                                            responseJson.optString(
                                                "error",
                                                "Prediction failed"
                                            )
                                        )
                                    }

                                    responseJson.getString("recommended_crop")
                                }

                                result = "🌱 Recommended Crop: $crop"
                                predictedCrop = crop
                                showCropInfo = false

                            } catch (e: Exception) {
                                result = "Error: ${e.message}"
                            } finally {
                                loading = false
                            }
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            enabled = !loading,
            colors = ButtonDefaults.buttonColors(
                containerColor = Green
            )
        ) {
            Text(
                if (loading) "Predicting..." else "Predict Crop",
                fontSize = 17.sp
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            result,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreen
        )

        if (predictedCrop.isNotEmpty()) {
            Button(
                onClick = { showCropInfo = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("🌱 View Crop Information")
            }
        }

        Spacer(modifier = Modifier.height(15.dp))

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back to Home")
        }
    }
}
@Composable
fun CropInformationScreen(crop: String, onBack: () -> Unit) {
    var isMarathi by remember { mutableStateOf(false) }

    val cropInfo = when (crop.lowercase()) {

        "rice" -> "Rice\n\nGrowing Season: Kharif\nSuitable Soil: Clayey soil\nTips: Requires sufficient water."

        "maize" -> "Maize\n\nGrowing Season: Kharif\nSuitable Soil: Well-drained soil\nTips: Needs sunlight and proper irrigation."

        "chickpea" -> "Chickpea\n\nGrowing Season: Rabi\nSuitable Soil: Sandy loam\nTips: Avoid excess watering."

        "kidneybeans" -> "Kidney Beans\n\nGrowing Season: Kharif\nSuitable Soil: Well-drained soil\nTips: Maintain soil moisture."

        "pigeonpeas" -> "Pigeonpeas\n\nGrowing Season: Kharif\nSuitable Soil: Well-drained soil\nTips: Avoid waterlogging."

        "mango" -> "Mango\n\nGrowing Season: Summer\nSuitable Soil: Well-drained soil\nTips: Requires sunlight."

        "banana" -> "Banana\n\nGrowing Season: Tropical\nSuitable Soil: Fertile loamy soil\nTips: Requires regular irrigation."
        "mungbean" -> "Mungbean\n\nGrowing Season: Kharif\nSuitable Soil: Well-drained loamy soil\nTips: Avoid waterlogging and maintain proper soil moisture."

        else -> "$crop\n\nCrop recommendation generated by Machine Learning.\n\nSuitable growing conditions depend on local climate and soil."
    }
    val fertilizerInfo = when (crop.lowercase()) {

        "rice" -> "Use Nitrogen, Phosphorus and Potassium fertilizers."

        "maize" -> "Use NPK fertilizer and apply nitrogen in proper doses."

        "chickpea" -> "Use phosphorus-rich fertilizer for better root growth."

        "kidneybeans" -> "Use balanced NPK fertilizer."

        "pigeonpeas" -> "Use phosphorus and potassium fertilizers."

        "mango" -> "Use organic manure and balanced NPK fertilizer."

        "banana" -> "Use nitrogen and potassium-rich fertilizer."

        "mungbean" -> "Use phosphorus-rich fertilizer and organic manure."

        else -> "Use fertilizers based on soil testing and crop requirements."
    }
    val marathiCropInfo = when (crop.lowercase()) {

        "rice" -> "तांदूळ\n\nहंगाम: खरीप\nयोग्य माती: चिकणमाती\nटीप: पुरेसे पाणी आवश्यक."

        "maize" -> "मका\n\nहंगाम: खरीप\nयोग्य माती: पाण्याचा चांगला निचरा होणारी माती\nटीप: सूर्यप्रकाश आणि योग्य सिंचन आवश्यक."

        "chickpea" -> "हरभरा\n\nहंगाम: रब्बी\nयोग्य माती: वालुकामय पोयट्याची माती\nटीप: जास्त पाणी देऊ नये."

        "kidneybeans" -> "राजमा\n\nहंगाम: खरीप\nयोग्य माती: पाण्याचा चांगला निचरा होणारी माती\nटीप: जमिनीत योग्य ओलावा ठेवा."

        "pigeonpeas" -> "तूर\n\nहंगाम: खरीप\nयोग्य माती: पाण्याचा चांगला निचरा होणारी माती\nटीप: पाणी साचू देऊ नका."

        "mango" -> "आंबा\n\nहंगाम: उन्हाळा\nयोग्य माती: पाण्याचा चांगला निचरा होणारी माती\nटीप: सूर्यप्रकाश आवश्यक."

        "banana" -> "केळी\n\nहंगाम: उष्णकटिबंधीय\nयोग्य माती: सुपीक पोयट्याची माती\nटीप: नियमित पाणी द्या."

        "mungbean" -> "मूग\n\nहंगाम: खरीप\nयोग्य माती: पाण्याचा चांगला निचरा होणारी माती\nटीप: पाणी साचू देऊ नका."

        else -> "$crop\n\nपिकाची योग्य माहिती स्थानिक हवामान आणि मातीवर अवलंबून असते."
    }
    val marathiFertilizerInfo = when (crop.lowercase()) {

        "rice" -> "नायट्रोजन, फॉस्फरस आणि पोटॅशियमयुक्त खत वापरा."

        "maize" -> "NPK खताचा योग्य प्रमाणात वापर करा."

        "chickpea" -> "मुळांच्या चांगल्या वाढीसाठी फॉस्फरसयुक्त खत वापरा."

        "kidneybeans" -> "संतुलित NPK खत वापरा."

        "pigeonpeas" -> "फॉस्फरस आणि पोटॅशियमयुक्त खत वापरा."

        "mango" -> "सेंद्रिय खत आणि संतुलित NPK खत वापरा."

        "banana" -> "नायट्रोजन आणि पोटॅशियमयुक्त खत वापरा."

        "mungbean" -> "फॉस्फरसयुक्त खत आणि सेंद्रिय खत वापरा."

        else -> "माती परीक्षणानुसार योग्य खत वापरा."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            "🌱 Crop Information",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF2E7D32)
        )
        Spacer(modifier = Modifier.height(15.dp))

        Button(
            onClick = { isMarathi = !isMarathi },
            colors = ButtonDefaults.buttonColors(
                containerColor = Green
            )
        ) {
            Text(if (isMarathi) "English" else "मराठी")
        }

        Spacer(modifier = Modifier.height(25.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Text(
                if (isMarathi) marathiCropInfo else cropInfo,
                modifier = Modifier.padding(24.dp),
                fontSize = 18.sp,
                lineHeight = 28.sp
            )
        }
        Spacer(modifier = Modifier.height(15.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    if (isMarathi) "🌿 खतांची शिफारस" else "🌿 Fertilizer Recommendation",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreen
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    if (isMarathi) marathiFertilizerInfo else fertilizerInfo,
                    fontSize = 17.sp,
                    lineHeight = 26.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2E7D32)
            )
        ) {
            Text("Back to Crop Prediction")
        }
    }
}
suspend fun getWeatherByCity(city: String): JSONObject {

    val encodedCity = URLEncoder.encode(city, "UTF-8")

    val geoUrl = URL(
        "https://geocoding-api.open-meteo.com/v1/search?name=$encodedCity&count=1"
    )

    val geoConnection = geoUrl.openConnection() as HttpURLConnection
    geoConnection.connectTimeout = 10000
    geoConnection.readTimeout = 10000

    val geoResponse = JSONObject(
        geoConnection.inputStream.bufferedReader().use { it.readText() }
    )
    geoConnection.disconnect()

    val results = geoResponse.optJSONArray("results")
        ?: throw Exception("City not found")

    if (results.length() == 0) {
        throw Exception("City not found")
    }

    val place = results.getJSONObject(0)
    val latitude = place.getDouble("latitude")
    val longitude = place.getDouble("longitude")

    val weatherUrl = URL(
        "https://api.open-meteo.com/v1/forecast?" +
                "latitude=$latitude&longitude=$longitude" +
                "&current=temperature_2m,relative_humidity_2m,precipitation,wind_speed_10m" +
                "&daily=temperature_2m_max,temperature_2m_min,precipitation_probability_max" +
                "&forecast_days=7&timezone=auto"
    )

    val connection = weatherUrl.openConnection() as HttpURLConnection
    connection.connectTimeout = 10000
    connection.readTimeout = 10000

    val response = JSONObject(
        connection.inputStream.bufferedReader().use { it.readText() }
    )

    connection.disconnect()

    return response
}
    suspend fun getWeatherByCoordinates(
        latitude: Double,
        longitude: Double
    ): JSONObject {

        return withContext(Dispatchers.IO) {

            val url = URL(
                "https://api.open-meteo.com/v1/forecast?" +
                        "latitude=$latitude&longitude=$longitude" +
                        "&current=temperature_2m,relative_humidity_2m,precipitation,precipitation_probability,wind_speed_10m" +
                        "&daily=temperature_2m_max,temperature_2m_min,precipitation_probability_max" +
                        "&forecast_days=7&timezone=auto"
            )

            val connection = url.openConnection() as HttpURLConnection

            connection.requestMethod = "GET"
            connection.connectTimeout = 15000
            connection.readTimeout = 15000

            try {
                val response = connection.inputStream
                    .bufferedReader()
                    .use { it.readText() }

                JSONObject(response)
            } finally {
                connection.disconnect()
            }
        }
    }