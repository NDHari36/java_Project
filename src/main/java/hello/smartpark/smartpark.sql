-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Máy chủ: 127.0.0.1
-- Thời gian đã tạo: Th10 21, 2026 lúc 05:23 AM
-- Phiên bản máy phục vụ: 10.4.32-MariaDB
-- Phiên bản PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Cơ sở dữ liệu: `smartpark`
--

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `activity_logs`
--

CREATE TABLE `activity_logs` (
  `log_id` bigint(20) UNSIGNED NOT NULL,
  `actor_id` int(10) UNSIGNED DEFAULT NULL,
  `actor_name` varchar(100) NOT NULL,
  `actor_role` varchar(30) DEFAULT NULL,
  `action_type` varchar(50) NOT NULL,
  `entity_type` varchar(50) DEFAULT NULL,
  `entity_id` varchar(64) DEFAULT NULL,
  `description` text DEFAULT NULL,
  `old_data` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`old_data`)),
  `new_data` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`new_data`)),
  `created_at` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `lost_ticket_cases`
--

CREATE TABLE `lost_ticket_cases` (
  `case_id` bigint(20) UNSIGNED NOT NULL,
  `ticket_id` bigint(20) UNSIGNED NOT NULL,
  `reported_at` datetime NOT NULL DEFAULT current_timestamp(),
  `reported_by` int(10) UNSIGNED NOT NULL,
  `verification_method` varchar(50) DEFAULT NULL,
  `verified_by` int(10) UNSIGNED DEFAULT NULL,
  `verified_at` datetime DEFAULT NULL,
  `surcharge_amount` decimal(12,2) NOT NULL DEFAULT 0.00,
  `case_status` enum('PENDING','VERIFIED','REJECTED','RESOLVED') NOT NULL DEFAULT 'PENDING',
  `note` text DEFAULT NULL,
  `resolved_at` datetime DEFAULT NULL
) ;

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `parking_lots`
--

CREATE TABLE `parking_lots` (
  `parking_lot_id` int(10) UNSIGNED NOT NULL,
  `lot_name` varchar(100) NOT NULL,
  `address` varchar(255) DEFAULT NULL,
  `capacity` int(10) UNSIGNED NOT NULL,
  `opening_time` time NOT NULL,
  `closing_time` time NOT NULL,
  `status` enum('OPEN','CLOSED') NOT NULL DEFAULT 'OPEN',
  `created_at` datetime NOT NULL DEFAULT current_timestamp()
) ;

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `parking_rates`
--

CREATE TABLE `parking_rates` (
  `rate_id` int(10) UNSIGNED NOT NULL,
  `vehicle_type_id` int(10) UNSIGNED NOT NULL,
  `hourly_rate` decimal(12,2) NOT NULL,
  `lost_ticket_fee` decimal(12,2) NOT NULL DEFAULT 0.00,
  `rounding_method` enum('ROUND_UP','PROPORTIONAL') NOT NULL DEFAULT 'ROUND_UP',
  `min_billable_hours` tinyint(3) UNSIGNED NOT NULL DEFAULT 1,
  `is_active` tinyint(1) NOT NULL DEFAULT 1,
  `updated_at` datetime NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ;

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `parking_slots`
--

CREATE TABLE `parking_slots` (
  `slot_id` bigint(20) UNSIGNED NOT NULL,
  `parking_lot_id` int(10) UNSIGNED NOT NULL,
  `slot_code` varchar(20) NOT NULL,
  `area_name` varchar(50) DEFAULT NULL,
  `allowed_vehicle_type_id` int(10) UNSIGNED DEFAULT NULL,
  `slot_status` enum('ACTIVE','MAINTENANCE','DISABLED') NOT NULL DEFAULT 'ACTIVE',
  `description` varchar(255) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `parking_tickets`
--

CREATE TABLE `parking_tickets` (
  `ticket_id` bigint(20) UNSIGNED NOT NULL,
  `ticket_code` varchar(30) NOT NULL,
  `vehicle_id` bigint(20) UNSIGNED NOT NULL,
  `vehicle_type_id` int(10) UNSIGNED NOT NULL,
  `parking_lot_id` int(10) UNSIGNED NOT NULL,
  `slot_id` bigint(20) UNSIGNED NOT NULL,
  `entry_time` datetime NOT NULL DEFAULT current_timestamp(),
  `exit_time` datetime DEFAULT NULL,
  `hourly_rate_snapshot` decimal(12,2) NOT NULL,
  `rounding_method_snapshot` enum('ROUND_UP','PROPORTIONAL') NOT NULL,
  `min_billable_hours_snapshot` tinyint(3) UNSIGNED NOT NULL,
  `status` enum('PARKING','PAID','CANCELLED') NOT NULL DEFAULT 'PARKING',
  `entry_shift_id` bigint(20) UNSIGNED NOT NULL,
  `exit_shift_id` bigint(20) UNSIGNED DEFAULT NULL,
  `created_by` int(10) UNSIGNED NOT NULL,
  `exit_by` int(10) UNSIGNED DEFAULT NULL,
  `active_vehicle_id` bigint(20) UNSIGNED GENERATED ALWAYS AS (case when `status` = 'PARKING' then `vehicle_id` else NULL end) STORED,
  `active_slot_id` bigint(20) UNSIGNED GENERATED ALWAYS AS (case when `status` = 'PARKING' then `slot_id` else NULL end) STORED
) ;

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `payments`
--

CREATE TABLE `payments` (
  `payment_id` bigint(20) UNSIGNED NOT NULL,
  `ticket_id` bigint(20) UNSIGNED NOT NULL,
  `shift_id` bigint(20) UNSIGNED NOT NULL,
  `parking_fee` decimal(12,2) NOT NULL,
  `lost_ticket_fee` decimal(12,2) NOT NULL DEFAULT 0.00,
  `amount` decimal(12,2) NOT NULL,
  `payment_method` enum('CASH','TRANSFER','CARD') NOT NULL,
  `paid_at` datetime NOT NULL DEFAULT current_timestamp(),
  `received_by` int(10) UNSIGNED NOT NULL,
  `reference_code` varchar(100) DEFAULT NULL,
  `note` varchar(255) DEFAULT NULL
) ;

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `roles`
--

CREATE TABLE `roles` (
  `role_id` int(10) UNSIGNED NOT NULL,
  `role_name` varchar(30) NOT NULL,
  `description` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Đang đổ dữ liệu cho bảng `roles`
--

INSERT INTO `roles` (`role_id`, `role_name`, `description`) VALUES
(1, 'ADMIN', 'Quản trị viên'),
(2, 'EMPLOYEE', 'Nhân viên bãi xe');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `shift_assignments`
--

CREATE TABLE `shift_assignments` (
  `assignment_id` bigint(20) UNSIGNED NOT NULL,
  `shift_id` bigint(20) UNSIGNED NOT NULL,
  `user_id` int(10) UNSIGNED NOT NULL,
  `duty` varchar(50) DEFAULT NULL,
  `assigned_at` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `users`
--

CREATE TABLE `users` (
  `user_id` int(10) UNSIGNED NOT NULL,
  `username` varchar(50) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `role_id` int(10) UNSIGNED NOT NULL,
  `status` enum('ACTIVE','LOCKED') NOT NULL DEFAULT 'ACTIVE',
  `created_at` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Đang đổ dữ liệu cho bảng `users`
--

INSERT INTO `users` (`user_id`, `username`, `password_hash`, `full_name`, `phone`, `role_id`, `status`, `created_at`) VALUES
(1, 'admin', '$2a$12$g0UBBY3fNOZny93y5kGlDuYPtdSakFnbll8CwLN7amX/eg2aX9.eq', 'Quản trị viên', '0900000000', 1, 'ACTIVE', '2026-11-20 21:15:06');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `vehicles`
--

CREATE TABLE `vehicles` (
  `vehicle_id` bigint(20) UNSIGNED NOT NULL,
  `license_plate` varchar(20) NOT NULL,
  `vehicle_type_id` int(10) UNSIGNED NOT NULL,
  `created_at` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `vehicle_types`
--

CREATE TABLE `vehicle_types` (
  `vehicle_type_id` int(10) UNSIGNED NOT NULL,
  `type_name` varchar(50) NOT NULL,
  `description` varchar(255) DEFAULT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `work_shifts`
--

CREATE TABLE `work_shifts` (
  `shift_id` bigint(20) UNSIGNED NOT NULL,
  `shift_name` varchar(50) NOT NULL,
  `start_at` datetime NOT NULL,
  `end_at` datetime NOT NULL,
  `opened_at` datetime DEFAULT NULL,
  `closed_at` datetime DEFAULT NULL,
  `opening_cash` decimal(12,2) NOT NULL DEFAULT 0.00,
  `closing_cash` decimal(12,2) DEFAULT NULL,
  `status` enum('PLANNED','OPEN','CLOSED','CANCELLED') NOT NULL DEFAULT 'PLANNED',
  `opened_by` int(10) UNSIGNED DEFAULT NULL,
  `closed_by` int(10) UNSIGNED DEFAULT NULL,
  `note` varchar(255) DEFAULT NULL
) ;

--
-- Chỉ mục cho các bảng đã đổ
--

--
-- Chỉ mục cho bảng `activity_logs`
--
ALTER TABLE `activity_logs`
  ADD PRIMARY KEY (`log_id`),
  ADD KEY `idx_logs_actor` (`actor_id`),
  ADD KEY `idx_logs_action` (`action_type`),
  ADD KEY `idx_logs_entity` (`entity_type`,`entity_id`),
  ADD KEY `idx_logs_created` (`created_at`);

--
-- Chỉ mục cho bảng `lost_ticket_cases`
--
ALTER TABLE `lost_ticket_cases`
  ADD PRIMARY KEY (`case_id`),
  ADD UNIQUE KEY `ticket_id` (`ticket_id`),
  ADD KEY `fk_lost_reported_by` (`reported_by`),
  ADD KEY `fk_lost_verified_by` (`verified_by`),
  ADD KEY `idx_lost_status` (`case_status`),
  ADD KEY `idx_lost_reported_at` (`reported_at`);

--
-- Chỉ mục cho bảng `parking_lots`
--
ALTER TABLE `parking_lots`
  ADD PRIMARY KEY (`parking_lot_id`);

--
-- Chỉ mục cho bảng `parking_rates`
--
ALTER TABLE `parking_rates`
  ADD PRIMARY KEY (`rate_id`),
  ADD UNIQUE KEY `vehicle_type_id` (`vehicle_type_id`);

--
-- Chỉ mục cho bảng `parking_slots`
--
ALTER TABLE `parking_slots`
  ADD PRIMARY KEY (`slot_id`),
  ADD UNIQUE KEY `uq_parking_slot_code` (`parking_lot_id`,`slot_code`),
  ADD UNIQUE KEY `uq_slot_lot_id` (`slot_id`,`parking_lot_id`),
  ADD KEY `fk_slots_vehicle_types` (`allowed_vehicle_type_id`),
  ADD KEY `idx_slots_status` (`parking_lot_id`,`slot_status`);

--
-- Chỉ mục cho bảng `parking_tickets`
--
ALTER TABLE `parking_tickets`
  ADD PRIMARY KEY (`ticket_id`),
  ADD UNIQUE KEY `ticket_code` (`ticket_code`),
  ADD UNIQUE KEY `uq_active_vehicle` (`active_vehicle_id`),
  ADD UNIQUE KEY `uq_active_slot` (`active_slot_id`),
  ADD KEY `fk_tickets_types` (`vehicle_type_id`),
  ADD KEY `fk_tickets_lots` (`parking_lot_id`),
  ADD KEY `fk_tickets_slots_lot` (`slot_id`,`parking_lot_id`),
  ADD KEY `fk_tickets_entry_shift` (`entry_shift_id`),
  ADD KEY `fk_tickets_exit_shift` (`exit_shift_id`),
  ADD KEY `fk_tickets_created_by` (`created_by`),
  ADD KEY `fk_tickets_exit_by` (`exit_by`),
  ADD KEY `idx_tickets_entry_time` (`entry_time`),
  ADD KEY `idx_tickets_exit_time` (`exit_time`),
  ADD KEY `idx_tickets_status` (`status`),
  ADD KEY `idx_tickets_vehicle` (`vehicle_id`),
  ADD KEY `idx_tickets_slot_status` (`slot_id`,`status`);

--
-- Chỉ mục cho bảng `payments`
--
ALTER TABLE `payments`
  ADD PRIMARY KEY (`payment_id`),
  ADD UNIQUE KEY `ticket_id` (`ticket_id`),
  ADD KEY `fk_payments_users` (`received_by`),
  ADD KEY `idx_payments_paid_at` (`paid_at`),
  ADD KEY `idx_payments_shift` (`shift_id`);

--
-- Chỉ mục cho bảng `roles`
--
ALTER TABLE `roles`
  ADD PRIMARY KEY (`role_id`),
  ADD UNIQUE KEY `role_name` (`role_name`);

--
-- Chỉ mục cho bảng `shift_assignments`
--
ALTER TABLE `shift_assignments`
  ADD PRIMARY KEY (`assignment_id`),
  ADD UNIQUE KEY `uq_shift_user` (`shift_id`,`user_id`),
  ADD KEY `idx_assignments_user` (`user_id`);

--
-- Chỉ mục cho bảng `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`user_id`),
  ADD UNIQUE KEY `username` (`username`),
  ADD KEY `fk_users_roles` (`role_id`);

--
-- Chỉ mục cho bảng `vehicles`
--
ALTER TABLE `vehicles`
  ADD PRIMARY KEY (`vehicle_id`),
  ADD UNIQUE KEY `license_plate` (`license_plate`),
  ADD KEY `idx_vehicles_type` (`vehicle_type_id`);

--
-- Chỉ mục cho bảng `vehicle_types`
--
ALTER TABLE `vehicle_types`
  ADD PRIMARY KEY (`vehicle_type_id`),
  ADD UNIQUE KEY `type_name` (`type_name`);

--
-- Chỉ mục cho bảng `work_shifts`
--
ALTER TABLE `work_shifts`
  ADD PRIMARY KEY (`shift_id`),
  ADD KEY `fk_shifts_opened_by` (`opened_by`),
  ADD KEY `fk_shifts_closed_by` (`closed_by`),
  ADD KEY `idx_shifts_start` (`start_at`),
  ADD KEY `idx_shifts_status` (`status`);

--
-- AUTO_INCREMENT cho các bảng đã đổ
--

--
-- AUTO_INCREMENT cho bảng `activity_logs`
--
ALTER TABLE `activity_logs`
  MODIFY `log_id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT cho bảng `lost_ticket_cases`
--
ALTER TABLE `lost_ticket_cases`
  MODIFY `case_id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT cho bảng `parking_lots`
--
ALTER TABLE `parking_lots`
  MODIFY `parking_lot_id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT cho bảng `parking_rates`
--
ALTER TABLE `parking_rates`
  MODIFY `rate_id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT cho bảng `parking_slots`
--
ALTER TABLE `parking_slots`
  MODIFY `slot_id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT cho bảng `parking_tickets`
--
ALTER TABLE `parking_tickets`
  MODIFY `ticket_id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT cho bảng `payments`
--
ALTER TABLE `payments`
  MODIFY `payment_id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT cho bảng `roles`
--
ALTER TABLE `roles`
  MODIFY `role_id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT cho bảng `shift_assignments`
--
ALTER TABLE `shift_assignments`
  MODIFY `assignment_id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT cho bảng `users`
--
ALTER TABLE `users`
  MODIFY `user_id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT cho bảng `vehicles`
--
ALTER TABLE `vehicles`
  MODIFY `vehicle_id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT cho bảng `vehicle_types`
--
ALTER TABLE `vehicle_types`
  MODIFY `vehicle_type_id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT cho bảng `work_shifts`
--
ALTER TABLE `work_shifts`
  MODIFY `shift_id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- Các ràng buộc cho các bảng đã đổ
--

--
-- Các ràng buộc cho bảng `activity_logs`
--
ALTER TABLE `activity_logs`
  ADD CONSTRAINT `fk_logs_users` FOREIGN KEY (`actor_id`) REFERENCES `users` (`user_id`) ON DELETE SET NULL ON UPDATE CASCADE;

--
-- Các ràng buộc cho bảng `lost_ticket_cases`
--
ALTER TABLE `lost_ticket_cases`
  ADD CONSTRAINT `fk_lost_reported_by` FOREIGN KEY (`reported_by`) REFERENCES `users` (`user_id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_lost_tickets` FOREIGN KEY (`ticket_id`) REFERENCES `parking_tickets` (`ticket_id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_lost_verified_by` FOREIGN KEY (`verified_by`) REFERENCES `users` (`user_id`) ON UPDATE CASCADE;

--
-- Các ràng buộc cho bảng `parking_rates`
--
ALTER TABLE `parking_rates`
  ADD CONSTRAINT `fk_rates_types` FOREIGN KEY (`vehicle_type_id`) REFERENCES `vehicle_types` (`vehicle_type_id`) ON UPDATE CASCADE;

--
-- Các ràng buộc cho bảng `parking_slots`
--
ALTER TABLE `parking_slots`
  ADD CONSTRAINT `fk_slots_lots` FOREIGN KEY (`parking_lot_id`) REFERENCES `parking_lots` (`parking_lot_id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_slots_vehicle_types` FOREIGN KEY (`allowed_vehicle_type_id`) REFERENCES `vehicle_types` (`vehicle_type_id`) ON UPDATE CASCADE;

--
-- Các ràng buộc cho bảng `parking_tickets`
--
ALTER TABLE `parking_tickets`
  ADD CONSTRAINT `fk_tickets_created_by` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_tickets_entry_shift` FOREIGN KEY (`entry_shift_id`) REFERENCES `work_shifts` (`shift_id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_tickets_exit_by` FOREIGN KEY (`exit_by`) REFERENCES `users` (`user_id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_tickets_exit_shift` FOREIGN KEY (`exit_shift_id`) REFERENCES `work_shifts` (`shift_id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_tickets_lots` FOREIGN KEY (`parking_lot_id`) REFERENCES `parking_lots` (`parking_lot_id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_tickets_slots_lot` FOREIGN KEY (`slot_id`,`parking_lot_id`) REFERENCES `parking_slots` (`slot_id`, `parking_lot_id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_tickets_types` FOREIGN KEY (`vehicle_type_id`) REFERENCES `vehicle_types` (`vehicle_type_id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_tickets_vehicles` FOREIGN KEY (`vehicle_id`) REFERENCES `vehicles` (`vehicle_id`) ON UPDATE CASCADE;

--
-- Các ràng buộc cho bảng `payments`
--
ALTER TABLE `payments`
  ADD CONSTRAINT `fk_payments_shifts` FOREIGN KEY (`shift_id`) REFERENCES `work_shifts` (`shift_id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_payments_tickets` FOREIGN KEY (`ticket_id`) REFERENCES `parking_tickets` (`ticket_id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_payments_users` FOREIGN KEY (`received_by`) REFERENCES `users` (`user_id`) ON UPDATE CASCADE;

--
-- Các ràng buộc cho bảng `shift_assignments`
--
ALTER TABLE `shift_assignments`
  ADD CONSTRAINT `fk_assignments_shifts` FOREIGN KEY (`shift_id`) REFERENCES `work_shifts` (`shift_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_assignments_users` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON UPDATE CASCADE;

--
-- Các ràng buộc cho bảng `users`
--
ALTER TABLE `users`
  ADD CONSTRAINT `fk_users_roles` FOREIGN KEY (`role_id`) REFERENCES `roles` (`role_id`) ON UPDATE CASCADE;

--
-- Các ràng buộc cho bảng `vehicles`
--
ALTER TABLE `vehicles`
  ADD CONSTRAINT `fk_vehicles_types` FOREIGN KEY (`vehicle_type_id`) REFERENCES `vehicle_types` (`vehicle_type_id`) ON UPDATE CASCADE;

--
-- Các ràng buộc cho bảng `work_shifts`
--
ALTER TABLE `work_shifts`
  ADD CONSTRAINT `fk_shifts_closed_by` FOREIGN KEY (`closed_by`) REFERENCES `users` (`user_id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_shifts_opened_by` FOREIGN KEY (`opened_by`) REFERENCES `users` (`user_id`) ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
