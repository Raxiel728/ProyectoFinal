package com.example.proyectotec



import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.proyectotec.ui.theme.login.LoginScreen
import com.example.proyectotec.ui.theme.register.RegisterScreen
import com.example.proyectotec.ui.theme.home.HomeScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.proyectotec.ui.theme.ProyectoTecTheme



class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ProyectoTecTheme {
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = "login"
                    ) {

                        composable("login") {
                            LoginScreen(navController)
                        }

                        composable("register") {
                            RegisterScreen(navController)
                        }

                        composable("home") {
                            HomeScreen()
                        }

                    }
                }



            /*
            var showLogin by remember { mutableStateOf(true) }

            if (showLogin) {
                LoginScreen(
                    onLoginClick = { email, password ->
                        println("LOGIN -> Email: $email | Password: $password")
                    },
                    onRegisterClick = {
                        showLogin = false
                    }
                )
            } else {
                /*RegisterScreen(
                    onRegisterClick = { name, email, password ->
                        println("REGISTER -> Nombre: $name | Email: $email | Password: $password")
                    },
                    onBackToLogin = {
                        showLogin = true
                    })*/
                RegisterScreen(onBackToLogin = {
                                showLogin = true
                            }
                )
            }*/
            }
        }
    }


/*
@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ProyectoTecTheme {
        Greeting("Android")
    }
}*/