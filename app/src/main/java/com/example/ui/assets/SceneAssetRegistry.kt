package com.example.ui.assets

import androidx.annotation.DrawableRes
import com.example.R

object SceneAssetRegistry {
    @DrawableRes
    fun resolveSceneDrawable(assetId: String): Int {
        return when (assetId) {
            "scene_apartment_main" -> R.drawable.img_scene_apartment_main
            "scene_study_balcony" -> R.drawable.img_scene_study_balcony
            else -> R.drawable.img_scene_apartment_main
        }
    }

    @DrawableRes
    fun resolvePortraitDrawable(assetId: String): Int {
        return when (assetId) {
            "portrait_elena" -> R.drawable.img_portrait_elena
            "portrait_marcus" -> R.drawable.img_portrait_marcus
            else -> R.drawable.img_portrait_elena
        }
    }
}
