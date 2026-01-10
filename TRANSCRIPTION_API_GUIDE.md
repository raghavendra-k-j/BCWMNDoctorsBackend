# Transcription API Client Documentation

## Overview
The Transcription API now supports a client-provided Google Gemini API key. This allows users to provide their own API key to bypass rate limits or usage quotas on the default server-side key.

## Endpoint

**POST** `/transcription/transcribe`

### Content-Type
`multipart/form-data`

### Parameters

| Parameter | Type | Required | Description |
| :--- | :--- | :--- | :--- |
| `audioFile` | `File` | **Yes** | The audio file to transcribe. Supported formats: WAV, MP3, AIFF, AAC, OGG, FLAC. |
| `prompt` | `String` | **Yes** | Instructions for the transcription model (e.g., "Transcribe this medical report about patient X"). |
| `apiKey` | `String` | No | **(New)** Optional Google Gemini API key. If provided, this key will be used for the request instead of the server's default key. |

---

## Client Implementation Guide

### 1. Happy Path Request
Standard request without a custom API key. The server uses its default configuration.

```javascript
const formData = new FormData();
formData.append('audioFile', fileInput.files[0]);
formData.append('prompt', "Please transcribe the patient's history.");

// No apiKey appended
const response = await fetch('/transcription/transcribe', {
    method: 'POST',
    body: formData
});
```

### 2. Handling Rate Limits (HTTP 429) & Retry with Key
If the server returns a **429 Too Many Requests** status, it indicates the default quota is exhausted. The UI should prompt the user to enter their own API key and retry the request.

#### Error Response Example (HTTP 429)
```json
{
  "errorCode": "API_RATE_LIMIT_EXCEEDED",
  "title": "Service Temporarily Unavailable",
  "detail": "We've reached the usage limit for transcription. Please wait a moment and try again, or provide your own API key.",
  "status": "TOO_MANY_REQUESTS"
}
```

#### Implementation Logic (Frontend)

```javascript
async function transcribeAudio(file, prompt, customApiKey = null) {
  const formData = new FormData();
  formData.append('audioFile', file);
  formData.append('prompt', prompt);
  
  // Conditionally append the custom API key if the user provided one
  if (customApiKey) {
    formData.append('apiKey', customApiKey);
  }

  try {
    const response = await fetch('/transcription/transcribe', {
      method: 'POST',
      body: formData
    });

    if (!response.ok) {
      const errorData = await response.json();
      
      // Check for Rate Limit Error
      if (response.status === 429 || errorData.errorCode === 'API_RATE_LIMIT_EXCEEDED') {
        // TODO: TRIGGER UI TO ASK USER FOR API KEY
        // Example: showApiKeyModal(errorData.detail).then(userKey => transcribeAudio(file, prompt, userKey));
        throw new Error('RATE_LIMIT'); 
      }
      
      throw new Error(errorData.detail || 'Transcription failed');
    }

    const result = await response.json();
    console.log('Transcription:', result.transcription);
    return result;

  } catch (error) {
    console.error(error);
    // Handle errors appropriately in UI
  }
}
```

## Response Format (Success)

```json
{
  "transcription": "The patient reported mild headaches...",
  "data": {
    // Structured JSON data extracted from the transcription (if applicable)
  }
}
```
