package yinger.model

import java.time.Instant

/** Minimal summary used by the confirmation screen. */
final case class OrderSummary(
                               id: Long,
                               customerUsername: String,
                               total: Double,
                               itemCount: Int,
                               paymentMethod: Option[String],
                               shippingMethod: Option[String],
                               createdAt: Instant
                             )
