package io.github.catalindp.dailytask.model

import androidx.annotation.StringRes

interface HasLabel {
    @get:StringRes
    val labelRes: Int
}