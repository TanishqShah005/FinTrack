package com.example.fintrack.ui.backup

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.fintrack.ui.transaction.TransactionViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DataBackupScreen(
    viewModel: TransactionViewModel,
    context: Context,
    onBack: () -> Unit
) {

    /*
     * ---------------------------------------------------------
     * JSON BACKUP
     * ---------------------------------------------------------
     */

    val createBackupLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.CreateDocument(
                    "application/json"
                )
        ) { uri: Uri? ->

            if (uri != null) {

                viewModel.exportBackup(
                    context = context,
                    uri = uri
                ) { result ->

                    result
                        .onSuccess {

                            Toast.makeText(
                                context,
                                "Backup created successfully",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                        .onFailure { error ->

                            Toast.makeText(
                                context,
                                "Backup failed: ${
                                    error.message
                                        ?: "Unknown error"
                                }",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                }
            }
        }


    /*
     * ---------------------------------------------------------
     * JSON RESTORE
     * ---------------------------------------------------------
     */

    val restoreBackupLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.OpenDocument()
        ) { uri: Uri? ->

            if (uri != null) {

                viewModel.restoreBackup(
                    context = context,
                    uri = uri
                ) { result ->

                    result
                        .onSuccess { count ->

                            Toast.makeText(
                                context,
                                "$count transactions restored",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                        .onFailure { error ->

                            Toast.makeText(
                                context,
                                "Restore failed: ${
                                    error.message
                                        ?: "Unknown error"
                                }",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                }
            }
        }


    /*
     * ---------------------------------------------------------
     * CSV EXPORT
     * ---------------------------------------------------------
     */

    val exportCsvLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.CreateDocument(
                    "text/csv"
                )
        ) { uri: Uri? ->

            if (uri != null) {

                viewModel.exportCsv(
                    context = context,
                    uri = uri
                ) { result ->

                    result
                        .onSuccess {

                            Toast.makeText(
                                context,
                                "CSV exported successfully",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                        .onFailure { error ->

                            Toast.makeText(
                                context,
                                "CSV export failed: ${
                                    error.message
                                        ?: "Unknown error"
                                }",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                }
            }
        }


    /*
     * ---------------------------------------------------------
     * SCREEN
     * ---------------------------------------------------------
     */

    androidx.compose.material3.Scaffold(

        modifier =
            Modifier.fillMaxSize(),

        containerColor =
            MaterialTheme.colorScheme.background

    ) { paddingValues ->

        LazyColumn(

            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .navigationBarsPadding(),

            contentPadding =
                PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 16.dp,
                    bottom = 32.dp
                ),

            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {


            /*
             * -------------------------------------------------
             * HEADER
             * -------------------------------------------------
             */

            item {

                Row(

                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    TextButton(
                        onClick = onBack,

                        contentPadding =
                            PaddingValues(
                                horizontal = 0.dp,
                                vertical = 8.dp
                            )
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.ArrowBack,

                            contentDescription =
                                "Back"
                        )

                        Text(
                            text = "Back"
                        )
                    }

                    Spacer(
                        modifier =
                            Modifier.weight(1f)
                    )

                    Text(
                        text =
                            "Data & Backup",

                        style =
                            MaterialTheme.typography
                                .titleLarge,

                        fontWeight =
                            FontWeight.Bold
                    )
                }
            }


            /*
             * -------------------------------------------------
             * BACKUP
             * -------------------------------------------------
             */

            item {

                Card(

                    modifier =
                        Modifier.fillMaxWidth(),

                    shape =
                        RoundedCornerShape(22.dp),

                    colors =
                        CardDefaults.cardColors(
                            containerColor =
                                MaterialTheme.colorScheme
                                    .primaryContainer
                        )
                ) {

                    Column(
                        modifier =
                            Modifier.padding(20.dp)
                    ) {

                        Text(
                            text =
                                "Backup your data",

                            style =
                                MaterialTheme.typography
                                    .titleLarge,

                            fontWeight =
                                FontWeight.Bold
                        )

                        Spacer(
                            modifier =
                                Modifier.height(8.dp)
                        )

                        Text(
                            text =
                                "Save all your FinTrack transactions to a JSON backup file. Keep this file somewhere safe so you can restore your transactions later.",

                            style =
                                MaterialTheme.typography
                                    .bodyMedium
                        )

                        Spacer(
                            modifier =
                                Modifier.height(16.dp)
                        )

                        Button(

                            onClick = {

                                val date =
                                    SimpleDateFormat(
                                        "yyyy-MM-dd",
                                        Locale.getDefault()
                                    ).format(
                                        Date()
                                    )

                                createBackupLauncher.launch(
                                    "FinTrack_Backup_$date.json"
                                )
                            },

                            modifier =
                                Modifier.fillMaxWidth(),

                            shape =
                                RoundedCornerShape(14.dp)
                        ) {

                            Text(
                                text =
                                    "Create JSON Backup"
                            )
                        }
                    }
                }
            }


            /*
             * -------------------------------------------------
             * WHAT'S INCLUDED
             * -------------------------------------------------
             */

            item {

                Card(

                    modifier =
                        Modifier.fillMaxWidth(),

                    shape =
                        RoundedCornerShape(22.dp)
                ) {

                    Column(
                        modifier =
                            Modifier.padding(20.dp)
                    ) {

                        Text(
                            text =
                                "What's included?",

                            style =
                                MaterialTheme.typography
                                    .titleMedium,

                            fontWeight =
                                FontWeight.Bold
                        )

                        Spacer(
                            modifier =
                                Modifier.height(10.dp)
                        )

                        Text(
                            text =
                                "• All transactions\n" +
                                        "• Amounts\n" +
                                        "• Income / expense type\n" +
                                        "• Categories\n" +
                                        "• Descriptions\n" +
                                        "• Transaction dates",

                            style =
                                MaterialTheme.typography
                                    .bodyMedium
                        )
                    }
                }
            }


            /*
             * -------------------------------------------------
             * RESTORE
             * -------------------------------------------------
             */

            item {

                Card(

                    modifier =
                        Modifier.fillMaxWidth(),

                    shape =
                        RoundedCornerShape(22.dp)
                ) {

                    Column(
                        modifier =
                            Modifier.padding(20.dp)
                    ) {

                        Text(
                            text =
                                "Restore data",

                            style =
                                MaterialTheme.typography
                                    .titleMedium,

                            fontWeight =
                                FontWeight.Bold
                        )

                        Spacer(
                            modifier =
                                Modifier.height(6.dp)
                        )

                        Text(
                            text =
                                "Select a FinTrack JSON backup file to restore its transactions into the app.",

                            style =
                                MaterialTheme.typography
                                    .bodyMedium,

                            color =
                                MaterialTheme.colorScheme
                                    .onSurfaceVariant
                        )

                        Spacer(
                            modifier =
                                Modifier.height(14.dp)
                        )

                        OutlinedButton(

                            onClick = {

                                restoreBackupLauncher.launch(
                                    arrayOf(
                                        "application/json",
                                        "text/json",
                                        "application/octet-stream"
                                    )
                                )
                            },

                            modifier =
                                Modifier.fillMaxWidth(),

                            shape =
                                RoundedCornerShape(14.dp)
                        ) {

                            Text(
                                text =
                                    "Restore Backup"
                            )
                        }
                    }
                }
            }


            /*
             * -------------------------------------------------
             * CSV EXPORT
             * -------------------------------------------------
             */

            item {

                Card(

                    modifier =
                        Modifier.fillMaxWidth(),

                    shape =
                        RoundedCornerShape(22.dp)
                ) {

                    Column(
                        modifier =
                            Modifier.padding(20.dp)
                    ) {

                        Text(
                            text =
                                "Export as CSV",

                            style =
                                MaterialTheme.typography
                                    .titleMedium,

                            fontWeight =
                                FontWeight.Bold
                        )

                        Spacer(
                            modifier =
                                Modifier.height(6.dp)
                        )

                        Text(
                            text =
                                "Export your transactions as a CSV file that can be opened in Excel, Google Sheets, and other spreadsheet applications.",

                            style =
                                MaterialTheme.typography
                                    .bodyMedium,

                            color =
                                MaterialTheme.colorScheme
                                    .onSurfaceVariant
                        )

                        Spacer(
                            modifier =
                                Modifier.height(14.dp)
                        )

                        OutlinedButton(

                            onClick = {

                                val date =
                                    SimpleDateFormat(
                                        "yyyy-MM-dd",
                                        Locale.getDefault()
                                    ).format(
                                        Date()
                                    )

                                exportCsvLauncher.launch(
                                    "FinTrack_Transactions_$date.csv"
                                )
                            },

                            modifier =
                                Modifier.fillMaxWidth(),

                            shape =
                                RoundedCornerShape(14.dp)
                        ) {

                            Text(
                                text =
                                    "Export CSV"
                            )
                        }
                    }
                }
            }
        }
    }
}
