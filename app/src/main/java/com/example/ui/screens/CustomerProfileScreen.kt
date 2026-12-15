package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SneveRepository
import com.example.model.UserAddress
import com.example.model.UserProfile
import com.example.ui.components.SneveBadge
import com.example.ui.components.SneveCard
import com.example.ui.components.SneveEmblem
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
fun CustomerProfileScreen(
  onNavigateToBookings: () -> Unit,
  onSignOut: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val user by SneveRepository.currentUser.collectAsState()

  var showEditProfileDialog by remember { mutableStateOf(false) }
  var showAddAddressDialog by remember { mutableStateOf(false) }
  var showEditPreferencesDialog by remember { mutableStateOf(false) }
  var showLogoutConfirmDialog by remember { mutableStateOf(false) }
  var showConciergeDialog by remember { mutableStateOf(false) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(SneveBackground)
      .verticalScroll(rememberScrollState())
  ) {
    // Top Bar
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
          Text(
            text = "Customer Profile",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
            color = SneveTextPrimary
          )
          Text(
            text = "Personal details, addresses & preferences",
            style = MaterialTheme.typography.bodySmall,
            color = SneveTextSecondary
          )
        }

        IconButton(
          onClick = { showLogoutConfirmDialog = true },
          modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(SneveSurfaceCard)
            .border(1.dp, SneveBorder, CircleShape)
            .testTag("btn_profile_logout_icon")
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.Logout,
            contentDescription = "Log Out",
            tint = SneveRedLight,
            modifier = Modifier.size(18.dp)
          )
        }
      }
    }

    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 18.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      // Profile Hero Card
      SneveCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = SneveSurfaceElevated,
        borderColor = SneveRed.copy(alpha = 0.4f)
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
          ) {
            // Avatar badge
            Box(
              modifier = Modifier
                .size(62.dp)
                .clip(CircleShape)
                .background(SneveRed.copy(alpha = 0.16f))
                .border(2.dp, SneveRed, CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = user.name.split(" ").mapNotNull { it.firstOrNull()?.toString() }.take(2).joinToString("").ifBlank { "AK" },
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                color = SneveRedLight
              )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                  text = user.name,
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  color = SneveTextPrimary
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.Default.Verified, contentDescription = null, tint = SneveRed, modifier = Modifier.size(16.dp))
              }

              Text(
                text = user.email,
                style = MaterialTheme.typography.bodySmall,
                color = SneveTextSecondary
              )

              Text(
                text = user.phone,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = SneveTextMuted
              )
            }

            IconButton(
              onClick = { showEditProfileDialog = true },
              modifier = Modifier.size(36.dp).testTag("btn_edit_profile")
            ) {
              Icon(Icons.Default.Edit, contentDescription = "Edit Profile", tint = SneveRedLight, modifier = Modifier.size(18.dp))
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Membership Tier Banner
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(SneveSurfaceCard)
              .border(1.dp, SneveGold.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
              .padding(horizontal = 14.dp, vertical = 10.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Star, contentDescription = null, tint = SneveGold, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                  Text(
                    text = user.tier,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = SneveGold
                  )
                  Text(
                    text = "Member since ${user.memberSince}",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                    color = SneveTextMuted
                  )
                }
              }

              SneveBadge(text = "VIP Access", color = SneveGold, textColor = SneveGold)
            }
          }
        }
      }

      // Quick Stats Strip
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        ProfileStatBox(
          label = "Sessions",
          value = "${user.completedServices}",
          subtitle = "Grooming Done",
          modifier = Modifier.weight(1f)
        )
        ProfileStatBox(
          label = "Wallet Balance",
          value = user.walletCredits,
          subtitle = "SNEVE Credits",
          modifier = Modifier.weight(1f)
        )
        ProfileStatBox(
          label = "Loyalty Club",
          value = "${user.loyaltyPoints}",
          subtitle = "Points Earned",
          modifier = Modifier.weight(1f)
        )
      }

      // Quick Bookings Management Shortcut
      SneveCard(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onNavigateToBookings).testTag("btn_profile_view_bookings"),
        backgroundColor = SneveSurfaceCard
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(SneveRed.copy(alpha = 0.16f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(Icons.Default.ContentCut, contentDescription = null, tint = SneveRed, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = "My Appointments",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = SneveTextPrimary
              )
              Text(
                text = "View upcoming & previous barber bookings",
                style = MaterialTheme.typography.bodySmall,
                color = SneveTextSecondary
              )
            }
          }

          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
            contentDescription = null,
            tint = SneveTextSecondary,
            modifier = Modifier.size(14.dp)
          )
        }
      }

      // Saved Addresses Section
      SneveCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = SneveSurfaceCard
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.LocationOn, contentDescription = null, tint = SneveRed, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Saved Addresses",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = SneveTextPrimary
              )
            }

            TextButton(
              onClick = { showAddAddressDialog = true },
              modifier = Modifier.testTag("btn_add_address")
            ) {
              Icon(Icons.Default.Add, contentDescription = null, tint = SneveRedLight, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Add New", color = SneveRedLight, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          user.savedAddresses.forEachIndexed { index, addr ->
            SavedAddressItem(
              address = addr,
              isDefault = addr.isDefault,
              onSetDefault = { SneveRepository.setDefaultAddress(addr.id) },
              onRemove = { SneveRepository.removeSavedAddress(addr.id) }
            )
            if (index < user.savedAddresses.size - 1) {
              Spacer(modifier = Modifier.height(8.dp))
              Divider(color = SneveBorderSubtle, thickness = 0.8.dp)
              Spacer(modifier = Modifier.height(8.dp))
            }
          }
        }
      }

      // Grooming & Style Preferences Card
      SneveCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = SneveSurfaceCard
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.Face, contentDescription = null, tint = SneveRed, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Grooming Style Profile",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = SneveTextPrimary
              )
            }

            IconButton(
              onClick = { showEditPreferencesDialog = true },
              modifier = Modifier.size(32.dp).testTag("btn_edit_preferences")
            ) {
              Icon(Icons.Default.Edit, contentDescription = null, tint = SneveTextSecondary, modifier = Modifier.size(16.dp))
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          PreferenceRow(label = "Haircut Preference", value = user.preferredHaircutStyle)
          PreferenceRow(label = "Beard & Shave", value = user.preferredBeardStyle)
          PreferenceRow(label = "Barber Notes", value = user.groomingNotes)
        }
      }

      // SNEVE Quality & Assurance Guarantee
      SneveCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = SneveSurfaceElevated,
        borderColor = SneveRed.copy(alpha = 0.3f)
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Shield, contentDescription = null, tint = SneveRed, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "SNEVE BARBER STANDARDS",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
              color = SneveRed
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Every SNEVE master barber is background-verified with 5+ years luxury salon experience. Single-use surgical-grade blades opened in front of you.",
            style = MaterialTheme.typography.bodySmall,
            color = SneveTextSecondary
          )
        }
      }

      // Concierge & Support row
      SneveCard(
        modifier = Modifier.fillMaxWidth().clickable { showConciergeDialog = true },
        backgroundColor = SneveSurfaceCard
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.HelpOutline, contentDescription = null, tint = SneveTextSecondary, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(text = "24x7 SNEVE Concierge", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = SneveTextPrimary)
              Text(text = "Instant support, reschedule assistance & feedback", style = MaterialTheme.typography.bodySmall, color = SneveTextSecondary)
            }
          }
          Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = null, tint = SneveTextSecondary, modifier = Modifier.size(14.dp))
        }
      }

      // App version text
      Text(
        text = "SNEVE Men's Grooming App • Version 1.0.0 (Official)",
        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
        color = SneveTextMuted,
        modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
        textAlign = androidx.compose.ui.text.style.TextAlign.Center
      )
    }
  }

  // Edit Profile Dialog
  if (showEditProfileDialog) {
    EditProfileDialog(
      currentUser = user,
      onConfirm = { name, email, phone ->
        SneveRepository.updateUserProfile(
          name = name,
          email = email,
          phone = phone,
          haircutStyle = user.preferredHaircutStyle,
          beardStyle = user.preferredBeardStyle,
          groomingNotes = user.groomingNotes
        )
        showEditProfileDialog = false
      },
      onDismiss = { showEditProfileDialog = false }
    )
  }

  // Add Address Dialog
  if (showAddAddressDialog) {
    AddAddressDialog(
      onConfirm = { label, addr ->
        SneveRepository.addSavedAddress(label, addr)
        showAddAddressDialog = false
      },
      onDismiss = { showAddAddressDialog = false }
    )
  }

  // Edit Style Preferences Dialog
  if (showEditPreferencesDialog) {
    EditPreferencesDialog(
      currentUser = user,
      onConfirm = { haircut, beard, notes ->
        SneveRepository.updateUserProfile(
          name = user.name,
          email = user.email,
          phone = user.phone,
          haircutStyle = haircut,
          beardStyle = beard,
          groomingNotes = notes
        )
        showEditPreferencesDialog = false
      },
      onDismiss = { showEditPreferencesDialog = false }
    )
  }

  // Logout Confirmation Dialog
  if (showLogoutConfirmDialog) {
    AlertDialog(
      onDismissRequest = { showLogoutConfirmDialog = false },
      title = {
        Text(
          text = "Log Out of SNEVE?",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = SneveTextPrimary
        )
      },
      text = {
        Text(
          text = "Are you sure you want to log out? You will need to verify your phone number to book or view appointments again.",
          style = MaterialTheme.typography.bodySmall,
          color = SneveTextSecondary
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showLogoutConfirmDialog = false
            onSignOut()
          },
          colors = ButtonDefaults.buttonColors(containerColor = SneveRed),
          modifier = Modifier.testTag("btn_confirm_logout")
        ) {
          Text("Log Out", fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showLogoutConfirmDialog = false }) {
          Text("Cancel", color = SneveTextSecondary)
        }
      },
      containerColor = SneveSurfaceElevated
    )
  }

  // Concierge Dialog
  if (showConciergeDialog) {
    AlertDialog(
      onDismissRequest = { showConciergeDialog = false },
      title = {
        Row(verticalAlignment = Alignment.CenterVertically) {
          SneveEmblem(size = 32.dp)
          Spacer(modifier = Modifier.width(8.dp))
          Text("SNEVE Concierge", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = SneveTextPrimary)
        }
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "Need personal grooming advice, a bespoke wedding package, or quick rescheduling? Our executive support desk is active 24/7.",
            style = MaterialTheme.typography.bodySmall,
            color = SneveTextSecondary
          )
          Button(
            onClick = {
              val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+918001234567"))
              context.startActivity(dialIntent)
              showConciergeDialog = false
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = SneveRed)
          ) {
            Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Call Concierge Hotline")
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showConciergeDialog = false }) {
          Text("Close", color = SneveTextSecondary)
        }
      },
      containerColor = SneveSurfaceElevated
    )
  }
}

// -------------------------------------------------------------
// Small Stats Box
// -------------------------------------------------------------
@Composable
private fun ProfileStatBox(
  label: String,
  value: String,
  subtitle: String,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(12.dp))
      .background(SneveSurfaceCard)
      .border(1.dp, SneveBorderSubtle, RoundedCornerShape(12.dp))
      .padding(12.dp),
    contentAlignment = Alignment.Center
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
        color = SneveRedLight
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = SneveTextPrimary
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
        color = SneveTextMuted
      )
    }
  }
}

@Composable
private fun SavedAddressItem(
  address: UserAddress,
  isDefault: Boolean,
  onSetDefault: () -> Unit,
  onRemove: () -> Unit
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.Top
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = address.label,
          style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
          color = SneveTextPrimary
        )
        if (isDefault) {
          Spacer(modifier = Modifier.width(6.dp))
          SneveBadge(text = "Default", color = SneveRed)
        }
      }
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = address.addressText,
        style = MaterialTheme.typography.bodySmall,
        color = SneveTextSecondary
      )
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
      if (!isDefault) {
        TextButton(onClick = onSetDefault) {
          Text("Set Default", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = SneveTextSecondary)
        }
      }
      IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = SneveTextMuted, modifier = Modifier.size(16.dp))
      }
    }
  }
}

@Composable
private fun PreferenceRow(label: String, value: String) {
  Column(modifier = Modifier.padding(vertical = 4.dp)) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      color = SneveRedLight
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodySmall,
      color = SneveTextSecondary
    )
  }
}

// -------------------------------------------------------------
// Dialog: Edit Profile Info
// -------------------------------------------------------------
@Composable
private fun EditProfileDialog(
  currentUser: UserProfile,
  onConfirm: (String, String, String) -> Unit,
  onDismiss: () -> Unit
) {
  var name by remember { mutableStateOf(currentUser.name) }
  var email by remember { mutableStateOf(currentUser.email) }
  var phone by remember { mutableStateOf(currentUser.phone) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text("Edit Personal Details", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = SneveTextPrimary)
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("Full Name") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("input_edit_name"),
          colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SneveRed, focusedTextColor = SneveTextPrimary, unfocusedTextColor = SneveTextPrimary)
        )
        OutlinedTextField(
          value = email,
          onValueChange = { email = it },
          label = { Text("Email Address") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("input_edit_email"),
          colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SneveRed, focusedTextColor = SneveTextPrimary, unfocusedTextColor = SneveTextPrimary)
        )
        OutlinedTextField(
          value = phone,
          onValueChange = { phone = it },
          label = { Text("Phone Number") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("input_edit_phone"),
          colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SneveRed, focusedTextColor = SneveTextPrimary, unfocusedTextColor = SneveTextPrimary)
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirm(name, email, phone) },
        colors = ButtonDefaults.buttonColors(containerColor = SneveRed),
        modifier = Modifier.testTag("btn_save_profile")
      ) {
        Text("Save Changes", fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel", color = SneveTextSecondary) }
    },
    containerColor = SneveSurfaceElevated
  )
}

// -------------------------------------------------------------
// Dialog: Add Address
// -------------------------------------------------------------
@Composable
private fun AddAddressDialog(
  onConfirm: (String, String) -> Unit,
  onDismiss: () -> Unit
) {
  var label by remember { mutableStateOf("Home") }
  var addressText by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text("Add Delivery Address", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = SneveTextPrimary)
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = label,
          onValueChange = { label = it },
          label = { Text("Tag (e.g. Home, Office, Villa)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("input_address_label"),
          colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SneveRed, focusedTextColor = SneveTextPrimary, unfocusedTextColor = SneveTextPrimary)
        )
        OutlinedTextField(
          value = addressText,
          onValueChange = { addressText = it },
          label = { Text("Complete Address & Pin Code") },
          modifier = Modifier.fillMaxWidth().height(90.dp).testTag("input_address_text"),
          colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SneveRed, focusedTextColor = SneveTextPrimary, unfocusedTextColor = SneveTextPrimary)
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (addressText.isNotBlank()) onConfirm(label, addressText)
        },
        colors = ButtonDefaults.buttonColors(containerColor = SneveRed),
        modifier = Modifier.testTag("btn_save_address")
      ) {
        Text("Add Address", fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel", color = SneveTextSecondary) }
    },
    containerColor = SneveSurfaceElevated
  )
}

// -------------------------------------------------------------
// Dialog: Edit Grooming Preferences
// -------------------------------------------------------------
@Composable
private fun EditPreferencesDialog(
  currentUser: UserProfile,
  onConfirm: (String, String, String) -> Unit,
  onDismiss: () -> Unit
) {
  var haircut by remember { mutableStateOf(currentUser.preferredHaircutStyle) }
  var beard by remember { mutableStateOf(currentUser.preferredBeardStyle) }
  var notes by remember { mutableStateOf(currentUser.groomingNotes) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text("Grooming & Style Preferences", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = SneveTextPrimary)
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = haircut,
          onValueChange = { haircut = it },
          label = { Text("Preferred Haircut Style") },
          modifier = Modifier.fillMaxWidth(),
          colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SneveRed, focusedTextColor = SneveTextPrimary, unfocusedTextColor = SneveTextPrimary)
        )
        OutlinedTextField(
          value = beard,
          onValueChange = { beard = it },
          label = { Text("Preferred Beard Trim / Shave") },
          modifier = Modifier.fillMaxWidth(),
          colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SneveRed, focusedTextColor = SneveTextPrimary, unfocusedTextColor = SneveTextPrimary)
        )
        OutlinedTextField(
          value = notes,
          onValueChange = { notes = it },
          label = { Text("Sensitivities / Organic Product Notes") },
          modifier = Modifier.fillMaxWidth().height(80.dp),
          colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SneveRed, focusedTextColor = SneveTextPrimary, unfocusedTextColor = SneveTextPrimary)
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirm(haircut, beard, notes) },
        colors = ButtonDefaults.buttonColors(containerColor = SneveRed)
      ) {
        Text("Save Preferences", fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel", color = SneveTextSecondary) }
    },
    containerColor = SneveSurfaceElevated
  )
}
