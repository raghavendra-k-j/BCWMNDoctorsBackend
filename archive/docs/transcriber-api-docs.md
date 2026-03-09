# Transcription API

### `GET /transcription/policy`
**Response:**
```json
{
  "enabled": true,
  "maxFileSizeMB": 25,
  "minDurationSeconds": 1,
  "maxDurationSeconds": 30240
}
```

### `POST /transcription/transcribe`
**Request (Multipart):**
- `audioFile`: File (WAV, MP3, AIFF, AAC, OGG, FLAC)
- `prompt`: String

**Response:**
```json
{ 
  "transcription": "Extracted text...",
  "data": { ... } 
}
```
