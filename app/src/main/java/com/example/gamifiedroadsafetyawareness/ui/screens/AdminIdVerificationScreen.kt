package com.example.gamifiedroadsafetyawareness.ui.screens

import android.graphics.Bitmap
import com.example.gamifiedroadsafetyawareness.ui.theme.LocalResponsiveWindow
import com.example.gamifiedroadsafetyawareness.ui.theme.AppShapeTokens
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.gamifiedroadsafetyawareness.auth.FirebaseIdentity
import com.example.gamifiedroadsafetyawareness.auth.RegistrationRules
import com.example.gamifiedroadsafetyawareness.idverification.DocSide
import com.example.gamifiedroadsafetyawareness.idverification.FlagLabels
import com.example.gamifiedroadsafetyawareness.idverification.IdDocType
import com.example.gamifiedroadsafetyawareness.idverification.IdVerificationRepository
import com.example.gamifiedroadsafetyawareness.idverification.NameMatch
import com.example.gamifiedroadsafetyawareness.idverification.ReviewerRole
import com.example.gamifiedroadsafetyawareness.idverification.SubmissionDetail
import com.example.gamifiedroadsafetyawareness.idverification.VerificationException
import com.example.gamifiedroadsafetyawareness.idverification.VerificationRecord
import com.example.gamifiedroadsafetyawareness.idverification.VerificationStatus
import com.example.gamifiedroadsafetyawareness.security.SecureDialogWindowEffect
import com.example.gamifiedroadsafetyawareness.ui.components.AppCard
import com.example.gamifiedroadsafetyawareness.ui.components.WrapRow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

private val TABS = listOf(
    VerificationStatus.PENDING,
    VerificationStatus.UNDER_REVIEW,
    VerificationStatus.APPROVED,
    VerificationStatus.REJECTED,
    VerificationStatus.RESUBMIT_REQUIRED,
    VerificationStatus.EXPIRED
)

private enum class DecisionKind(val wire: String, val title: String, val needsReason: Boolean) {
    APPROVE("APPROVE", "Approve this ID?", false),
    REJECT("REJECT", "Reject this ID?", true),
    RESUBMIT("REQUEST_RESUBMISSION", "Ask for a new photo?", true)
}

private val QUICK_REASONS = listOf(
    "Photo is blurry or unreadable",
    "Part of the ID is cut off",
    "Name does not match the profile",
    "Date of birth does not match the profile",
    "The ID has expired",
    "This is not an accepted ID type"
)

@Composable
fun AdminIdVerificationScreen(
    username: String,
    onRelogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val repo = remember { IdVerificationRepository() }
    val firebaseUser = rememberFirebaseUsername()
    val uid = if (firebaseUser == username) FirebaseIdentity.currentUid() else null
    var role by remember { mutableStateOf<ReviewerRole?>(null) }
    var roleChecked by remember { mutableStateOf(false) }
    LaunchedEffect(uid) {
        roleChecked = false
        role = uid?.let { repo.reviewerRole(it) }
        roleChecked = true
    }

    Box(modifier = modifier.fillMaxSize()) {
        when {
            uid == null -> AccessCard(
                title = "Sign in again to review IDs",
                body = "ID review needs a fresh sign-in on this phone. Log out, then log in with your username and password.",
                actionLabel = "Log out now",
                onAction = onRelogin
            )
            !roleChecked -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            role == null -> AccessCard(
                title = "Not authorized to review IDs",
                body = "Your account is not on the ID reviewer list yet. Ask the system owner to add it using the admin setup tool, with this reviewer ID:\n\n$uid",
                actionLabel = null,
                onAction = {}
            )
            else -> ReviewerHome(repo, reviewerUid = uid)
        }
    }
}

@Composable
private fun AccessCard(title: String, body: String, actionLabel: String?, onAction: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = LocalResponsiveWindow.current.horizontalPadding, vertical = LocalResponsiveWindow.current.verticalPadding)) {
        AppCard(modifier = Modifier.fillMaxWidth(), elevation = 2) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }
                Text(body, style = MaterialTheme.typography.bodyMedium)
                if (actionLabel != null) Button(onClick = onAction, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(actionLabel) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReviewerHome(repo: IdVerificationRepository, reviewerUid: String) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var query by rememberSaveable { mutableStateOf("") }
    var selected by remember { mutableStateOf<VerificationRecord?>(null) }
    var counts by remember { mutableStateOf<Map<VerificationStatus, Long>>(emptyMap()) }
    var refreshKey by remember { mutableIntStateOf(0) }
    val status = TABS[tab]
    val queue by remember(status) { repo.observeQueue(status) }.collectAsState(initial = emptyList())

    LaunchedEffect(tab, refreshKey, queue?.size) { counts = repo.countByStatus() }

    val open = selected
    if (open != null) {
        BackHandler { selected = null; refreshKey++ }
        ReviewDetail(repo, open, reviewerUid, onClose = { selected = null; refreshKey++ })
        return
    }

    Column(Modifier.fillMaxSize()) {
        ScrollableTabRow(selectedTabIndex = tab, edgePadding = 8.dp) {
            TABS.forEachIndexed { i, s ->
                Tab(
                    selected = tab == i,
                    onClick = { tab = i },
                    text = { Text("${s.label} (${counts[s] ?: 0})", maxLines = 1) }
                )
            }
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            placeholder = { Text("Search by name or username") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = LocalResponsiveWindow.current.horizontalPadding, vertical = 8.dp)
        )
        val list = queue
        when {
            list == null -> Text(
                "The list could not be loaded. Check the connection, or that the database indexes are deployed.",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(16.dp)
            )
            else -> {
                val q = query.trim().lowercase()
                val shown = if (q.isEmpty()) list else list.filter { it.searchName.contains(q) || it.username.contains(q) }
                if (shown.isEmpty()) {
                    Text(
                        if (q.isEmpty()) "No IDs in \"${status.label}\"." else "No match for \"$query\".",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = LocalResponsiveWindow.current.horizontalPadding, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(shown, key = { it.uid }) { record ->
                        QueueRow(record) { selected = record }
                    }
                }
            }
        }
    }
}

@Composable
private fun QueueRow(record: VerificationRecord, onClick: () -> Unit) {
    AppCard(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick), elevation = 1) {
        Row(Modifier.padding(14.dp).heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(record.displayName.ifBlank { record.username }, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Text(
                    "@${record.username} · ${record.docType?.label ?: "ID"} · v${record.version}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                record.updatedAtMillis?.let {
                    Text(formatTime(it), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (record.flagCount > 0) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Flag, contentDescription = "Flags", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                    Text("${record.flagCount}", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

private fun formatTime(millis: Long): String =
    java.text.SimpleDateFormat("MMM d, yyyy h:mm a", java.util.Locale.getDefault()).format(java.util.Date(millis))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReviewDetail(repo: IdVerificationRepository, initial: VerificationRecord, reviewerUid: String, onClose: () -> Unit) {
    val scope = rememberCoroutineScope()
    val liveRecord by remember(initial.uid) { repo.observeRecord(initial.uid) }.collectAsState(initial = initial)
    val record = liveRecord ?: initial
    val submissionId = record.currentSubmissionId
    val submission by remember(initial.uid, submissionId) {
        submissionId?.let { repo.observeSubmission(initial.uid, it) } ?: flowOf(null)
    }.collectAsState(initial = null)
    val notes by remember(initial.uid, submissionId) {
        submissionId?.let { repo.observeNotes(initial.uid, it) } ?: flowOf(emptyList())
    }.collectAsState(initial = emptyList())
    val history by remember(initial.uid) { repo.observeHistory(initial.uid) }.collectAsState(initial = emptyList())

    val images = remember { mutableStateMapOf<DocSide, Bitmap>() }
    var imageError by remember { mutableStateOf<String?>(null) }
    var zoomed by remember { mutableStateOf<Bitmap?>(null) }
    var decision by remember { mutableStateOf<DecisionKind?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var noteText by remember { mutableStateOf("") }

    // Load the photos through the audited server function (this also moves Pending to Under Review).
    LaunchedEffect(submission?.id, submission?.imagesDeleted) {
        val sub = submission ?: return@LaunchedEffect
        if (sub.imagesDeleted) return@LaunchedEffect
        for (side in sub.sides) {
            if (images.containsKey(side)) continue
            try {
                val bytes = repo.fetchImage(initial.uid, sub.id, side)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.let { images[side] = it }
            } catch (e: VerificationException) {
                imageError = e.message
            }
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = LocalResponsiveWindow.current.horizontalPadding, vertical = LocalResponsiveWindow.current.verticalPadding), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onClose) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to list") }
            Column(Modifier.weight(1f)) {
                Text(record.displayName.ifBlank { record.username }, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                Text("@${record.username} · ${record.docType?.label ?: "ID"} · version ${record.version}", style = MaterialTheme.typography.bodySmall)
            }
            StatusPill(record.status)
        }

        message?.let {
            Text(it, modifier = Modifier.fillMaxWidth().clip(AppShapeTokens.RadiusMd).background(MaterialTheme.colorScheme.secondaryContainer).padding(12.dp))
        }

        val sub = submission
        if (sub == null) {
            Text(if (submissionId == null) "No document on file." else "Loading…", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            // Photos
            AppCard(modifier = Modifier.fillMaxWidth(), elevation = 2) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Photos (tap to zoom)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    if (sub.imagesDeleted) Text("Photos were deleted under the retention policy or at the person's request.", style = MaterialTheme.typography.bodySmall)
                    imageError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                    for (side in sub.sides) {
                        Text(side.label, style = MaterialTheme.typography.labelLarge)
                        val bmp = images[side]
                        if (bmp != null) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "${side.label} of the ID",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxWidth().heightIn(max = 240.dp).clip(AppShapeTokens.RadiusSm).clickable { zoomed = bmp }
                            )
                        } else if (!sub.imagesDeleted) {
                            Box(Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                        }
                        sub.quality[side]?.let { q ->
                            Text("${q.width}×${q.height} px · sharpness ${q.blurVariance} · brightness ${q.meanBrightness}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            ComparisonCard(sub)
            FlagsCard(sub.flags)

            sub.decision?.let { d ->
                AppCard(modifier = Modifier.fillMaxWidth(), elevation = 2) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Decision", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        Text("${d.decision} by ${d.reviewerUsername}${d.decidedAtMillis?.let { " · " + formatTime(it) } ?: ""}", style = MaterialTheme.typography.bodySmall)
                        d.reason?.let { Text("Reason: $it", style = MaterialTheme.typography.bodySmall) }
                        d.expiresOn?.let { Text("Expires on $it", style = MaterialTheme.typography.bodySmall) }
                    }
                }
            }

            // Notes
            AppCard(modifier = Modifier.fillMaxWidth(), elevation = 2) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Reviewer notes", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    if (notes.isEmpty()) Text("No notes yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    for (n in notes) {
                        Text(n.text, style = MaterialTheme.typography.bodyMedium)
                        Text("${n.by}${n.atMillis?.let { " · " + formatTime(it) } ?: ""}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it.take(1000) },
                        placeholder = { Text("Add a note for other reviewers") },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = {
                            val text = noteText.trim()
                            busy = true
                            scope.launch {
                                try {
                                    repo.addNote(initial.uid, sub.id, text)
                                    noteText = ""
                                } catch (e: VerificationException) {
                                    message = e.message
                                } finally {
                                    busy = false
                                }
                            }
                        },
                        enabled = noteText.isNotBlank() && !busy,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("Save note") }
                }
            }

            val decidable = (record.status == VerificationStatus.PENDING || record.status == VerificationStatus.UNDER_REVIEW) &&
                record.uid != reviewerUid
            if (decidable) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { decision = DecisionKind.APPROVE },
                        enabled = !busy,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                    ) { Text("Approve") }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { decision = DecisionKind.RESUBMIT }, enabled = !busy, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) { Text("Ask to resubmit") }
                        Button(
                            onClick = { decision = DecisionKind.REJECT },
                            enabled = !busy,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                        ) { Text("Reject") }
                    }
                }
            } else if (record.uid == reviewerUid) {
                Text("You cannot review your own ID.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        HistoryCard(history, title = "Verification history")
    }

    zoomed?.let { bmp -> ZoomDialog(bmp) { zoomed = null } }

    decision?.let { kind ->
        val sub = submission
        if (sub != null) {
            DecisionDialog(
                kind = kind,
                submission = sub,
                busy = busy,
                onDismiss = { decision = null },
                onConfirm = { reason, expiresOn ->
                    busy = true
                    scope.launch {
                        try {
                            repo.review(initial.uid, sub.id, kind.wire, reason, null, expiresOn)
                            message = when (kind) {
                                DecisionKind.APPROVE -> "Approved. The learner has been notified."
                                DecisionKind.REJECT -> "Rejected. The learner has been notified with your reason."
                                DecisionKind.RESUBMIT -> "The learner has been asked to submit a new photo."
                            }
                            decision = null
                        } catch (e: VerificationException) {
                            message = e.message
                            decision = null
                        } finally {
                            busy = false
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun ComparisonCard(sub: SubmissionDetail) {
    val today = RegistrationRules.todayInPhilippines()
    val profileDob = sub.profile.dateOfBirth
    val age = profileDob?.let { runCatching { RegistrationRules.ageOn(LocalDate.parse(it), today) }.getOrNull() }
    val d = sub.deviceChecks
    AppCard(modifier = Modifier.fillMaxWidth(), elevation = 2) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Compare with the profile", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            Text("\"Read from ID\" values come from the learner's phone and are only hints. Check them against the photo.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            CompareRow("Field", "Profile", "Read from ID", header = true)
            CompareRow(
                "Name",
                sub.profile.fullName.ifBlank { "—" },
                when (d.nameMatch) {
                    NameMatch.MATCH -> "Matches"
                    NameMatch.PARTIAL -> "Partly matches"
                    NameMatch.NO_MATCH -> "Does not match"
                    NameMatch.UNKNOWN -> "Not read"
                },
                warn = d.nameMatch == NameMatch.NO_MATCH || d.nameMatch == NameMatch.PARTIAL
            )
            CompareRow("Date of birth", profileDob ?: "—", d.dobFound ?: "Not found", warn = d.dobFound != null && d.dobFound != profileDob)
            CompareRow("Age", age?.toString() ?: "—", d.dobFound?.let { runCatching { RegistrationRules.ageOn(LocalDate.parse(it), today).toString() }.getOrNull() } ?: "—")
            CompareRow("Expiry", "—", d.expiryFound ?: "Not found", warn = d.expiryFound != null && d.expiryFound < today.toString())
            CompareRow("ID number", "—", d.idNumberLast4?.let { "••••$it" } ?: "Not found")
        }
    }
}

@Composable
private fun CompareRow(label: String, profile: String, read: String, header: Boolean = false, warn: Boolean = false) {
    val style = if (header) MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold) else MaterialTheme.typography.bodySmall
    Row(Modifier.fillMaxWidth()) {
        Text(label, style = style, modifier = Modifier.weight(0.9f))
        Text(profile, style = style, modifier = Modifier.weight(1.2f))
        Text(read, style = style, color = if (warn) MaterialTheme.colorScheme.error else Color.Unspecified, modifier = Modifier.weight(1.1f))
    }
}

@Composable
private fun FlagsCard(flags: List<String>) {
    AppCard(modifier = Modifier.fillMaxWidth(), elevation = 2) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Automatic checks", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            if (flags.isEmpty()) {
                Text("No problems found. You still need to check the photos yourself.", style = MaterialTheme.typography.bodySmall)
            }
            for (f in flags) {
                val red = FlagLabels.isSuspicious(f)
                Text(
                    (if (red) "⚠ " else "• ") + FlagLabels.label(f),
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = if (red) FontWeight.Bold else FontWeight.Normal),
                    color = if (red) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun ZoomDialog(bitmap: Bitmap, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        SecureDialogWindowEffect()
        var scale by remember { mutableFloatStateOf(1f) }
        var offset by remember { mutableStateOf(Offset.Zero) }
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Zoomed ID photo. Pinch to zoom, drag to move.",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            scale = (scale * zoom).coerceIn(1f, 6f)
                            offset = if (scale == 1f) Offset.Zero else offset + pan
                        }
                    }
                    .graphicsLayer(scaleX = scale, scaleY = scale, translationX = offset.x, translationY = offset.y)
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.align(Alignment.TopEnd).padding(12.dp).background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(50))
            ) { Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DecisionDialog(
    kind: DecisionKind,
    submission: SubmissionDetail,
    busy: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (reason: String?, expiresOn: String?) -> Unit
) {
    SecureDialogWindowEffect()
    val today = RegistrationRules.todayInPhilippines()
    val needsExpiry = kind == DecisionKind.APPROVE && submission.docType == IdDocType.DRIVERS_LICENSE
    var reason by remember { mutableStateOf("") }
    var expiresOn by remember { mutableStateOf(submission.deviceChecks.expiryFound?.takeIf { it >= today.toString() }) }
    var pickDate by remember { mutableStateOf(false) }
    val reasonOk = !kind.needsReason || reason.trim().length >= 5
    val expiryOk = !needsExpiry || expiresOn != null

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text(kind.title) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (kind == DecisionKind.APPROVE) {
                    Text("Approve only after checking the photos against the profile yourself. The learner will be told their ID is verified.")
                    if (submission.flags.any(FlagLabels::isSuspicious)) {
                        Text("This ID has warnings. Make sure you checked them.", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                    }
                }
                if (needsExpiry || kind == DecisionKind.APPROVE) {
                    OutlinedButton(onClick = { pickDate = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                        Text(expiresOn?.let { "Expiry date: $it" } ?: if (needsExpiry) "Set the license expiry date (required)" else "Set an expiry date (optional)")
                    }
                }
                if (kind.needsReason) {
                    Text("The learner will see this reason.", style = MaterialTheme.typography.bodySmall)
                    WrapRow(horizontalSpacing = 6.dp, verticalSpacing = 0.dp) {
                        for (r in QUICK_REASONS) {
                            AssistChip(onClick = { reason = r }, label = { Text(r, style = MaterialTheme.typography.labelSmall) })
                        }
                    }
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it.take(500) },
                        label = { Text("Reason (required)") },
                        isError = reason.isNotEmpty() && !reasonOk,
                        supportingText = { Text("At least 5 characters · ${reason.length}/500") },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(reason.trim().ifBlank { null }, expiresOn) }, enabled = reasonOk && expiryOk && !busy) {
                Text(if (busy) "Saving…" else when (kind) {
                    DecisionKind.APPROVE -> "Approve"
                    DecisionKind.REJECT -> "Reject"
                    DecisionKind.RESUBMIT -> "Send request"
                })
            }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !busy) { Text("Cancel") } }
    )

    if (pickDate) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = expiresOn?.let { LocalDate.parse(it).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli() },
            yearRange = today.year..(today.year + 15),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) =
                    !Instant.ofEpochMilli(utcTimeMillis).atZone(ZoneOffset.UTC).toLocalDate().isBefore(today)
            }
        )
        DatePickerDialog(
            onDismissRequest = { pickDate = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { expiresOn = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toString() }
                    pickDate = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { pickDate = false }) { Text("Cancel") } }
        ) { DatePicker(state = state) }
    }
}
