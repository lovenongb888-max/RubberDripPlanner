package com.rubber.dripplanner

import android.os.Bundle
import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import androidx.compose.ui.platform.LocalContext
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import com.rubber.dripplanner.calculation.IrrigationCalculator
import com.rubber.dripplanner.calculation.PumpCurve
import kotlin.math.ceil
import kotlin.math.*

private val Forest = Color(0xFF176B45)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = lightColorScheme(primary = Forest)) { PlannerApp() } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlannerApp() {
    var tab by remember { mutableIntStateOf(0) }
    val tabs = listOf("ภาพรวม", "คำนวณน้ำ", "สำรวจพื้นที่", "แบบท่อ")
    Scaffold(
        containerColor = Color(0xFFF3F7F4),
        topBar = {
            TopAppBar(
                title = {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.Forest, contentDescription = null, tint = Forest)
                        Column {
                            Text("Rubber Drip Planner", style = MaterialTheme.typography.titleMedium)
                            Text("วางแผนสวนยาง • จัดการระบบน้ำ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF3F7F4))
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                tabs.forEachIndexed { index, title ->
                    NavigationBarItem(selected = tab == index, onClick = { tab = index },
                        icon = { Icon(
                            when(index) { 0 -> Icons.Default.Dashboard; 1 -> Icons.Default.WaterDrop
                                2 -> Icons.Default.Map; else -> Icons.Default.AccountTree },
                            contentDescription = title) }, label = { Text(title) })
                }
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            when(tab) {
                0 -> OverviewScreen(onNavigate = { tab = it })
                1 -> FlowScreen()
                2 -> SurveyScreen()
                else -> PipeScreen()
            }
            Text("DEV • Rubber Drip Planner", modifier = Modifier.fillMaxWidth(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun OverviewScreen(onNavigate: (Int) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF176B45)),
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("ระบบจัดการสวนยางพารา", color = Color.White, style = MaterialTheme.typography.headlineSmall)
            Text("ออกแบบพื้นที่ • คำนวณน้ำ • วางแนวท่อ", color = Color(0xFFD7F2E1))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.WaterDrop, contentDescription = null, tint = Color(0xFF8DE0FF))
                Text("วางแผนระบบน้ำให้เหมาะกับพื้นที่จริง", color = Color.White)
            }
            Button(onClick = { onNavigate(2) }, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Forest)) {
                Icon(Icons.Default.GpsFixed, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("เริ่มสำรวจพื้นที่")
            }
        }
    }

    Text("ข้อมูลโครงการ", style = MaterialTheme.typography.titleLarge)
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        MetricCard("พื้นที่ตั้งต้น", "25", "ไร่", Icons.Default.Landscape, Modifier.weight(1f))
        MetricCard("จำนวนต้น", "ประมาณ 1,905", "ต้น", Icons.Default.Forest, Modifier.weight(1f))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        MetricCard("ระยะปลูก", "7 × 3", "เมตร", Icons.Default.Straighten, Modifier.weight(1f))
        MetricCard("หัวน้ำหยด", "1,905", "หัว (ประมาณ)", Icons.Default.WaterDrop, Modifier.weight(1f))
    }

    Text("เมนูหลัก", style = MaterialTheme.typography.titleLarge)
    DashboardMenuCard("คำนวณความต้องการน้ำ", "คำนวณอัตราน้ำ จำนวนแถว และประเมินปั๊ม", Icons.Default.Calculate) { onNavigate(1) }
    DashboardMenuCard("สำรวจพื้นที่ด้วย GPS", "เก็บหมุดแนวเขต บ่อ ถังพัก และจุดเริ่มท่อเมน", Icons.Default.Map) { onNavigate(2) }
    DashboardMenuCard("ออกแบบระบบท่อ", "ดูผังการจ่ายน้ำ อุปกรณ์ และการแบ่งโซน", Icons.Default.AccountTree) { onNavigate(3) }

    FormSection("ข้อมูลอุปกรณ์ที่ทราบ") {
        Text("ปั๊ม LEBENFO 4BT12.5/105-192/1500")
        Text("กำลัง 1,500 W • ท่อออก 2 นิ้ว • ติดตั้งลึก 36 ม.")
        Text("ความลึกบ่อ 55 ม. • แผงโซลาร์ 1,500 W")
        Text("ข้อมูลระดับน้ำขณะสูบและระดับพื้นที่ยังต้องสำรวจ")
    }
    FormSection("รูปแบบการจ่ายน้ำ") {
        Text("A  สูบจากบ่อเข้าระบบน้ำหยดโดยตรง")
        Text("B  สูบขึ้นถังพัก แล้วใช้ปั๊มจ่ายแยก")
        Text("ต้องตรวจแรงดันและอัตราการไหลทั้งต้นสายและปลายสายก่อนใช้งานจริง")
    }
}

@Composable
fun MetricCard(title: String, value: String, unit: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Icon(icon, contentDescription = null, tint = Forest)
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleMedium, color = Forest)
            Text(unit, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun DashboardMenuCard(title: String, detail: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Card(onClick = onClick, colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Surface(shape = MaterialTheme.shapes.large, color = Color(0xFFE5F3E9)) {
                Icon(icon, contentDescription = null, modifier = Modifier.padding(12.dp), tint = Forest)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Forest)
        }
    }
}

@Composable
fun FlowScreen() {
    var area by remember { mutableStateOf("25") }
    var spacing by remember { mutableStateOf("7 x 3") }
    var treeCount by remember { mutableStateOf("1905") }
    var treesPerRow by remember { mutableStateOf("67") }
    var rowsOpen by remember { mutableStateOf("10") }
    var emitter by remember { mutableStateOf("4") }
    var hours by remember { mutableStateOf("4") }

    var pumpModel by remember { mutableStateOf("LEBENFO 4BT12.5/105-192/1500") }
    var pumpPower by remember { mutableStateOf("1500") }
    var pumpInstallDepth by remember { mutableStateOf("36") }
    var dynamicLevel by remember { mutableStateOf("") }
    var sourceDepth by remember { mutableStateOf("55") }
    var outletSize by remember { mutableStateOf("2") }
    var otherLift by remember { mutableStateOf("") }
    var emitterPressure by remember { mutableStateOf("10") }
    var frictionLoss by remember { mutableStateOf("") }

    var powerType by remember { mutableStateOf("โซลาร์") }
    var solarWatts by remember { mutableStateOf("1500") }
    var controller by remember { mutableStateOf("") }
    var voltage by remember { mutableStateOf("") }
    var waterSource by remember { mutableStateOf("บ่อบาดาล") }
    var deliveryMode by remember { mutableStateOf("สูบตรงเข้าระบบ") }
    var tankVolume by remember { mutableStateOf("") }
    var tankHeight by remember { mutableStateOf("") }

    val demand = (rowsOpen.toDoubleOrNull() ?: 0.0) *
        (treesPerRow.toDoubleOrNull() ?: 0.0) * (emitter.toDoubleOrNull() ?: 0.0) / 60.0
    val dailyLitres = (treeCount.toDoubleOrNull() ?: 0.0) *
        (emitter.toDoubleOrNull() ?: 0.0) * (hours.toDoubleOrNull() ?: 0.0)
    val dynamic = dynamicLevel.toDoubleOrNull()
    val lift = otherLift.toDoubleOrNull()
    val pressure = emitterPressure.toDoubleOrNull()
    val friction = frictionLoss.toDoubleOrNull()
    val totalHead = if (dynamic != null && lift != null && pressure != null && friction != null)
        dynamic + lift + pressure + friction else null
    val pumpFlow = totalHead?.takeIf { it in 1.0..105.0 }?.let { if (pumpModel.startsWith("LEBENFO")) PumpCurve.interpolate(it) else null }

    Text("คำนวณระบบสูบน้ำและน้ำหยด", style = MaterialTheme.typography.titleLarge)
    Text("กรอกข้อมูลจากป้ายอุปกรณ์และค่าที่วัดหน้างาน ระบบจะแยกค่าที่ทราบกับค่าที่ยังต้องสำรวจ")

    FormSection("1. ข้อมูลสวนและการใช้น้ำ") {
        NumberField("พื้นที่สวน (ไร่)", area) { area = it }
        NumberField("ระยะปลูก (เมตร)", spacing) { spacing = it }
        NumberField("จำนวนต้นทั้งหมด (ต้น)", treeCount) { treeCount = it }
        NumberField("จำนวนต้นต่อแถว (ต้น)", treesPerRow) { treesPerRow = it }
        NumberField("จำนวนแถวที่เปิดพร้อมกัน (แถว)", rowsOpen) { rowsOpen = it }
        NumberField("อัตราจ่ายหัวน้ำหยด (ลิตร/ชั่วโมง/หัว)", emitter) { emitter = it }
        NumberField("เวลาให้น้ำต่อวัน (ชั่วโมง)", hours) { hours = it }
    }

    FormSection("2. รายละเอียดปั๊มน้ำ") {
        Text("รุ่นปั๊ม")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = pumpModel.startsWith("LEBENFO"), onClick = { pumpModel = "LEBENFO 4BT12.5/105-192/1500" }, label = { Text("LEBENFO รุ่นเดิม") })
            FilterChip(selected = pumpModel == "ปั๊มรุ่นอื่น", onClick = { pumpModel = "ปั๊มรุ่นอื่น" }, label = { Text("ปั๊มรุ่นอื่น") })
        }
        NumberField("กำลังปั๊มตามป้าย (วัตต์)", pumpPower) { pumpPower = it }
        NumberField("ความลึกที่ติดตั้งปั๊มจากปากบ่อ (เมตร)", pumpInstallDepth) { pumpInstallDepth = it }
        NumberField("ระดับน้ำขณะสูบจากปากบ่อ (เมตร) *", dynamicLevel) { dynamicLevel = it }
        NumberField("ความลึกบ่อ (เมตร)", sourceDepth) { sourceDepth = it }
        NumberField("ขนาดท่อออกปั๊ม (นิ้ว)", outletSize) { outletSize = it }
        Text("รุ่นเดิมมีกราฟสมรรถนะจากป้ายอยู่ในแอป ส่วนปั๊มรุ่นอื่นยังต้องเพิ่มกราฟ Q-H ของรุ่นนั้นก่อนคำนวณ")
    }

    FormSection("3. แหล่งจ่ายไฟ") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("โซลาร์", "ไฟบ้าน", "โซลาร์ + ไฟบ้าน").forEach { option ->
                FilterChip(selected = powerType == option, onClick = { powerType = option }, label = { Text(option) })
            }
        }
        NumberField("กำลังแผงโซลาร์รวม (วัตต์)", solarWatts) { solarWatts = it }
        NumberField("แรงดันไฟฟ้าตามป้าย/ระบบ (โวลต์)", voltage) { voltage = it }
        NumberField("รุ่นหรือรายละเอียด Controller / Inverter", controller) { controller = it }
    }

    FormSection("4. แหล่งน้ำและรูปแบบจ่ายน้ำ") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("บ่อบาดาล", "สระ/คลอง", "ถังเก็บน้ำ").forEach { option ->
                FilterChip(selected = waterSource == option, onClick = { waterSource = option }, label = { Text(option) })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("สูบตรงเข้าระบบ", "สูบขึ้นถังพัก").forEach { option ->
                FilterChip(selected = deliveryMode == option, onClick = { deliveryMode = option }, label = { Text(option) })
            }
        }
        if (deliveryMode == "สูบขึ้นถังพัก") {
            NumberField("ความจุถังพัก (ลิตร)", tankVolume) { tankVolume = it }
            NumberField("ความสูงระดับน้ำในถังเหนือพื้นที่ (เมตร)", tankHeight) { tankHeight = it }
            Text("ถังตั้งพื้นไม่สร้างแรงดันเอง หากแรงโน้มถ่วงไม่พอ ต้องมีปั๊มจ่ายแยก")
        }
    }

    FormSection("5. ระดับพื้นที่และการสูญเสียแรงดัน") {
        NumberField("ความสูงปลายทางเทียบปากบ่อ (เมตร) *", otherLift) { otherLift = it }
        NumberField("แรงดันที่หัวน้ำหยดต้องการ (เมตรน้ำ) *", emitterPressure) { emitterPressure = it }
        NumberField("แรงเสียดทานรวมในท่อ/กรอง/วาล์ว (เมตร) *", frictionLoss) { frictionLoss = it }
        Text("* ต้องกรอกจากการวัดหรือข้อมูลผู้ผลิต ห้ามใช้ความลึกติดตั้งปั๊มแทนระดับน้ำขณะสูบ")
    }

    FormSection("ผลประเมินเบื้องต้น") {
        Text("ความต้องการน้ำของแถวที่เปิด: %.1f ลิตร/นาที".format(demand))
        Text("ปริมาณน้ำต่อวันตามค่าที่กรอก: %.0f ลิตร/วัน".format(dailyLitres))
        if (totalHead == null) {
            Text("ยังคำนวณอัตราน้ำจากกราฟปั๊มไม่ได้: กรุณากรอกระดับน้ำขณะสูบ ความสูงปลายทาง แรงดันหัวน้ำหยด และการสูญเสียในระบบ")
        } else {
            Text("Head รวมที่ใช้ประเมิน: %.1f เมตร".format(totalHead))
            if (pumpModel.startsWith("LEBENFO") && pumpFlow != null) {
                Text("อัตราน้ำจากกราฟป้ายปั๊ม ณ Head นี้: %.1f ลิตร/นาที".format(pumpFlow))
                Text("ความต้องการเทียบกราฟปั๊ม: %.1f%%".format(if (pumpFlow > 0) demand / pumpFlow * 100 else 0.0))
                Text(if (demand <= pumpFlow) "ปริมาณน้ำตามกราฟเบื้องต้นไม่เกินค่าที่อ่านได้" else "ความต้องการสูงกว่าค่ากราฟปั๊ม: ลดจำนวนแถวหรือแบ่งโซน")
            } else if (pumpModel.startsWith("LEBENFO")) {
                Text("Head อยู่นอกช่วงกราฟปั๊มที่มี (1–105 เมตร) จึงไม่ประมาณอัตราน้ำ")
            } else {
                Text("ยังไม่มีกราฟสมรรถนะของปั๊มรุ่นนี้ จึงไม่แสดงผลอัตราน้ำที่คาดเดา")
            }
        }
        val watts = pumpPower.toDoubleOrNull()
        val solar = solarWatts.toDoubleOrNull()
        if (powerType != "ไฟบ้าน" && watts != null && solar != null) {
            Text(if (solar >= watts) "กำลังแผงที่กรอกไม่น้อยกว่ากำลังปั๊มตามตัวเลขวัตต์ แต่ยังต้องตรวจ Controller, แรงดัน กระแส และกำลังจริง" else "กำลังแผงที่กรอกต่ำกว่ากำลังปั๊มตามตัวเลขวัตต์ มีความเสี่ยงจ่ายไฟไม่พอ")
        }
        Text("ผลนี้เป็นการคัดกรองเบื้องต้น ไม่ใช่การรับรองจุดทำงานจริง ต้องตรวจกราฟปั๊มร่วมกับ System Curve และวัดแรงดัน/อัตราน้ำต้น-ปลายสายก่อนติดตั้ง")
    }

    Text("ข้อมูลที่ทราบจากโครงการ", style = MaterialTheme.typography.titleMedium)
    Text("LEBENFO 1,500 W • ท่อออก 2 นิ้ว • ปั๊มติดตั้งลึก 36 ม. • บ่อลึก 55 ม. • แผงโซลาร์ 1,500 W")
    Text("ระดับน้ำขณะสูบและ Head รวมยังไม่ทราบ จึงไม่ใช้ 36 หรือ 55 เมตรแทน Head จริง")
}

@Composable
fun FormSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        })
    }
}

data class SurveyPoint(val lat: Double, val lon: Double, val kind: String, val label: String)

@Composable
fun SurveyScreen() {
    val context = LocalContext.current
    val fused = remember { LocationServices.getFusedLocationProviderClient(context) }
    var selectedTool by remember { mutableStateOf("แนวเขตสวน") }
    var points by remember { mutableStateOf(listOf(
        SurveyPoint(17.4729267, 101.9243667, "แนวเขตสวน", "หมุดเขต 1"),
        SurveyPoint(17.4726486, 101.9233806, "แนวเขตสวน", "หมุดเขต 2"),
        SurveyPoint(17.4717381, 101.9234067, "แนวเขตสวน", "หมุดเขต 3"),
        SurveyPoint(17.4715767, 101.9234832, "แนวเขตสวน", "หมุดเขต 4"),
        SurveyPoint(17.4713663, 101.9248427, "แนวเขตสวน", "หมุดเขต 5"),
        SurveyPoint(17.471365, 101.9248517, "แนวเขตสวน", "หมุดเขต 6"),
        SurveyPoint(17.4718727, 101.9250209, "แนวเขตสวน", "หมุดเขต 7"),
        SurveyPoint(17.47189, 101.9250267, "แนวเขตสวน", "หมุดเขต 8"),
        SurveyPoint(17.4719083, 101.92507, "แนวเขตสวน", "หมุดเขต 9"),
        SurveyPoint(17.4719083, 101.92507, "แนวเขตสวน", "หมุดเขต 10"),
        SurveyPoint(17.4712734, 101.9253195, "แนวเขตสวน", "หมุดเขต 11"),
        SurveyPoint(17.4712734, 101.9253195, "แนวเขตสวน", "หมุดเขต 12"),
        SurveyPoint(17.4712467, 101.92533, "แนวเขตสวน", "หมุดเขต 13"),
        SurveyPoint(17.4712785, 101.9257183, "แนวเขตสวน", "หมุดเขต 14"),
        SurveyPoint(17.4712785, 101.9257183, "แนวเขตสวน", "หมุดเขต 15"),
        SurveyPoint(17.4712446, 101.9262384, "แนวเขตสวน", "หมุดเขต 16"),
        SurveyPoint(17.4712587, 101.9262434, "แนวเขตสวน", "หมุดเขต 17"),
        SurveyPoint(17.471269, 101.9262397, "แนวเขตสวน", "หมุดเขต 18"),
        SurveyPoint(17.471269, 101.9262397, "แนวเขตสวน", "หมุดเขต 19"),
        SurveyPoint(17.4725477, 101.9258422, "แนวเขตสวน", "หมุดเขต 20"),
        SurveyPoint(17.47257, 101.925835, "แนวเขตสวน", "หมุดเขต 21"),
        SurveyPoint(17.47257, 101.925835, "แนวเขตสวน", "หมุดเขต 22"),
        SurveyPoint(17.4730067, 101.9255233, "แนวเขตสวน", "หมุดเขต 23"),
        SurveyPoint(17.4730083, 101.925515, "แนวเขตสวน", "หมุดเขต 24"),
        SurveyPoint(17.4730083, 101.925515, "แนวเขตสวน", "หมุดเขต 25"),
        SurveyPoint(17.4727749, 101.9242891, "แนวเขตสวน", "หมุดเขต 26"),
        SurveyPoint(17.4726803, 101.9243241, "บ่อบาดาล", "บ่อบาดาล"),
        SurveyPoint(17.4731823, 101.9244047, "ตำแหน่งปั๊ม", "ปั๊ม")
    )) }
    var status by remember { mutableStateOf("พร้อมสำรวจ — เปิด GPS และอนุญาตตำแหน่งเมื่อระบบถาม") }
    var busy by remember { mutableStateOf(false) }
    var closed by remember { mutableStateOf(false) }
    var areaSqm by remember { mutableStateOf<Double?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) status = "ได้รับอนุญาตตำแหน่งแล้ว กดบันทึกจุดอีกครั้ง"
        else status = "ไม่ได้รับอนุญาต GPS กรุณาเปิดสิทธิ์ตำแหน่งในการตั้งค่าแอป"
    }

    fun hasLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    fun addCurrentPoint() {
        if (!hasLocationPermission()) {
            permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
            return
        }
        busy = true
        status = "กำลังรับพิกัด GPS..."
        try {
            fused.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, CancellationTokenSource().token)
                .addOnSuccessListener { loc: Location? ->
                    busy = false
                    if (loc == null) {
                        status = "ยังรับพิกัดไม่ได้ ตรวจสอบว่าเปิด GPS และอยู่ในพื้นที่โล่ง"
                    } else {
                        val kind = selectedTool
                        val label = when(kind) {
                            "แนวเขตสวน" -> "หมุดเขต"
                            "บ่อบาดาล" -> "บ่อบาดาล"
                            "สระ/คลอง" -> "แหล่งน้ำ"
                            "ถังพัก" -> "ถังพัก"
                            "ตำแหน่งปั๊ม" -> "ปั๊ม"
                            "จุดเริ่มท่อเมน" -> "เริ่มท่อเมน"
                            else -> kind
                        }
                        points = points + SurveyPoint(loc.latitude, loc.longitude, kind, label)
                        if (kind != "แนวเขตสวน") status = "บันทึกตำแหน่ง $label แล้ว"
                        else status = "บันทึกหมุดแนวเขตลำดับ ${points.count { it.kind == "แนวเขตสวน" }} แล้ว"
                    }
                }.addOnFailureListener { e ->
                    busy = false
                    status = "อ่าน GPS ไม่สำเร็จ: ${e.localizedMessage ?: "กรุณาลองใหม่"}"
                }
        } catch (e: SecurityException) {
            busy = false
            status = "ไม่มีสิทธิ์เข้าถึงตำแหน่ง กรุณาอนุญาต GPS"
        }
    }

    // เก็บหมุดต้นฉบับทั้งหมดไว้ แต่ตัดเฉพาะจุดซ้ำติดกันในชุดคำนวณพื้นที่
    // ระยะ 5 ซม. ใช้ตรวจพิกัดซ้ำจากการนำเข้าหรือการกดบันทึกซ้ำ ไม่ตัดมุมที่อยู่ใกล้กันจริง
    fun cleanBoundaryPoints(pointsIn: List<SurveyPoint>): List<SurveyPoint> {
        if (pointsIn.isEmpty()) return emptyList()
        val cleaned = mutableListOf<SurveyPoint>()
        pointsIn.forEach { point ->
            val previous = cleaned.lastOrNull()
            if (previous == null) {
                cleaned.add(point)
            } else {
                val result = FloatArray(1)
                Location.distanceBetween(previous.lat, previous.lon, point.lat, point.lon, result)
                if (result[0] >= 0.05f) cleaned.add(point)
            }
        }
        if (cleaned.size > 1) {
            val result = FloatArray(1)
            Location.distanceBetween(cleaned.last().lat, cleaned.last().lon, cleaned.first().lat, cleaned.first().lon, result)
            if (result[0] < 0.05f) cleaned.removeAt(cleaned.lastIndex)
        }
        return cleaned
    }

    fun polygonArea(pointsIn: List<SurveyPoint>): Double {
        val vertices = cleanBoundaryPoints(pointsIn)
        if (vertices.size < 3) return 0.0
        val radius = 6378137.0
        val lat0 = Math.toRadians(vertices.map { it.lat }.average())
        val xy = vertices.map {
            Pair(radius * Math.toRadians(it.lon) * cos(lat0), radius * Math.toRadians(it.lat))
        }
        var sum = 0.0
        for (i in xy.indices) {
            val j = (i + 1) % xy.size
            sum += xy[i].first * xy[j].second - xy[j].first * xy[i].second
        }
        return abs(sum) / 2.0
    }

    Text("สำรวจพื้นที่ GPS", style = MaterialTheme.typography.titleLarge)
    Text("เลือกเครื่องมือด้านล่าง แล้วเดินไปยังจุดจริงเพื่อบันทึกพิกัด")
    FormSection("แผนผังแปลงสวน — พิกัดนำเข้า") {
        Text("แนวเขตจากข้อมูลที่ส่งมา • 26 จุดตามลำดับสำรวจ")
        BoundaryMapPreview(points.filter { it.kind == "แนวเขตสวน" }, 17.4726803, 101.9243241, 17.4731823, 101.9244047)
        Text("จุดสีเขียว = หมุดเขต  •  สีส้ม = บ่อบาดาล  •  สีน้ำเงิน = ปั๊ม", style = MaterialTheme.typography.labelSmall)
        Text("บ่อบาดาล: 17.4726803, 101.9243241", style = MaterialTheme.typography.bodySmall)
        Text("ตำแหน่งปั๊ม (คงพิกัดเดิม): 17.4731823, 101.9244047", style = MaterialTheme.typography.bodySmall)
        Text("ภาพฉายจากพิกัด GPS ไม่ใช่ภาพถ่ายดาวเทียม", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    FormSection("เมนูย่อยสำรวจพื้นที่") {
        val tools = listOf("แนวเขตสวน", "บ่อบาดาล", "สระ/คลอง", "ถังพัก", "ตำแหน่งปั๊ม", "จุดเริ่มท่อเมน")
        tools.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { tool ->
                    FilterChip(
                        selected = selectedTool == tool,
                        onClick = { selectedTool = tool },
                        label = { Text(tool) }
                    )
                }
            }
        }
        Button(onClick = { addCurrentPoint() }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.MyLocation, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(if (busy) "กำลังรับพิกัด..." else "บันทึกตำแหน่ง GPS: $selectedTool")
        }
        Text(status, color = if (status.contains("ไม่") || status.contains("ไม่ได้")) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
    }

    FormSection("จัดการแนวเขตสวน") {
        val boundaryCount = points.count { it.kind == "แนวเขตสวน" }
        Text("จำนวนหมุดแนวเขต: $boundaryCount จุด")
        Button(onClick = {
            val boundary = points.filter { it.kind == "แนวเขตสวน" }
            val calculationVertices = cleanBoundaryPoints(boundary)
            if (calculationVertices.size >= 3) {
                areaSqm = polygonArea(boundary)
                closed = true
                val removedDuplicates = boundary.size - calculationVertices.size
                status = "คำนวณจากหมุด $boundaryCount จุด ใช้คำนวณ ${calculationVertices.size} จุด และไม่นับพิกัดซ้ำ ${removedDuplicates} จุด"
            } else {
                closed = false
                areaSqm = null
                status = "ต้องมีหมุดที่ไม่ซ้ำกันอย่างน้อย 3 จุด จึงคำนวณพื้นที่ได้"
            }
        }, modifier = Modifier.fillMaxWidth()) {
            Text("ปิดแนวเขตและคำนวณพื้นที่")
        }
        if (closed && areaSqm != null) {
            Text("พื้นที่ประมาณ %.0f ตร.ม.".format(areaSqm))
            Text("เท่ากับ %.2f ไร่".format(areaSqm!! / 1600.0))
            Text("ผลคำนวณจากพิกัด GPS เหมาะสำหรับวางแผนเบื้องต้น ควรตรวจสอบแนวเขตที่ดินจริง")
        }
        OutlinedButton(onClick = {
            points = points.filter { it.kind != "แนวเขตสวน" }
            closed = false
            areaSqm = null
            status = "ล้างหมุดแนวเขตแล้ว"
        }, modifier = Modifier.fillMaxWidth()) { Text("ล้างหมุดแนวเขต") }
    }

    FormSection("รายการพิกัดที่บันทึก") {
        if (points.isEmpty()) Text("ยังไม่มีพิกัด")
        points.forEachIndexed { index, point ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text("${index + 1}. ${point.label}", style = MaterialTheme.typography.bodyMedium)
                    Text("%.6f, %.6f".format(point.lat, point.lon), style = MaterialTheme.typography.bodySmall)
                }
                IconButton(onClick = {
                    points = points.toMutableList().also { it.removeAt(index) }
                    closed = false
                    areaSqm = null
                }) { Icon(Icons.Default.Delete, contentDescription = "ลบจุด") }
            }
            HorizontalDivider()
        }
        OutlinedButton(onClick = {
            val text = points.joinToString("\n") { "${it.label},${it.lat},${it.lon}" }
            if (text.isNotBlank()) {
                val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Rubber Drip Planner GPS", text))
                status = "คัดลอกพิกัดแล้ว"
            }
        }, enabled = points.isNotEmpty(), modifier = Modifier.fillMaxWidth()) {
            Text("คัดลอกพิกัดทั้งหมด")
        }
    }

    Card {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("ข้อจำกัดของรุ่นนี้", style = MaterialTheme.typography.titleMedium)
            Text("การบันทึกพิกัดใช้ GPS มือถือและเก็บไว้ในหน่วยความจำระหว่างเปิดหน้านี้เท่านั้น ยังไม่บันทึกถาวรหรือแสดงแผนที่ภาพถ่ายดาวเทียม")
            Text("ยังไม่ใช้ค่าความสูงจาก GPS มือถือเพื่อคำนวณแรงดัน ต้องสำรวจระดับด้วยเครื่องมือที่เหมาะสม")
        }
    }
}


@Composable
fun BoundaryMapPreview(boundary: List<SurveyPoint>, wellLat: Double, wellLon: Double, pumpLat: Double, pumpLon: Double) {
    val valid = boundary.distinctBy { Pair(it.lat, it.lon) }
    if (valid.size < 3) { Text("ต้องมีอย่างน้อย 3 จุดเพื่อแสดงแนวเขต"); return }
    val lat0 = Math.toRadians(valid.map { it.lat }.average())
    val xy = valid.map { Pair(6378137.0 * Math.toRadians(it.lon) * cos(lat0), 6378137.0 * Math.toRadians(it.lat)) }
    val well = Pair(6378137.0 * Math.toRadians(wellLon) * cos(lat0), 6378137.0 * Math.toRadians(wellLat))
    val pump = Pair(6378137.0 * Math.toRadians(pumpLon) * cos(lat0), 6378137.0 * Math.toRadians(pumpLat))
    val allPoints = xy + listOf(well, pump)
    val minX = allPoints.minOf { it.first }
    val maxX = allPoints.maxOf { it.first }
    val minY = allPoints.minOf { it.second }
    val maxY = allPoints.maxOf { it.second }
    val spanX = (maxX - minX).coerceAtLeast(1.0)
    val spanY = (maxY - minY).coerceAtLeast(1.0)
    androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().height(260.dp)) {
        val pad = 24.dp.toPx()
        val scale = min((size.width - pad * 2) / spanX.toFloat(), (size.height - pad * 2) / spanY.toFloat())
        val drawW = spanX.toFloat() * scale
        val drawH = spanY.toFloat() * scale
        val left = (size.width - drawW) / 2f
        val top = (size.height - drawH) / 2f
        fun project(p: Pair<Double, Double>) = androidx.compose.ui.geometry.Offset(
            left + ((p.first - minX) * scale).toFloat(),
            top + (drawH - ((p.second - minY) * scale).toFloat())
        )
        val path = androidx.compose.ui.graphics.Path()
        xy.forEachIndexed { index, p ->
            val point = project(p)
            if (index == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
        }
        path.close()
        drawPath(path, color = Color(0xFFB8DEC5))
        drawPath(path, color = Forest, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx()))
        xy.forEach { drawCircle(Color(0xFF176B45), 4.dp.toPx(), project(it)) }
        drawCircle(Color(0xFFE07820), 8.dp.toPx(), project(well))
        drawCircle(Color.White, 3.dp.toPx(), project(well))
        drawCircle(Color(0xFF1976D2), 8.dp.toPx(), project(pump))
        drawCircle(Color.White, 3.dp.toPx(), project(pump))
    }
}

@Composable
fun PipeScreen() {
    var mode by remember { mutableStateOf("สูบตรงเข้าระบบ") }
    var selectedZone by remember { mutableIntStateOf(1) }
    Text("ออกแบบระบบท่อ", style = MaterialTheme.typography.headlineSmall)
    Text("เลือกแนวทางจ่ายน้ำและตรวจสอบองค์ประกอบก่อนกำหนดขนาดท่อจริง")

    FormSection("รูปแบบระบบจ่ายน้ำ") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = mode == "สูบตรงเข้าระบบ", onClick = { mode = "สูบตรงเข้าระบบ" }, label = { Text("แบบ A • สูบตรง") })
            FilterChip(selected = mode == "สูบผ่านถังพัก", onClick = { mode = "สูบผ่านถังพัก" }, label = { Text("แบบ B • ถังพัก") })
        }
        if (mode == "สูบตรงเข้าระบบ") {
            PipeStep(1, "บ่อบาดาล", "ปั๊มจุ่มส่งน้ำขึ้นจากบ่อ")
            PipeStep(2, "เช็ควาล์ว + เกจแรงดัน", "ป้องกันน้ำย้อนและตรวจแรงดัน")
            PipeStep(3, "ชุดกรอง", "กรองตะกอนก่อนเข้าระบบน้ำหยด")
            PipeStep(4, "ท่อเมน → ท่อรอง", "ส่งน้ำไปยังแต่ละโซน")
            PipeStep(5, "วาล์วโซน → ท่อย่อย", "ควบคุมการให้น้ำแยกพื้นที่")
        } else {
            PipeStep(1, "บ่อบาดาล → ถังพัก", "ปั๊มบ่อเติมน้ำและควบคุมลูกลอย")
            PipeStep(2, "ถังพัก", "สำรองปริมาณน้ำตามรอบการให้น้ำ")
            PipeStep(3, "ปั๊มจ่ายแยก + กรอง", "สร้างแรงดันและกรองก่อนเข้าระบบ")
            PipeStep(4, "ท่อเมน → ท่อรอง", "กระจายน้ำไปยังโซน")
            PipeStep(5, "วาล์วโซน → ท่อย่อย", "ควบคุมแต่ละแถว")
        }
    }

    FormSection("อุปกรณ์ที่ควรมีในระบบ") {
        EquipmentRow(Icons.Default.FilterAlt, "ชุดกรอง", "เลือกชนิดและความละเอียดตามหัวน้ำหยด")
        EquipmentRow(Icons.Default.Speed, "เกจวัดแรงดัน", "ติดตั้งก่อนและหลังชุดกรอง/จุดตรวจสำคัญ")
        EquipmentRow(Icons.Default.Air, "แอร์วาล์ว", "บริเวณจุดสูงเพื่อระบายอากาศ")
        EquipmentRow(Icons.Default.Tune, "วาล์วแยกโซน", "ปิด–เปิดและแบ่งพื้นที่ให้น้ำ")
        EquipmentRow(Icons.Default.Water, "วาล์วล้างปลายท่อ", "ล้างตะกอนที่ปลายท่อย่อย")
        EquipmentRow(Icons.Default.Build, "ข้อต่อและจุดซ่อม", "เผื่อจุดถอดล้างและบำรุงรักษา")
    }

    FormSection("ตัวอย่างการแบ่งโซน") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (1..4).forEach { zone ->
                FilterChip(selected = selectedZone == zone, onClick = { selectedZone = zone }, label = { Text("โซน $zone") })
            }
        }
        Text("โซน $selectedZone")
        Text("กำหนดจำนวนแถวและต้นต่อแถวของโซนนี้ในหน้าคำนวณน้ำ ก่อนเลือกขนาดท่อ")
        Text("แนวทาง: เปิดทีละโซนก่อน แล้วเพิ่มจำนวนโซนพร้อมกันเมื่อผลวัดแรงดันและอัตราน้ำยืนยัน")
    }

    FormSection("รายการตรวจสอบก่อนติดตั้ง") {
        listOf(
            "วัดระดับน้ำขณะปั๊มทำงาน",
            "วัดระดับสูง–ต่ำของพื้นที่และแนวท่อ",
            "ทราบอัตราการไหลและแรงดันที่ต้นสาย/ปลายสาย",
            "ตรวจสเปกแรงดันใช้งานของหัวน้ำหยด",
            "คำนวณการสูญเสียแรงดันในท่อ กรอง และวาล์ว",
            "ติดตั้งจุดล้างท่อและวาล์วแยกซ่อมบำรุง"
        ).forEach { item ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.CheckCircleOutline, contentDescription = null, tint = Forest)
                Text(item, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
    Text("หมายเหตุ: หน้านี้เป็นผังแนวคิด ยังไม่ระบุขนาดท่อหรือจำนวนแถวที่เปิดพร้อมกันจนกว่าจะมีระยะจริงและผลวัดแรงดัน")
}

@Composable
fun PipeStep(number: Int, title: String, detail: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(shape = MaterialTheme.shapes.large, color = Color(0xFFE5F3E9)) {
            Text(number.toString(), modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp), color = Forest)
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun EquipmentRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, detail: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(icon, contentDescription = null, tint = Forest)
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun NumberField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(value = value, onValueChange = onChange, label = { Text(label) },
        modifier = Modifier.fillMaxWidth(), singleLine = true)
}
