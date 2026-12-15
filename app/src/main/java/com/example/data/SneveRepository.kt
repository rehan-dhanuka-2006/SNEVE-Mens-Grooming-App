package com.example.data

import com.example.model.ActiveBooking
import com.example.model.BookingDateTime
import com.example.model.BookingPriceSummary
import com.example.model.BookingRequest
import com.example.model.BookingStatus
import com.example.model.CustomerDetails
import com.example.model.DateSlotOption
import com.example.model.ServiceAddress
import com.example.model.ServiceCategory
import com.example.model.ServiceItem
import com.example.model.UserAddress
import com.example.model.UserProfile
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

interface SneveBookingDataSource {
  suspend fun getAvailableDateSlots(): List<DateSlotOption>
  suspend fun getAvailableTimeSlots(dateId: String): List<String>
  suspend fun submitBooking(request: BookingRequest): Result<ActiveBooking>
}

object SneveRepository : SneveBookingDataSource {

  val categories: List<ServiceCategory> = listOf(
    ServiceCategory(
      id = "cat_hair",
      title = "Haircuts & Styling",
      shortName = "Haircuts",
      tagLine = "Master mobile barbers with precision scissors & clippers",
      iconName = "ContentCut",
      proCount = 38,
      startingPrice = "₹499",
      badge = "Most Popular",
      subcategories = listOf("Master Haircut & Style", "Skin Fade & Low Taper", "Classic Scissor Precision Cut", "Buzz & Razor Lineup", "Texturized Crop")
    ),
    ServiceCategory(
      id = "cat_beard",
      title = "Beard & Hot Towel Shave",
      shortName = "Beard & Shave",
      tagLine = "Straight razor sculpting, soothing steam & organic oils",
      iconName = "Face",
      proCount = 42,
      startingPrice = "₹349",
      badge = "Signature",
      subcategories = listOf("Traditional Hot Towel Shave", "Beard Sculpting & Shape-Up", "Razor Sharp Lineup", "Warm Butter Beard Conditioning", "Mustache Wax & Detail")
    ),
    ServiceCategory(
      id = "cat_packages",
      title = "Executive Packages",
      shortName = "Packages",
      tagLine = "Complete top-to-bottom grooming delivered to your door",
      iconName = "AutoAwesome",
      proCount = 29,
      startingPrice = "₹1,199",
      badge = "Best Value",
      subcategories = listOf("The SNEVE Executive Experience", "The Chairman Hair + Beard Combo", "Father & Son Grooming Duo", "Pre-Event Rapid Touchup")
    ),
    ServiceCategory(
      id = "cat_treatment",
      title = "Facials & Scalp Treatments",
      shortName = "Facials & Scalp",
      tagLine = "Rejuvenating charcoal masks, scalp detox & hot stone therapy",
      iconName = "Spa",
      proCount = 21,
      startingPrice = "₹599",
      badge = "Relaxation",
      subcategories = listOf("Black Charcoal Detox Facial", "Invigorating Tea Tree Scalp Scrub", "Under-Eye Revival Treatment", "Anti-Fatigue Cooling Mask")
    ),
    ServiceCategory(
      id = "cat_color",
      title = "Color & Gray Blending",
      shortName = "Coloring",
      tagLine = "Discrete, natural gray coverage and beard tone enhancement",
      iconName = "Palette",
      proCount = 18,
      startingPrice = "₹699",
      badge = "Natural Look",
      subcategories = listOf("Subtle Beard Gray Blending", "Natural Hair Gray Camouflage", "Matte Tone Rebalance", "Full Coverage Coloring")
    ),
    ServiceCategory(
      id = "cat_wedding",
      title = "Wedding & Groomsmen Party",
      shortName = "Wedding & Events",
      tagLine = "Full mobile barbershop squad dispatched to your venue or suite",
      iconName = "Star",
      proCount = 15,
      startingPrice = "₹3,499",
      badge = "Special Event",
      subcategories = listOf("Full Groomsmen Suite Setup", "Groom Day-Of Preparation", "Celebration Grooming Lounge", "Red Carpet Styling Prep")
    )
  )

  val services: List<ServiceItem> = listOf(
    ServiceItem(
      id = "srv_1",
      categoryId = "cat_packages",
      title = "The SNEVE Executive Experience",
      categoryName = "Executive Packages",
      duration = "75 min",
      price = "₹1,499",
      rating = 4.99,
      reviewCount = 420,
      description = "Our flagship delivered service: Precision haircut, straight razor neck clean, tailored beard sculpt or shave, eucalyptus hot towel, scalp massage, and finishing charcoal facial mask.",
      highlights = listOf("Master Barber dispatched to your door", "Eucalyptus hot towel treatment", "Organic beard butter & styling wax", "Complimentary neck & shoulder massage"),
      isPopular = true,
      isFeatured = true
    ),
    ServiceItem(
      id = "srv_2",
      categoryId = "cat_hair",
      title = "Master Haircut & Styling",
      categoryName = "Haircuts & Styling",
      duration = "45 min",
      price = "₹699",
      rating = 4.98,
      reviewCount = 680,
      description = "Full custom haircut tailored to your head shape and hair texture. Includes consultation, precision shears or clippers, straight razor neck cleanup, blow dry, and matte finish styling.",
      highlights = listOf("Personalized style consultation", "Straight razor hairline cleanup", "Premium matte paste or clay", "Sanitized mobile station"),
      isPopular = true,
      isFeatured = true
    ),
    ServiceItem(
      id = "srv_3",
      categoryId = "cat_beard",
      title = "Royal Hot Towel Straight Razor Shave",
      categoryName = "Beard & Hot Towel Shave",
      duration = "45 min",
      price = "₹499",
      rating = 4.96,
      reviewCount = 310,
      description = "Old-world barbering brought to your location. Multi-stage hot towel prep, pre-shave botanical oils, rich lather, precision single-blade shave, and soothing cold towel with aftershave balm.",
      highlights = listOf("3 hot towel applications", "Feather-blade single razor", "Soothing alum & aftershave balm", "Zero irritation guarantee"),
      isPopular = true
    ),
    ServiceItem(
      id = "srv_4",
      categoryId = "cat_beard",
      title = "Beard Sculpting & Razor Lineup",
      categoryName = "Beard & Hot Towel Shave",
      duration = "35 min",
      price = "₹399",
      rating = 4.95,
      reviewCount = 285,
      description = "Sculpting the jawline, trimming stray lengths, defining cheek and neck lines with a straight razor, and nourishing with sandalwood beard butter.",
      highlights = listOf("Symmetrical line carving", "High-frequency clipper fade", "Hydrating organic oil application", "Moustache trimming & styling"),
      isPopular = false
    ),
    ServiceItem(
      id = "srv_5",
      categoryId = "cat_treatment",
      title = "Deep Charcoal Detox & Facial",
      categoryName = "Facials & Scalp Treatments",
      duration = "40 min",
      price = "₹599",
      rating = 4.94,
      reviewCount = 145,
      description = "Designed specifically for men's skin. Deep pore cleansing, steam mist, exfoliating scrub, activated charcoal peel-off mask, and intense hydration moisturizer.",
      highlights = listOf("Cleans clogged pores", "Unclogs ingrown hairs", "Hydrating peptide serum", "Refreshing cooling mist"),
      isPopular = false
    ),
    ServiceItem(
      id = "srv_6",
      categoryId = "cat_color",
      title = "Subtle Beard & Hair Gray Camouflage",
      categoryName = "Color & Gray Blending",
      duration = "50 min",
      price = "₹799",
      rating = 4.97,
      reviewCount = 190,
      description = "Naturally blend away salt-and-pepper grays in 10 minutes without looking dyed or unnatural. Uses ammonia-free demi-permanent custom tones.",
      highlights = listOf("Natural undetectable blend", "Lasts 4-6 weeks", "Zero root demarcation", "Ammonia-free formula"),
      isPopular = true
    )
  )

  private val _currentUser = MutableStateFlow(
    UserProfile(
      name = "Arjun Kapoor",
      email = "arjun.kapoor@sneve.in",
      phone = "+91 98201 45678",
      memberSince = "November 2024",
      activeAddress = "Flat 802, Pali Hill, Bandra West, Mumbai, Maharashtra",
      completedServices = 18,
      tier = "SNEVE Black Member",
      walletCredits = "₹450",
      loyaltyPoints = 1250,
      preferredHaircutStyle = "Low Skin Taper & Scissor Cut",
      preferredBeardStyle = "Sculpted Jawline & Hot Towel Shave",
      groomingNotes = "Sensitive neckline; prefer organic eucalyptus & sandalwood balm",
      savedAddresses = listOf(
        UserAddress("addr_1", "Home", "Flat 802, Pali Hill, Bandra West, Mumbai", isDefault = true),
        UserAddress("addr_2", "Office", "Level 14, One BKC, Bandra Kurla Complex, Mumbai", isDefault = false),
        UserAddress("addr_3", "Club", "The Willingdon Sports Club, Tardeo, Mumbai", isDefault = false)
      ),
      pushNotifications = true,
      smsBookingUpdates = true
    )
  )
  val currentUser: StateFlow<UserProfile> = _currentUser.asStateFlow()

  private val _bookings = MutableStateFlow<List<ActiveBooking>>(
    listOf(
      ActiveBooking(
        id = "bk_101",
        bookingCode = "SNV-9241-IND",
        serviceTitle = "The SNEVE Executive Experience",
        categoryTitle = "Executive Packages",
        providerName = "Marcus Thorne",
        providerRating = 4.99,
        providerTier = "Master Barber & Stylist",
        status = BookingStatus.EN_ROUTE,
        scheduledTime = "Today, 3:30 PM",
        address = "Flat 802, Pali Hill, Bandra West, Mumbai",
        totalPrice = "₹1,499",
        etaMinutes = 12,
        customerName = "Arjun Kapoor",
        customerPhone = "+91 98201 45678",
        specialNotes = "Ring bell twice, elevator code 4092",
        providerPhone = "+91 98200 45678",
        duration = "75 min",
        paymentMethod = "UPI / Google Pay • Paid",
        bookingDate = "22 Sep 2026"
      ),
      ActiveBooking(
        id = "bk_102",
        bookingCode = "SNV-7319-IND",
        serviceTitle = "Royal Hot Towel Straight Razor Shave",
        categoryTitle = "Beard & Hot Towel Shave",
        providerName = "Vikram Malhotra",
        providerRating = 4.98,
        providerTier = "Senior Master Barber",
        status = BookingStatus.CONFIRMED,
        scheduledTime = "Tomorrow, 10:30 AM",
        address = "Level 14, One BKC, Bandra Kurla Complex, Mumbai",
        totalPrice = "₹499",
        etaMinutes = 120,
        customerName = "Arjun Kapoor",
        customerPhone = "+91 98201 45678",
        specialNotes = "Guest lobby check-in for SNEVE specialist",
        providerPhone = "+91 98112 33445",
        duration = "45 min",
        paymentMethod = "Credit Card • Paid",
        bookingDate = "22 Sep 2026"
      ),
      ActiveBooking(
        id = "bk_100",
        bookingCode = "SNV-8102-IND",
        serviceTitle = "Master Haircut & Styling",
        categoryTitle = "Haircuts & Styling",
        providerName = "David Sterling",
        providerRating = 4.98,
        providerTier = "SNEVE Master Barber",
        status = BookingStatus.COMPLETED,
        scheduledTime = "15 Sep 2026, 11:00 AM",
        address = "Flat 802, Pali Hill, Bandra West, Mumbai",
        totalPrice = "₹699",
        etaMinutes = 0,
        customerName = "Arjun Kapoor",
        customerPhone = "+91 98201 45678",
        providerPhone = "+91 98901 99887",
        duration = "45 min",
        paymentMethod = "UPI • Paid",
        bookingDate = "15 Sep 2026",
        ratingGiven = 5,
        userReview = "Impeccable scissor work and high-level professionalism. David arrived on time with sterile tools."
      ),
      ActiveBooking(
        id = "bk_099",
        bookingCode = "SNV-6420-IND",
        serviceTitle = "Deep Charcoal Detox & Facial",
        categoryTitle = "Facials & Scalp Treatments",
        providerName = "Rohan Sengupta",
        providerRating = 4.96,
        providerTier = "Artisan Specialist",
        status = BookingStatus.COMPLETED,
        scheduledTime = "02 Sep 2026, 4:00 PM",
        address = "Flat 802, Pali Hill, Bandra West, Mumbai",
        totalPrice = "₹599",
        etaMinutes = 0,
        customerName = "Arjun Kapoor",
        customerPhone = "+91 98201 45678",
        providerPhone = "+91 98765 11223",
        duration = "40 min",
        paymentMethod = "SNEVE Wallet • Paid",
        bookingDate = "02 Sep 2026"
      )
    )
  )
  val bookings: StateFlow<List<ActiveBooking>> = _bookings.asStateFlow()

  override suspend fun getAvailableDateSlots(): List<DateSlotOption> {
    // Simulates fast backend query
    delay(100)
    return listOf(
      DateSlotOption("d_today", "Today", "21", "Sep", "Today (Mon, 21 Sep)"),
      DateSlotOption("d_tomorrow", "Tomorrow", "22", "Sep", "Tomorrow (Tue, 22 Sep)"),
      DateSlotOption("d_wed", "Wednesday", "23", "Sep", "Wednesday, 23 Sep"),
      DateSlotOption("d_thu", "Thursday", "24", "Sep", "Thursday, 24 Sep"),
      DateSlotOption("d_fri", "Friday", "25", "Sep", "Friday, 25 Sep"),
      DateSlotOption("d_sat", "Saturday", "26", "Sep", "Saturday, 26 Sep"),
      DateSlotOption("d_sun", "Sunday", "27", "Sep", "Sunday, 27 Sep")
    )
  }

  override suspend fun getAvailableTimeSlots(dateId: String): List<String> {
    delay(80)
    return listOf(
      "09:00 AM - 10:00 AM",
      "10:30 AM - 11:30 AM",
      "01:00 PM - 02:00 PM",
      "02:30 PM - 03:30 PM",
      "04:00 PM - 05:00 PM",
      "05:30 PM - 06:30 PM",
      "07:00 PM - 08:00 PM",
      "08:30 PM - 09:30 PM"
    )
  }

  fun calculatePriceSummary(servicePriceStr: String): BookingPriceSummary {
    val digits = servicePriceStr.filter { it.isDigit() }
    val base = digits.toIntOrNull() ?: 699
    // GST standard: 18% included or added. We show a clear transparent breakdown
    val gst = (base * 0.18).toInt()
    return BookingPriceSummary(
      basePrice = base,
      kitSanitizationFee = 0,
      gstAmount = gst,
      totalAmount = base
    )
  }

  override suspend fun submitBooking(request: BookingRequest): Result<ActiveBooking> {
    // Simulated network latency for realistic UX and prepared for Retrofit/Ktor call
    delay(400)

    val randomCode = "SNV-" + (1000..9999).random() + "-IND"
    val assignedBarbers = listOf(
      Triple("Vikram Malhotra", "Senior Master Barber", 4.98),
      Triple("David Sterling", "Executive Grooming Specialist", 4.99),
      Triple("Marcus Thorne", "Master Barber & Stylist", 4.97),
      Triple("Rohan Sengupta", "Artisan Straight Razor Specialist", 4.98)
    )
    val chosenBarber = assignedBarbers.random()

    val formattedAddress = request.address.toFormattedString()
    val scheduledTimeFormatted = "${request.dateTime.dateLabel} at ${request.dateTime.timeSlot}"

    val newBooking = ActiveBooking(
      id = "bk_" + UUID.randomUUID().toString().take(8),
      bookingCode = randomCode,
      serviceTitle = request.serviceTitle,
      categoryTitle = request.categoryName,
      providerName = chosenBarber.first,
      providerRating = chosenBarber.third,
      providerTier = chosenBarber.second,
      status = BookingStatus.CONFIRMED,
      scheduledTime = scheduledTimeFormatted,
      address = formattedAddress,
      totalPrice = request.priceSummary.totalFormatted,
      etaMinutes = 30,
      customerName = request.customerDetails.name,
      customerPhone = request.customerDetails.phone,
      specialNotes = request.customerDetails.specialInstructions
    )

    // Prepend new booking to active state
    _bookings.value = listOf(newBooking) + _bookings.value

    // Sync profile address & contact info seamlessly
    _currentUser.value = _currentUser.value.copy(
      name = request.customerDetails.name.ifBlank { _currentUser.value.name },
      phone = request.customerDetails.phone.ifBlank { _currentUser.value.phone },
      activeAddress = formattedAddress
    )

    return Result.success(newBooking)
  }

  fun bookNewService(service: ServiceItem, customNotes: String = ""): ActiveBooking {
    val newBooking = ActiveBooking(
      id = "bk_" + UUID.randomUUID().toString().take(6),
      bookingCode = "SNV-" + (1000..9999).random() + "-IND",
      serviceTitle = service.title,
      categoryTitle = service.categoryName,
      providerName = "SNEVE Master Barber Assigned",
      providerRating = 4.98,
      providerTier = "SNEVE Certified Partner",
      status = BookingStatus.CONFIRMED,
      scheduledTime = "Today in 60 min",
      address = _currentUser.value.activeAddress,
      totalPrice = service.price,
      etaMinutes = 45
    )
    _bookings.value = listOf(newBooking) + _bookings.value
    return newBooking
  }

  fun updateAddress(newAddress: String) {
    _currentUser.value = _currentUser.value.copy(activeAddress = newAddress)
  }

  fun updateUserName(name: String, email: String) {
    _currentUser.value = _currentUser.value.copy(name = name, email = email)
  }

  fun updateUserProfile(
    name: String,
    email: String,
    phone: String,
    haircutStyle: String,
    beardStyle: String,
    groomingNotes: String
  ) {
    _currentUser.value = _currentUser.value.copy(
      name = name.ifBlank { _currentUser.value.name },
      email = email.ifBlank { _currentUser.value.email },
      phone = phone.ifBlank { _currentUser.value.phone },
      preferredHaircutStyle = haircutStyle.ifBlank { _currentUser.value.preferredHaircutStyle },
      preferredBeardStyle = beardStyle.ifBlank { _currentUser.value.preferredBeardStyle },
      groomingNotes = groomingNotes.ifBlank { _currentUser.value.groomingNotes }
    )
  }

  fun addSavedAddress(label: String, addressText: String) {
    val newAddress = com.example.model.UserAddress(
      id = "addr_" + UUID.randomUUID().toString().take(6),
      label = label.ifBlank { "Location" },
      addressText = addressText,
      isDefault = false
    )
    val currentAddresses = _currentUser.value.savedAddresses
    _currentUser.value = _currentUser.value.copy(
      savedAddresses = currentAddresses + newAddress
    )
  }

  fun removeSavedAddress(addressId: String) {
    val updated = _currentUser.value.savedAddresses.filterNot { it.id == addressId }
    _currentUser.value = _currentUser.value.copy(savedAddresses = updated)
  }

  fun setDefaultAddress(addressId: String) {
    val updated = _currentUser.value.savedAddresses.map {
      it.copy(isDefault = it.id == addressId)
    }
    val defaultAddr = updated.firstOrNull { it.id == addressId }
    _currentUser.value = _currentUser.value.copy(
      savedAddresses = updated,
      activeAddress = defaultAddr?.addressText ?: _currentUser.value.activeAddress
    )
  }

  fun toggleNotifications(push: Boolean, sms: Boolean) {
    _currentUser.value = _currentUser.value.copy(
      pushNotifications = push,
      smsBookingUpdates = sms
    )
  }

  fun cancelBooking(bookingId: String, reason: String) {
    _bookings.value = _bookings.value.map { b ->
      if (b.id == bookingId) {
        b.copy(
          status = BookingStatus.CANCELLED,
          cancellationReason = reason.ifBlank { "Cancelled by client" }
        )
      } else {
        b
      }
    }
  }

  fun rescheduleBooking(bookingId: String, newDateTime: String) {
    _bookings.value = _bookings.value.map { b ->
      if (b.id == bookingId) {
        b.copy(
          scheduledTime = newDateTime,
          status = BookingStatus.CONFIRMED
        )
      } else {
        b
      }
    }
  }

  fun rateBooking(bookingId: String, rating: Int, review: String) {
    _bookings.value = _bookings.value.map { b ->
      if (b.id == bookingId) {
        b.copy(
          ratingGiven = rating,
          userReview = review
        )
      } else {
        b
      }
    }
  }

  /**
   * Advances booking status through the lifecycle so users can test & demo
   * real-time progress: REQUESTED -> CONFIRMED -> EN_ROUTE -> IN_PROGRESS -> COMPLETED
   */
  fun advanceBookingStatus(bookingId: String) {
    _bookings.value = _bookings.value.map { b ->
      if (b.id == bookingId) {
        val nextStatus = when (b.status) {
          BookingStatus.REQUESTED -> BookingStatus.CONFIRMED
          BookingStatus.CONFIRMED -> BookingStatus.EN_ROUTE
          BookingStatus.EN_ROUTE -> BookingStatus.IN_PROGRESS
          BookingStatus.IN_PROGRESS -> BookingStatus.COMPLETED
          BookingStatus.COMPLETED -> BookingStatus.CONFIRMED
          BookingStatus.CANCELLED -> BookingStatus.CONFIRMED
        }
        val updatedEta = when (nextStatus) {
          BookingStatus.CONFIRMED -> 45
          BookingStatus.EN_ROUTE -> 12
          BookingStatus.IN_PROGRESS -> 0
          BookingStatus.COMPLETED -> 0
          else -> 30
        }
        b.copy(status = nextStatus, etaMinutes = updatedEta)
      } else {
        b
      }
    }
  }

  fun rebookService(booking: ActiveBooking): ActiveBooking {
    val randomCode = "SNV-" + (1000..9999).random() + "-IND"
    val newBooking = ActiveBooking(
      id = "bk_" + UUID.randomUUID().toString().take(8),
      bookingCode = randomCode,
      serviceTitle = booking.serviceTitle,
      categoryTitle = booking.categoryTitle,
      providerName = booking.providerName,
      providerRating = booking.providerRating,
      providerTier = booking.providerTier,
      status = BookingStatus.CONFIRMED,
      scheduledTime = "Tomorrow, 2:00 PM",
      address = booking.address,
      totalPrice = booking.totalPrice,
      etaMinutes = 60,
      customerName = _currentUser.value.name,
      customerPhone = _currentUser.value.phone,
      providerPhone = booking.providerPhone,
      duration = booking.duration,
      paymentMethod = "UPI • Paid",
      bookingDate = "22 Sep 2026"
    )
    _bookings.value = listOf(newBooking) + _bookings.value
    return newBooking
  }
}
