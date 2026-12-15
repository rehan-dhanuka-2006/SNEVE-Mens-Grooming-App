package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.ui.theme.SneveSurface
import com.example.ui.theme.SneveSurfaceCard
import com.example.ui.theme.SneveSurfaceElevated
import com.example.ui.theme.SneveTextMuted
import com.example.ui.theme.SneveTextPrimary
import com.example.ui.theme.SneveTextSecondary

@Composable
fun BookingsManagementScreen(
  onNavigateToCategories: () -> Unit,
  onBookingSelected: (ActiveBooking) -> Unit,
  modifier: Modifier = Modifier
) {
  val allBookings by SneveRepository.bookings.collectAsState()
  var selectedTab by remember { mutableIntStateOf(0) } // 0 = Upcoming, 1 = Previous

  val upcomingBookings = remember(allBookings) {
    allBookings.filter { it.isUpcoming }
  }

  val previousBookings = remember(allBookings) {
    allBookings.filter { it.isFinished }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(SneveBackground)
  ) {
    // Header
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .background(SneveSurfaceElevated)
        .border(1.dp, SneveBorderSubtle)
        .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "My Appointments",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
              color = SneveTextPrimary
            )
            Spacer(modifier = Modifier.width(8.dp))
            SneveBadge(
              text = "${upcomingBookings.size} Active",
              color = if (upcomingBookings.isNotEmpty()) SneveRed else SneveTextMuted,
              textColor = Color.White
            )
          }
          Text(
            text = "Track real-time status and manage master barber visits",
            style = MaterialTheme.typography.bodySmall,
            color = SneveTextSecondary
          )
        }

        SneveEmblem(size = 38.dp)
      }
    }

    // Tabs: Upcoming vs Previous
    TabRow(
      selectedTabIndex = selectedTab,
      containerColor = SneveSurface,
      contentColor = SneveRed,
      indicator = { tabPositions ->
        TabRowDefaults.SecondaryIndicator(
          modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
          color = SneveRed,
          height = 3.dp
        )
      },
      divider = { Divider(color = SneveBorderSubtle) }
    ) {
      Tab(
        selected = selectedTab == 0,
        onClick = { selectedTab = 0 },
        modifier = Modifier.testTag("tab_upcoming_bookings"),
        text = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.CalendarMonth,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
              tint = if (selectedTab == 0) SneveRed else SneveTextSecondary
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Upcoming (${upcomingBookings.size})",
              style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium
              ),
              color = if (selectedTab == 0) SneveRed else SneveTextSecondary
            )
          }
        }
      )

      Tab(
        selected = selectedTab == 1,
        onClick = { selectedTab = 1 },
        modifier = Modifier.testTag("tab_previous_bookings"),
        text = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.History,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
              tint = if (selectedTab == 1) SneveRed else SneveTextSecondary
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Previous (${previousBookings.size})",
              style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium
              ),
              color = if (selectedTab == 1) SneveRed else SneveTextSecondary
            )
          }
        }
      )
    }

    // Tab content
    if (selectedTab == 0) {
      if (upcomingBookings.isEmpty()) {
        EmptyBookingsState(
          title = "No Upcoming Bookings",
          description = "You don't have any pending grooming sessions. Treat yourself to a master haircut or hot towel shave today.",
          buttonText = "Explore Grooming Services",
          onAction = onNavigateToCategories
        )
      } else {
        LazyColumn(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 14.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          // Testing simulation hint
          item {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(SneveSurfaceElevated)
                .border(1.dp, SneveBorderSubtle, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Default.AccessTime, contentDescription = null, tint = SneveGold, modifier = Modifier.size(14.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "Live Tracking: Tap cards for full details & pro status",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = SneveTextSecondary
                  )
                }
              }
            }
          }

          items(upcomingBookings, key = { it.id }) { booking ->
            UpcomingBookingCard(
              booking = booking,
              onClick = { onBookingSelected(booking) },
              onAdvanceStatus = { SneveRepository.advanceBookingStatus(booking.id) }
            )
          }

          item {
            Spacer(modifier = Modifier.height(24.dp))
          }
        }
      }
    } else {
      if (previousBookings.isEmpty()) {
        EmptyBookingsState(
          title = "No Booking History",
          description = "Completed and past appointments will be preserved here along with invoices and ratings.",
          buttonText = "Schedule Your First Service",
          onAction = onNavigateToCategories
        )
      } else {
        LazyColumn(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 14.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          items(previousBookings, key = { it.id }) { booking ->
            PreviousBookingCard(
              booking = booking,
              onClick = { onBookingSelected(booking) },
              onRebook = {
                val rebooked = SneveRepository.rebookService(booking)
                onBookingSelected(rebooked)
              }
            )
          }

          item {
            Spacer(modifier = Modifier.height(24.dp))
          }
        }
      }
    }
  }
}

// -------------------------------------------------------------
// Upcoming Booking Card
// -------------------------------------------------------------
@Composable
private fun UpcomingBookingCard(
  booking: ActiveBooking,
  onClick: () -> Unit,
  onAdvanceStatus: () -> Unit
) {
  val isEnRoute = booking.status == BookingStatus.EN_ROUTE
  val isInProgress = booking.status == BookingStatus.IN_PROGRESS

  SneveCard(
    modifier = Modifier.fillMaxWidth().testTag("upcoming_booking_${booking.bookingCode}"),
    onClick = onClick,
    backgroundColor = SneveSurfaceCard,
    borderColor = when {
      isEnRoute -> SneveRed
      isInProgress -> Color(0xFF10B981)
      else -> SneveBorder
    }
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      // Top status row & reference code
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = booking.bookingCode,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = SneveRedLight
          )
          Spacer(modifier = Modifier.width(8.dp))
          if (isEnRoute) {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(SneveRed.copy(alpha = 0.2f))
                .border(1.dp, SneveRed, RoundedCornerShape(12.dp))
                .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
              Text(
                text = "⚡ ETA ${booking.etaMinutes} MINS",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.ExtraBold,
                  fontSize = 10.sp
                ),
                color = SneveRedLight
              )
            }
          }
        }

        BookingStatusBadge(status = booking.status)
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Service Title & Price
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = booking.serviceTitle,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = SneveTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Text(
            text = "${booking.categoryTitle} • ${booking.duration}",
            style = MaterialTheme.typography.bodySmall,
            color = SneveTextSecondary
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = booking.totalPrice,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
          color = SneveRed
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Scheduled Time & Location Strip
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
          .background(SneveSurfaceElevated)
          .padding(horizontal = 12.dp, vertical = 8.dp)
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.AccessTime, contentDescription = null, tint = SneveRed, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = booking.scheduledTime,
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
              color = SneveTextPrimary
            )
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.LocationOn, contentDescription = null, tint = SneveTextMuted, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = booking.address,
              style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
              color = SneveTextSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Barber Info & Quick Action
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          SneveEmblem(size = 32.dp)
          Spacer(modifier = Modifier.width(8.dp))
          Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = booking.providerName,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = SneveTextPrimary
              )
              Spacer(modifier = Modifier.width(4.dp))
              Icon(Icons.Default.Verified, contentDescription = null, tint = SneveRed, modifier = Modifier.size(13.dp))
            }
            Text(
              text = "★ ${booking.providerRating} • ${booking.providerTier}",
              style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
              color = SneveTextMuted
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = "View Details",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = SneveRedLight
          )
          Icon(
            imageVector = Icons.Default.KeyboardArrowRight,
            contentDescription = null,
            tint = SneveRedLight,
            modifier = Modifier.size(18.dp)
          )
        }
      }
    }
  }
}

// -------------------------------------------------------------
// Previous Booking Card
// -------------------------------------------------------------
@Composable
private fun PreviousBookingCard(
  booking: ActiveBooking,
  onClick: () -> Unit,
  onRebook: () -> Unit
) {
  SneveCard(
    modifier = Modifier.fillMaxWidth().testTag("previous_booking_${booking.bookingCode}"),
    onClick = onClick,
    backgroundColor = SneveSurfaceCard
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = booking.bookingCode,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = SneveTextSecondary
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "• ${booking.bookingDate}",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
            color = SneveTextMuted
          )
        }

        BookingStatusBadge(status = booking.status)
      }

      Spacer(modifier = Modifier.height(8.dp))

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
            text = "Completed by ${booking.providerName} (${booking.providerTier})",
            style = MaterialTheme.typography.bodySmall,
            color = SneveTextSecondary
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = booking.totalPrice,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = SneveTextPrimary
        )
      }

      // Review star rating if submitted
      if (booking.ratingGiven != null) {
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          repeat(booking.ratingGiven) {
            Icon(Icons.Default.Star, contentDescription = null, tint = SneveGold, modifier = Modifier.size(13.dp))
          }
          if (!booking.userReview.isNullOrBlank()) {
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "\"${booking.userReview}\"",
              style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
              color = SneveTextMuted,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
      Divider(color = SneveBorderSubtle, thickness = 0.8.dp)
      Spacer(modifier = Modifier.height(10.dp))

      // Bottom action row: Rebook & View Details
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "View Invoice / Receipt",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
          color = SneveTextSecondary
        )

        Button(
          onClick = onRebook,
          modifier = Modifier.height(34.dp).testTag("btn_card_rebook"),
          shape = RoundedCornerShape(8.dp),
          colors = ButtonDefaults.buttonColors(containerColor = SneveRed)
        ) {
          Text("Book Again", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
        }
      }
    }
  }
}

// -------------------------------------------------------------
// Empty Bookings State
// -------------------------------------------------------------
@Composable
private fun EmptyBookingsState(
  title: String,
  description: String,
  buttonText: String,
  onAction: () -> Unit
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .padding(32.dp),
    contentAlignment = Alignment.Center
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      Box(
        modifier = Modifier
          .size(72.dp)
          .clip(CircleShape)
          .background(SneveSurfaceElevated)
          .border(1.dp, SneveBorder, CircleShape),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Default.EventNote,
          contentDescription = null,
          tint = SneveRed,
          modifier = Modifier.size(36.dp)
        )
      }

      Spacer(modifier = Modifier.height(18.dp))

      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = SneveTextPrimary,
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = description,
        style = MaterialTheme.typography.bodySmall,
        color = SneveTextSecondary,
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(20.dp))

      SnevePrimaryButton(
        text = buttonText,
        onClick = onAction,
        modifier = Modifier.testTag("btn_empty_explore")
      )
    }
  }
}
