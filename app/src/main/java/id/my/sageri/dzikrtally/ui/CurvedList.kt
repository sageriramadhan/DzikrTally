package id.my.sageri.dzikrtally.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnItemScope
import androidx.wear.compose.material3.lazy.ResponsiveTransformationSpec
import androidx.wear.compose.material3.lazy.TransformationSpec
import androidx.wear.compose.material3.lazy.TransformationVariableSpec
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight

/** Pilihan Geri: tinggi 100 px dan jarak 15 px di layar 432 px. Lebarnya mengikuti One UI Watch. */
internal val RowMinHeight = 47.dp
internal val RowGap = 7.dp
private const val SIDE_FRACTION = 0.03f

/** Ruang bawah supaya tombol terakhir bisa naik sampai berukuran penuh. */
private const val BOTTOM_FRACTION = 0.24f

@Composable
internal fun listPadding(padding: PaddingValues): PaddingValues {
    val screen = LocalConfiguration.current
    return PaddingValues(
        start = screen.screenWidthDp.dp * SIDE_FRACTION,
        top = padding.calculateTopPadding(),
        end = screen.screenWidthDp.dp * SIDE_FRACTION,
        bottom = maxOf(padding.calculateBottomPadding(), screen.screenHeightDp.dp * BOTTOM_FRACTION),
    )
}

/**
 * Baris mulai mengecil begitu ujungnya akan menyentuh lengkung layar, lalu mengikuti lengkung itu
 * sampai tepi. Angkanya dihitung untuk baris selebar 94% dan setinggi 23% layar bundar. Semuanya
 * perbandingan terhadap layar, jadi berlaku untuk semua ukuran jam.
 */
private val CurveSpec = ResponsiveTransformationSpec.smallScreen(
    minTransitionAreaHeightFraction = 0.49f,
    maxTransitionAreaHeightFraction = 0.6f,
    scale = TransformationVariableSpec(0.35f),
)

/** Baris teratas sempit, jadi tetap berukuran penuh dan mudah diketuk sampai daftar digulir. */
private val TopRowSpec = ResponsiveTransformationSpec.smallScreen(
    minTransitionAreaHeightFraction = 0.2f,
    maxTransitionAreaHeightFraction = 0.2f,
    scale = TransformationVariableSpec(0.4f),
)

/** Efek mengecil untuk semua daftar. Tidak berlaku jika animasi dikurangi di pengaturan jam. */
@Composable
internal fun rememberCurveSpec(): TransformationSpec = rememberTransformationSpec(CurveSpec)

@Composable
internal fun rememberTopRowSpec(): TransformationSpec = rememberTransformationSpec(TopRowSpec)

/** Untuk isi daftar yang bukan tombol Material, supaya ikut mengecil bersama baris lain. */
internal fun Modifier.followCurve(scope: TransformingLazyColumnItemScope, spec: TransformationSpec): Modifier = with(scope) {
    transformedHeight(this, spec).graphicsLayer {
        with(spec) { applyContainerTransformation(scrollProgress) }
    }
}
