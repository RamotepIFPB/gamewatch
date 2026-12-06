
package com.example.gamewatch.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.gamewatch.data.model.CatalogGame
import com.example.gamewatch.viewmodel.WishlistViewModel
import com.google.firebase.auth.FirebaseAuth
import org.koin.androidx.compose.koinViewModel

@Composable
fun MainScreen(
    onLogout: () -> Unit
) {
    val navController = rememberNavController()

    // Verificar se o usuário é administrador
    val usuarioAdmin = FirebaseAuth.getInstance()
        .currentUser?.email == "admin@gmail.com"

    var jogoSelecionado by remember {
        mutableStateOf<CatalogGame?>(null)
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val rotaAtual = backStackEntry?.destination?.route

    var menuPerfilAberto by remember {
        mutableStateOf(false)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,

        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "GAMEWATCH",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Box {
                        TextButton(
                            onClick = {
                                menuPerfilAberto = true
                            }
                        ) {
                            Text(
                                text = "Perfil ▾",
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        DropdownMenu(
                            expanded = menuPerfilAberto,
                            onDismissRequest = {
                                menuPerfilAberto = false
                            }
                        ) {

                            // Opção exclusiva do administrador
                            if (usuarioAdmin) {
                                DropdownMenuItem(
                                    text = {
                                        Text("Gerenciar catálogo")
                                    },
                                    onClick = {
                                        menuPerfilAberto = false

                                        navController.navigate("adminCatalog") {
                                            launchSingleTop = true
                                        }
                                    }
                                )
                            }

                            DropdownMenuItem(
                                text = {
                                    Text("Sair da conta")
                                },
                                onClick = {
                                    menuPerfilAberto = false
                                    onLogout()
                                }
                            )
                        }
                    }
                }
            }
        },

        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                NavigationBarItem(
                    selected = rotaAtual == "home",
                    onClick = {
                        navController.navigate("home") {
                            popUpTo("home") {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
                    },
                    icon = {
                        Text("⌂")
                    },
                    label = {
                        Text("Início")
                    }
                )

                NavigationBarItem(
                    selected = rotaAtual == "catalog",
                    onClick = {
                        navController.navigate("catalog") {
                            launchSingleTop = true
                        }
                    },
                    icon = {
                        Text("⌕")
                    },
                    label = {
                        Text("Explorar")
                    }
                )

                NavigationBarItem(
                    selected = rotaAtual == "wishlist",
                    onClick = {
                        navController.navigate("wishlist") {
                            launchSingleTop = true
                        }
                    },
                    icon = {
                        Text("♡")
                    },
                    label = {
                        Text("Desejos")
                    }
                )
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {

            composable("home") {
                HomeScreen(
                    onVerCatalogo = {
                        navController.navigate("catalog") {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable("catalog") {
                CatalogScreen(
                    onJogoSelecionado = { jogo ->
                        jogoSelecionado = jogo
                        navController.navigate("details")
                    }
                )
            }

            composable("details") {

                val wishlistViewModel: WishlistViewModel = koinViewModel()

                jogoSelecionado?.let { jogo ->

                    GameDetailsScreen(
                        jogo = jogo,

                        onVoltar = {
                            navController.popBackStack()
                        },

                        onAdicionarLista = { preco ->
                            wishlistViewModel.adicionarJogo(
                                jogo = jogo,
                                precoDesejado = preco
                            )

                            navController.navigate("wishlist") {
                                launchSingleTop = true
                            }
                        }
                    )
                }
            }

            composable("wishlist") {
                WishlistScreen()
            }

            // Área administrativa
            composable("adminCatalog") {
                if (usuarioAdmin) {
                    CatalogGameTestScreen()
                } else {
                    navController.navigate("home") {
                        popUpTo("home") {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                }
            }
        }
    }
}

