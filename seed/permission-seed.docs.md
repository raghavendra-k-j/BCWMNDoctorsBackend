# Permission Seed Configuration

This document explains how to add, modify, or remove permissions using the `permissions-seed.json` file.

---

## Overview
https://gemini.google.com/share/2536910231f9
The `permissions-seed.json` file is the single source of truth for all permissions in the system. Changes to this file are automatically synced to the database using **intelligent sync logic**:

| Action | Behavior |
|--------|----------|
| Add new permission | **Inserted** into database |
| Modify existing permission | **Updated** in database |
| Remove permission from JSON | **Deleted** from database (with role links) |
| Existing user assignments | **Preserved** unless permission is removed |

---

## File Structure

```json
{
  "permissionGroups": [...],
  "permissions": [...],
  "roleTypePermissions": {...}
}
```

---

## 1. Permission Groups

Groups organize permissions into logical categories displayed in the UI.

### Schema

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `id` | string | ✅ | Unique identifier (snake_case) |
| `name` | string | ✅ | Display name shown in UI |
| `displayOrder` | integer | ✅ | Sort order (lower = first) |

### Example

```json
{
  "id": "billing_management",
  "name": "Billing management",
  "displayOrder": 130
}
```

### Existing Groups

| ID | Name | Order |
|----|------|-------|
| `patient_management` | Patient management | 10 |
| `online_appointments` | Online appointments | 20 |
| `staff_management` | Staff management | 30 |
| `role_management` | Role management | 40 |
| `facility_settings` | Facility settings | 50 |
| `email_settings` | Email settings & templates | 60 |
| `sms_settings` | SMS settings & templates | 70 |
| `whatsapp_settings` | WhatsApp settings & templates | 80 |
| `doctor_management` | Doctor management | 90 |
| `visit_management` | Visit management | 100 |
| `report_management` | Report management | 110 |
| `notification_management` | Notification management | 120 |

---

## 2. Permissions

Individual permissions that can be assigned to roles.

### Schema

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `id` | string | ✅ | Unique identifier (snake_case) |
| `name` | string | ✅ | Display name shown in UI |
| `description` | string | ✅ | Detailed description |
| `groupId` | string | ✅ | Must match a permission group `id` |
| `displayOrder` | integer | ✅ | Sort order within the group |
| `requires` | string[] | ✅ | List of permission IDs that are implicitly required |

### Example

```json
{
  "id": "billing_create",
  "name": "Create invoice",
  "description": "Create new invoices for patients.",
  "groupId": "billing_management",
  "displayOrder": 2,
  "requires": ["billing_view"]
}
```

### Notes on `requires`

- When a user is granted `billing_create`, they automatically get `billing_view`
- Use empty array `[]` if no dependencies
- Can list multiple: `["patient_view", "billing_view"]`

---

## 3. Role Type Permissions

Defines which permissions each role type can be assigned.

### Schema

| Key | Value | Description |
|-----|-------|-------------|
| `admin` | `"all"` or `[...]` | Permissions for Administrator role |
| `front_desk` | `"all"` or `[...]` | Permissions for Front Desk role |
| `doctor` | `"all"` or `[...]` | Permissions for Doctor role |

### Values

- `"all"` - Role can be assigned any permission
- `["perm1", "perm2"]` - Role can only be assigned listed permissions

### Example

```json
{
  "roleTypePermissions": {
    "admin": "all",
    "front_desk": "all",
    "doctor": [
      "patient_view",
      "patient_create",
      "visit_create",
      "visit_edit"
    ]
  }
}
```

> ⚠️ **Important**: Use lowercase role type values (`admin`, `doctor`, `front_desk`)

---

## How to Add a New Permission

### Step 1: Add Permission Group (if needed)

If your permission belongs to a new category:

```json
{
  "permissionGroups": [
    // ... existing groups
    {
      "id": "inventory_management",
      "name": "Inventory management",
      "displayOrder": 140
    }
  ]
}
```

### Step 2: Add the Permission

```json
{
  "permissions": [
    // ... existing permissions
    {
      "id": "inventory_view",
      "name": "View inventory",
      "description": "View inventory items and stock levels.",
      "groupId": "inventory_management",
      "displayOrder": 1,
      "requires": []
    },
    {
      "id": "inventory_edit",
      "name": "Edit inventory",
      "description": "Edit inventory items and adjust stock.",
      "groupId": "inventory_management",
      "displayOrder": 2,
      "requires": ["inventory_view"]
    }
  ]
}
```

### Step 3: Assign to Role Types

```json
{
  "roleTypePermissions": {
    "admin": "all",
    "front_desk": [
      // ... existing permissions
      "inventory_view",
      "inventory_edit"
    ],
    "doctor": [
      // ... existing permissions
      "inventory_view"
    ]
  }
}
```

### Step 4: (Optional) Add Java Constant

If you need to use the permission in `@PreAuthorize` annotations, add it to `Permissions.java`:

```java
// src/main/java/.../staffmgmt/constants/Permissions.java
public static final String INVENTORY_VIEW = "inventory_view";
public static final String INVENTORY_EDIT = "inventory_edit";
```

### Step 5: Run Seed

The permissions will be synced on application startup or when the seed endpoint is called.

---

## Validation

The seeding service validates:

1. ✅ All `groupId` references exist in `permissionGroups`
2. ✅ All `requires` references exist in `permissions`
3. ✅ All role type names are valid (`admin`, `doctor`, `front_desk`)
4. ✅ All permission IDs in `roleTypePermissions` exist

Invalid data will cause the seed to fail with clear error messages.

---

## Best Practices

1. **Use snake_case** for all IDs
2. **Keep displayOrder** incremental (10, 20, 30... for groups; 1, 2, 3... for permissions)
3. **Always specify requires** even if empty `[]`
4. **Test locally** before committing changes
5. **Review in PR** - JSON diffs are easy to review

---

## Troubleshooting

### "Unknown role type" error
Use lowercase: `admin`, `doctor`, `front_desk`

### "Unknown group" error
Ensure `groupId` matches an existing group's `id`

### "Unknown permission" error
Ensure `requires` array contains valid permission IDs

### Permission not appearing in UI
1. Check it's added to `permissions` array
2. Check `groupId` is correct
3. Check `roleTypePermissions` includes it for the relevant role
