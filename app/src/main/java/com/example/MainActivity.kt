package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.credentials.CredentialManager
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.FirebaseAiRepository
import com.example.data.NextStepDatabase
import com.example.data.NextStepRepository
import com.example.firebase.AuthScreen
import com.example.firebase.FirestoreSyncRepository
import com.example.firebase.configureAppCheck
import com.example.firebase.signOutUser
import com.example.ui.navigation.NextStepApp
import com.example.ui.state.NextStepViewModel
import com.example.ui.theme.NextStepEduTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or Firebase calls.
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        val database = NextStepDatabase.getInstance(applicationContext)
        val localRepository = NextStepRepository(database.nextStepDao())
        val cloudRepository = FirestoreSyncRepository(applicationContext)
        val aiRepository = FirebaseAiRepository()
        val credentialManager = CredentialManager.create(this)

        setContent {
            NextStepEduTheme {
                var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
                val scope = rememberCoroutineScope()

                DisposableEffect(Unit) {
                    val listener = FirebaseAuth.AuthStateListener { auth ->
                        currentUser = auth.currentUser
                    }
                    Firebase.auth.addAuthStateListener(listener)
                    onDispose {
                        Firebase.auth.removeAuthStateListener(listener)
                    }
                }

                if (currentUser == null) {
                    AuthScreen(
                        onAuthSuccess = {
                            currentUser = Firebase.auth.currentUser
                        }
                    )
                } else {
                    val uid = currentUser!!.uid
                    key(uid) {
                        val vm: NextStepViewModel = viewModel(
                            key = uid,
                            factory = NextStepViewModel.Factory(
                                repository = localRepository,
                                cloudRepository = cloudRepository,
                                aiRepository = aiRepository,
                            ),
                        )
                        NextStepApp(
                            viewModel = vm,
                            onSignOut = {
                                signOutUser(
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onSignOutComplete = {
                                        currentUser = null
                                    },
                                )
                            },
                        )
                    }
                }
            }
        }
    }
}
