package comcl.duoc.appbogados.ui

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import comcl.duoc.appbogados.R
import comcl.duoc.appbogados.ui.theme.CafePalido
import comcl.duoc.appbogados.viewmodel.LectorPdfViewModel
import comcl.duoc.appbogados.viewmodel.SesionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarpetasScreen(
    sesionViewModel: SesionViewModel,
    lectorPdfViewModel: LectorPdfViewModel,
    modoOscuro: Boolean,
    onToggleTema: () -> Unit,
    onProfileClick: () -> Unit,
    onLogout: () -> Unit
) {
    val documentos by sesionViewModel.documentos.collectAsState()
    val usuarioActual by sesionViewModel.usuarioActual.collectAsState()
    val fotoBase64 by sesionViewModel.fotoPerfilBase64.collectAsState()
    val docSeleccionado by lectorPdfViewModel.documentoSeleccionado.collectAsState()
    val descargando by lectorPdfViewModel.descargando.collectAsState()
    val mensajeDescarga by lectorPdfViewModel.mensajeDescarga.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    var searchQuery by remember { mutableStateOf("") }
    var categoriaSeleccionada by remember { mutableStateOf("Todas") }

    val fotoPerfilBitmap = remember(fotoBase64) {
        fotoBase64?.let { str ->
            try {
                val decodedBytes = Base64.decode(str, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
            } catch (e: Exception) {
                null
            }
        }
    }

    LaunchedEffect(Unit) {
        sesionViewModel.cargarDocumentos()
    }

    LaunchedEffect(mensajeDescarga) {
        if (docSeleccionado == null && mensajeDescarga != null) {
            snackbarHostState.showSnackbar(mensajeDescarga!!)
            lectorPdfViewModel.limpiarMensajeDescarga()
        }
    }

    if (docSeleccionado != null) {
        LectorPdfScreen(
            lectorPdfViewModel = lectorPdfViewModel,
            onBack = { lectorPdfViewModel.limpiarSeleccion() }
        )
        return
    }

    val categoriasDisponibles = listOf("Todas", "Civil", "Contratos", "Notarial")
    val documentosFiltrados = documentos.filter { doc ->
        val coincideBusqueda = doc.titulo.contains(searchQuery, ignoreCase = true) ||
                (doc.contenido?.contains(searchQuery, ignoreCase = true) == true)
        val coincideCategoria = categoriaSeleccionada == "Todas" ||
                doc.categoria.equals(categoriaSeleccionada, ignoreCase = true)
        coincideBusqueda && coincideCategoria
    }

    val fondo = if (modoOscuro) MaterialTheme.colorScheme.background else CafePalido

    Scaffold(
        containerColor = fondo,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = fondo),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onProfileClick() }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                        ) {
                            if (fotoPerfilBitmap != null) {
                                Image(
                                    bitmap = fotoPerfilBitmap.asImageBitmap(),
                                    contentDescription = "Perfil de usuario",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Surface(
                                    modifier = Modifier.fillMaxSize(),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = usuarioActual?.nombre_usuario?.take(1)?.uppercase() ?: "A",
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = usuarioActual?.nombre_usuario ?: "Abogado",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Ver perfil",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    TextButton(onClick = onToggleTema) {
                        Text(text = if (modoOscuro) "☀ Claro" else "🌙 Oscuro")
                    }
                    TextButton(onClick = onLogout) {
                        Text(text = "Cerrar Sesión")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Buscar documento legal...") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categoriasDisponibles) { categoria ->
                    FilterChip(
                        selected = categoriaSeleccionada == categoria,
                        onClick = { categoriaSeleccionada = categoria },
                        label = { Text(categoria) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Carpetas de Documentos",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (documentos.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                val borde = if (modoOscuro) Color(0xFFE0E0E0) else Color.Black
                // Carpeta 1: 2 archivos, Carpeta 2: el resto (1), Carpeta 3: vacía
                val carpetas = listOf(
                    "Carpeta 1" to documentos.take(2),
                    "Carpeta 2" to documentos.drop(2),
                    "Carpeta 3" to emptyList()
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(carpetas) { (nombreCarpeta, docsCarpeta) ->
                        val visibles = docsCarpeta.filter { it in documentosFiltrados }
                        var expandida by rememberSaveable(nombreCarpeta) { mutableStateOf(false) }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(1.5.dp, borde)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { expandida = !expandida }
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_folder),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = nombreCarpeta,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = when (visibles.size) {
                                                0 -> "Sin archivos"
                                                1 -> "1 archivo"
                                                else -> "${visibles.size} archivos"
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = if (expandida) "▴" else "▾",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }

                                if (expandida) {
                                    HorizontalDivider(color = borde)
                                    if (visibles.isEmpty()) {
                                        Text(
                                            text = "Esta carpeta está vacía.",
                                            modifier = Modifier.padding(16.dp),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            visibles.forEach { doc ->
                                                Card(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable {
                                                            lectorPdfViewModel.seleccionarDocumento(doc)
                                                        },
                                                    colors = CardDefaults.cardColors(
                                                        containerColor = MaterialTheme.colorScheme.surface
                                                    ),
                                                    border = BorderStroke(1.dp, borde)
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(12.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(
                                                                text = doc.titulo,
                                                                style = MaterialTheme.typography.titleMedium
                                                            )
                                                            Spacer(modifier = Modifier.height(4.dp))
                                                            Text(
                                                                text = if (!doc.contenido.isNullOrBlank()) {
                                                                    doc.contenido.take(90)
                                                                } else {
                                                                    "Toca para abrir documento PDF"
                                                                },
                                                                style = MaterialTheme.typography.bodyMedium,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        }
                                                        if (!doc.pdf_base64.isNullOrBlank()) {
                                                            IconButton(
                                                                onClick = { lectorPdfViewModel.descargarDocumento(doc) },
                                                                enabled = !descargando
                                                            ) {
                                                                Icon(
                                                                    painter = painterResource(id = R.drawable.ic_download),
                                                                    contentDescription = "Descargar ${doc.titulo}",
                                                                    tint = MaterialTheme.colorScheme.primary
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}