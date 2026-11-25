-- Lab 8: deliveries and customers now belong to two different modules.
--
-- A database foreign key between two modules' tables couples them as much as a Java
-- reference does: the delivery module could not be moved to its own database/service,
-- and ON DELETE CASCADE silently deleted delivery data behind the delivery module's back.
--
-- Consistency is now kept by the modules themselves:
--   * creating a delivery: DeliveryServiceImpl asks CustomerService.exists(customerId)
--   * deleting a customer: the customer module publishes CustomerDeletedEvent and the
--     delivery module's CustomerDeletedListener removes that customer's deliveries.

ALTER TABLE deliveries DROP CONSTRAINT IF EXISTS fk_delivery_customer;

-- The FK no longer gives us an index for "deliveries of customer X" queries; add one.
CREATE INDEX IF NOT EXISTS idx_deliveries_customer_id ON deliveries (customer_id);
