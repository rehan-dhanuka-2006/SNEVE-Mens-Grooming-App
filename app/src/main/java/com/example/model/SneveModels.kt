package com.example.model

data class ServiceCategory(
  val id: String,
  val title: String,
  val shortName: String,
  val tagLine: String,
  val iconName: String,
  val proCount: Int,
  val startingPrice: String,
  val badge: String? = null,
  val subcategories: List<String>
)

data class ServiceItem(
  val id: String,
  val categoryId: String,
  val title: String,
  val categoryName: String,
  val duration: String,
  val price: String,
  val rating: Double,
  val reviewCount: Int,
  val description: String,
  val highlights: List<String>,
  val isPopular: Boolean = false,
  val isFeatured: Boolean = false
)

enum class BookingStatus(val label: String, val stepIndex: Int) {
  REQUESTED("Order Placed", 0),
  CONFIRMED("Pro Confirmed", 1),
  EN_ROUTE("Pro En Route", 2),
  IN_PROGRESS("Service In Progress", 3),
  COMPLETED("Completed", 4),
  CANCELLED("Cancelled", -1)
}

data class CustomerDetails(
  val name: String = "",
  val phone: String = "",
  val email: String = "",
  val specialInstructions: String = ""
)

data class ServiceAddress(
  val flatPlotBuilding: String = "",
  val streetArea: String = "",
  val landmark: String = "",
  val city: String = "Mumbai",
  val pinCode: String = "",
  val addressType: String = "Home"
) {
  fun toFormattedString(): String {
    val parts = listOfNotNull(
      flatPlotBuilding.trim().takeIf { it.isNotBlank() },
      streetArea.trim().takeIf { it.isNotBlank() },
      landmark.trim().takeIf { it.isNotBlank() }?.let { "Near $it" },
      city.trim().takeIf { it.isNotBlank() },
      pinCode.trim().takeIf { it.isNotBlank() }
    )
    return if (parts.isNotEmpty()) parts.joinToString(", ") else "Address not specified"
  }
}

data class BookingDateTime(
  val dateLabel: String = "",
  val timeSlot: String = ""
) {
  fun toFormattedString(): String = if (dateLabel.isNotBlank() && timeSlot.isNotBlank()) "$dateLabel • $timeSlot" else ""
}

data class BookingPriceSummary(
  val basePrice: Int = 0,
  val kitSanitizationFee: Int = 0,
  val gstAmount: Int = 0,
  val totalAmount: Int = 0
) {
  val basePriceFormatted: String get() = "₹$basePrice"
  val sanitizationFeeFormatted: String get() = if (kitSanitizationFee == 0) "FREE (SNEVE Assurance)" else "₹$kitSanitizationFee"
  val gstFormatted: String get() = "₹$gstAmount"
  val totalFormatted: String get() = "₹$totalAmount"
}

data class BookingRequest(
  val serviceId: String,
  val serviceTitle: String,
  val categoryName: String,
  val customerDetails: CustomerDetails,
  val address: ServiceAddress,
  val dateTime: BookingDateTime,
  val priceSummary: BookingPriceSummary
)

data class DateSlotOption(
  val id: String,
  val dayName: String,
  val dayNumber: String,
  val monthName: String,
  val fullDate: String,
  val badge: String? = null
)

data class ActiveBooking(
  val id: String,
  val bookingCode: String,
  val serviceTitle: String,
  val categoryTitle: String,
  val providerName: String,
  val providerRating: Double,
  val providerTier: String,
  val status: BookingStatus,
  val scheduledTime: String,
  val address: String,
  val totalPrice: String,
  val etaMinutes: Int,
  val customerName: String = "",
  val customerPhone: String = "",
  val specialNotes: String = "",
  val providerPhone: String = "+91 98200 45678",
  val duration: String = "45-60 min",
  val paymentMethod: String = "UPI / Card • Paid",
  val bookingDate: String = "Sep 2026",
  val ratingGiven: Int? = null,
  val userReview: String? = null,
  val cancellationReason: String? = null
) {
  val isUpcoming: Boolean
    get() = status != BookingStatus.COMPLETED && status != BookingStatus.CANCELLED

  val isFinished: Boolean
    get() = status == BookingStatus.COMPLETED || status == BookingStatus.CANCELLED
}

data class UserAddress(
  val id: String,
  val label: String,
  val addressText: String,
  val isDefault: Boolean = false
)

data class UserProfile(
  val name: String,
  val email: String,
  val phone: String,
  val memberSince: String,
  val activeAddress: String,
  val completedServices: Int,
  val tier: String = "SNEVE Black Member",
  val walletCredits: String = "₹450",
  val loyaltyPoints: Int = 1250,
  val preferredHaircutStyle: String = "Low Skin Taper & Scissor Cut",
  val preferredBeardStyle: String = "Sculpted Jawline & Hot Towel Shave",
  val groomingNotes: String = "Sensitive neckline; prefer organic sandalwood balm",
  val savedAddresses: List<UserAddress> = listOf(
    UserAddress("addr_1", "Home", "Flat 802, Pali Hill, Bandra West, Mumbai", isDefault = true),
    UserAddress("addr_2", "Office", "Level 14, One BKC, Bandra Kurla Complex, Mumbai", isDefault = false),
    UserAddress("addr_3", "Club", "The Willingdon Sports Club, Tardeo, Mumbai", isDefault = false)
  ),
  val pushNotifications: Boolean = true,
  val smsBookingUpdates: Boolean = true
)

enum class AppDestination(val route: String, val label: String) {
  HOME("home", "Home"),
  CATEGORIES("categories", "Services"),
  BOOKINGS("bookings", "Bookings"),
  PROFILE("profile", "Profile")
}
