package com.carefollow.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carefollow.app.navigation.CareFollowRoutes
import com.carefollow.app.ui.theme.*

@Composable
fun CareFollowCard(
    modifier: Modifier = Modifier,
    containerColor: Color = SurfaceContainerLowest,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        tonalElevation = 0.dp,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            content = content
        )
    }
}

@Composable
fun StatusPill(
    text: String,
    backgroundColor: Color = SecondaryContainer,
    contentColor: Color = OnSecondaryContainer,
    icon: ImageVector? = null
) {
    Surface(
        shape = CircleShape,
        color = backgroundColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientTopBar(
    subtitle: String,
    patientInitials: String = "EM",
    onSwitchRole: () -> Unit,
    onOpenProfile: () -> Unit,
    onRefresh: () -> Unit = {}
) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Surface.copy(alpha = 0.94f)
        ),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(PrimaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = SecondaryFixed,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column {
                    Text(
                        text = "CareFollow",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Primary
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = Secondary
                    )
                }
            }
        },
        actions = {
            IconButton(
                onClick = onRefresh,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Actualizar datos desde AWS",
                    tint = Secondary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Surface(
                onClick = onSwitchRole,
                shape = CircleShape,
                color = SurfaceContainerHigh,
                modifier = Modifier.padding(end = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 40.dp)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SwapHoriz,
                        contentDescription = "Cambiar vista de rol",
                        tint = Secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Paciente",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurface
                    )
                }
            }
            IconButton(
                onClick = onOpenProfile,
                modifier = Modifier.size(48.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(SecondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = patientInitials,
                        style = MaterialTheme.typography.labelMedium,
                        color = OnSecondaryContainer
                    )
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorTopBar(
    activePatientFirstName: String = "Paciente",
    onSwitchToPatient: () -> Unit,
    onRefresh: () -> Unit = {}
) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Surface.copy(alpha = 0.94f)
        ),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(PrimaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MedicalServices,
                        contentDescription = null,
                        tint = OnPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Dr. Carlos Arrieta",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "Endocrinología Clínica · Portal Médico",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        actions = {
            IconButton(
                onClick = onRefresh,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Actualizar cohorte desde AWS",
                    tint = Secondary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Surface(
                onClick = onSwitchToPatient,
                shape = CircleShape,
                color = SurfaceContainerLow,
                modifier = Modifier.padding(end = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 40.dp)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SyncAlt,
                        contentDescription = "Cambiar a perfil $activePatientFirstName",
                        tint = Secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = activePatientFirstName,
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceVariant
                    )
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StackTopBar(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Surface.copy(alpha = 0.94f)
        ),
        navigationIcon = {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                    tint = Primary
                )
            }
        },
        title = {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = Secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        actions = actions
    )
}

@Composable
fun PatientBottomBar(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        Triple(CareFollowRoutes.PATIENT_HOME, "Inicio", Icons.Default.Home),
        Triple(CareFollowRoutes.PATIENT_DAILY_LOG, "Registrar", Icons.Default.AddCircle),
        Triple(CareFollowRoutes.PATIENT_PROGRESS, "Progreso", Icons.Default.BarChart),
        Triple(CareFollowRoutes.PATIENT_HISTORY, "Historial", Icons.Default.CalendarToday)
    )
    NavigationBar(
        containerColor = Surface.copy(alpha = 0.96f),
        tonalElevation = 4.dp
    ) {
        items.forEach { (route, label, icon) ->
            val selected = currentRoute == route
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(route) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label
                    )
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Secondary,
                    selectedTextColor = Secondary,
                    indicatorColor = SecondaryContainer.copy(alpha = 0.6f),
                    unselectedIconColor = OnSurfaceVariant,
                    unselectedTextColor = OnSurfaceVariant
                )
            )
        }
    }
}

@Composable
fun DoctorBottomBar(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        Triple(CareFollowRoutes.DOCTOR_DASHBOARD, "Dashboard", Icons.Default.Dashboard),
        Triple(CareFollowRoutes.DOCTOR_PATIENTS, "Pacientes", Icons.Default.Group),
        Triple(CareFollowRoutes.DOCTOR_PATIENT_DETAIL, "Seguimiento", Icons.Default.TrendingUp)
    )
    NavigationBar(
        containerColor = Surface.copy(alpha = 0.96f),
        tonalElevation = 4.dp
    ) {
        items.forEach { (route, label, icon) ->
            val selected = currentRoute == route
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(route) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label
                    )
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Secondary,
                    selectedTextColor = Secondary,
                    indicatorColor = SecondaryContainer.copy(alpha = 0.6f),
                    unselectedIconColor = OnSurfaceVariant,
                    unselectedTextColor = OnSurfaceVariant
                )
            )
        }
    }
}

@Composable
fun ProgressRingCanvas(
    percent: Int,
    size: Dp = 92.dp,
    trackColor: Color = OnPrimaryFixedVariant.copy(alpha = 0.35f),
    progressColor: Color = SecondaryFixed,
    textColor: Color = OnPrimary,
    subLabel: String = "DIARIO"
) {
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 8.dp.toPx()
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                color = progressColor,
                startAngle = -90f,
                sweepAngle = (percent / 100f) * 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$percent%",
                style = MaterialTheme.typography.headlineMedium,
                color = textColor,
                fontWeight = FontWeight.Bold
            )
            if (subLabel.isNotEmpty()) {
                Text(
                    text = subLabel,
                    fontSize = 10.sp,
                    color = textColor.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun GlucoseLineChartCanvas(
    fastingValues: List<Int>,
    postprandialValues: List<Int?>,
    labels: List<String>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(SurfaceContainerLow.copy(alpha = 0.5f))
                .padding(horizontal = 12.dp, vertical = 16.dp)
        ) {
            val minVal = 60f
            val maxVal = 170f
            val range = maxVal - minVal

            fun yFor(v: Float): Float {
                val norm = ((v - minVal) / range).coerceIn(0f, 1f)
                return size.height * (1f - norm)
            }

            // Target band 70..130 mg/dL
            val y130 = yFor(130f)
            val y70 = yFor(70f)
            drawRect(
                color = SecondaryContainer.copy(alpha = 0.35f),
                topLeft = Offset(0f, y130),
                size = Size(size.width, y70 - y130)
            )

            val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
            drawLine(
                color = Secondary.copy(alpha = 0.5f),
                start = Offset(0f, y130),
                end = Offset(size.width, y130),
                strokeWidth = 2f,
                pathEffect = dash
            )
            drawLine(
                color = Secondary.copy(alpha = 0.5f),
                start = Offset(0f, y70),
                end = Offset(size.width, y70),
                strokeWidth = 2f,
                pathEffect = dash
            )

            val count = fastingValues.size.coerceAtLeast(2)
            val stepX = size.width / (count - 1).coerceAtLeast(1)

            // Postprandial curve (Primary Navy)
            val postPath = Path()
            var started = false
            postprandialValues.forEachIndexed { idx, value ->
                if (value != null) {
                    val x = idx * stepX
                    val y = yFor(value.toFloat())
                    if (!started) {
                        postPath.moveTo(x, y)
                        started = true
                    } else {
                        postPath.lineTo(x, y)
                    }
                }
            }
            drawPath(
                path = postPath,
                color = Primary,
                style = Stroke(width = 5f, cap = StrokeCap.Round)
            )

            // Fasting curve (Secondary Teal)
            val fastPath = Path()
            fastingValues.forEachIndexed { idx, value ->
                val x = idx * stepX
                val y = yFor(value.toFloat())
                if (idx == 0) fastPath.moveTo(x, y) else fastPath.lineTo(x, y)
            }
            drawPath(
                path = fastPath,
                color = Secondary,
                style = Stroke(width = 5f, cap = StrokeCap.Round)
            )

            // Dots
            fastingValues.forEachIndexed { idx, value ->
                val x = idx * stepX
                val y = yFor(value.toFloat())
                drawCircle(color = OnPrimary, radius = 9f, center = Offset(x, y))
                drawCircle(color = Secondary, radius = 6f, center = Offset(x, y))
            }
            postprandialValues.forEachIndexed { idx, value ->
                val x = idx * stepX
                if (value != null) {
                    val y = yFor(value.toFloat())
                    drawCircle(color = OnPrimary, radius = 9f, center = Offset(x, y))
                    drawCircle(color = Primary, radius = 6f, center = Offset(x, y))
                } else {
                    val y = yFor(125f)
                    drawCircle(
                        color = Outline,
                        radius = 7f,
                        center = Offset(x, y),
                        style = Stroke(width = 3f, pathEffect = dash)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            labels.forEach { label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun HydrationBarChartCanvas(
    litersPerDay: List<Float>,
    labels: List<String>,
    targetLiters: Float = 2.0f
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .padding(top = 8.dp)
        ) {
            val maxL = 2.5f
            val targetY = size.height * (1f - (targetLiters / maxL))
            drawLine(
                color = Secondary.copy(alpha = 0.5f),
                start = Offset(0f, targetY),
                end = Offset(size.width, targetY),
                strokeWidth = 3f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
            )

            val slotWidth = size.width / litersPerDay.size.coerceAtLeast(1)
            val barWidth = (slotWidth * 0.48f).coerceAtMost(42f)

            litersPerDay.forEachIndexed { idx, liters ->
                val ratio = (liters / maxL).coerceIn(0.05f, 1f)
                val barH = size.height * ratio
                val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                val color = when {
                    idx == litersPerDay.lastIndex -> Primary
                    liters >= targetLiters -> Secondary
                    else -> Secondary.copy(alpha = 0.55f)
                }
                drawRoundRect(
                    color = color,
                    topLeft = Offset(left, size.height - barH),
                    size = Size(barWidth, barH),
                    cornerRadius = CornerRadius(10f, 10f)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            labels.forEach { label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun PinDotsRow(
    enteredLength: Int,
    totalDigits: Int = 6,
    isError: Boolean = false,
    isSuccess: Boolean = false
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(totalDigits) { index ->
            val color = when {
                isSuccess -> Secondary
                isError -> ErrorColor
                index < enteredLength -> Primary
                else -> SurfaceContainerHighest
            }
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

@Composable
fun TactileNumericKeypad(
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onHelp: () -> Unit,
    helpLabel: String = "Ayuda"
) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9")
    )
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { digit ->
                    KeypadButton(
                        label = digit,
                        modifier = Modifier.weight(1f),
                        onClick = { onDigit(digit) }
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                onClick = onHelp,
                shape = RoundedCornerShape(12.dp),
                color = SurfaceContainerLow,
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = helpLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = Secondary
                    )
                }
            }
            KeypadButton(
                label = "0",
                modifier = Modifier.weight(1f),
                onClick = { onDigit("0") }
            )
            Surface(
                onClick = onBackspace,
                shape = RoundedCornerShape(12.dp),
                color = SurfaceContainerLow,
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Backspace,
                        contentDescription = "Borrar dígito",
                        tint = OnSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun KeypadButton(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = SurfaceContainerLowest,
        shadowElevation = 1.dp,
        modifier = modifier.height(54.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.headlineMedium,
                color = OnSurface
            )
        }
    }
}

@Composable
fun CareFollowLoadingOverlay(
    visible: Boolean,
    message: String = "Sincronizando con AWS..."
) {
    if (!visible) return
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Primary.copy(alpha = 0.25f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SurfaceContainerLowest,
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CircularProgressIndicator(
                    color = Secondary,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.labelLarge,
                    color = Primary
                )
            }
        }
    }
}

@Composable
fun ApiErrorBanner(
    errorMessage: String,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ErrorContainer,
        shadowElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ErrorOutline,
                contentDescription = null,
                tint = ErrorColor
            )
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = OnErrorContainer,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onRetry) {
                Text("Reintentar", color = ErrorColor)
            }
            IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = OnErrorContainer)
            }
        }
    }
}

