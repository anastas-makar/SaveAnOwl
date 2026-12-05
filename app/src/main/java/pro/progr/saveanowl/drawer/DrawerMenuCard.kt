package pro.progr.saveanowl.drawer

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.request.CachePolicy
import pro.progr.owlgame.presentation.ui.model.OwlMenuModel

@Composable
fun DrawerMenuCard(
    menuItem: OwlMenuModel,
    onClick: () -> Unit
) {
    var imageFailed by remember(menuItem.imageUri) { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(5.dp)
        ) {
            if (!menuItem.isRemoteImage || !imageFailed) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(menuItem.imageUri)
                        .diskCachePolicy(
                            if (menuItem.isRemoteImage) {
                                CachePolicy.DISABLED
                            } else {
                                CachePolicy.ENABLED
                            }
                        )
                        .listener(
                            onError = { _, _ ->
                                if (menuItem.isRemoteImage) imageFailed = true
                            }
                        )
                        .build(),
                    contentDescription = menuItem.text,
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                )
            }

            Text(
                text = menuItem.text,
                modifier = Modifier.padding(5.dp)
            )
        }
    }
}
