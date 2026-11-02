package io.github.catalindp.dailytask.repository

import android.location.Location

interface LocationRepository {
    suspend fun currentLocation(): Location?
}