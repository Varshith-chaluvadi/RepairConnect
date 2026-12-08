
package com.example.repairconnect.screens

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val LoginOrange = Color(0xFFF47745)
private val LoginGrey = Color(0xFF666666)
private val LoginBorder = Color(0xFFDDDDDD)

@Composable
fun LoginScreen(
    onLogin: (String, String, (String?) -> Unit) -> Unit,
    onSignUp: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var loginError by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp)
    ) {
        Spacer(modifier = Modifier.height(65.dp))

        // Customer badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Surface(
                shape = RoundedCornerShape(30.dp),
                color = Color(0xFFE0F5F0)
            ) {
                Text(
                    text = "Customer",
                    modifier = Modifier.padding(
                        horizontal = 22.dp,
                        vertical = 9.dp
                    ),
                    color = Color(0xFF20A88A),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = "Welcome back!",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Login to find trusted repair professionals",
            fontSize = 17.sp,
            color = LoginGrey
        )

        Spacer(modifier = Modifier.height(62.dp))

        // Sign In / Sign Up tabs
        Row(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Sign In",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = LoginOrange
                )

                Spacer(modifier = Modifier.height(24.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(LoginOrange)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Sign Up",
                    fontSize = 19.sp,
                    color = LoginOrange
                )

                Spacer(modifier = Modifier.height(24.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(Color.Transparent)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Email field
        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                loginError = ""
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp),
            placeholder = {
                Text("Email Address", fontSize = 18.sp)
            },
            leadingIcon = {
                Icon(
                    Icons.Filled.Email,
                    contentDescription = "Email",
                    tint = LoginGrey
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),
            shape = RoundedCornerShape(22.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = LoginOrange,
                unfocusedBorderColor = LoginBorder,
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black
            )
        )

        Spacer(modifier = Modifier.height(22.dp))

        // Password field
        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                loginError = ""
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp),
            placeholder = {
                Text("Password", fontSize = 18.sp)
            },
            leadingIcon = {
                Icon(
                    Icons.Filled.Lock,
                    contentDescription = "Password",
                    tint = LoginGrey
                )
            },
            trailingIcon = {
                IconButton(
                    onClick = {
                        showPassword = !showPassword
                    }
                ) {
                    Icon(
                        imageVector = if (showPassword)
                            Icons.Filled.Visibility
                        else
                            Icons.Filled.VisibilityOff,
                        contentDescription = "Toggle password visibility",
                        tint = LoginGrey
                    )
                }
            },
            singleLine = true,
            visualTransformation = if (showPassword)
                VisualTransformation.None
            else
                PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),
            shape = RoundedCornerShape(22.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = LoginOrange,
                unfocusedBorderColor = LoginBorder,
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black
            )
        )

        if (loginError.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = loginError,
                color = Color.Red,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(55.dp))

        // Continue with Email
        Button(
            onClick = {
                when {
                    email.isBlank() && password.isBlank() ->
                        loginError = "Please enter your email address and password."

                    email.isBlank() ->
                        loginError = "Please enter your email address."

                    !Patterns.EMAIL_ADDRESS
                        .matcher(email.trim())
                        .matches() ->
                        loginError = "Please enter a valid email address."

                    password.isBlank() ->
                        loginError = "Please enter your password."

                    else -> {
                        loginError = ""
                        onLogin(email.trim(), password) { error ->
                            loginError = error ?: ""
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp),
            shape = RoundedCornerShape(22.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = LoginOrange
            )
        ) {
            Icon(
                Icons.Filled.Email,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Continue with Email",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(30.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Don't have an account?",
                color = LoginGrey,
                fontSize = 14.sp
            )

            TextButton(onClick = onSignUp) {
                Text(
                    "Sign Up",
                    color = LoginOrange,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}