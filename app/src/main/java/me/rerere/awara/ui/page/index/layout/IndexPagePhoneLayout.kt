package me.rerere.awara.ui.page.index.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import me.rerere.awara.ui.LocalRouterProvider
import me.rerere.awara.ui.page.index.IndexNavigation

@Composable
fun IndexPagePhoneLayout(
    currentNavigation: IndexNavigation,
    onNavigationSelected: (String) -> Unit,
    content: @Composable () -> Unit,
) {
    val navController = LocalRouterProvider.current
    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { IndexTopBarTitle(currentNavigation) },
                    actions = {
                        IndexTopBarActions(
                            showViewMenu = currentNavigation.groupRes != null,
                            onSearch = { navController.navigate("search") },
                        )
                    },
                )
                IndexSecondaryTabs(currentNavigation, onNavigationSelected)
            }
        },
        bottomBar = {
            IndexTaskNavigation(currentNavigation, onNavigationSelected, rail = false)
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .fillMaxSize(),
        ) {
            content()
        }
    }
}