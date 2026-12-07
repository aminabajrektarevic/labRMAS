package ba.untz.attendance1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import ba.untz.attendance1.ui.theme.Attendance1Theme
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.graphics.Color
import android.content.res.Configuration
import androidx.compose.material3.Surface
import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import kotlin.math.roundToInt
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage

enum class StatusKind(val label: String) {
    ON_TIME("On time"),
    LATE("Late"),
    ABSENT("Absent")
}
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("Lab6", "Activity onCreate")
        enableEdgeToEdge()
        setContent {
            Attendance1Theme {

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavigation(modifier =
                        Modifier.padding(innerPadding))

                }
            }
        }

    }
    //u logcatu bez INTERNET dopustenja nece se nista desiti aplikacija se ne pokrene
    override fun onStart() {
        super.onStart()
        Log.d("Lab6", "Activity onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d("Lab6", "Activity onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d("Lab6", "Activity onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d("Lab6", "Activity onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("Lab6", "Activity onDestroy")
    }
}




@Composable
fun ProfessorRoute(lectureId: String, modifier: Modifier = Modifier) {
    val viewModel: LectureViewModel = viewModel { LectureViewModel(lectureId) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ProfessorScreen(
        state = state,
        onOpen = { viewModel.openWindow(it) },
        onQueryChange = {viewModel.setQuery(it)},
        onOnlyLateChange = {viewModel.setOnlyLate(it)},
        onSave = {viewModel.addCheckIn(it)},
        modifier = modifier
    )
}

@Composable
fun ProfessorScreen(
    state: LectureUiState,
    onOpen: (Window) -> Unit,
    onQueryChange: (String) -> Unit,
    onOnlyLateChange: (Boolean) -> Unit,
    onSave: (CheckIn) -> Unit,
    modifier: Modifier = Modifier)
{

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "${state.lecture.id} · ${state.lecture.title}",
            style = MaterialTheme.typography.titleLarge
        )
        WindowsControl(
            openWindow = state.openWindow,
            onOpen = onOpen
        )
        if (state.openWindow==null){
            Text(
                text = "open a window to see check-ins",
                modifier = Modifier.padding(16.dp)
            )
        }else {
            val windowCheckIns = state.checkIns.filter { it.window == state.openWindow }
            val filteredCheckIns =
                windowCheckIns.filter { checkIn ->
                    val matchesQuery = checkIn.student.name.contains(state.query, ignoreCase = true)
                    val matchesLate = !state.onlyLate || checkIn.status is CheckInStatus.Late
                    matchesQuery && matchesLate }

            AttendanceSummary(checkIns = state.checkIns.filter { it.window == state.openWindow })
            SearchField(
                query = state.query,
                onQueryChange = onQueryChange
            )
            LateOnlySwitch(
                onlyLate = state.onlyLate,
                onOnlyLateChange = onOnlyLateChange
            )
            if (filteredCheckIns.isEmpty()){
                Text(
                    text = "No check-ins match the filter",
                    modifier = Modifier.padding(16.dp)
                )
            }else{
                filteredCheckIns.forEach { checkIn ->
                    CheckInCard(
                        checkIn = checkIn,
                        allCheckIns = state.checkIns
                    )
                }
            }
            ManualCheckInForm(
                window = state.openWindow!!,
                existing = state.checkIns,
                onSave = onSave
            )
        }

    }
}

@Composable
fun StudentsRoute(modifier: Modifier= Modifier){
    val viewModel: StudentsViewModel = viewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    StudentsScreen(
        state = state,
        onRetry = { viewModel.load() },
        modifier = modifier
    )
}

@Composable
fun StudentsScreen(
    state: StudentsUiState,
    onRetry: () -> Unit,
    modifier: Modifier= Modifier
){
    when (state) {
        is StudentsUiState.Loading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is StudentsUiState.Error -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = state.greska,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = onRetry) {
                        Text(text = "Try again")
                    }
                }
            }
        }

        is StudentsUiState.Success -> {
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        text = "Students (${state.list.size})",
                        style = MaterialTheme.typography.titleLarge
                    )
                }

                items(
                    items = state.list,
                    key = { it.id }
                ) { student ->
                    StudentRow(student = student)
                }
            }
        }
    }
}

@Composable
fun StudentRow(student: StudentDto,
               modifier: Modifier = Modifier)
{
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = student.photoUrl,
                contentDescription = student.name,
                placeholder = ColorPainter(Color.LightGray),
                error = ColorPainter(Color(0xFFE57373)),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = student.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${student.index} · year ${student.year}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun StudentsScreenLoadingPreview() {
    StudentsScreen(
        state = StudentsUiState.Loading,
        onRetry = {}
    )
}

@Preview(showBackground = true)
@Composable
fun StudentsScreenErrorPreview() {
    StudentsScreen(
        state = StudentsUiState.Error("No internet or the server is not responding."),
        onRetry = {}
    )
}

@Preview(showBackground = true)
@Composable
fun StudentsScreenSuccessPreview() {
    StudentsScreen(
        state = StudentsUiState.Success(
            list = listOf(
                StudentDto(
                    id = 1,
                    name = "Amina Hodžić",
                    index = "IB21001",
                    year = 3,
                    photoUrl = ""
                ),
                StudentDto(
                    id = 2,
                    name = "Tarik Kovačević",
                    index = "IB21002",
                    year = 3,
                    photoUrl = ""
                )
            )
        ),
        onRetry = {}
    )
}

@Composable
fun StatusPicker(
    selected: StatusKind,
    onSelect: (StatusKind) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        StatusKind.entries.forEach { kind ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(kind) }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = (kind == selected),
                    onClick = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = kind.label)
            }
        }
    }
}

@Composable
fun LateMinutesSlider(
    minutes: Int,
    onMinutesChange: (Int) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = if (enabled) "Late: $minutes min" else "Late: –",
            style = MaterialTheme.typography.bodyMedium
        )

        Slider(
            value = minutes.toFloat(),
            onValueChange = { onMinutesChange(it.roundToInt()) },
            valueRange = 5f..60f,
            steps = 10,
            enabled = enabled
        )
    }
}
@Composable
fun LateOnlySwitch(onlyLate: Boolean,onOnlyLateChange: (Boolean) -> Unit, modifier: Modifier = Modifier){
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onOnlyLateChange(!onlyLate) }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = "Only late")
        Switch(
            checked = onlyLate,
            onCheckedChange = null
        )
    }
}
@Composable
fun SearchField(query: String, onQueryChange: (String)-> Unit, modifier: Modifier = Modifier){
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        label = { Text("Search student")},
        placeholder = {Text("e.g. Amir")},
        singleLine = true,
        modifier = modifier.fillMaxWidth()
    )
}



@Composable
fun ManualCheckInForm(
    window: Window,
    existing: List<CheckIn>,
    onSave: (CheckIn) -> Unit,
    modifier: Modifier = Modifier
) {
    var index by rememberSaveable { mutableStateOf("") }
    var fullName by rememberSaveable { mutableStateOf("") }
    var statusKind by rememberSaveable { mutableStateOf(StatusKind.ON_TIME) }
    var lateMinutes by rememberSaveable { mutableStateOf(5) }
    var confirmed by rememberSaveable { mutableStateOf(false) }

    val isIndexValid = Regex("IB\\d{3}").matches(index)
    val isIndexError = index.isNotEmpty() && !isIndexValid
    val isNameValid = fullName.trim().contains(" ")
    val isNameError = fullName.isNotEmpty() && !isNameValid
    val isFormValid = isIndexValid && isNameValid && confirmed

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Manual check-in · ${window.label}",
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedTextField(
            value = index,
            onValueChange = { index = it.uppercase() },
            label = { Text("Index") },
            singleLine = true,
            isError = isIndexError,
            supportingText = if (isIndexError) {
                { Text("Format: IB + 3 digits") }
            } else {
                null
            },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it },
            label = { Text("First and last name") },
            singleLine = true,
            isError = isNameError,
            modifier = Modifier.fillMaxWidth()
        )

        StatusPicker(
            selected = statusKind,
            onSelect = { statusKind = it }
        )

        LateMinutesSlider(
            minutes = lateMinutes,
            onMinutesChange = { lateMinutes = it },
            enabled = statusKind == StatusKind.LATE
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = confirmed,
                    role = Role.Checkbox,
                    onValueChange = { confirmed = it }
                )
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = confirmed,
                onCheckedChange = null
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Confirmed in person")
        }

        Button(
            onClick = {
                val calculatedMinutes = when (statusKind) {
                    StatusKind.ON_TIME -> window.startMinutes()
                    StatusKind.LATE -> window.startMinutes() + lateMinutes
                    StatusKind.ABSENT -> 0
                }

                val newCheckIn = CheckIn(
                    student = Student(
                        id = index.trim(),
                        name = fullName.trim()
                    ),
                    window = window,
                    status = statusKind.toStatus(lateMinutes),
                    minutes = calculatedMinutes
                )
                onSave(newCheckIn)

                // Vraćanje forme na početno stanje
                index = ""
                fullName = ""
                statusKind = StatusKind.ON_TIME
                lateMinutes = 5
                confirmed = false
            },
            enabled = isFormValid,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Add check-in")
        }
    }
}
fun Window.startMinutes(): Int = when (this) {
    Window.START -> 8 * 60        // 08:00 -> 480
    Window.MIDDLE -> 10 * 60      // 10:00 -> 600
    Window.END -> 11 * 60 + 30    // 11:30 -> 690
}

fun StatusKind.toStatus(lateMinutes: Int): CheckInStatus = when (this) {
    StatusKind.ON_TIME -> CheckInStatus.OnTime
    StatusKind.LATE -> CheckInStatus.Late(lateMinutes)
    StatusKind.ABSENT -> CheckInStatus.Absent
}





@Composable
fun StatusBadge(
    status: CheckInStatus,
    modifier: Modifier = Modifier
) {
    Text(
        text = status.label(),
        color = status.color(),
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    )
}

@Composable
fun AttendanceSummary(checkIns: List<CheckIn>, modifier: Modifier=Modifier){
    var navrijeme = checkIns.count{it -> it.status == CheckInStatus.OnTime}
    var kasno = checkIns.count{it -> it.status is CheckInStatus.Late}
    var odsutni = checkIns.count{it -> it.status == CheckInStatus.Absent}
    Column(modifier = modifier.padding(16.dp)) {
        Text(text = "On time: $navrijeme Late: $kasno Absent: $odsutni")
    }
}

@Composable
fun Avatar(initials: String, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary)
    ) {
        Text(
            text = initials,
            color = MaterialTheme.colorScheme.onPrimary
        )
    }
}

@Composable
fun CheckInRow(
    checkIn: CheckIn,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Box {
            Avatar(initials = checkIn.student.initials())

            if (checkIn.status is CheckInStatus.Late) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.error)
                        .align(Alignment.BottomEnd)
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = checkIn.student.name,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            StatusBadge(status = checkIn.status)
        }

        Text(
            text = checkIn.timeText(),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}



@Composable
fun CheckInStatus.color(): Color = when(this) {
        CheckInStatus.OnTime -> MaterialTheme.colorScheme.primary
        CheckInStatus.Absent -> MaterialTheme.colorScheme.outline
        is CheckInStatus.Late -> MaterialTheme.colorScheme.error
    }

@Composable
fun WindowsControl(openWindow: Window?, onOpen:(Window)->Unit, modifier: Modifier= Modifier){

    Column(modifier = modifier.padding(16.dp)) {
        Text(
            text = "Open: ${openWindow?.label ?: "none"}",
            style =MaterialTheme.typography.titleMedium )

        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Window.entries.forEach { w ->
                Button(
                    onClick = {
                        onOpen(w)
                        Log.d("RMAS", "now: ${w.label}")
                    },
                    enabled = openWindow != w
                ) {
                    Text(text = w.label)
                }
            }
        }
    }
}

@Composable
fun CheckInCard(checkIn: CheckIn, modifier: Modifier= Modifier, allCheckIns: List<CheckIn>){
    var expaneded by remember { mutableStateOf(false) }
    Card(
        modifier = modifier.fillMaxWidth().clickable{expaneded=!expaneded}
    ) {
        Column{
            CheckInRow(checkIn = checkIn)
            if (expaneded) {
                val studentCheckIns = allCheckIns.filter { it.student == checkIn.student }


                Column(
                    modifier = Modifier.padding(start = 64.dp, end = 16.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    studentCheckIns.forEach { item ->
                        Text(
                            text = "${item.window.label}: ${item.status.label()}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }


    }
}
@Preview
@Composable
fun ProfessorScreenClosedPreview() {
    ProfessorScreen(
        state = LectureUiState(
            lecture = sampleLectures.first(),
            openWindow = null,
            checkIns = sampleCheckIns
        ),
        onOpen = {},
        onQueryChange = {},
        onOnlyLateChange = {},
        onSave = {}
    )
}
@Preview(showBackground = true)
@Composable
fun ProfessorScreenClosedPreview2() {
    ProfessorScreen(
        state = LectureUiState(
            lecture = sampleLectures.first(),
            openWindow = Window.MIDDLE,
            checkIns = sampleCheckIns,
            onlyLate = true
        ),
        onOpen = {},
        onQueryChange = {},
        onOnlyLateChange = {},
        onSave = {}
    )
}
@Preview(showBackground = true)
@Composable
fun SearchFieldPreview() {
    Attendance1Theme {
        SearchField(
            query = "ami",
            onQueryChange = {}
        )
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun CheckInRowPreview() {
    Attendance1Theme {
        Surface {
            CheckInRow(checkIn = sampleCheckIns[0])
        }
    }
}
@Preview(name = "Only late - Off", showBackground = true)
@Composable
fun LateOnlySwitchOffPreview() {
    Attendance1Theme {
        LateOnlySwitch(
            onlyLate = false,
            onOnlyLateChange = {}
        )
    }
}

@Preview(name = "Only late - On", showBackground = true)
@Composable
fun LateOnlySwitchOnPreview() {
    Attendance1Theme {
        LateOnlySwitch(
            onlyLate = true,
            onOnlyLateChange = {}
        )
    }
}
@Preview(showBackground = true)
@Composable
fun StatusPickerPreview() {
    Attendance1Theme {
        StatusPicker(
            selected = StatusKind.LATE,
            onSelect = {}
        )
    }
}
@Preview(name = "Late Slider - Enabled", showBackground = true)
@Composable
fun LateMinutesSliderEnabledPreview() {
    Attendance1Theme {
        LateMinutesSlider(
            minutes = 15,
            onMinutesChange = {},
            enabled = true
        )
    }
}

@Preview(name = "Late Slider - Disabled", showBackground = true)
@Composable
fun LateMinutesSliderDisabledPreview() {
    Attendance1Theme {
        LateMinutesSlider(
            minutes = 15,
            onMinutesChange = {},
            enabled = false
        )
    }
}
//@Preview
//@Composable
//fun AttendanceSummaryPreview(){
//    AttendanceSummary(checkIns = sampleCheckIns.filter{it.window == Window.MIDDLE})
//}
////za window = middle, rezultat je  4 2 0
//@Preview(name = "On time", showBackground = true)
//@Composable
//fun CheckInCardOnTimePreview() {
//    CheckInCard(checkIn = sampleCheckIns[0])
//}
//
//@Preview(name = "Late", showBackground = true)
//@Composable
//fun CheckInCardLatePreview() {
//    CheckInCard(checkIn = sampleCheckIns[1])
//}
//
//@Preview(name = "Absent", showBackground = true)
//@Composable
//fun CheckInCardAbsentPreview() {
//    CheckInCard(checkIn = sampleCheckIns[4])
//}

