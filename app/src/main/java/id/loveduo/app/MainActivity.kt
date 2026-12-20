package id.loveduo.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LoveDuoScreen()
        }
    }
}

@Composable
fun LoveDuoScreen() {
    val pink = Color(0xFFFF75AA)
    val purple = Color(0xFF9B65E8)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF25132F),
                        Color(0xFF48234F),
                        Color(0xFF21152E)
                    )
                )
            )
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(65.dp))

        Text("💗", fontSize = 75.sp)

        Text(
            "LOVE DUO",
            color = Color.White,
            fontSize = 34.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Text(
            "Two Hearts, One Game.",
            color = Color(0xFFFFC6DD),
            fontSize = 15.sp
        )

        Spacer(Modifier.height(45.dp))

        Text(
            "Main bareng pasanganmu!",
            color = Color.White,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Text(
            "Kenali pasangan lebih dekat melalui permainan seru dan romantis.",
            color = Color(0xFFE9D8EE),
            textAlign = TextAlign.Center,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(35.dp))

        Button(
            onClick = { },
            modifier = Modifier.fillMaxWidth().height(55.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = pink)
        ) {
            Text("❤️  Masuk dengan Google", fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(15.dp))

        Button(
            onClick = { },
            modifier = Modifier.fillMaxWidth().height(55.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = purple)
        ) {
            Text("🎮  Lihat Permainan", fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.weight(1f))

        Text(
            "💕 Play Together • Create Memories",
            color = Color(0xFFFFC6DD),
            fontSize = 12.sp
        )
        Spacer(Modifier.height(20.dp))
    }
}
