package com.example.testscroll

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.tencent.kuikly.compose.ComposeContainer
import com.tencent.kuikly.compose.foundation.background
import com.tencent.kuikly.compose.foundation.layout.Box
import com.tencent.kuikly.compose.foundation.layout.fillMaxSize
import com.tencent.kuikly.compose.foundation.pager.HorizontalPager
import com.tencent.kuikly.compose.foundation.pager.rememberPagerState
import com.tencent.kuikly.compose.setContent
import com.tencent.kuikly.compose.ui.Alignment
import com.tencent.kuikly.compose.ui.Modifier
import com.tencent.kuikly.compose.ui.graphics.Color
import com.tencent.kuikly.compose.ui.unit.dp
import com.tencent.kuikly.compose.ui.unit.sp
import com.tencent.kuikly.compose.material3.Text
import com.tencent.kuikly.core.annotations.Page

/**
 * HorizontalPager Bug 测试页面
 * 
 * 问题：从最后一页向左滑动时，页面会跳过中间页面，直接从最后一页跳转到第一页
 * 
 * 复现步骤：
 * 1. 打开此页面，初始页面是 page 2（最后一页）
 * 2. 从 page 2 向左滑动，尝试切换到 page 1
 * 3. 观察：页面会直接跳到 page 0，跳过了 page 1
 */
@Page("HorizontalPagerBugTest")
internal class HorizontalPagerBugTestPage : ComposeContainer() {
    
    override fun willInit() {
        super.willInit()
        setContent {
            TestContent()
        }
    }
}

@Composable
private fun TestContent() {
    val pageCount = 3
    val initialPage = 2 // 从最后一页开始
    
    val stableInitialIndex = remember(initialPage, pageCount) {
        initialPage.coerceIn(0, pageCount - 1)
    }
    
    val pagerState = rememberPagerState(
        initialPage = stableInitialIndex,
        initialPageOffsetFraction = 0f,
        pageCount = { pageCount }
    )
    
    // 调试：追踪状态变化（包括异常跳转）
    var lastPage by remember { mutableStateOf(pagerState.currentPage) }
    var lastOffset by remember { mutableStateOf(pagerState.currentPageOffsetFraction) }
    
    LaunchedEffect(pagerState.currentPage, pagerState.currentPageOffsetFraction) {
        val currentPage = pagerState.currentPage
        val currentOffset = pagerState.currentPageOffsetFraction
        val pageDelta = currentPage - lastPage
        val offsetDelta = currentOffset - lastOffset
        
        println("📄 PagerState: page=$currentPage (Δ$pageDelta), offset=$currentOffset (Δ$offsetDelta), pageCount=$pageCount")
        
        // 检测异常跳转
        if (pageDelta < -1) {
            println("❌ 异常跳转检测：从 page $lastPage 跳到 page $currentPage，跳过了 ${-pageDelta - 1} 页！")
        }
        
        lastPage = currentPage
        lastOffset = currentOffset
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        when (page) {
                            0 -> Color(0xFF1E88E5) // Blue
                            1 -> Color(0xFF43A047) // Green
                            2 -> Color(0xFFE53935) // Red
                            else -> Color.Gray
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Page $page",
                    color = Color.White,
                    fontSize = 48.sp
                )
            }
        }
    }
}
