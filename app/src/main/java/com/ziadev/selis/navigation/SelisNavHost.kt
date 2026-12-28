package com.ziadev.selis.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ziadev.selis.AppContainer
import com.ziadev.selis.feature.export.ExportScreen
import com.ziadev.selis.feature.library.document.DocumentScreen
import com.ziadev.selis.feature.library.home.HomeScreen
import com.ziadev.selis.feature.library.search.SearchScreen
import com.ziadev.selis.feature.library.trash.TrashScreen
import com.ziadev.selis.feature.scan.camera.CameraScreen
import com.ziadev.selis.feature.scan.crop.CropScreen
import com.ziadev.selis.feature.scan.edit.AnnotateScreen
import com.ziadev.selis.feature.scan.edit.EraseScreen
import com.ziadev.selis.feature.scan.edit.FilterEditScreen
import com.ziadev.selis.feature.scan.session.SessionReviewScreen
import com.ziadev.selis.feature.settings.AboutScreen
import com.ziadev.selis.feature.settings.AppearanceSettingsScreen
import com.ziadev.selis.feature.settings.OcrSettingsScreen
import com.ziadev.selis.feature.settings.QualitySettingsScreen
import com.ziadev.selis.feature.settings.SettingsRootScreen
import com.ziadev.selis.feature.settings.StorageSettingsScreen

@Composable
fun SelisNavHost(container: AppContainer) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                container = container,
                onOpenCamera = { sessionDocId ->
                    if (sessionDocId != null) navController.navigate("scan?docId=$sessionDocId")
                    else navController.navigate("scan")
                },
                onOpenDocument = { docId -> navController.navigate("document/$docId") },
                onOpenSearch = { navController.navigate("search") },
                onOpenTrash = { navController.navigate("trash") },
                onOpenSettings = { navController.navigate("settings") },
                onOpenExport = { docId -> navController.navigate("export/$docId") }
            )
        }

        composable(
            route = "scan?docId={docId}",
            arguments = listOf(navArgument("docId") { type = NavType.StringType; nullable = true; defaultValue = null })
        ) { entry ->
            val docId = entry.arguments?.getString("docId")
            CameraScreen(
                container = container,
                initialDocumentId = docId,
                onBack = { navController.popBackStack() },
                onReviewSession = { sessionId ->
                    navController.navigate("session/$sessionId") {
                        popUpTo("home")
                    }
                }
            )
        }

        composable("session/{docId}") { entry ->
            val docId = entry.arguments?.getString("docId") ?: return@composable
            SessionReviewScreen(
                container = container,
                documentId = docId,
                onBack = { navController.popBackStack() },
                onAddPage = { navController.navigate("scan?docId=$docId") },
                onCropPage = { pageId -> navController.navigate("crop/$docId/$pageId") },
                onSavedToDocument = { savedId ->
                    navController.navigate("document/$savedId") {
                        popUpTo("home")
                    }
                }
            )
        }

        composable("document/{docId}") { entry ->
            val docId = entry.arguments?.getString("docId") ?: return@composable
            DocumentScreen(
                container = container,
                documentId = docId,
                onBack = { navController.popBackStack() },
                onAddPage = { navController.navigate("scan?docId=$it") },
                onCropPage = { d, p -> navController.navigate("crop/$d/$p") },
                onFilterPage = { d, p -> navController.navigate("filter/$d/$p") },
                onErasePage = { d, p -> navController.navigate("erase/$d/$p") },
                onAnnotatePage = { d, p -> navController.navigate("annotate/$d/$p") },
                onExport = { navController.navigate("export/$it") }
            )
        }

        composable("crop/{docId}/{pageId}") { entry ->
            val docId = entry.arguments?.getString("docId") ?: return@composable
            val pageId = entry.arguments?.getString("pageId") ?: return@composable
            CropScreen(
                container = container,
                documentId = docId,
                pageId = pageId,
                onBack = { navController.popBackStack() },
                onDone = { navController.popBackStack() }
            )
        }

        composable("filter/{docId}/{pageId}") { entry ->
            val docId = entry.arguments?.getString("docId") ?: return@composable
            val pageId = entry.arguments?.getString("pageId") ?: return@composable
            FilterEditScreen(
                container = container,
                documentId = docId,
                pageId = pageId,
                onBack = { navController.popBackStack() },
                onDone = { navController.popBackStack() }
            )
        }

        composable("erase/{docId}/{pageId}") { entry ->
            val docId = entry.arguments?.getString("docId") ?: return@composable
            val pageId = entry.arguments?.getString("pageId") ?: return@composable
            EraseScreen(
                container = container,
                documentId = docId,
                pageId = pageId,
                onBack = { navController.popBackStack() },
                onDone = { navController.popBackStack() }
            )
        }

        composable("annotate/{docId}/{pageId}") { entry ->
            val docId = entry.arguments?.getString("docId") ?: return@composable
            val pageId = entry.arguments?.getString("pageId") ?: return@composable
            AnnotateScreen(
                container = container,
                documentId = docId,
                pageId = pageId,
                onBack = { navController.popBackStack() },
                onDone = { navController.popBackStack() }
            )
        }

        composable("export/{docId}") { entry ->
            val docId = entry.arguments?.getString("docId") ?: return@composable
            ExportScreen(
                container = container,
                documentId = docId,
                onBack = { navController.popBackStack() }
            )
        }

        composable("search") {
            SearchScreen(
                container = container,
                onBack = { navController.popBackStack() },
                onOpenDocument = { navController.navigate("document/$it") }
            )
        }

        composable("trash") {
            TrashScreen(
                container = container,
                onBack = { navController.popBackStack() }
            )
        }

        composable("settings") {
            SettingsRootScreen(
                container = container,
                onBack = { navController.popBackStack() },
                onOpenStorage = { navController.navigate("settings/storage") },
                onOpenQuality = { navController.navigate("settings/quality") },
                onOpenOcr = { navController.navigate("settings/ocr") },
                onOpenAppearance = { navController.navigate("settings/appearance") },
                onOpenAbout = { navController.navigate("settings/about") }
            )
        }
        composable("settings/storage") { StorageSettingsScreen(container) { navController.popBackStack() } }
        composable("settings/quality") { QualitySettingsScreen(container) { navController.popBackStack() } }
        composable("settings/ocr") { OcrSettingsScreen(container) { navController.popBackStack() } }
        composable("settings/appearance") { AppearanceSettingsScreen(container) { navController.popBackStack() } }
        composable("settings/about") { AboutScreen { navController.popBackStack() } }
    }
}
