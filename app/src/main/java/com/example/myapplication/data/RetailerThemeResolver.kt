package com.example.myapplication.data

import androidx.compose.ui.graphics.Color
import java.util.Locale

data class RetailerTheme(
    val headerColor: Color,
    val accentColor: Color,
    val retailerName: String
)

object RetailerThemeResolver {
    fun getTheme(store: String?): RetailerTheme {
        val name = store?.trim().orEmpty()
        val normalized = RetailerNames.key(name)

        return when {
            "coles" in normalized -> RetailerTheme(Color(0xFFD32F2F), Color(0xFFFFCDD2), "Coles")
            "woolworths" in normalized -> RetailerTheme(Color(0xFF2E7D32), Color(0xFFC8E6C9), "Woolworths")
            "aldi" in normalized -> RetailerTheme(Color(0xFF173D8D), Color(0xFFDCE8FF), "ALDI")
            normalized.startsWith("dan murphy") -> RetailerTheme(Color(0xFF005B45), Color(0xFFCBE7DF), "Dan Murphy’s")
            normalized == "iga" || normalized.startsWith("iga ") -> RetailerTheme(Color(0xFF70368C), Color(0xFFEADDF5), "IGA")
            "fresko" in normalized -> RetailerTheme(Color(0xFF97500E), Color(0xFFFDE5C7), "Fresko")
            "priceline" in normalized -> RetailerTheme(Color(0xFFAD286D), Color(0xFFF9DCEB), "Priceline")
            "chemist warehouse" in normalized -> RetailerTheme(Color(0xFF005CA9), Color(0xFFDCEBFA), "Chemist Warehouse")
            "bunnings" in normalized -> RetailerTheme(Color(0xFF176B39), Color(0xFFD8EEDC), "Bunnings")
            else -> {
                // Stable fallback: identical retailer names get identical colours across launches.
                val palette = listOf(
                    Color(0xFF5C4B8A) to Color(0xFFEAE2F7),
                    Color(0xFF8B532C) to Color(0xFFF5E5D8),
                    Color(0xFF176B78) to Color(0xFFD8EEF0),
                    Color(0xFF7A4262) to Color(0xFFF2E1EC),
                    Color(0xFF52682A) to Color(0xFFEAF0D9),
                    Color(0xFF805000) to Color(0xFFFFF0BD),
                    Color(0xFF315C70) to Color(0xFFD8E9EE),
                    Color(0xFF863B32) to Color(0xFFF9DED8),
                    Color(0xFF4C5291) to Color(0xFFE3E5FA),
                    Color(0xFF00675D) to Color(0xFFD0F0E8),
                    Color(0xFF824B78) to Color(0xFFF5DFF1),
                    Color(0xFF625226) to Color(0xFFF1E7C8),
                    Color(0xFF3C607D) to Color(0xFFDCECF8),
                    Color(0xFF773F13) to Color(0xFFFBE2C7),
                    Color(0xFF5D367D) to Color(0xFFEDE0F8),
                    Color(0xFF355B36) to Color(0xFFDFEEDB),
                    Color(0xFF8B3D55) to Color(0xFFFADDE5),
                    Color(0xFF465B65) to Color(0xFFE1EAEE),
                    Color(0xFF775B13) to Color(0xFFF9EDC0),
                    Color(0xFF245D91) to Color(0xFFD9E9FC),
                    Color(0xFF654C43) to Color(0xFFEEE2DC),
                    Color(0xFF356C59) to Color(0xFFD8EEE5),
                    Color(0xFF713E91) to Color(0xFFF0E0FA),
                    Color(0xFF854E17) to Color(0xFFF8E6D0)
                )
                val index = (normalized.hashCode().toLong() and 0x7FFFFFFFL).rem(palette.size).toInt()
                val (header, accent) = palette[index]
                RetailerTheme(header, accent, name.ifBlank { "Unknown" })
            }
        }
    }
}
