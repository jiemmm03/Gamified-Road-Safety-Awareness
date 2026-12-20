package com.example.gamifiedroadsafetyawareness.ui.screens

import android.Manifest
import com.example.gamifiedroadsafetyawareness.ui.theme.LocalResponsiveWindow
import com.example.gamifiedroadsafetyawareness.ui.theme.AppShapeTokens
import android.app.Activity
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.gamifiedroadsafetyawareness.auth.FirebaseIdentity
import com.example.gamifiedroadsafetyawareness.idverification.DeviceChecks
import com.example.gamifiedroadsafetyawareness.idverification.DocSide
import com.example.gamifiedroadsafetyawareness.idverification.DocumentImageProcessor
import com.example.gamifiedroadsafetyawareness.idverification.HistoryEvent
import com.example.gamifiedroadsafetyawareness.idverification.IdDocType
import com.example.gamifiedroadsafetyawareness.idverification.IdVerificationPolicy
import com.example.gamifiedroadsafetyawareness.idverification.IdVerificationRepository
import com.example.gamifiedroadsafetyawareness.idverification.OcrParser
import com.example.gamifiedroadsafetyawareness.idverification.PreparedPhoto
import com.example.gamifiedroadsafetyawareness.idverification.UserNotification
import com.example.gamifiedroadsafetyawareness.idverification.VerificationException
import com.example.gamifiedroadsafetyawareness.idverification.VerificationNotifications
import com.example.gamifiedroadsafetyawareness.idverification.VerificationRecord
import com.example.gamifiedroadsafetyawareness.idverification.VerificationStatus
import com.example.gamifiedroadsafetyawareness.ui.components.AppButton
import com.example.gamifiedroadsafetyawareness.ui.components.AppCard
import com.google.firebase.auth.FirebaseAuth
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale

/** The learner's details the ID is compared with. */
data class IdOwnerProfile(val firstName: String, val middleName: String?, val lastName: String, val dateOfBirth: LocalDate?)

private enum class FlowStep { STATUS, CONSENT, CHOOSE_TYPE, CAPTURE, SUBMITTING, DONE }

private val GREEN = Color(0xFF2E7D32)
private val AMBER = Color(0xFFB26A00)

@Composable
fun statusColor(status: VerificationStatus): Color = when (status) {
    VerificationStatus.APPROVED -> GREEN
    VerificationStatus.PENDING, VerificationStatus.UNDER_REVIEW -> AMBER
    VerificationStatus.REJECTED, VerificationStatus.RESUBMIT_REQUIRED, VerificationStatus.EXPIRED -> MaterialTheme.colorScheme.error
    VerificationStatus.NOT_SUBMITTED -> MaterialTheme.colorScheme.onSurfaceVariant
}

@Composable
fun StatusPill(status: VerificationStatus, modifier: Modifier = Modifier) {
    val color = statusColor(status)
    Text(
        text = status.label,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
        color = color,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

/** Live Firebase sign-in state: the app username of the signed-in Firebase account, or null. */
@Composable
fun rememberFirebaseUsername(): String? {
    var username by remember { mutableStateOf(FirebaseIdentity.signedInUsername()) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { username = FirebaseIdentity.signedInUsername() }
        FirebaseAuth.getInstance().addAuthStateListener(listener)
        onDispose { FirebaseAuth.getInstance().removeAuthStateListener(listener) }
    }
    return username
}

private fun formatMillis(millis: Long?): String =
    millis?.let { SimpleDateFormat("MMM d, yyyy h:mm a", Locale.getDefault()).format(Date(it)) } ?: ""

@Composable
fun IdVerificationScreen(
    username: String,
    owner: IdOwnerProfile,
    onRelogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember { IdVerificationRepository() }
    val firebaseUser = rememberFirebaseUsername()
    val linked = firebaseUser == username
    val uid = if (linked) FirebaseIdentity.currentUid() else null

    val record by remember(uid) { uid?.let { repo.observeRecord(it) } ?: kotlinx.coroutines.flow.flowOf(null) }.collectAsState(initial = null)
    val notifications by remember(uid) { uid?.let { repo.observeNotifications(it) } ?: kotlinx.coroutines.flow.flowOf(emptyList()) }.collectAsState(initial = emptyList())
    val history by remember(uid) { uid?.let { repo.observeHistory(it) } ?: kotlinx.coroutines.flow.flowOf(emptyList()) }.collectAsState(initial = emptyList())
    val status = record?.status ?: VerificationStatus.NOT_SUBMITTED

    var step by remember { mutableStateOf(FlowStep.STATUS) }
    var consentChecked by remember { mutableStateOf(false) }
    var docType by remember { mutableStateOf<IdDocType?>(null) }
    var front by remember { mutableStateOf<PreparedPhoto?>(null) }
    var back by remember { mutableStateOf<PreparedPhoto?>(null) }
    var processingSide by remember { mutableStateOf<DocSide?>(null) }
    var pendingSide by remember { mutableStateOf(DocSide.FRONT) }
    var progress by remember { mutableFloatStateOf(0f) }
    var serverStep by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var resultFlags by remember { mutableStateOf<List<String>>(emptyList()) }
    var confirmSubmit by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }

    // Ask once for permission to show status notifications (Android 13+).
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(Unit) {
        VerificationNotifications.ensureChannel(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Seeing the list marks the updates as read.
    LaunchedEffect(uid, notifications) {
        val unread = notifications.filter { !it.read }.map { it.id }
        if (uid != null && unread.isNotEmpty()) repo.markRead(uid, unread)
    }

    fun handlePhoto(uri: Uri?) {
        val side = pendingSide
        if (uri == null) return
        processingSide = side
        errorMessage = null
        scope.launch {
            try {
                val photo = DocumentImageProcessor.prepare(context, uri)
                if (side == DocSide.FRONT) front = photo else back = photo
            } catch (e: Exception) {
                errorMessage = "That photo could not be opened. Please try again."
            } finally {
                processingSide = null
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { handlePhoto(it) }
    val scannerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            handlePhoto(GmsDocumentScanningResult.fromActivityResultIntent(result.data)?.pages?.firstOrNull()?.imageUri)
        }
    }
    // Created on first use, not when the screen opens: if ML Kit or Google Play services is not
    // ready, the learner can still pick a photo instead of the screen failing.
    val scanner = remember { lazy {
        runCatching {
            GmsDocumentScanning.getClient(
                GmsDocumentScannerOptions.Builder()
                    .setGalleryImportAllowed(true)
                    .setPageLimit(1)
                    .setResultFormats(GmsDocumentScannerOptions.RESULT_FORMAT_JPEG)
                    .setScannerMode(GmsDocumentScannerOptions.SCANNER_MODE_FULL)
                    .build()
            )
        }.getOrNull()
    } }

    fun capture(side: DocSide) {
        pendingSide = side
        val activity = context as? Activity ?: generateSequence(context) { (it as? android.content.ContextWrapper)?.baseContext }
            .filterIsInstance<Activity>().firstOrNull()
        val client = scanner.value
        if (activity == null || client == null) {
            galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            return
        }
        client.getStartScanIntent(activity)
            .addOnSuccessListener { scannerLauncher.launch(IntentSenderRequest.Builder(it).build()) }
            .addOnFailureListener {
                // Scanner needs Google Play services; fall back to picking a photo.
                galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
    }

    fun submitNow() {
        val type = docType ?: return
        val f = front ?: return
        val id = uid ?: return
        step = FlowStep.SUBMITTING
        progress = 0f
        serverStep = false
        errorMessage = null
        scope.launch {
            try {
                val checks = DeviceChecks.combine(
                    OcrParser.parse(f.ocrText, owner.firstName, owner.middleName, owner.lastName, owner.dateOfBirth),
                    back?.let { OcrParser.parse(it.ocrText, owner.firstName, owner.middleName, owner.lastName, owner.dateOfBirth) }
                )
                resultFlags = repo.submit(id, type, f.jpeg, back?.jpeg, checks) { p ->
                    progress = p
                    if (p >= 1f) serverStep = true
                }
                front = null
                back = null
                step = FlowStep.DONE
            } catch (e: VerificationException) {
                errorMessage = e.message
                step = FlowStep.CAPTURE
            } catch (e: Exception) {
                errorMessage = "Something went wrong. Please try again."
                step = FlowStep.CAPTURE
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = LocalResponsiveWindow.current.horizontalPadding, vertical = LocalResponsiveWindow.current.verticalPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Identity Verification",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.semantics { heading() }
        )

        if (!linked) {
            NoticeCard(
                icon = Icons.Rounded.Info,
                title = "Sign in again to continue",
                body = "For your security, ID verification needs a fresh sign-in on this phone. Log out, then log in with your username and password. If you just logged in, wait a few seconds.",
                actionLabel = "Log out now",
                onAction = onRelogin
            )
            return@Column
        }

        errorMessage?.let {
            Text(
                it,
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(AppShapeTokens.RadiusMd)
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .padding(12.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite }
            )
        }

        when (step) {
            FlowStep.STATUS -> {
                StatusCard(record, status)
                if (status.canSubmit) {
                    AppButton(
                        text = when (status) {
                            VerificationStatus.PENDING, VerificationStatus.UNDER_REVIEW -> "Replace submitted ID"
                            VerificationStatus.NOT_SUBMITTED -> "Verify my identity"
                            else -> "Submit a new ID"
                        },
                        onClick = { errorMessage = null; step = FlowStep.CONSENT }
                    )
                }
                UpdatesCard(notifications)
                HistoryCard(history)
                if (record != null && status != VerificationStatus.NOT_SUBMITTED || history.isNotEmpty()) {
                    OutlinedButton(
                        onClick = { confirmDelete = true },
                        enabled = !deleting,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (deleting) "Deleting…" else "Delete my ID photos")
                    }
                }
            }

            FlowStep.CONSENT -> {
                ConsentCard(consentChecked, onCheckedChange = { consentChecked = it })
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = { step = FlowStep.STATUS }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Cancel") }
                    Button(
                        onClick = { step = FlowStep.CHOOSE_TYPE },
                        enabled = consentChecked,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) { Text("I agree, continue") }
                }
            }

            FlowStep.CHOOSE_TYPE -> {
                Text("Which ID will you submit?", style = MaterialTheme.typography.titleMedium)
                DocTypeOption(IdDocType.DRIVERS_LICENSE, Icons.Rounded.Badge, "Front and back", docType == IdDocType.DRIVERS_LICENSE) { docType = it }
                DocTypeOption(IdDocType.STUDENT_ID, Icons.Rounded.School, "Front required, back optional", docType == IdDocType.STUDENT_ID) { docType = it }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = { step = FlowStep.CONSENT }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Back") }
                    Button(onClick = { step = FlowStep.CAPTURE }, enabled = docType != null, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Next") }
                }
            }

            FlowStep.CAPTURE -> {
                val type = docType ?: IdDocType.STUDENT_ID
                Text(
                    "Place the ID on a flat, dark surface in good light. The camera finds the edges and crops it for you. You can also import a photo you already have.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                PhotoSlot(
                    title = "Front of ${type.label}",
                    required = true,
                    photo = front,
                    processing = processingSide == DocSide.FRONT,
                    onCapture = { capture(DocSide.FRONT) },
                    onRemove = { front = null }
                )
                PhotoSlot(
                    title = "Back of ${type.label}",
                    required = type.needsBack,
                    photo = back,
                    processing = processingSide == DocSide.BACK,
                    onCapture = { capture(DocSide.BACK) },
                    onRemove = { back = null }
                )
                val ready = front?.quality?.canSubmit == true &&
                    (!type.needsBack || back?.quality?.canSubmit == true) &&
                    (back == null || back?.quality?.canSubmit == true) &&
                    processingSide == null
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = { step = FlowStep.CHOOSE_TYPE }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Back") }
                    Button(onClick = { confirmSubmit = true }, enabled = ready, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Submit") }
                }
            }

            FlowStep.SUBMITTING -> {
                AppCard(modifier = Modifier.fillMaxWidth(), elevation = 2) {
                    Column(Modifier.padding(16.dp).semantics { liveRegion = LiveRegionMode.Polite }) {
                        Text(if (serverStep) "Checking your photos…" else "Uploading securely…", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(12.dp))
                        if (serverStep) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        else LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(6.dp))
                        Text(if (serverStep) "This can take a few seconds." else "${(progress * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            FlowStep.DONE -> {
                NoticeCard(
                    icon = Icons.Rounded.CheckCircle,
                    title = "ID submitted",
                    body = "Thank you. A municipal reviewer will check your ID. You will get a notification when it is reviewed." +
                        if (resultFlags.isNotEmpty()) " Some details could not be confirmed automatically; the reviewer will check them by hand." else "",
                    actionLabel = "Done",
                    onAction = { step = FlowStep.STATUS; docType = null; consentChecked = false }
                )
            }
        }
    }

    if (confirmSubmit) {
        AlertDialog(
            onDismissRequest = { confirmSubmit = false },
            title = { Text("Submit your ID?") },
            text = {
                Text(
                    if (status == VerificationStatus.PENDING || status == VerificationStatus.UNDER_REVIEW)
                        "This replaces the ID you already sent. The reviewer will see the new one."
                    else "Your photos will be sent securely to the Municipality of Dagami for review."
                )
            },
            confirmButton = { TextButton(onClick = { confirmSubmit = false; submitNow() }) { Text("Submit") } },
            dismissButton = { TextButton(onClick = { confirmSubmit = false }) { Text("Cancel") } }
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete your ID photos?") },
            text = { Text("All photos you submitted will be permanently deleted and your status will go back to Not submitted. A record that you deleted them is kept for security.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    deleting = true
                    scope.launch {
                        try {
                            repo.deleteMyDocuments()
                        } catch (e: VerificationException) {
                            errorMessage = e.message
                        } finally {
                            deleting = false
                        }
                    }
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Keep") } }
        )
    }
}

@Composable
private fun StatusCard(record: VerificationRecord?, status: VerificationStatus) {
    AppCard(modifier = Modifier.fillMaxWidth(), elevation = 2) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = when (status) {
                        VerificationStatus.APPROVED -> Icons.Rounded.CheckCircle
                        VerificationStatus.PENDING, VerificationStatus.UNDER_REVIEW -> Icons.Rounded.HourglassTop
                        VerificationStatus.NOT_SUBMITTED -> Icons.Rounded.Info
                        else -> Icons.Rounded.Warning
                    },
                    contentDescription = null,
                    tint = statusColor(status)
                )
                Spacer(Modifier.width(8.dp))
                Text("Status", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                StatusPill(status)
            }
            Text(
                when (status) {
                    VerificationStatus.NOT_SUBMITTED -> "Verifying your identity is optional. Submit a driver's license or student ID to get a verified badge."
                    VerificationStatus.PENDING -> "Your ${record?.docType?.label ?: "ID"} was received and is waiting for a reviewer."
                    VerificationStatus.UNDER_REVIEW -> "A reviewer is checking your ${record?.docType?.label ?: "ID"} now."
                    VerificationStatus.APPROVED -> "Your identity is verified." + (record?.expiresOn?.let { " Your ID expires on $it." } ?: "")
                    VerificationStatus.REJECTED -> "Your ID was not approved. Reason: ${record?.rejectionReason ?: "not given"}"
                    VerificationStatus.RESUBMIT_REQUIRED -> "Please submit your ID again. Reason: ${record?.rejectionReason ?: "not given"}"
                    VerificationStatus.EXPIRED -> "Your verified ID has expired. Please submit a valid ID."
                },
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun ConsentCard(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    AppCard(modifier = Modifier.fillMaxWidth(), elevation = 2) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Privacy notice", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            for ((heading, text) in PRIVACY_NOTICE) {
                Text(heading, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                Text(text, style = MaterialTheme.typography.bodySmall)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(selected = checked, onClick = { onCheckedChange(!checked) }, role = Role.Checkbox)
                    .padding(vertical = 4.dp)
            ) {
                Checkbox(checked = checked, onCheckedChange = null)
                Spacer(Modifier.width(8.dp))
                Text("I have read this notice and I agree to submit my ID for verification.", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

/** Shown before any ID is collected (Data Privacy Act of 2012, R.A. 10173). Draft for the LGU's DPO to confirm. */
private val PRIVACY_NOTICE = listOf(
    "What we collect" to "Photos of the front and back of your driver's license or student ID, and details read from them on your phone: whether your name matches, your date of birth, the expiry date and the last 4 characters of the ID number. The full ID number is not stored.",
    "Why" to "Only to confirm that you are the person registered for road safety training with the Municipality of Dagami.",
    "Who can see it" to "Only authorized municipal reviewers. Every time a reviewer opens your ID, it is recorded. Your photos are never public and are not shared with other users.",
    "How long we keep it" to "Photos are deleted ${IdVerificationPolicy.RETENTION_DAYS_APPROVED} days after approval, ${IdVerificationPolicy.RETENTION_DAYS_REJECTED} days after rejection, and ${IdVerificationPolicy.RETENTION_DAYS_SUPERSEDED} days after you replace them. The record of the decision is kept with your account.",
    "Your rights" to "You may access, correct or delete your data, or withdraw this consent at any time. Use \"Delete my ID photos\" on this screen, or contact the Municipality of Dagami's Data Protection Officer. Submitting an ID is optional."
)

@Composable
private fun DocTypeOption(type: IdDocType, icon: ImageVector, hint: String, selected: Boolean, onSelect: (IdDocType) -> Unit) {
    val border = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(AppShapeTokens.RadiusMd)
            .border(if (selected) 2.dp else 1.dp, border, AppShapeTokens.RadiusMd)
            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
            .selectable(selected = selected, onClick = { onSelect(type) }, role = Role.RadioButton)
            .padding(14.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(type.label, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            Text(hint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        RadioButton(selected = selected, onClick = null)
    }
}

@Composable
private fun PhotoSlot(
    title: String,
    required: Boolean,
    photo: PreparedPhoto?,
    processing: Boolean,
    onCapture: () -> Unit,
    onRemove: () -> Unit
) {
    AppCard(modifier = Modifier.fillMaxWidth(), elevation = 2) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1f))
                Text(if (required) "Required" else "Optional", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            when {
                processing -> Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Checking photo quality…", style = MaterialTheme.typography.bodySmall)
                }
                photo == null -> Button(onClick = onCapture, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Scan or import")
                }
                else -> {
                    Image(
                        bitmap = photo.preview.asImageBitmap(),
                        contentDescription = "$title preview",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 220.dp)
                            .clip(AppShapeTokens.RadiusMd)
                    )
                    val q = photo.quality
                    if (q.blocking.isEmpty() && q.warnings.isEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = GREEN, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Photo looks clear.", style = MaterialTheme.typography.bodySmall, color = GREEN)
                        }
                    }
                    for (issue in q.blocking) {
                        Text("✕ ${issue.message}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                    for (issue in q.warnings) {
                        Text("! ${issue.message}", style = MaterialTheme.typography.bodySmall, color = AMBER)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onCapture, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Retake / replace") }
                        TextButton(onClick = onRemove, modifier = Modifier.heightIn(min = 48.dp)) { Text("Remove") }
                    }
                }
            }
        }
    }
}

@Composable
private fun UpdatesCard(notifications: List<UserNotification>) {
    if (notifications.isEmpty()) return
    AppCard(modifier = Modifier.fillMaxWidth(), elevation = 2) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text("Updates", style = MaterialTheme.typography.titleMedium)
            }
            for (n in notifications.take(10)) {
                Column {
                    Text(n.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = if (n.read) FontWeight.Normal else FontWeight.Bold))
                    Text(n.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatMillis(n.createdAtMillis), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun HistoryCard(history: List<HistoryEvent>, title: String = "History") {
    if (history.isEmpty()) return
    AppCard(modifier = Modifier.fillMaxWidth(), elevation = 2) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            for (e in history.take(20)) {
                val what = when (e.type) {
                    "SUBMITTED" -> "ID submitted"
                    "REPLACED" -> "ID replaced with a new one"
                    "STATUS_CHANGED" -> "Status: ${VerificationStatus.from(e.toStatus).label}"
                    "DECISION" -> "Decision: ${VerificationStatus.from(e.toStatus).label}"
                    "DOCUMENTS_DELETED" -> "ID photos deleted"
                    else -> e.type
                }
                Column {
                    Text(what, style = MaterialTheme.typography.bodyMedium)
                    e.reason?.let { Text("Reason: $it", style = MaterialTheme.typography.bodySmall) }
                    Text(
                        listOfNotNull(formatMillis(e.atMillis).ifBlank { null }, e.by?.let { "by $it" }).joinToString(" · "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun NoticeCard(icon: ImageVector, title: String, body: String, actionLabel: String, onAction: () -> Unit) {
    AppCard(modifier = Modifier.fillMaxWidth(), elevation = 2) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            }
            Text(body, style = MaterialTheme.typography.bodyMedium)
            AppButton(text = actionLabel, onClick = onAction)
        }
    }
}
