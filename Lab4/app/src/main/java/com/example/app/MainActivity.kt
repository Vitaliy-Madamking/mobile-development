package com.example.app

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Окна приложения из ЛР 2–3. */
enum class Screen { WELCOME, REGISTER, MENU, PROFILE, SETTINGS, USERS }

/** Данные из формы регистрации. */
data class User(val login: String, val fio: String, val birth: String, val gender: String, val avatar: Int)

val AVATARS = listOf(R.drawable.avatar_1, R.drawable.avatar_2, R.drawable.avatar_3)
const val TAG = "Lab4"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { App(onExit = { finish() }) }
    }
}

@Composable
fun App(onExit: () -> Unit = {}) {
    var screen by rememberSaveable { mutableStateOf(Screen.WELCOME) }
    var night by rememberSaveable { mutableStateOf(false) }
    var user by remember { mutableStateOf<User?>(null) }
    val users = remember { mutableStateListOf("Иванов Иван", "Петрова Анна") }

    MaterialTheme(colorScheme = if (night) darkColorScheme() else lightColorScheme()) {
        Surface(Modifier.fillMaxSize()) {
            when (screen) {
                Screen.WELCOME -> WelcomeScreen(
                    onSignIn = { screen = Screen.MENU },
                    onSignUp = { screen = Screen.REGISTER },
                    onExit = onExit
                )
                Screen.REGISTER -> RegisterScreen(
                    onRegister = { u ->
                        user = u
                        users.add(u.fio.ifBlank { u.login })
                        screen = Screen.WELCOME
                    },
                    onBack = { screen = Screen.WELCOME }
                )
                Screen.MENU -> MenuScreen(onOpen = { screen = it }, onExit = { screen = Screen.WELCOME })
                Screen.PROFILE -> ProfileScreen(user, onBack = { screen = Screen.MENU })
                Screen.SETTINGS -> SettingsScreen(night, onNight = { night = it }, onBack = { screen = Screen.MENU })
                Screen.USERS -> UsersScreen(users, onBack = { screen = Screen.MENU })
            }
        }
    }
}

/** Общая «рамка» окна: заголовок + содержимое по центру. */
@Composable
fun Page(title: String, scroll: Boolean = true, content: @Composable ColumnScope.() -> Unit) {
    val base = Modifier.fillMaxSize().systemBarsPadding().imePadding()
    Column(
        modifier = (if (scroll) base.verticalScroll(rememberScrollState()) else base).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, fontSize = 26.sp, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        content()
    }
}

@Composable
fun WideButton(text: String, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth()) { Text(text) }
}

@Composable
fun WelcomeScreen(onSignIn: () -> Unit, onSignUp: () -> Unit, onExit: () -> Unit) {
    var login by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    Page(stringResource(R.string.welcome_title)) {
        Image(painterResource(R.drawable.logo), null, Modifier.size(120.dp))
        OutlinedTextField(login, { login = it }, label = { Text(stringResource(R.string.login)) }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(
            password, { password = it }, label = { Text(stringResource(R.string.password)) },
            visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth()
        )
        WideButton(stringResource(R.string.sign_in)) { Log.i(TAG, "Вход: $login"); onSignIn() }
        WideButton(stringResource(R.string.sign_up), onSignUp)
        WideButton(stringResource(R.string.exit), onExit)
    }
}

@Composable
fun RegisterScreen(onRegister: (User) -> Unit, onBack: () -> Unit) {
    var avatar by rememberSaveable { mutableStateOf(0) }
    var login by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var fio by rememberSaveable { mutableStateOf("") }
    var birth by rememberSaveable { mutableStateOf("") }
    var male by rememberSaveable { mutableStateOf(true) }

    Page(stringResource(R.string.sign_up)) {
        Image(
            painterResource(AVATARS[avatar]), null,
            Modifier.size(96.dp).clickable { avatar = (avatar + 1) % AVATARS.size }
        )
        Text(stringResource(R.string.avatar_hint), fontSize = 12.sp)
        OutlinedTextField(login, { login = it }, label = { Text(stringResource(R.string.login)) }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(
            password, { password = it }, label = { Text(stringResource(R.string.password)) },
            visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(fio, { fio = it }, label = { Text(stringResource(R.string.fio)) }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(
            birth, { birth = it }, label = { Text(stringResource(R.string.birth)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth()
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.gender))
            RadioButton(male, { male = true })
            Text(stringResource(R.string.male), Modifier.clickable { male = true })
            RadioButton(!male, { male = false })
            Text(stringResource(R.string.female), Modifier.clickable { male = false })
        }
        val genderText = stringResource(if (male) R.string.male else R.string.female)
        WideButton(stringResource(R.string.do_register)) {
            Log.i(TAG, "Регистрация: $login")
            onRegister(User(login, fio, birth, genderText, avatar))
        }
        TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
    }
}

@Composable
fun MenuScreen(onOpen: (Screen) -> Unit, onExit: () -> Unit) {
    val context = LocalContext.current
    Page(stringResource(R.string.menu_title)) {
        WideButton(stringResource(R.string.start)) { Log.i(TAG, "Нажата «Старт»") }
        WideButton(stringResource(R.string.profile)) { onOpen(Screen.PROFILE) }
        WideButton(stringResource(R.string.settings)) { onOpen(Screen.SETTINGS) }
        WideButton(stringResource(R.string.users)) { onOpen(Screen.USERS) }
        WideButton(stringResource(R.string.report)) {
            val mail = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:support@example.com"))
            try { context.startActivity(mail) } catch (e: ActivityNotFoundException) {
                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:+70000000000")))
            }
        }
        WideButton(stringResource(R.string.exit), onExit)
    }
}

@Composable
fun ProfileScreen(user: User?, onBack: () -> Unit) {
    Page(stringResource(R.string.profile)) {
        if (user == null) {
            Text(stringResource(R.string.no_profile))
        } else {
            Image(painterResource(AVATARS[user.avatar]), null, Modifier.size(96.dp))
            Text(stringResource(R.string.profile_text, user.login, user.fio, user.birth, user.gender), fontSize = 18.sp)
        }
        TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
    }
}

@Composable
fun SettingsScreen(night: Boolean, onNight: (Boolean) -> Unit, onBack: () -> Unit) {
    Page(stringResource(R.string.settings)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.night_mode), Modifier.weight(1f), fontSize = 18.sp)
            Switch(night, onNight)
        }
        TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
    }
}

@Composable
fun UsersScreen(users: MutableList<String>, onBack: () -> Unit) {
    val newName = stringResource(R.string.user_n, users.size + 1)
    Page(stringResource(R.string.users), scroll = false) {
        LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
            items(users) { name -> Text(name, fontSize = 20.sp, modifier = Modifier.padding(12.dp)) }
        }
        WideButton(stringResource(R.string.add)) { users.add(newName); Log.i(TAG, "Добавлен: $newName") }
        TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
    }
}

@Preview(showSystemUi = true)
@Composable
fun AppPreview() = App()
