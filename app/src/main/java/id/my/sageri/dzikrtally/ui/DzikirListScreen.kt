package id.my.sageri.dzikrtally.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import id.my.sageri.dzikrtally.R
import id.my.sageri.dzikrtally.domain.FREE_ID
import id.my.sageri.dzikrtally.ui.theme.BaseTextStyle

@Composable
fun DzikirListScreen(
    ids: List<String>,
    activeId: String,
    targetOf: (String) -> Int?,
    onPick: (String) -> Unit,
    onDetail: (String) -> Unit,
) {
    val listState = rememberTransformingLazyColumnState()
    val spec = rememberTransformationSpec()
    val colors = MaterialTheme.colorScheme
    val detailLabel = stringResource(R.string.open_detail)
    ScreenScaffold(scrollState = listState) { padding ->
        TransformingLazyColumn(state = listState, contentPadding = padding) {
            item {
                ListHeader(
                    Modifier.fillMaxWidth().transformedHeight(this, spec),
                    transformation = SurfaceTransformation(spec),
                ) {
                    Text(stringResource(R.string.choose_dzikir), style = BaseTextStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold))
                }
            }
            items(ids, key = { it }) { id ->
                val active = id == activeId
                val content = if (active) colors.onPrimary else colors.onSurface
                Button(
                    onClick = { onPick(id) },
                    onLongClick = if (id == FREE_ID) null else ({ onDetail(id) }),
                    onLongClickLabel = detailLabel,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 40.dp).transformedHeight(this, spec),
                    transformation = SurfaceTransformation(spec),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (active) colors.primary else colors.surfaceContainer,
                        contentColor = content,
                    ),
                ) {
                    Text(stringResource(nameOf(id)), Modifier.weight(1f), style = BaseTextStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold))
                    targetOf(id)?.let { Text("%d".format(it), style = BaseTextStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium)) }
                }
            }
        }
    }
}
