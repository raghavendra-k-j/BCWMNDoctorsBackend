# Get Max Display Order API

**Endpoint**: `GET /api/v1/med-history-master/max-display-order/{category}`

**Description**: Retrieves the highest display order value currently in use for a specific medical history category. This is useful when adding a new item to determine the next available default display order.

## Path Parameters

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `category` | string | Yes | The medical history category. Accepted values: `PAST_MEDICAL_HISTORY`, `SURGICAL_HISTORY`, `FAMILY_HISTORY`, `PERSONAL_HISTORY`, `DRUG_ALLERGIES` |

## Response

Returns simply an integer representing the maximum display order for the given category within the current facility. If no records exist, it returns `1`.

### Success Response

**Code**: `200 OK`

**Content-Type**: `application/json`

**Example:**
```json
4
```

### Error Responses

#### Invalid Category (Validation Error)
**Code**: `400 BAD REQUEST`

**Example:**
```json
{
  "title": "Invalid Parameter Type",
  "detail": "Parameter 'category' has an invalid value 'INVALID_CAT'. Expected type: MedHistoryCategory",
  "status": 400,
  "errorCode": "TYPE_MISMATCH",
  "path": "/api/v1/med-history-master/max-display-order/INVALID_CAT",
  "timestamp": "2026-02-28T15:23:00.000"
}
```

#### Unauthorized (Missing/Invalid Token)
**Code**: `401 UNAUTHORIZED`

**Example:**
```json
{
  "title": "Unauthorized",
  "status": 401,
  "path": "/api/v1/med-history-master/max-display-order/PAST_MEDICAL_HISTORY",
  "timestamp": "2026-02-28T15:23:00.000"
}
```

#### Forbidden (Missing Role)
**Code**: `403 FORBIDDEN`

**Example:**
```json
{
  "title": "Forbidden",
  "status": 403,
  "path": "/api/v1/med-history-master/max-display-order/PAST_MEDICAL_HISTORY",
  "timestamp": "2026-02-28T15:23:00.000"
}
```

## Security

Requires valid Staff authentication token.
