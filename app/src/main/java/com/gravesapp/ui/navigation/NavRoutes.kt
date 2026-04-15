package com.gravesapp.ui.navigation

import kotlinx.serialization.Serializable

sealed interface NavRoutes {

    @Serializable
    data object CemeteryList : NavRoutes

    @Serializable
    data object NewCemetery : NavRoutes

    @Serializable
    data class EditCemetery(val cemeteryId: Long) : NavRoutes

    @Serializable
    data class GraveRecording(val cemeteryId: Long) : NavRoutes

    @Serializable
    data class GraveList(val cemeteryId: Long) : NavRoutes

    @Serializable
    data class GraveDetail(val graveId: Long) : NavRoutes

    @Serializable
    data object Export : NavRoutes

    @Serializable
    data class Camera(val cemeteryId: Long) : NavRoutes
}
