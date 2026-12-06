package com.ute.componentes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ute.componentes.ui.theme.ComponentesTheme
import java.text.NumberFormat
import java.util.Locale

private data class Mobile(
    val id: Int,
    val brand: String,
    val model: String,
    val category: String,
    val price: Double,
    val storage: String,
    val color: String,
    val stock: Int,
    val featured: Boolean = false
)

private data class CartItem(val mobile: Mobile, val quantity: Int)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ComponentesTheme(dynamicColor = false) {
                MobileStoreApp()
            }
        }
    }
}

@Composable
private fun MobileStoreApp() {
    val mobiles = remember {
        listOf(
            Mobile(1, "Samsung", "Galaxy S25", "Android", 899.0, "256 GB", "Negro", 8, true),
            Mobile(2, "Apple", "iPhone 16", "iOS", 999.0, "256 GB", "Azul", 5, true),
            Mobile(3, "Xiaomi", "Xiaomi 14T", "Android", 649.0, "256 GB", "Verde", 12),
            Mobile(4, "Google", "Pixel 9", "Android", 799.0, "128 GB", "Crema", 7, true),
            Mobile(5, "Samsung", "Galaxy Z Flip6", "Android", 1099.0, "512 GB", "Lavanda", 4),
            Mobile(6, "Apple", "iPhone 16e", "iOS", 699.0, "128 GB", "Blanco", 9),
            Mobile(7, "Motorola", "Edge 50 Pro", "Android", 599.0, "256 GB", "Negro", 10),
            Mobile(8, "Nothing", "Phone (2)", "Android", 549.0, "256 GB", "Gris", 6)
        )
    }
    var search by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Todos") }
    var selectedTab by remember { mutableStateOf(0) }
    var selectedMobile by remember { mutableStateOf<Mobile?>(null) }
    var showCheckout by remember { mutableStateOf(false) }
    var checkoutComplete by remember { mutableStateOf(false) }
    var showProfileEditor by remember { mutableStateOf(false) }
    var customerName by remember { mutableStateOf("Cliente Mobile Market") }
    var customerEmail by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var customerType by remember { mutableStateOf("Estándar") }
    val favorites = remember { mutableStateListOf<Int>() }
    val cart = remember { mutableStateMapOf<Int, CartItem>() }

    val filtered = mobiles.filter { mobile ->
        val matchesCategory = category == "Todos" || mobile.category == category
        val matchesSearch = "${mobile.brand} ${mobile.model}".contains(search, ignoreCase = true)
        matchesCategory && matchesSearch
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mobile Market", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            )
        },
        bottomBar = {
            NavigationBar {
                    NavigationBarItem(selected = selectedTab == 0, onClick = { selectedTab = 0 }, label = { Text("Tienda") }, icon = { Text("⌂") })
                    NavigationBarItem(selected = selectedTab == 1, onClick = { selectedTab = 1 }, label = { Text("Favoritos") }, icon = { Text("♥") })
                    NavigationBarItem(selected = selectedTab == 2, onClick = { selectedTab = 2 }, label = { Text("Carrito") }, icon = { Text("◫") })
                NavigationBarItem(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                    label = { Text("Ofertas") },
                    icon = { Text("★") }
                )
                    NavigationBarItem(selected = selectedTab == 4, onClick = { selectedTab = 4 }, label = { Text("Cuenta") }, icon = { Text("●") })
            }
        }
    ) { padding ->
        if (selectedTab == 0) {
                CatalogScreen(filtered, search, category, cart, favorites, padding, { value -> search = value }, { value -> category = value }, { selectedMobile = it }, { id ->
                    if (id in favorites) favorites.remove(id) else favorites.add(id)
                })
            } else if (selectedTab == 1) {
                CatalogScreen(mobiles.filter { it.id in favorites }, search, "Todos", cart, favorites, padding, { value -> search = value }, {}, { selectedMobile = it }, { id -> favorites.remove(id) }, "Aún no tienes equipos favoritos.")
            } else if (selectedTab == 2) {
            CartScreen(cart, padding) { showCheckout = true }
            } else if (selectedTab == 3) {
            CatalogScreen(
                mobiles.filter { it.featured }, search, "Todos", cart, favorites, padding,
                { value -> search = value }, {},
                    { selectedMobile = it }, { id ->
                        if (id in favorites) favorites.remove(id) else favorites.add(id)
                    }
            )
            } else {
                ProfileScreen(customerName, customerEmail, customerPhone, customerType, favorites.size, cart.size, padding) {
                    showProfileEditor = true
                }
        }
    }

    selectedMobile?.let { mobile ->
        AlertDialog(
            onDismissRequest = { selectedMobile = null },
            title = { Text("${mobile.brand} ${mobile.model}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Sistema: ${mobile.category}")
                    Text("Almacenamiento: ${mobile.storage}")
                    Text("Color: ${mobile.color}")
                    Text("Disponibles: ${mobile.stock}")
                    Spacer(Modifier.height(4.dp))
                    Text(formatPrice(mobile.price), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val current = cart[mobile.id]
                    if (current == null) {
                        cart[mobile.id] = CartItem(mobile, 1)
                    } else if (current.quantity < mobile.stock) {
                        cart[mobile.id] = current.copy(quantity = current.quantity + 1)
                    }
                    selectedMobile = null
                }) { Text("Agregar") }
            },
            dismissButton = { TextButton(onClick = { selectedMobile = null }) { Text("Cerrar") } }
        )
    }

    if (showCheckout) {
        AlertDialog(
            onDismissRequest = { showCheckout = false },
            title = { Text(if (checkoutComplete) "Compra realizada" else "Confirmar compra") },
            text = {
                if (checkoutComplete) Text("¡Gracias por tu compra! Tu pedido fue registrado.")
                else {
                    val subtotal = cart.values.sumOf { it.mobile.price * it.quantity }
                    val discountRate = when (customerType) {
                        "Plus" -> 0.05
                        "Premium" -> 0.15
                        else -> 0.0
                    } + if (subtotal > 200) 0.05 else 0.0
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Subtotal: ${formatPrice(subtotal)}")
                        if (discountRate > 0) Text("Descuento (${(discountRate * 100).toInt()}%): -${formatPrice(subtotal * discountRate)}")
                        Text("Total: ${formatPrice(subtotal * (1 - discountRate))}", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text("¿Deseas confirmar la compra?")
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (checkoutComplete) {
                        showCheckout = false
                        checkoutComplete = false
                        cart.clear()
                        selectedTab = 0
                    } else {
                        checkoutComplete = true
                    }
                }) { Text(if (checkoutComplete) "Aceptar" else "Confirmar") }
            },
            dismissButton = {
                if (!checkoutComplete) TextButton(onClick = { showCheckout = false }) { Text("Cancelar") }
            }
        )
    }

    if (showProfileEditor) {
        ProfileEditorDialog(
            name = customerName,
            email = customerEmail,
            phone = customerPhone,
            customerType = customerType,
            onDismiss = { showProfileEditor = false },
            onSave = { name, email, phone, type ->
                customerName = name
                customerEmail = email
                customerPhone = phone
                customerType = type
                showProfileEditor = false
            }
        )
    }
}

@Composable
private fun CatalogScreen(
    mobiles: List<Mobile>,
    search: String,
    category: String,
    cart: MutableMap<Int, CartItem>,
    favorites: List<Int>,
    padding: PaddingValues,
    onSearchChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onMobileSelected: (Mobile) -> Unit,
    onFavoriteToggle: (Int) -> Unit,
    emptyMessage: String = "No encontramos equipos con esos filtros."
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = search,
                onValueChange = onSearchChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Buscar teléfono") },
                singleLine = true
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("Todos", "Android", "iOS")) { option ->
                    FilterChip(
                        selected = category == option,
                        onClick = { onCategoryChange(option) },
                        label = { Text(option) }
                    )
                }
            }
        }
        item {
            Text("${mobiles.size} equipos disponibles", style = MaterialTheme.typography.labelLarge)
        }
        if (mobiles.isEmpty()) {
            item { Text(emptyMessage, modifier = Modifier.padding(top = 24.dp)) }
        }
        items(mobiles, key = { it.id }) { mobile ->
            MobileCard(mobile, cart.containsKey(mobile.id), mobile.id in favorites, {
                onMobileSelected(mobile)
            }, { onFavoriteToggle(mobile.id) })
        }
    }
}

@Composable
private fun MobileCard(mobile: Mobile, inCart: Boolean, favorite: Boolean, onClick: () -> Unit, onFavoriteToggle: () -> Unit) {
    ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                modifier = Modifier.size(72.dp),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("${mobile.brand.first()}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("${mobile.brand} ${mobile.model}", style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${mobile.storage} · ${mobile.color}", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(6.dp))
                Text(formatPrice(mobile.price), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            Column(horizontalAlignment = Alignment.End) {
                if (mobile.featured) AssistChip(onClick = {}, label = { Text("Oferta") })
                Spacer(Modifier.height(8.dp))
                Text(if (inCart) "En carrito" else "Ver", style = MaterialTheme.typography.labelMedium)
                TextButton(onClick = onFavoriteToggle, contentPadding = PaddingValues(horizontal = 4.dp)) {
                    Text(if (favorite) "♥ Guardado" else "♡ Favorito")
                }
            }
        }
    }
}

@Composable
private fun CartScreen(cart: MutableMap<Int, CartItem>, padding: PaddingValues, onCheckout: () -> Unit) {
    if (cart.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("◫", style = MaterialTheme.typography.displayMedium)
            Spacer(Modifier.height(8.dp))
            Text("Tu carrito está vacío")
        }
        return
    }

    val total = cart.values.sumOf { it.mobile.price * it.quantity }
    Column(modifier = Modifier.fillMaxSize().padding(padding)) {
        LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(cart.values.toList(), key = { it.mobile.id }) { item ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${item.mobile.brand} ${item.mobile.model}", fontWeight = FontWeight.Bold)
                            Text(formatPrice(item.mobile.price), style = MaterialTheme.typography.bodyMedium)
                        }
                        OutlinedButton(onClick = {
                            if (item.quantity > 1) {
                                cart[item.mobile.id] = item.copy(quantity = item.quantity - 1)
                            } else {
                                cart.remove(item.mobile.id)
                            }
                        }, modifier = Modifier.size(40.dp), contentPadding = PaddingValues(0.dp)) { Text("−") }
                        Text("${item.quantity}", modifier = Modifier.padding(horizontal = 10.dp))
                        OutlinedButton(onClick = {
                            if (item.quantity < item.mobile.stock) {
                                cart[item.mobile.id] = item.copy(quantity = item.quantity + 1)
                            }
                        }, modifier = Modifier.size(40.dp), contentPadding = PaddingValues(0.dp)) { Text("+") }
                    }
                }
            }
        }
        Surface(tonalElevation = 3.dp) {
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Total", style = MaterialTheme.typography.labelLarge)
                    Text(formatPrice(total), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                Button(onClick = onCheckout) { Text("Comprar") }
            }
        }
    }
}

private fun formatPrice(value: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.US)
    return formatter.format(value)
}

@Composable
private fun ProfileScreen(
    name: String,
    email: String,
    phone: String,
    customerType: String,
    favoriteCount: Int,
    cartCount: Int,
    padding: PaddingValues,
    onEdit: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Mi cuenta", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(name, style = MaterialTheme.typography.titleLarge)
        Text(if (email.isBlank()) "Añade tu correo electrónico" else email)
        Text(if (phone.isBlank()) "Añade tu teléfono" else phone)
        Text("Cliente $customerType")
        HorizontalDivider()
        Text("$favoriteCount equipos guardados")
        Text("$cartCount modelos distintos en el carrito")
        Button(onClick = onEdit, modifier = Modifier.fillMaxWidth()) { Text("Editar perfil") }
        Text("Beneficios", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text("Plus: 5% de descuento · Premium: 15% · Compras mayores a $200: 5% adicional")
    }
}

@Composable
private fun ProfileEditorDialog(
    name: String,
    email: String,
    phone: String,
    customerType: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var editedName by remember(name) { mutableStateOf(name) }
    var editedEmail by remember(email) { mutableStateOf(email) }
    var editedPhone by remember(phone) { mutableStateOf(phone) }
    var editedType by remember(customerType) { mutableStateOf(customerType) }
    val valid = editedName.trim().length >= 2 &&
        (editedEmail.isBlank() || (editedEmail.contains("@") && editedEmail.contains("."))) &&
        (editedPhone.isBlank() || editedPhone.count { it.isDigit() } >= 7)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Datos del cliente") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(editedName, { editedName = it }, label = { Text("Nombre") }, singleLine = true)
                OutlinedTextField(editedEmail, { editedEmail = it }, label = { Text("Correo") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), singleLine = true)
                OutlinedTextField(editedPhone, { editedPhone = it }, label = { Text("Teléfono") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true)
                Text("Nivel de cliente")
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("Estándar", "Plus", "Premium").forEach { type ->
                        FilterChip(selected = editedType == type, onClick = { editedType = type }, label = { Text(type) })
                    }
                }
            }
        },
        confirmButton = {
            Button(enabled = valid, onClick = { onSave(editedName.trim(), editedEmail.trim(), editedPhone.trim(), editedType) }) {
                Text("Guardar")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
