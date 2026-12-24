package id.my.sageri.dzikrtally.ui

import android.content.res.Configuration
import android.view.ContextThemeWrapper
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import id.my.sageri.dzikrtally.domain.Language
import java.util.Locale

/** Latin dan arti disembunyikan di bahasa Arab. */
internal val LocalShowsReading = staticCompositionLocalOf { true }

/** Memakai bahasa pilihan pengguna, bukan bahasa jam, tanpa memuat ulang aplikasi. */
@Composable
internal fun Localized(language: Language, content: @Composable () -> Unit) {
    val base = LocalContext.current
    val system = LocalConfiguration.current
    val config = remember(system, language) {
        Configuration(system).apply { setLocale(Locale.forLanguageTag(language.tag)) }
    }
    val context = remember(base, config) {
        ContextThemeWrapper(base, base.theme).apply { applyOverrideConfiguration(config) }
    }
    val rtl = config.layoutDirection == View.LAYOUT_DIRECTION_RTL
    CompositionLocalProvider(
        LocalContext provides context,
        LocalConfiguration provides config,
        LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
        LocalShowsReading provides language.showsReading,
        content = content,
    )
}
