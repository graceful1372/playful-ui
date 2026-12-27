package ir.brazandeh.funnycode

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import ir.brazandeh.funnycode.components.AnimatedDeleteButton
import ir.brazandeh.funnycode.components.BouncyBottomNavGallery
import ir.brazandeh.funnycode.components.GravityPasswordLogin
import ir.brazandeh.funnycode.components.LoadingAnimationsGallery
import ir.brazandeh.funnycode.components.PaperInkChecklist
import ir.brazandeh.funnycode.components.PeelSaveButton
import ir.brazandeh.funnycode.ui.theme.FunnyCodeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FunnyCodeTheme {
                var selectedTab by remember { mutableIntStateOf(0) }
                val tabs = listOf("Bottom Nav (6)", "Paper Ink", "Gravity Login", "Peel Save", "Loading (20)", "Delete Button")

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color(0xFF0B0F19)
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF0B0F19))
                            .padding(innerPadding)
                    ) {
                        SecondaryScrollableTabRow(
                            selectedTabIndex = selectedTab,
                            containerColor = Color(0xFF0B0F19),
                            contentColor = Color(0xFFFFE600)
                        ) {
                            tabs.forEachIndexed { index, title ->
                                Tab(
                                    selected = selectedTab == index,
                                    onClick = { selectedTab = index },
                                    text = { Text(title) }
                                )
                            }
                        }

                        when (selectedTab) {
                            0 -> BouncyBottomNavGallery(modifier = Modifier.fillMaxSize())
                            1 -> PaperInkChecklist(modifier = Modifier.fillMaxSize())
                            2 -> GravityPasswordLogin(modifier = Modifier.fillMaxSize())
                            3 -> Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                PeelSaveButton()
                            }
                            4 -> LoadingAnimationsGallery(modifier = Modifier.fillMaxSize())
                            else -> Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                AnimatedDeleteButton()
                            }
                        }
                    }
                }
            }
        }
    }
}
