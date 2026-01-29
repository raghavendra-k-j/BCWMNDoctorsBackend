-- Create the combined index first
ALTER TABLE `icd_code_master` 
ADD FULLTEXT INDEX `idx_ft_title_code` (`icdc_title`, `icdc_icd_code`);

-- Create individual title index
ALTER TABLE `icd_code_master` 
ADD FULLTEXT INDEX `idx_ft_title` (`icdc_title`);

-- Create individual code index
ALTER TABLE `icd_code_master` 
ADD FULLTEXT INDEX `idx_ft_code` (`icdc_icd_code`);