package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SneveRepository
import com.example.model.ActiveBooking
import com.example.model.BookingDateTime
import com.example.model.BookingPriceSummary
import com.example.model.BookingRequest
import com.example.model.CustomerDetails
import com.example.model.DateSlotOption
import com.example.model.ServiceAddress
import com.example.model.ServiceItem
import com.example.ui.components.SneveBadge
import com.example.ui.components.SneveCard
import com.example.ui.components.SneveEmblem
import com.example.ui.components.SneveOutlinedButton
import com.example.ui.components.SnevePrimaryButton
import com.example.ui.theme.SneveBackground
import com.example.ui.theme.SneveBorder
import com.example.ui.theme.SneveBorderSubtle
import com.example.ui.theme.SneveChrome
import com.example.ui.theme.SneveGold
import com.example.ui.theme.SneveRed
import com.example.ui.theme.SneveRedLight
import com.example.ui.theme.SneveSilver
import com.example.ui.theme.SneveSurface
import com.example.ui.theme.SneveSurfaceCard
import com.example.ui.theme.SneveSurfaceElevated
import com.example.ui.theme.SneveTextMuted
import com.example.ui.theme.SneveTextPrimary
import com.example.ui.theme.SneveTextSecondary
import kotlinx.coroutines.launch

private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
private val INDIAN_PHONE_REGEX = Regex("^[6-9]\\d{9}$")

enum class BookingStep(val index: Int, val title: String) {
  BROWSE_SERVICES(0, "Services"),
  DATE_TIME(1, "Schedule"),
  CUSTOMER_DETAILS(2, "Customer"),
  ADDRESS_LOCATION(3, "Location"),
  BOOKING_SUMMARY(4, "Summary"),
  BOOKING_CONFIRMATION(5, "Confirmation")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerBookingFlowScreen(
  initialService: ServiceItem? = null,
  onExitBookingFlow: () -> Unit,
  onBookingCompleted: (ActiveBooking) -> Unit = {}
) {
  val coroutineScope = rememberCoroutineScope()
  val currentUser by SneveRepository.currentUser.collectAsState()

  // Booking Flow State
  var currentStep by remember {
    mutableStateOf(if (initialService != null) BookingStep.DATE_TIME else BookingStep.BROWSE_SERVICES)
  }
  var selectedService by remember { mutableStateOf<ServiceItem?>(initialService) }

  // Date & Time State
  var availableDates by remember { mutableStateOf<List<DateSlotOption>>(emptyList()) }
  var selectedDateOption by remember { mutableStateOf<DateSlotOption?>(null) }
  var availableTimeSlots by remember { mutableStateOf<List<String>>(emptyList()) }
  var selectedTimeSlot by remember { mutableStateOf<String?>(null) }

  // Customer Details State - clean without prefilled mock data
  var customerName by remember { mutableStateOf("") }
  var customerPhone by remember { mutableStateOf("") }
  var customerEmail by remember { mutableStateOf("") }
  var customerInstructions by remember { mutableStateOf("") }

  // Address Details State
  var flatPlotBuilding by remember { mutableStateOf("") }
  var streetArea by remember { mutableStateOf("") }
  var landmark by remember { mutableStateOf("") }
  var city by remember { mutableStateOf("Mumbai") }
  var pinCode by remember { mutableStateOf("") }
  var addressType by remember { mutableStateOf("Home") }

  // Summary & Confirmation State
  var isSubmittingBooking by remember { mutableStateOf(false) }
  var confirmedBooking by remember { mutableStateOf<ActiveBooking?>(null) }
  var stepErrorMessage by remember { mutableStateOf<String?>(null) }

  // Load Date Slots
  LaunchedEffect(Unit) {
    val dates = SneveRepository.getAvailableDateSlots()
    availableDates = dates
    if (dates.isNotEmpty()) {
      selectedDateOption = dates.first()
      availableTimeSlots = SneveRepository.getAvailableTimeSlots(dates.first().id)
      selectedTimeSlot = availableTimeSlots.firstOrNull()
    }
  }

  // Calculate Progress
  val progress = when (currentStep) {
    BookingStep.BROWSE_SERVICES -> 0.16f
    BookingStep.DATE_TIME -> 0.33f
    BookingStep.CUSTOMER_DETAILS -> 0.50f
    BookingStep.ADDRESS_LOCATION -> 0.67f
    BookingStep.BOOKING_SUMMARY -> 0.84f
    BookingStep.BOOKING_CONFIRMATION -> 1.0f
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(SneveBackground)
  ) {
    // Top Bar & Progress Bar (Hidden only on confirmation)
    if (currentStep != BookingStep.BOOKING_CONFIRMATION) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(SneveSurface)
          .padding(top = 8.dp, bottom = 12.dp)
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          IconButton(
            onClick = {
              when (currentStep) {
                BookingStep.BROWSE_SERVICES -> onExitBookingFlow()
                BookingStep.DATE_TIME -> {
                  if (initialService == null) currentStep = BookingStep.BROWSE_SERVICES
                  else onExitBookingFlow()
                }
                BookingStep.CUSTOMER_DETAILS -> currentStep = BookingStep.DATE_TIME
                BookingStep.ADDRESS_LOCATION -> currentStep = BookingStep.CUSTOMER_DETAILS
                BookingStep.BOOKING_SUMMARY -> currentStep = BookingStep.ADDRESS_LOCATION
                BookingStep.BOOKING_CONFIRMATION -> onExitBookingFlow()
              }
              stepErrorMessage = null
            },
            modifier = Modifier.testTag("btn_booking_flow_back")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back",
              tint = SneveTextPrimary
            )
          }

          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = "CUSTOMER BOOKING",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
              ),
              color = SneveRed
            )
            Text(
              text = currentStep.title,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = SneveTextPrimary
            )
          }

          IconButton(
            onClick = onExitBookingFlow,
            modifier = Modifier.testTag("btn_booking_flow_close")
          ) {
            Text(
              text = "Cancel",
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
              color = SneveTextMuted
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Progress Bar
        LinearProgressIndicator(
          progress = { progress },
          modifier = Modifier
            .fillMaxWidth()
            .height(3.dp),
          color = SneveRed,
          trackColor = SneveBorderSubtle
        )
      }
    }

    // Step Error Banner if any
    AnimatedVisibility(visible = stepErrorMessage != null) {
      stepErrorMessage?.let { err ->
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .background(SneveRed.copy(alpha = 0.15f))
            .border(1.dp, SneveRed.copy(alpha = 0.4f))
            .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
          Text(
            text = err,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = SneveRedLight
          )
        }
      }
    }

    // Step Content Body
    Box(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
    ) {
      when (currentStep) {
        BookingStep.BROWSE_SERVICES -> {
          BrowseServicesStep(
            selectedService = selectedService,
            onSelectService = { srv ->
              selectedService = srv
              stepErrorMessage = null
              currentStep = BookingStep.DATE_TIME
            }
          )
        }

        BookingStep.DATE_TIME -> {
          SelectDateTimeStep(
            service = selectedService,
            availableDates = availableDates,
            selectedDate = selectedDateOption,
            onSelectDate = { option ->
              selectedDateOption = option
              stepErrorMessage = null
              coroutineScope.launch {
                availableTimeSlots = SneveRepository.getAvailableTimeSlots(option.id)
                if (selectedTimeSlot !in availableTimeSlots) {
                  selectedTimeSlot = availableTimeSlots.firstOrNull()
                }
              }
            },
            availableTimeSlots = availableTimeSlots,
            selectedTimeSlot = selectedTimeSlot,
            onSelectTimeSlot = { slot ->
              selectedTimeSlot = slot
              stepErrorMessage = null
            },
            onChangeService = {
              currentStep = BookingStep.BROWSE_SERVICES
            },
            onContinue = {
              if (selectedService == null) {
                stepErrorMessage = "Please choose a grooming service first"
              } else if (selectedDateOption == null) {
                stepErrorMessage = "Please select a preferred date"
              } else if (selectedTimeSlot == null) {
                stepErrorMessage = "Please select a preferred time slot"
              } else {
                stepErrorMessage = null
                currentStep = BookingStep.CUSTOMER_DETAILS
              }
            }
          )
        }

        BookingStep.CUSTOMER_DETAILS -> {
          EnterCustomerDetailsStep(
            name = customerName,
            onNameChange = { customerName = it; stepErrorMessage = null },
            phone = customerPhone,
            onPhoneChange = { raw ->
              val clean = raw.filter { it.isDigit() }
              if (clean.length <= 10) {
                customerPhone = clean
                stepErrorMessage = null
              }
            },
            email = customerEmail,
            onEmailChange = { customerEmail = it; stepErrorMessage = null },
            instructions = customerInstructions,
            onInstructionsChange = { customerInstructions = it },
            onContinue = {
              val trimmedName = customerName.trim()
              val trimmedEmail = customerEmail.trim()
              val cleanPhone = customerPhone.filter { it.isDigit() }

              if (trimmedName.isBlank() || trimmedName.length < 2) {
                stepErrorMessage = "Please enter customer's full legal name"
              } else if (cleanPhone.isBlank()) {
                stepErrorMessage = "Please enter 10-digit mobile number"
              } else if (cleanPhone.length != 10) {
                stepErrorMessage = "Mobile number must be exactly 10 digits"
              } else if (!INDIAN_PHONE_REGEX.matches(cleanPhone)) {
                stepErrorMessage = "Please enter a valid Indian mobile number (starts with 6-9)"
              } else if (trimmedEmail.isBlank() || !EMAIL_REGEX.matches(trimmedEmail)) {
                stepErrorMessage = "Please enter a valid email address (e.g. name@example.com)"
              } else {
                stepErrorMessage = null
                currentStep = BookingStep.ADDRESS_LOCATION
              }
            }
          )
        }

        BookingStep.ADDRESS_LOCATION -> {
          AddAddressLocationStep(
            flatPlotBuilding = flatPlotBuilding,
            onFlatPlotChange = { flatPlotBuilding = it; stepErrorMessage = null },
            streetArea = streetArea,
            onStreetAreaChange = { streetArea = it; stepErrorMessage = null },
            landmark = landmark,
            onLandmarkChange = { landmark = it },
            city = city,
            onCityChange = { city = it; stepErrorMessage = null },
            pinCode = pinCode,
            onPinCodeChange = { raw ->
              val clean = raw.filter { it.isDigit() }
              if (clean.length <= 6) {
                pinCode = clean
                stepErrorMessage = null
              }
            },
            addressType = addressType,
            onAddressTypeChange = { addressType = it },
            savedAddress = currentUser.activeAddress,
            onUseSavedAddress = {
              val raw = currentUser.activeAddress
              val parts = raw.split(",").map { it.trim() }
              if (parts.isNotEmpty()) flatPlotBuilding = parts[0]
              if (parts.size > 1) streetArea = parts.subList(1, (parts.size - 1).coerceAtLeast(1)).joinToString(", ")
              val digits = raw.filter { it.isDigit() }
              if (digits.length >= 6) pinCode = digits.takeLast(6)
              stepErrorMessage = null
            },
            onContinue = {
              val trimmedFlat = flatPlotBuilding.trim()
              val trimmedStreet = streetArea.trim()
              val trimmedCity = city.trim()
              val cleanPin = pinCode.filter { it.isDigit() }

              if (trimmedFlat.isBlank()) {
                stepErrorMessage = "Please enter Flat / House / Building details"
              } else if (trimmedStreet.isBlank()) {
                stepErrorMessage = "Please enter Street, Road, or Locality"
              } else if (trimmedCity.isBlank()) {
                stepErrorMessage = "Please specify city"
              } else if (cleanPin.length != 6) {
                stepErrorMessage = "Please enter a valid 6-digit Indian PIN code"
              } else {
                stepErrorMessage = null
                currentStep = BookingStep.BOOKING_SUMMARY
              }
            }
          )
        }

        BookingStep.BOOKING_SUMMARY -> {
          val srv = selectedService
          if (srv != null && selectedDateOption != null && selectedTimeSlot != null) {
            val priceSummary = remember(srv) { SneveRepository.calculatePriceSummary(srv.price) }
            val addressObj = ServiceAddress(
              flatPlotBuilding = flatPlotBuilding,
              streetArea = streetArea,
              landmark = landmark,
              city = city,
              pinCode = pinCode,
              addressType = addressType
            )
            val customerObj = CustomerDetails(
              name = customerName.trim(),
              phone = "+91 $customerPhone",
              email = customerEmail.trim(),
              specialInstructions = customerInstructions.trim()
            )
            val dateTimeObj = BookingDateTime(
              dateLabel = selectedDateOption?.fullDate ?: "",
              timeSlot = selectedTimeSlot ?: ""
            )

            BookingSummaryStep(
              service = srv,
              dateTime = dateTimeObj,
              customer = customerObj,
              address = addressObj,
              priceSummary = priceSummary,
              isSubmitting = isSubmittingBooking,
              onEditDateTime = { currentStep = BookingStep.DATE_TIME },
              onEditCustomer = { currentStep = BookingStep.CUSTOMER_DETAILS },
              onEditAddress = { currentStep = BookingStep.ADDRESS_LOCATION },
              onConfirmBooking = {
                isSubmittingBooking = true
                stepErrorMessage = null
                coroutineScope.launch {
                  val request = BookingRequest(
                    serviceId = srv.id,
                    serviceTitle = srv.title,
                    categoryName = srv.categoryName,
                    customerDetails = customerObj,
                    address = addressObj,
                    dateTime = dateTimeObj,
                    priceSummary = priceSummary
                  )
                  val result = SneveRepository.submitBooking(request)
                  isSubmittingBooking = false
                  result.fold(
                    onSuccess = { booking ->
                      confirmedBooking = booking
                      currentStep = BookingStep.BOOKING_CONFIRMATION
                      onBookingCompleted(booking)
                    },
                    onFailure = { err ->
                      stepErrorMessage = err.message ?: "Failed to place booking. Please try again."
                    }
                  )
                }
              }
            )
          } else {
            // Fallback if state lost
            LaunchedEffect(Unit) { currentStep = BookingStep.BROWSE_SERVICES }
          }
        }

        BookingStep.BOOKING_CONFIRMATION -> {
          confirmedBooking?.let { booking ->
            BookingConfirmationStep(
              booking = booking,
              onDone = onExitBookingFlow,
              onBookAnother = {
                selectedService = null
                confirmedBooking = null
                currentStep = BookingStep.BROWSE_SERVICES
              }
            )
          }
        }
      }
    }
  }
}

// -------------------------------------------------------------
// STEP 1: Browse Grooming Services & Select a Service
// -------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BrowseServicesStep(
  selectedService: ServiceItem?,
  onSelectService: (ServiceItem) -> Unit
) {
  var searchQuery by remember { mutableStateOf("") }
  var selectedCategoryFilter by remember { mutableStateOf("All") }

  val categoryFilters = listOf("All", "Haircuts", "Beard & Shave", "Combos", "Facials", "Color")

  val filteredServices = remember(searchQuery, selectedCategoryFilter) {
    SneveRepository.services.filter { srv ->
      val matchesSearch = searchQuery.isBlank() ||
        srv.title.contains(searchQuery, ignoreCase = true) ||
        srv.description.contains(searchQuery, ignoreCase = true) ||
        srv.categoryName.contains(searchQuery, ignoreCase = true)

      val matchesCategory = when (selectedCategoryFilter) {
        "Haircuts" -> srv.categoryId == "cat_hair"
        "Beard & Shave" -> srv.categoryId == "cat_beard"
        "Combos" -> srv.categoryId in listOf("cat_packages", "cat_wedding")
        "Facials" -> srv.categoryId == "cat_treatment"
        "Color" -> srv.categoryId == "cat_color"
        else -> true
      }

      matchesSearch && matchesCategory
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 20.dp)
  ) {
    Spacer(modifier = Modifier.height(14.dp))

    Text(
      text = "Select Grooming Service",
      style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
      color = SneveTextPrimary
    )
    Text(
      text = "Choose an executive service delivered by SNEVE certified master barbers",
      style = MaterialTheme.typography.bodySmall,
      color = SneveTextSecondary
    )

    Spacer(modifier = Modifier.height(14.dp))

    // Search Box
    OutlinedTextField(
      value = searchQuery,
      onValueChange = { searchQuery = it },
      placeholder = { Text("Search services, fades, beard sculpt, facials...", color = SneveTextMuted, style = MaterialTheme.typography.bodySmall) },
      leadingIcon = {
        Icon(Icons.Default.Search, contentDescription = null, tint = SneveRed, modifier = Modifier.size(20.dp))
      },
      singleLine = true,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("booking_service_search_input"),
      shape = RoundedCornerShape(12.dp),
      colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = SneveRed,
        unfocusedBorderColor = SneveBorder,
        focusedTextColor = SneveTextPrimary,
        unfocusedTextColor = SneveTextPrimary,
        focusedContainerColor = SneveSurfaceCard,
        unfocusedContainerColor = SneveSurfaceCard,
        cursorColor = SneveRed
      )
    )

    Spacer(modifier = Modifier.height(10.dp))

    // Category Filter Chips
    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      contentPadding = PaddingValues(vertical = 4.dp)
    ) {
      items(categoryFilters) { filter ->
        val isSelected = selectedCategoryFilter == filter
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) SneveRed else SneveSurfaceCard)
            .border(1.dp, if (isSelected) SneveRed else SneveBorder, RoundedCornerShape(20.dp))
            .clickable { selectedCategoryFilter = filter }
            .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
          Text(
            text = filter,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium),
            color = if (isSelected) Color.White else SneveTextSecondary
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Services List
    LazyColumn(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      contentPadding = PaddingValues(bottom = 24.dp)
    ) {
      items(filteredServices) { srv ->
        val isCurrentSelected = selectedService?.id == srv.id
        SneveCard(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("service_item_${srv.id}"),
          borderColor = if (isCurrentSelected) SneveRed else SneveBorder,
          backgroundColor = if (isCurrentSelected) SneveSurfaceElevated else SneveSurfaceCard,
          onClick = { onSelectService(srv) }
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              SneveBadge(text = srv.categoryName, color = SneveRed)
              Text(
                text = srv.price,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = SneveRed
              )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
              text = srv.title,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = SneveTextPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
              text = srv.description,
              style = MaterialTheme.typography.bodySmall,
              color = SneveTextSecondary,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Star, contentDescription = null, tint = SneveGold, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = "${srv.rating} (${srv.reviewCount})",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = SneveTextPrimary
                )
                Spacer(modifier = Modifier.width(12.dp))
                Icon(Icons.Default.AccessTime, contentDescription = null, tint = SneveTextMuted, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = srv.duration,
                  style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                  color = SneveTextMuted
                )
              }

              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(8.dp))
                  .background(if (isCurrentSelected) SneveRed else SneveSurface)
                  .border(1.dp, if (isCurrentSelected) SneveRedLight else SneveBorder, RoundedCornerShape(8.dp))
                  .padding(horizontal = 12.dp, vertical = 6.dp)
              ) {
                Text(
                  text = if (isCurrentSelected) "Selected ✓" else "Select Service",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = if (isCurrentSelected) Color.White else SneveRedLight
                )
              }
            }
          }
        }
      }
    }
  }
}

// -------------------------------------------------------------
// STEP 2: Select Preferred Date & Time
// -------------------------------------------------------------
@Composable
private fun SelectDateTimeStep(
  service: ServiceItem?,
  availableDates: List<DateSlotOption>,
  selectedDate: DateSlotOption?,
  onSelectDate: (DateSlotOption) -> Unit,
  availableTimeSlots: List<String>,
  selectedTimeSlot: String?,
  onSelectTimeSlot: (String) -> Unit,
  onChangeService: () -> Unit,
  onContinue: () -> Unit
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 20.dp)
      .verticalScroll(rememberScrollState())
  ) {
    Spacer(modifier = Modifier.height(14.dp))

    // Selected Service Banner
    service?.let { srv ->
      SneveCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = SneveSurfaceElevated,
        borderColor = SneveRed.copy(alpha = 0.5f)
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              SneveBadge(text = srv.categoryName, color = SneveRed)
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = srv.duration,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = SneveTextMuted
              )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = srv.title,
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = SneveTextPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }

          Column(horizontalAlignment = Alignment.End) {
            Text(
              text = srv.price,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
              color = SneveRed
            )
            Text(
              text = "Change",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = SneveTextMuted,
              modifier = Modifier
                .clickable(onClick = onChangeService)
                .padding(top = 2.dp)
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(20.dp))

    // Section: Date Selection
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = SneveRed, modifier = Modifier.size(20.dp))
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = "Select Preferred Date",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = SneveTextPrimary
      )
    }
    Text(
      text = "Select an available day for on-demand barber dispatch",
      style = MaterialTheme.typography.bodySmall,
      color = SneveTextSecondary
    )

    Spacer(modifier = Modifier.height(12.dp))

    // Horizontal Date Picker
    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      contentPadding = PaddingValues(vertical = 4.dp)
    ) {
      items(availableDates) { dateOption ->
        val isSelected = selectedDate?.id == dateOption.id
        Box(
          modifier = Modifier
            .width(82.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) SneveRed.copy(alpha = 0.2f) else SneveSurfaceCard)
            .border(
              width = if (isSelected) 2.dp else 1.dp,
              color = if (isSelected) SneveRed else SneveBorder,
              shape = RoundedCornerShape(16.dp)
            )
            .clickable { onSelectDate(dateOption) }
            .padding(vertical = 12.dp, horizontal = 8.dp)
            .testTag("date_slot_${dateOption.id}"),
          contentAlignment = Alignment.Center
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = dateOption.dayName,
              style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 11.sp
              ),
              color = if (isSelected) SneveSilver else SneveTextSecondary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
              text = dateOption.dayNumber,
              style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp
              ),
              color = if (isSelected) Color.White else SneveTextPrimary
            )

            Text(
              text = dateOption.monthName,
              style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
              color = SneveTextMuted
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(24.dp))

    // Section: Time Slot Selection
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(Icons.Default.AccessTime, contentDescription = null, tint = SneveRed, modifier = Modifier.size(20.dp))
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = "Select Arrival Time Window",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = SneveTextPrimary
      )
    }
    Text(
      text = "Barber arrives within this designated window with sterile gear",
      style = MaterialTheme.typography.bodySmall,
      color = SneveTextSecondary
    )

    Spacer(modifier = Modifier.height(12.dp))

    // Time Slots (Grouped by time of day)
    val morningSlots = availableTimeSlots.filter { it.contains("AM") }
    val afternoonSlots = availableTimeSlots.filter { it.contains("01:") || it.contains("02:") || it.contains("04:") }
    val eveningSlots = availableTimeSlots.filter { it.contains("05:") || it.contains("07:") || it.contains("08:") }

    TimeSlotGroup(title = "Morning", slots = morningSlots, selectedSlot = selectedTimeSlot, onSelectSlot = onSelectTimeSlot)
    Spacer(modifier = Modifier.height(10.dp))
    TimeSlotGroup(title = "Afternoon", slots = afternoonSlots, selectedSlot = selectedTimeSlot, onSelectSlot = onSelectTimeSlot)
    Spacer(modifier = Modifier.height(10.dp))
    TimeSlotGroup(title = "Evening", slots = eveningSlots, selectedSlot = selectedTimeSlot, onSelectSlot = onSelectTimeSlot)

    Spacer(modifier = Modifier.height(24.dp))

    // Action Button
    SnevePrimaryButton(
      text = "Continue to Customer Details",
      icon = Icons.AutoMirrored.Filled.ArrowForward,
      onClick = onContinue,
      modifier = Modifier.testTag("btn_continue_to_customer_details")
    )

    Spacer(modifier = Modifier.height(20.dp))
  }
}

@Composable
private fun TimeSlotGroup(
  title: String,
  slots: List<String>,
  selectedSlot: String?,
  onSelectSlot: (String) -> Unit
) {
  if (slots.isEmpty()) return
  Column {
    Text(
      text = title.uppercase(),
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
      color = SneveTextMuted
    )
    Spacer(modifier = Modifier.height(6.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      slots.forEach { slot ->
        val isSelected = selectedSlot == slot
        Box(
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) SneveRed else SneveSurfaceCard)
            .border(1.dp, if (isSelected) SneveRedLight else SneveBorder, RoundedCornerShape(12.dp))
            .clickable { onSelectSlot(slot) }
            .padding(vertical = 10.dp, horizontal = 6.dp)
            .testTag("time_slot_${slot.replace(" ", "_")}"),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = slot,
            style = MaterialTheme.typography.bodySmall.copy(
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
              fontSize = 11.sp
            ),
            color = if (isSelected) Color.White else SneveTextPrimary,
            textAlign = TextAlign.Center
          )
        }
      }
    }
  }
}

// -------------------------------------------------------------
// STEP 3: Enter Customer Details
// -------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EnterCustomerDetailsStep(
  name: String,
  onNameChange: (String) -> Unit,
  phone: String,
  onPhoneChange: (String) -> Unit,
  email: String,
  onEmailChange: (String) -> Unit,
  instructions: String,
  onInstructionsChange: (String) -> Unit,
  onContinue: () -> Unit
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 20.dp)
      .verticalScroll(rememberScrollState())
  ) {
    Spacer(modifier = Modifier.height(14.dp))

    Text(
      text = "Enter Customer Details",
      style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
      color = SneveTextPrimary
    )
    Text(
      text = "Who should our master barber contact and greet upon arrival?",
      style = MaterialTheme.typography.bodySmall,
      color = SneveTextSecondary
    )

    Spacer(modifier = Modifier.height(18.dp))

    // Full Name Input
    OutlinedTextField(
      value = name,
      onValueChange = onNameChange,
      label = { Text("Customer Full Name *") },
      placeholder = { Text("Enter full legal name") },
      leadingIcon = {
        Icon(Icons.Default.Person, contentDescription = null, tint = SneveRed)
      },
      singleLine = true,
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Next),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("input_customer_name"),
      shape = RoundedCornerShape(12.dp),
      colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = SneveRed,
        unfocusedBorderColor = SneveBorder,
        focusedTextColor = SneveTextPrimary,
        unfocusedTextColor = SneveTextPrimary,
        focusedContainerColor = SneveSurfaceCard,
        unfocusedContainerColor = SneveSurfaceCard,
        cursorColor = SneveRed
      )
    )

    Spacer(modifier = Modifier.height(14.dp))

    // Phone Number Input (10 Digits India)
    OutlinedTextField(
      value = phone,
      onValueChange = onPhoneChange,
      label = { Text("Mobile Phone Number *") },
      placeholder = { Text("Enter 10-digit mobile number") },
      prefix = {
        Text(
          text = "+91 ",
          style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
          color = SneveGold
        )
      },
      leadingIcon = {
        Icon(Icons.Default.Phone, contentDescription = null, tint = SneveRed)
      },
      supportingText = {
        Text(text = "10 digits required for driver & barber SMS dispatch", color = SneveTextMuted, fontSize = 11.sp)
      },
      singleLine = true,
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("input_customer_phone"),
      shape = RoundedCornerShape(12.dp),
      colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = SneveRed,
        unfocusedBorderColor = SneveBorder,
        focusedTextColor = SneveTextPrimary,
        unfocusedTextColor = SneveTextPrimary,
        focusedContainerColor = SneveSurfaceCard,
        unfocusedContainerColor = SneveSurfaceCard,
        cursorColor = SneveRed
      )
    )

    Spacer(modifier = Modifier.height(14.dp))

    // Email Address Input
    OutlinedTextField(
      value = email,
      onValueChange = onEmailChange,
      label = { Text("Email Address for Invoice & Receipt *") },
      placeholder = { Text("Enter email address (e.g. name@example.com)") },
      leadingIcon = {
        Icon(Icons.Default.Email, contentDescription = null, tint = SneveRed)
      },
      singleLine = true,
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("input_customer_email"),
      shape = RoundedCornerShape(12.dp),
      colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = SneveRed,
        unfocusedBorderColor = SneveBorder,
        focusedTextColor = SneveTextPrimary,
        unfocusedTextColor = SneveTextPrimary,
        focusedContainerColor = SneveSurfaceCard,
        unfocusedContainerColor = SneveSurfaceCard,
        cursorColor = SneveRed
      )
    )

    Spacer(modifier = Modifier.height(14.dp))

    // Special Instructions / Stylist Notes
    OutlinedTextField(
      value = instructions,
      onValueChange = onInstructionsChange,
      label = { Text("Barber Preferences / Instructions (Optional)") },
      placeholder = { Text("e.g. Skin sensitive to razors, quiet cut preferred, gate code #802...") },
      minLines = 3,
      maxLines = 4,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("input_customer_instructions"),
      shape = RoundedCornerShape(12.dp),
      colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = SneveRed,
        unfocusedBorderColor = SneveBorder,
        focusedTextColor = SneveTextPrimary,
        unfocusedTextColor = SneveTextPrimary,
        focusedContainerColor = SneveSurfaceCard,
        unfocusedContainerColor = SneveSurfaceCard,
        cursorColor = SneveRed
      )
    )

    Spacer(modifier = Modifier.height(26.dp))

    SnevePrimaryButton(
      text = "Continue to Service Location",
      icon = Icons.AutoMirrored.Filled.ArrowForward,
      onClick = onContinue,
      modifier = Modifier.testTag("btn_continue_to_location")
    )

    Spacer(modifier = Modifier.height(20.dp))
  }
}

// -------------------------------------------------------------
// STEP 4: Add Address / Location Details
// -------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddAddressLocationStep(
  flatPlotBuilding: String,
  onFlatPlotChange: (String) -> Unit,
  streetArea: String,
  onStreetAreaChange: (String) -> Unit,
  landmark: String,
  onLandmarkChange: (String) -> Unit,
  city: String,
  onCityChange: (String) -> Unit,
  pinCode: String,
  onPinCodeChange: (String) -> Unit,
  addressType: String,
  onAddressTypeChange: (String) -> Unit,
  savedAddress: String,
  onUseSavedAddress: () -> Unit,
  onContinue: () -> Unit
) {
  val addressTypes = listOf("Home", "Office", "Hotel")
  val metroCities = listOf("Mumbai", "Bengaluru", "Delhi NCR", "Hyderabad", "Pune")

  val hasSelectedAddress = flatPlotBuilding.isNotBlank() && streetArea.isNotBlank()
  var isEditingLocation by remember { mutableStateOf(!hasSelectedAddress) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 20.dp)
      .verticalScroll(rememberScrollState())
  ) {
    Spacer(modifier = Modifier.height(14.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Service Delivery Address",
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
          color = SneveTextPrimary
        )
        Text(
          text = "Where should the mobile barber suite be dispatched?",
          style = MaterialTheme.typography.bodySmall,
          color = SneveTextSecondary
        )
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Selected Delivery Address Card with Edit Location Button
    if (hasSelectedAddress) {
      SneveCard(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("card_selected_delivery_location"),
        backgroundColor = SneveSurfaceElevated,
        borderColor = SneveRedLight
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = SneveRed,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "DELIVERY ADDRESS SELECTED",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  letterSpacing = 1.sp
                ),
                color = SneveRedLight
              )
            }

            // Edit Location Button
            OutlinedButton(
              onClick = { isEditingLocation = !isEditingLocation },
              modifier = Modifier.testTag("btn_edit_location"),
              shape = RoundedCornerShape(8.dp),
              border = BorderStroke(1.dp, SneveBorder),
              colors = ButtonDefaults.outlinedButtonColors(contentColor = SneveTextPrimary),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
              Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = null,
                tint = SneveRed,
                modifier = Modifier.size(14.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = if (isEditingLocation) "Hide Editor" else "Edit Location",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Row(verticalAlignment = Alignment.Top) {
            Box(
              modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(SneveRed.copy(alpha = 0.15f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                tint = SneveRed,
                modifier = Modifier.size(18.dp)
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              SneveBadge(text = addressType, color = SneveRed)
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "$flatPlotBuilding, $streetArea" +
                  (if (landmark.isNotBlank()) ", Near $landmark" else "") +
                  ", $city - $pinCode",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = SneveTextPrimary
              )
            }
          }
        }
      }
      Spacer(modifier = Modifier.height(14.dp))
    }

    // Quick Fill from Profile Button
    if (savedAddress.isNotBlank()) {
      SneveCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = SneveSurfaceElevated,
        borderColor = SneveBorderSubtle,
        onClick = {
          onUseSavedAddress()
          isEditingLocation = false
        }
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(Icons.Default.LocationOn, contentDescription = null, tint = SneveRed, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Use Saved Profile Address",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = SneveTextPrimary
            )
            Text(
              text = savedAddress,
              style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
              color = SneveTextMuted,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
          Text(
            text = "Auto-Fill",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = SneveRedLight
          )
        }
      }
      Spacer(modifier = Modifier.height(14.dp))
    }

    // Address Type Selection Chips
    Text(
      text = "ADDRESS TYPE",
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
      color = SneveTextMuted
    )
    Spacer(modifier = Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      addressTypes.forEach { type ->
        val isSelected = addressType == type
        val icon = when (type) {
          "Home" -> Icons.Default.Home
          "Office" -> Icons.Default.Work
          else -> Icons.Default.Apartment
        }
        Box(
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) SneveRed.copy(alpha = 0.2f) else SneveSurfaceCard)
            .border(1.dp, if (isSelected) SneveRed else SneveBorder, RoundedCornerShape(12.dp))
            .clickable { onAddressTypeChange(type) }
            .padding(vertical = 10.dp),
          contentAlignment = Alignment.Center
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = icon,
              contentDescription = null,
              tint = if (isSelected) SneveRedLight else SneveTextMuted,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = type,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = if (isSelected) Color.White else SneveTextSecondary
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Flat / House / Building
    OutlinedTextField(
      value = flatPlotBuilding,
      onValueChange = onFlatPlotChange,
      label = { Text("Flat / House / Suite / Building No. *") },
      placeholder = { Text("e.g. Flat 802, Aster Heights") },
      singleLine = true,
      keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("input_address_flat"),
      shape = RoundedCornerShape(12.dp),
      colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = SneveRed,
        unfocusedBorderColor = SneveBorder,
        focusedTextColor = SneveTextPrimary,
        unfocusedTextColor = SneveTextPrimary,
        focusedContainerColor = SneveSurfaceCard,
        unfocusedContainerColor = SneveSurfaceCard,
        cursorColor = SneveRed
      )
    )

    Spacer(modifier = Modifier.height(12.dp))

    // Street / Area / Locality
    OutlinedTextField(
      value = streetArea,
      onValueChange = onStreetAreaChange,
      label = { Text("Street, Area or Locality *") },
      placeholder = { Text("e.g. Pali Hill, Bandra West") },
      singleLine = true,
      keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("input_address_street"),
      shape = RoundedCornerShape(12.dp),
      colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = SneveRed,
        unfocusedBorderColor = SneveBorder,
        focusedTextColor = SneveTextPrimary,
        unfocusedTextColor = SneveTextPrimary,
        focusedContainerColor = SneveSurfaceCard,
        unfocusedContainerColor = SneveSurfaceCard,
        cursorColor = SneveRed
      )
    )

    Spacer(modifier = Modifier.height(12.dp))

    // Landmark (Optional)
    OutlinedTextField(
      value = landmark,
      onValueChange = onLandmarkChange,
      label = { Text("Nearby Landmark (Optional)") },
      placeholder = { Text("e.g. Near St. Anne's Church") },
      singleLine = true,
      keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("input_address_landmark"),
      shape = RoundedCornerShape(12.dp),
      colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = SneveRed,
        unfocusedBorderColor = SneveBorder,
        focusedTextColor = SneveTextPrimary,
        unfocusedTextColor = SneveTextPrimary,
        focusedContainerColor = SneveSurfaceCard,
        unfocusedContainerColor = SneveSurfaceCard,
        cursorColor = SneveRed
      )
    )

    Spacer(modifier = Modifier.height(12.dp))

    // City presets
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      metroCities.take(4).forEach { metro ->
        val isSelected = city.equals(metro, ignoreCase = true)
        Box(
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) SneveRed.copy(alpha = 0.2f) else SneveSurfaceCard)
            .border(1.dp, if (isSelected) SneveRed else SneveBorderSubtle, RoundedCornerShape(8.dp))
            .clickable { onCityChange(metro) }
            .padding(vertical = 6.dp),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = metro,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
            color = if (isSelected) SneveRedLight else SneveTextSecondary
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    // City & PIN Code Row
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      OutlinedTextField(
        value = city,
        onValueChange = onCityChange,
        label = { Text("City *") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        modifier = Modifier
          .weight(1.2f)
          .testTag("input_address_city"),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = SneveRed,
          unfocusedBorderColor = SneveBorder,
          focusedTextColor = SneveTextPrimary,
          unfocusedTextColor = SneveTextPrimary,
          focusedContainerColor = SneveSurfaceCard,
          unfocusedContainerColor = SneveSurfaceCard,
          cursorColor = SneveRed
        )
      )

      OutlinedTextField(
        value = pinCode,
        onValueChange = onPinCodeChange,
        label = { Text("PIN Code *") },
        placeholder = { Text("400050") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
        modifier = Modifier
          .weight(1f)
          .testTag("input_address_pincode"),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = SneveRed,
          unfocusedBorderColor = SneveBorder,
          focusedTextColor = SneveTextPrimary,
          unfocusedTextColor = SneveTextPrimary,
          focusedContainerColor = SneveSurfaceCard,
          unfocusedContainerColor = SneveSurfaceCard,
          cursorColor = SneveRed
        )
      )
    }

    Spacer(modifier = Modifier.height(26.dp))

    if (hasSelectedAddress) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        OutlinedButton(
          onClick = { isEditingLocation = false },
          modifier = Modifier.weight(1f),
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, SneveBorder),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = SneveTextPrimary)
        ) {
          Text("Save Location")
        }
        SnevePrimaryButton(
          text = "Review Summary",
          icon = Icons.AutoMirrored.Filled.ArrowForward,
          onClick = onContinue,
          modifier = Modifier
            .weight(1.2f)
            .testTag("btn_continue_to_summary")
        )
      }
    } else {
      SnevePrimaryButton(
        text = "Review Booking Summary",
        icon = Icons.AutoMirrored.Filled.ArrowForward,
        onClick = onContinue,
        modifier = Modifier.testTag("btn_continue_to_summary")
      )
    }

    Spacer(modifier = Modifier.height(20.dp))
  }
}

// -------------------------------------------------------------
// STEP 5: Booking Summary & Price Breakdown
// -------------------------------------------------------------
@Composable
private fun BookingSummaryStep(
  service: ServiceItem,
  dateTime: BookingDateTime,
  customer: CustomerDetails,
  address: ServiceAddress,
  priceSummary: BookingPriceSummary,
  isSubmitting: Boolean,
  onEditDateTime: () -> Unit,
  onEditCustomer: () -> Unit,
  onEditAddress: () -> Unit,
  onConfirmBooking: () -> Unit
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 20.dp)
      .verticalScroll(rememberScrollState())
  ) {
    Spacer(modifier = Modifier.height(14.dp))

    Text(
      text = "Booking Summary",
      style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
      color = SneveTextPrimary
    )
    Text(
      text = "Review your grooming order details before confirming",
      style = MaterialTheme.typography.bodySmall,
      color = SneveTextSecondary
    )

    Spacer(modifier = Modifier.height(16.dp))

    // 1. Service Section
    SneveCard(
      modifier = Modifier.fillMaxWidth(),
      backgroundColor = SneveSurfaceElevated
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          SneveBadge(text = service.categoryName, color = SneveRed)
          Text(
            text = service.price,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = SneveRed
          )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = service.title,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = SneveTextPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.AccessTime, contentDescription = null, tint = SneveTextMuted, modifier = Modifier.size(14.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "${service.duration} Session",
            style = MaterialTheme.typography.bodySmall,
            color = SneveTextSecondary
          )
          Spacer(modifier = Modifier.width(12.dp))
          Icon(Icons.Default.Star, contentDescription = null, tint = SneveGold, modifier = Modifier.size(14.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "${service.rating} SNEVE Score",
            style = MaterialTheme.typography.bodySmall,
            color = SneveTextSecondary
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // 2. Schedule Card
    SneveCard(
      modifier = Modifier.fillMaxWidth(),
      backgroundColor = SneveSurfaceCard
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f)
        ) {
          Box(
            modifier = Modifier
              .size(36.dp)
              .clip(CircleShape)
              .background(SneveRed.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = SneveRed, modifier = Modifier.size(18.dp))
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = "SCHEDULED ARRIVAL",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
              color = SneveTextMuted
            )
            Text(
              text = dateTime.toFormattedString(),
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
              color = SneveTextPrimary
            )
          }
        }
        IconButton(onClick = onEditDateTime) {
          Icon(Icons.Default.Edit, contentDescription = "Edit Schedule", tint = SneveRed, modifier = Modifier.size(18.dp))
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // 3. Customer Info Card
    SneveCard(
      modifier = Modifier.fillMaxWidth(),
      backgroundColor = SneveSurfaceCard
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f)
        ) {
          Box(
            modifier = Modifier
              .size(36.dp)
              .clip(CircleShape)
              .background(SneveRed.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(Icons.Default.Person, contentDescription = null, tint = SneveRed, modifier = Modifier.size(18.dp))
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = "CUSTOMER",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
              color = SneveTextMuted
            )
            Text(
              text = customer.name,
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
              color = SneveTextPrimary
            )
            Text(
              text = "${customer.phone} • ${customer.email}",
              style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
              color = SneveTextSecondary
            )
            if (customer.specialInstructions.isNotBlank()) {
              Text(
                text = "Note: \"${customer.specialInstructions}\"",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = SneveGold
              )
            }
          }
        }
        IconButton(onClick = onEditCustomer) {
          Icon(Icons.Default.Edit, contentDescription = "Edit Customer", tint = SneveRed, modifier = Modifier.size(18.dp))
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // 4. Delivery Address Card
    SneveCard(
      modifier = Modifier.fillMaxWidth(),
      backgroundColor = SneveSurfaceCard
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f)
        ) {
          Box(
            modifier = Modifier
              .size(36.dp)
              .clip(CircleShape)
              .background(SneveRed.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(Icons.Default.LocationOn, contentDescription = null, tint = SneveRed, modifier = Modifier.size(18.dp))
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = "DELIVERY LOCATION",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                color = SneveTextMuted
              )
              Spacer(modifier = Modifier.width(6.dp))
              SneveBadge(text = address.addressType, color = SneveRed)
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = address.toFormattedString(),
              style = MaterialTheme.typography.bodySmall,
              color = SneveTextPrimary
            )
          }
        }
        OutlinedButton(
          onClick = onEditAddress,
          modifier = Modifier.testTag("btn_summary_edit_location"),
          shape = RoundedCornerShape(8.dp),
          border = BorderStroke(1.dp, SneveBorder),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = SneveTextPrimary),
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
        ) {
          Icon(Icons.Default.Edit, contentDescription = null, tint = SneveRed, modifier = Modifier.size(14.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Edit Location", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // 5. Payment & Price Breakdown Card with Arrow and Total Price
    var showPriceBreakdownSheet by remember { mutableStateOf(false) }

    SneveCard(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("card_payment_price_breakdown"),
      backgroundColor = SneveSurfaceElevated,
      borderColor = SneveBorderSubtle,
      onClick = { showPriceBreakdownSheet = true }
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f)
        ) {
          Box(
            modifier = Modifier
              .size(42.dp)
              .clip(CircleShape)
              .background(SneveRed.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.ReceiptLong,
              contentDescription = null,
              tint = SneveRed,
              modifier = Modifier.size(22.dp)
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(
              text = "Payment & Price Breakdown",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = SneveTextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "Tap to view",
              style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
              color = SneveTextMuted
            )
          }
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.clickable { showPriceBreakdownSheet = true }
        ) {
          Text(
            text = priceSummary.totalFormatted,
            style = MaterialTheme.typography.titleLarge.copy(
              fontWeight = FontWeight.ExtraBold,
              fontSize = 19.sp
            ),
            color = SneveRed
          )
          Spacer(modifier = Modifier.width(4.dp))
          IconButton(
            onClick = { showPriceBreakdownSheet = true },
            modifier = Modifier
              .size(36.dp)
              .testTag("btn_open_price_sheet")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
              contentDescription = "Open Price Breakdown",
              tint = SneveSilver,
              modifier = Modifier.size(24.dp)
            )
          }
        }
      }
    }

    if (showPriceBreakdownSheet) {
      PriceBreakdownBottomSheet(
        service = service,
        priceSummary = priceSummary,
        onDismiss = { showPriceBreakdownSheet = false }
      )
    }

    Spacer(modifier = Modifier.height(20.dp))

    // Confirm Booking Action
    SnevePrimaryButton(
      text = "Confirm Booking • ${priceSummary.totalFormatted}",
      icon = Icons.Default.CheckCircle,
      isLoading = isSubmitting,
      onClick = onConfirmBooking,
      modifier = Modifier.testTag("btn_confirm_final_booking")
    )

    Spacer(modifier = Modifier.height(24.dp))
  }
}

// -------------------------------------------------------------
// STEP 6: Booking Confirmation
// -------------------------------------------------------------
@Composable
private fun BookingConfirmationStep(
  booking: ActiveBooking,
  onDone: () -> Unit,
  onBookAnother: () -> Unit
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 20.dp)
      .verticalScroll(rememberScrollState()),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Spacer(modifier = Modifier.height(28.dp))

    // Success Emblem
    Box(
      modifier = Modifier
        .size(80.dp)
        .clip(CircleShape)
        .background(SneveRed.copy(alpha = 0.16f))
        .border(2.dp, SneveRed, CircleShape),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = Icons.Default.CheckCircle,
        contentDescription = null,
        tint = SneveRedLight,
        modifier = Modifier.size(48.dp)
      )
    }

    Spacer(modifier = Modifier.height(16.dp))

    Text(
      text = "Grooming Appointment Confirmed",
      style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
      color = SneveTextPrimary,
      textAlign = TextAlign.Center
    )

    Spacer(modifier = Modifier.height(6.dp))

    Text(
      text = "Your booking request has been confirmed. A certified SNEVE Master Barber has been assigned.",
      style = MaterialTheme.typography.bodySmall,
      color = SneveTextSecondary,
      textAlign = TextAlign.Center
    )

    Spacer(modifier = Modifier.height(20.dp))

    // Booking Code Reference Box
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(SneveSurfaceElevated)
        .border(1.dp, SneveBorder, RoundedCornerShape(16.dp))
        .padding(vertical = 14.dp, horizontal = 20.dp),
      contentAlignment = Alignment.Center
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = "BOOKING REFERENCE ID",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp),
          color = SneveTextMuted
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = booking.bookingCode,
          style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black, letterSpacing = 2.sp),
          color = SneveSilver
        )
        Spacer(modifier = Modifier.height(4.dp))
        SneveBadge(text = "STATUS: ${booking.status.label.uppercase()}", color = SneveRed)
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Booking Details Card
    SneveCard(
      modifier = Modifier.fillMaxWidth(),
      backgroundColor = SneveSurfaceCard
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        // Service
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(text = "Service:", style = MaterialTheme.typography.bodySmall, color = SneveTextMuted)
          Text(text = booking.serviceTitle, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = SneveTextPrimary)
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Time
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(text = "Scheduled Arrival:", style = MaterialTheme.typography.bodySmall, color = SneveTextMuted)
          Text(text = booking.scheduledTime, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = SneveGold)
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Address
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(text = "Destination:", style = MaterialTheme.typography.bodySmall, color = SneveTextMuted)
          Text(
            text = booking.address,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = SneveTextPrimary,
            modifier = Modifier.width(200.dp),
            textAlign = TextAlign.End
          )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Price
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(text = "Total Payable:", style = MaterialTheme.typography.bodySmall, color = SneveTextMuted)
          Text(text = booking.totalPrice, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.ExtraBold), color = SneveRed)
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Assigned Barber Card
    SneveCard(
      modifier = Modifier.fillMaxWidth(),
      backgroundColor = SneveSurfaceElevated,
      borderColor = SneveRed.copy(alpha = 0.4f)
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        SneveEmblem(size = 46.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = booking.providerName,
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = SneveTextPrimary
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(Icons.Default.Verified, contentDescription = null, tint = SneveRed, modifier = Modifier.size(16.dp))
          }
          Text(
            text = booking.providerTier,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
            color = SneveTextSecondary
          )
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Star, contentDescription = null, tint = SneveGold, modifier = Modifier.size(12.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "${booking.providerRating} • Sanitized Single-Use Kit Dispatched",
              style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
              color = SneveTextMuted
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(24.dp))

    // Return Home Primary Button
    SnevePrimaryButton(
      text = "Return to Home",
      onClick = onDone,
      modifier = Modifier.testTag("btn_booking_done")
    )

    Spacer(modifier = Modifier.height(10.dp))

    SneveOutlinedButton(
      text = "Browse More Services",
      onClick = onBookAnother,
      modifier = Modifier.testTag("btn_book_another")
    )

    Spacer(modifier = Modifier.height(30.dp))
  }
}

// -------------------------------------------------------------
// BOTTOM SHEET: Bill Summary Details (compact, matching reference image)
// -------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PriceBreakdownBottomSheet(
  service: ServiceItem,
  priceSummary: BookingPriceSummary,
  onDismiss: () -> Unit
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var selectedTip by remember { mutableStateOf<Int?>(null) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = Color.Transparent,
    scrimColor = Color.Black.copy(alpha = 0.65f),
    dragHandle = null
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .wrapContentHeight(),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      // 1. Floating Circular Close Button in Scrim (as in reference image)
      Box(
        modifier = Modifier
          .size(42.dp)
          .clip(CircleShape)
          .background(Color(0xFF2C2C2E))
          .clickable { onDismiss() }
          .testTag("btn_close_price_sheet"),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Default.Close,
          contentDescription = "Close",
          tint = Color.White,
          modifier = Modifier.size(20.dp)
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      // 2. White Card Sheet Body (as in reference image)
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .wrapContentHeight(),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = Color.White
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 20.dp)
            .navigationBarsPadding()
        ) {
          // Title
          Text(
            text = "Bill Summary",
            style = MaterialTheme.typography.headlineSmall.copy(
              fontWeight = FontWeight.Bold,
              fontSize = 24.sp
            ),
            color = Color(0xFF111111)
          )

          Spacer(modifier = Modifier.height(14.dp))

          // Bill items card with subtle border
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .background(Color.White)
              .border(1.dp, Color(0xFFE5E5EA), RoundedCornerShape(16.dp))
          ) {
            Column {
              Column(modifier = Modifier.padding(16.dp)) {
                // Item total
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "Item total",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                    color = Color(0xFF1C1C1E)
                  )
                  Text(
                    text = priceSummary.basePriceFormatted,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                    color = Color(0xFF1C1C1E)
                  )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Delivery partner fee
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "Delivery partner fee",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                    color = Color(0xFF1C1C1E)
                  )
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                      text = "₹46",
                      style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        textDecoration = TextDecoration.LineThrough
                      ),
                      color = Color(0xFF8E8E93)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = "₹0",
                      style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                      color = Color(0xFFB45309)
                    )
                  }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Platform fee
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "Platform fee",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                    color = Color(0xFF1C1C1E)
                  )
                  Text(
                    text = "₹14.99",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                    color = Color(0xFF1C1C1E)
                  )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // GST (govt. taxes)
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "GST (govt. taxes)",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                    color = Color(0xFF1C1C1E)
                  )
                  Text(
                    text = priceSummary.gstFormatted,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                    color = Color(0xFF1C1C1E)
                  )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Divider(color = Color(0xFFE5E5EA), thickness = 1.dp)
                Spacer(modifier = Modifier.height(14.dp))

                // Grand Total
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "Grand Total",
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                    color = Color(0xFF111111)
                  )
                  Text(
                    text = "₹${priceSummary.basePrice + 15 + priceSummary.gstAmount}",
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                    color = Color(0xFF111111)
                  )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Special Atelier Launch Offer
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "Atelier Launch Perk - (SNEVEFIRST)",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium),
                    color = Color(0xFF1D4ED8)
                  )
                  Text(
                    text = "- ₹${15 + priceSummary.gstAmount}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                    color = Color(0xFF1D4ED8)
                  )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // To pay
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "To pay",
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.ExtraBold),
                    color = Color(0xFF111111)
                  )
                  Text(
                    text = priceSummary.totalFormatted,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, fontWeight = FontWeight.ExtraBold),
                    color = Color(0xFF111111)
                  )
                }
              }

              // Wavy / banner savings ribbon at the bottom of the card
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(Color(0xFFEFF6FF))
                  .padding(horizontal = 14.dp, vertical = 10.dp)
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(text = "🥳", fontSize = 16.sp)
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = "You saved ₹${46 + 15 + priceSummary.gstAmount}, including ₹46 with SNEVE",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
                    color = Color(0xFF1E40AF)
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          // GRATITUDE CORNER (as in reference image)
          Text(
            text = "GRATITUDE CORNER",
            style = MaterialTheme.typography.labelSmall.copy(
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              letterSpacing = 2.sp
            ),
            color = Color(0xFF6B7280),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
          )

          Spacer(modifier = Modifier.height(10.dp))

          // Tip Card
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .background(Color(0xFFF9FAFB))
              .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(16.dp))
              .padding(14.dp)
          ) {
            Column {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Tip your master barber",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF111827)
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = "They'll get notified instantly. The full tip is sent after delivery",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = Color(0xFF6B7280)
                  )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                  modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFEE2E2)),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = Color(0xFFDC2626),
                    modifier = Modifier.size(20.dp)
                  )
                }
              }

              Spacer(modifier = Modifier.height(10.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                listOf(10, 15, 20).forEach { amount ->
                  val isTipSelected = selectedTip == amount
                  Box(
                    modifier = Modifier
                      .weight(1f)
                      .clip(RoundedCornerShape(8.dp))
                      .border(
                        width = 1.dp,
                        color = if (isTipSelected) Color(0xFFDC2626) else Color(0xFFD1D5DB),
                        shape = RoundedCornerShape(8.dp)
                      )
                      .background(if (isTipSelected) Color(0xFFFEF2F2) else Color.White)
                      .clickable { selectedTip = if (isTipSelected) null else amount }
                      .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                  ) {
                    Text(
                      text = "₹$amount",
                      style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                      color = if (isTipSelected) Color(0xFFDC2626) else Color(0xFF111827)
                    )
                  }
                }
                Box(
                  modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, Color(0xFFD1D5DB), RoundedCornerShape(8.dp))
                    .background(Color.White)
                    .clickable { selectedTip = 50 }
                    .padding(vertical = 8.dp),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = "Other",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = Color(0xFF374151)
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
