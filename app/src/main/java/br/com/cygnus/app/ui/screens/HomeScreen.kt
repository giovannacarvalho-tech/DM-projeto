package br.com.cygnus.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.cygnus.app.model.Bookstore
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.launch
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.maps.android.compose.MapProperties
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ExperimentalMaterial3Api
import android.content.Intent
import androidx.compose.material.icons.filled.Directions
import androidx.core.net.toUri
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.IconButton
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(bookstores: List<Bookstore>) {

    var selectedBookstore by remember {
        mutableStateOf<Bookstore?>(null)
    }

    var searchQuery by remember {
        mutableStateOf("")
    }

    var selectedNeighborhood by remember {
        mutableStateOf("Todos")
    }

    val neighborhoods = bookstores
        .map { it.neighborhood }
        .distinct()
        .sorted()

    val filteredBookstores = bookstores.filter { store ->

        val matchesSearch =
            store.name.contains(searchQuery, ignoreCase = true) ||
                    store.neighborhood.contains(searchQuery, ignoreCase = true)

        val matchesNeighborhood =
            selectedNeighborhood == "Todos" ||
                    store.neighborhood == selectedNeighborhood

        matchesSearch && matchesNeighborhood
    }

    var showSearchResults by remember {
        mutableStateOf(false)
    }

    val context = LocalContext.current

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {

        val observer = LifecycleEventObserver { _, event ->

            if (event == Lifecycle.Event.ON_RESUME) {

                hasLocationPermission =
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED ||
                            ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val recife = LatLng(-8.055, -34.9)

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(recife, 12f)
    }

    val coroutineScope = rememberCoroutineScope()

    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    fun buscarLocalizacao() {
        try {
            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                null
            ).addOnSuccessListener { location ->

                if (location != null) {
                    val posicaoUsuario = LatLng(
                        location.latitude,
                        location.longitude
                    )

                    coroutineScope.launch {
                        cameraPositionState.animate(
                            CameraUpdateFactory.newLatLngZoom(
                                posicaoUsuario,
                                16f
                            )
                        )
                    }

                } else {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(
                            "Não foi possível encontrar sua localização. Verifique se o GPS está ativado."
                        )
                    }
                }

            }.addOnFailureListener {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(
                        "Ocorreu um erro ao buscar sua localização."
                    )
                }
            }

        } catch (_: SecurityException) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar(
                    "Permissão de localização não autorizada."
                )
            }
        }
    }

    val locationPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            hasLocationPermission =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                        permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (hasLocationPermission) {
                buscarLocalizacao()
            } else {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(
                        "Permita o acesso à localização para usar esse recurso."
                    )
                }
            }
        }

    Box(modifier = Modifier.fillMaxSize()) {

        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(
                isMyLocationEnabled = hasLocationPermission
            )
        ) {

            filteredBookstores.forEach { store ->

                val position = LatLng(
                    store.latitude,
                    store.longitude
                )

                Marker(
                    state = rememberUpdatedMarkerState(position = position),
                    title = store.name,
                    snippet = store.address,
                    onClick = {
                        selectedBookstore = store
                        true
                    }
                )
            }
        }

        FloatingActionButton(
            onClick = {
                val fineLocation = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED

                val coarseLocation = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED

                if (fineLocation || coarseLocation) {
                    buscarLocalizacao()
                } else {
                    locationPermissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.MyLocation,
                contentDescription = "Minha localização"
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        Card(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                Text(
                    "CYGNUS",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    "Explore sebos perto de você",
                    style = MaterialTheme.typography.titleLarge
                )

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it
                        showSearchResults =
                            it.isNotBlank() || selectedNeighborhood != "Todos"
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("Buscar sebo ou bairro...")
                    },
                    singleLine = true,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Pesquisar"
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty() ||
                            selectedNeighborhood != "Todos"
                        ) {
                            IconButton(
                                onClick = {
                                    searchQuery = ""
                                    selectedNeighborhood = "Todos"
                                    showSearchResults = false
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Limpar pesquisa"
                                )
                            }
                        }
                    }
                )

                if (showSearchResults) {

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 250.dp),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 6.dp
                        )
                    ) {

                        if (filteredBookstores.isEmpty()) {

                            Text(
                                "Nenhum sebo encontrado.",
                                modifier = Modifier.padding(16.dp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                        } else {

                            Column(
                                modifier = Modifier.verticalScroll(
                                    rememberScrollState()
                                )
                            ) {

                                filteredBookstores.forEach { store ->

                                    TextButton(
                                        onClick = {
                                            selectedBookstore = store
                                            showSearchResults = false

                                            coroutineScope.launch {
                                                cameraPositionState.animate(
                                                    CameraUpdateFactory.newLatLngZoom(
                                                        LatLng(
                                                            store.latitude,
                                                            store.longitude
                                                        ),
                                                        16f
                                                    )
                                                )
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {

                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(8.dp),
                                            horizontalAlignment = Alignment.Start
                                        ) {

                                            Text(
                                                store.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )

                                            Text(
                                                store.neighborhood,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )

                                            Text(
                                                store.address,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    HorizontalDivider()
                                }
                            }
                        }
                    }
                }

                Text(
                    "Filtrar por bairro",
                    style = MaterialTheme.typography.labelLarge
                )

                Row(
                    modifier = Modifier.horizontalScroll(
                        rememberScrollState()
                    ),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    FilterChip(
                        selected = selectedNeighborhood == "Todos",
                        onClick = {
                            selectedNeighborhood = "Todos"
                            showSearchResults = searchQuery.isNotBlank()
                        },
                        label = {
                            Text("Todos")
                        }
                    )

                    neighborhoods.forEach { neighborhood ->

                        FilterChip(
                            selected = selectedNeighborhood == neighborhood,
                            onClick = {
                                selectedNeighborhood = neighborhood
                                showSearchResults = true
                            },
                            label = {
                                Text(neighborhood)
                            }
                        )
                    }
                }

                Text(
                    "${filteredBookstores.size} sebo(s) encontrado(s)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        
        selectedBookstore?.let { store ->

            ModalBottomSheet(
                onDismissRequest = {
                    selectedBookstore = null
                }
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        store.name,
                        style = MaterialTheme.typography.headlineSmall
                    )

                    Text(
                        store.neighborhood,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    HorizontalDivider()

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )

                        Text(store.address)
                    }

                    Text(
                        store.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Button(
                        onClick = {
                            val uri = (
                                    "https://www.google.com/maps/dir/?api=1" +
                                            "&destination=${store.latitude},${store.longitude}"
                                    ).toUri()

                            val intent = Intent(Intent.ACTION_VIEW, uri)

                            context.startActivity(intent)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Directions,
                            contentDescription = null
                        )

                        Spacer(Modifier.width(8.dp))

                        Text("Como chegar")
                    }
                }
            }
        }
    }
}

