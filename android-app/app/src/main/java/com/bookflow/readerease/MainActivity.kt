
package com.bookflow.readerease

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.bookflow.readerease.ui.theme.ReaderEaseTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ReaderEaseTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color(0xFFF8F7F3)
                ) { innerPadding ->
                    BookFlowWelcomeScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun BookFlowWelcomeScreen(modifier: Modifier = Modifier) {

    var showSignIn by remember { mutableStateOf(false) }

    if (showSignIn) {
        GoogleSignInScreen(
            modifier = modifier,
            onBack = { showSignIn = false }
        )
    } else {

        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            Color(0xFF4355B9),
                            RoundedCornerShape(13.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "B",
                        color = Color.White,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = "BookFlow",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF242943)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                Image(
                    painter = painterResource(
                        id = R.drawable.bookflow_welcome_illustration
                    ),
                    contentDescription = "Open book with a brain made of words",
                    modifier = Modifier.size(220.dp),
                    contentScale = ContentScale.Fit
                )

                Spacer(modifier = Modifier.height(36.dp))

                Text(
                    text = "READ. LEARN. GROW.",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4355B9),
                    letterSpacing = 2.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Every book,\na new adventure.",
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF242943),
                    textAlign = TextAlign.Center,
                    lineHeight = 42.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Discover easier words, understand more, " +
                            "and build your knowledge as you read.",
                    fontSize = 16.sp,
                    color = Color(0xFF77798A),
                    textAlign = TextAlign.Center,
                    lineHeight = 25.sp
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Button(
                    onClick = { showSignIn = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4355B9)
                    )
                ) {
                    Text(
                        text = "Get Started",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Make every word easier to understand.",
                    fontSize = 13.sp,
                    color = Color(0xFF77798A),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun GoogleSignInScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit
) {

    val context = LocalContext.current

    val credentialManager = remember {
        CredentialManager.create(context)
    }

    val coroutineScope = rememberCoroutineScope()

    val auth = remember {
        FirebaseAuth.getInstance()
    }

    var isLoading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var isSignedIn by remember {
        mutableStateOf(auth.currentUser != null)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8F7F3))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = if (isSignedIn) "Welcome to BookFlow!"
            else "Welcome to BookFlow",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF242943),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = if (isSignedIn)
                "Your account is successfully connected."
            else
                "Sign in to begin your reading journey.",
            fontSize = 16.sp,
            color = Color(0xFF77798A),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(40.dp))

        if (!isSignedIn) {

            Button(
                onClick = {

                    if (isLoading) return@Button

                    coroutineScope.launch {

                        isLoading = true
                        message = ""

                        try {

                            val googleOption =
                                GetGoogleIdOption.Builder()
                                    .setServerClientId(
                                        context.getString(
                                            R.string.default_web_client_id
                                        )
                                    )
                                    .setFilterByAuthorizedAccounts(false)
                                    .build()

                            val request =
                                GetCredentialRequest.Builder()
                                    .addCredentialOption(googleOption)
                                    .build()

                            val result =
                                credentialManager.getCredential(
                                    context = context,
                                    request = request
                                )

                            val credential = result.credential

                            if (
                                credential is CustomCredential &&
                                credential.type ==
                                GoogleIdTokenCredential
                                    .TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                            ) {

                                val googleToken =
                                    GoogleIdTokenCredential.createFrom(
                                        credential.data
                                    )

                                val firebaseCredential =
                                    GoogleAuthProvider.getCredential(
                                        googleToken.idToken,
                                        null
                                    )

                                auth.signInWithCredential(
                                    firebaseCredential
                                ).addOnCompleteListener { task ->

                                    isLoading = false

                                    if (task.isSuccessful) {

                                        val user = auth.currentUser

                                        isSignedIn = true

                                        message =
                                            "Signed in successfully: ${user?.email}"

                                    } else {

                                        message =
                                            task.exception?.localizedMessage
                                                ?: "Firebase sign-in failed."
                                    }
                                }

                            } else {

                                isLoading = false

                                message =
                                    "Google account credential was not received."
                            }

                        } catch (e: GetCredentialException) {

                            isLoading = false

                            message = e.localizedMessage
                                ?: "Google sign-in was cancelled or failed."

                        } catch (e: Exception) {

                            isLoading = false

                            message = e.localizedMessage
                                ?: "Something went wrong."
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4355B9)
                )
            ) {

                Text(
                    text = if (isLoading)
                        "Signing in..."
                    else
                        "Continue with Google",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

        } else {

            Text(
                text = auth.currentUser?.email ?: "",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF4355B9),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = message,
            fontSize = 13.sp,
            color = if (message.startsWith("Signed in successfully")) {
                Color(0xFF23834A)
            } else {
                Color(0xFF77798A)
            },
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Your reading journey starts here.",
            fontSize = 13.sp,
            color = Color(0xFF77798A)
        )

        Spacer(modifier = Modifier.height(32.dp))

        TextButton(
            onClick = onBack
        ) {
            Text(
                text = "Back",
                color = Color(0xFF4355B9)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BookFlowWelcomePreview() {
    ReaderEaseTheme {
        BookFlowWelcomeScreen()
    }
}
