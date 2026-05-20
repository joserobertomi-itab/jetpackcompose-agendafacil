package com.example.agendafacil

import android.annotation.SuppressLint
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@SuppressLint("DefaultLocale")
fun formatarData(dataEmMillis: Long?): String {
    return if (dataEmMillis == null) {
        "Nenhuma data selecionada"
    } else {
        val formato = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        formato.format(Date(dataEmMillis))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {
    var nome by remember { mutableStateOf("") }
    var observacao by remember { mutableStateOf("") }
    var receberLembrete by remember { mutableStateOf(false) }
    var dataSelecionada by remember { mutableStateOf<Long?>(null) }
    var abrirDatePicker by remember { mutableStateOf(false) }
    var mensagemFinal by remember { mutableStateOf<String?>(null) }

    val progresso by remember(nome, observacao, dataSelecionada) {
        derivedStateOf {
            var valor = 0f

            if (nome.isNotBlank()) valor += 0.34f
            if (observacao.isNotBlank()) valor += 0.33f
            if (dataSelecionada != null) valor += 0.33f

            valor
        }
    }

    if (abrirDatePicker) {
        val estadoDatePicker = rememberDatePickerState()

        DatePickerDialog(
            onDismissRequest = {
                abrirDatePicker = false
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        dataSelecionada = estadoDatePicker.selectedDateMillis
                        abrirDatePicker = false
                    }
                ) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        abrirDatePicker = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = estadoDatePicker)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Agendar Atendimento",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Image(
            painter = painterResource(id = android.R.drawable.ic_menu_my_calendar),
            contentDescription = "Imagem de calendário",
            modifier = Modifier.size(80.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Progresso do preenchimento",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = progresso,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = nome,
            onValueChange = { nome = it },
            label = { Text("Nome") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = observacao,
            onValueChange = { observacao = it },
            label = { Text("Observação") },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 3
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    abrirDatePicker = true
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Escolher Data")
            }

            IconButton(
                onClick = {
                    nome = ""
                    observacao = ""
                    dataSelecionada = null
                    receberLembrete = false
                    mensagemFinal = null
                }
            ) {
                Icon(
                    painter = painterResource(id = android.R.drawable.ic_menu_close_clear_cancel),
                    contentDescription = "Limpar campos"
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Data escolhida: ${formatarData(dataSelecionada)}",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = receberLembrete,
                onCheckedChange = {
                    receberLembrete = it
                }
            )

            Text(text = "Receber lembrete do atendimento")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                mensagemFinal = if (
                    nome.isNotBlank() &&
                    observacao.isNotBlank() &&
                    dataSelecionada != null
                ) {
                    if (receberLembrete) {
                        "Agendamento salvo com lembrete!"
                    } else {
                        "Agendamento salvo com sucesso!"
                    }
                } else {
                    "Preencha nome, observação e data."
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Salvar Agendamento")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (mensagemFinal != null) {
            Text(
                text = mensagemFinal!!,
                color = if (progresso == 1f) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen()
}