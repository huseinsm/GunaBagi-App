package com.example.gunabagi_app.ui.navigation

import androidx.compose.runtime.*
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.gunabagi_app.data.Article
import com.example.gunabagi_app.ui.articles.ArticleDetailScreen
import com.example.gunabagi_app.ui.articles.ArticleListScreen
import com.example.gunabagi_app.ui.articles.ArticleListState
import com.example.gunabagi_app.ui.articles.ArticleViewModel
import com.example.gunabagi_app.ui.auth.AuthScreen
import com.example.gunabagi_app.ui.auth.AuthViewModel
import com.example.gunabagi_app.ui.catalog.BrowseCatalogScreen
import com.example.gunabagi_app.ui.catalog.BrowseCatalogViewModel
import com.example.gunabagi_app.ui.catalog.CatalogScreen
import com.example.gunabagi_app.ui.catalog.CatalogViewModel
import com.example.gunabagi_app.ui.dashboard.DonaturDashboardScreen
import com.example.gunabagi_app.ui.dashboard.PantiDashboardScreen
import com.example.gunabagi_app.ui.directory.DirectoryScreen
import com.example.gunabagi_app.ui.directory.DirectoryViewModel
import com.example.gunabagi_app.ui.request.RequestScreen
import com.example.gunabagi_app.ui.request.RequestViewModel
import com.example.gunabagi_app.ui.requests.IncomingRequestScreen
import com.example.gunabagi_app.ui.requests.IncomingRequestViewModel
import com.example.gunabagi_app.ui.testimonial.TestimonialScreen
import com.example.gunabagi_app.ui.testimonial.TestimonialViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun GunaBagiNavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel
) {
    val catalogViewModel: CatalogViewModel = viewModel()
    val browseCatalogViewModel: BrowseCatalogViewModel = viewModel()
    val requestViewModel: RequestViewModel = viewModel()
    val directoryViewModel: DirectoryViewModel = viewModel()
    val testimonialViewModel: TestimonialViewModel = viewModel()
    val articleViewModel: ArticleViewModel = viewModel()
    val incomingRequestViewModel: IncomingRequestViewModel = viewModel()

    NavHost(navController = navController, startDestination = Routes.AUTH) {

        // Auth
        composable(Routes.AUTH) {
            AuthScreen(
                viewModel = authViewModel,
                onAuthSuccess = { role ->
                    val dest = if (role == "donatur") Routes.DONATUR_DASHBOARD else Routes.PANTI_DASHBOARD
                    navController.navigate(dest) { popUpTo(Routes.AUTH) { inclusive = true } }
                }
            )
        }

        // Dashboard Donatur
        composable(Routes.DONATUR_DASHBOARD) {
            DonaturDashboardScreen(
                onNavigateToCatalog = { navController.navigate(Routes.CATALOG) },
                onNavigateToDirectory = { navController.navigate(Routes.DIRECTORY) },
                onNavigateToArticles = { navController.navigate(Routes.ARTICLES) },
                onNavigateToTestimonials = { navController.navigate(Routes.TESTIMONIALS) },
                onNavigateToIncomingRequests = { navController.navigate(Routes.INCOMING_REQUESTS) },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Routes.AUTH) { popUpTo(0) { inclusive = true } }
                }
            )
        }

        // Dashboard Panti
        composable(Routes.PANTI_DASHBOARD) {
            PantiDashboardScreen(
                onNavigateToRequests = { navController.navigate(Routes.REQUESTS) },
                onNavigateToArticles = { navController.navigate(Routes.ARTICLES) },
                onNavigateToTestimonials = { navController.navigate(Routes.TESTIMONIALS) },
                onNavigateToBrowseCatalog = { navController.navigate(Routes.BROWSE_CATALOG) },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Routes.AUTH) { popUpTo(0) { inclusive = true } }
                }
            )
        }

        // Catalog (Donatur — CRUD barang sendiri)
        composable(Routes.CATALOG) {
            CatalogScreen(
                viewModel = catalogViewModel,
                userId = authViewModel.currentUserId ?: "",
                onBack = { navController.popBackStack() }
            )
        }

        // Jelajahi Barang (Panti — lihat semua + minta)
        composable(Routes.BROWSE_CATALOG) {
            BrowseCatalogScreen(
                viewModel = browseCatalogViewModel,
                pantiId = authViewModel.currentUserId ?: "",
                pantiName = authViewModel.currentUserName ?: "Panti",
                onBack = { navController.popBackStack() }
            )
        }

        // Kebutuhan Panti (Panti — CRUD kebutuhan sendiri)
        composable(Routes.REQUESTS) {
            RequestScreen(
                viewModel = requestViewModel,
                pantiId = authViewModel.currentUserId ?: "",
                onBack = { navController.popBackStack() }
            )
        }

        // Direktori Panti (Donatur — lihat + kebutuhan panti)
        composable(Routes.DIRECTORY) {
            DirectoryScreen(
                viewModel = directoryViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        // Testimoni
        composable(Routes.TESTIMONIALS) {
            TestimonialScreen(
                viewModel = testimonialViewModel,
                userId = authViewModel.currentUserId ?: "",
                onBack = { navController.popBackStack() }
            )
        }

        // Artikel (Pusat Informasi)
        composable(Routes.ARTICLES) {
            ArticleListScreen(
                viewModel = articleViewModel,
                userId = authViewModel.currentUserId ?: "",
                authorName = authViewModel.currentUserName ?: "",
                canAdd = true,
                onBack = { navController.popBackStack() },
                onArticleClick = { article -> navController.navigate("articles/${article.id}") }
            )
        }

        // Detail Artikel
        composable(
            route = Routes.ARTICLE_DETAIL,
            arguments = listOf(navArgument("articleId") { type = NavType.IntType })
        ) { entry ->
            val articleId = entry.arguments?.getInt("articleId")
            val articleState by articleViewModel.state.collectAsState()
            val article = when (val s = articleState) {
                is ArticleListState.Success -> s.articles.find { it.id == articleId }
                else -> null
            }
            if (article != null) {
                ArticleDetailScreen(article = article, onBack = { navController.popBackStack() })
            } else {
                androidx.compose.material3.Text("Artikel tidak ditemukan")
            }
        }

        // Permintaan Masuk (Donatur — lihat + terima/tolak)
        composable(Routes.INCOMING_REQUESTS) {
            IncomingRequestScreen(
                viewModel = incomingRequestViewModel,
                donaturId = authViewModel.currentUserId ?: "",
                onBack = { navController.popBackStack() }
            )
        }
    }
}
