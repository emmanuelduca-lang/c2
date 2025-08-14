package com.example.tangotutor

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.room.*
import kotlinx.coroutines.launch

// --- Room entities ---
@Entity
data class Student(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val notes: String = "",
    val progress: String = ""
)

@Entity
data class Playlist(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val youtubeUrl: String
)

@Entity
data class ClassRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val summary: String
)

@Entity
data class Payment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val month: String,
    val amount: Int,
    val paid: Boolean
)

// --- DAOs ---
@Dao
interface StudentDao {
    @Query("SELECT * FROM Student ORDER BY name")
    fun all(): List<Student>

    @Insert
    fun insert(s: Student): Long

    @Update
    fun update(s: Student)
}

@Dao
interface PlaylistDao {
    @Query("SELECT * FROM Playlist ORDER BY id DESC")
    fun all(): List<Playlist>

    @Insert
    fun insert(p: Playlist): Long
}

@Dao
interface ClassDao {
    @Query("SELECT * FROM ClassRecord ORDER BY dateIso DESC")
    fun all(): List<ClassRecord>

    @Insert
    fun insert(c: ClassRecord): Long
}

@Dao
interface PaymentDao {
    @Query("SELECT * FROM Payment ORDER BY month DESC")
    fun all(): List<Payment>

    @Insert
    fun insert(p: Payment): Long

    @Update
    fun update(p: Payment)
}

@Database(entities = [Student::class, Playlist::class, ClassRecord::class, Payment::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun studentDao(): StudentDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun classDao(): ClassDao
    abstract fun paymentDao(): PaymentDao
}

class MainActivity : ComponentActivity() {
    lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = Room.databaseBuilder(applicationContext, AppDatabase::class.java, "tango-db").allowMainThreadQueries().build()

        setContent {
            MaterialTheme {
                MainScreen(db)
            }
        }
    }
}

@Composable
fun MainScreen(db: AppDatabase) {
    var tab by remember { mutableStateOf(0) }
    val tabs = listOf("Playlists", "Clases", "Alumnos", "Pagos")
    Column(Modifier.fillMaxSize().padding(8.dp)) {
        TabRow(selectedTabIndex = tab) {
            tabs.forEachIndexed { i, title ->
                Tab(selected = tab==i, onClick = { tab=i }, text = { Text(title) })
            }
        }
        Spacer(Modifier.height(8.dp))
        when(tab) {
            0 -> PlaylistsScreen(db)
            1 -> ClassesScreen(db)
            2 -> StudentsScreen(db)
            3 -> PaymentsScreen(db)
        }
    }
}

@Composable
fun PlaylistsScreen(db: AppDatabase) {
    val dao = db.playlistDao()
    var title by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    val list = remember { mutableStateOf(dao.all()) }
    Column {
        OutlinedTextField(value=title, onValueChange={title=it}, label={Text("Título playlist")}, modifier=Modifier.fillMaxWidth())
        OutlinedTextField(value=url, onValueChange={url=it}, label={Text("YouTube Music URL (copiar)")} , modifier=Modifier.fillMaxWidth())
        Row {
            Button(onClick={
                if(title.isNotBlank() && url.isNotBlank()){
                    dao.insert(Playlist(title=title, youtubeUrl=url))
                    title=""; url=""; list.value=dao.all()
                }
            }) { Text("Guardar") }
            Spacer(Modifier.width(8.dp))
            Button(onClick={
                // abrir primer enlace si existe
                if(list.value.isNotEmpty()){
                    val ctx = LocalContext.current
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(list.value[0].youtubeUrl))
                    ctx.startActivity(intent)
                }
            }) { Text("Abrir último") }
        }
        Divider(Modifier.padding(vertical=8.dp))
        LazyColumn {
            items(list.value.size) { idx ->
                val p = list.value[idx]
                Card(Modifier.fillMaxWidth().padding(4.dp)) {
                    Row(Modifier.padding(8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(p.title)
                            Text(p.youtubeUrl, style=MaterialTheme.typography.caption)
                        }
                        Button(onClick={
                            val ctx = LocalContext.current
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(p.youtubeUrl))
                            ctx.startActivity(intent)
                        }) { Text("Abrir") }
                    }
                }
            }
        }
    }
}

@Composable
fun ClassesScreen(db: AppDatabase) {
    val dao = db.classDao()
    var summary by remember { mutableStateOf("") }
    val list = remember { mutableStateOf(dao.all()) }
    Column {
        OutlinedTextField(value=summary, onValueChange={summary=it}, label={Text("Lo trabajado (resumen)")}, modifier=Modifier.fillMaxWidth())
        Row {
            Button(onClick={
                if(summary.isNotBlank()){
                    val iso = java.time.LocalDate.now().toString()
                    dao.insert(ClassRecord(dateIso=iso, summary=summary))
                    summary=""; list.value=dao.all()
                }
            }) { Text("Registrar Clase (hoy)") }
        }
        Divider(Modifier.padding(vertical=8.dp))
        LazyColumn {
            items(list.value.size) { idx ->
                val r = list.value[idx]
                Card(Modifier.fillMaxWidth().padding(4.dp)) {
                    Column(Modifier.padding(8.dp)) {
                        Text("Fecha: "+r.dateIso)
                        Text(r.summary)
                    }
                }
            }
        }
    }
}

@Composable
fun StudentsScreen(db: AppDatabase) {
    val dao = db.studentDao()
    var name by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var progress by remember { mutableStateOf("") }
    val list = remember { mutableStateOf(dao.all()) }
    Column {
        OutlinedTextField(value=name, onValueChange={name=it}, label={Text("Nombre alumno")}, modifier=Modifier.fillMaxWidth())
        OutlinedTextField(value=progress, onValueChange={progress=it}, label={Text("Progreso / puntos a trabajar")}, modifier=Modifier.fillMaxWidth())
        OutlinedTextField(value=notes, onValueChange={notes=it}, label={Text("Notas")}, modifier=Modifier.fillMaxWidth())
        Row {
            Button(onClick={
                if(name.isNotBlank()){
                    dao.insert(Student(name=name, notes=notes, progress=progress))
                    name=""; notes=""; progress=""; list.value=dao.all()
                }
            }) { Text("Agregar alumno") }
        }
        Divider(Modifier.padding(vertical=8.dp))
        LazyColumn {
            items(list.value.size) { idx ->
                val s = list.value[idx]
                Card(Modifier.fillMaxWidth().padding(4.dp)) {
                    Column(Modifier.padding(8.dp)) {
                        Text(s.name)
                        Text("Progreso: "+s.progress, style=MaterialTheme.typography.caption)
                        Text("Notas: "+s.notes, style=MaterialTheme.typography.caption)
                    }
                }
            }
        }
    }
}

@Composable
fun PaymentsScreen(db: AppDatabase) {
    val daoS = db.studentDao()
    val daoP = db.paymentDao()
    var studentName by remember { mutableStateOf("") }
    var month by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    val students = remember { mutableStateOf(daoS.all()) }
    val payments = remember { mutableStateOf(daoP.all()) }
    Column {
        OutlinedTextField(value=studentName, onValueChange={studentName=it}, label={Text("Alumno (nombre)")}, modifier=Modifier.fillMaxWidth())
        OutlinedTextField(value=month, onValueChange={month=it}, label={Text("Mes (ej: 2025-08)")}, modifier=Modifier.fillMaxWidth())
        OutlinedTextField(value=amount, onValueChange={amount=it}, label={Text("Importe (ARS)")}, modifier=Modifier.fillMaxWidth())
        Row {
            Button(onClick={
                val s = students.value.find { it.name.equals(studentName, ignoreCase=true) }
                val a = amount.toIntOrNull() ?: 0
                if(s!=null && month.isNotBlank()){
                    daoP.insert(Payment(studentId=s.id, month=month, amount=a, paid=true))
                    payments.value = daoP.all()
                }
            }) { Text("Marcar pago") }
        }
        Divider(Modifier.padding(vertical=8.dp))
        LazyColumn {
            items(payments.value.size) { idx ->
                val p = payments.value[idx]
                val student = students.value.find { it.id==p.studentId }
                Card(Modifier.fillMaxWidth().padding(4.dp)) {
                    Row(Modifier.padding(8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(student?.name ?: "Alumno ID:${p.studentId}")
                            Text("${p.month} — ${p.amount} ARS", style=MaterialTheme.typography.caption)
                        }
                        Text(if(p.paid) "Pagado" else "Debe")
                    }
                }
            }
        }
    }
}

// For LocalContext usage in composables:
import androidx.compose.ui.platform.LocalContext
import android.content.Context
