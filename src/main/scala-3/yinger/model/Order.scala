package yinger.model

import java.time.Instant

// order summary for confirmation page
final case class OrderSummary(
                               id: Long,
                               customerUsername: String,
                               total: Double,
                               itemCount: Int,
                               paymentMethod: Option[String],
                               shippingMethod: Option[String],
                               createdAt: Instant
                             )
