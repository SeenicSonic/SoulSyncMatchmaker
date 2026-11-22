-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 14, 2026 at 06:26 AM
-- Server version: 10.11.16-MariaDB
-- PHP Version: 8.3.36

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `matchmaking_db`
--

-- --------------------------------------------------------

--
-- Table structure for table `date_proposals`
--

CREATE TABLE `date_proposals` (
  `proposal_id` int(11) NOT NULL,
  `match_id` int(11) NOT NULL,
  `sender_id` int(11) NOT NULL,
  `activity` varchar(50) NOT NULL,
  `venue` varchar(100) NOT NULL,
  `proposed_date` datetime NOT NULL,
  `status` enum('PENDING','ACCEPTED','DECLINED') DEFAULT 'PENDING'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `date_proposals`
--

INSERT INTO `date_proposals` (`proposal_id`, `match_id`, `sender_id`, `activity`, `venue`, `proposed_date`, `status`) VALUES
(1, 3, 2, 'movie', 'kcc', '2026-12-01 16:30:00', 'PENDING'),
(2, 1, 2, 'coffee', 'ccc', '2026-12-01 16:30:00', 'ACCEPTED'),
(3, 1, 2, 'Coffee', 'kale kade', '2026-12-01 16:30:00', 'ACCEPTED'),
(4, 7, 2, 'Coffee', 'ccc', '2026-12-01 16:30:00', 'ACCEPTED'),
(5, 1, 3, 'bike', 'ccc', '2026-12-01 16:30:00', 'PENDING'),
(6, 11, 2, 'coffe', 'kcc', '2026-12-01 16:30:00', 'PENDING');

-- --------------------------------------------------------

--
-- Table structure for table `matches`
--

CREATE TABLE `matches` (
  `match_id` int(11) NOT NULL,
  `user1_id` int(11) NOT NULL,
  `user2_id` int(11) NOT NULL,
  `matched_at` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `matches`
--

INSERT INTO `matches` (`match_id`, `user1_id`, `user2_id`, `matched_at`) VALUES
(1, 2, 3, '2026-11-23 00:27:51'),
(2, 2, 3, '2026-11-24 15:12:16'),
(3, 2, 3, '2026-11-24 15:14:03'),
(4, 2, 3, '2026-11-24 15:20:54'),
(5, 2, 3, '2026-11-24 15:40:35'),
(6, 2, 3, '2026-11-27 13:48:13'),
(7, 2, 3, '2026-11-30 21:43:43'),
(8, 2, 6, '2026-11-30 21:43:53'),
(9, 2, 3, '2026-12-01 18:09:51'),
(10, 3, 2, '2026-12-04 10:43:01'),
(11, 2, 3, '2026-12-13 14:16:34');

-- --------------------------------------------------------

--
-- Table structure for table `reports`
--

CREATE TABLE `reports` (
  `report_id` int(11) NOT NULL,
  `reporter_id` int(11) NOT NULL,
  `reported_id` int(11) NOT NULL,
  `reason` varchar(255) NOT NULL,
  `status` enum('OPEN','RESOLVED') DEFAULT 'OPEN'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `swipes`
--

CREATE TABLE `swipes` (
  `swipe_id` int(11) NOT NULL,
  `swiper_id` int(11) NOT NULL,
  `target_id` int(11) NOT NULL,
  `action` enum('LIKE','PASS') NOT NULL,
  `swiped_at` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `swipes`
--

INSERT INTO `swipes` (`swipe_id`, `swiper_id`, `target_id`, `action`, `swiped_at`) VALUES
(1, 3, 2, 'LIKE', '2026-12-04 10:43:00'),
(2, 2, 3, 'LIKE', '2026-12-13 14:16:34'),
(7, 2, 4, 'PASS', '2026-12-01 18:26:24'),
(8, 2, 5, 'LIKE', '2026-12-04 10:42:38'),
(11, 6, 2, 'LIKE', '2026-11-27 13:52:23'),
(12, 6, 3, 'PASS', '2026-11-27 13:52:27'),
(13, 6, 4, 'LIKE', '2026-11-27 13:52:29'),
(17, 2, 6, 'PASS', '2026-12-01 18:26:26'),
(20, 3, 4, 'LIKE', '2026-12-01 18:10:56'),
(21, 3, 5, 'LIKE', '2026-12-01 18:11:09'),
(22, 3, 6, 'PASS', '2026-12-01 18:11:13'),
(23, 3, 7, 'LIKE', '2026-12-01 18:11:15'),
(28, 2, 7, 'PASS', '2026-12-01 18:26:32');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `user_id` int(11) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `password` varchar(100) NOT NULL,
  `role` enum('STANDARD','VIP','ADMIN') NOT NULL DEFAULT 'STANDARD',
  `gender` varchar(20) NOT NULL,
  `city` varchar(50) NOT NULL,
  `dob` date NOT NULL,
  `contact_info` varchar(150) NOT NULL,
  `is_verified` tinyint(1) DEFAULT 0,
  `is_active` tinyint(1) DEFAULT 1,
  `vip_expiry` date DEFAULT NULL,
  `university` varchar(100) NOT NULL DEFAULT 'Not Specified',
  `faculty` varchar(100) NOT NULL DEFAULT 'Not Specified',
  `year_of_study` varchar(30) NOT NULL DEFAULT '1st Year',
  `photo_path` varchar(255) DEFAULT NULL,
  `gender_preference` varchar(20) NOT NULL DEFAULT 'Both',
  `uni_id_path` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`user_id`, `full_name`, `email`, `password`, `role`, `gender`, `city`, `dob`, `contact_info`, `is_verified`, `is_active`, `vip_expiry`, `university`, `faculty`, `year_of_study`, `photo_path`, `gender_preference`, `uni_id_path`) VALUES
(1, 'System Admin', 'admin@soulsync.com', 'admin123', 'ADMIN', 'Other', 'Colombo', '1998-05-10', 'admin@soulsync.com', 1, 1, NULL, 'Not Specified', 'Not Specified', '1st Year', NULL, 'Both', NULL),
(2, 'Kasun Perera', 'kasun@gmail.com', 'pass123', 'VIP', 'Male', 'Colombo', '2003-08-15', 'IG: @kasun_p | 0771234567', 1, 1, '2027-05-01', 'University of Sri Jayewardenepura', 'Faculty of Computing', '1st Year', 'avatars/avatar_2_1796058106474.jpg', 'Girls', 'uni_ids/id_2_1796131893763.jpg'),
(3, 'Nethmi Silva', 'nethmi@gmail.com', 'pass123', 'VIP', 'Female', 'Colombo', '2004-02-20', 'IG: @nethmi_s | 0719876543', 1, 1, '2026-12-24', 'University of Sri Jayewardenepura', 'Faculty of Computing', '1st Year', 'avatars/avatar_3_1796058370754.jpg', 'Boys', NULL),
(4, 'Ravindu Fernando', 'ravindu@gmail.com', 'pass123', 'STANDARD', 'Male', 'Kandy', '2002-11-05', 'IG: @ravi_f | 0765554433', 0, 1, NULL, 'University of Peradeniya', 'Faculty of Engineering', '2nd Year', NULL, 'Girls', NULL),
(5, 'Hiruni Jayawardena', 'hiruni@gmail.com', 'pass123', 'VIP', 'Female', 'Kandy', '2003-07-12', 'IG: @hiruni_j | 0751112233', 1, 1, '2027-06-15', 'University of Colombo', 'Faculty of Science', '2nd Year', NULL, 'Boys', NULL),
(6, 'Vissa G', 'vissa@gmail.com', 'pass123', 'STANDARD', 'Other', 'Katana', '2004-01-15', '076612316', 1, 1, NULL, 'Not Specified', 'Not Specified', '1st Year', NULL, 'Both', NULL),
(7, 'Amal Perera', 'amal@gmail.com', 'pass123', 'STANDARD', 'Male', 'Kandy', '2004-01-15', '0772388212', 0, 1, NULL, 'University of Sri Jayewardenepura', 'Faculty of Computing', '1st Year', 'avatars/avatar_1796055184962.jpg', 'Both', NULL);

-- --------------------------------------------------------

--
-- Table structure for table `user_interests`
--

CREATE TABLE `user_interests` (
  `interest_id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `interest_name` varchar(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `user_interests`
--

INSERT INTO `user_interests` (`interest_id`, `user_id`, `interest_name`) VALUES
(1, 2, 'Gaming'),
(2, 2, 'Music'),
(3, 2, 'Hiking'),
(4, 3, 'Music'),
(5, 3, 'Hiking'),
(6, 3, 'Photography'),
(7, 4, 'Gaming'),
(8, 4, 'Cricket'),
(9, 5, 'Gaming'),
(10, 5, 'Music'),
(11, 5, 'Travel'),
(12, 6, 'Music'),
(13, 6, 'Gaming'),
(14, 6, 'Travel'),
(15, 6, 'Anime'),
(16, 6, 'Kollo'),
(17, 7, 'Music'),
(18, 7, 'Gaming'),
(19, 7, 'Travel');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `date_proposals`
--
ALTER TABLE `date_proposals`
  ADD PRIMARY KEY (`proposal_id`),
  ADD KEY `match_id` (`match_id`),
  ADD KEY `sender_id` (`sender_id`);

--
-- Indexes for table `matches`
--
ALTER TABLE `matches`
  ADD PRIMARY KEY (`match_id`),
  ADD KEY `user1_id` (`user1_id`),
  ADD KEY `user2_id` (`user2_id`);

--
-- Indexes for table `reports`
--
ALTER TABLE `reports`
  ADD PRIMARY KEY (`report_id`),
  ADD KEY `reporter_id` (`reporter_id`),
  ADD KEY `reported_id` (`reported_id`);

--
-- Indexes for table `swipes`
--
ALTER TABLE `swipes`
  ADD PRIMARY KEY (`swipe_id`),
  ADD UNIQUE KEY `unique_swipe` (`swiper_id`,`target_id`),
  ADD KEY `target_id` (`target_id`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`user_id`),
  ADD UNIQUE KEY `email` (`email`);

--
-- Indexes for table `user_interests`
--
ALTER TABLE `user_interests`
  ADD PRIMARY KEY (`interest_id`),
  ADD KEY `user_id` (`user_id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `date_proposals`
--
ALTER TABLE `date_proposals`
  MODIFY `proposal_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `matches`
--
ALTER TABLE `matches`
  MODIFY `match_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=12;

--
-- AUTO_INCREMENT for table `reports`
--
ALTER TABLE `reports`
  MODIFY `report_id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `swipes`
--
ALTER TABLE `swipes`
  MODIFY `swipe_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=35;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `user_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT for table `user_interests`
--
ALTER TABLE `user_interests`
  MODIFY `interest_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=20;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `date_proposals`
--
ALTER TABLE `date_proposals`
  ADD CONSTRAINT `date_proposals_ibfk_1` FOREIGN KEY (`match_id`) REFERENCES `matches` (`match_id`) ON DELETE CASCADE,
  ADD CONSTRAINT `date_proposals_ibfk_2` FOREIGN KEY (`sender_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE;

--
-- Constraints for table `matches`
--
ALTER TABLE `matches`
  ADD CONSTRAINT `matches_ibfk_1` FOREIGN KEY (`user1_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE,
  ADD CONSTRAINT `matches_ibfk_2` FOREIGN KEY (`user2_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE;

--
-- Constraints for table `reports`
--
ALTER TABLE `reports`
  ADD CONSTRAINT `reports_ibfk_1` FOREIGN KEY (`reporter_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE,
  ADD CONSTRAINT `reports_ibfk_2` FOREIGN KEY (`reported_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE;

--
-- Constraints for table `swipes`
--
ALTER TABLE `swipes`
  ADD CONSTRAINT `swipes_ibfk_1` FOREIGN KEY (`swiper_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE,
  ADD CONSTRAINT `swipes_ibfk_2` FOREIGN KEY (`target_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE;

--
-- Constraints for table `user_interests`
--
ALTER TABLE `user_interests`
  ADD CONSTRAINT `user_interests_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
