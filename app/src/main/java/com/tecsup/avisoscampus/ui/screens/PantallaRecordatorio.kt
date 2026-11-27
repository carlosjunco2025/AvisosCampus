package com.tecsup.avisoscampus.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val AzulIntenso = Color(0xFF155A8A)

@Composable
fun PantallaRecordatorio(
    faltan: Int?,
    onRecordarClick: () -> Unit,
    onCancelarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Recordatorio",
                    style = MaterialTheme.typography.titleMedium,
                    color = AzulIntenso,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onRecordarClick,
                        enabled = faltan == null,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AzulIntenso,
                            disabledContainerColor = Color.LightGray
                        ),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text("Recordar en 10 s", color = Color.White)
                    }

                    OutlinedButton(
                        onClick = onCancelarClick,
                        enabled = faltan != null,
                        border = BorderStroke(1.dp, if (faltan != null) AzulIntenso else Color.LightGray),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "Cancelar",
                            color = if (faltan != null) AzulIntenso else Color.Gray
                        )
                    }
                }

                if (faltan != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Faltan ${faltan} s",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.DarkGray
                    )
                }
            }
        }
    }
}
