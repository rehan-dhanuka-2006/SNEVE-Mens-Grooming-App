package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.SneveRepository
import com.example.model.ActiveBooking
import com.example.model.BookingStatus
import com.example.ui.components.SneveBadge
import com.example.ui.components.SneveCard
import com.example.ui.components.SneveEmblem
import com.example.ui.components.SneveOutlinedButton
import com.example.ui.components.SnevePrimaryButton
import com.example.ui.theme.SneveBackground
import com.example.ui.theme.SneveBorder
import com.example.ui.theme.SneveBorderSubtle
import com.example.ui.theme.SneveGold
import com.example.ui.theme.SneveRed
import com.example.ui.theme.SneveRedDark
import com.example.ui.theme.SneveRedLight
import com.example.ui.theme.SneveSilver
import com.example.ui.theme.SneveSurface
import com.example.ui.theme.SneveSurfaceCard
import com.example.ui.theme.SneveSurfaceElevated
import com.example.ui.theme.SneveTextMuted
import com.example.ui.theme.SneveTextPrimary
import com.example.ui.theme.SneveTextSecondary

@Composable
fun BookingDetailsDialog(
  booking: ActiveBooking,
  onDismiss: () -> Unit,
  onRebook: ((ActiveBooking) -> Unit)? = null
) {
  val context = LocalContext.current
  var showCancelDialog by remember { mutableStateOf(false) }
  var showRescheduleDialog by remember { mutableStateOf(false) }
  var showRateDialog by remember { mutableStateOf(false) }
  var showReceiptDialog by remember { mutableStateOf(false) }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Surface(
      modifier = Modifier
        .fillMaxSize()
        .statusBarsPadding()
        .navigationBarsPadding(),
      color = SneveBackground
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        // Top Bar
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(SneveSurfaceElevated)
            .border(1.dp, SneveBorderSubtle)
            .padding(horizontal = 16.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = onDismiss,
              modifier = Modifier.size(40.dp).testTag("btn_close_booking_details")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = SneveTextPrimary
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
              Text(
                text = "Booking Details",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = SneveTextPrimary
              )
              Text(
                text = booking.bookingCode,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = SneveRedLight
              )
            }
          }

          BookingStatusBadge(status = booking.status)
        }

        // Scrollable content
        Column(
          modifier = Modifier
            .weight(1f)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
          // Status Tracker Card
          BookingStatusTrackerCard(
            booking = booking,
            onAdvanceStatus = { SneveRepository.advanceBookingStatus(booking.id) }
          )

          Spacer(modifier = Modifier.height(16.dp))

          // Master Barber Profile Card
          SneveCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = SneveSurfaceElevated,
            borderColor = SneveRed.copy(alpha = 0.35f)
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
              ) {
                SneveEmblem(size = 48.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                      text = booking.providerName,
                      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                      color = SneveTextPrimary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                      imageVector = Icons.Default.Verified,
                      contentDescription = "Certified",
                      tint = SneveRed,
                      modifier = Modifier.size(16.dp)
                    )
                  }
                  Text(
                    text = booking.providerTier,
                    style = MaterialTheme.typography.bodySmall,
                    color = SneveTextSecondary
                  )
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      imageVector = Icons.Default.Star,
                      contentDescription = null,
                      tint = SneveGold,
                      modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = "${booking.providerRating} • 500+ Verified Appointments",
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                      color = SneveTextMuted
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(14.dp))

              // Contact action buttons
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                OutlinedButton(
                  onClick = {
                    val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${booking.providerPhone}"))
                    context.startActivity(dialIntent)
                  },
                  modifier = Modifier.weight(1f).height(44.dp).testTag("btn_call_barber"),
                  shape = RoundedCornerShape(10.dp),
                  colors = ButtonDefaults.outlinedButtonColors(contentColor = SneveTextPrimary),
                  border = androidx.compose.foundation.BorderStroke(1.dp, SneveBorder)
                ) {
                  Icon(imageVector = Icons.Default.Call, contentDescription = null, tint = SneveRed, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(text = "Call Pro", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold))
                }

                OutlinedButton(
                  onClick = {
                    val smsIntent = Intent(Intent.ACTION_VIEW, Uri.parse("sms:${booking.providerPhone}"))
                    context.startActivity(smsIntent)
                  },
                  modifier = Modifier.weight(1f).height(44.dp).testTag("btn_msg_barber"),
                  shape = RoundedCornerShape(10.dp),
                  colors = ButtonDefaults.outlinedButtonColors(contentColor = SneveTextPrimary),
                  border = androidx.compose.foundation.BorderStroke(1.dp, SneveBorder)
                ) {
                  Icon(imageVector = Icons.Default.Chat, contentDescription = null, tint = SneveSilver, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(text = "Message", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold))
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          // Service & Appointment Details Card
          SneveCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = SneveSurfaceCard
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Text(
                text = "APPOINTMENT INFORMATION",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                color = SneveRedLight
              )

              Spacer(modifier = Modifier.height(12.dp))

              // Service Name & Category
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = booking.serviceTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = SneveTextPrimary
                  )
                  Text(
                    text = "${booking.categoryTitle} • ${booking.duration}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SneveTextSecondary
                  )
                }
                Text(
                  text = booking.totalPrice,
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                  color = SneveRed
                )
              }

              Spacer(modifier = Modifier.height(12.dp))
              Divider(color = SneveBorderSubtle, thickness = 0.8.dp)
              Spacer(modifier = Modifier.height(12.dp))

              // Scheduled Time
              Row(verticalAlignment = Alignment.Top) {
                Icon(
                  imageVector = Icons.Default.AccessTime,
                  contentDescription = null,
                  tint = SneveRed,
                  modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                  Text(
                    text = "Scheduled Date & Time",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = SneveTextPrimary
                  )
                  Text(
                    text = booking.scheduledTime,
                    style = MaterialTheme.typography.bodySmall,
                    color = SneveTextSecondary
                  )
                }
              }

              Spacer(modifier = Modifier.height(12.dp))

              // Service Address
              Row(verticalAlignment = Alignment.Top) {
                Icon(
                  imageVector = Icons.Default.LocationOn,
                  contentDescription = null,
                  tint = SneveRed,
                  modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                  Text(
                    text = "Service Location",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = SneveTextPrimary
                  )
                  Text(
                    text = booking.address,
                    style = MaterialTheme.typography.bodySmall,
                    color = SneveTextSecondary
                  )
                }
              }

              if (booking.specialNotes.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(SneveSurfaceElevated)
                    .padding(10.dp)
                ) {
                  Text(
                    text = "Note: ${booking.specialNotes}",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = SneveTextMuted
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          // Bill Summary Breakdown
          SneveCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = SneveSurfaceCard
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Text(
                text = "BILL SUMMARY & PAYMENT",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                color = SneveRedLight
              )

              Spacer(modifier = Modifier.height(12.dp))

              PriceItemRow(label = "Service Base Fee", value = booking.totalPrice)
              PriceItemRow(label = "Mobile Barber Kit & Sterilization", value = "FREE", isHighlight = true)
              PriceItemRow(label = "Govt. Taxes (GST 18%)", value = "Included")
              PriceItemRow(label = "Payment Status", value = booking.paymentMethod)

              Spacer(modifier = Modifier.height(10.dp))
              Divider(color = SneveBorderSubtle, thickness = 0.8.dp)
              Spacer(modifier = Modifier.height(10.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "Total Paid",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color = SneveTextPrimary
                )
                Text(
                  text = booking.totalPrice,
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                  color = SneveRed
                )
              }
            }
          }

          // User review if already rated
          if (booking.ratingGiven != null) {
            Spacer(modifier = Modifier.height(16.dp))
            SneveCard(
              modifier = Modifier.fillMaxWidth(),
              backgroundColor = SneveSurfaceElevated,
              borderColor = SneveGold.copy(alpha = 0.4f)
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "Your Feedback",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = SneveTextPrimary
                  )
                  Row {
                    repeat(booking.ratingGiven) {
                      Icon(Icons.Default.Star, contentDescription = null, tint = SneveGold, modifier = Modifier.size(16.dp))
                    }
                  }
                }
                if (!booking.userReview.isNullOrBlank()) {
                  Spacer(modifier = Modifier.height(6.dp))
                  Text(
                    text = "\"${booking.userReview}\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = SneveTextSecondary
                  )
                }
              }
            }
          }

          // Cancellation note if cancelled
          if (booking.status == BookingStatus.CANCELLED) {
            Spacer(modifier = Modifier.height(16.dp))
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(SneveRedDark.copy(alpha = 0.2f))
                .border(1.dp, SneveRed.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .padding(14.dp)
            ) {
              Column {
                Text(
                  text = "Booking Cancelled",
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                  color = SneveRedLight
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = booking.cancellationReason ?: "This booking was cancelled by client.",
                  style = MaterialTheme.typography.bodySmall,
                  color = SneveTextSecondary
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(24.dp))

          // Contextual Action Buttons
          if (booking.isUpcoming) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              OutlinedButton(
                onClick = { showCancelDialog = true },
                modifier = Modifier.weight(1f).height(48.dp).testTag("btn_cancel_booking"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = SneveRedLight),
                border = androidx.compose.foundation.BorderStroke(1.dp, SneveRed.copy(alpha = 0.5f))
              ) {
                Text("Cancel Booking", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
              }

              SnevePrimaryButton(
                text = "Reschedule",
                onClick = { showRescheduleDialog = true },
                modifier = Modifier.weight(1f).height(48.dp).testTag("btn_reschedule_booking")
              )
            }
          } else if (booking.status == BookingStatus.COMPLETED) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              if (booking.ratingGiven == null) {
                SnevePrimaryButton(
                  text = "★ Rate Master Barber",
                  onClick = { showRateDialog = true },
                  modifier = Modifier.testTag("btn_rate_service")
                )
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                SneveOutlinedButton(
                  text = "View Receipt",
                  onClick = { showReceiptDialog = true },
                  modifier = Modifier.weight(1f).testTag("btn_view_receipt"),
                  icon = Icons.Default.Receipt
                )

                if (onRebook != null) {
                  Button(
                    onClick = {
                      val rebooked = SneveRepository.rebookService(booking)
                      onRebook(rebooked)
                    },
                    modifier = Modifier.weight(1f).height(50.dp).testTag("btn_rebook_now"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SneveRed)
                  ) {
                    Text("Book Again", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                  }
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(20.dp))
        }
      }
    }
  }

  // Cancel Booking Dialog
  if (showCancelDialog) {
    CancelBookingDialog(
      bookingCode = booking.bookingCode,
      onConfirm = { reason ->
        SneveRepository.cancelBooking(booking.id, reason)
        showCancelDialog = false
      },
      onDismiss = { showCancelDialog = false }
    )
  }

  // Reschedule Dialog
  if (showRescheduleDialog) {
    RescheduleDialog(
      currentSchedule = booking.scheduledTime,
      onConfirm = { newDateTime ->
        SneveRepository.rescheduleBooking(booking.id, newDateTime)
        showRescheduleDialog = false
      },
      onDismiss = { showRescheduleDialog = false }
    )
  }

  // Rate Service Dialog
  if (showRateDialog) {
    RateServiceDialog(
      barberName = booking.providerName,
      serviceTitle = booking.serviceTitle,
      onConfirm = { rating, review ->
        SneveRepository.rateBooking(booking.id, rating, review)
        showRateDialog = false
      },
      onDismiss = { showRateDialog = false }
    )
  }

  // Receipt Modal Dialog
  if (showReceiptDialog) {
    ReceiptInvoiceDialog(
      booking = booking,
      onDismiss = { showReceiptDialog = false }
    )
  }
}

// -------------------------------------------------------------
// Interactive Status Tracker Card
// -------------------------------------------------------------
@Composable
private fun BookingStatusTrackerCard(
  booking: ActiveBooking,
  onAdvanceStatus: () -> Unit
) {
  val steps = listOf(
    Pair("Order Placed", "Your grooming request is logged in system"),
    Pair("Pro Confirmed", "${booking.providerName} confirmed appointment"),
    Pair("Pro En Route", if (booking.status == BookingStatus.EN_ROUTE) "Dispatched • ETA ${booking.etaMinutes} mins" else "Barber traveling to your address"),
    Pair("Service In Progress", "Sterile mobile kit set up & grooming in session"),
    Pair("Completed", "Service completed with SNEVE guarantee")
  )

  SneveCard(
    modifier = Modifier.fillMaxWidth(),
    backgroundColor = SneveSurfaceElevated,
    borderColor = when (booking.status) {
      BookingStatus.EN_ROUTE -> SneveRed
      BookingStatus.IN_PROGRESS -> Color(0xFF10B981)
      BookingStatus.COMPLETED -> SneveGold
      else -> SneveBorder
    }
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "LIVE BOOKING STATUS",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
            color = SneveRedLight
          )
          Text(
            text = booking.status.label,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = SneveTextPrimary
          )
        }

        // Pro Progress Simulator Button (for testing & evaluation)
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(SneveRed.copy(alpha = 0.15f))
            .border(1.dp, SneveRed.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            .clickable(onClick = onAdvanceStatus)
            .padding(horizontal = 10.dp, vertical = 5.dp)
            .testTag("btn_simulate_status_advance"),
          contentAlignment = Alignment.Center
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.FastForward, contentDescription = null, tint = SneveRedLight, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "Advance Status",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
              color = SneveRedLight
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Stepper list
      val currentStep = booking.status.stepIndex
      steps.forEachIndexed { index, (stepTitle, stepDesc) ->
        val isCompleted = currentStep > index
        val isCurrent = currentStep == index
        val isPending = currentStep < index

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.Top
        ) {
          // Circle indicator & connecting vertical line
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
              modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(
                  when {
                    isCompleted -> SneveRed
                    isCurrent -> SneveRedLight
                    else -> SneveSurfaceCard
                  }
                )
                .border(
                  width = 1.5.dp,
                  color = when {
                    isCompleted || isCurrent -> SneveRed
                    else -> SneveBorder
                  },
                  shape = CircleShape
                ),
              contentAlignment = Alignment.Center
            ) {
              if (isCompleted) {
                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
              } else if (isCurrent) {
                Box(
                  modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                )
              }
            }

            if (index < steps.size - 1) {
              Box(
                modifier = Modifier
                  .width(2.dp)
                  .height(30.dp)
                  .background(if (isCompleted) SneveRed else SneveBorderSubtle)
              )
            }
          }

          Spacer(modifier = Modifier.width(12.dp))

          // Text labels
          Column(modifier = Modifier.padding(bottom = if (index < steps.size - 1) 14.dp else 0.dp)) {
            Text(
              text = stepTitle,
              style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
              ),
              color = when {
                isCurrent -> SneveRedLight
                isCompleted -> SneveTextPrimary
                else -> SneveTextMuted
              }
            )
            Text(
              text = stepDesc,
              style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
              color = if (isCurrent) SneveTextSecondary else SneveTextMuted
            )
          }
        }
      }
    }
  }
}

// -------------------------------------------------------------
// Status Badge Helper
// -------------------------------------------------------------
@Composable
fun BookingStatusBadge(status: BookingStatus, modifier: Modifier = Modifier) {
  val (bgColor, textColor, label) = when (status) {
    BookingStatus.REQUESTED -> Triple(Color(0xFFF59E0B).copy(alpha = 0.16f), Color(0xFFFBBF24), "Requested")
    BookingStatus.CONFIRMED -> Triple(Color(0xFF3B82F6).copy(alpha = 0.16f), Color(0xFF60A5FA), "Confirmed")
    BookingStatus.EN_ROUTE -> Triple(SneveRed.copy(alpha = 0.18f), SneveRedLight, "En Route")
    BookingStatus.IN_PROGRESS -> Triple(Color(0xFF10B981).copy(alpha = 0.16f), Color(0xFF34D399), "In Progress")
    BookingStatus.COMPLETED -> Triple(SneveGold.copy(alpha = 0.18f), SneveGold, "Completed")
    BookingStatus.CANCELLED -> Triple(Color(0xFF6B7280).copy(alpha = 0.16f), Color(0xFF9CA3AF), "Cancelled")
  }

  Box(
    modifier = modifier
      .clip(RoundedCornerShape(20.dp))
      .background(bgColor)
      .border(1.dp, textColor.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
      .padding(horizontal = 10.dp, vertical = 4.dp)
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      color = textColor
    )
  }
}

@Composable
private fun PriceItemRow(label: String, value: String, isHighlight: Boolean = false) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 3.dp),
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = SneveTextSecondary
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodySmall.copy(
        fontWeight = if (isHighlight) FontWeight.Bold else FontWeight.Medium
      ),
      color = if (isHighlight) SneveGold else SneveTextPrimary
    )
  }
}

// -------------------------------------------------------------
// Cancel Booking Modal Dialog
// -------------------------------------------------------------
@Composable
private fun CancelBookingDialog(
  bookingCode: String,
  onConfirm: (String) -> Unit,
  onDismiss: () -> Unit
) {
  val reasons = listOf(
    "Change of plans / Schedule conflict",
    "Booked the wrong service or date",
    "Selected incorrect address",
    "Need to postpone to next week",
    "Other reasons"
  )
  var selectedReason by remember { mutableStateOf(reasons.first()) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = "Cancel Booking?",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = SneveTextPrimary
      )
    },
    text = {
      Column {
        Text(
          text = "Are you sure you want to cancel appointment ($bookingCode)? SNEVE offers free rescheduling anytime.",
          style = MaterialTheme.typography.bodySmall,
          color = SneveTextSecondary
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
          text = "Select cancellation reason:",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = SneveTextPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        reasons.forEach { reason ->
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { selectedReason = reason }
              .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            RadioButton(
              selected = selectedReason == reason,
              onClick = { selectedReason = reason },
              colors = RadioButtonDefaults.colors(selectedColor = SneveRed, unselectedColor = SneveBorder)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = reason, style = MaterialTheme.typography.bodySmall, color = SneveTextPrimary)
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirm(selectedReason) },
        colors = ButtonDefaults.buttonColors(containerColor = SneveRed)
      ) {
        Text("Confirm Cancel", fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Keep Booking", color = SneveTextSecondary)
      }
    },
    containerColor = SneveSurfaceElevated
  )
}

// -------------------------------------------------------------
// Reschedule Modal Dialog
// -------------------------------------------------------------
@Composable
private fun RescheduleDialog(
  currentSchedule: String,
  onConfirm: (String) -> Unit,
  onDismiss: () -> Unit
) {
  val availableSlots = listOf(
    "Tomorrow, 10:00 AM",
    "Tomorrow, 2:30 PM",
    "Tomorrow, 6:00 PM",
    "Friday, 11:30 AM",
    "Saturday, 4:00 PM",
    "Sunday, 11:00 AM"
  )
  var selectedSlot by remember { mutableStateOf(availableSlots.first()) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = "Reschedule Appointment",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = SneveTextPrimary
      )
    },
    text = {
      Column {
        Text(
          text = "Current schedule: $currentSchedule",
          style = MaterialTheme.typography.bodySmall,
          color = SneveRedLight
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
          text = "Choose new date & time slot:",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = SneveTextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        availableSlots.forEach { slot ->
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(8.dp))
              .background(if (selectedSlot == slot) SneveRed.copy(alpha = 0.12f) else Color.Transparent)
              .clickable { selectedSlot = slot }
              .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            RadioButton(
              selected = selectedSlot == slot,
              onClick = { selectedSlot = slot },
              colors = RadioButtonDefaults.colors(selectedColor = SneveRed, unselectedColor = SneveBorder)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = slot, style = MaterialTheme.typography.bodySmall, color = SneveTextPrimary)
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirm(selectedSlot) },
        colors = ButtonDefaults.buttonColors(containerColor = SneveRed)
      ) {
        Text("Save New Time", fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Back", color = SneveTextSecondary)
      }
    },
    containerColor = SneveSurfaceElevated
  )
}

// -------------------------------------------------------------
// Rate & Review Modal Dialog
// -------------------------------------------------------------
@Composable
private fun RateServiceDialog(
  barberName: String,
  serviceTitle: String,
  onConfirm: (Int, String) -> Unit,
  onDismiss: () -> Unit
) {
  var rating by remember { mutableIntStateOf(5) }
  var reviewText by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = "Rate Your Experience",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = SneveTextPrimary
      )
    },
    text = {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = "How was your appointment with $barberName for $serviceTitle?",
          style = MaterialTheme.typography.bodySmall,
          color = SneveTextSecondary,
          textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))

        // 5 Star interactive row
        Row(
          horizontalArrangement = Arrangement.Center,
          modifier = Modifier.fillMaxWidth()
        ) {
          (1..5).forEach { star ->
            IconButton(
              onClick = { rating = star },
              modifier = Modifier.size(42.dp)
            ) {
              Icon(
                imageVector = if (star <= rating) Icons.Default.Star else Icons.Outlined.Star,
                contentDescription = "$star stars",
                tint = SneveGold,
                modifier = Modifier.size(32.dp)
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
          value = reviewText,
          onValueChange = { reviewText = it },
          placeholder = { Text("Write feedback for the master barber...", color = SneveTextMuted, fontSize = 12.sp) },
          modifier = Modifier.fillMaxWidth().height(100.dp),
          shape = RoundedCornerShape(10.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = SneveRed,
            unfocusedBorderColor = SneveBorder,
            focusedTextColor = SneveTextPrimary,
            unfocusedTextColor = SneveTextPrimary,
            focusedContainerColor = SneveSurfaceCard,
            unfocusedContainerColor = SneveSurfaceCard
          )
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirm(rating, reviewText) },
        colors = ButtonDefaults.buttonColors(containerColor = SneveRed)
      ) {
        Text("Submit Rating", fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel", color = SneveTextSecondary)
      }
    },
    containerColor = SneveSurfaceElevated
  )
}

// -------------------------------------------------------------
// Digital Invoice / Receipt Dialog
// -------------------------------------------------------------
@Composable
private fun ReceiptInvoiceDialog(
  booking: ActiveBooking,
  onDismiss: () -> Unit
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Receipt, contentDescription = null, tint = SneveRed, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Official SNEVE Tax Receipt",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = SneveTextPrimary
        )
      }
    },
    text = {
      Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = "Invoice ID: INV-${booking.bookingCode}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = SneveRedLight)
        Text(text = "Date: ${booking.bookingDate}", style = MaterialTheme.typography.bodySmall, color = SneveTextMuted)
        Spacer(modifier = Modifier.height(10.dp))
        Divider(color = SneveBorderSubtle)
        Spacer(modifier = Modifier.height(10.dp))
        PriceItemRow("Service", booking.serviceTitle)
        PriceItemRow("Master Barber", booking.providerName)
        PriceItemRow("Client Name", booking.customerName.ifBlank { "Arjun Kapoor" })
        PriceItemRow("Base Amount", booking.totalPrice)
        PriceItemRow("Kit Sterilization", "₹0 (Waived)")
        PriceItemRow("GST (18%)", "Included")
        PriceItemRow("Payment Status", "PAID (${booking.paymentMethod})")
        Spacer(modifier = Modifier.height(10.dp))
        Divider(color = SneveBorderSubtle)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "Thank you for choosing SNEVE Men's Grooming. For corporate tax invoices, contact concierge@sneve.in.",
          style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
          color = SneveTextMuted
        )
      }
    },
    confirmButton = {
      Button(
        onClick = onDismiss,
        colors = ButtonDefaults.buttonColors(containerColor = SneveRed)
      ) {
        Text("Done", fontWeight = FontWeight.Bold)
      }
    },
    containerColor = SneveSurfaceElevated
  )
}
