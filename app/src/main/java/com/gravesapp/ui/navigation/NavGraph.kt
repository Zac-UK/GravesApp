package com.gravesapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.gravesapp.ui.camera.CameraScreen
import com.gravesapp.ui.cemetery.CemeteryFormScreen
import com.gravesapp.ui.cemetery.CemeteryListScreen
import com.gravesapp.ui.export.ExportScreen
import com.gravesapp.ui.grave.GraveDetailScreen
import com.gravesapp.ui.grave.GraveListScreen
import com.gravesapp.ui.grave.GraveRecordingScreen

@Composable
fun NavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = NavRoutes.CemeteryList
    ) {
        composable<NavRoutes.CemeteryList> {
            CemeteryListScreen(
                onNavigateToNewCemetery = { navController.navigate(NavRoutes.NewCemetery) },
                onNavigateToCemetery = { id -> navController.navigate(NavRoutes.GraveRecording(id)) },
                onNavigateToEditCemetery = { id -> navController.navigate(NavRoutes.EditCemetery(id)) },
                onNavigateToExport = { navController.navigate(NavRoutes.Export) }
            )
        }

        composable<NavRoutes.NewCemetery> {
            CemeteryFormScreen(
                cemeteryId = null,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToRecording = { id ->
                    navController.navigate(NavRoutes.GraveRecording(id)) {
                        popUpTo(NavRoutes.CemeteryList)
                    }
                }
            )
        }

        composable<NavRoutes.EditCemetery> { backStackEntry ->
            val route = backStackEntry.toRoute<NavRoutes.EditCemetery>()
            CemeteryFormScreen(
                cemeteryId = route.cemeteryId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToRecording = { id ->
                    navController.navigate(NavRoutes.GraveRecording(id)) {
                        popUpTo(NavRoutes.CemeteryList)
                    }
                }
            )
        }

        composable<NavRoutes.GraveRecording> { backStackEntry ->
            val route = backStackEntry.toRoute<NavRoutes.GraveRecording>()
            GraveRecordingScreen(
                cemeteryId = route.cemeteryId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToGraveList = { id ->
                    navController.navigate(NavRoutes.GraveList(id))
                },
                onNavigateToCamera = { id ->
                    navController.navigate(NavRoutes.Camera(id))
                }
            )
        }

        composable<NavRoutes.GraveList> { backStackEntry ->
            val route = backStackEntry.toRoute<NavRoutes.GraveList>()
            GraveListScreen(
                cemeteryId = route.cemeteryId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToGraveDetail = { graveId ->
                    navController.navigate(NavRoutes.GraveDetail(graveId))
                }
            )
        }

        composable<NavRoutes.GraveDetail> { backStackEntry ->
            val route = backStackEntry.toRoute<NavRoutes.GraveDetail>()
            GraveDetailScreen(
                graveId = route.graveId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable<NavRoutes.Export> {
            ExportScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable<NavRoutes.Camera> { backStackEntry ->
            val route = backStackEntry.toRoute<NavRoutes.Camera>()
            CameraScreen(
                cemeteryId = route.cemeteryId,
                onPhotoCaptured = { uri ->
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("photo_uri", uri.toString())
                    navController.popBackStack()
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
