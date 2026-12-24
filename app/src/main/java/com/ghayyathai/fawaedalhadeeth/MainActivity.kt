package com.ghayyathai.fawaedalhadeeth

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject

private val Terracotta = Color(0xFFA95235)
private val DarkTerracotta = Color(0xFF713B2B)
private val Copper = Color(0xFFC97855)
private val Sand = Color(0xFFE8C7A6)
private val Cream = Color(0xFFFFF8E7)
private val Ink = Color(0xFF382820)

data class Vocabulary(val word: String, val meaning: String)
data class Benefit(val text: String, val evidence: String)

data class Book(val id: Int, val name: String)

private val bookCatalog = listOf(
    Book(1, "كتاب الإيمان"),
    Book(2, "كتاب الطهارة"),
    Book(3, "كتاب الحيض"),
    Book(4, "كتاب الصلاة"),
    Book(5, "كتاب المساجد ومواضع الصلاة"),
    Book(6, "كتاب صلاة المسافرين وقصرها"),
    Book(7, "كتاب الجمعة"),
    Book(8, "كتاب صلاة العيدين"),
    Book(9, "كتاب الاستسقاء"),
    Book(10, "كتاب الكسوف"),
    Book(11, "كتاب الجنائز"),
    Book(12, "كتاب الزكاة"),
    Book(13, "كتاب الصيام"),
    Book(14, "كتاب الاعتكاف"),
    Book(15, "كتاب الحج"),
    Book(16, "كتاب النكاح"),
    Book(17, "كتاب الرضاع"),
    Book(18, "كتاب الطلاق"),
    Book(19, "كتاب اللعان"),
    Book(20, "كتاب العتق"),
    Book(21, "كتاب البيوع"),
    Book(22, "كتاب المساقاة"),
    Book(23, "كتاب الفرائض"),
    Book(24, "كتاب الهبات"),
    Book(25, "كتاب الوصية"),
    Book(26, "كتاب النذر"),
    Book(27, "كتاب الأيمان"),
    Book(28, "كتاب القسامة والمحاربين والقصاص والديات"),
    Book(29, "كتاب الحدود"),
    Book(30, "كتاب الأقضية"),
    Book(31, "كتاب اللقطة"),
    Book(32, "كتاب الجهاد والسير"),
    Book(33, "كتاب الإمارة"),
    Book(34, "كتاب الصيد والذبائح وما يؤكل"),
    Book(35, "كتاب الأضاحي"),
    Book(36, "كتاب الأشربة"),
    Book(37, "كتاب اللباس والزينة"),
    Book(38, "كتاب الآداب"),
    Book(39, "كتاب السلام"),
    Book(40, "كتاب الألفاظ من الأدب وغيرها"),
    Book(41, "كتاب الشعر"),
    Book(42, "كتاب الرؤيا"),
    Book(43, "كتاب الفضائل"),
    Book(44, "كتاب فضائل الصحابة"),
    Book(45, "كتاب البر والصلة والآداب"),
    Book(46, "كتاب القدر"),
    Book(47, "كتاب العلم"),
    Book(48, "كتاب الذكر والدعاء والتوبة والاستغفار"),
    Book(49, "كتاب الرقاق"),
    Book(50, "كتاب التوبة"),
    Book(51, "كتاب صفات المنافقين وأحكامهم"),
    Book(52, "كتاب صفة القيامة والجنة والنار"),
    Book(53, "كتاب الجنة وصفة نعيمها وأهلها"),
    Book(54, "كتاب الفتن وأشراط الساعة"),
    Book(55, "كتاب الزهد والرقائق"),
    Book(56, "كتاب التفسير")
)

data class Hadith(
    val id: Int,
    val book: String,
    val bookId: Int?,
    val sourceHadithNumber: Int?,
    val reference: String,
    val narrator: String,
    val title: String,
    val text: String,
    val summary: String,
    val vocabulary: List<Vocabulary>,
    val benefits: List<Benefit>,
    val lessons: List<String>,
    val scholars: List<String>,
    val references: List<String>,
    val reviewStatus: String
)

private fun loadHadiths(context: Context): List<Hadith> {
    return try {
        val raw = context.assets.open("hadiths.json")
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = JSONObject(raw)
        val array = root.getJSONArray("hadiths")
        buildList {
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                val vocabulary = item.optJSONArray("vocabulary")
                val benefits = item.optJSONArray("benefits")
                val lessons = item.optJSONArray("lessons")
                val scholars = item.optJSONArray("scholars")
                val references = item.optJSONArray("references")

                add(
                    Hadith(
                        id = item.optInt("id"),
                        book = item.optString("book"),
                        bookId = item.optJSONObject("sourceReference")
                            ?.takeIf { it.has("book") }
                            ?.optInt("book"),
                        sourceHadithNumber = item.optJSONObject("sourceReference")
                            ?.takeIf { it.has("hadith") }
                            ?.optInt("hadith"),
                        reference = item.optString("reference"),
                        narrator = item.optString("narrator"),
                        title = item.optString("title"),
                        text = item.optString("text"),
                        summary = item.optString("summary"),
                        vocabulary = buildList {
                            for (j in 0 until (vocabulary?.length() ?: 0)) {
                                val v = vocabulary!!.getJSONObject(j)
                                add(Vocabulary(v.optString("word"), v.optString("meaning")))
                            }
                        },
                        benefits = buildList {
                            for (j in 0 until (benefits?.length() ?: 0)) {
                                val b = benefits!!.getJSONObject(j)
                                add(Benefit(b.optString("text"), b.optString("evidence")))
                            }
                        },
                        lessons = buildList {
                            for (j in 0 until (lessons?.length() ?: 0)) {
                                add(lessons!!.optString(j))
                            }
                        },
                        scholars = buildList {
                            for (j in 0 until (scholars?.length() ?: 0)) {
                                add(scholars!!.optString(j))
                            }
                        },
                        references = buildList {
                            for (j in 0 until (references?.length() ?: 0)) {
                                add(references!!.optString(j))
                            }
                        },
                        reviewStatus = item.optString("reviewStatus")
                    )
                )
            }
        }
    } catch (e: Exception) {
        emptyList()
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val hadiths = loadHadiths(this)
        val prefs = getSharedPreferences("fawaed_preferences", Context.MODE_PRIVATE)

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
                var selected by remember { mutableStateOf<Hadith?>(null) }
                var search by remember { mutableStateOf("") }
                var favoritesOnly by remember { mutableStateOf(false) }
                var selectedBookId by remember { mutableStateOf<Int?>(null) }
                var favorites by remember {
                    mutableStateOf(
                        prefs.getStringSet("favorites", emptySet())
                            ?.toSet() ?: emptySet()
                    )
                }

                fun toggleFavorite(id: Int) {
                    val updated = favorites.toMutableSet()
                    if (!updated.add(id.toString())) updated.remove(id.toString())
                    favorites = updated
                    prefs.edit().putStringSet("favorites", updated).apply()
                }

                if (selected == null) {
                    HomeScreen(
                        hadiths = hadiths,
                        books = bookCatalog,
                        selectedBookId = selectedBookId,
                        onSelectBook = { selectedBookId = it },
                        onClearBook = { selectedBookId = null },
                        search = search,
                        onSearch = { search = it },
                        favorites = favorites,
                        favoritesOnly = favoritesOnly,
                        onToggleFavorites = { favoritesOnly = !favoritesOnly },
                        onSelect = { selected = it },
                        onContact = {
                            startActivity(
                                Intent(Intent.ACTION_VIEW,
                                    Uri.parse("https://wa.me/967778480055"))
                            )
                        }
                    )
                } else {
                    HadithDetailScreen(
                        hadith = selected!!,
                        isFavorite = favorites.contains(selected!!.id.toString()),
                        onBack = { selected = null },
                        onFavorite = { toggleFavorite(selected!!.id) },
                        onShare = {
                            val h = selected!!
                            val shareText = "${h.title}\n\n${h.text}\n\n" +
                                "${h.summary}\n\nالمصدر: صحيح مسلم، ${h.book}، ${h.reference}"
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            startActivity(Intent.createChooser(send, "مشاركة الحديث"))
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(
    hadiths: List<Hadith>,
    books: List<Book>,
    selectedBookId: Int?,
    onSelectBook: (Int) -> Unit,
    onClearBook: () -> Unit,
    search: String,
    onSearch: (String) -> Unit,
    favorites: Set<String>,
    favoritesOnly: Boolean,
    onToggleFavorites: () -> Unit,
    onSelect: (Hadith) -> Unit,
    onContact: () -> Unit
) {
    val filtered = hadiths.filter {
        (selectedBookId == null || it.bookId == selectedBookId) &&
        (!favoritesOnly || favorites.contains(it.id.toString())) &&
        (search.isBlank() ||
            it.title.contains(search, true) ||
            it.text.contains(search, true) ||
            it.book.contains(search, true) ||
            it.narrator.contains(search, true))
    }

    Column(
        Modifier.fillMaxSize().background(Cream)
    ) {
        Column(
            Modifier.fillMaxWidth().background(DarkTerracotta)
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.MenuBook, null, tint = Sand,
                modifier = Modifier.size(38.dp))
            Spacer(Modifier.height(8.dp))
            Text("فوائد الحديث من صحيح مسلم", color = Color.White,
                fontSize = 23.sp, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center)
            Text("FAWAED AL HADEETH", color = Sand,
                fontSize = 12.sp, letterSpacing = 2.sp)
            Spacer(Modifier.height(8.dp))
            Text("موسوعة الحديث النبوي وشروحه وفوائده",
                color = Color.White.copy(alpha = .9f), fontSize = 13.sp)
        }

        OutlinedTextField(
            value = search,
            onValueChange = onSearch,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            placeholder = { Text("ابحث في الأحاديث...") },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Terracotta,
                unfocusedBorderColor = Sand
            )
        )

        Text(
            "تصفح كتب صحيح مسلم",
            Modifier.padding(start = 18.dp, end = 18.dp, top = 2.dp, bottom = 8.dp),
            color = DarkTerracotta, fontSize = 16.sp, fontWeight = FontWeight.Bold
        )

        Row(
            Modifier.fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            books.forEach { book ->
                val count = hadiths.count { it.bookId == book.id }
                val isSelected = selectedBookId == book.id
                Card(
                    modifier = Modifier.width(142.dp)
                        .clickable { onSelectBook(book.id) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) DarkTerracotta else Color.White
                    ),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Text(
                            book.name,
                            color = if (isSelected) Color.White else DarkTerracotta,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 18.sp,
                            maxLines = 2,
                            minLines = 2
                        )
                        Spacer(Modifier.height(5.dp))
                        Text(
                            "$count حديث",
                            color = if (isSelected) Sand else Copper,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                books.firstOrNull { it.id == selectedBookId }?.name ?: "أحاديث الموسوعة",
                modifier = Modifier.weight(1f),
                color = DarkTerracotta,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            if (selectedBookId != null) {
                TextButton(onClick = onClearBook) {
                    Text("كل الكتب", color = Terracotta)
                }
            }
            TextButton(onClick = onToggleFavorites) {
                Icon(Icons.Default.Bookmark, null, tint = Terracotta)
                Spacer(Modifier.width(4.dp))
                Text(if (favoritesOnly) "عرض الكل" else "المفضلة",
                    color = Terracotta)
            }
        }

        Text(
            "الأحاديث المعروضة: ${filtered.size} من ${hadiths.size}",
            Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            color = Copper, fontSize = 13.sp
        )

        if (filtered.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center) {
                Text(
                    if (hadiths.isEmpty()) "تعذر تحميل قاعدة الأحاديث."
                    else "لا توجد نتائج مطابقة.",
                    color = Ink, fontSize = 16.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { hadith ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                            .clickable { onSelect(hadith) },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(Modifier.padding(18.dp)) {
                            Text(
                                bookCatalog.firstOrNull { it.id == hadith.bookId }?.name
                                    ?: hadith.book.takeUnless { it.contains("قيد التوثيق") }
                                    ?: "صحيح مسلم",
                                color = Copper,
                                fontSize = 12.sp
                            )
                            Spacer(Modifier.height(7.dp))
                            Text(hadith.title, color = DarkTerracotta,
                                fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Text(hadith.summary, color = Ink,
                                fontSize = 14.sp, lineHeight = 24.sp)
                            Spacer(Modifier.height(10.dp))
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("الراوي: ${hadith.narrator}",
                                    color = Copper, fontSize = 11.sp)
                                Text("اقرأ التفاصيل ←", color = Terracotta,
                                    fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        TextButton(
            onClick = onContact,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        ) {
            Icon(Icons.Default.Message, null, tint = Terracotta)
            Spacer(Modifier.width(7.dp))
            Text("التواصل مع المطور", color = Terracotta)
        }
    }
}

@Composable
private fun HadithDetailScreen(
    hadith: Hadith,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onFavorite: () -> Unit,
    onShare: () -> Unit
) {
    fun isRealContent(value: String): Boolean {
        val v = value.trim()
        return v.isNotEmpty() &&
            !v.contains("قيد التوثيق") &&
            !v.contains("قيد المراجعة") &&
            !v.contains("للمراجعة") &&
            !v.contains("لم يعتمد") &&
            !v.contains("لم يُعتمد")
    }

    val displayBook = bookCatalog.firstOrNull { it.id == hadith.bookId }?.name
        ?: hadith.book.takeIf { isRealContent(it) }

    val displayTitle = if (isRealContent(hadith.title)) {
        hadith.title
    } else {
        "حديث من صحيح مسلم"
    }

    val displaySummary = hadith.summary.takeIf { isRealContent(it) }

    val hasExtraContent =
        hadith.vocabulary.isNotEmpty() ||
        hadith.benefits.isNotEmpty() ||
        hadith.lessons.isNotEmpty() ||
        hadith.scholars.isNotEmpty()

    Column(Modifier.fillMaxSize().background(Cream)) {
        Row(
            Modifier.fillMaxWidth().background(DarkTerracotta)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, null, tint = Color.White)
            }
            Text(
                "تفاصيل الحديث",
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onFavorite) {
                Icon(
                    if (isFavorite) Icons.Default.Favorite
                    else Icons.Default.FavoriteBorder,
                    contentDescription = "المفضلة",
                    tint = if (isFavorite) Sand else Color.White
                )
            }
            IconButton(onClick = onShare) {
                Icon(Icons.Default.Share, null, tint = Color.White)
            }
        }

        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Text(
                displayTitle,
                color = DarkTerracotta,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 34.sp
            )

            val sourceNumber = hadith.sourceHadithNumber
            val metadata = buildList {
                displayBook?.let { add(it) }
                if (sourceNumber != null && sourceNumber > 0) {
                    add("رقم الحديث في المصدر: $sourceNumber")
                } else if (isRealContent(hadith.reference)) {
                    add("المرجع: ${hadith.reference}")
                }
            }.joinToString(" • ")

            if (metadata.isNotBlank()) {
                Text(metadata, color = Copper, fontSize = 13.sp,
                    lineHeight = 22.sp)
            }

            if (isRealContent(hadith.narrator)) {
                Text(
                    "الراوي: ${hadith.narrator}",
                    color = Ink,
                    fontSize = 14.sp
                )
            }

            DetailCard("نص الحديث") {
                Text(
                    hadith.text,
                    color = Ink,
                    fontSize = 18.sp,
                    lineHeight = 36.sp,
                    textAlign = TextAlign.Start
                )
            }

            if (displaySummary != null) {
                DetailCard("الشرح الإجمالي") {
                    Text(
                        displaySummary,
                        color = Ink,
                        fontSize = 16.sp,
                        lineHeight = 29.sp
                    )
                }
            }

            if (hadith.vocabulary.isNotEmpty()) {
                DetailCard("شرح المفردات") {
                    hadith.vocabulary.forEach {
                        Text(
                            "• ${it.word}: ${it.meaning}",
                            color = Ink,
                            fontSize = 15.sp,
                            lineHeight = 27.sp
                        )
                    }
                }
            }

            if (hadith.benefits.isNotEmpty()) {
                DetailCard("الفوائد العلمية") {
                    hadith.benefits.forEachIndexed { index, benefit ->
                        Text(
                            "${index + 1}. ${benefit.text}",
                            color = DarkTerracotta,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            lineHeight = 26.sp
                        )
                        if (isRealContent(benefit.evidence)) {
                            Text(
                                "وجه الاستنباط: ${benefit.evidence}",
                                color = Ink,
                                fontSize = 14.sp,
                                lineHeight = 25.sp
                            )
                        }
                        Spacer(Modifier.height(7.dp))
                    }
                }
            }

            if (hadith.lessons.isNotEmpty()) {
                DetailCard("الدروس الإيمانية والتربوية") {
                    hadith.lessons.forEach {
                        Text(
                            "• $it",
                            color = Ink,
                            fontSize = 15.sp,
                            lineHeight = 27.sp
                        )
                    }
                }
            }

            if (hadith.scholars.isNotEmpty()) {
                DetailCard("أقوال العلماء") {
                    hadith.scholars.forEach {
                        Text(it, color = Ink, fontSize = 15.sp,
                            lineHeight = 27.sp)
                    }
                }
            }

            if (hadith.references.any { isRealContent(it) }) {
                DetailCard("المصادر والمراجع") {
                    hadith.references.filter { isRealContent(it) }.forEach {
                        Text(
                            "• $it",
                            color = Ink,
                            fontSize = 14.sp,
                            lineHeight = 25.sp
                        )
                    }
                }
            }

            if (!hasExtraContent && displaySummary == null) {
                DetailCard("المحتوى العلمي") {
                    Text(
                        "النص الحديثي متاح للقراءة، أما الشرح والفوائد والمفردات فتحتاج إلى استكمال المراجعة العلمية.",
                        color = Copper,
                        fontSize = 14.sp,
                        lineHeight = 26.sp
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun DetailCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(Modifier.padding(17.dp)) {
            Text(title, color = DarkTerracotta,
                fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(11.dp))
            content()
        }
    }
}
