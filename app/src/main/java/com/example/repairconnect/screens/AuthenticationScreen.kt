
package com.example.repairconnect.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.repairconnect.R
import androidx.compose.ui.layout.ContentScale

private val AuthBlue = Color(0xFF2864E8)
private val AuthBackground = Color(0xFFF4F7FF)

private val AuthPurple = Color(0xFF7041B8)
private val AuthPurpleDark = Color(0xFF512A91)
private val AuthPurpleLight = Color(0xFFF1E9FA)
private val AuthProfessionalBackground = Color(0xFFF8F5FC)

private val FieldBorder = Color(0xFFE2E2E6)
private val TextDark = Color(0xFF252525)
private val TextGrey = Color(0xFF858585)

@Composable
fun AuthenticationScreen(
    role: String,
    onBack: () -> Unit,
    onSignIn: (String, String, (String?) -> Unit) -> Unit,
    onSignUp: (String, String, String, String, (String?) -> Unit) -> Unit,
    onGoogleSignIn: (() -> Unit)? = null
) {
    var isSignUp by remember { mutableStateOf(true) }

    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val isProfessional =
        role.equals("professional", ignoreCase = true)

    val roleLabel =
        if (isProfessional) "Professional" else "Customer"

    val primaryColor =
        if (isProfessional) AuthPurple else AuthBlue

    val screenBackground =
        if (isProfessional) {
            AuthProfessionalBackground
        } else {
            AuthBackground
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(
                start = 24.dp,
                end = 24.dp,
                top = 22.dp,
                bottom = 30.dp
            )
    ) {

        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = TextDark,
                    modifier = Modifier.size(27.dp)
                )
            }

            Surface(
                color = primaryColor.copy(alpha = 0.13f),
                shape = RoundedCornerShape(50.dp)
            ) {
                Text(
                    text = roleLabel,
                    color = primaryColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(
                        horizontal = 20.dp,
                        vertical = 10.dp
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Heading
        Text(
            text = if (isSignUp)
                "Create your account"
            else
                "Welcome back!",
            fontSize = 29.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
        )

        Spacer(modifier = Modifier.height(9.dp))

        Text(
            text = if (isSignUp)
                "Join RepairConnect and get started."
            else
                "Sign in to continue your journey.",
            fontSize = 16.sp,
            color = TextGrey
        )

        Spacer(modifier = Modifier.height(35.dp))

        // Sign Up / Sign In tabs
        Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            AuthTab(
                text = "Sign Up",
                selected = isSignUp,
                primaryColor = primaryColor,
                modifier = Modifier.weight(1f)
            ) {
                isSignUp = true
                errorMessage = null
            }

            AuthTab(
                text = "Sign In",
                selected = !isSignUp,
                primaryColor = primaryColor,
                modifier = Modifier.weight(1f)
            ) {
                isSignUp = false
                errorMessage = null
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        // Registration fields
        if (isSignUp) {

            AuthTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = "Full Name",
                primaryColor = primaryColor,
                icon = {
                    Icon(Icons.Default.Person, null)
                }
            )

            Spacer(modifier = Modifier.height(17.dp))

            AuthTextField(
                value = email,
                onValueChange = { email = it },
                label = "Email Address",
                primaryColor = primaryColor,
                icon = {
                    Icon(Icons.Default.Email, null)
                }
            )

            Spacer(modifier = Modifier.height(17.dp))

            AuthTextField(
                value = phone,
                onValueChange = { phone = it },
                label = "Phone Number",
                primaryColor = primaryColor,
                icon = {
                    Icon(Icons.Default.Phone, null)
                }
            )

            Spacer(modifier = Modifier.height(17.dp))

            AuthTextField(
                value = password,
                onValueChange = { password = it },
                label = "Password",
                primaryColor = primaryColor,
                icon = {
                    Icon(Icons.Default.Lock, null)
                },
                isPassword = true,
                passwordVisible = passwordVisible,
                onVisibilityChange = {
                    passwordVisible = !passwordVisible
                }
            )

            Spacer(modifier = Modifier.height(17.dp))

            AuthTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = "Confirm Password",
                primaryColor = primaryColor,
                icon = {
                    Icon(Icons.Default.Lock, null)
                },
                isPassword = true,
                passwordVisible = confirmPasswordVisible,
                onVisibilityChange = {
                    confirmPasswordVisible = !confirmPasswordVisible
                }
            )

        } else {

            // Login fields
            AuthTextField(
                value = email,
                onValueChange = { email = it },
                label = "Email Address",
                primaryColor = primaryColor,
                icon = {
                    Icon(Icons.Default.Email, null)
                }
            )

            Spacer(modifier = Modifier.height(18.dp))

            AuthTextField(
                value = password,
                onValueChange = { password = it },
                label = "Password",
                primaryColor = primaryColor,
                icon = {
                    Icon(Icons.Default.Lock, null)
                },
                isPassword = true,
                passwordVisible = passwordVisible,
                onVisibilityChange = {
                    passwordVisible = !passwordVisible
                }
            )
        }

        // Error message
        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = errorMessage.orEmpty(),
                color = Color.Red,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(27.dp))

        // Main action button
        Button(
            onClick = {
                errorMessage = null

                when {
                    email.isBlank() ->
                        errorMessage = "Please enter your email address."

                    !android.util.Patterns.EMAIL_ADDRESS
                        .matcher(email.trim()).matches() ->
                        errorMessage = "Please enter a valid email address."

                    password.isBlank() ->
                        errorMessage = "Please enter your password."

                    isSignUp && fullName.isBlank() ->
                        errorMessage = "Please enter your full name."

                    isSignUp && phone.isBlank() ->
                        errorMessage = "Please enter your phone number."

                    isSignUp && password.length < 6 ->
                        errorMessage = "Password must contain at least 6 characters."

                    isSignUp && password != confirmPassword ->
                        errorMessage = "Passwords do not match."

                    else -> {
                        isLoading = true

                        if (isSignUp) {
                            onSignUp(
                                fullName.trim(),
                                email.trim(),
                                phone.trim(),
                                password
                            ) { error ->
                                isLoading = false
                                errorMessage = error
                            }
                        } else {
                            onSignIn(
                                email.trim(),
                                password
                            ) { error ->
                                isLoading = false
                                errorMessage = error
                            }
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp),
            enabled = !isLoading,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = primaryColor
            )
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = if (isSignUp)
                        "Create Account"
                    else
                        "Sign In",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Divider
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = FieldBorder
            )

            Text(
                text = "  or  ",
                color = TextGrey,
                fontSize = 14.sp
            )

            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = FieldBorder
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Google sign-in button
        OutlinedButton(
            onClick = {
                if (onGoogleSignIn != null) {
                    onGoogleSignIn()
                } else {
                    errorMessage = "Google sign-in has not been connected yet."
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp),
            shape = RoundedCornerShape(15.dp),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                FieldBorder
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White
            )
        ) {
            Image(
                painter = painterResource(id = R.drawable.google_g_logo),
                contentDescription = "Google Logo",
                modifier = Modifier.size(42.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.width(4.dp))

            Text(
                text = "Continue with Google",
                color = TextDark,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(25.dp))
    }
}

@Composable
private fun AuthTab(
    text: String,
    selected: Boolean,
    primaryColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = if (selected) primaryColor else TextGrey,
                fontSize = 17.sp,
                fontWeight = if (selected)
                    FontWeight.Bold
                else
                    FontWeight.Medium
            )
        }

        HorizontalDivider(
            thickness = if (selected) 3.dp else 1.dp,
            color = if (selected) primaryColor else FieldBorder
        )
    }
}

@Composable
private fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    primaryColor: Color,
    icon: @Composable (() -> Unit)? = null,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onVisibilityChange: (() -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .height(65.dp),
        placeholder = {
            Text(
                text = label,
                fontSize = 17.sp,
                color = Color(0xFF62616A)
            )
        },
        leadingIcon = icon,
        singleLine = true,
        shape = RoundedCornerShape(17.dp),
        visualTransformation = if (isPassword && !passwordVisible)
            PasswordVisualTransformation()
        else
            VisualTransformation.None,
        trailingIcon = {
            if (isPassword) {
                IconButton(
                    onClick = {
                        onVisibilityChange?.invoke()
                    }
                ) {
                    Icon(
                        imageVector = if (passwordVisible)
                            Icons.Default.Visibility
                        else
                            Icons.Default.VisibilityOff,
                        contentDescription = if (passwordVisible)
                            "Hide password"
                        else
                            "Show password",
                        tint = primaryColor,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = primaryColor,
            unfocusedBorderColor = FieldBorder,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            cursorColor = primaryColor,
            focusedLeadingIconColor = TextGrey,
            unfocusedLeadingIconColor = TextGrey
        )
    )
}