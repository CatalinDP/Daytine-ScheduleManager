package io.github.catalindp.daytine.model

import androidx.annotation.StringRes

interface HasLabel {
    @get:StringRes
    val labelRes: Int
}