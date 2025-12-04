-- ============================================================
-- ALTER TABLE IMAGES - DROP id_status COLUMN
-- Reason: Data from images.txt doesn't have id_status column
-- Images don't need status management (just add/delete)
-- ============================================================

USE hotels_management;

-- Step 1: Drop the foreign key constraint first
ALTER TABLE images DROP FOREIGN KEY fk_images_status;

-- Step 2: Now drop the id_status column
ALTER TABLE images DROP COLUMN id_status;

-- Verify the change
DESCRIBE images;

-- Show success message
SELECT 'Foreign key fk_images_status and column id_status dropped successfully!' AS Result;
