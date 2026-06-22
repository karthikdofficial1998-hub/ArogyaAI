package com.example.arogyaai

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.activity.viewModels
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.arogyaai.data.UserPreferences
import com.example.arogyaai.service.StepCounterService
import com.example.arogyaai.ui.home.HomeScreen
import com.example.arogyaai.ui.onboarding.OnboardingScreen
import com.example.arogyaai.ui.profile.ProfileScreen
import com.example.arogyaai.ui.reports.ReportsScreen
import com.example.arogyaai.ui.scan.ScanResultScreen
import com.example.arogyaai.ui.splash.SplashScreen
import com.example.arogyaai.ui.theme.ArogyaAITheme
import com.example.arogyaai.viewmodel.HomeViewModel
import com.example.arogyaai.viewmodel.ReportsViewModel
import com.example.arogyaai.viewmodel.ScanViewModel
import com.example.arogyaai.viewmodel.SplashViewModel

class MainActivity : ComponentActivity() {
    private val splashViewModel: SplashViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SplashViewModel(UserPreferences(applicationContext)) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        
        splashScreen.setKeepOnScreenCondition {
            splashViewModel.isLoading.value
        }

        enableEdgeToEdge()
        requestStepCounterPermission()
        setContent {
            ArogyaAITheme {
                AppNavigation(splashViewModel)
            }
        }
    }

    private fun requestStepCounterPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACTIVITY_RECOGNITION), 100)
            } else {
                startStepCounterService()
            }
        } else {
            startStepCounterService()
        }
    }

    private fun startStepCounterService() {
        val intent = Intent(this, StepCounterService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startStepCounterService()
        }
    }
}

@Composable
fun AppNavigation(viewModel: SplashViewModel) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val isLoading by viewModel.isLoading.collectAsState()
    val isOnboardingCompleted by viewModel.isOnboardingCompleted.collectAsState()
    
    val scanViewModel: ScanViewModel = viewModel()
    val homeViewModel: HomeViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val app = context.applicationContext as ArogyaApplication
                return HomeViewModel(app.repository, app.userPreferences) as T
            }
        }
    )

    val reportsViewModel: ReportsViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val app = context.applicationContext as ArogyaApplication
                return ReportsViewModel(app.repository) as T
            }
        }
    )
    
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            capturedBitmap = bitmap
            navController.navigate("scan_result")
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            cameraLauncher.launch()
        }
    }

    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") {
            SplashScreen()
            
            LaunchedEffect(isLoading) {
                if (!isLoading) {
                    val destination = if (isOnboardingCompleted) "home" else "onboarding"
                    navController.navigate(destination) {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            }
        }
        composable("onboarding") {
            OnboardingScreen(
                onContinueClick = {
                    viewModel.setOnboardingCompleted()
                    navController.navigate("home") {
                        popUpTo("onboarding") { inclusive = true }
                    }
                }
            )
        }
        composable("home") {
            HomeScreen(
                onScanClick = {
                    val permissionCheckResult = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                    if (permissionCheckResult == PackageManager.PERMISSION_GRANTED) {
                        cameraLauncher.launch()
                    } else {
                        permissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                },
                onReportsClick = {
                    navController.navigate("reports")
                },
                onProfileClick = {
                    navController.navigate("profile")
                },
                viewModel = homeViewModel
            )
        }

        composable("profile") {
            ProfileScreen(
                onBackClick = { navController.popBackStack() },
                onLogoutClick = {
                    // Placeholder for logout logic
                    navController.navigate("onboarding") {
                        popUpTo(0)
                    }
                }
            )
        }

        composable("reports") {
            ReportsScreen(
                onBackClick = { navController.popBackStack() },
                viewModel = reportsViewModel
            )
        }

        composable("scan_result") {
            ScanResultScreen(
                bitmap = capturedBitmap,
                viewModel = scanViewModel,
                onAddClick = { nutrition ->
                    homeViewModel.addNutrition(nutrition)
                    navController.popBackStack("home", inclusive = false)
                },
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
