package com.example.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.AppLanguage
import com.example.theme.DarkNavy
import com.example.theme.NavyBorder
import com.example.theme.RoyalBlueBright
import com.example.theme.SafetyAmberBright
import com.example.theme.SuccessEmeraldBright
import com.example.theme.TechCyanBright
import com.example.utils.biText

@Composable
fun SchematicBlockDiagram(
    diagramType: String,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val stages = when (diagramType) {
        "CHARGING" -> listOf("USB-C\nVBUS 5V-20V", "OVP IC\nSurge Gate", "Charging IC\nBQ / PMI", "VBAT &\nVPH_PWR")
        "POWER" -> listOf("VBAT / VBUS\n3.8V-4.2V", "VPH_PWR\nPrimary Rail", "Main PMIC\nBuck + LDO", "CPU / RAM /\nUFS Boot")
        "AUDIO" -> listOf("SoC CPU\nI2S Digital", "Audio Codec\n& Smart PA", "EMI Filter\nCoils", "Speaker / Mic\n/ Earpiece")
        "WIFI" -> listOf("PMIC LDO\n1.3V/1.8V/3.3V", "WCN Combo\nWiFi/BT IC", "Bandpass\nFilter", "2.4 / 5 GHz\nAntenna")
        "CAMERA" -> listOf("Camera PMIC\nAVDD/DVDD", "I2C Bus\nSDA / SCL", "MIPI CSI\nEMI Filter", "Camera\nSensor")
        "NETWORK" -> listOf("Antenna &\nSwitch", "DRX / PA\nTX + RX", "WTR / SDR\nTransceiver", "Baseband\nModem")
        "MULTIMETER" -> listOf("Disconnect\nBattery", "Red -> GND\nBlack -> Pad", "Diode Mode\nCheck GR", "Compare\nSchematic")
        "REBALLING" -> listOf("Clean Pads\nWick + Flux", "Align BGA\nStencil", "Apply 183°C\nPaste", "Reflow &\nInspect")
        "JUMPER" -> listOf("Expose Via\n#11 Blade", "Pre-tin\nCopper Pad", "0.01mm\nJumper Wire", "UV Solder\nMask Cure")
        else -> listOf("Power Rail\nVPH_PWR", "Main PMIC\nDistribution", "SoC CPU &\nUFS Memory", "Sub-System\nPeripherals")
    }

    val title = when (diagramType) {
        "CHARGING" -> biText(language, "চার্জিং ব্লক ডায়াগ্রাম", "Charging Signal Path Diagram")
        "POWER" -> biText(language, "পাওয়ার সিকোয়েন্স ব্লক ডায়াগ্রাম", "Power Sequencing Block Diagram")
        "AUDIO" -> biText(language, "অডিও সিগন্যাল ব্লক ডায়াগ্রাম", "Audio Signal Chain Diagram")
        "WIFI" -> biText(language, "ওয়াইফাই ব্লক ডায়াগ্রাম", "WiFi / Connectivity Block Diagram")
        "CAMERA" -> biText(language, "ক্যামেরা পাওয়ার ও MIPI ডায়াগ্রাম", "Camera Power & MIPI Diagram")
        "NETWORK" -> biText(language, "RF নেটওয়ার্ক সিগন্যাল ডায়াগ্রাম", "RF & Baseband Signal Flow")
        "MULTIMETER" -> biText(language, "ডায়োড মোড টেস্টিং প্রবাহ", "Diode-Mode Probing Flow")
        "REBALLING" -> biText(language, "BGA রিবলিং প্রক্রিয়া ডায়াগ্রাম", "BGA Reballing Flow Diagram")
        "JUMPER" -> biText(language, "মাইক্রো-জাম্পার ও ট্রেস ডায়াগ্রাম", "Micro-Jumper Trace Flow")
        else -> biText(language, "মাদারবোর্ড আর্কিটেকচার ডায়াগ্রাম", "Motherboard Architecture Flow")
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(DarkNavy)
            .border(1.dp, NavyBorder, RoundedCornerShape(18.dp))
            .padding(14.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = TechCyanBright,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(10.dp))

        // Vector PCB trace connector lines
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
        ) {
            val y = size.height / 2f
            val step = size.width / 4f
            drawLine(
                color = TechCyanBright,
                start = Offset(step * 0.5f, y),
                end = Offset(size.width - step * 0.5f, y),
                strokeWidth = 4f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 8f), 0f)
            )
            val nodeColors = listOf(RoyalBlueBright, TechCyanBright, SafetyAmberBright, SuccessEmeraldBright)
            for (i in 0 until 4) {
                val cx = step * i + step * 0.5f
                drawCircle(
                    color = nodeColors[i],
                    radius = 12f,
                    center = Offset(cx, y)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.4f),
                    topLeft = Offset(cx - 16f, y - 16f),
                    size = Size(32f, 32f),
                    cornerRadius = CornerRadius(8f, 8f),
                    style = Stroke(width = 2f)
                )
            }
        }

        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            stages.forEachIndexed { idx, label ->
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF1E293B),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        when (idx) {
                            0 -> RoyalBlueBright.copy(alpha = 0.6f)
                            1 -> TechCyanBright.copy(alpha = 0.6f)
                            2 -> SafetyAmberBright.copy(alpha = 0.6f)
                            else -> SuccessEmeraldBright.copy(alpha = 0.6f)
                        }
                    )
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFF1F5F9),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}
