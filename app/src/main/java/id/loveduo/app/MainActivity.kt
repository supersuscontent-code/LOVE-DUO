package id.loveduo.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.random.Random

private const val WEB_CLIENT_ID =
    "1040496998593-vuichsdlgjb90fo4efev26dq81alu0sc.apps.googleusercontent.com"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                LoveDuoScreen(this)
            }
        }
    }
}

@Composable
fun LoveDuoScreen(activity: ComponentActivity) {
    val auth = remember { FirebaseAuth.getInstance() }
    val db = remember { FirebaseFirestore.getInstance() }
    val credentialManager = remember { CredentialManager.create(activity) }
    val scope = rememberCoroutineScope()

    var user by remember { mutableStateOf(auth.currentUser) }
    var roomInput by remember { mutableStateOf("") }
    var roomCode by remember { mutableStateOf("") }
    var roomMembers by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("Selamat datang di LOVE DUO!") }
    var loading by remember { mutableStateOf(false) }

    val pink = Color(0xFFFF75AA)
    val purple = Color(0xFF9B65E8)

    fun refreshRoom(code: String) {
        db.collection("rooms").document(code).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    val names = doc.get("memberNames") as? List<*>
                    roomMembers = names?.joinToString(" ❤️ ") ?: ""
                    roomCode = code
                }
            }
            .addOnFailureListener {
                message = "Gagal mengambil data room: ${it.message}"
            }
    }

    fun createRoom() {
        val current = auth.currentUser
        if (current == null) {
            message = "Login Google terlebih dahulu."
            return
        }

        loading = true
        val code = (1..6).map {
            "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"[Random.nextInt(32)]
        }.joinToString("")

        val name = current.displayName ?: "Player"
        val data = hashMapOf(
            "createdBy" to current.uid,
            "memberIds" to listOf(current.uid),
            "memberNames" to listOf(name),
            "points" to 0,
            "createdAt" to FieldValue.serverTimestamp()
        )

        db.collection("rooms").document(code).set(data)
            .addOnSuccessListener {
                loading = false
                roomCode = code
                roomMembers = name
                message = "Room berhasil dibuat! Bagikan kode ke pasanganmu."
            }
            .addOnFailureListener {
                loading = false
                message = "Gagal membuat room: ${it.message}"
            }
    }

    fun joinRoom() {
        val current = auth.currentUser
        val code = roomInput.trim().uppercase(Locale.ROOT)

        if (current == null) {
            message = "Login Google terlebih dahulu."
            return
        }
        if (code.length != 6) {
            message = "Masukkan kode room 6 karakter."
            return
        }

        loading = true
        val ref = db.collection("rooms").document(code)
        ref.get()
            .addOnSuccessListener { doc ->
                if (!doc.exists()) {
                    loading = false
                    message = "Room tidak ditemukan."
                    return@addOnSuccessListener
                }

                val ids = doc.get("memberIds") as? List<*> ?: emptyList<Any>()
                if (current.uid !in ids && ids.size >= 2) {
                    loading = false
                    message = "Room sudah penuh."
                    return@addOnSuccessListener
                }

                ref.update(
                    mapOf(
                        "memberIds" to FieldValue.arrayUnion(current.uid),
                        "memberNames" to FieldValue.arrayUnion(
                            current.displayName ?: "Player"
                        )
                    )
                ).addOnSuccessListener {
                    loading = false
                    refreshRoom(code)
                    message = "Berhasil bergabung ke room!"
                }.addOnFailureListener {
                    loading = false
                    message = "Gagal bergabung: ${it.message}"
                }
            }
            .addOnFailureListener {
                loading = false
                message = "Gagal mencari room: ${it.message}"
            }
    }

    fun loginGoogle() {
        loading = true
        message = "Menghubungkan ke Google..."

        scope.launch {
            try {
                val option = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(WEB_CLIENT_ID)
                    .setAutoSelectEnabled(false)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(option)
                    .build()

                val result = credentialManager.getCredential(
                    context = activity,
                    request = request
                )

                val credential = result.credential
                if (credential is CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    val googleCredential =
                        GoogleIdTokenCredential.createFrom(credential.data)

                    val firebaseCredential = GoogleAuthProvider.getCredential(
                        googleCredential.idToken,
                        null
                    )

                    auth.signInWithCredential(firebaseCredential)
                        .addOnCompleteListener { task ->
                            loading = false
                            if (task.isSuccessful) {
                                user = auth.currentUser
                                message = "Login berhasil! Selamat datang ❤️"
                            } else {
                                message = "Login gagal: ${task.exception?.message}"
                            }
                        }
                } else {
                    loading = false
                    message = "Jenis akun Google tidak dikenali."
                }
            } catch (e: GetCredentialException) {
                loading = false
                message = "Login Google gagal: ${e.message}"
            } catch (e: Exception) {
                loading = false
                message = "Terjadi kesalahan: ${e.message}"
            }
        }
    }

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
        Spacer(Modifier.height(35.dp))

        Text("💕", fontSize = 65.sp)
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

        Spacer(Modifier.height(30.dp))

        Text(
            "Main bareng pasanganmu!",
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Text(
            "Kenali pasangan lebih dekat melalui permainan seru dan romantis.",
            color = Color(0xFFE9D8EE),
            textAlign = TextAlign.Center,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(25.dp))

        if (user == null) {
            Button(
                onClick = { loginGoogle() },
                enabled = !loading,
                modifier = Modifier.fillMaxWidth().height(55.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = pink)
            ) {
                Text("Masuk dengan Google", fontWeight = FontWeight.Bold)
            }
        } else {
            Text(
                "Halo, ${user?.displayName ?: "Player"} ❤️",
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                user?.email ?: "",
                color = Color(0xFFE9D8EE),
                fontSize = 13.sp
            )

            Spacer(Modifier.height(15.dp))

            Button(
                onClick = { createRoom() },
                enabled = !loading,
                modifier = Modifier.fillMaxWidth().height(55.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = pink)
            ) {
                Text("Buat Room Baru ❤️", fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(15.dp))

            OutlinedTextField(
                value = roomInput,
                onValueChange = {
                    roomInput = it.uppercase(Locale.ROOT).take(6)
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Kode Room Pasangan") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedLabelColor = pink,
                    unfocusedLabelColor = Color.LightGray,
                    focusedBorderColor = pink,
                    unfocusedBorderColor = Color.LightGray
                )
            )

            Spacer(Modifier.height(10.dp))

            Button(
                onClick = { joinRoom() },
                enabled = !loading,
                modifier = Modifier.fillMaxWidth().height(55.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = purple)
            ) {
                Text("Gabung Room 💜", fontWeight = FontWeight.Bold)
            }

            if (roomCode.isNotEmpty()) {
                Spacer(Modifier.height(20.dp))
                Text(
                    "KODE ROOM",
                    color = Color(0xFFFFC6DD),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    roomCode,
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    "Anggota: $roomMembers",
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }

            TextButton(
                onClick = {
                    auth.signOut()
                    user = null
                    roomCode = ""
                    roomMembers = ""
                    message = "Kamu sudah keluar."
                }
            ) {
                Text("Keluar dari akun", color = Color(0xFFFFC6DD))
            }
        }

        if (loading) {
            Spacer(Modifier.height(12.dp))
            CircularProgressIndicator(color = pink)
        }

        Spacer(Modifier.height(15.dp))
        Text(
            message,
            color = Color(0xFFFFD8E8),
            textAlign = TextAlign.Center,
            fontSize = 13.sp
        )
    }
}
