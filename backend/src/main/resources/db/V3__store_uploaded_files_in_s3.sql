ALTER TABLE user_profile_image
ADD COLUMN s3_key VARCHAR(512);

ALTER TABLE clinical_document
ADD COLUMN s3_key VARCHAR(512);

ALTER TABLE user_profile_image
ALTER COLUMN content DROP NOT NULL;

ALTER TABLE clinical_document
ALTER COLUMN content DROP NOT NULL;
