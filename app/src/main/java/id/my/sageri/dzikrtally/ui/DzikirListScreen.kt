package id.my.sageri.dzikrtally.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnState
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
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
    onHistory: () -> Unit,
    onPrayer: () -> Unit,
    onSettings: () -> Unit,
    listState: TransformingLazyColumnState = rememberTransformingLazyColumnState(),
) {
    val spec = rememberCurveSpec()
    val topRowSpec = rememberTopRowSpec()
    val colors = MaterialTheme.colorScheme
    val detailLabel = stringResource(R.string.open_detail)
    ScreenScaffold(scrollState = listState) { padding ->
        TransformingLazyColumn(state = listState, contentPadding = listPadding(padding), verticalArrangement = Arrangement.spacedBy(RowGap)) {
            item {
                Row(Modifier.fillMaxWidth().followCurve(this, topRowSpec), Arrangement.spacedBy(7.5.dp, Alignment.CenterHorizontally)) {
                    TopIcon(R.drawable.ic_history, R.string.history, onHistory)
                    TopIcon(R.drawable.ic_prayer, R.string.prayer_title, onPrayer)
                    TopIcon(R.drawable.ic_settings, R.string.settings, onSettings)
                }
            }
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
                    modifier = Modifier.fillMaxWidth().heightIn(min = RowMinHeight).transformedHeight(this, spec),
                    transformation = SurfaceTransformation(spec),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (active) colors.primary else colors.surfaceContainer,
                        contentColor = content,
                    ),
                ) {
                    Text(stringResource(nameOf(id)), Modifier.weight(1f), style = BaseTextStyle.copy(fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold))
                    targetOf(id)?.let { Text(it.toString(), Modifier.padding(start = 6.dp), style = BaseTextStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium)) }
                }
            }
        }
    }
}

@Composable
private fun TopIcon(@DrawableRes icon: Int, @StringRes label: Int, onClick: () -> Unit) = Box(
    Modifier.size(40.dp, 34.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainer)
        .clickable(role = Role.Button, onClick = onClick),
    contentAlignment = Alignment.Center,
) { Icon(painterResource(icon), stringResource(label), Modifier.size(17.dp), MaterialTheme.colorScheme.secondary) }
