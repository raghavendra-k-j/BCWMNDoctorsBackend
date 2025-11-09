-- ============================================
-- RESET EXISTING DATA
-- ============================================
SET FOREIGN_KEY_CHECKS = 0;

TRUNCATE TABLE staff_role_permission;
TRUNCATE TABLE role_type_permission;
TRUNCATE TABLE permission;
TRUNCATE TABLE permission_group;

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================
-- PERMISSION GROUPS (ORDERED)
-- ============================================
INSERT INTO permission_group (id, name, display_order) VALUES
  ('patient_management',  'Patient management',             10),
  ('online_appointments', 'Online appointments',            20),
  ('staff_management',    'Staff management',               30),
  ('role_management',     'Role management',                40),
  ('facility_settings',   'Facility settings',              50),
  ('email_settings',      'Email settings & templates',     60),
  ('sms_settings',        'SMS settings & templates',       70),
  ('whatsapp_settings',   'WhatsApp settings & templates',  80);

-- ============================================
-- PERMISSIONS
-- ============================================

-- ---------- Patient management ----------
INSERT INTO permission (id, name, description, display_order, group_id, implicit_ids) VALUES
  ('patient_view',
   'View patients',
   'View patient profiles and details.',
   1, 'patient_management', JSON_ARRAY()),
  ('patient_create',
   'Create patients',
   'Register new patients.',
   2, 'patient_management', JSON_ARRAY('patient_view')),
  ('patient_edit',
   'Edit patients',
   'Edit patient information.',
   3, 'patient_management', JSON_ARRAY('patient_view')),
  ('patient_deactivate',
   'Deactivate patients',
   'Deactivate patient records when required.',
   4, 'patient_management', JSON_ARRAY('patient_view'));

-- ---------- Online appointments ----------
INSERT INTO permission (id, name, description, display_order, group_id, implicit_ids) VALUES
  ('online_appointments_view',
   'View appointments',
   'View online appointments.',
   1, 'online_appointments', JSON_ARRAY()),
  ('online_appointments_create',
   'Create appointments',
   'Create online appointments.',
   2, 'online_appointments', JSON_ARRAY('online_appointments_view')),
  ('online_appointments_edit',
   'Edit appointments',
   'Edit online appointments.',
   3, 'online_appointments', JSON_ARRAY('online_appointments_view')),
  ('online_appointments_reschedule',
   'Reschedule appointments',
   'Reschedule online appointments.',
   4, 'online_appointments', JSON_ARRAY('online_appointments_view')),
  ('online_appointments_cancel',
   'Cancel appointments',
   'Cancel online appointments.',
   5, 'online_appointments', JSON_ARRAY('online_appointments_view'));

-- ---------- Staff management ----------
INSERT INTO permission (id, name, description, display_order, group_id, implicit_ids) VALUES
  ('staff_view',
   'View staff',
   'View staff profiles.',
   1, 'staff_management', JSON_ARRAY()),
  ('staff_create',
   'Create staff',
   'Create staff profiles.',
   2, 'staff_management', JSON_ARRAY('staff_view')),
  ('staff_edit',
   'Edit staff',
   'Edit staff profiles.',
   3, 'staff_management', JSON_ARRAY('staff_view')),
  ('staff_deactivate',
   'Deactivate staff',
   'Deactivate staff profiles.',
   4, 'staff_management', JSON_ARRAY('staff_view'));

-- ---------- Role management ----------
INSERT INTO permission (id, name, description, display_order, group_id, implicit_ids) VALUES
  ('role_view',
   'View roles',
   'View roles and their permissions.',
   1, 'role_management', JSON_ARRAY()),
  ('role_create',
   'Create roles',
   'Create roles.',
   2, 'role_management', JSON_ARRAY('role_view')),
  ('role_edit',
   'Edit roles',
   'Edit existing roles.',
   3, 'role_management', JSON_ARRAY('role_view')),
  ('role_deactivate',
   'Deactivate roles',
   'Deactivate roles.',
   4, 'role_management', JSON_ARRAY('role_view'));

-- ---------- Facility settings ----------
INSERT INTO permission (id, name, description, display_order, group_id, implicit_ids) VALUES
  ('facility_settings_view',
   'View facility details',
   'View facility profile and core details.',
   1, 'facility_settings', JSON_ARRAY()),
  ('facility_settings_edit',
   'Edit facility settings',
   'Edit facility profile and settings.',
   2, 'facility_settings', JSON_ARRAY('facility_settings_view'));

-- ---------- Email settings & templates ----------
INSERT INTO permission (id, name, description, display_order, group_id, implicit_ids) VALUES
  ('email_config_view',
   'View email configuration',
   'View email configuration settings.',
   1, 'email_settings', JSON_ARRAY()),
  ('email_config_edit',
   'Edit email configuration',
   'Edit email configuration settings.',
   2, 'email_settings', JSON_ARRAY('email_config_view')),
  ('email_template_view',
   'View email templates',
   'View email templates.',
   3, 'email_settings', JSON_ARRAY()),
  ('email_template_create',
   'Create email templates',
   'Create new email templates.',
   4, 'email_settings', JSON_ARRAY('email_template_view')),
  ('email_template_edit',
   'Edit email templates',
   'Edit existing email templates.',
   5, 'email_settings', JSON_ARRAY('email_template_view'));

-- ---------- SMS settings & templates ----------
INSERT INTO permission (id, name, description, display_order, group_id, implicit_ids) VALUES
  ('sms_config_view',
   'View SMS configuration',
   'View SMS configuration settings.',
   1, 'sms_settings', JSON_ARRAY()),
  ('sms_config_edit',
   'Edit SMS configuration',
   'Edit SMS configuration settings.',
   2, 'sms_settings', JSON_ARRAY('sms_config_view')),
  ('sms_template_view',
   'View SMS templates',
   'View SMS templates.',
   3, 'sms_settings', JSON_ARRAY()),
  ('sms_template_create',
   'Create SMS templates',
   'Create new SMS templates.',
   4, 'sms_settings', JSON_ARRAY('sms_template_view')),
  ('sms_template_edit',
   'Edit SMS templates',
   'Edit existing SMS templates.',
   5, 'sms_settings', JSON_ARRAY('sms_template_view'));

-- ---------- WhatsApp settings & templates ----------
INSERT INTO permission (id, name, description, display_order, group_id, implicit_ids) VALUES
  ('whatsapp_config_view',
   'View WhatsApp configuration',
   'View WhatsApp configuration settings.',
   1, 'whatsapp_settings', JSON_ARRAY()),
  ('whatsapp_config_edit',
   'Edit WhatsApp configuration',
   'Edit WhatsApp configuration settings.',
   2, 'whatsapp_settings', JSON_ARRAY('whatsapp_config_view')),
  ('whatsapp_template_view',
   'View WhatsApp templates',
   'View WhatsApp templates.',
   3, 'whatsapp_settings', JSON_ARRAY()),
  ('whatsapp_template_create',
   'Create WhatsApp templates',
   'Create new WhatsApp templates.',
   4, 'whatsapp_settings', JSON_ARRAY('whatsapp_template_view')),
  ('whatsapp_template_edit',
   'Edit WhatsApp templates',
   'Edit existing WhatsApp templates.',
   5, 'whatsapp_settings', JSON_ARRAY('whatsapp_template_view'));

-- ============================================
-- ROLE TYPE PERMISSIONS
-- ============================================

-- admin: all permissions
INSERT INTO role_type_permission (role_type, permission_id)
SELECT 'admin', p.id FROM permission p;

-- front_desk: all permissions
INSERT INTO role_type_permission (role_type, permission_id)
SELECT 'front_desk', p.id FROM permission p;

-- doctor: only patient management + online appointments
INSERT INTO role_type_permission (role_type, permission_id)
SELECT 'doctor', p.id
FROM permission p
WHERE p.id IN (
  'patient_view',
  'patient_create',
  'patient_edit',
  'patient_deactivate',
  'online_appointments_view',
  'online_appointments_create',
  'online_appointments_edit',
  'online_appointments_reschedule',
  'online_appointments_cancel'
);
