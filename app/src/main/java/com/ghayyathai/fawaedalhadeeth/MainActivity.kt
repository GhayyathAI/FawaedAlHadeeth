package com.ghayyathai.fawaedalhadeeth

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Message
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Terracotta = Color(0xFFA95235)
private val DarkTerracotta = Color(0xFF713B2B)
private val Copper = Color(0xFFC97855)
private val Sand = Color(0xFFE8C7A6)
private val Cream = Color(0xFFFFF8E7)
private val Ink = Color(0xFF382820)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Terracotta,
                    secondary = Copper,
                    background = Cream,
                    surface = Color.White,
                    onPrimary = Color.White,
                    onBackground = Ink,
                    onSurface = Ink
                )
            ) {
                HomeScreen(
                    onContact = {
                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://wa.me/967778480055")
                        )
                        startActivity(intent)
                    }
                )
            }
        }
    }
}

@Composable
fun HomeScreen(onContact: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))

        Surface(
            color = DarkTerracotta,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.size(82.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Default.MenuBook,
                    contentDescription = null,
                    tint = Cream,
                    modifier = Modifier.size(43.dp)
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        Text(
            "فوائد الحديث من صحيح مسلم",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = DarkTerracotta,
            textAlign = TextAlign.Center
        )

        Text(
            "FAWAED AL HADEETH",
            fontSize = 13.sp,
            color = Copper,
            letterSpacing = 2.sp
        )

        Spacer(Modifier.height(28.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(22.dp),
            elevation = CardDefaults.cardElevation(3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(22.dp)) {
                Text(
                    "مرحبًا بك في موسوعة فوائد الحديث",
                    color = DarkTerracotta,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "مشروع علمي يهدف إلى عرض أحاديث صحيح مسلم، " +
                    "وشروحها، وفوائدها العلمية والتربوية، " +
                    "مع توثيق المصادر والمراجع.",
                    color = Ink,
                    fontSize = 16.sp,
                    lineHeight = 28.sp
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = Sand.copy(alpha = 0.35f)),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.Book,
                    contentDescription = null,
                    tint = DarkTerracotta,
                    modifier = Modifier.size(34.dp)
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "الموسوعة قيد الإعداد",
                    fontWeight = FontWeight.Bold,
                    color = DarkTerracotta,
                    fontSize = 19.sp
                )
                Text(
                    "سيتم إضافة الأحاديث وشروحها بعد مراجعتها وتوثيقها علميًا.",
                    textAlign = TextAlign.Center,
                    color = Ink,
                    lineHeight = 25.sp
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = onContact,
            colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(54.dp)
        ) {
            Icon(Icons.Default.Message, contentDescription = null)
            Spacer(Modifier.width(9.dp))
            Text("التواصل مع المطور عبر واتساب", fontSize = 15.sp)
        }

        Spacer(Modifier.height(24.dp))

        Text(
            "تطوير وبرمجة",
            color = Copper,
            fontSize = 13.sp
        )
        Text(
            "محمد عبد الرحمن غياث",
            color = DarkTerracotta,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp
        )

        Spacer(Modifier.height(20.dp))
    }
}
