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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.example.fintrack.ui.security.AppLockManager
import com.example.fintrack.ui.security.BiometricAuthenticator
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
     * ============================================================
     * STATE
     * ============================================================
     */

    var showExportWarning by remember {
        mutableStateOf(false)
    }

    var pendingExportType by remember {
        mutableStateOf<String?>(null)
    }

    var showRestoreWarning by remember {
        mutableStateOf(false)
    }

    var pendingRestoreUri by remember {
        mutableStateOf<Uri?>(null)
    }

    /*
     * Read the current App Lock setting.
     */
    val appLockManager =
        remember {
            AppLockManager(context)
        }

    var appLockEnabled by remember {
        mutableStateOf(
            appLockManager.isAppLockEnabled()
        )
    }


    /*
     * ============================================================
     * JSON BACKUP
     * ============================================================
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
     * ============================================================
     * JSON RESTORE
     * ============================================================
     */

    val restoreBackupLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.OpenDocument()
        ) { uri: Uri? ->

            if (uri != null) {

                pendingRestoreUri = uri
                showRestoreWarning = true
            }
        }


    /*
     * ============================================================
     * CSV EXPORT
     * ============================================================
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
     * ============================================================
     * SCREEN
     * ============================================================
     */

    Scaffold(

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
             * ==================================================
             * HEADER
             * ==================================================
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
             * ==================================================
             * BACKUP
             * ==================================================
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

                                pendingExportType = "JSON"
                                showExportWarning = true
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
             * ==================================================
             * WHAT'S INCLUDED
             * ==================================================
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
             * ==================================================
             * PRIVACY & SECURITY
             * ==================================================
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
                                "Privacy & Security",

                            style =
                                MaterialTheme.typography
                                    .titleMedium,

                            fontWeight =
                                FontWeight.Bold
                        )

                        Spacer(
                            modifier =
                                Modifier.height(14.dp)
                        )

                        PrivacyPoint(
                            title =
                                "Your data stays on your device",

                            description =
                                "FinTrack stores your transactions locally on this device. " +
                                        "Your financial data is not sent to a FinTrack server."
                        )

                        Spacer(
                            modifier =
                                Modifier.height(14.dp)
                        )

                        PrivacyPoint(
                            title =
                                "Automatic backup is disabled",

                            description =
                                "FinTrack does not automatically include your financial " +
                                        "transaction database in Android cloud backup or device transfer."
                        )

                        Spacer(
                            modifier =
                                Modifier.height(14.dp)
                        )

                        PrivacyPoint(
                            title =
                                "Backups are created by you",

                            description =
                                "JSON backups are created only when you explicitly choose " +
                                        "to export your data from FinTrack."
                        )

                        Spacer(
                            modifier =
                                Modifier.height(14.dp)
                        )

                        PrivacyPoint(
                            title =
                                "Keep exported files secure",

                            description =
                                "JSON and CSV exports may contain sensitive financial " +
                                        "information. Store exported files securely and avoid " +
                                        "sharing them with untrusted people or services."
                        )

                        Spacer(
                            modifier =
                                Modifier.height(20.dp)
                        )

                        /*
                         * ==================================================
                         * APP LOCK
                         * ==================================================
                         */

                        Row(

                            modifier =
                                Modifier.fillMaxWidth(),

                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Column(
                                modifier =
                                    Modifier.weight(1f)
                            ) {

                                Text(
                                    text =
                                        "App Lock",

                                    style =
                                        MaterialTheme.typography
                                            .bodyLarge,

                                    fontWeight =
                                        FontWeight.SemiBold
                                )

                                Spacer(
                                    modifier =
                                        Modifier.height(4.dp)
                                )

                                Text(
                                    text =
                                        if (appLockEnabled) {

                                            "Authentication is required when FinTrack is reopened."

                                        } else {

                                            "Require biometric or device authentication to open FinTrack."
                                        },

                                    style =
                                        MaterialTheme.typography
                                            .bodySmall,

                                    color =
                                        MaterialTheme.colorScheme
                                            .onSurfaceVariant
                                )
                            }

                            Switch(

                                checked =
                                    appLockEnabled,

                                onCheckedChange = { enabled ->

                                    /*
                                     * DataBackupScreen is hosted by
                                     * MainActivity, which is a
                                     * FragmentActivity.
                                     */
                                    val activity =
                                        context as? FragmentActivity

                                    if (activity == null) {

                                        Toast.makeText(
                                            context,
                                            "Unable to access authentication.",
                                            Toast.LENGTH_LONG
                                        ).show()

                                        return@Switch
                                    }

                                    val authenticator =
                                        BiometricAuthenticator(
                                            activity
                                        )


                                    /*
                                     * ==================================================
                                     * ENABLE APP LOCK
                                     * ==================================================
                                     */

                                    if (enabled) {

                                        /*
                                         * Check whether the device has
                                         * biometric/device authentication.
                                         */
                                        if (
                                            !authenticator.canAuthenticate()
                                        ) {

                                            Toast.makeText(
                                                context,
                                                "No supported biometric or device authentication is available.",
                                                Toast.LENGTH_LONG
                                            ).show()

                                            return@Switch
                                        }


                                        /*
                                         * Require authentication BEFORE
                                         * enabling App Lock.
                                         */
                                        authenticator.authenticate(

                                            onSuccess = {

                                                appLockManager
                                                    .enableAppLock()

                                                appLockEnabled = true

                                                Toast.makeText(
                                                    context,
                                                    "App Lock enabled",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            },

                                            onError = {

                                                /*
                                                 * Authentication failed
                                                 * or was canceled.
                                                 *
                                                 * Keep switch OFF.
                                                 */
                                                appLockEnabled = false
                                            }
                                        )

                                    } else {

                                        /*
                                         * ==================================================
                                         * DISABLE APP LOCK
                                         * ==================================================
                                         */

                                        /*
                                         * Require authentication BEFORE
                                         * disabling App Lock.
                                         */
                                        if (
                                            !authenticator.canAuthenticate()
                                        ) {

                                            Toast.makeText(
                                                context,
                                                "Authentication is required to disable App Lock.",
                                                Toast.LENGTH_LONG
                                            ).show()

                                            return@Switch
                                        }


                                        authenticator.authenticate(

                                            onSuccess = {

                                                appLockManager
                                                    .disableAppLock()

                                                appLockEnabled = false

                                                Toast.makeText(
                                                    context,
                                                    "App Lock disabled",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            },

                                            onError = {

                                                /*
                                                 * Authentication was not
                                                 * successful.
                                                 *
                                                 * Keep switch ON.
                                                 */
                                                appLockEnabled = true
                                            }
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
            }


            /*
             * ==================================================
             * RESTORE
             * ==================================================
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
             * ==================================================
             * CSV EXPORT
             * ==================================================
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

                                pendingExportType = "CSV"
                                showExportWarning = true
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


    /*
     * ============================================================
     * EXPORT WARNING
     * ============================================================
     */

    if (showExportWarning) {

        AlertDialog(

            onDismissRequest = {

                showExportWarning = false
                pendingExportType = null
            },

            title = {

                Text(
                    text =
                        "Export financial data?"
                )
            },

            text = {

                Text(
                    text =
                        "This file contains sensitive financial information " +
                                "such as transaction amounts, categories, descriptions " +
                                "and dates.\n\n" +
                                "FinTrack does not encrypt exported JSON or CSV files. " +
                                "Store the file somewhere secure and avoid sharing it " +
                                "with untrusted people or services."
                )
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        val exportType =
                            pendingExportType

                        showExportWarning = false
                        pendingExportType = null

                        when (exportType) {

                            "JSON" -> {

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
                            }

                            "CSV" -> {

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
                            }
                        }
                    }
                ) {

                    Text(
                        text =
                            "Continue"
                    )
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {

                        showExportWarning = false
                        pendingExportType = null
                    }
                ) {

                    Text(
                        text =
                            "Cancel"
                    )
                }
            }
        )
    }


    /*
     * ============================================================
     * RESTORE WARNING
     * ============================================================
     */

    if (showRestoreWarning) {

        AlertDialog(

            onDismissRequest = {

                showRestoreWarning = false
                pendingRestoreUri = null
            },

            title = {

                Text(
                    text =
                        "Restore backup?"
                )
            },

            text = {

                Text(
                    text =
                        "FinTrack will validate the selected backup " +
                                "before importing anything.\n\n" +
                                "Restored transactions will be added to your " +
                                "existing transactions. Your current data will " +
                                "not be deleted.\n\n" +
                                "Only use backup files that you trust."
                )
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        val uri =
                            pendingRestoreUri

                        showRestoreWarning = false
                        pendingRestoreUri = null

                        if (uri != null) {

                            viewModel.restoreBackup(
                                context = context,
                                uri = uri
                            ) { result ->

                                result
                                    .onSuccess { count ->

                                        val message =
                                            if (count == 0) {
                                                "Backup contains no transactions"
                                            } else {
                                                "$count transactions restored"
                                            }

                                        Toast.makeText(
                                            context,
                                            message,
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                    .onFailure { error ->

                                        Toast.makeText(
                                            context,
                                            "Restore failed: ${
                                                error.message
                                                    ?: "Invalid or unreadable backup"
                                            }",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                            }
                        }
                    }
                ) {

                    Text(
                        text =
                            "Restore"
                    )
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {

                        showRestoreWarning = false
                        pendingRestoreUri = null
                    }
                ) {

                    Text(
                        text =
                            "Cancel"
                    )
                }
            }
        )
    }
}


/*
 * ============================================================
 * PRIVACY POINT
 * ============================================================
 */

@Composable
private fun PrivacyPoint(
    title: String,
    description: String
) {

    Column {

        Text(
            text =
                title,

            style =
                MaterialTheme.typography
                    .bodyLarge,

            fontWeight =
                FontWeight.SemiBold
        )

        Spacer(
            modifier =
                Modifier.height(4.dp)
        )

        Text(
            text =
                description,

            style =
                MaterialTheme.typography
                    .bodySmall,

            color =
                MaterialTheme.colorScheme
                    .onSurfaceVariant
        )
    }
}