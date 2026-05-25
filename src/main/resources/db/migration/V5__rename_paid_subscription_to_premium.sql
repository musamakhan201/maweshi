-- Normalize legacy PAID plan value to PREMIUM
UPDATE users
SET subscription_plan = 'PREMIUM'
WHERE subscription_plan = 'PAID';
