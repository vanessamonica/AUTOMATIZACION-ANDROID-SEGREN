package com.example.trabajo.jcompose

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.trabajo.jcompose.ui.theme.PrimaryColor
import com.example.trabajo.jcompose.ui.theme.TRABAJOTheme

import java.io.BufferedReader
import java.io.InputStreamReader

fun leerArchivoDesdeAssets(context: Context, nombreArchivo: String): List<List<String>> {
    val assetManager = context.assets
    val inputStream = assetManager.open(nombreArchivo)
    val reader = BufferedReader(InputStreamReader(inputStream))
    val dataList = mutableListOf<List<String>>()
    reader.useLines { lines ->
        lines.forEach { linea ->
            // Procesa cada línea del archivo CSV
            val datos = linea.split("|")
            println("Datos: $datos") // Imprime los datos separados por comas
            dataList.add(datos)
        }
    }

    return dataList
}

class InfoSupervisorActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TRABAJOTheme {
//                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
////                    InformacionSupervisor(modifier = Modifier.padding(innerPadding))
////                    Greeting(
////                        name = "Android",
////                        modifier = Modifier.padding(innerPadding)
////                    )
//                }
            }
        }
    }
}

@Composable
fun InformacionSupervisor(codigo: String) {
    val tabla1 =
        leerArchivoDesdeAssets(context = LocalContext.current, nombreArchivo = "tabla1.txt")
    val tabla2 =
        leerArchivoDesdeAssets(context = LocalContext.current, nombreArchivo = "tabla2.txt")
    val tabla3 =
        leerArchivoDesdeAssets(context = LocalContext.current, nombreArchivo = "tabla3.txt")
    val tabla4 =
        leerArchivoDesdeAssets(context = LocalContext.current, nombreArchivo = "tabla4.txt")
    val tabla5 =
        leerArchivoDesdeAssets(context = LocalContext.current, nombreArchivo = "tabla5.txt")
    val tabla_botas =
        leerArchivoDesdeAssets(context = LocalContext.current, nombreArchivo = "tabla_botas.txt")
    val tabla_potencia =
        leerArchivoDesdeAssets(context = LocalContext.current, nombreArchivo = "tabla_potencia.txt")

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp, start = 8.dp, end = 8.dp, bottom = 8.dp),
    ) {

        item {
            Text(
                text = "Normas de Seguridad",
                style = androidx.compose.ui.text.TextStyle(
                    fontSize = 20.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )
            )
        }


        item {
            TitleStyleTable("Distancias de Protección contra Arco Eléctrico (NFPA 70E)")
        }
        itemsIndexed(tabla1) { index, item ->
            if (index == 0) {
                HeaderTabla(
                    headers = item
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(5.dp),
                ) {
                    Text(
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp),
                        text = item[0],
                    )
                    VerticalDivider(
                        modifier = Modifier
                            .height(20.dp)
                            .width(1.dp)
                    )
                    Text(
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp),
                        text = item[1],
                    )
                }
            }
        }

        item {
            TitleStyleTable("EPPs según categoría y nivel de tensión (NFPA 70 OSHAS)")
        }
        itemsIndexed(tabla2) { index, item ->
            if (index == 0) {
                HeaderTabla(
                    headers = item
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(5.dp),
                ) {
                    Text(
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp),
                        text = item[0],
                    )
                    VerticalDivider(
                        modifier = Modifier
                            .height(20.dp)
                            .width(1.dp)
                    )
                    Text(
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp),
                        text = item[1],
                    )
                    VerticalDivider(
                        modifier = Modifier
                            .height(20.dp)
                            .width(1.dp)
                    )
                    Text(
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp),
                        text = item[2],
                    )
                }
            }
        }

        item {
            TitleStyleTable("Comparación de Guantes Según la Tensión")
        }
        itemsIndexed(tabla3) { index, item ->
            if (index == 0) {
                HeaderTabla(
                    headers = item
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(5.dp),
                ) {
                    Text(
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp),
                        text = item[0],
                    )
                    VerticalDivider(
                        modifier = Modifier
                            .height(20.dp)
                            .width(1.dp)
                    )
                    Text(
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp),
                        text = item[1],
                    )
                    VerticalDivider(
                        modifier = Modifier
                            .height(20.dp)
                            .width(1.dp)
                    )
                    Text(
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp),
                        text = item[2],
                    )
                }
            }
        }

        item {
            TitleStyleTable("Distancias de las Fronteras Según Niveles de Tensión")
        }

        itemsIndexed(tabla4) { index, item ->
            if (index == 0) {
                HeaderTabla(
                    headers = item
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(5.dp),
                ) {
                    Text(
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp),
                        text = item[0],
                    )
                    VerticalDivider(
                        modifier = Modifier
                            .height(20.dp)
                            .width(1.dp)
                    )
                    Text(
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp),
                        text = item[1],
                    )
                    VerticalDivider(
                        modifier = Modifier
                            .height(20.dp)
                            .width(1.dp)
                    )
                    Text(
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp),
                        text = item[2],
                    )
                    VerticalDivider(
                        modifier = Modifier
                            .height(20.dp)
                            .width(1.dp)
                    )
                    Text(
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp),
                        text = item[3],
                    )
                }
            }
        }

        item {
            TitleStyleTable("Definiciones Clave")
        }
        itemsIndexed(tabla5) { index, item ->
            if (index == 0) {
                HeaderTabla(
                    headers = item
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(5.dp),
                ) {
                    Text(
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp),
                        text = item[0],
                    )

                }
            }
        }

        item {
            TitleStyleTable("Clases de botas dieléctricas según la ASTM F1116:\nLa norma establece 5 clases de botas dieléctricas, con la siguiente capacidad de aislamiento eléctrico:")
        }
        itemsIndexed(tabla_botas) { index, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(5.dp),
                ) {
                    Text(
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp),
                        text = item[0],
                    )
                    VerticalDivider(
                        modifier = Modifier
                            .height(20.dp)
                            .width(1.dp)
                    )
                    Text(
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp),
                        text = item[1],
                    )

            }
        }

        item {
            TitleStyleTable("Potencia de arco según niveles de tensión")
        }
        itemsIndexed(tabla_potencia) { index, item ->
            if (index == 0) {
                HeaderTabla(
                    headers = item
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(5.dp),
                ) {
                    Text(
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp),
                        text = item[0],
                    )
                    VerticalDivider(
                        modifier = Modifier
                            .height(20.dp)
                            .width(1.dp)
                    )
                    Text(
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp),
                        text = item[1],
                    )
                    VerticalDivider(
                        modifier = Modifier
                            .height(20.dp)
                            .width(1.dp)
                    )
                    Text(
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp),
                        text = item[2],
                    )
                }
            }
        }

    }
}

@Composable
fun HeaderTabla(headers: List<String>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(5.dp)
    ) {
        for (i in headers.indices) {
            Text(
                modifier = Modifier
                    .weight(1f)
                    .padding(4.dp),
                text = headers[i],
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            if (i < headers.size - 1) {
                VerticalDivider(
                    modifier = Modifier
                        .height(20.dp)
                        .width(1.dp)
                )
            }
        }

    }
}

@Composable
fun TitleStyleTable(title:String){
    Spacer(modifier = Modifier.height(10.dp))
    HorizontalDivider(
        modifier = Modifier
            .height(2.dp)
            .fillMaxWidth()
    )
    Text(
        text = title,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = PrimaryColor,
    )
}
