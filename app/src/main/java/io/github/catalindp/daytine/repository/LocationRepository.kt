package io.github.catalindp.daytine.repository

import android.location.Location

interface LocationRepository {
    suspend fun currentLocation(): Location?
}