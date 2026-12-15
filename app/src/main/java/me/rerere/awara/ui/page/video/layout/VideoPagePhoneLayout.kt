package me.rerere.awara.ui.page.video.layout

// Requirements: one stable player above native detail/comment tabs; no hidden comment pagination.
// Verify on device: IME/short windows, tab draft retention, fullscreen and offscreen image requests.

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.launch
import me.rerere.awara.R
import me.rerere.awara.ui.component.player.PlayerState
import me.rerere.awara.ui.page.video.VideoVM
import me.rerere.awara.ui.page.video.pager.VideoCommentPage
import me.rerere.awara.ui.page.video.pager.VideoOverviewPage

@Composable
fun VideoPagePhoneLayout(vm: VideoVM, state: PlayerState, player: @Composable () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        // Keep 16:9; reserve at least half the available height for detail/comments.
        val playerWidth = minOf(maxWidth, maxHeight * (8f / 9f))
        Column(Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier.fillMaxWidth().background(Color.Black),
                contentAlignment = Alignment.Center,
            ) {
                Box(Modifier.width(playerWidth).aspectRatio(16f / 9f)) {
                    player()
                }
            }
            if (vm.state.private) {
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    VideoOverviewPage(vm)
                }
            } else {
                key(vm.id) {
                    val pagerState = rememberPagerState(pageCount = { 2 })
                    val scope = rememberCoroutineScope()
                    val focusManager = LocalFocusManager.current
                    val keyboardController = LocalSoftwareKeyboardController.current
                    fun selectPage(page: Int) {
                        if (pagerState.currentPage == page) return
                        focusManager.clearFocus()
                        keyboardController?.hide()
                        scope.launch { pagerState.scrollToPage(page) }
                    }
                    PrimaryTabRow(selectedTabIndex = pagerState.currentPage) {
                        Tab(
                            selected = pagerState.currentPage == 0,
                            onClick = { selectPage(0) },
                            text = { Text(stringResource(R.string.video_detail_title)) },
                        )
                        Tab(
                            selected = pagerState.currentPage == 1,
                            onClick = { selectPage(1) },
                            text = {
                                Text(stringResource(
                                    R.string.video_jump_comments,
                                    vm.state.video?.numComments ?: vm.state.commentState.stack.first().total,
                                ))
                            },
                        )
                    }
                    // Retain the two adjacent compositions for draft/reply and scroll state.
                    // Disable swipe to avoid switching during text editing or media gestures.
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        beyondViewportPageCount = 1,
                        userScrollEnabled = false,
                    ) { page ->
                        Box(Modifier.fillMaxSize()) {
                            if (page == 0) {
                                VideoOverviewPage(vm)
                            } else {
                                VideoCommentPage(vm, active = pagerState.currentPage == 1)
                            }
                        }
                    }
                }
            }
        }
    }
}
