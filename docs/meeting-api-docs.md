# Meeting API Documentation

## 1. Add Guest Participant
Adds a temporary guest participant to an active meeting.

- **URL**: `/appointments/meeting/{meetingId}/guest-participants`
- **Method**: `POST`
- **Auth**: Staff only (Doctor)

### Request Body
```json
{
  "guestName": "Jane Doe"
}
```

### Response Body
Returns the joined participant information.

```json
{
  "meetingParticipantId": 1001,
  "name": "Jane Doe",
  "password": "generated-password-123",
  "userType": null
}
```

**Fields:**
- `meetingParticipantId`: The unique ID of the participant.
- `name`: Name of the guest.
- `password`: The specific password generated for this participant to join the meeting.
- `userType`: `null` for guest participants.

## 2. Remove Guest Participant
Removes a guest participant from the meeting.

- **URL**: `/appointments/meeting/{meetingId}/guest-participants/{participantId}`
- **Method**: `DELETE`
- **Auth**: Staff only (Doctor)

### Response
- **200 OK**: Successfully removed.
- **404 Not Found**: If the participant or meeting does not exist.

## 3. Get Participants (REMOVED)
*This endpoint has been removed.* The client should maintain the list of participants locally or via the heartbeat endpoint responses.

---

## 4. Heartbeat (Unified Presence + Status)
Unified endpoint for pre-call and in-call pages. Updates the caller's presence location and returns meeting status with all participants' presence.

**Use Case:** 
- **Pre-call page**: Polls to check if doctor is in lobby/call, shows "Join" button when doctor is present.
- **In-call page**: Continues heartbeat to maintain presence.

- **URL**: `/appointments/meeting/{meetingId}/heartbeat`
- **Method**: `POST`
- **Auth**: Participant credentials (participantId + password in body)

### Request Body
```json
{
  "participantId": 1001,
  "password": "ABC12345",
  "location": "IN_LOBBY"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `participantId` | Long | Yes | The participant's unique ID |
| `password` | String | Yes | The participant's meeting password |
| `location` | String | Yes | Current location: `"IN_LOBBY"` or `"IN_CALL"` |

### Response Body
```json
{
  "isStarted": true,
  "startedAt": "2026-02-06T18:00:00",
  "participants": [
    {
      "participantId": "1001",
      "role": "DOCTOR",
      "presenceLocation": "IN_CALL",
      "lastActiveAt": "2026-02-06T18:05:30"
    },
    {
      "participantId": "1002",
      "role": "PATIENT",
      "presenceLocation": "IN_LOBBY",
      "lastActiveAt": "2026-02-06T18:05:28"
    },
    {
      "participantId": "1003",
      "role": null,
      "presenceLocation": "OFFLINE",
      "lastActiveAt": null
    }
  ]
}
```

### Response Fields

| Field | Type | Description |
|-------|------|-------------|
| `isStarted` | Boolean | `true` if the doctor has started the meeting |
| `startedAt` | DateTime | When the meeting was started (null if not started) |
| `participants` | Array | List of all participants with their presence status |

#### Participant Fields

| Field | Type | Description |
|-------|------|-------------|
| `participantId` | String | Unique participant ID (serialized as string for frontend compatibility) |
| `role` | String | `"DOCTOR"`, `"PATIENT"`, or `null` (for guests) |
| `presenceLocation` | String | `"OFFLINE"`, `"IN_LOBBY"`, or `"IN_CALL"` |
| `lastActiveAt` | DateTime | Last heartbeat timestamp (null if never active) |

### Presence Location Values

| Value | Description |
|-------|-------------|
| `OFFLINE` | Not connected or stale (no heartbeat in 30 seconds) |
| `IN_LOBBY` | On the pre-call page, waiting to join |
| `IN_CALL` | Currently in the video call |

### Effective Presence Calculation
A participant's effective presence is computed as follows:
1. If `lastActiveAt` is **within the last 30 seconds**, use the stored `presenceLocation`
2. Otherwise, the effective presence is `OFFLINE`

This prevents stale participants (e.g., crashed clients, closed tabs) from appearing as present.

### Error Responses
| Status | Description |
|--------|-------------|
| **404 Not Found** | Invalid meeting link, participant ID, or password |

### Example Usage (React)
```typescript
// Heartbeat every 3-5 seconds on pre-call/call page
const sendHeartbeat = async (location: 'IN_LOBBY' | 'IN_CALL') => {
  const response = await fetch(
    `/api/appointments/meeting/${meetingId}/heartbeat`,
    {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        participantId,
        password,
        location
      })
    }
  );
  const status = await response.json();
  
  // Check if doctor is present (in lobby or call)
  const doctorPresent = status.participants.some(
    p => p.role === 'DOCTOR' && p.presenceLocation !== 'OFFLINE'
  );
  
  // Check if doctor is specifically in the call
  const doctorInCall = status.participants.some(
    p => p.role === 'DOCTOR' && p.presenceLocation === 'IN_CALL'
  );
  
  setCanJoin(status.isStarted && doctorPresent);
  setDoctorInCall(doctorInCall);
};

// Pre-call page: poll with IN_LOBBY
useEffect(() => {
  const interval = setInterval(() => sendHeartbeat('IN_LOBBY'), 3000);
  return () => clearInterval(interval);
}, []);
```

### Recommended Polling Interval
- **Pre-call page (lobby)**: 3-5 seconds
- **In-call page**: 10-15 seconds (for presence display if needed)

---

## 5. Get Meeting Details
Fetches full meeting details for the lobby/pre-call screen.

- **URL**: `/appointments/meeting/{meetingId}`
- **Method**: `GET`
- **Auth**: Participant credentials (query params)

### Query Parameters
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `participantId` | Long | Yes | The participant's unique ID |
| `password` | String | Yes | The participant's meeting password |

### Response
Returns full meeting details including doctor info, patient info, appointment times, etc.

---

## 6. Join Meeting
Authenticates and joins a meeting session. Sets `presenceLocation` to `IN_CALL`.

- **URL**: `/appointments/meeting/{meetingId}/join`
- **Method**: `POST`
- **Auth**: Participant credentials (query params)

### Query Parameters
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `meetingParticipantId` | Long | Yes | The participant's unique ID |
| `password` | String | Yes | The participant's meeting password |

### Response
Returns a `MeetingToken` with session token and video provider credentials.

---

## 7. Leave Meeting
Marks the participant as left. Sets `presenceLocation` to `OFFLINE`.

- **URL**: `/appointments/meeting/leave`
- **Method**: `POST`
- **Auth**: Session token

### Query Parameters
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `sessionToken` | String | Yes | The session token received from join |
