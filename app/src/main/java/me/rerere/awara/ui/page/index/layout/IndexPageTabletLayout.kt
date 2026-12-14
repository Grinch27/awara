package me.rerere.awara.ui.page.index.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import me.rerere.awara.ui.LocalRouterProvider
import me.rerere.awara.ui.page.index.IndexDrawer
import me.rerere.awara.ui.page.index.IndexNavigation
import me.rerere.awara.ui.page.index.IndexVM

@Composable
fun IndexPageTabletLayout(
    vm: IndexVM,
    navigations: List<IndexNavigation>,
    currentNavigation: IndexNavigation,
    onNavigationSelected: (String) -> Unit,
    content: @Composable () -> Unit,
) {
    val navController = LocalRouterProvider.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    IndexTopBarTitle(currentNavigation)
                },
                actions = {
                    IndexTopBarActions(
                        showViewMenu = currentNavigation.groupRes != null,
                        onSearch = { navController.navigate("search") },
                    )
                },
            )
        },
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
        ) {
            Surface(
                tonalElevation = 2.dp,
                modifier = Modifier
                    .width(304.dp)
                    .fillMaxHeight(),
            ) {
                IndexDrawer(
                    vm = vm,
                    navigations = navigations,
                    selectedNavigationName = currentNavigation.name,
                    onNavigationSelected = onNavigationSelected,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(1.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant),
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            ) {
                content()
            }
        }
    }
}