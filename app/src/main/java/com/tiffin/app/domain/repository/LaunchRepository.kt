package com.tiffin.app.domain.repository

interface LaunchRepository {
    suspend fun recordLaunch(): Int
}
