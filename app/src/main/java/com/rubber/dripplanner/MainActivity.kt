package com.rubber.dripplanner

import android.os.Bundle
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
import com.rubber.dripplanner.calculation.PumpPoint
import kotlin.math.ceil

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
        topBar = { TopAppBar(title = { Text("Rubber Drip Planner") }) },
        bottomBar = {
            NavigationBar {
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
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            when(tab) {
                0 -> OverviewScreen()
                1 -> FlowScreen()
                2 -> SurveyScreen()
                else -> PipeScreen()
            }
        }
    }
}

@Composable
fun OverviewScreen() {
    Card {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("โครงการสวนยางพารา", style = MaterialTheme.typography.titleLarge)
            Text("พื้นที่ตั้งต้น 25 ไร่ • ระยะปลูก 7 × 3 เมตร")
            Text("ประมาณ 1,905 ต้น / 1,905 หัวน้ำหยด")
            HorizontalDivider()
            Text("ปั๊ม LEBENFO 4BT12.5/105-192/1500")
            Text("1,500 W • Outlet 2 นิ้ว • ติดตั้งลึก 36 ม. • บ่อลึก 55 ม.")
            Text("หมายเหตุ: จำนวนต้นเป็นค่าประมาณ ต้องคำนวณใหม่จากขอบเขตจริง")
        }
    }
    Card {
        Column(Modifier.padding(16.dp)) {
            Text("โหมดออกแบบ", style = MaterialTheme.typography.titleMedium)
            Text("A. สูบตรงเข้าระบบน้ำหยด")
            Text("B. สูบขึ้นถังพัก แล้วใช้ปั๊มจ่ายแยก")
            Text("ทั้งสองโหมดต้องตรวจแรงดันต้นสายและปลายสายก่อนยืนยันจำนวนแถว")
        }
    }
}

@Composable
fun FlowScreen() {
    var hectares by remember { mutableStateOf("25") }
    var emitter by remember { mutableStateOf("4") }
    var treesPerRow by remember { mutableStateOf("67") }
    var rowsOpen by remember { mutableStateOf("10") }
    var head by remember { mutableStateOf("55") }
    val result = remember(hectares, emitter, treesPerRow, rowsOpen, head) {
        val q = emitter.toDoubleOrNull() ?: 4.0
        val trees = treesPerRow.toIntOrNull() ?: 67
        val rows = rowsOpen.toIntOrNull() ?: 10
        val h = head.toDoubleOrNull() ?: 55.0
        val flow = PumpCurve.interpolate(h)
        IrrigationCalculator.calculate(rows, trees, q, flow)
    }
    Text("คำนวณอัตราการจ่ายน้ำ", style = MaterialTheme.typography.titleLarge)
    NumberField("พื้นที่ (ไร่)", hectares) { hectares = it }
    NumberField("อัตราจ่ายหัวน้ำ (ลิตร/ชม.)", emitter) { emitter = it }
    NumberField("จำนวนต้นต่อแถว (ประมาณ)", treesPerRow) { treesPerRow = it }
    NumberField("จำนวนแถวที่ต้องการเปิด", rowsOpen) { rowsOpen = it }
    NumberField("Head รวมที่ใช้ประเมิน (เมตร)", head) { head = it }
    Card {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("ผลคำนวณเบื้องต้น", style = MaterialTheme.typography.titleMedium)
            Text("อัตราน้ำปั๊มจากตาราง ณ Head นี้: %.1f ลิตร/นาที".format(result.pumpLpm))
            Text("ความต้องการน้ำ: %.1f ลิตร/นาที".format(result.requiredLpm))
            Text("สัดส่วนการใช้กำลังจ่าย: %.1f%%".format(result.demandPercent))
            Text(if (result.withinCurve) "ปริมาณน้ำอยู่ในกรอบกราฟปั๊มเบื้องต้น" else "ความต้องการสูงกว่าค่ากราฟปั๊ม: ลดจำนวนแถวหรืออัตราจ่าย")
            Text("ยังไม่ใช่การรับรองแรงดันปลายสาย ต้องคำนวณท่อและวัดจริง")
        }
    }
    Text("ตารางสมรรถนะปั๊มจากป้าย", style = MaterialTheme.typography.titleMedium)
    PumpCurve.points.forEach { Text("Head ${it.headM} ม. : ${it.flowLpm} ลิตร/นาที") }
}

@Composable
fun SurveyScreen() {
    Text("สำรวจพื้นที่ GPS", style = MaterialTheme.typography.titleLarge)
    Card {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("รุ่นเริ่มต้นนี้เตรียมหน้าสำรวจและสิทธิ์ตำแหน่งไว้แล้ว")
            Text("ขั้นตอนพัฒนาถัดไป: ปุ่มบันทึกจุด GPS, ปิดรูปหลายเหลี่ยม, คำนวณพื้นที่ และบันทึกจุดบ่อ/ถัง")
            Text("GPS มือถือใช้กำหนดขอบเขตได้ แต่ไม่ควรใช้ค่าความสูงจาก GPS เพียงอย่างเดียวเพื่อคำนวณแรงดัน")
        }
    }
}

@Composable
fun PipeScreen() {
    Text("รูปแบบระบบท่อ", style = MaterialTheme.typography.titleLarge)
    Card {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("โหมด A: บ่อ → เช็ควาล์ว → กรอง → เกจ → เมน → วาล์วโซน → ท่อแถว")
            Text("โหมด B: บ่อ → ถังพัก/ลูกลอย → ปั๊มจ่ายแยก → กรอง → เมน → วาล์วโซน → ท่อแถว")
            Text("แอร์วาล์ว: จุดสูงที่มีโอกาสสะสมอากาศ")
            Text("วาล์วระบาย/ล้าง: จุดต่ำและปลายท่อที่ออกแบบให้ระบายได้")
            Text("ขนาดท่อและตำแหน่งอุปกรณ์ยังต้องรอพิกัด ความสูง ระยะจริง และสเปกหัวน้ำหยด")
        }
    }
}

@Composable
fun NumberField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(value = value, onValueChange = onChange, label = { Text(label) },
        modifier = Modifier.fillMaxWidth(), singleLine = true)
}
