package com.example.ui.assets

import androidx.annotation.DrawableRes
import com.example.R
import com.example.core.model.ForensicVisualType

object SceneAssetRegistry {
    @DrawableRes
    fun resolveSceneDrawable(assetId: String): Int {
        return when (assetId) {
            "scene_apartment_main" -> R.drawable.scene_apartment_main_v2_1797293354753
            "scene_study_balcony" -> R.drawable.img_scene_study_balcony
            else -> R.drawable.scene_apartment_main_v2_1797293354753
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

    @DrawableRes
    fun resolveEvidenceDrawable(visualType: ForensicVisualType): Int? {
        return when (visualType) {
            ForensicVisualType.CRYSTAL_GLASS -> R.drawable.img_ev_crystal_glass_1797292544825
            ForensicVisualType.VINYL_RECORD -> R.drawable.img_ev_vinyl_record_1797292544451
            ForensicVisualType.BOOT_FOOTPRINT -> R.drawable.img_ev_boot_footprint_1797292545498
            ForensicVisualType.UV_PHOTOGRAPH -> R.drawable.img_ev_uv_photograph_1797292546294
            ForensicVisualType.TURKISH_CIGARETTE -> R.drawable.img_ev_turkish_cigarette_1797292546001
            else -> null
        }
    }
}
