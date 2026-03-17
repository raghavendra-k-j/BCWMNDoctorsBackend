UPDATE permission
SET
    permission_id = 'master_data_medical_history_deactivate',
    perm_name = 'Deactivate Medical History Master Data',
    perm_description = 'Able to deactivate medical history master data.'
WHERE permission_id = 'master_data_medical_history_delete'
LIMIT 1;