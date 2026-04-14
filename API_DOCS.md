# API Docs

## POST `/staff/query`

Returns a paged staff directory list for the authenticated actor's facility.

This endpoint is used for staff list and doctor list screens, and supports facility-scoped querying with paging, text search, filters, and ordered server-side sorting.

### Endpoint Summary

| Item | Value |
|------|-------|
| Method | `POST` |
| Path | `/staff/query` |
| Response Type | `PagedRes<StaffListItem>` |
| Scope | Automatically limited to the authenticated user's facility |

### Scope Resolution

The client does not submit `facilityId` in the request body.

The API automatically scopes the result to the authenticated user's facility.

### Request Body

```json
{
  "pageNumber": 0,
  "pageSize": 10,
  "searchQuery": "dr rahul",
  "isActive": true,
  "roleIds": [1, 2],
  "sortCriteria": [
    { "field": "name", "direction": "ASC" },
    { "field": "createdAt", "direction": "DESC" }
  ]
}
```

### Request Contract

| Field | Type | Required | Default | Notes |
|------|------|----------|---------|------|
| `pageNumber` | `number` | No | `0` | Negative values are normalized to `0`. |
| `pageSize` | `number` | No | `10` | Non-positive values are normalized to `10`. |
| `searchQuery` | `string` | No | `null` | Blank values are treated as empty and ignored. |
| `isActive` | `boolean` | No | `null` | When present, filters staff by active status. |
| `roleIds` | `number[]` | No | `null` | When present and non-empty, filters staff by role id. |
| `sortCriteria` | `object[]` | No | `null` | Ordered list of server-side sort clauses. Blank and invalid entries are ignored safely. |

### Request Normalization

The API handles the request as follows:

- If no request body values are supplied, default paging values are used.
- `pageNumber` and `pageSize` are normalized to valid values.
- Blank string values are ignored.
- `sortCriteria` entries are normalized in request order.
- Sort entries with missing or blank `field` values are discarded.
- Sort entries with missing `direction` default to `ASC`.

### Search Behavior

`searchQuery` is optional. When provided, the backend searches across these fields:

- `staffId`
- `firstName`
- `lastName`
- `firstName + lastName`
- `username`
- `email`
- `phone`

Additional search handling:

- Numeric queries match `staffId`.
- Queries beginning with `#` still match numeric `staffId` after the `#` is stripped.
- Salutation-aware search is supported for inputs like `Dr Rahul`.
- Salutation-aware matching checks `salutation` plus first name, last name, and full name combinations.

### Filter Behavior

| Field | Behavior |
|------|----------|
| `isActive` | Filters active or inactive staff |
| `roleIds` | Filters staff by one or more role ids |

If a filter is omitted or empty, it is not applied.

### `sortCriteria` Shape

```json
{
  "field": "name",
  "direction": "ASC"
}
```

| Property | Type | Required | Default | Notes |
|------|------|----------|---------|------|
| `field` | `string` | Yes | None | Must match a supported sort field. Blank values are ignored. |
| `direction` | `string` | No | `ASC` | Supported values are `ASC` and `DESC`. |

### Supported Sort Fields

| Field | Meaning |
|------|---------|
| `staffId` | Staff id |
| `salutation` | Staff salutation |
| `firstName` | Staff first name |
| `lastName` | Staff last name |
| `name` | Full name alias based on first name and last name |
| `username` | Staff username |
| `email` | Staff email |
| `phone` | Staff phone |
| `profilePictureUrl` | Profile picture URL |
| `roleName` | Role name |
| `isSuperAdmin` | Super admin flag |
| `isActive` | Active status |
| `accountSetupCompleted` | Account setup completion flag |
| `speciality` | Doctor speciality |
| `qualification` | Doctor qualification |
| `registrationNo` | Doctor registration number |
| `careerStartDate` | Doctor career start date |
| `yearsOfExperience` | Doctor experience |
| `createdAt` | Staff creation timestamp |

### Sorting Behavior

- Sort clauses are applied in the exact request order.
- Unknown sort fields are ignored and are never interpolated into JPQL.
- Nullable sort columns are ordered with null values last for both `ASC` and `DESC`.
- If no valid sort field remains, the endpoint falls back to `createdAt DESC, staffId DESC`.
- When the client does not explicitly sort by `staffId`, the backend appends `staffId DESC` as a stable tie-breaker to keep pagination deterministic.

### Example: Staff List Query

```json
{
  "pageNumber": 0,
  "pageSize": 20,
  "searchQuery": "front desk",
  "isActive": true,
  "roleIds": [3, 4],
  "sortCriteria": [
    { "field": "roleName", "direction": "ASC" },
    { "field": "name", "direction": "ASC" }
  ]
}
```

### Example: Doctor List Query

```json
{
  "pageNumber": 0,
  "pageSize": 20,
  "roleIds": [2],
  "sortCriteria": [
    { "field": "speciality", "direction": "ASC" },
    { "field": "yearsOfExperience", "direction": "DESC" }
  ]
}
```

### Response Envelope

The endpoint returns `PagedRes<StaffListItem>`.

```json
{
  "content": [
    {
      "staffId": "101",
      "salutation": "Dr",
      "firstName": "Rahul",
      "lastName": "Sharma",
      "username": "rahul.sharma",
      "email": "rahul@example.com",
      "phone": "9876543210",
      "profilePictureUrl": "https://cdn.example.com/staff/101.png",
      "roleName": "Doctor",
      "isSuperAdmin": false,
      "isActive": true,
      "accountSetupCompleted": true,
      "speciality": "Cardiology",
      "qualification": "MD",
      "registrationNo": "KMC-12345",
      "careerStartDate": "2016-06-01",
      "yearsOfExperience": 9,
      "createdAt": "2026-03-01T10:15:30"
    }
  ],
  "totalElements": 1,
  "pageNumber": 0,
  "pageSize": 10
}
```

### Response Fields

#### `PagedRes`

| Field | Type | Notes |
|------|------|------|
| `content` | `StaffListItem[]` | Current page of staff records |
| `totalElements` | `number` | Total records matching the applied filters |
| `pageNumber` | `number` | Effective page number returned by the backend |
| `pageSize` | `number` | Effective page size returned by the backend |

#### `StaffListItem`

| Field | Type | Nullable | Notes |
|------|------|----------|------|
| `staffId` | `string` | No | Serialized as a string in JSON |
| `salutation` | `string` | Yes | Staff salutation |
| `firstName` | `string` | Yes | Staff first name |
| `lastName` | `string` | Yes | Staff last name |
| `username` | `string` | Yes | Staff username |
| `email` | `string` | Yes | Staff email |
| `phone` | `string` | Yes | Staff phone |
| `profilePictureUrl` | `string` | Yes | Profile image URL |
| `roleName` | `string` | Yes | Role display name |
| `isSuperAdmin` | `boolean` | Yes | Role-level super admin flag |
| `isActive` | `boolean` | Yes | Active status |
| `accountSetupCompleted` | `boolean` | Yes | Account setup completion state |
| `speciality` | `string` | Yes | Doctor speciality; usually `null` for non-doctor staff |
| `qualification` | `string` | Yes | Doctor qualification; usually `null` for non-doctor staff |
| `registrationNo` | `string` | Yes | Doctor registration number; usually `null` for non-doctor staff |
| `careerStartDate` | `string (date)` | Yes | Doctor career start date; usually `null` for non-doctor staff |
| `yearsOfExperience` | `number` | Yes | Doctor experience; usually `null` for non-doctor staff |
| `createdAt` | `string (date-time)` | Yes | Staff creation timestamp |

### Pagination Notes

- Pagination is applied after filters and sorting.
- `totalElements` is the total number of matching records across all pages.
- Stable ordering is preserved across pages by the default fallback sort and `staffId DESC` tie-breaker behavior.
