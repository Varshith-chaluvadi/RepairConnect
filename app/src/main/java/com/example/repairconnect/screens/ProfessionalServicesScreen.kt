
package com.example.repairconnect.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

// COLORS - MATCHING EDIT PROFILE

private val ServicesPurple = Color(0xFF7041B8)
private val ServicesLightPurple = Color(0xFFF1E9FA)
private val ServicesBackground = Color(0xFFF8F5FC)
private val ServicesText = Color(0xFF25213A)
private val ServicesGray = Color(0xFF88838E)

private data class ServiceOption(
    val name: String,
    val emoji: String,
    val description: String
)

private data class CategoryServiceDetails(
    val serviceTitle: String = "",
    val aboutProfessional: String = "",
    val startingPrice: String = "",
    val servicesOffered: List<String> = emptyList()
)

private enum class ServicesPage {
    LIST,
    CATEGORY,
    DETAILS
}

@Composable
fun ProfessionalServicesScreen(
    onBack: () -> Unit
) {

    val auth = remember { FirebaseAuth.getInstance() }
    val firestore = remember { FirebaseFirestore.getInstance() }

    val uid = auth.currentUser?.uid

    // AVAILABLE CATEGORIES

    val categories = remember {
        listOf(
            ServiceOption(
                "Mobile",
                "📱",
                "Mobile phone repair and troubleshooting"
            ),
            ServiceOption(
                "Laptop",
                "💻",
                "Laptop and computer repair"
            ),
            ServiceOption(
                "AC",
                "❄️",
                "Air conditioner repair and servicing"
            ),
            ServiceOption(
                "Plumbing",
                "🚰",
                "Plumbing and pipe repair"
            ),
            ServiceOption(
                "Electrical",
                "💡",
                "Electrical installation and repair"
            ),
            ServiceOption(
                "Home Appliances",
                "🧺",
                "Home appliance repair"
            ),
            ServiceOption(
                "Carpenter",
                "🪚",
                "Furniture and woodwork services"
            ),
            ServiceOption(
                "Painting",
                "🎨",
                "Painting and wall repair"
            )
        )
    }

    // SCREEN STATE

    var currentPage by remember {
        mutableStateOf(ServicesPage.LIST)
    }

    var selectedCategory by remember {
        mutableStateOf("")
    }

    var details by remember {
        mutableStateOf(CategoryServiceDetails())
    }

    var newService by remember {
        mutableStateOf("")
    }

    var savedServices by remember {
        mutableStateOf<Map<String, CategoryServiceDetails>>(emptyMap())
    }

    var isLoading by remember {
        mutableStateOf(true)
    }

    var isSaving by remember {
        mutableStateOf(false)
    }

    var message by remember {
        mutableStateOf("")
    }

    var isError by remember {
        mutableStateOf(false)
    }

    // LOAD SERVICES FROM FIRESTORE

    fun loadServices() {

        if (uid == null) {
            isLoading = false
            message = "Please log in as a professional."
            isError = true
            return
        }

        isLoading = true

        firestore.collection("professionals")
            .document(uid)
            .collection("services")
            .get()
            .addOnSuccessListener { snapshot ->

                val loadedServices =
                    snapshot.documents.associate { document ->

                        document.id to CategoryServiceDetails(

                            serviceTitle = document
                                .getString("serviceTitle")
                                .orEmpty(),

                            aboutProfessional = document
                                .getString("aboutProfessional")
                                .orEmpty(),

                            startingPrice = document
                                .getString("startingPrice")
                                .orEmpty(),

                            servicesOffered = (
                                    document.get("servicesOffered")
                                            as? List<*>
                                    )?.filterIsInstance<String>()
                                ?: emptyList()
                        )
                    }

                savedServices = loadedServices
                isLoading = false
            }
            .addOnFailureListener { exception ->

                isLoading = false

                message = exception.message
                    ?: "Could not load your services."

                isError = true
            }
    }

    LaunchedEffect(uid) {
        loadServices()
    }

    // OPEN ADD SERVICE SCREEN

    fun openAddService() {

        selectedCategory = ""
        details = CategoryServiceDetails()
        newService = ""
        message = ""

        currentPage = ServicesPage.CATEGORY
    }

    // OPEN CATEGORY FOR EDITING

    fun openServiceForEditing(category: String) {

        selectedCategory = category

        details = savedServices[category]
            ?: CategoryServiceDetails()

        newService = ""
        message = ""

        currentPage = ServicesPage.DETAILS
    }

    // BACK NAVIGATION

    fun goBack() {

        when (currentPage) {

            ServicesPage.LIST -> {
                onBack()
            }

            ServicesPage.CATEGORY -> {
                currentPage = ServicesPage.LIST
            }

            ServicesPage.DETAILS -> {

                currentPage =
                    if (savedServices.containsKey(selectedCategory)) {
                        ServicesPage.LIST
                    } else {
                        ServicesPage.CATEGORY
                    }
            }
        }
    }

    BackHandler {
        goBack()
    }

    // MAIN SCREEN

    Scaffold(

        containerColor = ServicesBackground,

        topBar = {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ServicesBackground)
                    .padding(
                        horizontal = 16.dp,
                        vertical = 12.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {

                TextButton(
                    onClick = { goBack() }
                ) {
                    Text(
                        "←",
                        color = ServicesPurple,
                        fontSize = 25.sp
                    )
                }

                Text(
                    text = when (currentPage) {

                        ServicesPage.LIST -> "My Services"

                        ServicesPage.CATEGORY -> "Add Service"

                        ServicesPage.DETAILS -> "Service Details"
                    },
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = ServicesPurple
                )
            }
        }

    ) { padding ->

        Column(

            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),

            verticalArrangement = Arrangement.spacedBy(18.dp)

        ) {

            when (currentPage) {

                // ==================================
                // PAGE 1: MY SERVICES
                // ==================================

                ServicesPage.LIST -> {

                    Column(
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {

                        Text(
                            "Manage your services",
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold,
                            color = ServicesText
                        )

                        Text(
                            "Keep your professional services up to date.",
                            fontSize = 14.sp,
                            color = ServicesGray
                        )
                    }

                    Text(
                        "Your Added Services",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = ServicesText
                    )

                    if (isLoading) {

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(35.dp),
                            contentAlignment = Alignment.Center
                        ) {

                            CircularProgressIndicator(
                                color = ServicesPurple
                            )
                        }

                    } else if (savedServices.isEmpty()) {

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 2.dp
                            )
                        ) {

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(25.dp),

                                horizontalAlignment = Alignment.CenterHorizontally,

                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {

                                Text(
                                    "🛠️",
                                    fontSize = 42.sp
                                )

                                Text(
                                    "No services added yet",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ServicesText
                                )

                                Text(
                                    "Add your first service to help customers find you.",
                                    fontSize = 13.sp,
                                    color = ServicesGray
                                )
                            }
                        }

                    } else {

                        // SHOW SAVED SERVICE CARDS

                        categories.forEach { category ->

                            val serviceDetails =
                                savedServices[category.name]

                            if (serviceDetails != null) {

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            openServiceForEditing(
                                                category.name
                                            )
                                        },

                                    shape = RoundedCornerShape(20.dp),

                                    colors = CardDefaults.cardColors(
                                        containerColor = Color.White
                                    ),

                                    elevation = CardDefaults.cardElevation(
                                        defaultElevation = 3.dp
                                    )
                                ) {

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),

                                        verticalAlignment = Alignment.CenterVertically
                                    ) {

                                        Box(
                                            modifier = Modifier
                                                .size(70.dp)
                                                .background(
                                                    ServicesLightPurple,
                                                    RoundedCornerShape(20.dp)
                                                ),

                                            contentAlignment = Alignment.Center
                                        ) {

                                            Text(
                                                category.emoji,
                                                fontSize = 34.sp
                                            )
                                        }

                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(start = 15.dp),

                                            verticalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {

                                            Text(
                                                category.name,
                                                fontSize = 21.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = ServicesPurple
                                            )

                                            Text(
                                                serviceDetails.serviceTitle
                                                    .ifBlank {
                                                        category.description
                                                    },

                                                fontSize = 13.sp,
                                                color = ServicesGray,
                                                maxLines = 2
                                            )

                                            Text(
                                                "Tap to modify",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = ServicesPurple
                                            )
                                        }

                                        Text(
                                            "›",
                                            fontSize = 36.sp,
                                            color = ServicesPurple
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // ADD SERVICE BUTTON

                    Button(
                        onClick = {
                            openAddService()
                        },

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),

                        shape = RoundedCornerShape(12.dp),

                        colors = ButtonDefaults.buttonColors(
                            containerColor = ServicesPurple
                        )
                    ) {

                        Text(
                            "+ Add Service",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // ==================================
                // PAGE 2: SELECT CATEGORY
                // ==================================

                ServicesPage.CATEGORY -> {

                    Column(
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {

                        Text(
                            "Add a New Service",
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold,
                            color = ServicesText
                        )

                        Text(
                            "Select one category for the service you provide.",
                            fontSize = 14.sp,
                            color = ServicesGray
                        )
                    }

                    categories
                        .filterNot {
                            savedServices.containsKey(it.name)
                        }
                        .forEach { category ->

                            Card(

                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {

                                        selectedCategory = category.name

                                        details = CategoryServiceDetails()

                                        newService = ""
                                        message = ""

                                        currentPage = ServicesPage.DETAILS
                                    },

                                shape = RoundedCornerShape(18.dp),

                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White
                                ),

                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = 2.dp
                                )

                            ) {

                                Row(

                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),

                                    verticalAlignment = Alignment.CenterVertically

                                ) {

                                    Box(

                                        modifier = Modifier
                                            .size(58.dp)
                                            .background(
                                                ServicesLightPurple,
                                                RoundedCornerShape(16.dp)
                                            ),

                                        contentAlignment = Alignment.Center

                                    ) {

                                        Text(
                                            category.emoji,
                                            fontSize = 29.sp
                                        )
                                    }

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(start = 14.dp),

                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {

                                        Text(
                                            category.name,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ServicesText
                                        )

                                        Text(
                                            category.description,
                                            fontSize = 12.sp,
                                            color = ServicesGray
                                        )
                                    }

                                    Text(
                                        "›",
                                        fontSize = 32.sp,
                                        color = ServicesPurple
                                    )
                                }
                            }
                        }

                    if (
                        categories.all {
                            savedServices.containsKey(it.name)
                        }
                    ) {

                        Text(
                            "You have added all available categories.",
                            fontSize = 14.sp,
                            color = ServicesPurple
                        )
                    }
                }

                // ==================================
                // PAGE 3: SERVICE DETAILS FORM
                // ==================================

                ServicesPage.DETAILS -> {

                    Column(
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {

                        Text(
                            "Add Service Details",
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold,
                            color = ServicesText
                        )

                        Text(
                            "Enter the information customers will see on your profile.",
                            fontSize = 14.sp,
                            color = ServicesGray
                        )
                    }

                    Card(

                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(20.dp),

                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),

                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 2.dp
                        )

                    ) {

                        Column(

                            modifier = Modifier.padding(18.dp),

                            verticalArrangement = Arrangement.spacedBy(16.dp)

                        ) {

                            Text(
                                "${categories.firstOrNull {
                                    it.name == selectedCategory
                                }?.emoji ?: "🔧"} $selectedCategory",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = ServicesPurple
                            )

                            // SERVICE TITLE

                            OutlinedTextField(

                                value = details.serviceTitle,

                                onValueChange = {
                                    details = details.copy(
                                        serviceTitle = it
                                    )
                                },

                                modifier = Modifier.fillMaxWidth(),

                                label = {
                                    Text("Professional / Service Title")
                                },

                                placeholder = {
                                    Text("Example: Mobile Repair Specialist")
                                },

                                singleLine = true,

                                shape = RoundedCornerShape(12.dp)
                            )

                            // ABOUT PROFESSIONAL

                            OutlinedTextField(

                                value = details.aboutProfessional,

                                onValueChange = {
                                    details = details.copy(
                                        aboutProfessional = it
                                    )
                                },

                                modifier = Modifier.fillMaxWidth(),

                                label = {
                                    Text("About Professional")
                                },

                                placeholder = {
                                    Text(
                                        "Describe your experience, skills and work quality..."
                                    )
                                },

                                minLines = 4,

                                shape = RoundedCornerShape(12.dp)
                            )

                            // STARTING PRICE

                            OutlinedTextField(

                                value = details.startingPrice,

                                onValueChange = {
                                    details = details.copy(
                                        startingPrice = it
                                    )
                                },

                                modifier = Modifier.fillMaxWidth(),

                                label = {
                                    Text("Starting Price (₹)")
                                },

                                placeholder = {
                                    Text("Example: 299")
                                },

                                singleLine = true,

                                shape = RoundedCornerShape(12.dp)
                            )

                            HorizontalDivider(
                                color = Color(0xFFE7E1EC)
                            )

                            // INDIVIDUAL SERVICES

                            Text(
                                "Individual Services Offered",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = ServicesText
                            )

                            Text(
                                "Add the specific jobs you can perform in this category.",
                                fontSize = 13.sp,
                                color = ServicesGray
                            )

                            // ADD SERVICE INPUT

                            Row(

                                modifier = Modifier.fillMaxWidth(),

                                horizontalArrangement = Arrangement.spacedBy(8.dp),

                                verticalAlignment = Alignment.CenterVertically

                            ) {

                                OutlinedTextField(

                                    value = newService,

                                    onValueChange = {
                                        newService = it
                                    },

                                    modifier = Modifier.weight(1f),

                                    label = {
                                        Text("Add a service")
                                    },

                                    placeholder = {
                                        Text("Example: Screen Replacement")
                                    },

                                    singleLine = true,

                                    shape = RoundedCornerShape(12.dp)
                                )

                                Button(

                                    onClick = {

                                        val value = newService.trim()

                                        if (
                                            value.isNotEmpty() &&
                                            details.servicesOffered.none {
                                                it.equals(
                                                    value,
                                                    ignoreCase = true
                                                )
                                            }
                                        ) {

                                            details = details.copy(

                                                servicesOffered =
                                                    details.servicesOffered + value
                                            )

                                            newService = ""
                                        }
                                    },

                                    shape = RoundedCornerShape(12.dp),

                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ServicesPurple
                                    )

                                ) {

                                    Text("Add")
                                }
                            }

                            // DISPLAY ADDED SERVICES

                            details.servicesOffered.forEach { service ->

                                Row(

                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            ServicesLightPurple,
                                            RoundedCornerShape(12.dp)
                                        )
                                        .padding(
                                            horizontal = 12.dp,
                                            vertical = 7.dp
                                        ),

                                    verticalAlignment = Alignment.CenterVertically

                                ) {

                                    Text(
                                        "✓",
                                        color = Color(0xFF008F68),
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Text(
                                        service,
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(start = 10.dp),

                                        color = ServicesText,
                                        fontSize = 14.sp
                                    )

                                    TextButton(

                                        onClick = {

                                            details = details.copy(

                                                servicesOffered =
                                                    details.servicesOffered.filterNot {
                                                        it == service
                                                    }
                                            )
                                        }

                                    ) {

                                        Text(
                                            "Remove",
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }

                            if (details.servicesOffered.isEmpty()) {

                                Text(
                                    "No individual services added yet.",
                                    fontSize = 13.sp,
                                    color = ServicesGray
                                )
                            }
                        }
                    }

                    // VALIDATION MESSAGE

                    if (message.isNotBlank()) {

                        Text(
                            message,

                            color = if (isError) {
                                MaterialTheme.colorScheme.error
                            } else {
                                ServicesPurple
                            },

                            fontSize = 13.sp
                        )
                    }

                    // SAVE SERVICE BUTTON

                    Button(

                        onClick = {

                            if (uid == null) {

                                message = "Please log in again."
                                isError = true

                                return@Button
                            }

                            if (details.serviceTitle.isBlank()) {

                                message = "Please enter your service title."
                                isError = true

                                return@Button
                            }

                            if (details.aboutProfessional.isBlank()) {

                                message = "Please enter About Professional."
                                isError = true

                                return@Button
                            }

                            if (details.startingPrice.isBlank()) {

                                message = "Please enter your starting price."
                                isError = true

                                return@Button
                            }

                            if (details.servicesOffered.isEmpty()) {

                                message = "Please add at least one individual service."
                                isError = true

                                return@Button
                            }

                            isSaving = true
                            message = ""
                            isError = false

                            val professionalRef = firestore
                                .collection("professionals")
                                .document(uid)

                            val serviceRef = professionalRef
                                .collection("services")
                                .document(selectedCategory)

                            val batch = firestore.batch()

                            // SAVE CATEGORY DETAILS

                            batch.set(

                                serviceRef,

                                mapOf(

                                    "category" to selectedCategory,

                                    "serviceTitle" to details.serviceTitle.trim(),

                                    "aboutProfessional" to
                                            details.aboutProfessional.trim(),

                                    "startingPrice" to
                                            details.startingPrice.trim(),

                                    "servicesOffered" to
                                            details.servicesOffered
                                ),

                                SetOptions.merge()
                            )

                            // UPDATE PROFESSIONAL CATEGORY LIST

                            batch.set(

                                professionalRef,

                                mapOf(

                                    "serviceCategories" to
                                            (
                                                    savedServices.keys +
                                                            selectedCategory
                                                    ).distinct()
                                ),

                                SetOptions.merge()
                            )

                            batch.commit()

                                .addOnSuccessListener {

                                    val updatedServices =
                                        savedServices.toMutableMap()

                                    updatedServices[selectedCategory] = details

                                    savedServices = updatedServices

                                    isSaving = false

                                    message = ""

                                    currentPage = ServicesPage.LIST
                                }

                                .addOnFailureListener { exception ->

                                    isSaving = false

                                    message = exception.message
                                        ?: "Could not save your service."

                                    isError = true
                                }
                        },

                        enabled = !isSaving,

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),

                        shape = RoundedCornerShape(12.dp),

                        colors = ButtonDefaults.buttonColors(
                            containerColor = ServicesPurple
                        )

                    ) {

                        if (isSaving) {

                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )

                        } else {

                            Text(
                                if (savedServices.containsKey(selectedCategory)) {
                                    "Save Changes"
                                } else {
                                    "Save My Services"
                                },

                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(15.dp)
            )
        }
    }
}